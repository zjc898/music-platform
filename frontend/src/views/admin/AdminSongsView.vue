<template>
  <div class="s-page">
    <div class="s-page-head">
      <div>
        <span class="s-kicker">TRACKS · 歌曲管理</span>
        <h1>曲库里的每一首歌<em>.</em></h1>
        <p>维护歌曲信息与上下架状态，上传音频和封面文件。下架的歌曲不会出现在前台曲库中。</p>
      </div>
      <div class="s-head-actions">
        <button type="button" class="s-btn s-btn-dark" @click="openCreate">
          <Icon name="plus" :size="15" />
          新增歌曲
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
            placeholder="搜索歌名 / 歌手"
            @keyup.enter="handleSearch"
          />
        </div>
        <select v-model="filters.genre" class="s-select" aria-label="按流派筛选" @change="handleSearch">
          <option value="">全部流派</option>
          <option v-for="g in genres" :key="g" :value="g">{{ g }}</option>
        </select>
        <select v-model="filters.status" class="s-select" aria-label="按状态筛选" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="ON">已上架</option>
          <option value="OFF">已下架</option>
        </select>
        <button type="button" class="s-btn s-btn-dark s-btn-sm" @click="handleSearch">查询</button>
        <button type="button" class="s-btn s-btn-line s-btn-sm" @click="resetFilters">重置</button>
        <span class="s-toolbar-spacer"></span>
        <span class="s-toolbar-meta">共 {{ total }} 首歌曲</span>
      </div>

      <div class="s-table-wrap">
        <table class="s-table">
          <thead>
            <tr>
              <th>歌曲</th>
              <th>歌手</th>
              <th>专辑</th>
              <th>流派</th>
              <th>时长</th>
              <th>播放量</th>
              <th>状态</th>
              <th class="s-col-actions">操作</th>
            </tr>
          </thead>
          <tbody>
            <template v-if="loading">
              <tr v-for="n in 5" :key="n">
                <td colspan="8"><div class="skeleton" style="height: 42px; border-radius: 12px"></div></td>
              </tr>
            </template>

            <template v-else>
              <tr v-for="row in records" :key="row.id">
                <td>
                  <div class="s-entity">
                    <span class="s-entity-art">
                      <CoverArt :src="row.coverUrl" :title="row.title" :seed="`song-${row.id}`" :radius="0" />
                    </span>
                    <span class="s-entity-copy">
                      <strong>{{ row.title }}</strong>
                      <small>#{{ row.id }} · {{ row.albumName || '单曲' }}</small>
                    </span>
                  </div>
                </td>
                <td>{{ row.artistName || '—' }}</td>
                <td>{{ row.albumName || '—' }}</td>
                <td>
                  <span v-if="row.genre" class="s-badge is-gray is-plain">{{ row.genre }}</span>
                  <span v-else>—</span>
                </td>
                <td class="s-num">{{ formatDuration(row.duration) }}</td>
                <td class="s-num">{{ formatCount(row.playCount) }}</td>
                <td>
                  <span class="s-badge" :class="row.status === 'ON' ? 'is-green' : 'is-gray'">
                    {{ row.status === 'ON' ? '已上架' : '已下架' }}
                  </span>
                </td>
                <td class="s-col-actions">
                  <div class="s-actions">
                    <button type="button" class="s-link-btn" @click="openEdit(row)">编辑</button>
                    <button
                      type="button"
                      class="s-link-btn"
                      :class="row.status === 'ON' ? '' : 'is-positive'"
                      @click="toggleStatus(row)"
                    >
                      {{ row.status === 'ON' ? '下架' : '上架' }}
                    </button>
                    <button type="button" class="s-link-btn is-danger" @click="removeSong(row)">删除</button>
                  </div>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>

      <div v-if="!loading && !records.length" class="s-empty">
        <span class="s-empty-icon"><Icon name="music" :size="24" /></span>
        <strong>{{ filters.keyword || filters.genre || filters.status ? '没有符合条件的歌曲' : '曲库还是空的' }}</strong>
        <p>{{ filters.keyword || filters.genre || filters.status ? '试试调整关键词或筛选条件。' : '点击右上角「新增歌曲」添加第一首歌。' }}</p>
      </div>

      <Pager v-if="!loading && total > 0" :page="page" :size="size" :total="total" @change="changePage" />
    </div>

    <!-- 新增 / 编辑 -->
    <BaseModal
      v-model="dialogVisible"
      size="lg"
      :eyebrow="editingId ? 'EDIT TRACK' : 'NEW TRACK'"
      :title="editingId ? '编辑歌曲' : '新增歌曲'"
      :subtitle="editingId ? `正在编辑 #${editingId}，修改后会立即同步到前台曲库。` : '填写歌曲基础信息，并上传音频与封面。'"
    >
      <form class="form-grid" @submit.prevent="submitForm">
        <label class="form-field span-2">
          <span>歌名<em>*</em></span>
          <input v-model="form.title" class="form-control" maxlength="100" placeholder="请输入歌名" />
        </label>

        <label class="form-field">
          <span>歌手</span>
          <select v-model="form.artistId" class="form-control">
            <option :value="null">未指定歌手</option>
            <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
          </select>
        </label>

        <label class="form-field">
          <span>专辑</span>
          <select v-model="form.albumId" class="form-control">
            <option :value="null">未指定专辑</option>
            <option v-for="al in albums" :key="al.id" :value="al.id">{{ al.title }}{{ al.artistName ? ` · ${al.artistName}` : '' }}</option>
          </select>
        </label>

        <label class="form-field">
          <span>流派</span>
          <input v-model="form.genre" class="form-control" maxlength="50" placeholder="如：流行 / 摇滚 / 民谣 / 欧美" />
        </label>

        <label class="form-field">
          <span>时长（秒）</span>
          <input v-model.number="form.duration" class="form-control" type="number" min="0" max="86400" placeholder="例如 269" />
        </label>

        <div class="form-field span-2">
          <span>音频地址<em>*</em></span>
          <UploadField v-model="form.fileUrl" type="audio" button-text="上传音频" placeholder="请输入音频地址，或点击右侧上传 mp3 / wav" />
        </div>

        <div class="form-field span-2">
          <span>封面地址</span>
          <UploadField v-model="form.coverUrl" type="image" button-text="上传封面" placeholder="选填，留空时会自动生成程序化封面" />
        </div>

        <label class="form-field span-2">
          <span>歌词</span>
          <textarea v-model="form.lyrics" class="form-control" rows="4" placeholder="选填，支持多行歌词"></textarea>
        </label>
      </form>

      <template #footer>
        <button type="button" class="btn btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="saving" @click="submitForm">
          <span v-if="saving" class="spinner"></span>
          {{ saving ? '保存中…' : '保存歌曲' }}
        </button>
      </template>
    </BaseModal>
  </div>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { adminApi } from '@/api/admin'
import { publicApi } from '@/api/public'
import { useUiStore } from '@/stores/ui'
import BaseModal from '../../components/BaseModal.vue'
import CoverArt from '../../components/CoverArt.vue'
import Icon from '../../components/Icon.vue'
import Pager from '../../components/Pager.vue'
import UploadField from '../../components/UploadField.vue'
import { formatCount, formatDuration } from '../../utils/format'

const ui = useUiStore()

const loading = ref(true)
const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 8

const artists = ref([])
const albums = ref([])
const genres = ref([])
const filters = reactive({ keyword: '', genre: '', status: '' })

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)

const form = reactive({
  title: '',
  artistId: null,
  albumId: null,
  genre: '',
  duration: 0,
  fileUrl: '',
  coverUrl: '',
  lyrics: ''
})

async function fetchSongs() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.genre) params.genre = filters.genre
    if (filters.status) params.status = filters.status
    const res = await adminApi.songs(params)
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
  fetchSongs()
}

function resetFilters() {
  filters.keyword = ''
  filters.genre = ''
  filters.status = ''
  handleSearch()
}

function changePage(target) {
  page.value = target
  fetchSongs()
}

function resetForm() {
  form.title = ''
  form.artistId = null
  form.albumId = null
  form.genre = ''
  form.duration = 0
  form.fileUrl = ''
  form.coverUrl = ''
  form.lyrics = ''
  editingId.value = null
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
  nextTick(() => {})
}

function openEdit(row) {
  editingId.value = row.id
  form.title = row.title || ''
  form.artistId = row.artistId ?? null
  form.albumId = row.albumId ?? null
  form.genre = row.genre || ''
  form.duration = row.duration ?? 0
  form.fileUrl = row.fileUrl || ''
  form.coverUrl = row.coverUrl || ''
  form.lyrics = row.lyrics || ''
  dialogVisible.value = true
}

async function submitForm() {
  if (saving.value) return
  if (!form.title.trim()) {
    ui.warning('请输入歌名')
    return
  }
  if (!form.fileUrl.trim()) {
    ui.warning('请上传音频或填写音频地址')
    return
  }
  const duration = Number(form.duration)
  if (!Number.isFinite(duration) || duration < 0) {
    ui.warning('时长需要是不小于 0 的数字')
    return
  }
  const payload = {
    title: form.title.trim(),
    artistId: form.artistId || null,
    albumId: form.albumId || null,
    genre: form.genre.trim(),
    duration: Math.round(duration),
    fileUrl: form.fileUrl.trim(),
    coverUrl: form.coverUrl.trim(),
    lyrics: form.lyrics || ''
  }
  saving.value = true
  try {
    if (editingId.value) {
      await adminApi.updateSong(editingId.value, payload)
      ui.success('歌曲已更新')
    } else {
      await adminApi.createSong(payload)
      ui.success('歌曲已创建')
      page.value = 1
    }
    dialogVisible.value = false
    await fetchSongs()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const nextStatus = row.status === 'ON' ? 'OFF' : 'ON'
  const actionText = nextStatus === 'ON' ? '上架' : '下架'
  const ok = await ui.ask({
    title: `${actionText}歌曲`,
    message: `确定${actionText}《${row.title}》吗？${nextStatus === 'OFF' ? '下架后前台将不再展示这首歌。' : ''}`,
    confirmText: actionText,
    cancelText: '取消',
    danger: nextStatus === 'OFF'
  })
  if (!ok) return
  try {
    await adminApi.updateSongStatus(row.id, nextStatus)
    ui.success(`已${actionText}《${row.title}》`)
    await fetchSongs()
  } catch (e) {
    // 拦截器已提示
  }
}

async function removeSong(row) {
  const ok = await ui.ask({
    title: '删除歌曲',
    message: `确定删除《${row.title}》吗？相关的收藏、评论与歌单关联也会受到影响，该操作不可恢复。`,
    confirmText: '删除歌曲',
    cancelText: '取消',
    danger: true
  })
  if (!ok) return
  try {
    await adminApi.deleteSong(row.id)
    ui.success('歌曲已删除')
    if (records.value.length === 1 && page.value > 1) page.value -= 1
    await fetchSongs()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(async () => {
  try {
    const [artistRes, albumRes, genreRes] = await Promise.all([
      publicApi.artists(),
      publicApi.albums(),
      publicApi.genres()
    ])
    artists.value = artistRes || []
    albums.value = albumRes || []
    genres.value = genreRes || []
  } catch (e) {
    // 拦截器已提示
  }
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

.s-input[type='search'] {
  appearance: none;
}
</style>
