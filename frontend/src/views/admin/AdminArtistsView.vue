<template>
  <div class="s-page">
    <div class="s-page-head">
      <div>
        <span class="s-kicker">ARTISTS · 歌手管理</span>
        <h1>声音的创作者们<em>.</em></h1>
        <p>维护歌手的基本资料、头像与简介。删除歌手前，请确认其关联的歌曲与专辑已妥善处理。</p>
      </div>
      <div class="s-head-actions">
        <button type="button" class="s-btn s-btn-dark" @click="openCreate">
          <Icon name="plus" :size="15" />
          新增歌手
        </button>
      </div>
    </div>

    <div class="s-card">
      <div class="s-toolbar">
        <div class="s-search-wrap">
          <Icon name="search" :size="16" />
          <input
            v-model="keyword"
            class="s-input"
            type="search"
            placeholder="搜索歌手名"
            @keyup.enter="handleSearch"
          />
        </div>
        <button type="button" class="s-btn s-btn-dark s-btn-sm" @click="handleSearch">查询</button>
        <button type="button" class="s-btn s-btn-line s-btn-sm" @click="resetSearch">重置</button>
        <span class="s-toolbar-spacer"></span>
        <span class="s-toolbar-meta">共 {{ total }} 位歌手</span>
      </div>

      <div class="s-table-wrap">
        <table class="s-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>歌手</th>
              <th>简介</th>
              <th>创建时间</th>
              <th class="s-col-actions">操作</th>
            </tr>
          </thead>
          <tbody>
            <template v-if="loading">
              <tr v-for="n in 5" :key="n">
                <td colspan="5"><div class="skeleton" style="height: 42px; border-radius: 12px"></div></td>
              </tr>
            </template>

            <template v-else>
              <tr v-for="row in records" :key="row.id">
                <td class="s-id">#{{ row.id }}</td>
                <td>
                  <div class="s-entity">
                    <span class="s-entity-art is-round">
                      <CoverArt :src="row.avatar" :title="row.name" :seed="`artist-${row.id}`" kind="artist" :radius="0" />
                    </span>
                    <span class="s-entity-copy">
                      <strong>{{ row.name }}</strong>
                      <small>ARTIST</small>
                    </span>
                  </div>
                </td>
                <td>
                  <span class="s-truncate">{{ row.intro || '暂无简介' }}</span>
                </td>
                <td class="s-num">{{ formatDateTime(row.createdAt) }}</td>
                <td class="s-col-actions">
                  <div class="s-actions">
                    <button type="button" class="s-link-btn" @click="openEdit(row)">编辑</button>
                    <button type="button" class="s-link-btn is-danger" @click="removeArtist(row)">删除</button>
                  </div>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>

      <div v-if="!loading && !records.length" class="s-empty">
        <span class="s-empty-icon"><Icon name="mic" :size="24" /></span>
        <strong>{{ keyword ? '没有找到匹配的歌手' : '还没有歌手资料' }}</strong>
        <p>{{ keyword ? '换一个关键词再试试。' : '点击右上角「新增歌手」开始建立你的歌手库。' }}</p>
      </div>

      <Pager v-if="!loading && total > 0" :page="page" :size="size" :total="total" @change="changePage" />
    </div>

    <BaseModal
      v-model="dialogVisible"
      size="md"
      :eyebrow="editingId ? 'EDIT ARTIST' : 'NEW ARTIST'"
      :title="editingId ? '编辑歌手' : '新增歌手'"
      :subtitle="editingId ? `正在编辑 #${editingId} 的歌手资料。` : '填写歌手名称、头像与简介。'"
    >
      <form class="form-stack" @submit.prevent="submitForm">
        <label class="form-field">
          <span>歌手名<em>*</em></span>
          <input v-model="form.name" class="form-control" maxlength="100" placeholder="请输入歌手名" />
        </label>

        <div class="form-field">
          <span>头像地址</span>
          <UploadField v-model="form.avatar" type="image" button-text="上传头像" placeholder="选填，留空时会生成专属渐变头像" />
        </div>

        <label class="form-field">
          <span>简介</span>
          <textarea
            v-model="form.intro"
            class="form-control"
            rows="4"
            maxlength="500"
            placeholder="选填，简单介绍歌手的风格与经历"
          ></textarea>
        </label>
      </form>

      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="submitForm">
          <span v-if="saving" class="spinner"></span>
          {{ saving ? '保存中…' : '保存歌手' }}
        </button>
      </template>
    </BaseModal>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { adminApi } from '@/api/admin'
import { useUiStore } from '@/stores/ui'
import BaseModal from '../../components/BaseModal.vue'
import CoverArt from '../../components/CoverArt.vue'
import Icon from '../../components/Icon.vue'
import Pager from '../../components/Pager.vue'
import UploadField from '../../components/UploadField.vue'
import { formatDateTime } from '../../utils/format'

const ui = useUiStore()

const loading = ref(true)
const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const keyword = ref('')

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const form = reactive({ name: '', avatar: '', intro: '' })

async function fetchArtists() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const res = await adminApi.artists(params)
    records.value = res?.records || []
    total.value = res?.total || 0
  } catch (e) {
    records.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  fetchArtists()
}

function resetSearch() {
  keyword.value = ''
  handleSearch()
}

function changePage(target) {
  page.value = target
  fetchArtists()
}

function openCreate() {
  editingId.value = null
  form.name = ''
  form.avatar = ''
  form.intro = ''
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  form.name = row.name || ''
  form.avatar = row.avatar || ''
  form.intro = row.intro || ''
  dialogVisible.value = true
}

async function submitForm() {
  if (saving.value) return
  if (!form.name.trim()) {
    ui.warning('请输入歌手名')
    return
  }
  const payload = {
    name: form.name.trim(),
    avatar: form.avatar.trim(),
    intro: form.intro.trim()
  }
  saving.value = true
  try {
    if (editingId.value) {
      await adminApi.updateArtist(editingId.value, payload)
      ui.success('歌手资料已更新')
    } else {
      await adminApi.createArtist(payload)
      ui.success('歌手已创建')
      page.value = 1
    }
    dialogVisible.value = false
    await fetchArtists()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function removeArtist(row) {
  const ok = await ui.ask({
    title: '删除歌手',
    message: `确定删除歌手「${row.name}」吗？该操作不可恢复，关联的歌曲与专辑可能需要重新归属。`,
    confirmText: '删除歌手',
    cancelText: '取消',
    danger: true
  })
  if (!ok) return
  try {
    await adminApi.deleteArtist(row.id)
    ui.success('歌手已删除')
    if (records.value.length === 1 && page.value > 1) page.value -= 1
    await fetchArtists()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(fetchArtists)
</script>

<style scoped>
.s-page-head h1 em {
  font-family: var(--font-serif);
  font-style: italic;
  font-weight: 500;
  color: #7f9a3c;
}

.form-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.s-input[type='search'] {
  appearance: none;
}
</style>
