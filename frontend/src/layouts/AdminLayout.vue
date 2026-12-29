<template>
  <div class="studio studio-shell">
    <aside class="studio-side">
      <div class="side-brand">
        <BrandMark />
        <span class="side-studio-pill">STUDIO</span>
      </div>

      <div class="side-caption">
        <span>CONTENT CONSOLE</span>
        <p>内容控制台</p>
      </div>

      <nav class="side-nav" aria-label="后台导航">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="side-link"
          :exact-active-class="item.exact ? 'is-active' : ''"
          :active-class="item.exact ? '' : 'is-active'"
        >
          <span class="side-idx">{{ item.idx }}</span>
          <Icon :name="item.icon" :size="18" />
          <span class="side-label">{{ item.label }}</span>
          <small>{{ item.en }}</small>
        </router-link>
      </nav>

      <div class="side-foot">
        <router-link to="/" class="side-back">
          <Icon name="arrow-left" :size="15" />
          返回前台
          <Icon name="arrow-up-right" :size="13" class="side-back-arrow" />
        </router-link>

        <div class="side-user">
          <CoverArt
            :src="auth.user?.avatar"
            :title="auth.displayName"
            :seed="`user-${auth.user?.id || 'admin'}`"
            kind="artist"
            :size="38"
            :radius="50"
          />
          <div class="side-user-copy">
            <strong>{{ auth.displayName }}</strong>
            <span>管理员 · @{{ auth.user?.username }}</span>
          </div>
          <button type="button" class="side-logout" aria-label="退出登录" title="退出登录" @click="handleLogout">
            <Icon name="logout" :size="16" />
          </button>
        </div>
      </div>
    </aside>

    <div class="studio-main">
      <header class="studio-top">
        <div class="studio-crumb">
          <span>STUDIO</span>
          <Icon name="chevron-right" :size="13" />
          <strong>{{ currentTitle }}</strong>
        </div>
        <div class="studio-top-right">
          <ModeToggle class="studio-mode" />
          <span class="studio-live"><i></i> SYSTEM ONLINE</span>
          <button type="button" class="s-btn s-btn-line s-btn-sm studio-logout-mobile" @click="handleLogout">
            <Icon name="logout" :size="14" />
            退出
          </button>
          <router-link to="/" class="s-btn s-btn-line s-btn-sm studio-open-site">
            打开前台
            <Icon name="arrow-up-right" :size="14" />
          </router-link>
        </div>
      </header>

      <main class="studio-content">
        <router-view v-slot="{ Component, route: viewRoute }">
          <Transition name="studio-view" mode="out-in">
            <component :is="Component" :key="viewRoute.path" />
          </Transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useFavoriteStore } from '@/stores/favorite'
import { useUiStore } from '@/stores/ui'
import BrandMark from '../components/BrandMark.vue'
import CoverArt from '../components/CoverArt.vue'
import Icon from '../components/Icon.vue'
import ModeToggle from '../components/ModeToggle.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const favoriteStore = useFavoriteStore()
const ui = useUiStore()

const navItems = [
  { to: '/admin', label: '总览', en: 'OVERVIEW', icon: 'dashboard', idx: '01', exact: true },
  { to: '/admin/songs', label: '歌曲管理', en: 'TRACKS', icon: 'music', idx: '02' },
  { to: '/admin/artists', label: '歌手管理', en: 'ARTISTS', icon: 'mic', idx: '03' },
  { to: '/admin/albums', label: '专辑管理', en: 'ALBUMS', icon: 'album', idx: '04' },
  { to: '/admin/comments', label: '评论审核', en: 'COMMENTS', icon: 'comment', idx: '05' },
  { to: '/admin/users', label: '用户管理', en: 'USERS', icon: 'users', idx: '06' },
  { to: '/admin/banners', label: '轮播图', en: 'BANNERS', icon: 'sparkle', idx: '07' }
]

const currentTitle = computed(() => route.meta?.title || '总览')

async function handleLogout() {
  const ok = await ui.ask({
    title: '退出登录',
    message: '确定退出 LUMEN STUDIO 吗？',
    confirmText: '退出登录',
    cancelText: '取消',
    danger: true
  })
  if (!ok) return
  auth.logout()
  favoriteStore.reset()
  ui.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.studio-shell {
  display: grid;
  grid-template-columns: 262px minmax(0, 1fr);
  min-height: 100vh;
}

.studio-side {
  position: sticky;
  top: 0;
  align-self: start;
  height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 26px 18px 20px;
  background:
    radial-gradient(circle at 10% 0%, rgba(217, 255, 95, 0.1), transparent 34%),
    #11141b;
  color: var(--text);
  overflow-y: auto;
}

.side-brand {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 0 8px;
}

.side-studio-pill {
  display: inline-flex;
  align-items: center;
  height: 21px;
  padding: 0 8px;
  border-radius: 999px;
  border: 1px solid rgba(217, 255, 95, 0.3);
  color: var(--lime);
  font-size: 8.5px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.side-caption {
  margin: 38px 10px 12px;
}

.side-caption span {
  font-size: 9.5px;
  font-weight: 750;
  letter-spacing: 0.18em;
  color: var(--dim);
}

.side-caption p {
  margin-top: 4px;
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 19px;
  color: rgba(243, 240, 232, 0.86);
}

.side-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.side-link {
  display: flex;
  align-items: center;
  gap: 11px;
  height: 48px;
  padding: 0 12px;
  border-radius: 14px;
  color: rgba(243, 240, 232, 0.62);
  text-decoration: none;
  transition: background 0.2s ease, color 0.2s ease;
}

.side-link:hover {
  color: var(--text);
  background: rgba(255, 255, 255, 0.055);
}

.side-link.is-active {
  color: #0b0c10;
  background: var(--lime);
  box-shadow: 0 12px 26px rgba(217, 255, 95, 0.14);
}

.side-idx {
  width: 19px;
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 12px;
  opacity: 0.52;
}

.side-label {
  font-size: 13.5px;
  font-weight: 650;
}

.side-link small {
  margin-left: auto;
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.1em;
  opacity: 0.5;
}

.side-foot {
  margin-top: auto;
  padding-top: 28px;
}

.side-back {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 42px;
  padding: 0 12px;
  border-radius: 12px;
  color: rgba(243, 240, 232, 0.62);
  font-size: 12.5px;
  font-weight: 600;
  text-decoration: none;
  transition: background 0.2s ease, color 0.2s ease;
}

.side-back:hover {
  color: var(--text);
  background: rgba(255, 255, 255, 0.055);
}

.side-back-arrow {
  margin-left: auto;
}

.side-user {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 12px;
  padding: 11px 10px;
  border-radius: 15px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.07);
}

.side-user-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
  flex: 1;
}

.side-user-copy strong {
  font-size: 12.5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.side-user-copy span {
  font-size: 10.5px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.side-logout {
  display: grid;
  place-items: center;
  width: 30px;
  height: 30px;
  padding: 0;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: var(--muted);
  cursor: pointer;
  transition: all 0.2s ease;
}

.side-logout:hover {
  color: #ff9a7c;
  background: rgba(255, 112, 67, 0.12);
}

.studio-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.studio-top {
  position: sticky;
  top: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  height: 68px;
  padding: 0 36px;
  background: rgba(241, 239, 233, 0.82);
  border-bottom: 1px solid rgba(18, 20, 26, 0.07);
  backdrop-filter: blur(16px);
}

.studio-crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.12em;
  color: #8d897e;
}

.studio-crumb strong {
  color: var(--ink);
  font-weight: 750;
  letter-spacing: 0.04em;
}

.studio-top-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.studio-live {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 9.5px;
  font-weight: 750;
  letter-spacing: 0.14em;
  color: #7b7d70;
}

.studio-live i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #67a72b;
  box-shadow: 0 0 0 4px rgba(103, 167, 43, 0.15);
}

.studio-logout-mobile {
  display: none;
}

/* STUDIO 顶栏固定为浅色，日间 / 夜间切换按钮在此处使用 STUDIO 的墨色变量 */
.studio-top-right :deep(.mode-toggle) {
  height: 34px;
  padding: 0 12px;
  font-size: 12px;
  color: var(--ink-soft);
  border-color: var(--paper-line);
  background: #ffffff;
}

.studio-top-right :deep(.mode-toggle:hover) {
  color: var(--ink);
  border-color: var(--ink);
  background: var(--paper-2);
}

.studio-top-right :deep(.mode-toggle .ui-icon) {
  color: var(--ink);
}

.studio-content {
  flex: 1;
  width: 100%;
  max-width: 1420px;
  margin: 0 auto;
  padding: 32px 36px 12px;
}

.studio-view-enter-active,
.studio-view-leave-active {
  transition: opacity 0.22s ease, transform 0.26s var(--ease);
}

.studio-view-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.studio-view-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

.side-link.is-active {
  background-image: none !important;
}

@media (max-width: 1024px) {
  .studio-shell {
    grid-template-columns: minmax(0, 1fr);
  }

  .studio-side {
    position: static;
    height: auto;
    min-width: 0;
    max-width: 100%;
    padding: 14px 18px 12px;
    overflow: hidden;
  }

  .side-brand {
    min-width: 0;
    padding: 0 4px;
  }

  .side-caption,
  .side-foot {
    display: none;
  }

  .side-nav {
    flex-direction: row;
    gap: 6px;
    min-width: 0;
    margin-top: 12px;
    overflow-x: auto;
    overflow-y: hidden;
    padding-bottom: 2px;
  }

  .side-link {
    height: 38px;
    padding: 0 13px;
    flex-shrink: 0;
    gap: 7px;
    border-radius: 11px;
  }

  .side-idx,
  .side-link small {
    display: none;
  }

  .side-label {
    font-size: 12.5px;
  }

  .studio-top {
    position: static;
    height: 54px;
    padding: 0 20px;
  }

  .studio-live {
    display: none;
  }

  .studio-logout-mobile {
    display: inline-flex;
  }

  .studio-content {
    padding: 24px 20px 12px;
  }
}

@media (max-width: 560px) {
  .studio-top {
    padding: 0 16px;
  }

  .studio-content {
    padding: 20px 14px 8px;
  }

  .side-studio-pill {
    display: none;
  }
}
</style>
