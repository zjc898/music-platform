<template>
  <div class="s-page">
    <div class="s-page-head">
      <div>
        <span class="s-kicker">USERS · 用户管理</span>
        <h1>社区里的每一位听众<em>.</em></h1>
        <p>查看平台注册用户，并控制账号的启用 / 禁用状态。管理员账号与当前登录账号受保护，不可禁用。</p>
      </div>
      <div class="s-head-actions">
        <button type="button" class="s-btn s-btn-line" @click="fetchUsers">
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
            placeholder="搜索用户名 / 昵称"
            @keyup.enter="handleSearch"
          />
        </div>
        <select v-model="filters.role" class="s-select" aria-label="按角色筛选" @change="handleSearch">
          <option value="">全部角色</option>
          <option value="ADMIN">管理员</option>
          <option value="MUSICIAN">认证音乐人</option>
          <option value="USER">普通用户</option>
          <option value="GUEST">游客</option>
        </select>
        <select v-model="filters.status" class="s-select" aria-label="按状态筛选" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="ACTIVE">正常</option>
          <option value="DISABLED">已禁用</option>
        </select>
        <button type="button" class="s-btn s-btn-dark s-btn-sm" @click="handleSearch">查询</button>
        <button type="button" class="s-btn s-btn-line s-btn-sm" @click="resetFilters">重置</button>
        <span class="s-toolbar-spacer"></span>
        <span class="s-toolbar-meta">共 {{ total }} 位用户</span>
      </div>

      <div class="s-table-wrap">
        <table class="s-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>用户</th>
              <th>角色</th>
              <th>状态</th>
              <th>注册时间</th>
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
                    <span class="s-entity-art is-round">
                      <CoverArt :src="row.avatar" :title="row.nickname || row.username" :seed="`user-${row.id}`" kind="artist" :radius="0" />
                    </span>
                    <span class="s-entity-copy">
                      <strong>{{ row.nickname || row.username }}<span v-if="row.id === auth.user?.id" class="self-tag">你</span></strong>
                      <small>@{{ row.username }}</small>
                    </span>
                  </div>
                </td>
                <td>
                  <span class="s-badge" :class="roleBadgeClass(row.role)">
                    {{ roleLabel(row.role) }}
                  </span>
                </td>
                <td>
                  <span class="s-badge" :class="row.status === 'ACTIVE' ? 'is-lime' : 'is-red'">
                    {{ row.status === 'ACTIVE' ? '正常' : '已禁用' }}
                  </span>
                </td>
                <td class="s-num">{{ formatDateTime(row.createdAt) }}</td>
                <td class="s-col-actions">
                  <div class="s-actions">
                    <button
                      v-if="row.role !== 'ADMIN' && row.id !== auth.user?.id"
                      type="button"
                      class="s-link-btn"
                      :class="row.status === 'ACTIVE' ? 'is-danger' : 'is-positive'"
                      @click="toggleStatus(row)"
                    >
                      {{ row.status === 'ACTIVE' ? '禁用账号' : '启用账号' }}
                    </button>
                    <span v-else class="protected-tip">受保护</span>
                  </div>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>

      <div v-if="!loading && !records.length" class="s-empty">
        <span class="s-empty-icon"><Icon name="users" :size="24" /></span>
        <strong>{{ filters.keyword || filters.role || filters.status ? '没有符合条件的用户' : '还没有注册用户' }}</strong>
        <p>{{ filters.keyword || filters.role || filters.status ? '试试调整关键词或筛选条件。' : '新用户注册后会出现在这里。' }}</p>
      </div>

      <Pager v-if="!loading && total > 0" :page="page" :size="size" :total="total" @change="changePage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { adminApi } from '@/api/admin'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
import CoverArt from '../../components/CoverArt.vue'
import Icon from '../../components/Icon.vue'
import Pager from '../../components/Pager.vue'
import { formatDateTime } from '../../utils/format'

const auth = useAuthStore()
const ui = useUiStore()

const loading = ref(true)
const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const filters = reactive({ keyword: '', role: '', status: '' })

function roleLabel(role) {
  switch (role) {
    case 'ADMIN':
      return '管理员'
    case 'MUSICIAN':
      return '认证音乐人'
    case 'GUEST':
      return '游客'
    default:
      return '普通用户'
  }
}

function roleBadgeClass(role) {
  switch (role) {
    case 'ADMIN':
      return 'is-blue'
    case 'MUSICIAN':
      return 'is-green'
    case 'GUEST':
      return 'is-orange'
    default:
      return 'is-gray'
  }
}

async function fetchUsers() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.role) params.role = filters.role
    if (filters.status) params.status = filters.status
    const res = await adminApi.users(params)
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
  fetchUsers()
}

function resetFilters() {
  filters.keyword = ''
  filters.role = ''
  filters.status = ''
  handleSearch()
}

function changePage(target) {
  page.value = target
  fetchUsers()
}

async function toggleStatus(row) {
  const nextStatus = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  const actionText = nextStatus === 'ACTIVE' ? '启用' : '禁用'
  const ok = await ui.ask({
    title: `${actionText}账号`,
    message: `确定${actionText}用户「${row.nickname || row.username}」的账号吗？${nextStatus === 'DISABLED' ? '禁用后该用户将无法登录平台。' : ''}`,
    confirmText: `${actionText}账号`,
    cancelText: '取消',
    danger: nextStatus === 'DISABLED'
  })
  if (!ok) return
  try {
    await adminApi.updateUserStatus(row.id, nextStatus)
    ui.success(`已${actionText}「${row.nickname || row.username}」的账号`)
    await fetchUsers()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(fetchUsers)
</script>

<style scoped>
.s-page-head h1 em {
  font-family: var(--font-serif);
  font-style: italic;
  font-weight: 500;
  color: #7f9a3c;
}

.self-tag {
  display: inline-flex;
  align-items: center;
  height: 18px;
  padding: 0 6px;
  margin-left: 6px;
  border-radius: 999px;
  background: #e8f9bd;
  color: #3c560c;
  font-size: 9.5px;
  font-weight: 750;
  vertical-align: 1px;
}

.protected-tip {
  font-size: 11.5px;
  color: #a09c91;
  padding-right: 8px;
}

.s-input[type='search'] {
  appearance: none;
}
</style>
