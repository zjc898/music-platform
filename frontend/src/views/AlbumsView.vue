<template>
  <div class="albums-page">
    <section class="container page-hero albums-hero">
      <div class="hero-row">
        <div>
          <span class="eyebrow"><i></i> ALBUM SHELF · 专辑</span>
          <h1>唱片架上的<span class="serif">完整世界</span></h1>
          <p class="lead">共 <strong>{{ albums.length }}</strong> 张专辑。一张唱片，是一段被完整编排过的时间。</p>
        </div>
        <div class="shelf-mark" aria-hidden="true">
          <span class="serif">{{ pad2(albums.length) }}</span>
          <small>ALBUMS<br />IN ARCHIVE</small>
        </div>
      </div>
    </section>

    <section class="container">
      <div v-if="!loading && albums.length" class="filter-row">
        <button
          type="button"
          class="chip chip-sm"
          :class="{ 'is-active': activeArtist === '' }"
          @click="activeArtist = ''"
        >
          全部歌手
        </button>
        <button
          v-for="item in artistFilters"
          :key="item.id"
          type="button"
          class="chip chip-sm"
          :class="{ 'is-active': activeArtist === item.id }"
          @click="activeArtist = item.id"
        >
          {{ item.name }}
        </button>
        <span class="filter-count">显示 {{ filteredAlbums.length }} 张</span>
      </div>

      <div v-if="loading" class="album-grid">
        <article v-for="n in 4" :key="n" class="album-card album-skeleton">
          <span class="skeleton sk-art"></span>
          <span class="skeleton sk-title"></span>
          <span class="skeleton sk-sub"></span>
        </article>
      </div>

      <div v-else-if="filteredAlbums.length" class="album-grid">
        <article v-for="(album, index) in filteredAlbums" :key="album.id" class="album-card">
          <div class="album-art">
            <CoverArt
              :src="album.coverUrl"
              :title="album.title"
              :seed="`album-${album.id}`"
              kind="album"
              :radius="0"
            />
            <span class="album-top">
              <span class="album-index serif">{{ pad2(index + 1) }}</span>
              <span class="album-kind">ALBUM</span>
            </span>
            <span class="album-shade"></span>
            <span class="album-tracks">{{ albumTracks(album).length }} 首曲目</span>
            <button
              type="button"
              class="album-cover-link"
              :aria-label="`查看专辑 ${album.title}`"
              @click="goAlbum(album)"
            ></button>
            <button
              type="button"
              class="album-play"
              :class="{ 'is-playing': isAlbumPlaying(album) }"
              :aria-label="`${isAlbumPlaying(album) ? '暂停' : '播放'}专辑 ${album.title}`"
              @click="playAlbum(album)"
            >
              <Icon :name="isAlbumPlaying(album) ? 'pause' : 'play'" :size="19" />
            </button>
          </div>

          <div class="album-info">
            <div class="album-copy">
              <span class="album-year">{{ formatYear(album.releaseDate) }} · {{ formatDate(album.releaseDate) }}</span>
              <router-link :to="{ path: '/songs', query: { albumId: album.id } }" class="album-title">
                {{ album.title }}
              </router-link>
              <p>{{ album.artistName || '未知歌手' }}</p>
            </div>
            <div class="album-info-side">
              <button
                type="button"
                class="album-fav"
                :class="{ 'is-liked': favoriteStore.hasAlbum(album.id) }"
                :aria-label="favoriteStore.hasAlbum(album.id) ? '取消收藏专辑' : '收藏专辑'"
                @click="favoriteStore.toggleAlbum(album.id)"
              >
                <Icon :name="favoriteStore.hasAlbum(album.id) ? 'heart-filled' : 'heart'" :size="17" />
              </button>
              <router-link :to="{ path: '/songs', query: { albumId: album.id } }" class="album-arrow" aria-label="查看专辑歌曲">
                <Icon name="arrow-up-right" :size="17" />
              </router-link>
            </div>
          </div>
        </article>
      </div>

      <div v-else class="empty-wrap">
        <EmptyState
          icon="album"
          :title="activeArtist ? '这位歌手还没有专辑' : '唱片架还是空的'"
          :text="activeArtist ? '切换其他歌手看看，或者查看全部专辑。' : '上架第一张专辑，让它成为这里的开篇。'"
        >
          <button v-if="activeArtist" type="button" class="btn btn-primary btn-sm" @click="activeArtist = ''">查看全部专辑</button>
        </EmptyState>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { publicApi } from '@/api/public'
import { usePlayerStore } from '@/stores/player'
import { useFavoriteStore } from '@/stores/favorite'
import CoverArt from '../components/CoverArt.vue'
import EmptyState from '../components/EmptyState.vue'
import Icon from '../components/Icon.vue'
import { formatDate, formatYear, pad2 } from '../utils/format'

const router = useRouter()
const player = usePlayerStore()
const favoriteStore = useFavoriteStore()

const loading = ref(true)
const albums = ref([])
const songs = ref([])
const activeArtist = ref('')

const artistFilters = computed(() => {
  const map = new Map()
  albums.value.forEach((album) => {
    if (album.artistId && !map.has(album.artistId)) {
      map.set(album.artistId, { id: album.artistId, name: album.artistName || `歌手 #${album.artistId}` })
    }
  })
  return Array.from(map.values())
})

const filteredAlbums = computed(() => {
  if (!activeArtist.value) return albums.value
  return albums.value.filter((album) => album.artistId === activeArtist.value)
})

function albumTracks(album) {
  return songs.value.filter((song) => song.albumId === album.id)
}

function isAlbumPlaying(album) {
  return player.isPlaying && player.currentSong?.albumId === album.id
}

function playAlbum(album) {
  const list = albumTracks(album)
  if (!list.length) {
    goAlbum(album)
    return
  }
  if (player.currentSong?.albumId === album.id) {
    player.toggle()
    return
  }
  player.playSong(list[0], list)
}

function goAlbum(album) {
  router.push({ path: '/songs', query: { albumId: album.id } })
}

onMounted(async () => {
  try {
    const [albumRes, songRes] = await Promise.all([
      publicApi.albums(),
      publicApi.songs({ page: 1, size: 200 })
    ])
    albums.value = albumRes || []
    songs.value = songRes?.records || []
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.albums-hero {
  padding-bottom: 30px;
}

.hero-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 30px;
}

.shelf-mark {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
  padding-bottom: 8px;
}

.shelf-mark > .serif {
  font-size: clamp(68px, 7vw, 100px);
  line-height: 0.8;
  color: var(--accent);
}

.shelf-mark small {
  font-size: 9px;
  font-weight: 750;
  letter-spacing: 0.16em;
  line-height: 1.6;
  color: var(--dim);
}

.filter-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 28px;
}

.filter-count {
  margin-left: auto;
  font-size: 12px;
  color: var(--dim);
}

.album-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 28px 24px;
}

.album-card {
  min-width: 0;
}

.album-art {
  position: relative;
  border-radius: 26px;
  overflow: hidden;
  box-shadow: 0 24px 48px rgba(var(--shadow-rgb), 0.36);
  transition: transform 0.46s var(--ease), box-shadow 0.46s var(--ease);
}

.album-card:hover .album-art {
  transform: translateY(-7px);
  box-shadow: 0 36px 62px rgba(var(--shadow-rgb), 0.5);
}

.album-art :deep(.cover-art) {
  transition: transform 0.68s var(--ease);
}

.album-card:hover .album-art :deep(.cover-art) {
  transform: scale(1.045);
}

.album-cover-link {
  position: absolute;
  inset: 0;
  z-index: 2;
  padding: 0;
  border: 0;
  background: transparent;
  cursor: pointer;
}

.album-top {
  position: absolute;
  z-index: 3;
  top: 17px;
  left: 18px;
  right: 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
  mix-blend-mode: difference;
  pointer-events: none;
}

.album-index {
  font-size: 23px;
  line-height: 1;
}

.album-kind {
  font-size: 8.5px;
  font-weight: 800;
  letter-spacing: 0.18em;
}

.album-shade {
  position: absolute;
  inset: 0;
  z-index: 1;
  background: linear-gradient(180deg, transparent 72%, rgba(8, 9, 12, 0.42) 100%);
  pointer-events: none;
}

.album-tracks {
  position: absolute;
  z-index: 3;
  left: 18px;
  bottom: 20px;
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: rgba(255, 255, 255, 0.92);
  text-shadow: 0 1px 10px rgba(var(--shadow-rgb), 0.72);
  pointer-events: none;
}

.album-play {
  position: absolute;
  z-index: 4;
  right: 16px;
  bottom: 16px;
  display: grid;
  place-items: center;
  width: 50px;
  height: 50px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  color: #0b0c10;
  background: var(--lime);
  box-shadow: 0 14px 26px rgba(var(--shadow-rgb), 0.38);
  cursor: pointer;
  opacity: 0;
  transform: translateY(8px) scale(0.92);
  transition: opacity 0.26s ease, transform 0.36s var(--ease), background 0.2s ease;
}

.album-card:hover .album-play,
.album-play:focus-visible,
.album-play.is-playing {
  opacity: 1;
  transform: translateY(0) scale(1);
}

.album-play:hover {
  background: var(--lime-soft);
  transform: scale(1.06);
}

.album-play.is-playing {
  color: #fff;
  background: var(--orange);
}

.album-info {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-top: 17px;
  padding: 0 3px;
}

.album-copy {
  min-width: 0;
}

.album-year {
  display: block;
  margin-bottom: 6px;
  font-size: 9.5px;
  font-weight: 750;
  letter-spacing: 0.13em;
  color: var(--dim);
}

.album-title {
  display: block;
  font-size: clamp(19px, 1.8vw, 23px);
  font-weight: 750;
  letter-spacing: -0.025em;
  line-height: 1.2;
  color: var(--text);
  text-decoration: none;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.2s ease;
}

.album-title:hover {
  color: var(--accent);
}

.album-copy p {
  margin-top: 6px;
  font-size: 13px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.album-arrow {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  border-radius: 50%;
  border: 1px solid var(--line);
  color: var(--muted);
  text-decoration: none;
  transition: all 0.25s ease;
}

.album-info-side {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
  margin-top: 14px;
}

.album-fav {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  padding: 0;
  border-radius: 50%;
  border: 1px solid var(--line);
  background: transparent;
  color: var(--muted);
  cursor: pointer;
  transition: all 0.22s ease;
}

.album-fav:hover {
  color: var(--text);
  border-color: var(--line-strong);
}

.album-fav.is-liked {
  color: var(--orange);
  border-color: rgba(255, 112, 67, 0.32);
  background: rgba(255, 112, 67, 0.1);
}

.album-card:hover .album-arrow,
.album-arrow:hover {
  color: #0b0c10;
  background: var(--lime);
  border-color: var(--accent);
  transform: rotate(45deg);
}

.album-skeleton .sk-art {
  display: block;
  width: 100%;
  aspect-ratio: 1;
  border-radius: 26px;
  margin-bottom: 18px;
}

.album-skeleton .sk-title {
  display: block;
  width: 60%;
  height: 20px;
  margin-bottom: 10px;
}

.album-skeleton .sk-sub {
  display: block;
  width: 38%;
  height: 12px;
  opacity: 0.7;
}

.empty-wrap {
  border-radius: 28px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.02);
}

@media (max-width: 1024px) {
  .album-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 26px 18px;
  }

  .album-play {
    opacity: 1;
    transform: none;
  }
}

@media (max-width: 640px) {
  .shelf-mark {
    display: none;
  }

  .filter-count {
    width: 100%;
    margin-left: 0;
  }

  .album-grid {
    gap: 22px 14px;
  }

  .album-art {
    border-radius: 20px;
  }

  .album-play {
    width: 40px;
    height: 40px;
    right: 10px;
    bottom: 10px;
  }

  .album-top {
    top: 12px;
    left: 12px;
    right: 12px;
  }

  .album-kind {
    display: none;
  }

  .album-tracks {
    left: 12px;
    bottom: 14px;
    font-size: 9.5px;
  }

  .album-year {
    font-size: 8.5px;
    letter-spacing: 0.08em;
  }

  .album-title {
    font-size: 17px;
  }

  .album-copy p {
    font-size: 12px;
  }

  .album-arrow {
    display: none;
  }
}
</style>
