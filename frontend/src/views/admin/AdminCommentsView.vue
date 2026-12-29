<template>
  <div class="s-page">
    <div class="s-page-head">
      <div>
        <span class="s-kicker">COMMENTS · 评论审核</span>
        <h1>让讨论保持清澈<em>.</em></h1>
        <p>管理用户评论，支持通过、拒绝与删除。新评论会立即展示，你可以随时拒绝不当内容或将其删除。</p>
      </div>
      <div class="s-head-actions">
        <button type="button" class="s-btn s-btn-line" @click="fetchComments">
          <Icon name="repeat" :size="15" />
          刷新列表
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
            placeholder="搜索评论内容 / 用户名"
            style="width: 268px"
            @keyup.enter="handleSearch"
          />
        </div>
        <select v-model="filters.status" class="s-select" aria-label="按状态筛选" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="PENDING">待审核</option>
          <option value="APPROVED">已通过</option>
          <option value="REJECTED">已拒绝</option>
        </select>
        <button type="button" class="s-btn s-btn-dark s-btn-sm" @click="handleSearch">查询</button>
        <button type="button" class="s-btn s-btn-line s-btn-sm" @click="resetFilters">重置</button>
        <span class="s-toolbar-spacer"></span>
        <span class="s-toolbar-meta">共 {{ total }} 条评论</span>
      </div>

      <div class="s-table-wrap">
        <table class="s-table comments-table">
          <thead>
            <tr>
              <th>评论内容</th>
              <th>用户</th>
              <th>歌曲</th>
              <th>状态</th>
              <th>发布时间</th>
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
                <td>
                  <div class="comment-cell">
                    <p>{{ row.content }}</p>
                    <small>#{{ row.id }}</small>
                  </div>
                </td>
                <td>
                  <div class="user-cell">
                    <strong>{{ row.nickname || row.username || '匿名听众' }}</strong>
                    <span v-if="row.username">@{{ row.username }}</span>
                  </div>
                </td>
                <td>
                  <span class="song-cell">{{ row.songTitle || '未知歌曲' }}</span>
                </td>
                <td>
                  <span class="s-badge" :class="statusClass(row.status)">{{ statusLabel(row.status) }}</span>
                </td>
                <td class="s-num">{{ formatDateTime(row.createdAt) }}</td>
                <td class="s-col-actions">
                  <div class="s-actions">
                    <button
                      v-if="row.status !== 'APPROVED'"
                      type="button"
                      class="s-link-btn is-positive"
                      @click="audit(row, 'APPROVED')"
                    >
                      通过
                    </button>
                    <button
                      v-if="row.status !== 'REJECTED'"
                      type="button"
                      class="s-link-btn"
                      @click="audit(row, 'REJECTED')"
                    >
                      拒绝
                    </button>
                    <button type="button" class="s-link-btn is-danger" @click="removeComment(row)">删除</button>
                  </div>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>

      <div v-if="!loading && !records.length" class="s-empty">
        <span class="s-empty-icon"><Icon name="comment" :size="24" /></span>
        <strong>{{ filters.keyword || filters.status ? '没有符合条件的评论' : '还没有任何评论' }}</strong>
        <p>{{ filters.keyword || filters.status ? '试试调整关键词或状态筛选。' : '当听众在歌曲详情页发表评论后，会出现在这里供你审核。' }}</p>
      </div>

      <Pager v-if="!loading && total > 0" :page="page" :size="size" :total="total" @change="changePage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { adminApi } from '@/api/admin'
import { useUiStore } from '@/stores/ui'
import Icon from '../../components/Icon.vue'
import Pager from '../../components/Pager.vue'
import { formatDateTime } from '../../utils/format'

const ui = useUiStore()

const loading = ref(true)
const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const filters = reactive({ keyword: '', status: '' })

function statusLabel(status) {
  if (status === 'APPROVED') return '已通过'
  if (status === 'REJECTED') return '已拒绝'
  return '待审核'
}

function statusClass(status) {
  if (status === 'APPROVED') return 'is-green'
  if (status === 'REJECTED') return 'is-red'
  return 'is-orange'
}

async function fetchComments() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.status) params.status = filters.status
    const res = await adminApi.comments(params)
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
  fetchComments()
}

function resetFilters() {
  filters.keyword = ''
  filters.status = ''
  handleSearch()
}

function changePage(target) {
  page.value = target
  fetchComments()
}

async function audit(row, status) {
  try {
    await adminApi.auditComment(row.id, status)
    ui.success(status === 'APPROVED' ? '评论已通过，现已在歌曲页公开展示' : '评论已拒绝')
    await fetchComments()
  } catch (e) {
    // 拦截器已提示
  }
}

async function removeComment(row) {
  const ok = await ui.ask({
    title: '删除评论',
    message: `确定删除 ${row.nickname || row.username || '该用户'} 的这条评论吗？删除后无法恢复。`,
    confirmText: '删除评论',
    cancelText: '取消',
    danger: true
  })
  if (!ok) return
  try {
    await adminApi.deleteComment(row.id)
    ui.success('评论已删除')
    if (records.value.length === 1 && page.value > 1) page.value -= 1
    await fetchComments()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(fetchComments)
</script>

<style scoped>
.s-page-head h1 em {
  font-family: var(--font-serif);
  font-style: italic;
  font-weight: 500;
  color: #7f9a3c;
}

.comments-table {
  min-width: 840px;
}

.comment-cell {
  max-width: 400px;
}

.comment-cell p {
  margin: 0;
  color: #3b404d;
  font-size: 12.5px;
  line-height: 1.65;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
}

.comment-cell small {
  display: inline-block;
  margin-top: 3px;
  font-size: 10.5px;
  color: #a09c91;
}

.user-cell {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 90px;
}

.user-cell strong {
  font-size: 12.5px;
  font-weight: 700;
  color: var(--ink);
  white-space: nowrap;
}

.user-cell span {
  font-size: 11px;
  color: #8a867b;
}

.song-cell {
  display: inline-block;
  max-width: 130px;
  font-size: 12.5px;
  color: #343946;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: middle;
}

.s-input[type='search'] {
  appearance: none;
}
</style>
