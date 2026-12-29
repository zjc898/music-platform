import { defineStore } from 'pinia'

let toastSeq = 0

export const useUiStore = defineStore('ui', {
  state: () => ({
    toasts: [],
    confirm: null
  }),
  actions: {
    toast(message, type = 'info', duration = 2800) {
      if (!message) return null
      const id = ++toastSeq
      this.toasts.push({ id, message: String(message), type })
      if (this.toasts.length > 4) this.toasts.shift()
      window.setTimeout(() => this.dismissToast(id), duration)
      return id
    },
    success(message) {
      return this.toast(message, 'success')
    },
    error(message) {
      return this.toast(message, 'error', 3600)
    },
    warning(message) {
      return this.toast(message, 'warning', 3200)
    },
    info(message) {
      return this.toast(message, 'info')
    },
    dismissToast(id) {
      this.toasts = this.toasts.filter((item) => item.id !== id)
    },
    ask({ title = '请确认', message = '', confirmText = '确认', cancelText = '取消', danger = false } = {}) {
      return new Promise((resolve) => {
        this.confirm = { title, message, confirmText, cancelText, danger, resolve }
      })
    },
    answer(value) {
      const current = this.confirm
      this.confirm = null
      if (current?.resolve) current.resolve(Boolean(value))
    }
  }
})
