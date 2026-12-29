import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { notify } from '@/utils/notify'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录 / 注册' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('@/views/HomeView.vue'),
        meta: { title: '发现' }
      },
      {
        path: 'songs',
        name: 'songs',
        component: () => import('@/views/SongsView.vue'),
        meta: { title: '歌曲库' }
      },
      {
        path: 'artists',
        name: 'artists',
        component: () => import('@/views/ArtistsView.vue'),
        meta: { title: '歌手' }
      },
      {
        path: 'albums',
        name: 'albums',
        component: () => import('@/views/AlbumsView.vue'),
        meta: { title: '专辑' }
      },
      {
        path: 'user',
        name: 'user',
        component: () => import('@/views/UserCenterView.vue'),
        meta: { requiresAuth: true, title: '个人中心' }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'admin-home',
        component: () => import('@/views/admin/AdminOverviewView.vue'),
        meta: { title: '总览' }
      },
      {
        path: 'songs',
        name: 'admin-songs',
        component: () => import('@/views/admin/AdminSongsView.vue'),
        meta: { title: '歌曲管理' }
      },
      {
        path: 'artists',
        name: 'admin-artists',
        component: () => import('@/views/admin/AdminArtistsView.vue'),
        meta: { title: '歌手管理' }
      },
      {
        path: 'albums',
        name: 'admin-albums',
        component: () => import('@/views/admin/AdminAlbumsView.vue'),
        meta: { title: '专辑管理' }
      },
      {
        path: 'comments',
        name: 'admin-comments',
        component: () => import('@/views/admin/AdminCommentsView.vue'),
        meta: { title: '评论审核' }
      },
      {
        path: 'users',
        name: 'admin-users',
        component: () => import('@/views/admin/AdminUsersView.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'banners',
        name: 'admin-banners',
        component: () => import('@/views/admin/AdminBannersView.vue'),
        meta: { title: '轮播图' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.path === from.path) return undefined
    return { top: 0 }
  }
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()

  if (auth.token && !auth.user) {
    try {
      await auth.fetchMe()
    } catch (e) {
      auth.logout()
    }
  }

  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    notify.warning('请先登录')
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 游客只读：个人中心 / 管理后台等需要正式账号，引导去登录页
  if (to.meta.requiresAuth && auth.isGuest) {
    notify.warning('游客模式仅支持浏览与试听，请先登录正式账号')
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (to.meta.requiresAdmin && !auth.isAdmin) {
    notify.warning('需要管理员权限')
    return { path: '/' }
  }

  // 游客已登录时仍可进入登录页，方便升级为正式账号
  if (to.path === '/login' && auth.isLoggedIn && !auth.isGuest) {
    return { path: '/' }
  }

  return true
})

export function updateDocumentTitle(route) {
  const metaTitle = route.meta?.title
  document.title = metaTitle
    ? `${metaTitle} · LUMEN 声屿`
    : 'LUMEN 声屿 · 把夜晚调成你的频率'
}

router.afterEach((to) => {
  updateDocumentTitle(to)
})

export default router
