<template>
  <div class="s-page">
    <div class="s-page-head">
      <div>
        <span class="s-kicker">BANNERS · 轮播图管理</span>
        <h1>首页的门面担当<em>.</em></h1>
        <p>维护首页顶部轮播图，可设置跳转目标（歌曲详情或外部链接），通过排序值控制展示顺序，越小越靠前。</p>
      </div>
      <div class="s-head-actions">
        <button type="button" class="s-btn s-btn-dark" @click="openCreate">
          <Icon name="plus" :size="15" />
          新增轮播图
        </button>
      </div>
    </div>

    <div class="s-card">
      <div class="s-toolbar">
        <span class="s-toolbar-spacer"></span>
        <span class="s-toolbar-meta">共 {{ banners.length }} 张轮播图</span>
      </div>

      <div class="s-table-wrap">
        <table class="s-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>图片</th>
              <th>标题</th>
              <th>跳转</th>
              <th>排序</th>
              <th>状态</th>
              <th class="s-col-actions">操作</th>
            </tr>
          </thead>
          <tbody>
            <template v-if="loading">
              <tr v-for="n in 4" :key="n">
                <td colspan="7">
                  <div class="skeleton" style="height: 48px; border-radius: 12px"></div>
                </td>
              </tr>
            </template>

            <template v-else>
              <tr v-for="row in banners" :key="row.id">
                <td class="s-id">#{{ row.id }}</td>
                <td>
                  <img class="banner-thumb" :src="resolveAssetUrl(row.imageUrl)" :alt="row.title || '轮播图'" />
                </td>
                <td>
                  <strong>{{ row.title || '（无标题）' }}</strong>
                </td>
                <td>
                  <span class="s-truncate">{{ linkLabel(row) }}</span>
                </td>
                <td class="s-num">{{ row.sort }}</td>
                <td>
                  <span class="status-pill" :class="row.status === 'ON' ? 'is-on' : 'is-off'">
                    {{ row.status === 'ON' ? '启用' : '停用' }}
                  </span>
                </td>
                <td class="s-col-actions">
                  <div class="s-actions">
                    <button type="button" class="s-link-btn" @click="toggleStatus(row)">
                      {{ row.status === 'ON' ? '停用' : '启用' }}
                    </button>
                    <button type="button" class="s-link-btn" @click="openEdit(row)">编辑</button>
                    <button type="button" class="s-link-btn is-danger" @click="removeBanner(row)">删除</button>
                  </div>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>

      <div v-if="!loading && !banners.length" class="s-empty">
        <span class="s-empty-icon"><Icon name="sparkle" :size="24" /></span>
        <strong>还没有轮播图</strong>
        <p>点击右上角「新增轮播图」为首页配置第一张轮播图。</p>
      </div>
    </div>

    <BaseModal
      v-model="dialogVisible"
      size="md"
      :eyebrow="editingId ? 'EDIT BANNER' : 'NEW BANNER'"
      :title="editingId ? '编辑轮播图' : '新增轮播图'"
      :subtitle="editingId ? `正在编辑 #${editingId} 的轮播图。` : '配置首页轮播图的图片与跳转目标。'"
    >
      <form class="form-stack" @submit.prevent="submitForm">
        <label class="form-field">
          <span>标题</span>
          <input
            v-model="form.title"
            class="form-control"
            maxlength="100"
            placeholder="选填，展示在轮播图上方的文字"
          />
        </label>

        <div class="form-field">
          <span>图片地址<em>*</em></span>
          <UploadField
            v-model="form.imageUrl"
            type="image"
            button-text="上传图片"
            placeholder="必填，输入或上传图片"
          />
        </div>

        <label class="form-field">
          <span>跳转类型</span>
          <select v-model="form.linkType" class="form-control">
            <option value="NONE">不跳转</option>
            <option value="SONG">歌曲详情</option>
            <option value="URL">外部链接</option>
          </select>
        </label>

        <label v-if="form.linkType === 'SONG'" class="form-field">
          <span>关联歌曲<em>*</em></span>
          <select v-model="form.linkId" class="form-control">
            <option :value="null" disabled>请选择歌曲</option>
            <option v-for="song in songs" :key="song.id" :value="song.id">
              #{{ song.id }} · {{ song.title }}
            </option>
          </select>
        </label>

        <label v-if="form.linkType === 'URL'" class="form-field">
          <span>外部链接<em>*</em></span>
          <input
            v-model="form.linkUrl"
            class="form-control"
            maxlength="255"
            placeholder="https://example.com"
          />
        </label>

        <div class="form-row">
          <label class="form-field">
            <span>排序值</span>
            <input
              v-model.number="form.sort"
              class="form-control"
              type="number"
              min="0"
              placeholder="越小越靠前"
            />
          </label>
          <label class="form-field">
            <span>状态</span>
            <select v-model="form.status" class="form-control">
              <option value="ON">启用</option>
              <option value="OFF">停用</option>
            </select>
          </label>
        </div>
      </form>

      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="submitForm">
          <span v-if="saving" class="spinner"></span>
          {{ saving ? '保存中…' : '保存轮播图' }}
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
import Icon from '../../components/Icon.vue'
import UploadField from '../../components/UploadField.vue'
import { resolveAssetUrl } from '../../utils/format'

const ui = useUiStore()

const loading = ref(true)
const banners = ref([])
const songs = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const form = reactive({
  title: '',
  imageUrl: '',
  linkType: 'NONE',
  linkId: null,
  linkUrl: '',
  sort: 0,
  status: 'ON'
})

async function fetchBanners() {
  loading.value = true
  try {
    banners.value = (await adminApi.banners()) || []
  } catch (e) {
    banners.value = []
  } finally {
    loading.value = false
  }
}

async function fetchSongs() {
  try {
    const res = await adminApi.songs({ page: 1, size: 500 })
    songs.value = res?.records || []
  } catch (e) {
    songs.value = []
  }
}

function linkLabel(row) {
  if (row.linkType === 'SONG') return `歌曲 #${row.linkId}`
  if (row.linkType === 'URL') return row.linkUrl || '外部链接'
  return '不跳转'
}

function resetForm() {
  form.title = ''
  form.imageUrl = ''
  form.linkType = 'NONE'
  form.linkId = null
  form.linkUrl = ''
  form.sort = 0
  form.status = 'ON'
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  form.title = row.title || ''
  form.imageUrl = row.imageUrl || ''
  form.linkType = row.linkType || 'NONE'
  form.linkId = row.linkId ?? null
  form.linkUrl = row.linkUrl || ''
  form.sort = row.sort ?? 0
  form.status = row.status || 'ON'
  dialogVisible.value = true
}

function buildPayload() {
  return {
    title: form.title.trim(),
    imageUrl: form.imageUrl.trim(),
    linkType: form.linkType,
    linkId: form.linkType === 'SONG' ? form.linkId : null,
    linkUrl: form.linkType === 'URL' ? form.linkUrl.trim() : '',
    sort: form.sort ?? 0,
    status: form.status
  }
}

async function submitForm() {
  if (saving.value) return
  if (!form.imageUrl.trim()) {
    ui.warning('请填写或上传图片地址')
    return
  }
  if (form.linkType === 'SONG' && !form.linkId) {
    ui.warning('请选择关联歌曲')
    return
  }
  if (form.linkType === 'URL' && !form.linkUrl.trim()) {
    ui.warning('请填写外部链接')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await adminApi.updateBanner(editingId.value, buildPayload())
      ui.success('轮播图已更新')
    } else {
      await adminApi.createBanner(buildPayload())
      ui.success('轮播图已创建')
    }
    dialogVisible.value = false
    await fetchBanners()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const next = row.status === 'ON' ? 'OFF' : 'ON'
  try {
    await adminApi.updateBanner(row.id, {
      title: row.title || '',
      imageUrl: row.imageUrl || '',
      linkType: row.linkType || 'NONE',
      linkId: row.linkId ?? null,
      linkUrl: row.linkUrl || '',
      sort: row.sort ?? 0,
      status: next
    })
    ui.success(next === 'ON' ? '已启用' : '已停用')
    await fetchBanners()
  } catch (e) {
    // 拦截器已提示
  }
}

async function removeBanner(row) {
  const ok = await ui.ask({
    title: '删除轮播图',
    message: `确定删除轮播图「${row.title || '#' + row.id}」吗？该操作不可恢复。`,
    confirmText: '删除',
    cancelText: '取消',
    danger: true
  })
  if (!ok) return
  try {
    await adminApi.deleteBanner(row.id)
    ui.success('轮播图已删除')
    await fetchBanners()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(() => {
  fetchBanners()
  fetchSongs()
})
</script>

<style scoped>
.s-page-head h1 em {
  font-family: var(--font-serif);
  font-style: italic;
  font-weight: 500;
  color: #7f9a3c;
}

.banner-thumb {
  display: block;
  width: 92px;
  height: 50px;
  object-fit: cover;
  border-radius: 10px;
  background: rgba(18, 20, 26, 0.06);
}

.status-pill {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 650;
}

.status-pill.is-on {
  color: #2f6b12;
  background: rgba(103, 167, 43, 0.14);
}

.status-pill.is-off {
  color: #8d897e;
  background: rgba(18, 20, 26, 0.08);
}

.form-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}
</style>
