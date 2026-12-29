<template>
  <div class="site">
    <header class="site-header" :class="{ 'is-scrolled': scrolled }">
      <div class="header-inner">
        <BrandMark />

        <nav class="main-nav" :class="{ 'is-open': navOpen }" aria-label="主导航">
          <router-link
            v-for="item in navItems"
            :key="item.to"
            v-slot="{ href, navigate, isActive, isExactActive }"
            :to="item.to"
            custom
          >
            <a
              :href="href"
              class="nav-link"
              :class="{ 'is-active': item.exact ? isExactActive : isActive }"
              @click="onNavClick($event, navigate)"
            >
              <span>{{ item.label }}</span>
              <small>{{ item.en }}</small>
            </a>
          </router-link>
        </nav>

        <div class="header-right">
          <form class="quick-search" role="search" @submit.prevent="goSearch">
            <Icon name="search" :size="16" />
            <input
              v-model="quickKeyword"
              type="search"
              placeholder="搜索歌曲、歌手…"
              aria-label="搜索歌曲或歌手"
            />
            <button type="submit" class="quick-go" aria-label="开始搜索">
              <Icon name="arrow-right" :size="14" />
            </button>
          </form>

          <ModeToggle class="header-mode" />

          <MessageBell v-if="auth.isLoggedIn && !auth.isGuest" />

          <template v-if="auth.isLoggedIn">
            <div ref="userMenuRef" class="user-menu">
              <button
                type="button"
                class="user-chip"
                :aria-expanded="userOpen"
                aria-haspopup="menu"
                @click="userOpen = !userOpen"
              >
                <CoverArt
                  :src="auth.user?.avatar"
                  :title="auth.displayName"
                  :seed="`user-${auth.user?.id || auth.user?.username || 'me'}`"
                  kind="artist"
                  :size="32"
                  :radius="50"
                />
                <span class="user-chip-name">{{ auth.displayName }}</span>
                <span v-if="auth.isAdmin" class="admin-dot" title="管理员">ADMIN</span>
                <span v-else-if="auth.isGuest" class="admin-dot guest-dot" title="游客模式">GUEST</span>
                <Icon name="chevron-down" :size="14" class="user-chip-arrow" :class="{ 'is-open': userOpen }" />
              </button>

              <Transition name="drop">
                <div v-if="userOpen" class="user-dropdown" role="menu">
                  <div class="dropdown-head">
                    <strong>{{ auth.displayName }}</strong>
                    <span>@{{ auth.user?.username }} · {{ auth.roleLabel }}</span>
                  </div>
                  <p v-if="auth.isGuest" class="dropdown-guest-tip">游客模式仅可浏览与试听，收藏、歌单、评分、评论等功能需登录正式账号</p>
                  <router-link v-if="!auth.isGuest" to="/user" class="dropdown-item" role="menuitem" @click="userOpen = false">
                    <Icon name="user" :size="16" />
                    个人中心
                    <Icon name="chevron-right" :size="14" class="dd-arrow" />
                  </router-link>
                  <router-link v-if="auth.isGuest" to="/login" class="dropdown-item dropdown-item--accent" role="menuitem" @click="userOpen = false">
                    <Icon name="user" :size="16" />
                    登录 / 注册正式账号
                    <Icon name="chevron-right" :size="14" class="dd-arrow" />
                  </router-link>
                  <router-link v-if="auth.isAdmin" to="/admin" class="dropdown-item" role="menuitem" @click="userOpen = false">
                    <Icon name="dashboard" :size="16" />
                    管理后台
                    <span class="dd-badge">STUDIO</span>
                  </router-link>
                  <button type="button" class="dropdown-item is-danger" role="menuitem" @click="handleLogout">
                    <Icon name="logout" :size="16" />
                    {{ auth.isGuest ? '退出游客模式' : '退出登录' }}
                  </button>
                </div>
              </Transition>
            </div>
          </template>
          <template v-else>
            <router-link class="login-link" :to="loginTarget">登录</router-link>
            <router-link class="btn btn-primary btn-sm join-btn" :to="registerTarget">加入我们</router-link>
          </template>

          <button
            type="button"
            class="nav-toggle"
            :aria-expanded="navOpen"
            aria-label="打开导航菜单"
            @click="navOpen = !navOpen"
          >
            <Icon :name="navOpen ? 'close' : 'menu'" :size="20" />
          </button>
        </div>
      </div>
    </header>

    <main class="site-main">
      <router-view v-slot="{ Component, route: viewRoute }">
        <Transition name="view" mode="out-in">
          <component :is="Component" :key="viewRoute.path" />
        </Transition>
      </router-view>
    </main>

    <footer class="site-footer">
      <div class="container">
        <div class="footer-top">
          <div class="footer-brand">
            <BrandMark />
            <p>把夜晚，调成你的频率。<br />一个安静、克制的个人音乐档案库。</p>
          </div>
          <div class="footer-links">
            <div>
              <span class="footer-label">EXPLORE</span>
              <router-link to="/songs">歌曲库</router-link>
              <router-link to="/artists">歌手</router-link>
              <router-link to="/albums">专辑</router-link>
            </div>
            <div>
              <span class="footer-label">ACCOUNT</span>
              <router-link to="/user">个人中心</router-link>
              <router-link to="/login">登录</router-link>
              <router-link :to="{ path: '/login', query: { tab: 'register' } }">注册</router-link>
            </div>
          </div>
        </div>
        <div class="footer-bottom">
          <span>© 2026 LUMEN 声屿 · SOUND ARCHIVE</span>
          <span class="footer-note">DESIGNED FOR THE LOVE OF MUSIC</span>
        </div>
      </div>
    </footer>

    <PlayerBar />
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useFavoriteStore } from '@/stores/favorite'
import { useUiStore } from '@/stores/ui'
import BrandMark from '../components/BrandMark.vue'
import CoverArt from '../components/CoverArt.vue'
import Icon from '../components/Icon.vue'
import MessageBell from '../components/MessageBell.vue'
import ModeToggle from '../components/ModeToggle.vue'
import PlayerBar from '../components/PlayerBar.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const favoriteStore = useFavoriteStore()
const ui = useUiStore()

const navItems = [
  { to: '/', label: '发现', en: 'DISCOVER', exact: true },
  { to: '/songs', label: '歌曲库', en: 'LIBRARY' },
  { to: '/artists', label: '歌手', en: 'ARTISTS' },
  { to: '/albums', label: '专辑', en: 'ALBUMS' }
]

const scrolled = ref(false)
const navOpen = ref(false)
const userOpen = ref(false)
const quickKeyword = ref('')
const userMenuRef = ref(null)

const redirectQuery = computed(() => (route.path !== '/' && route.path !== '/login' ? { redirect: route.fullPath } : {}))
const loginTarget = computed(() => ({ path: '/login', query: redirectQuery.value }))
const registerTarget = computed(() => ({ path: '/login', query: { tab: 'register', ...redirectQuery.value } }))

function onScroll() {
  scrolled.value = window.scrollY > 12
}

function onDocClick(event) {
  if (userOpen.value && userMenuRef.value && !userMenuRef.value.contains(event.target)) {
    userOpen.value = false
  }
}

function onNavClick(event, navigate) {
  navOpen.value = false
  navigate(event)
}

function goSearch() {
  const keyword = quickKeyword.value.trim()
  navOpen.value = false
  const query = keyword ? { keyword } : {}
  router.push({ path: '/songs', query })
}

async function handleLogout() {
  userOpen.value = false
  const wasGuest = auth.isGuest
  const ok = await ui.ask({
    title: '退出登录',
    message: '确定要离开当前账号吗？你的收藏和歌单会安全保留。',
    confirmText: '退出登录',
    cancelText: '再待一会',
    danger: true
  })
  if (!ok) return
  auth.logout()
  favoriteStore.reset()
  ui.success('已退出登录')
  // 退出登录后回到登录页；游客模式退出则返回首页
  router.push(wasGuest ? '/' : '/login')
}

watch(
  () => route.fullPath,
  () => {
    navOpen.value = false
    userOpen.value = false
  }
)

watch(
  () => route.query.keyword,
  (keyword) => {
    if (route.path === '/songs') quickKeyword.value = typeof keyword === 'string' ? keyword : ''
  },
  { immediate: true }
)

watch(
  () => auth.isLoggedIn,
  (loggedIn) => {
    if (loggedIn && !auth.isGuest) {
      favoriteStore.load()
    } else {
      favoriteStore.reset()
      if (!loggedIn) userOpen.value = false
    }
  }
)

onMounted(async () => {
  window.addEventListener('scroll', onScroll, { passive: true })
  document.addEventListener('pointerdown', onDocClick)
  onScroll()
  if (auth.isLoggedIn) {
    try {
      await auth.fetchMe()
      if (!auth.isGuest) {
        await favoriteStore.load()
      } else {
        favoriteStore.reset()
      }
    } catch (e) {
      // 拦截器已提示
    }
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
  document.removeEventListener('pointerdown', onDocClick)
})
</script>

<style scoped>
.site {
  position: relative;
  z-index: 0;
  min-height: 100vh;
  overflow-x: clip;
}

.site::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -1;
  pointer-events: none;
  background:
    radial-gradient(900px 620px at 86% -4%, rgba(var(--lime-rgb), 0.075), transparent 64%),
    radial-gradient(760px 540px at -6% 18%, rgba(255, 112, 67, 0.055), transparent 66%),
    var(--bg);
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: var(--header-bg);
  border-bottom: 1px solid transparent;
  backdrop-filter: blur(18px) saturate(140%);
  transition: background 0.3s ease, border-color 0.3s ease;
}

.site-header.is-scrolled {
  background: var(--header-bg-scrolled);
  border-bottom-color: var(--line);
}

.header-inner {
  position: relative;
  width: 100%;
  max-width: var(--container);
  height: var(--header-h);
  margin: 0 auto;
  padding: 0 32px;
  display: flex;
  align-items: center;
  gap: 26px;
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 3px;
  margin-left: 8px;
}

.nav-link {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
  padding: 8px 15px;
  border-radius: 13px;
  color: var(--text-soft);
  text-decoration: none;
  line-height: 1.15;
  transition: color 0.22s ease, background 0.22s ease;
}

.nav-link span {
  font-size: 13.5px;
  font-weight: 600;
}

.nav-link small {
  font-size: 8.5px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: var(--dim);
  transition: color 0.22s ease;
}

.nav-link:hover {
  color: var(--text);
  background: rgba(var(--ink-rgb), 0.045);
}

.nav-link.is-active {
  color: var(--accent);
  background: rgba(var(--lime-rgb), 0.085);
}

.nav-link.is-active small {
  color: rgba(var(--lime-rgb), 0.64);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
  min-width: 0;
}

.quick-search {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 218px;
  height: 40px;
  padding: 0 8px 0 14px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.04);
  color: var(--muted);
  transition: border-color 0.22s ease, background 0.22s ease, width 0.3s var(--ease);
}

.quick-search:focus-within {
  width: 250px;
  color: var(--text);
  border-color: rgba(var(--lime-rgb), 0.45);
  background: rgba(var(--ink-rgb), 0.065);
}

.quick-search input {
  flex: 1;
  min-width: 0;
  height: 100%;
  padding: 0;
  border: 0;
  outline: none;
  background: transparent;
  color: var(--text);
  font-size: 12.5px;
}

.quick-search input::placeholder {
  color: var(--dim);
}

.quick-search input::-webkit-search-cancel-button {
  display: none;
}

.quick-go {
  display: grid;
  place-items: center;
  width: 26px;
  height: 26px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: rgba(var(--ink-rgb), 0.07);
  color: var(--text-soft);
  cursor: pointer;
  transition: all 0.2s ease;
}

.quick-search:focus-within .quick-go,
.quick-go:hover {
  color: #0b0c10;
  background: var(--lime);
}

.login-link {
  padding: 8px 10px;
  font-size: 13.5px;
  font-weight: 600;
  color: var(--text-soft);
  text-decoration: none;
  white-space: nowrap;
  transition: color 0.2s ease;
}

.login-link:hover {
  color: var(--accent);
}

.join-btn {
  height: 38px;
  padding: 0 18px;
}

.user-menu {
  position: relative;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 44px;
  padding: 4px 10px 4px 5px;
  border-radius: 999px;
  border: 1px solid transparent;
  background: transparent;
  color: var(--text);
  font-family: inherit;
  cursor: pointer;
  transition: background 0.2s ease, border-color 0.2s ease;
}

.user-chip:hover,
.user-chip[aria-expanded='true'] {
  background: rgba(var(--ink-rgb), 0.055);
  border-color: var(--line);
}

.user-chip-name {
  max-width: 96px;
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.admin-dot {
  display: inline-flex;
  align-items: center;
  height: 19px;
  padding: 0 7px;
  border-radius: 999px;
  background: rgba(var(--lime-rgb), 0.13);
  color: var(--accent);
  font-size: 8.5px;
  font-weight: 800;
  letter-spacing: 0.1em;
}

.guest-dot {
  background: rgba(var(--ink-rgb), 0.1);
  color: var(--text-soft);
}

.user-chip-arrow {
  color: var(--muted);
  transition: transform 0.24s var(--ease);
}

.user-chip-arrow.is-open {
  transform: rotate(180deg);
}

.user-dropdown {
  position: absolute;
  top: calc(100% + 10px);
  right: 0;
  width: 244px;
  padding: 8px;
  border-radius: 20px;
  background: rgba(var(--surface-rgb), 0.98);
  border: 1px solid rgba(var(--ink-rgb), 0.11);
  box-shadow: 0 28px 70px rgba(var(--shadow-rgb), 0.55);
  backdrop-filter: blur(22px);
  z-index: 120;
}

.dropdown-head {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 10px 12px 12px;
  margin-bottom: 4px;
  border-bottom: 1px solid var(--line);
}

.dropdown-head strong {
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dropdown-head span {
  font-size: 11.5px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  height: 40px;
  padding: 0 12px;
  border: 0;
  border-radius: 12px;
  background: transparent;
  color: var(--text-soft);
  font-family: inherit;
  font-size: 13px;
  font-weight: 550;
  text-decoration: none;
  cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease;
}

.dropdown-item:hover {
  color: var(--text);
  background: rgba(var(--ink-rgb), 0.06);
}

.dropdown-item.is-danger {
  color: var(--danger-text);
  margin-top: 4px;
  border-top: 1px solid var(--line);
  border-radius: 0 0 12px 12px;
}

.dropdown-item.is-danger:hover {
  background: rgba(255, 112, 67, 0.1);
}

.dd-arrow {
  margin-left: auto;
  color: var(--dim);
}

.dd-badge {
  margin-left: auto;
  font-size: 8.5px;
  font-weight: 800;
  letter-spacing: 0.1em;
  color: var(--accent);
}

.dropdown-guest-tip {
  margin: 2px 4px 6px;
  padding: 8px 10px;
  border-radius: 10px;
  background: rgba(var(--lime-rgb), 0.08);
  color: var(--muted);
  font-size: 11.5px;
  line-height: 1.6;
}

.dropdown-item--accent {
  color: var(--accent);
  font-weight: 650;
}

.nav-toggle {
  display: none;
  place-items: center;
  width: 40px;
  height: 40px;
  padding: 0;
  border-radius: 12px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.04);
  color: var(--text);
  cursor: pointer;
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

.site-main {
  min-height: 62vh;
}

/* ---------- 页脚 ---------- */
.site-footer {
  margin-top: 46px;
  padding: 48px 0 124px;
  border-top: 1px solid var(--line);
  background: var(--footer-bg);
}

.footer-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 40px;
}

.footer-brand p {
  margin-top: 18px;
  max-width: 310px;
  font-size: 13px;
  line-height: 1.85;
  color: var(--muted);
}

.footer-links {
  display: flex;
  gap: 64px;
}

.footer-links > div {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 9px;
}

.footer-label {
  margin-bottom: 5px;
  font-size: 10px;
  font-weight: 750;
  letter-spacing: 0.18em;
  color: var(--dim);
}

.footer-links a {
  font-size: 13px;
  color: var(--text-soft);
  text-decoration: none;
  transition: color 0.2s ease;
}

.footer-links a:hover {
  color: var(--accent);
}

.footer-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-top: 44px;
  padding-top: 20px;
  border-top: 1px solid var(--line);
  font-size: 10.5px;
  font-weight: 600;
  letter-spacing: 0.12em;
  color: var(--dim);
}

.footer-note {
  color: rgba(var(--lime-rgb), 0.55);
}

@media (max-width: 1160px) {
  .quick-search {
    width: 168px;
  }

  .quick-search:focus-within {
    width: 200px;
  }
}

@media (max-width: 1024px) {
  .quick-search {
    display: none;
  }
}

@media (max-width: 920px) {
  .header-inner {
    padding: 0 20px;
    gap: 14px;
  }

  .nav-toggle {
    display: grid;
  }

  .main-nav {
    position: absolute;
    top: calc(100% + 6px);
    left: 16px;
    right: 16px;
    margin: 0;
    padding: 12px;
    flex-direction: column;
    align-items: stretch;
    gap: 4px;
    border-radius: 22px;
    background: rgba(var(--surface-rgb), 0.98);
    border: 1px solid rgba(var(--ink-rgb), 0.11);
    box-shadow: 0 30px 70px rgba(var(--shadow-rgb), 0.55);
    backdrop-filter: blur(22px);
    opacity: 0;
    visibility: hidden;
    transform: translateY(-8px);
    transition: opacity 0.22s ease, transform 0.26s var(--ease), visibility 0.22s;
  }

  .main-nav.is-open {
    opacity: 1;
    visibility: visible;
    transform: translateY(0);
  }

  .nav-link {
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    padding: 13px 16px;
  }

  .nav-link small {
    font-size: 9px;
  }
}

@media (max-width: 560px) {
  .header-inner {
    height: 68px;
    padding: 0 16px;
  }

  .brand-copy small {
    display: none;
  }

  .user-chip-name,
  .admin-dot {
    display: none;
  }

  .user-chip {
    padding: 4px;
    gap: 2px;
  }

  .header-right {
    gap: 6px;
  }

  .join-btn {
    padding: 0 14px;
  }

  .site-footer {
    padding: 44px 0 112px;
  }

  .footer-top {
    flex-direction: column;
    gap: 32px;
  }

  .footer-links {
    gap: 48px;
  }
}
</style>
