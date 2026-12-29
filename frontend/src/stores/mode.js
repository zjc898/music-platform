import { defineStore } from 'pinia'

export const MODE_KEY = 'mp_mode'
// 默认夜间（暗色聆听室）；日间为白色主题
export const DEFAULT_MODE = 'night'

function readStoredMode() {
  try {
    const saved = localStorage.getItem(MODE_KEY)
    if (saved === 'day' || saved === 'night') return saved
  } catch (e) {
    // localStorage 不可用时使用默认模式
  }
  return DEFAULT_MODE
}

export const useModeStore = defineStore('mode', {
  state: () => ({
    mode: readStoredMode()
  }),
  getters: {
    isDay: (state) => state.mode === 'day',
    // 当前模式名称
    label: (state) => (state.mode === 'day' ? '日间模式' : '夜间模式')
  },
  actions: {
    /** 把模式写到 html[data-mode] 并持久化 */
    apply() {
      document.documentElement.dataset.mode = this.mode
      try {
        localStorage.setItem(MODE_KEY, this.mode)
      } catch (e) {
        // ignore
      }
    },
    setMode(mode) {
      if (mode !== 'day' && mode !== 'night') return
      this.mode = mode
      this.apply()
    },
    toggle() {
      this.mode = this.mode === 'day' ? 'night' : 'day'
      this.apply()
    }
  }
})
