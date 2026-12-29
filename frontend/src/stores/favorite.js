import { defineStore } from 'pinia'
import { userApi } from '../api/user'
import { useAuthStore } from './auth'
import { notify } from '../utils/notify'

export const useFavoriteStore = defineStore('favorite', {
  state: () => ({
    songIds: new Set(),
    artistIds: new Set(),
    albumIds: new Set(),
    loading: false
  }),
  getters: {
    has: (state) => (songId) => state.songIds.has(songId),
    hasArtist: (state) => (artistId) => state.artistIds.has(artistId),
    hasAlbum: (state) => (albumId) => state.albumIds.has(albumId)
  },
  actions: {
    reset() {
      this.songIds = new Set()
      this.artistIds = new Set()
      this.albumIds = new Set()
    },
    async load() {
      const auth = useAuthStore()
      if (!auth.isLoggedIn || auth.isGuest) {
        this.reset()
        return
      }
      this.loading = true
      try {
        const res = await userApi.favoriteIds()
        this.songIds = new Set(res?.songIds || [])
        this.artistIds = new Set(res?.artistIds || [])
        this.albumIds = new Set(res?.albumIds || [])
      } catch (e) {
        // 拦截器已统一提示
      } finally {
        this.loading = false
      }
    },
    async toggle(songId) {
      return this.toggleByType('SONG', songId)
    },
    async toggleArtist(artistId) {
      return this.toggleByType('ARTIST', artistId)
    },
    async toggleAlbum(albumId) {
      return this.toggleByType('ALBUM', albumId)
    },
    async toggleByType(type, id) {
      const auth = useAuthStore()
      if (!auth.isLoggedIn) {
        notify.warning('请先登录后再收藏')
        return false
      }
      if (auth.isGuest) {
        notify.warning('游客模式仅支持浏览与试听，请登录后收藏')
        return false
      }

      const setKey = type === 'SONG' ? 'songIds' : type === 'ARTIST' ? 'artistIds' : 'albumIds'
      const next = new Set(this[setKey])
      try {
        if (next.has(id)) {
          await userApi.removeFavorite(type, id)
          next.delete(id)
          this[setKey] = next
          notify.success('已取消收藏')
          return false
        }
        await userApi.addFavorite(type, id)
        next.add(id)
        this[setKey] = next
        notify.success('收藏成功')
        return true
      } catch (e) {
        return null
      }
    }
  }
})
