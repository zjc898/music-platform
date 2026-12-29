<template>
  <div ref="bellRef" class="msg-bell">
    <button
      type="button"
      class="bell-btn"
      :class="{ 'is-open': open }"
      :aria-expanded="open"
      aria-haspopup="menu"
      :aria-label="unread > 0 ? `消息，${unread} 条未读` : '消息'"
      title="消息通知"
      @click="toggle"
    >
      <Icon name="bell" :size="19" />
      <Transition name="badge-pop">
        <span v-if="unread > 0" class="bell-badge" :class="{ 'is-many': unread > 99 }">
          {{ unread > 99 ? '99+' : unread }}
        </span>
      </Transition>
    </button>

    <Transition name="drop">
      <div v-if="open" class="bell-panel" role="menu" aria-label="消息通知">
        <div class="panel-head">
          <div class="panel-title">
            <span>消息通知</span>
            <small v-if="unread > 0">{{ unread }} 条未读</small>
          </div>
          <button
            v-if="unread > 0"
            type="button"
            class="read-all-btn"
            :disabled="markingAll"
            @click="markAllRead"
          >
            <Icon name="check-all" :size="14" />
            全部已读
          </button>
        </div>

        <div class="panel-body">
          <div v-if="loading && messages.length === 0" class="panel-tip">正在加载消息…</div>
          <div v-else-if="messages.length === 0" class="panel-tip">
            <Icon name="bell" :size="26" class="tip-icon" />
            <p>暂无消息</p>
            <small>音乐人审核结果、歌曲审核动态都会在这里通知你</small>
          </div>
          <template v-else>
            <button
              v-for="item in messages"
              :key="item.id"
              type="button"
              class="msg-item"
              :class="{ 'is-unread': item.isRead === 0 }"
              role="menuitem"
              @click="readMessage(item)"
            >
              <span class="msg-dot" aria-hidden="true"></span>
              <span class="msg-main">
                <span class="msg-top">
                  <strong class="msg-title">{{ item.title }}</strong>
                  <span class="msg-type" :class="`is-${(item.type || 'system').toLowerCase()}`">
                    {{ typeLabel(item.type) }}
                  </span>
                </span>
                <span class="msg-content">{{ item.content }}</span>
                <span class="msg-time">{{ formatRelativeTime(item.createdAt) }}</span>
              </span>
            </button>

            <button v-if="hasMore" type="button" class="load-more" :disabled="loading" @click="loadMore">
              {{ loading ? '加载中…' : '加载更早的消息' }}
            </button>
            <p v-else class="list-end">没有更多消息了</p>
          </template>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { userApi } from '@/api/user'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'
import { formatRelativeTime } from '@/utils/format'
import Icon from './Icon.vue'

const PAGE_SIZE = 10
const POLL_INTERVAL = 60 * 1000
const TYPE_LABELS = { SYSTEM: '系统', AUDIT: '审核', NOTICE: '公告' }

const auth = useAuthStore()
const ui = useUiStore()

const open = ref(false)
const loading = ref(false)
const markingAll = ref(false)
const messages = ref([])
const unread = ref(0)
const page = ref(1)
const pages = ref(0)
const bellRef = ref(null)

const hasMore = computed(() => page.value < pages.value)
const canUse = computed(() => auth.isLoggedIn && !auth.isGuest)

let timer = null

function typeLabel(type) {
  return TYPE_LABELS[type] || '系统'
}

function startPolling() {
  stopPolling()
  timer = window.setInterval(() => {
    if (document.visibilityState === 'visible') fetchUnread()
  }, POLL_INTERVAL)
}

function stopPolling() {
  if (timer) {
    window.clearInterval(timer)
    timer = null
  }
}

async function fetchUnread() {
  if (!canUse.value) return
  try {
    const res = await userApi.unreadMessageCount()
    unread.value = Number(res) || 0
  } catch (e) {
    // 静默失败，下次轮询会重试
  }
}

async function fetchMessages(reset = true) {
  if (!canUse.value) return
  if (reset) {
    page.value = 1
    messages.value = []
  }
  loading.value = true
  try {
    const res = await userApi.messages({ page: page.value, size: PAGE_SIZE })
    const records = res?.records || []
    messages.value = reset ? records : [...messages.value, ...records]
    pages.value = Number(res?.pages) || 0
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

function loadMore() {
  page.value += 1
  fetchMessages(false)
}

function toggle() {
  open.value = !open.value
  if (open.value) {
    fetchMessages(true)
    fetchUnread()
  }
}

async function readMessage(item) {
  if (item.isRead !== 0) return
  item.isRead = 1
  if (unread.value > 0) unread.value -= 1
  try {
    await userApi.markMessageRead(item.id)
  } catch (e) {
    item.isRead = 0
    unread.value += 1
  }
}

async function markAllRead() {
  if (markingAll.value) return
  markingAll.value = true
  try {
    await userApi.markAllMessagesRead()
    messages.value.forEach((item) => {
      item.isRead = 1
    })
    unread.value = 0
    ui.success('已全部标记为已读')
  } catch (e) {
    // 拦截器已提示
  } finally {
    markingAll.value = false
  }
}

function handlePointerDown(event) {
  if (open.value && bellRef.value && !bellRef.value.contains(event.target)) {
    open.value = false
  }
}

watch(
  () => auth.isLoggedIn,
  (loggedIn) => {
    open.value = false
    messages.value = []
    unread.value = 0
    if (loggedIn && !auth.isGuest) {
      fetchUnread()
      startPolling()
    } else {
      stopPolling()
    }
  }
)

onMounted(() => {
  document.addEventListener('pointerdown', handlePointerDown)
  if (canUse.value) {
    fetchUnread()
    startPolling()
  }
})

onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', handlePointerDown)
  stopPolling()
})
</script>

<style scoped>
.msg-bell {
  position: relative;
}

.bell-btn {
  position: relative;
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  padding: 0;
  border-radius: 12px;
  border: 1px solid transparent;
  background: transparent;
  color: var(--text-soft);
  cursor: pointer;
  transition: background 0.2s ease, border-color 0.2s ease, color 0.2s ease;
}

.bell-btn:hover,
.bell-btn.is-open {
  color: var(--text);
  background: rgba(var(--ink-rgb), 0.055);
  border-color: var(--line);
}

.bell-btn.is-open {
  color: var(--accent);
}

.bell-badge {
  position: absolute;
  top: 2px;
  right: 1px;
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  display: grid;
  place-items: center;
  border-radius: 999px;
  background: #ff5c38;
  color: #fff;
  font-size: 9.5px;
  font-weight: 800;
  line-height: 1;
  box-shadow: 0 2px 8px rgba(255, 92, 56, 0.45);
  pointer-events: none;
}

.bell-badge.is-many {
  padding: 0 5px;
}

.badge-pop-enter-active,
.badge-pop-leave-active {
  transition: transform 0.22s var(--ease), opacity 0.18s ease;
}

.badge-pop-enter-from,
.badge-pop-leave-to {
  opacity: 0;
  transform: scale(0.4);
}

.bell-panel {
  position: absolute;
  top: calc(100% + 10px);
  right: 0;
  width: 348px;
  border-radius: 20px;
  background: rgba(var(--surface-rgb), 0.98);
  border: 1px solid rgba(var(--ink-rgb), 0.11);
  box-shadow: 0 28px 70px rgba(var(--shadow-rgb), 0.55);
  -webkit-backdrop-filter: blur(22px);
  backdrop-filter: blur(22px);
  z-index: 120;
  overflow: hidden;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px 12px;
  border-bottom: 1px solid var(--line);
}

.panel-title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 14px;
  font-weight: 700;
}

.panel-title small {
  font-size: 11px;
  font-weight: 600;
  color: #ff5c38;
}

.read-all-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 28px;
  padding: 0 10px;
  border: 0;
  border-radius: 999px;
  background: rgba(var(--lime-rgb), 0.12);
  color: var(--accent);
  font-family: inherit;
  font-size: 11.5px;
  font-weight: 650;
  cursor: pointer;
  transition: background 0.18s ease;
}

.read-all-btn:hover:not(:disabled) {
  background: rgba(var(--lime-rgb), 0.2);
}

.read-all-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.panel-body {
  max-height: 420px;
  overflow-y: auto;
  padding: 6px;
}

.panel-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 34px 20px;
  color: var(--muted);
  font-size: 13px;
  text-align: center;
}

.panel-tip .tip-icon {
  opacity: 0.4;
  margin-bottom: 4px;
}

.panel-tip small {
  font-size: 11.5px;
  color: var(--dim);
  line-height: 1.7;
}

.msg-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  width: 100%;
  padding: 11px 12px;
  border: 0;
  border-radius: 14px;
  background: transparent;
  color: var(--text-soft);
  font-family: inherit;
  text-align: left;
  cursor: pointer;
  transition: background 0.18s ease;
}

.msg-item:hover {
  background: rgba(var(--ink-rgb), 0.055);
}

.msg-item.is-unread {
  background: rgba(var(--lime-rgb), 0.06);
}

.msg-item.is-unread:hover {
  background: rgba(var(--lime-rgb), 0.1);
}

.msg-dot {
  flex-shrink: 0;
  width: 7px;
  height: 7px;
  margin-top: 7px;
  border-radius: 50%;
  background: transparent;
}

.msg-item.is-unread .msg-dot {
  background: #ff5c38;
  box-shadow: 0 0 0 3px rgba(255, 92, 56, 0.16);
}

.msg-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.msg-top {
  display: flex;
  align-items: center;
  gap: 8px;
}

.msg-title {
  flex: 1;
  min-width: 0;
  font-size: 13px;
  font-weight: 650;
  color: var(--text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.msg-item.is-unread .msg-title {
  font-weight: 750;
}

.msg-type {
  flex-shrink: 0;
  height: 18px;
  display: inline-flex;
  align-items: center;
  padding: 0 7px;
  border-radius: 999px;
  background: rgba(var(--ink-rgb), 0.08);
  color: var(--muted);
  font-size: 9.5px;
  font-weight: 750;
  letter-spacing: 0.06em;
}

.msg-type.is-audit {
  background: rgba(var(--lime-rgb), 0.14);
  color: var(--accent);
}

.msg-type.is-notice {
  background: rgba(90, 141, 238, 0.14);
  color: #5a8dee;
}

.msg-content {
  font-size: 12px;
  line-height: 1.6;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.msg-time {
  font-size: 10.5px;
  color: var(--dim);
}

.load-more {
  width: 100%;
  height: 36px;
  margin-top: 2px;
  border: 0;
  border-radius: 12px;
  background: rgba(var(--ink-rgb), 0.05);
  color: var(--text-soft);
  font-family: inherit;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease;
}

.load-more:hover:not(:disabled) {
  background: rgba(var(--ink-rgb), 0.09);
  color: var(--text);
}

.load-more:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.list-end {
  padding: 12px 0 8px;
  text-align: center;
  font-size: 10.5px;
  color: var(--dim);
}

.drop-enter-active,
.drop-leave-active {
  transition: opacity 0.18s ease, transform 0.22s var(--ease);
  transform-origin: top right;
}

.drop-enter-from,
.drop-leave-to {
  opacity: 0;
  transform: translateY(-6px) scale(0.97);
}

@media (max-width: 560px) {
  .bell-panel {
    position: fixed;
    top: calc(var(--header-h, 76px) + 6px);
    right: 12px;
    left: 12px;
    width: auto;
  }
}
</style>
