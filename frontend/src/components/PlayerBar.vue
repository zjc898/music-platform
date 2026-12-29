<template>
  <div ref="rootRef" class="player-wrap">
    <Transition name="queue-pop">
      <section v-if="queueOpen" class="queue-panel" aria-label="播放队列">
        <div class="queue-head">
          <div>
            <span class="eyebrow"><i></i> PLAY QUEUE</span>
            <h3>播放队列 <em>{{ player.queue.length }}</em></h3>
          </div>
          <button type="button" class="icon-btn" aria-label="关闭播放队列" @click="queueOpen = false">
            <Icon name="close" :size="17" />
          </button>
        </div>
        <div v-if="player.queue.length" class="queue-list">
          <button
            v-for="(song, index) in player.queue"
            :key="`${song.id}-${index}`"
            type="button"
            class="queue-item"
            :class="{ 'is-active': player.currentSong?.id === song.id }"
            @click="playAt(index)"
          >
            <CoverArt :src="song.coverUrl" :title="song.title" :seed="`song-${song.id}`" :size="40" :radius="10" />
            <span class="queue-info">
              <strong>{{ song.title }}</strong>
              <small>{{ song.artistName || '未知歌手' }}</small>
            </span>
            <EqualizerBars v-if="player.currentSong?.id === song.id && player.isPlaying" />
            <span v-else class="queue-dur">{{ formatDuration(song.duration) }}</span>
          </button>
        </div>
        <EmptyState
          v-else
          compact
          icon="queue"
          title="队列是空的"
          text="从歌曲库选择一首歌开始播放"
        />
      </section>
    </Transition>

    <Transition name="bar-slide">
      <footer v-if="player.currentSong" class="player-bar">
        <button type="button" class="player-close" aria-label="关闭播放器" title="关闭" @click="closePlayer">
          <Icon name="close" :size="15" />
        </button>

        <div class="player-info">
        <div class="player-cover" :class="{ 'is-playing': player.isPlaying }">
          <CoverArt
            :src="player.currentSong?.coverUrl"
            :title="player.currentSong?.title || 'Lumen Radio'"
            :seed="player.currentSong ? `song-${player.currentSong.id}` : 'lumen-radio'"
            kind="album"
            :size="52"
            :radius="14"
          />
        </div>
        <div class="player-meta">
          <strong>{{ player.currentSong?.title || '尚未播放' }}</strong>
          <span>
            {{
              player.currentSong
                ? `${player.currentSong.artistName || '未知歌手'} · ${player.currentSong.albumName || '未知专辑'}`
                : '挑一首歌，让夜晚开始发光'
            }}
          </span>
        </div>
        <button
          v-if="player.currentSong"
          type="button"
          class="icon-btn player-fav"
          :class="{ 'is-liked': favoriteStore.has(player.currentSong.id) }"
          :aria-label="favoriteStore.has(player.currentSong.id) ? '取消收藏' : '收藏'"
          @click="toggleFavorite"
        >
          <Icon :name="favoriteStore.has(player.currentSong.id) ? 'heart-filled' : 'heart'" :size="18" />
        </button>
      </div>

      <div class="player-center">
        <div class="player-controls">
          <button
            type="button"
            class="p-ctl"
            :disabled="!player.queue.length"
            aria-label="上一首"
            @click="player.prev"
          >
            <Icon name="prev" :size="19" />
          </button>
          <button
            type="button"
            class="p-ctl p-ctl-play"
            :disabled="!player.currentSong"
            :aria-label="player.isPlaying ? '暂停' : '播放'"
            @click="player.toggle"
          >
            <Icon :name="player.isPlaying ? 'pause' : 'play'" :size="22" />
          </button>
          <button
            type="button"
            class="p-ctl"
            :disabled="!player.queue.length"
            aria-label="下一首"
            @click="player.next()"
          >
            <Icon name="next" :size="19" />
          </button>
          <button
            type="button"
            class="p-ctl p-ctl-small"
            :class="{ 'is-on': player.playMode !== 'order' }"
            :aria-label="modeLabel"
            :title="modeLabel"
            @click="player.cycleMode"
          >
            <Icon :name="modeIcon" :size="17" />
          </button>
        </div>
        <div class="player-progress">
          <span class="time">{{ formatDuration(player.currentTime) }}</span>
          <input
            class="range progress-range"
            type="range"
            min="0"
            :max="progressMax"
            step="0.1"
            :value="progressValue"
            :style="{ '--fill': `${progressPercent}%` }"
            :disabled="!player.currentSong"
            aria-label="播放进度"
            @input="onSeek"
          />
          <span class="time">{{ formatDuration(player.duration) }}</span>
        </div>
      </div>

      <div class="player-extra">
        <span v-if="player.currentSong?.genre" class="player-genre">{{ player.currentSong.genre }}</span>
        <button
          type="button"
          class="p-ctl p-ctl-small"
          :aria-label="player.volume === 0 ? '取消静音' : '静音'"
          @click="player.toggleMute"
        >
          <Icon :name="player.volume === 0 ? 'mute' : 'volume'" :size="18" />
        </button>
        <input
          class="range volume-range"
          type="range"
          min="0"
          max="100"
          :value="player.volume"
          :style="{ '--fill': `${player.volume}%` }"
          aria-label="音量"
          @input="onVolume"
        />
        <button
          type="button"
          class="p-ctl p-ctl-small queue-toggle"
          :class="{ 'is-on': queueOpen }"
          aria-label="播放队列"
          title="播放队列"
          @click="queueOpen = !queueOpen"
        >
          <Icon name="queue" :size="18" />
        </button>
      </div>
      </footer>
    </Transition>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { usePlayerStore } from '@/stores/player'
import { useFavoriteStore } from '@/stores/favorite'
import { formatDuration } from '../utils/format'
import CoverArt from './CoverArt.vue'
import EqualizerBars from './EqualizerBars.vue'
import EmptyState from './EmptyState.vue'
import Icon from './Icon.vue'

const player = usePlayerStore()
const favoriteStore = useFavoriteStore()
const queueOpen = ref(false)
const rootRef = ref(null)

const progressMax = computed(() => Math.max(Number(player.duration) || 0, 1))
const progressValue = computed(() => Math.min(Math.max(0, Number(player.currentTime) || 0), progressMax.value))
const progressPercent = computed(() => {
  if (!player.currentSong) return 0
  return Math.min(100, (progressValue.value / progressMax.value) * 100)
})

const modeLabel = computed(() => {
  if (player.playMode === 'one') return '单曲循环'
  if (player.playMode === 'shuffle') return '随机播放'
  return '顺序播放'
})

const modeIcon = computed(() => {
  if (player.playMode === 'one') return 'repeat-one'
  if (player.playMode === 'shuffle') return 'shuffle'
  return 'repeat'
})

function onSeek(event) {
  player.seek(Number(event.target.value))
}

function onVolume(event) {
  player.setVolume(Number(event.target.value))
}

function playAt(index) {
  player.playAt(index)
}

function toggleFavorite() {
  if (player.currentSong) favoriteStore.toggle(player.currentSong.id)
}

function closePlayer() {
  player.clear()
}

function onDocClick(event) {
  if (queueOpen.value && rootRef.value && !rootRef.value.contains(event.target)) {
    queueOpen.value = false
  }
}

watch(
  () => player.currentSong,
  (song) => {
    if (!song) queueOpen.value = false
  }
)

onMounted(() => document.addEventListener('pointerdown', onDocClick))
onBeforeUnmount(() => document.removeEventListener('pointerdown', onDocClick))
</script>

<style scoped>
.player-wrap {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 16px;
  z-index: 500;
  padding: 0 20px;
  pointer-events: none;
}

.player-bar {
  pointer-events: auto;
  position: relative;
  width: min(1320px, 100%);
  margin: 0 auto;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(310px, 1.25fr) minmax(0, 1fr);
  align-items: center;
  gap: 22px;
  padding: 12px 18px 12px 14px;
  border-radius: 24px;
  background: rgba(var(--surface-rgb), 0.94);
  border: 1px solid rgba(var(--ink-rgb), 0.1);
  box-shadow: 0 24px 60px rgba(var(--shadow-rgb), 0.5), inset 0 1px 0 rgba(var(--ink-rgb), 0.06);
  backdrop-filter: blur(24px) saturate(140%);
}

.player-close {
  position: absolute;
  top: 7px;
  right: 12px;
  z-index: 2;
  display: grid;
  place-items: center;
  width: 22px;
  height: 22px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: rgba(var(--ink-rgb), 0.06);
  color: var(--muted);
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease;
}

.player-close:hover {
  color: var(--text);
  background: rgba(var(--ink-rgb), 0.14);
}

.player-info {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.player-cover {
  position: relative;
  flex-shrink: 0;
  border-radius: 14px;
  transition: box-shadow 0.3s ease;
}

.player-cover.is-playing {
  box-shadow: 0 0 0 2px rgba(var(--lime-rgb), 0.5), 0 0 24px rgba(var(--lime-rgb), 0.16);
}

.player-meta {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.player-meta strong {
  font-size: 14px;
  font-weight: 650;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.player-meta span {
  font-size: 11.5px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.player-fav.is-liked {
  color: var(--orange);
}

.player-center {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

.player-controls {
  display: flex;
  align-items: center;
  gap: 13px;
}

.p-ctl {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: transparent;
  color: var(--text-soft);
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease, transform 0.2s ease;
}

.p-ctl:hover:not(:disabled) {
  color: var(--text);
  background: rgba(var(--ink-rgb), 0.07);
}

.p-ctl:active:not(:disabled) {
  transform: scale(0.94);
}

.p-ctl:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.p-ctl-play:disabled {
  opacity: 0.82;
  background: var(--lime);
  color: rgba(11, 12, 16, 0.5);
}

.p-ctl-small {
  width: 32px;
  height: 32px;
  color: var(--muted);
}

.p-ctl.is-on {
  color: var(--accent);
}

.p-ctl-play {
  width: 44px;
  height: 44px;
  color: #0b0c10;
  background: var(--lime);
  box-shadow: 0 8px 22px rgba(var(--lime-rgb), 0.22);
}

.p-ctl-play:hover:not(:disabled) {
  color: #0b0c10;
  background: var(--lime-soft);
  transform: scale(1.05);
}

.player-progress {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
}

.time {
  width: 36px;
  flex-shrink: 0;
  text-align: center;
  font-size: 11px;
  font-variant-numeric: tabular-nums;
  color: var(--muted);
}

.progress-range {
  flex: 1;
  min-width: 0;
}

.range {
  -webkit-appearance: none;
  appearance: none;
  height: 18px;
  margin: 0;
  background: transparent;
  cursor: pointer;
  --fill: 0%;
}

.range:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.range::-webkit-slider-runnable-track {
  height: 4px;
  border-radius: 999px;
  background: linear-gradient(
    to right,
    var(--lime) 0,
    var(--lime) var(--fill),
    rgba(var(--ink-rgb), 0.14) var(--fill),
    rgba(var(--ink-rgb), 0.14) 100%
  );
}

.range::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 11px;
  height: 11px;
  margin-top: -3.5px;
  border-radius: 50%;
  background: var(--text);
  border: 0;
  box-shadow: 0 0 0 4px rgba(var(--lime-rgb), 0.14);
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.range:hover::-webkit-slider-thumb {
  transform: scale(1.2);
  box-shadow: 0 0 0 6px rgba(var(--lime-rgb), 0.18);
}

.range::-moz-range-track {
  height: 4px;
  border-radius: 999px;
  background: rgba(var(--ink-rgb), 0.14);
}

.range::-moz-range-progress {
  height: 4px;
  border-radius: 999px;
  background: var(--lime);
}

.range::-moz-range-thumb {
  width: 11px;
  height: 11px;
  border-radius: 50%;
  background: var(--text);
  border: 0;
}

.player-extra {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  min-width: 0;
}

.player-genre {
  display: inline-flex;
  align-items: center;
  height: 24px;
  padding: 0 10px;
  margin-right: 2px;
  border-radius: 999px;
  border: 1px solid var(--line);
  font-size: 11px;
  font-weight: 600;
  color: var(--text-soft);
  white-space: nowrap;
}

.volume-range {
  width: 84px;
  flex-shrink: 0;
}

.queue-toggle.is-on {
  color: var(--accent);
  background: rgba(var(--lime-rgb), 0.1);
}

.queue-panel {
  pointer-events: auto;
  position: absolute;
  right: max(20px, calc((100vw - 1320px) / 2));
  bottom: calc(100% + 12px);
  width: min(380px, calc(100vw - 24px));
  max-height: min(520px, 68vh);
  display: flex;
  flex-direction: column;
  padding: 20px;
  border-radius: 24px;
  background: rgba(var(--surface-rgb), 0.98);
  border: 1px solid rgba(var(--ink-rgb), 0.11);
  box-shadow: 0 30px 80px rgba(var(--shadow-rgb), 0.6);
  backdrop-filter: blur(24px);
}

.queue-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.queue-head h3 {
  margin-top: 8px;
  font-size: 19px;
  font-weight: 700;
  letter-spacing: -0.01em;
}

.queue-head h3 em {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  height: 22px;
  padding: 0 7px;
  margin-left: 6px;
  border-radius: 999px;
  font-style: normal;
  font-size: 11px;
  color: var(--accent);
  background: rgba(var(--lime-rgb), 0.1);
  vertical-align: middle;
}

.queue-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow-y: auto;
  margin: 0 -6px;
  padding: 2px 6px 2px;
}

.queue-item {
  display: flex;
  align-items: center;
  gap: 11px;
  width: 100%;
  padding: 8px 8px;
  border: 0;
  border-radius: 14px;
  background: transparent;
  color: var(--text);
  text-align: left;
  cursor: pointer;
  font-family: inherit;
  transition: background 0.2s ease;
}

.queue-item:hover {
  background: rgba(var(--ink-rgb), 0.05);
}

.queue-item.is-active {
  background: rgba(var(--lime-rgb), 0.08);
}

.queue-item.is-active strong {
  color: var(--accent);
}

.queue-item :deep(.eq) {
  color: var(--accent);
}

.queue-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.queue-info strong {
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.queue-info small {
  font-size: 11px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.queue-dur {
  flex-shrink: 0;
  font-size: 11px;
  font-variant-numeric: tabular-nums;
  color: var(--muted);
}

.queue-panel :deep(.empty-state) {
  padding: 26px 12px 12px;
}

.queue-pop-enter-active,
.queue-pop-leave-active {
  transition: opacity 0.22s ease, transform 0.28s var(--ease);
  transform-origin: bottom right;
}

.queue-pop-enter-from,
.queue-pop-leave-to {
  opacity: 0;
  transform: translateY(10px) scale(0.97);
}

.bar-slide-enter-active,
.bar-slide-leave-active {
  transition: transform 0.36s var(--ease), opacity 0.28s ease;
}

.bar-slide-enter-from,
.bar-slide-leave-to {
  opacity: 0;
  transform: translateY(120%);
}

@media (max-width: 1080px) {
  .player-genre {
    display: none;
  }

  .player-bar {
    grid-template-columns: minmax(0, 1fr) minmax(280px, 1.2fr) auto;
    gap: 14px;
  }
}

@media (max-width: 860px) {
  .player-wrap {
    bottom: 10px;
    padding: 0 10px;
  }

  .player-bar {
    grid-template-columns: minmax(0, 1fr) auto;
    gap: 10px;
    padding: 9px 12px;
    border-radius: 20px;
  }

  .player-extra,
  .player-progress {
    display: none;
  }

  .player-center {
    flex-direction: row;
  }

  .player-controls {
    gap: 4px;
  }

  .p-ctl-small {
    display: none;
  }

  .player-cover :deep(.cover-art) {
    width: 44px !important;
    height: 44px !important;
  }

  .queue-panel {
    right: 10px;
    bottom: calc(100% + 10px);
  }
}

@media (max-width: 480px) {
  .player-fav {
    display: none;
  }

  .player-meta strong {
    font-size: 13px;
  }

  .player-meta span {
    font-size: 10.5px;
  }

  .p-ctl {
    width: 32px;
    height: 32px;
  }

  .p-ctl-play {
    width: 40px;
    height: 40px;
  }
}
</style>
