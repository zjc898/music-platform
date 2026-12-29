<template>
  <div class="artists-page">
    <section class="container page-hero artists-hero">
      <div class="hero-row">
        <div>
          <span class="eyebrow"><i></i> THE VOICES · 歌手</span>
          <h1>声音的<span class="serif">创作者</span></h1>
          <p class="lead">共 <strong>{{ artists.length }}</strong> 位歌手。每一种嗓音都是一条独特的频率，点击卡片，听完 TA 的全部作品。</p>
        </div>
        <div class="roster-search">
          <Icon name="search" :size="17" />
          <input v-model="keyword" type="search" placeholder="搜索歌手名字…" aria-label="搜索歌手" />
          <button v-if="keyword" type="button" aria-label="清空搜索" @click="keyword = ''">
            <Icon name="close" :size="14" />
          </button>
        </div>
      </div>
    </section>

    <section class="container">
      <div v-if="loading" class="artist-grid">
        <div v-for="n in 4" :key="n" class="artist-card artist-skeleton">
          <span class="skeleton sk-portrait"></span>
          <div class="sk-lines">
            <span class="skeleton sk-title"></span>
            <span class="skeleton sk-sub"></span>
            <span class="skeleton sk-sub short"></span>
          </div>
        </div>
      </div>

      <div v-else-if="filteredArtists.length" class="artist-grid">
        <article v-for="(artist, index) in filteredArtists" :key="artist.id" class="artist-card">
          <router-link :to="{ path: '/songs', query: { artistId: artist.id } }" class="artist-link">
            <span class="artist-portrait">
              <CoverArt :src="artist.avatar" :title="artist.name" :seed="`artist-${artist.id}`" kind="artist" :radius="0" />
            </span>
            <span class="artist-info">
              <span class="artist-meta">ARTIST · {{ pad2(index + 1) }}</span>
              <h3>{{ artist.name }}</h3>
              <p>{{ artist.intro || '这位歌手还没有留下简介，但声音已经准备好了。' }}</p>
              <span class="artist-tags">
                <span class="mini-tag">{{ artistTracks(artist.id).length }} 首作品</span>
                <span class="mini-tag">歌手</span>
              </span>
              <span class="artist-foot">
                查看全部歌曲
                <Icon name="arrow-up-right" :size="15" />
              </span>
            </span>
          </router-link>

          <button
            type="button"
            class="artist-fav"
            :class="{ 'is-liked': favoriteStore.hasArtist(artist.id) }"
            :aria-label="favoriteStore.hasArtist(artist.id) ? '取消收藏歌手' : '收藏歌手'"
            @click="favoriteStore.toggleArtist(artist.id)"
          >
            <Icon :name="favoriteStore.hasArtist(artist.id) ? 'heart-filled' : 'heart'" :size="17" />
          </button>

          <button
            type="button"
            class="artist-play"
            :class="{ 'is-playing': isPlayingArtist(artist.id) }"
            :aria-label="`播放 ${artist.name} 的歌曲`"
            @click="playArtist(artist)"
          >
            <Icon :name="isPlayingArtist(artist.id) ? 'pause' : 'play'" :size="18" />
          </button>
        </article>
      </div>

      <div v-else class="empty-wrap">
        <EmptyState
          icon="mic"
          :title="keyword ? '没有找到这位歌手' : '还没有歌手入驻'"
          :text="keyword ? '换一个关键词再试试，或者清空搜索查看全部歌手。' : '后台上传歌手资料后，这里会展示他们的声音。'"
        >
          <button v-if="keyword" type="button" class="btn btn-primary btn-sm" @click="keyword = ''">清空搜索</button>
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
import { pad2 } from '../utils/format'

const router = useRouter()
const player = usePlayerStore()
const favoriteStore = useFavoriteStore()

const loading = ref(true)
const artists = ref([])
const songs = ref([])
const keyword = ref('')

const filteredArtists = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  if (!kw) return artists.value
  return artists.value.filter((item) => {
    const name = (item.name || '').toLowerCase()
    const intro = (item.intro || '').toLowerCase()
    return name.includes(kw) || intro.includes(kw)
  })
})

function artistTracks(artistId) {
  return songs.value.filter((song) => song.artistId === artistId)
}

function isPlayingArtist(artistId) {
  return player.isPlaying && player.currentSong?.artistId === artistId
}

function playArtist(artist) {
  const list = artistTracks(artist.id)
  if (!list.length) {
    router.push({ path: '/songs', query: { artistId: artist.id } })
    return
  }
  if (player.currentSong?.artistId === artist.id) {
    player.toggle()
    return
  }
  player.playSong(list[0], list)
}

onMounted(async () => {
  try {
    const [artistRes, songRes] = await Promise.all([
      publicApi.artists(),
      publicApi.songs({ page: 1, size: 200 })
    ])
    artists.value = artistRes || []
    songs.value = songRes?.records || []
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.artists-hero {
  padding-bottom: 36px;
}

.hero-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 32px;
}

.roster-search {
  display: flex;
  align-items: center;
  gap: 9px;
  width: 272px;
  height: 48px;
  padding: 0 14px;
  flex-shrink: 0;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.04);
  color: var(--muted);
  transition: border-color 0.2s ease, background 0.2s ease;
}

.roster-search:focus-within {
  color: var(--text);
  border-color: rgba(var(--lime-rgb), 0.45);
  background: rgba(var(--ink-rgb), 0.06);
}

.roster-search input {
  flex: 1;
  min-width: 0;
  height: 100%;
  padding: 0;
  border: 0;
  outline: none;
  background: transparent;
  color: var(--text);
  font-size: 13.5px;
}

.roster-search input::placeholder {
  color: var(--dim);
}

.roster-search input::-webkit-search-cancel-button {
  display: none;
}

.roster-search button {
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: rgba(var(--ink-rgb), 0.08);
  color: var(--muted);
  cursor: pointer;
}

.artist-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 22px;
}

.artist-card {
  position: relative;
  border-radius: 28px;
  overflow: hidden;
  background: linear-gradient(145deg, rgba(var(--ink-rgb), 0.045), rgba(var(--ink-rgb), 0.012));
  border: 1px solid var(--line);
  transition: transform 0.36s var(--ease), border-color 0.3s ease, background 0.3s ease;
}

.artist-card:hover {
  transform: translateY(-5px);
  border-color: rgba(var(--lime-rgb), 0.24);
  background: linear-gradient(145deg, rgba(var(--lime-rgb), 0.06), rgba(var(--ink-rgb), 0.012));
}

.artist-link {
  display: flex;
  align-items: center;
  gap: 28px;
  min-height: 264px;
  padding: 28px 94px 28px 28px;
  color: inherit;
  text-decoration: none;
}

.artist-portrait {
  position: relative;
  width: clamp(124px, 12vw, 174px);
  aspect-ratio: 1;
  flex-shrink: 0;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 24px 46px rgba(var(--shadow-rgb), 0.42), 0 0 0 1px rgba(var(--ink-rgb), 0.12);
  transition: transform 0.55s var(--ease);
}

.artist-card:hover .artist-portrait {
  transform: scale(1.045) rotate(-3deg);
}

.artist-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  min-width: 0;
}

.artist-meta {
  font-size: 9.5px;
  font-weight: 750;
  letter-spacing: 0.16em;
  color: var(--dim);
}

.artist-info h3 {
  margin-top: 9px;
  font-size: clamp(25px, 2.5vw, 34px);
  font-weight: 790;
  letter-spacing: -0.035em;
  line-height: 1.08;
}

.artist-info p {
  margin-top: 11px;
  font-size: 13px;
  line-height: 1.75;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.artist-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 14px;
}

.artist-foot {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  margin-top: 16px;
  font-size: 12px;
  font-weight: 650;
  color: var(--text-soft);
  transition: color 0.2s ease, gap 0.2s ease;
}

.artist-card:hover .artist-foot {
  color: var(--accent);
  gap: 10px;
}

.artist-play {
  position: absolute;
  right: 26px;
  bottom: 30px;
  display: grid;
  place-items: center;
  width: 50px;
  height: 50px;
  padding: 0;
  border-radius: 50%;
  border: 1px solid var(--line-strong);
  background: rgba(11, 12, 16, 0.36);
  color: var(--text);
  cursor: pointer;
  transition: all 0.25s ease;
}

.artist-fav {
  position: absolute;
  right: 22px;
  top: 22px;
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  padding: 0;
  border-radius: 50%;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.04);
  color: var(--muted);
  cursor: pointer;
  transition: all 0.22s ease;
}

.artist-fav:hover {
  color: var(--text);
  border-color: var(--line-strong);
}

.artist-fav.is-liked {
  color: var(--orange);
  border-color: rgba(255, 112, 67, 0.32);
  background: rgba(255, 112, 67, 0.1);
}

.artist-play:hover,
.artist-play.is-playing {
  color: #0b0c10;
  background: var(--lime);
  border-color: var(--accent);
  transform: scale(1.06);
}

.artist-skeleton {
  display: flex;
  align-items: center;
  gap: 28px;
  padding: 28px;
  min-height: 264px;
  pointer-events: none;
}

.artist-skeleton:hover {
  transform: none;
  border-color: var(--line);
  background: linear-gradient(145deg, rgba(var(--ink-rgb), 0.045), rgba(var(--ink-rgb), 0.012));
}

.sk-portrait {
  width: clamp(124px, 12vw, 160px);
  aspect-ratio: 1;
  border-radius: 50%;
  flex-shrink: 0;
}

.sk-lines {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.sk-title {
  display: block;
  width: 52%;
  height: 22px;
}

.sk-sub {
  display: block;
  width: 86%;
  height: 12px;
  opacity: 0.7;
}

.sk-sub.short {
  width: 58%;
}

.empty-wrap {
  border-radius: 28px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.02);
}

@media (max-width: 1080px) {
  .artist-grid {
    grid-template-columns: 1fr;
  }

  .artist-link {
    min-height: 0;
  }
}

@media (max-width: 760px) {
  .hero-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 22px;
  }

  .roster-search {
    width: 100%;
  }
}

@media (max-width: 560px) {
  .artist-grid {
    gap: 14px;
  }

  .artist-link {
    gap: 16px;
    padding: 20px 66px 20px 18px;
  }

  .artist-portrait {
    width: 92px;
  }

  .artist-info h3 {
    font-size: 24px;
  }

  .artist-info p {
    font-size: 12px;
    -webkit-line-clamp: 2;
  }

  .artist-tags {
    margin-top: 10px;
  }

  .artist-tags .mini-tag:nth-child(2) {
    display: none;
  }

  .artist-foot {
    margin-top: 12px;
  }

  .artist-play {
    right: 14px;
    bottom: 20px;
    width: 42px;
    height: 42px;
  }

  .artist-skeleton {
    padding: 20px 18px;
    gap: 16px;
    min-height: 0;
  }

  .sk-portrait {
    width: 92px;
  }
}
</style>
