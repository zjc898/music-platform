<template>
  <div class="track-row" :class="{ 'is-active': isCurrent, 'is-dense': dense }">
    <span v-if="showIndex" class="track-no">
      <EqualizerBars v-if="isCurrent && isPlaying" />
      <template v-else>{{ String(number).padStart(2, '0') }}</template>
    </span>

    <button type="button" class="track-main" :aria-label="`${isCurrent && isPlaying ? '暂停' : '播放'} ${song.title}`" @click="toggle">
      <span class="track-cover">
        <CoverArt :src="song.coverUrl" :title="song.title" :seed="`song-${song.id}`" :size="50" :radius="12" />
        <span class="track-cover-mask">
          <Icon :name="isCurrent && isPlaying ? 'pause' : 'play'" :size="18" />
        </span>
      </span>
      <span class="track-text">
        <strong>{{ song.title }}</strong>
        <small>{{ subtitle }}</small>
      </span>
    </button>

    <span v-if="showAlbum" class="track-album">{{ song.albumName || '未知专辑' }}</span>

    <span v-if="showGenre" class="track-genre">
      <span v-if="song.genre" class="mini-tag">{{ song.genre }}</span>
      <span v-else class="track-none">—</span>
    </span>

    <span v-if="showDuration" class="track-duration">{{ formatDuration(song.duration) }}</span>

    <div class="track-actions">
      <button
        v-if="showFavorite"
        type="button"
        class="icon-btn track-icon"
        :class="{ 'is-liked': favoriteStore.has(song.id) }"
        :aria-label="favoriteStore.has(song.id) ? '取消收藏' : '收藏'"
        @click="onFavorite"
      >
        <Icon :name="favoriteStore.has(song.id) ? 'heart-filled' : 'heart'" :size="17" />
      </button>
      <button
        v-if="showPlaylist"
        type="button"
        class="icon-btn track-icon"
        aria-label="加入歌单"
        @click="emit('playlist', song)"
      >
        <Icon name="plus" :size="18" />
      </button>
      <button
        v-if="showDetail"
        type="button"
        class="icon-btn track-icon"
        aria-label="歌曲详情"
        @click="emit('detail', song)"
      >
        <Icon name="info" :size="17" />
      </button>
      <button
        v-if="removeLabel"
        type="button"
        class="track-remove"
        @click="emit('remove', song)"
      >
        {{ removeLabel }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { usePlayerStore } from '@/stores/player'
import { useFavoriteStore } from '@/stores/favorite'
import { formatDuration } from '../utils/format'
import CoverArt from './CoverArt.vue'
import EqualizerBars from './EqualizerBars.vue'
import Icon from './Icon.vue'

const props = defineProps({
  song: { type: Object, required: true },
  queue: { type: Array, default: null },
  number: { type: Number, default: 1 },
  showIndex: { type: Boolean, default: true },
  showAlbum: { type: Boolean, default: true },
  showGenre: { type: Boolean, default: true },
  showDuration: { type: Boolean, default: true },
  showFavorite: { type: Boolean, default: false },
  showPlaylist: { type: Boolean, default: false },
  showDetail: { type: Boolean, default: false },
  removeLabel: { type: String, default: '' },
  meta: { type: String, default: '' },
  dense: { type: Boolean, default: false }
})

const emit = defineEmits(['detail', 'playlist', 'remove'])

const player = usePlayerStore()
const favoriteStore = useFavoriteStore()

const isCurrent = computed(() => player.currentSong?.id === props.song.id)
const isPlaying = computed(() => isCurrent.value && player.isPlaying)
const subtitle = computed(() => {
  if (props.meta) return props.meta
  const parts = [props.song.artistName || '未知歌手']
  if (props.showAlbum && props.song.albumName) parts.push(props.song.albumName)
  return parts.join(' · ')
})

function toggle() {
  const list = props.queue && props.queue.length ? props.queue : [props.song]
  player.togglePlay(props.song, list)
}

function onFavorite() {
  favoriteStore.toggle(props.song.id)
}
</script>

<style scoped>
.track-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 10px 14px;
  border-radius: 18px;
  border: 1px solid transparent;
  transition: background 0.22s ease, border-color 0.22s ease;
}

.track-row:hover {
  background: rgba(var(--ink-rgb), 0.045);
}

.track-row.is-active {
  background: linear-gradient(90deg, rgba(var(--lime-rgb), 0.09), rgba(var(--lime-rgb), 0.015));
  border-color: rgba(var(--lime-rgb), 0.14);
}

.track-no {
  width: 28px;
  flex-shrink: 0;
  text-align: center;
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 16px;
  color: var(--dim);
  display: inline-flex;
  justify-content: center;
}

.track-row.is-active .track-no {
  color: var(--accent);
}

.track-main {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 0;
  border: 0;
  background: transparent;
  color: inherit;
  text-align: left;
  cursor: pointer;
  font-family: inherit;
}

.track-cover {
  position: relative;
  width: 50px;
  height: 50px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 18px rgba(var(--shadow-rgb), 0.28);
}

.track-cover-mask {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  color: #0b0c10;
  background: var(--lime);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.track-main:hover .track-cover-mask,
.track-row.is-active .track-cover-mask {
  opacity: 1;
}

.track-text {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.track-text strong {
  font-size: 14.5px;
  font-weight: 650;
  color: var(--text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.2s ease;
}

.track-main:hover .track-text strong,
.track-row.is-active .track-text strong {
  color: var(--accent);
}

.track-text small {
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.track-album {
  width: 140px;
  flex-shrink: 0;
  font-size: 13px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.track-genre {
  width: 82px;
  flex-shrink: 0;
}

.mini-tag {
  display: inline-flex;
  align-items: center;
  height: 24px;
  padding: 0 10px;
  border-radius: 999px;
  border: 1px solid var(--line);
  font-size: 11px;
  font-weight: 600;
  color: var(--text-soft);
  white-space: nowrap;
}

.track-none {
  font-size: 12px;
  color: var(--dim);
}

.track-duration {
  width: 44px;
  flex-shrink: 0;
  text-align: right;
  font-size: 12.5px;
  font-variant-numeric: tabular-nums;
  color: var(--muted);
}

.track-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 2px;
  flex-shrink: 0;
  min-width: 96px;
}

.track-row:not(:has(.track-icon)):not(:has(.track-remove)) .track-actions {
  display: none;
}

.track-actions:empty {
  display: none;
}

.track-icon {
  width: 34px;
  height: 34px;
}

.track-icon.is-liked {
  color: var(--orange);
}

.track-remove {
  height: 32px;
  padding: 0 12px;
  border-radius: 999px;
  border: 1px solid transparent;
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
}

.track-remove:hover {
  color: var(--danger-text);
  background: rgba(255, 112, 67, 0.1);
  border-color: rgba(255, 112, 67, 0.22);
}

.track-row.is-dense {
  padding: 8px 12px;
}

@media (max-width: 1020px) {
  .track-album {
    display: none;
  }
}

@media (max-width: 860px) {
  .track-genre {
    display: none;
  }

  .track-actions {
    min-width: 0;
  }
}

@media (max-width: 620px) {
  .track-row {
    gap: 8px;
    padding: 8px 8px;
    border-radius: 15px;
  }

  .track-no {
    display: none;
  }

  .track-main {
    gap: 10px;
  }

  .track-cover {
    width: 46px;
    height: 46px;
  }

  .track-duration {
    display: none;
  }

  .track-text strong {
    font-size: 13.5px;
  }

  .track-icon {
    width: 31px;
    height: 31px;
  }

  .track-remove {
    padding: 0 9px;
  }
}
</style>
