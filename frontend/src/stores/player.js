import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { publicApi } from '../api/public'
import { resolveAssetUrl } from '../utils/format'
import { notify } from '../utils/notify'

const VOLUME_KEY = 'mp_volume'
// 后端规则：单次播放满 30 秒才计入播放量并写入播放记录
const PLAY_REPORT_THRESHOLD_SECONDS = 30

export const usePlayerStore = defineStore('player', () => {
  const audio = new Audio()
  audio.preload = 'metadata'
  let playReported = false

  const queue = ref([])
  const currentSong = ref(null)
  const isPlaying = ref(false)
  const currentTime = ref(0)
  const duration = ref(0)
  const volume = ref(Number(localStorage.getItem(VOLUME_KEY) ?? 78))
  const playMode = ref('order') // order | shuffle | one
  audio.volume = Math.min(1, Math.max(0, volume.value / 100))

  const currentIndex = computed(() =>
    queue.value.findIndex((item) => item.id === currentSong.value?.id)
  )

  function reportPlay(song, playedSeconds) {
    if (!song?.id) return
    const duration = Math.max(PLAY_REPORT_THRESHOLD_SECONDS, Math.floor(Number(playedSeconds) || 0))
    publicApi
      .playSong(song.id, duration)
      .then((count) => {
        if (typeof count === 'number') {
          song.playCount = count
          const queued = queue.value.find((item) => item.id === song.id)
          if (queued && queued !== song) queued.playCount = count
        }
      })
      .catch(() => {})
  }

  // 播放进度达到阈值后只上报一次（切歌 / 单曲循环重新开始后重置）
  function maybeReportPlay() {
    if (playReported) return
    const song = currentSong.value
    if (!song?.id) return
    const played = Number(audio.currentTime) || 0
    if (played >= PLAY_REPORT_THRESHOLD_SECONDS) {
      playReported = true
      reportPlay(song, played)
    }
  }

  function startSong(song) {
    if (!song) return
    playReported = false
    currentSong.value = song
    const src = resolveAssetUrl(song.fileUrl)
    const sameSource = audio.dataset.songId === String(song.id) && !!audio.getAttribute('src')
    if (!sameSource) {
      audio.src = src || ''
      audio.dataset.songId = String(song.id)
      audio.load()
    } else {
      try {
        audio.currentTime = 0
      } catch (e) {
        // ignore
      }
    }
    currentTime.value = 0
    duration.value = Number(song.duration) || 0
    audio
      .play()
      .catch((error) => {
        isPlaying.value = false
        if (error?.name === 'NotAllowedError') {
          notify.warning('请点击播放按钮开始播放')
        }
      })
  }

  function playSong(song, list) {
    if (!song) return
    if (Array.isArray(list) && list.length) {
      queue.value = [...list]
      const matched = queue.value.find((item) => item.id === song.id) || song
      if (!queue.value.some((item) => item.id === song.id)) queue.value.push(song)
      startSong(matched)
      return
    }
    if (!queue.value.some((item) => item.id === song.id)) {
      queue.value = [...queue.value, song]
    }
    const matched = queue.value.find((item) => item.id === song.id) || song
    startSong(matched)
  }

  function toggle() {
    if (!currentSong.value) return
    if (audio.paused) {
      if (!audio.getAttribute('src')) {
        startSong(currentSong.value)
        return
      }
      // 从头重新播放时视为新的一次播放，重新计入 30 秒判定
      if ((audio.currentTime || 0) < 1) playReported = false
      audio.play().catch((error) => {
        isPlaying.value = false
        if (error?.name === 'NotAllowedError') notify.warning('请点击播放按钮开始播放')
      })
    } else {
      audio.pause()
    }
  }

  function togglePlay(song, list) {
    if (song) {
      if (currentSong.value?.id === song.id) {
        toggle()
        return
      }
      playSong(song, list)
      return
    }
    toggle()
  }

  function playAt(index) {
    const target = queue.value[index]
    if (target) startSong(target)
  }

  function next(auto = false) {
    if (!queue.value.length) return
    if (auto && playMode.value === 'one' && currentSong.value) {
      playReported = false
      seek(0)
      audio.play().catch(() => {})
      return
    }
    const len = queue.value.length
    let index = queue.value.findIndex((item) => item.id === currentSong.value?.id)
    if (index < 0) index = 0
    if (playMode.value === 'shuffle' && len > 1) {
      let random = index
      while (random === index) random = Math.floor(Math.random() * len)
      startSong(queue.value[random])
      return
    }
    const nextIndex = index + 1
    if (nextIndex >= len) {
      if (auto && playMode.value === 'order') {
        audio.pause()
        seek(0)
        return
      }
      startSong(queue.value[0])
      return
    }
    startSong(queue.value[nextIndex])
  }

  function prev() {
    if (!queue.value.length) return
    if (audio.currentTime > 3) {
      seek(0)
      return
    }
    const len = queue.value.length
    let index = queue.value.findIndex((item) => item.id === currentSong.value?.id)
    if (index < 0) index = 0
    startSong(queue.value[(index - 1 + len) % len])
  }

  function seek(value) {
    const max = Number.isFinite(audio.duration) && audio.duration > 0 ? audio.duration : duration.value
    const target = Math.min(Math.max(0, Number(value) || 0), max || Number(value) || 0)
    try {
      if (audio.getAttribute('src')) audio.currentTime = target
    } catch (e) {
      // ignore
    }
    currentTime.value = target
  }

  function setVolume(value) {
    volume.value = Math.min(100, Math.max(0, Number(value) || 0))
    audio.volume = volume.value / 100
    try {
      localStorage.setItem(VOLUME_KEY, String(volume.value))
    } catch (e) {
      // ignore
    }
  }

  function toggleMute() {
    if (volume.value > 0) {
      setVolume(0)
    } else {
      setVolume(78)
    }
  }

  function cycleMode() {
    playMode.value =
      playMode.value === 'order' ? 'shuffle'
      : playMode.value === 'shuffle' ? 'one'
      : 'order'
  }

  /** 清空播放状态：回到未点击任何歌曲前的初始状态 */
  function clear() {
    audio.pause()
    audio.removeAttribute('src')
    try {
      audio.load()
    } catch (e) {
      // ignore
    }
    audio.dataset.songId = ''
    playReported = false
    queue.value = []
    currentSong.value = null
    isPlaying.value = false
    currentTime.value = 0
    duration.value = 0
    playMode.value = 'order'
  }

  audio.addEventListener('timeupdate', () => {
    currentTime.value = audio.currentTime || 0
    maybeReportPlay()
  })
  audio.addEventListener('loadedmetadata', () => {
    if (Number.isFinite(audio.duration) && audio.duration > 0) {
      duration.value = audio.duration
    } else if (currentSong.value?.duration) {
      duration.value = currentSong.value.duration
    }
  })
  audio.addEventListener('durationchange', () => {
    if (Number.isFinite(audio.duration) && audio.duration > 0) {
      duration.value = audio.duration
    }
  })
  audio.addEventListener('play', () => {
    isPlaying.value = true
  })
  audio.addEventListener('pause', () => {
    isPlaying.value = false
  })
  audio.addEventListener('ended', () => {
    next(true)
  })
  audio.addEventListener('error', () => {
    if (currentSong.value) {
      isPlaying.value = false
      notify.error('音频加载失败，请检查网络或音频地址')
    }
  })

  return {
    queue,
    currentSong,
    isPlaying,
    currentTime,
    duration,
    volume,
    playMode,
    currentIndex,
    playSong,
    togglePlay,
    toggle,
    playAt,
    next,
    prev,
    seek,
    setVolume,
    toggleMute,
    cycleMode,
    clear
  }
})
