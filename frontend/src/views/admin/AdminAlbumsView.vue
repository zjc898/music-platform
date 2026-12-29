<template>
  <div class="s-page">
    <div class="s-page-head">
      <div>
        <span class="s-kicker">ALBUMS · 专辑管理</span>
        <h1>唱片架的主理人<em>.</em></h1>
        <p>维护专辑名称、所属歌手、封面与发行日期。专辑封面会同时用于专辑卡片与推荐位展示。</p>
      </div>
      <div class="s-head-actions">
        <button type="button" class="s-btn s-btn-dark" @click="openCreate">
          <Icon name="plus" :size="15" />
          新增专辑
        </button>
      </div>
    </div>

    <div class="s-card">
      <div class="s-toolbar">
        <div class="s-search-wrap">
          <Icon name="search" :size="16" />
          <input
            v-model="filters.keyword"
            class="s-input"
            type="search"
            placeholder="搜索专辑名"
            @keyup.enter="handleSearch"
          />
        </div>
        <select v-model="filters.artistId" class="s-select" aria-label="按歌手筛选" @change="handleSearch">
          <option value="">全部歌手</option>
          <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
        </select>
        <button type="button" class="s-btn s-btn-dark s-btn-sm" @click="handleSearch">查询</button>
        <button type="button" class="s-btn s-btn-line s-btn-sm" @click="resetFilters">重置</button>
        <span class="s-toolbar-spacer"></span>
        <span class="s-toolbar-meta">共 {{ total }} 张专辑</span>
      </div>

      <div class="s-table-wrap">
        <table class="s-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>专辑</th>
              <th>歌手</th>
              <th>发行日期</th>
              <th>创建时间</th>
              <th class="s-col-actions">操作</th>
            </tr>
          </thead>
          <tbody>
            <template v-if="loading">
              <tr v-for="n in 5" :key="n">
                <td colspan="6"><div class="skeleton" style="height: 42px; border-radius: 12px"></div></td>
              </tr>
            </template>

            <template v-else>
              <tr v-for="row in records" :key="row.id">
                <td class="s-id">#{{ row.id }}</td>
                <td>
                  <div class="s-entity">
                    <span class="s-entity-art">
                      <CoverArt :src="row.coverUrl" :title="row.title" :seed="`album-${row.id}`" kind="album" :radius="0" />
                    </span>
                    <span class="s-entity-copy">
                      <strong>{{ row.title }}</strong>
                      <small>ALBUM · {{ formatYear(row.releaseDate) }}</small>
                    </span>
                  </div>
                </td>
                <td>{{ row.artistName || '—' }}</td>
                <td class="s-num">{{ formatDate(row.releaseDate) }}</td>
                <td class="s-num">{{ formatDateTime(row.createdAt) }}</td>
                <td class="s-col-actions">
                  <div class="s-actions">
                    <button type="button" class="s-link-btn" @click="openEdit(row)">编辑</button>
                    <button type="button" class="s-link-btn is-danger" @click="removeAlbum(row)">删除</button>
                  </div>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>

      <div v-if="!loading && !records.length" class="s-empty">
        <span class="s-empty-icon"><Icon name="album" :size="24" /></span>
        <strong>{{ filters.keyword || filters.artistId ? '没有符合条件的专辑' : '唱片架还是空的' }}</strong>
        <p>{{ filters.keyword || filters.artistId ? '试试调整关键词或歌手筛选。' : '点击右上角「新增专辑」上架第一张唱片。' }}</p>
      </div>

      <Pager v-if="!loading && total > 0" :page="page" :size="size" :total="total" @change="changePage" />
    </div>

    <BaseModal
      v-model="dialogVisible"
      size="md"
      :eyebrow="editingId ? 'EDIT ALBUM' : 'NEW ALBUM'"
      :title="editingId ? '编辑专辑' : '新增专辑'"
      :subtitle="editingId ? `正在编辑 #${editingId} 的专辑信息。` : '填写专辑信息，并上传封面图片。'"
    >
      <form class="form-stack" @submit.prevent="submitForm">
        <label class="form-field">
          <span>专辑名<em>*</em></span>
          <input v-model="form.title" class="form-control" maxlength="100" placeholder="请输入专辑名" />
        </label>

        <label class="form-field">
          <span>歌手</span>
          <select v-model="form.artistId" class="form-control">
            <option :value="null">未指定歌手</option>
            <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
          </select>
        </label>

        <div class="form-field">
          <span>封面地址</span>
          <UploadField v-model="form.coverUrl" type="image" button-text="上传封面" placeholder="选填，留空时会自动生成程序化封面" />
        </div>

        <label class="form-field">
          <span>发行日期</span>
          <input v-model="form.releaseDate" class="form-control date-control" type="date" />
        </label>
      </form>

      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="submitForm">
          <span v-if="saving" class="spinner"></span>
          {{ saving ? '保存中…' : '保存专辑' }}
        </button>
      </template>
    </BaseModal>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { adminApi } from '@/api/admin'
import { publicApi } from '@/api/public'
import { useUiStore } from '@/stores/ui'
import BaseModal from '../../components/BaseModal.vue'
import CoverArt from '../../components/CoverArt.vue'
import Icon from '../../components/Icon.vue'
import Pager from '../../components/Pager.vue'
import UploadField from '../../components/UploadField.vue'
import { formatDate, formatDateTime, formatYear } from '../../utils/format'

const ui = useUiStore()

const loading = ref(true)
const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const artists = ref([])
const filters = reactive({ keyword: '', artistId: '' })

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const form = reactive({ title: '', artistId: null, coverUrl: '', releaseDate: '' })

async function fetchAlbums() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.artistId) params.artistId = filters.artistId
    const res = await adminApi.albums(params)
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
  fetchAlbums()
}

function resetFilters() {
  filters.keyword = ''
  filters.artistId = ''
  handleSearch()
}

function changePage(target) {
  page.value = target
  fetchAlbums()
}

function openCreate() {
  editingId.value = null
  form.title = ''
  form.artistId = null
  form.coverUrl = ''
  form.releaseDate = ''
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  form.title = row.title || ''
  form.artistId = row.artistId ?? null
  form.coverUrl = row.coverUrl || ''
  form.releaseDate = row.releaseDate ? String(row.releaseDate).slice(0, 10) : ''
  dialogVisible.value = true
}

async function submitForm() {
  if (saving.value) return
  if (!form.title.trim()) {
    ui.warning('请输入专辑名')
    return
  }
  const payload = {
    title: form.title.trim(),
    artistId: form.artistId || null,
    coverUrl: form.coverUrl.trim(),
    releaseDate: form.releaseDate || null
  }
  saving.value = true
  try {
    if (editingId.value) {
      await adminApi.updateAlbum(editingId.value, payload)
      ui.success('专辑已更新')
    } else {
      await adminApi.createAlbum(payload)
      ui.success('专辑已创建')
      page.value = 1
    }
    dialogVisible.value = false
    await fetchAlbums()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function removeAlbum(row) {
  const ok = await ui.ask({
    title: '删除专辑',
    message: `确定删除专辑《${row.title}》吗？该操作不可恢复，专辑下的歌曲可能需要重新归属。`,
    confirmText: '删除专辑',
    cancelText: '取消',
    danger: true
  })
  if (!ok) return
  try {
    await adminApi.deleteAlbum(row.id)
    ui.success('专辑已删除')
    if (records.value.length === 1 && page.value > 1) page.value -= 1
    await fetchAlbums()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(async () => {
  try {
    artists.value = (await publicApi.artists()) || []
  } catch (e) {
    // 拦截器已提示
  }
  fetchAlbums()
})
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

.date-control {
  color-scheme: dark;
}

.s-input[type='search'] {
  appearance: none;
}
</style>
