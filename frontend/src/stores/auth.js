import { defineStore } from 'pinia'
import { authApi } from '../api/auth'

const TOKEN_KEY = 'mp_token'
const USER_KEY = 'mp_user'

function readStoredUser() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch (e) {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: readStoredUser()
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isGuest: (state) => state.user?.role === 'GUEST',
    isAdmin: (state) => state.user?.role === 'ADMIN',
    isMusician: (state) => state.user?.role === 'MUSICIAN',
    roleLabel: (state) => {
      switch (state.user?.role) {
        case 'ADMIN':
          return '管理员'
        case 'MUSICIAN':
          return '认证音乐人'
        case 'GUEST':
          return '游客'
        default:
          return '听众'
      }
    },
    displayName: (state) => state.user?.nickname || state.user?.username || '用户'
  },
  actions: {
    persist() {
      if (this.token) {
        localStorage.setItem(TOKEN_KEY, this.token)
      } else {
        localStorage.removeItem(TOKEN_KEY)
      }
      if (this.user) {
        localStorage.setItem(USER_KEY, JSON.stringify(this.user))
      } else {
        localStorage.removeItem(USER_KEY)
      }
    },
    setSession(data) {
      this.token = data.token
      this.user = {
        id: data.userId,
        username: data.username,
        nickname: data.nickname,
        avatar: data.avatar,
        role: data.role
      }
      this.persist()
    },
    async login(form) {
      const data = await authApi.login(form)
      this.setSession(data)
      return data
    },
    async guestLogin() {
      const data = await authApi.guest()
      this.setSession(data)
      return data
    },
    async register(form) {
      return authApi.register(form)
    },
    async fetchMe() {
      const data = await authApi.me()
      this.user = data
      this.persist()
      return data
    },
    updateUser(partial) {
      this.user = { ...(this.user || {}), ...partial }
      this.persist()
    },
    logout() {
      this.token = ''
      this.user = null
      this.persist()
    }
  }
})
