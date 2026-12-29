<template>
  <div class="home">
    <!-- ============ HERO ============ -->
    <section class="hero container">
      <div class="hero-copy">
        <span class="eyebrow"><i></i> CURATED SOUND · VOL. 01</span>
        <h1>
          <span class="line">听见</span>
          <span class="line">光的<span class="serif accent">方向</span></span>
        </h1>
        <p class="hero-en serif">Chasing light, one track at a time.</p>
        <p class="hero-desc">
          在喧嚣之外，留一处给耳朵的栖息地。这里收藏歌手、专辑与每一段值得反复聆听的旋律——戴上耳机，让夜晚开始发光。
        </p>

        <div class="hero-actions">
          <button type="button" class="btn btn-primary btn-lg hero-play" @click="playFeatured">
            <span class="cta-disc">
              <Icon :name="isFeaturedPlaying ? 'pause' : 'play'" :size="15" />
            </span>
            {{ isFeaturedPlaying ? '暂停播放' : '播放本周主打' }}
          </button>
          <router-link to="/songs" class="btn btn-outline btn-lg">
            探索全部曲库
            <Icon name="arrow-up-right" :size="17" />
          </router-link>
        </div>

        <div class="hero-stats">
          <div class="stat">
            <strong>{{ pad2(stats.songs) }}</strong>
            <span>首歌曲</span>
          </div>
          <div class="stat">
            <strong>{{ pad2(stats.artists) }}</strong>
            <span>位歌手</span>
          </div>
          <div class="stat">
            <strong>{{ pad2(stats.albums) }}</strong>
            <span>张专辑</span>
          </div>
          <div class="stat">
            <strong>{{ pad2(stats.genres) }}</strong>
            <span>种流派</span>
          </div>
        </div>
      </div>

      <div class="hero-stage">
        <span class="stage-glow" aria-hidden="true"></span>
        <span class="stage-word serif" aria-hidden="true">LUMEN</span>
        <span class="stage-index serif" aria-hidden="true">01 <i>/ 04</i></span>

        <div class="vinyl" :class="{ 'is-spinning': isFeaturedPlaying }" aria-hidden="true">
          <div class="vinyl-label">
            <CoverArt
              :src="featured?.coverUrl"
              :title="featured?.title || 'Lumen Radio'"
              :seed="featured ? `song-${featured.id}` : 'lumen-radio'"
              kind="album"
              :radius="50"
            />
          </div>
        </div>

        <button
          type="button"
          class="feature-cover"
          :aria-label="featured ? `播放主打歌曲 ${featured.title}` : '播放本周主打'"
          @click="playFeatured"
        >
          <CoverArt
            :src="featured?.coverUrl"
            :title="featured?.title || 'Lumen After Dark'"
            :seed="featured ? `song-${featured.id}` : 'lumen-radio'"
            kind="album"
            :radius="28"
          />
          <span class="stage-play" :class="{ 'is-playing': isFeaturedPlaying }">
            <Icon :name="isFeaturedPlaying ? 'pause' : 'play'" :size="20" />
          </span>
        </button>

        <div class="float-card now-card">
          <span class="now-eq"><EqualizerBars :active="isFeaturedPlaying || !featured" /></span>
          <div class="now-copy">
            <small>{{ featured ? 'NOW SPINNING' : 'LUMEN RADIO' }}</small>
            <strong>{{ featured?.title || 'Lumen After Dark' }}</strong>
            <span>
              {{ featured ? `${featured.artistName || '未知歌手'} · ${featured.genre || '未分类'}` : '等待你的第一首歌' }}
            </span>
          </div>
        </div>

        <div class="float-card pitch-card">
          <span class="pitch-mark serif">“</span>
          <div>
            <p>音乐是时间的形状。</p>
            <small>— LUMEN NOTES</small>
          </div>
        </div>
      </div>
    </section>

    <!-- ============ TICKER ============ -->
    <div class="ticker" aria-hidden="true">
      <div class="ticker-track">
        <div v-for="g in 2" :key="g" class="ticker-group">
          <template v-for="(word, index) in tickerItems" :key="`${g}-${index}`">
            <span :class="{ outline: index % 2 === 1 }">{{ word }}</span>
            <i>✦</i>
          </template>
        </div>
      </div>
    </div>

    <!-- ============ BANNERS ============ -->
    <section v-if="banners.length" class="section container banner-section">
      <div class="banner-carousel" @mouseenter="pauseBanner" @mouseleave="resumeBanner">
        <div class="banner-track" :style="{ transform: `translateX(-${bannerIndex * 100}%)` }">
          <article
            v-for="banner in banners"
            :key="banner.id"
            class="banner-slide"
            :class="{ 'is-link': banner.linkType !== 'NONE' }"
            @click="handleBannerClick(banner)"
          >
            <img class="banner-img" :src="resolveAssetUrl(banner.imageUrl)" :alt="banner.title || '轮播图'" />
            <span class="banner-shade" aria-hidden="true"></span>
            <div class="banner-info">
              <span class="eyebrow"><i></i> FEATURED</span>
              <h3>{{ banner.title || '精选推荐' }}</h3>
              <span v-if="banner.linkType !== 'NONE'" class="banner-cta">
                {{ banner.linkType === 'SONG' ? '立即聆听' : '了解更多' }}
                <Icon name="arrow-up-right" :size="14" />
              </span>
            </div>
          </article>
        </div>

        <template v-if="banners.length > 1">
          <button type="button" class="banner-nav is-prev" aria-label="上一张" @click.stop="prevBanner">
            <Icon name="chevron-left" :size="18" />
          </button>
          <button type="button" class="banner-nav is-next" aria-label="下一张" @click.stop="nextBanner">
            <Icon name="chevron-right" :size="18" />
          </button>
          <div class="banner-dots">
            <button
              v-for="(banner, index) in banners"
              :key="banner.id"
              type="button"
              class="banner-dot"
              :class="{ 'is-active': index === bannerIndex }"
              :aria-label="`第 ${index + 1} 张`"
              @click.stop="goBanner(index)"
            ></button>
          </div>
        </template>
      </div>
    </section>

    <!-- ============ TRENDING ============ -->
    <section class="section container">
      <div class="section-head">
        <div>
          <span class="eyebrow"><i></i> TRENDING NOW</span>
          <h2>本周热榜<span class="serif">Trending</span></h2>
          <p>按播放热度实时排序。点击任意一行，让旋律从此刻开始。</p>
        </div>
        <router-link to="/songs" class="section-link">
          查看全部歌曲
          <Icon name="arrow-right" :size="16" />
        </router-link>
      </div>

      <div class="trend-grid">
        <div class="chart-panel">
          <template v-if="loading">
            <div v-for="n in 5" :key="n" class="chart-skeleton">
              <span class="skeleton sk-no"></span>
              <span class="skeleton sk-cover"></span>
              <div class="sk-lines">
                <span class="skeleton sk-title"></span>
                <span class="skeleton sk-sub"></span>
              </div>
              <span class="skeleton sk-tag"></span>
            </div>
          </template>

          <template v-else-if="hotSongs.length">
            <button
              v-for="(song, index) in hotSongs.slice(0, 5)"
              :key="song.id"
              type="button"
              class="chart-row"
              :class="{ 'is-active': isCurrent(song) }"
              @click="playSong(song)"
            >
              <span class="chart-no">{{ pad2(index + 1) }}</span>
              <span class="chart-cover">
                <CoverArt :src="song.coverUrl" :title="song.title" :seed="`song-${song.id}`" :size="56" :radius="14" />
                <span class="chart-cover-mask">
                  <Icon :name="isCurrent(song) && player.isPlaying ? 'pause' : 'play'" :size="20" />
                </span>
              </span>
              <span class="chart-text">
                <strong>{{ song.title }}</strong>
                <span>{{ song.artistName || '未知歌手' }} · {{ song.albumName || '未知专辑' }}</span>
              </span>
              <span class="chart-genre">{{ song.genre || '未分类' }}</span>
              <span class="chart-plays">{{ formatCount(song.playCount) }} 次播放</span>
              <span class="chart-dur">{{ formatDuration(song.duration) }}</span>
              <span class="chart-go">
                <Icon :name="isCurrent(song) && player.isPlaying ? 'pause' : 'play'" :size="14" />
              </span>
            </button>
          </template>

          <EmptyState
            v-else
            icon="music"
            title="曲库还在等待第一首歌"
            text="请确认后端服务已启动，或前往 STUDIO 上传歌曲。"
          />
        </div>

        <aside v-if="featuredAlbum" class="editor-pick">
          <div class="pick-head">
            <span class="eyebrow"><i></i> EDITOR'S PICK</span>
            <span class="pick-year serif">{{ formatYear(featuredAlbum.releaseDate) }}</span>
          </div>

          <div class="pick-stage">
            <span class="pick-glow" aria-hidden="true"></span>
            <button
              type="button"
              class="pick-art"
              :aria-label="`查看专辑 ${featuredAlbum.title}`"
              @click="goAlbum(featuredAlbum)"
            >
              <CoverArt
                :src="featuredAlbum.coverUrl"
                :title="featuredAlbum.title"
                :seed="`album-${featuredAlbum.id}`"
                kind="album"
                :radius="22"
              />
              <span class="pick-play"><Icon name="arrow-up-right" :size="20" /></span>
            </button>
            <div class="pick-sticker" aria-hidden="true">
              <span class="serif">AOTW</span>
              <small>ALBUM OF<br />THE WEEK</small>
            </div>
          </div>

          <div class="pick-copy">
            <span class="pick-cap">本周专辑 · No. 01</span>
            <h3>{{ featuredAlbum.title }}</h3>
            <p>{{ featuredAlbum.artistName || '未知歌手' }} · {{ formatYear(featuredAlbum.releaseDate) }}</p>
          </div>

          <div class="pick-foot">
            <span>{{ formatDate(featuredAlbum.releaseDate) }} 发行</span>
            <button type="button" class="section-link" @click="goAlbum(featuredAlbum)">
              查看专辑
              <Icon name="arrow-right" :size="14" />
            </button>
          </div>
        </aside>

        <aside v-else class="editor-pick editor-pick-empty">
          <div class="pick-head">
            <span class="eyebrow"><i></i> EDITOR'S PICK</span>
          </div>
          <EmptyState compact icon="album" title="唱片架待上架" text="在后台上传第一张专辑后，本周推荐会出现在这里。" />
        </aside>
      </div>
    </section>

    <!-- ============ ARTISTS ============ -->
    <section class="section container">
      <div class="section-head">
        <div>
          <span class="eyebrow"><i></i> THE VOICES</span>
          <h2>声音的创作者<span class="serif">Voices</span></h2>
          <p>每一位歌手都是一种独特的频率。找到打动你的那个声音，然后听完它的全部作品。</p>
        </div>
        <router-link to="/artists" class="section-link">
          全部歌手
          <Icon name="arrow-right" :size="16" />
        </router-link>
      </div>

      <div v-if="loading" class="artist-grid">
        <div v-for="n in 4" :key="n" class="artist-card artist-card-skeleton">
          <span class="skeleton sk-portrait"></span>
          <div class="sk-lines">
            <span class="skeleton sk-title"></span>
            <span class="skeleton sk-sub"></span>
            <span class="skeleton sk-sub short"></span>
          </div>
        </div>
      </div>

      <div v-else-if="artists.length" class="artist-grid">
        <article v-for="(artist, index) in artists.slice(0, 4)" :key="artist.id" class="artist-card">
          <router-link :to="{ path: '/songs', query: { artistId: artist.id } }" class="artist-card-link">
            <span class="artist-portrait">
              <CoverArt :src="artist.avatar" :title="artist.name" :seed="`artist-${artist.id}`" kind="artist" :radius="0" />
            </span>
            <span class="artist-info">
              <span class="artist-meta">ARTIST · {{ pad2(index + 1) }}</span>
              <h3>{{ artist.name }}</h3>
              <p>{{ artist.intro || '这位歌手还没有留下简介，但声音已经准备好了。' }}</p>
              <span class="artist-foot">
                收听作品
                <Icon name="arrow-up-right" :size="14" />
              </span>
            </span>
          </router-link>
          <button
            type="button"
            class="artist-play"
            :aria-label="`播放 ${artist.name} 的歌曲`"
            @click="playArtist(artist)"
          >
            <Icon :name="isArtistPlaying(artist) ? 'pause' : 'play'" :size="17" />
          </button>
        </article>
      </div>

      <EmptyState v-else icon="mic" title="还没有歌手入驻" text="后台上传歌手资料后，这里会展示他们的声音。" />
    </section>

    <!-- ============ ALBUMS ============ -->
    <section class="section container">
      <div class="section-head">
        <div>
          <span class="eyebrow"><i></i> ALBUM SHELF</span>
          <h2>本月唱片架<span class="serif">On Rotation</span></h2>
          <p>一张专辑就是一个完整的世界。挑一张封面，从头听到尾。</p>
        </div>
        <router-link to="/albums" class="section-link">
          全部专辑
          <Icon name="arrow-right" :size="16" />
        </router-link>
      </div>

      <div v-if="loading" class="album-grid">
        <div v-for="n in 4" :key="n" class="album-card album-card-skeleton">
          <span class="skeleton sk-album"></span>
          <span class="skeleton sk-title"></span>
          <span class="skeleton sk-sub"></span>
        </div>
      </div>

      <div v-else-if="albums.length" class="album-grid">
        <article v-for="(album, index) in albums.slice(0, 4)" :key="album.id" class="album-card">
          <button
            type="button"
            class="album-art"
            :aria-label="`查看专辑 ${album.title}`"
            @click="goAlbum(album)"
          >
            <CoverArt
              :src="album.coverUrl"
              :title="album.title"
              :seed="`album-${album.id}`"
              kind="album"
              :radius="0"
            />
            <span class="album-top">
              <span class="album-index serif">0{{ index + 1 }}</span>
              <span class="album-kind">ALBUM</span>
            </span>
            <span class="album-shade"></span>
            <span class="album-play">
              <Icon name="play" :size="18" />
            </span>
          </button>
          <div class="album-info">
            <div class="album-copy">
              <router-link :to="{ path: '/songs', query: { albumId: album.id } }" class="album-title">
                {{ album.title }}
              </router-link>
              <p>{{ album.artistName || '未知歌手' }} · {{ formatYear(album.releaseDate) }}</p>
            </div>
            <span class="album-arrow"><Icon name="arrow-up-right" :size="16" /></span>
          </div>
        </article>
      </div>

      <EmptyState v-else icon="album" title="唱片架还是空的" text="上架第一张专辑，让它成为这里的开篇。" />
    </section>

    <!-- ============ CTA ============ -->
    <section class="section container">
      <div class="cta-banner">
        <div class="cta-copy">
          <span class="eyebrow"><i></i> YOUR PRIVATE FREQUENCY</span>
          <h2>把喜欢的声音，<br /><span class="serif">收进自己的频率。</span></h2>
        </div>
        <div class="cta-right">
          <p>收藏、歌单、评分与评论——登录后，让每一次心动都有迹可循。</p>
          <router-link :to="auth.isLoggedIn && !auth.isGuest ? '/user' : '/login'" class="btn cta-btn btn-lg">
            {{ auth.isLoggedIn && !auth.isGuest ? '进入个人中心' : '免费创建账号' }}
            <Icon name="arrow-right" :size="17" />
          </router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { publicApi } from '@/api/public'
import { usePlayerStore } from '@/stores/player'
import { useAuthStore } from '@/stores/auth'
import CoverArt from '../components/CoverArt.vue'
import EmptyState from '../components/EmptyState.vue'
import EqualizerBars from '../components/EqualizerBars.vue'
import Icon from '../components/Icon.vue'
import { formatCount, formatDate, formatDuration, formatYear, pad2, resolveAssetUrl } from '../utils/format'

const router = useRouter()
const player = usePlayerStore()
const auth = useAuthStore()

const loading = ref(true)
const hotSongs = ref([])
const artists = ref([])
const albums = ref([])
const genres = ref([])
const stats = reactive({ songs: 0, artists: 0, albums: 0, genres: 0 })

const banners = ref([])
const bannerIndex = ref(0)
let bannerTimer = null

const tickerItems = [
  '新歌首发',
  '独立精选',
  '流行 · 摇滚 · 民谣 · 电子',
  '24/7 在线聆听',
  'LUMEN SOUND ARCHIVE',
  '把夜晚调成你的频率'
]

const featured = computed(() => hotSongs.value[0] || null)
const featuredAlbum = computed(() => albums.value[0] || null)
const isFeaturedPlaying = computed(
  () => !!featured.value && player.currentSong?.id === featured.value.id && player.isPlaying
)

function isCurrent(song) {
  return player.currentSong?.id === song.id
}

function playFeatured() {
  if (!featured.value) return
  player.togglePlay(featured.value, hotSongs.value)
}

function playSong(song) {
  player.togglePlay(song, hotSongs.value)
}

function artistSongs(artist) {
  return hotSongs.value.filter((song) => song.artistId === artist.id)
}

function isArtistPlaying(artist) {
  return player.isPlaying && player.currentSong?.artistId === artist.id
}

function playArtist(artist) {
  const list = artistSongs(artist)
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

function goAlbum(album) {
  router.push({ path: '/songs', query: { albumId: album.id } })
}

function stopBannerTimer() {
  if (bannerTimer) {
    clearInterval(bannerTimer)
    bannerTimer = null
  }
}

function startBannerTimer() {
  stopBannerTimer()
  if (banners.value.length > 1) {
    bannerTimer = setInterval(() => {
      bannerIndex.value = (bannerIndex.value + 1) % banners.value.length
    }, 5000)
  }
}

function goBanner(index) {
  bannerIndex.value = index
  startBannerTimer()
}

function nextBanner() {
  if (!banners.value.length) return
  bannerIndex.value = (bannerIndex.value + 1) % banners.value.length
  startBannerTimer()
}

function prevBanner() {
  if (!banners.value.length) return
  bannerIndex.value = (bannerIndex.value - 1 + banners.value.length) % banners.value.length
  startBannerTimer()
}

function pauseBanner() {
  stopBannerTimer()
}

function resumeBanner() {
  startBannerTimer()
}

async function handleBannerClick(banner) {
  if (banner.linkType === 'URL' && banner.linkUrl) {
    window.open(banner.linkUrl, '_blank', 'noopener')
    return
  }
  if (banner.linkType === 'SONG' && banner.linkId) {
    try {
      const song = await publicApi.song(banner.linkId)
      if (song?.id) player.playSong(song, [song])
    } catch (e) {
      // 拦截器已提示
    }
  }
}

onMounted(async () => {
  try {
    const [songRes, artistRes, albumRes, genreRes, bannerRes] = await Promise.all([
      publicApi.songs({ page: 1, size: 200 }),
      publicApi.artists(),
      publicApi.albums(),
      publicApi.genres(),
      publicApi.banners()
    ])
    hotSongs.value = songRes?.records || []
    stats.songs = songRes?.total || 0
    artists.value = artistRes || []
    stats.artists = artists.value.length
    albums.value = albumRes || []
    stats.albums = albums.value.length
    genres.value = genreRes || []
    stats.genres = genres.value.length
    banners.value = bannerRes || []
    bannerIndex.value = 0
    startBannerTimer()
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
})

onBeforeUnmount(stopBannerTimer)
</script>

<style scoped>
/* ============ HERO ============ */
.hero {
  display: grid;
  grid-template-columns: minmax(0, 1.04fr) minmax(0, 0.96fr);
  align-items: center;
  gap: 24px;
  padding-top: 30px;
  min-height: 610px;
}

.hero-copy {
  position: relative;
  z-index: 5;
  padding-bottom: 12px;
}

.hero-copy h1 {
  margin-top: 20px;
  font-size: clamp(58px, 7vw, 104px);
  line-height: 0.98;
  letter-spacing: -0.055em;
  font-weight: 800;
}

.hero-copy h1 .line {
  display: block;
}

.hero-copy h1 .accent {
  display: inline-block;
  margin-left: 0.04em;
  color: var(--accent);
  font-size: 1.04em;
  font-weight: 500;
  transform: translateY(0.035em);
}

.hero-en {
  margin-top: 16px;
  font-size: clamp(18px, 1.7vw, 23px);
  color: rgba(var(--fg-rgb), 0.55);
}

.hero-desc {
  margin-top: 14px;
  max-width: 474px;
  font-size: 14.5px;
  line-height: 1.8;
  color: var(--muted);
}

.hero-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}

.hero-play {
  padding-left: 10px;
}

.cta-disc {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  color: var(--accent);
  background: #0b0c10;
  transition: transform 0.3s var(--ease);
}

.hero-play:hover .cta-disc {
  transform: rotate(14deg) scale(1.05);
}

.hero-stats {
  display: flex;
  align-items: stretch;
  margin-top: 36px;
}

.stat {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 0 30px;
  border-left: 1px solid var(--line);
}

.stat:first-child {
  padding-left: 0;
  border-left: 0;
}

.stat strong {
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 36px;
  font-weight: 500;
  line-height: 1;
}

.stat:first-child strong {
  color: var(--accent);
}

.stat span {
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: var(--muted);
  white-space: nowrap;
}

/* ---------- HERO STAGE ---------- */
.hero-stage {
  position: relative;
  height: 560px;
  min-width: 0;
}

.stage-glow {
  position: absolute;
  inset: 10% 2% 8% 6%;
  border-radius: 50%;
  background: radial-gradient(circle at 55% 45%, rgba(var(--lime-rgb), 0.25), rgba(255, 112, 67, 0.11) 42%, transparent 70%);
  filter: blur(46px);
  pointer-events: none;
}

.stage-word {
  position: absolute;
  top: 2px;
  right: -10px;
  font-size: clamp(80px, 8.8vw, 126px);
  font-weight: 600;
  letter-spacing: -0.06em;
  line-height: 1;
  color: transparent;
  -webkit-text-stroke: 1px rgba(var(--fg-rgb), 0.13);
  white-space: nowrap;
  pointer-events: none;
  user-select: none;
}

.stage-index {
  position: absolute;
  top: 2px;
  left: 8px;
  z-index: 3;
  font-size: 23px;
  color: var(--accent);
}

.stage-index i {
  font-style: normal;
  font-size: 13px;
  color: var(--dim);
  margin-left: 3px;
}

.vinyl {
  position: absolute;
  z-index: 1;
  top: 58px;
  right: -26px;
  width: 358px;
  height: 358px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background:
    radial-gradient(circle at 36% 30%, rgba(var(--ink-rgb), 0.16), transparent 34%),
    repeating-radial-gradient(circle at 50% 50%, #0f1116 0 2px, #1b1e26 2px 4px);
  box-shadow: 0 34px 70px rgba(var(--shadow-rgb), 0.58), inset 0 0 0 2px rgba(var(--ink-rgb), 0.06);
  animation: vinyl-spin 22s linear infinite;
  animation-play-state: paused;
}

.vinyl.is-spinning {
  animation-play-state: running;
}

.vinyl::after {
  content: '';
  position: absolute;
  inset: 22px;
  border-radius: 50%;
  border: 1px solid rgba(var(--ink-rgb), 0.07);
  pointer-events: none;
}

.vinyl-label {
  width: 124px;
  height: 124px;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 0 0 6px rgba(var(--shadow-rgb), 0.28);
}

@keyframes vinyl-spin {
  to {
    transform: rotate(360deg);
  }
}

.feature-cover {
  position: absolute;
  z-index: 2;
  top: 82px;
  left: 4px;
  width: clamp(280px, 28vw, 356px);
  padding: 0;
  border: 0;
  border-radius: 28px;
  background: none;
  cursor: pointer;
  transform: rotate(-5deg);
  box-shadow: 0 46px 90px rgba(var(--shadow-rgb), 0.62), 0 0 0 1px rgba(var(--ink-rgb), 0.08);
  transition: transform 0.55s var(--ease), box-shadow 0.55s var(--ease);
}

.feature-cover::before {
  content: '';
  position: absolute;
  inset: -13px;
  border-radius: 39px;
  border: 1px solid rgba(var(--fg-rgb), 0.14);
  pointer-events: none;
}

.feature-cover:hover {
  transform: rotate(-2deg) translateY(-8px);
  box-shadow: 0 58px 100px rgba(var(--shadow-rgb), 0.68), 0 0 0 1px rgba(var(--lime-rgb), 0.2);
}

.stage-play {
  position: absolute;
  right: 18px;
  bottom: 18px;
  z-index: 2;
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  color: #0b0c10;
  background: var(--lime);
  box-shadow: 0 14px 30px rgba(var(--shadow-rgb), 0.36);
  transition: transform 0.3s var(--ease), background 0.2s ease;
}

.feature-cover:hover .stage-play {
  transform: scale(1.08);
  background: var(--lime-soft);
}

.stage-play.is-playing {
  color: #fff;
  background: var(--orange);
}

.float-card {
  position: absolute;
  z-index: 4;
  border-radius: 18px;
  border: 1px solid rgba(var(--ink-rgb), 0.12);
  background: rgba(var(--surface-rgb), 0.82);
  box-shadow: 0 22px 48px rgba(var(--shadow-rgb), 0.42);
  backdrop-filter: blur(22px) saturate(140%);
}

.now-card {
  left: -10px;
  bottom: 44px;
  display: flex;
  align-items: center;
  gap: 13px;
  max-width: 320px;
  padding: 14px 18px 14px 15px;
}

.now-eq {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  color: var(--accent);
  background: rgba(var(--lime-rgb), 0.1);
  flex-shrink: 0;
}

.now-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.now-copy small {
  font-size: 8.5px;
  font-weight: 750;
  letter-spacing: 0.17em;
  color: var(--accent);
}

.now-copy strong {
  font-size: 14.5px;
  font-weight: 650;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.now-copy span {
  font-size: 11.5px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pitch-card {
  right: 0;
  bottom: 2px;
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 13px 17px 13px 14px;
  background: rgba(255, 112, 67, 0.93);
  border-color: rgba(var(--ink-rgb), 0.2);
  color: #1b0c06;
  transform: rotate(2deg);
}

.pitch-mark {
  font-size: 34px;
  line-height: 0.8;
  font-weight: 700;
}

.pitch-card p {
  font-size: 12.5px;
  font-weight: 700;
  line-height: 1.4;
  white-space: nowrap;
}

.pitch-card small {
  display: block;
  margin-top: 3px;
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.14em;
  opacity: 0.62;
}

/* ============ TICKER ============ */
.ticker {
  position: relative;
  margin-top: 24px;
  padding: 19px 0;
  border-top: 1px solid var(--line);
  border-bottom: 1px solid var(--line);
  overflow: hidden;
  background: rgba(var(--ink-rgb), 0.018);
}

.ticker-track {
  display: flex;
  width: max-content;
  animation: ticker-move 42s linear infinite;
}

.ticker:hover .ticker-track {
  animation-play-state: paused;
}

.ticker-group {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.ticker-group span {
  padding: 0 26px;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.1em;
  color: var(--text-soft);
  white-space: nowrap;
}

.ticker-group span.outline {
  color: transparent;
  -webkit-text-stroke: 1px rgba(var(--fg-rgb), 0.42);
}

.ticker-group i {
  font-style: normal;
  font-size: 11px;
  color: var(--accent);
}

@keyframes ticker-move {
  to {
    transform: translateX(-50%);
  }
}

/* ============ TRENDING ============ */
.trend-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.52fr) minmax(300px, 0.88fr);
  gap: 24px;
  align-items: stretch;
}

.chart-panel {
  padding: 14px 10px 10px;
  border-radius: 28px;
  background: linear-gradient(180deg, rgba(var(--ink-rgb), 0.042), rgba(var(--ink-rgb), 0.014));
  border: 1px solid var(--line);
}

.chart-row {
  display: flex;
  align-items: center;
  gap: 14px;
  width: 100%;
  padding: 12px 14px;
  border: 0;
  border-radius: 19px;
  background: transparent;
  color: var(--text);
  text-align: left;
  font-family: inherit;
  cursor: pointer;
  transition: background 0.22s ease;
}

.chart-row + .chart-row {
  margin-top: 2px;
}

.chart-row:hover {
  background: rgba(var(--ink-rgb), 0.045);
}

.chart-row.is-active {
  background: linear-gradient(90deg, rgba(var(--lime-rgb), 0.1), rgba(var(--lime-rgb), 0.02));
}

.chart-no {
  width: 36px;
  flex-shrink: 0;
  text-align: center;
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 23px;
  color: var(--dim);
  transition: color 0.2s ease;
}

.chart-row:first-child .chart-no,
.chart-row:hover .chart-no,
.chart-row.is-active .chart-no {
  color: var(--accent);
}

.chart-cover {
  position: relative;
  width: 56px;
  height: 56px;
  flex-shrink: 0;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 10px 22px rgba(var(--shadow-rgb), 0.3);
}

.chart-cover-mask {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  color: var(--accent);
  background: rgba(11, 12, 16, 0.46);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.chart-row:hover .chart-cover-mask,
.chart-row.is-active .chart-cover-mask {
  opacity: 1;
}

.chart-text {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.chart-text strong {
  font-size: 15.5px;
  font-weight: 650;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.2s ease;
}

.chart-row:hover .chart-text strong,
.chart-row.is-active .chart-text strong {
  color: var(--accent);
}

.chart-text span {
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.chart-genre {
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
  flex-shrink: 0;
}

.chart-plays {
  width: 84px;
  flex-shrink: 0;
  text-align: right;
  font-size: 11.5px;
  color: var(--muted);
  white-space: nowrap;
}

.chart-dur {
  width: 40px;
  flex-shrink: 0;
  text-align: right;
  font-size: 12px;
  font-variant-numeric: tabular-nums;
  color: var(--muted);
}

.chart-go {
  display: grid;
  place-items: center;
  width: 30px;
  height: 30px;
  flex-shrink: 0;
  border-radius: 50%;
  border: 1px solid transparent;
  color: var(--dim);
  transition: all 0.2s ease;
}

.chart-row:hover .chart-go,
.chart-row.is-active .chart-go {
  color: #0b0c10;
  background: var(--lime);
  border-color: var(--accent);
}

.chart-skeleton {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
}

.sk-no {
  width: 30px;
  height: 22px;
}

.sk-cover {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  flex-shrink: 0;
}

.sk-lines {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.sk-title {
  display: block;
  width: 46%;
  height: 14px;
}

.sk-sub {
  display: block;
  width: 64%;
  height: 11px;
  opacity: 0.7;
}

.sk-sub.short {
  width: 38%;
}

.sk-tag {
  width: 58px;
  height: 24px;
  border-radius: 999px;
  margin-left: auto;
}

.chart-skeleton :deep(.skeleton) {
  margin: 0;
}

/* ---------- EDITOR'S PICK ---------- */
.editor-pick {
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding: 24px;
  border-radius: 28px;
  background:
    radial-gradient(circle at 74% 22%, rgba(var(--lime-rgb), 0.15), transparent 44%),
    linear-gradient(160deg, #1b1e29, #12141b 72%);
  border: 1px solid var(--line);
}

.pick-head {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.pick-year {
  font-size: 23px;
  color: rgba(var(--fg-rgb), 0.48);
}

.pick-stage {
  position: relative;
  display: flex;
  justify-content: center;
  padding: 16px 8px 18px;
}

.pick-glow {
  position: absolute;
  top: 10%;
  left: 18%;
  width: 64%;
  aspect-ratio: 1;
  border-radius: 50%;
  background: rgba(var(--lime-rgb), 0.28);
  filter: blur(56px);
  pointer-events: none;
}

.pick-art {
  position: relative;
  z-index: 1;
  width: min(76%, 268px);
  padding: 0;
  border: 0;
  border-radius: 22px;
  overflow: hidden;
  background: none;
  cursor: pointer;
  box-shadow: 0 28px 56px rgba(var(--shadow-rgb), 0.55);
  transform: rotate(2.5deg);
  transition: transform 0.5s var(--ease), box-shadow 0.5s var(--ease);
}

.pick-art:hover {
  transform: rotate(0deg) scale(1.025);
  box-shadow: 0 34px 64px rgba(var(--shadow-rgb), 0.62);
}

.pick-art :deep(.cover-art) {
  border-radius: 0;
}

.pick-play {
  position: absolute;
  right: 14px;
  bottom: 14px;
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 50%;
  color: #0b0c10;
  background: var(--lime);
  box-shadow: 0 10px 22px rgba(var(--shadow-rgb), 0.3);
  transition: transform 0.3s var(--ease);
}

.pick-art:hover .pick-play {
  transform: rotate(45deg);
}

.pick-sticker {
  position: absolute;
  z-index: 2;
  left: 2px;
  bottom: 12px;
  width: 88px;
  height: 88px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #1b0c06;
  background: var(--orange);
  border: 1px solid rgba(var(--ink-rgb), 0.22);
  box-shadow: 0 16px 32px rgba(var(--shadow-rgb), 0.38);
  transform: rotate(-11deg);
}

.pick-sticker .serif {
  font-size: 25px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: 0.03em;
}

.pick-sticker small {
  margin-top: 4px;
  font-size: 7.5px;
  font-weight: 800;
  letter-spacing: 0.12em;
  line-height: 1.35;
  text-align: center;
}

.pick-copy {
  position: relative;
  z-index: 2;
  margin-top: 4px;
}

.pick-cap {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: var(--accent);
}

.pick-copy h3 {
  margin-top: 7px;
  font-size: clamp(26px, 2.4vw, 32px);
  font-weight: 780;
  letter-spacing: -0.03em;
  line-height: 1.12;
}

.pick-copy p {
  margin-top: 7px;
  font-size: 13px;
  color: var(--muted);
}

.pick-foot {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 18px;
  border-top: 1px solid var(--line);
  font-size: 12px;
  color: var(--muted);
}

.pick-foot .section-link {
  font-size: 12px;
  padding: 4px 0;
}

.editor-pick-empty {
  justify-content: flex-start;
}

.editor-pick-empty :deep(.empty-state) {
  flex: 1;
}

/* ============ ARTISTS ============ */
.artist-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}

.artist-card {
  position: relative;
  border-radius: 26px;
  background: linear-gradient(145deg, rgba(var(--ink-rgb), 0.042), rgba(var(--ink-rgb), 0.014));
  border: 1px solid var(--line);
  overflow: hidden;
  transition: transform 0.35s var(--ease), border-color 0.3s ease, background 0.3s ease;
}

.artist-card:hover {
  transform: translateY(-4px);
  border-color: rgba(var(--lime-rgb), 0.24);
  background: linear-gradient(145deg, rgba(var(--lime-rgb), 0.06), rgba(var(--ink-rgb), 0.014));
}

.artist-card-link {
  display: flex;
  align-items: center;
  gap: 26px;
  min-height: 214px;
  padding: 26px 82px 26px 26px;
  color: inherit;
  text-decoration: none;
}

.artist-portrait {
  position: relative;
  width: clamp(112px, 11vw, 156px);
  aspect-ratio: 1;
  flex-shrink: 0;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 22px 44px rgba(var(--shadow-rgb), 0.4), 0 0 0 1px rgba(var(--ink-rgb), 0.12);
  transition: transform 0.5s var(--ease);
}

.artist-card:hover .artist-portrait {
  transform: scale(1.045) rotate(-3deg);
}

.artist-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.artist-meta {
  font-size: 9.5px;
  font-weight: 750;
  letter-spacing: 0.16em;
  color: var(--dim);
}

.artist-info h3 {
  margin-top: 8px;
  font-size: clamp(24px, 2.4vw, 32px);
  font-weight: 780;
  letter-spacing: -0.035em;
  line-height: 1.1;
}

.artist-info p {
  margin-top: 10px;
  font-size: 12.5px;
  line-height: 1.72;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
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
  right: 24px;
  bottom: 28px;
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  padding: 0;
  border-radius: 50%;
  border: 1px solid var(--line-strong);
  background: rgba(11, 12, 16, 0.36);
  color: var(--text);
  cursor: pointer;
  transition: all 0.25s ease;
}

.artist-play:hover {
  color: #0b0c10;
  background: var(--lime);
  border-color: var(--accent);
  transform: scale(1.06);
}

.artist-card-skeleton {
  display: flex;
  align-items: center;
  gap: 26px;
  padding: 26px;
  min-height: 214px;
  pointer-events: none;
}

.artist-card-skeleton:hover {
  transform: none;
  border-color: var(--line);
  background: linear-gradient(145deg, rgba(var(--ink-rgb), 0.042), rgba(var(--ink-rgb), 0.014));
}

.sk-portrait {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  flex-shrink: 0;
}

/* ============ ALBUMS ============ */
.album-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 22px;
}

.album-card {
  min-width: 0;
}

.album-art {
  position: relative;
  display: block;
  width: 100%;
  padding: 0;
  border: 0;
  border-radius: 24px;
  overflow: hidden;
  background: none;
  cursor: pointer;
  box-shadow: 0 20px 42px rgba(var(--shadow-rgb), 0.32);
  transition: transform 0.45s var(--ease), box-shadow 0.45s var(--ease);
}

.album-art :deep(.cover-art) {
  transition: transform 0.65s var(--ease);
}

.album-card:hover .album-art {
  transform: translateY(-7px);
  box-shadow: 0 32px 56px rgba(var(--shadow-rgb), 0.46);
}

.album-card:hover .album-art :deep(.cover-art) {
  transform: scale(1.045);
}

.album-top {
  position: absolute;
  top: 14px;
  left: 14px;
  right: 14px;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
  mix-blend-mode: difference;
}

.album-index {
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 20px;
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
  background: linear-gradient(180deg, transparent 70%, rgba(8, 9, 12, 0.38) 100%);
  opacity: 0.9;
  transition: opacity 0.3s ease;
}

.album-play {
  position: absolute;
  right: 16px;
  bottom: 16px;
  z-index: 3;
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  border-radius: 50%;
  color: #0b0c10;
  background: var(--lime);
  box-shadow: 0 12px 24px rgba(var(--shadow-rgb), 0.35);
  opacity: 0;
  transform: translateY(8px) scale(0.92);
  transition: opacity 0.28s ease, transform 0.36s var(--ease);
}

.album-card:hover .album-play {
  opacity: 1;
  transform: translateY(0) scale(1);
}

.album-info {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
  margin-top: 15px;
  padding: 0 3px;
}

.album-copy {
  min-width: 0;
}

.album-title {
  display: block;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -0.02em;
  line-height: 1.3;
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
  margin-top: 4px;
  font-size: 12.5px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.album-arrow {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  border-radius: 50%;
  border: 1px solid var(--line);
  color: var(--muted);
  transition: all 0.25s ease;
}

.album-card:hover .album-arrow {
  color: #0b0c10;
  background: var(--lime);
  border-color: var(--accent);
  transform: rotate(45deg);
}

.album-card-skeleton .sk-album {
  display: block;
  width: 100%;
  aspect-ratio: 1;
  border-radius: 24px;
  margin-bottom: 16px;
}

.album-card-skeleton .sk-title {
  width: 62%;
  margin-bottom: 9px;
}

.album-card-skeleton .sk-sub {
  width: 42%;
}

/* ============ CTA ============ */
.cta-banner {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 40px;
  padding: 54px 58px;
  border-radius: 34px;
  color: #0b0c10;
  background: linear-gradient(115deg, #d9ff5f 0%, #c6f151 48%, #f3d45c 100%);
}

.cta-banner::before {
  content: '';
  position: absolute;
  top: -108px;
  right: -76px;
  width: 380px;
  height: 380px;
  border-radius: 50%;
  border: 52px solid rgba(11, 12, 16, 0.065);
  box-shadow: 0 0 0 38px rgba(11, 12, 16, 0.04);
  pointer-events: none;
}

.cta-banner::after {
  content: '';
  position: absolute;
  left: 42%;
  bottom: -130px;
  width: 230px;
  height: 230px;
  border-radius: 50%;
  border: 1px solid rgba(11, 12, 16, 0.12);
  pointer-events: none;
}

.cta-copy {
  position: relative;
  z-index: 1;
}

.cta-banner .eyebrow {
  color: rgba(11, 12, 16, 0.62);
}

.cta-banner .eyebrow > i {
  background: #0b0c10;
  box-shadow: 0 0 0 4px rgba(11, 12, 16, 0.11);
}

.cta-banner h2 {
  margin-top: 18px;
  font-size: clamp(32px, 4vw, 56px);
  line-height: 1.07;
  letter-spacing: -0.045em;
  font-weight: 800;
}

.cta-banner h2 .serif {
  font-weight: 500;
}

.cta-right {
  position: relative;
  z-index: 1;
  flex-shrink: 0;
  width: 340px;
  max-width: 100%;
}

.cta-right p {
  font-size: 14px;
  line-height: 1.78;
  color: rgba(11, 12, 16, 0.72);
}

.cta-btn {
  margin-top: 22px;
  color: #f3f0e8;
  background: #0b0c10;
  box-shadow: 0 16px 34px rgba(11, 12, 16, 0.24);
}

.cta-btn:hover {
  color: #0b0c10;
  background: #fff;
  transform: translateY(-2px);
  box-shadow: 0 20px 38px rgba(11, 12, 16, 0.2);
}

/* ============ RESPONSIVE ============ */
@media (max-width: 1240px) {
  .chart-plays {
    display: none;
  }
}

/* 1000-1160px 宽度下压缩首屏，保证在 1000×700 等小桌面视口中
   标题、按钮、统计与唱片舞台都能完整出现在播放器上方 */
@media (max-width: 1160px) {
  .hero {
    grid-template-columns: minmax(0, 1.04fr) minmax(0, 0.86fr);
    min-height: 0;
    padding-top: 18px;
    gap: 14px;
  }

  .hero-copy h1 {
    margin-top: 16px;
    font-size: clamp(50px, 6.2vw, 72px);
  }

  .hero-en {
    margin-top: 10px;
    font-size: 18px;
  }

  .hero-desc {
    margin-top: 12px;
    max-width: 470px;
    font-size: 13.5px;
    line-height: 1.7;
  }

  .hero-actions {
    margin-top: 22px;
  }

  .hero-actions .btn {
    height: 46px;
    padding: 0 20px;
    font-size: 13px;
  }

  .cta-disc {
    width: 30px;
    height: 30px;
  }

  .hero-stats {
    margin-top: 24px;
  }

  .stat {
    padding: 0 22px;
  }

  .stat strong {
    font-size: 30px;
  }

  .hero-stage {
    height: 450px;
  }

  .stage-word {
    top: 0;
    right: 0;
    font-size: 86px;
  }

  .stage-index {
    top: 0;
    left: 4px;
    font-size: 19px;
  }

  .feature-cover {
    top: 56px;
    left: 2%;
    width: clamp(210px, 26vw, 268px);
  }

  .feature-cover::before {
    inset: -9px;
    border-radius: 35px;
  }

  .stage-play {
    width: 44px;
    height: 44px;
    right: 13px;
    bottom: 13px;
  }

  .vinyl {
    top: 44px;
    right: 0;
    width: clamp(210px, 26vw, 272px);
    height: clamp(210px, 26vw, 272px);
  }

  .vinyl-label {
    width: 88px;
    height: 88px;
  }

  .now-card {
    left: 0;
    bottom: 22px;
    gap: 9px;
    padding: 10px 14px 10px 11px;
  }

  .now-eq {
    width: 29px;
    height: 29px;
  }

  .now-copy strong {
    font-size: 12.5px;
  }

  .now-copy span {
    font-size: 10.5px;
  }

  .pitch-card {
    right: 0;
    bottom: 0;
    padding: 9px 12px;
  }

  .pitch-card p {
    font-size: 11px;
  }

  .pitch-mark {
    font-size: 28px;
  }

  .chart-genre {
    display: none;
  }
}

@media (max-width: 920px) {
  .hero {
    grid-template-columns: 1fr;
    padding-top: 34px;
    min-height: 0;
    gap: 12px;
  }

  .hero-copy h1 {
    font-size: clamp(58px, 13vw, 96px);
  }

  .hero-stage {
    width: min(100%, 560px);
    height: 560px;
    margin: 8px auto 0;
  }

  .feature-cover {
    top: 72px;
    left: 8%;
    width: clamp(260px, 48vw, 350px);
  }

  .vinyl {
    top: 62px;
    right: 5%;
    width: clamp(280px, 48vw, 356px);
    height: clamp(280px, 48vw, 356px);
  }

  .now-card {
    left: 2%;
    bottom: 46px;
  }

  .pitch-card {
    right: 2%;
    bottom: 4px;
  }

  .trend-grid {
    grid-template-columns: 1fr;
  }

  .editor-pick {
    min-height: 480px;
  }

  .pick-art {
    width: min(56%, 250px);
  }

  .pick-sticker {
    left: calc(50% - 175px);
  }

  .artist-grid {
    grid-template-columns: 1fr;
  }

  .artist-card-link {
    min-height: 0;
  }

  .album-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 24px 18px;
  }

  .cta-banner {
    flex-direction: column;
    align-items: flex-start;
    padding: 40px 34px;
    gap: 24px;
  }

  .cta-right {
    width: 100%;
  }
}

@media (max-width: 620px) {
  .hero {
    padding-top: 28px;
  }

  .hero-copy h1 {
    font-size: clamp(54px, 17vw, 80px);
  }

  .hero-en {
    margin-top: 14px;
  }

  .hero-desc {
    font-size: 14px;
  }

  .hero-actions {
    margin-top: 26px;
    gap: 10px;
  }

  .hero-actions .btn {
    height: 48px;
    padding: 0 19px;
    font-size: 13.5px;
  }

  .hero-actions .hero-play {
    padding-left: 8px;
  }

  .cta-disc {
    width: 30px;
    height: 30px;
  }

  .hero-stats {
    margin-top: 34px;
    display: grid;
    grid-template-columns: repeat(4, 1fr);
  }

  .stat {
    padding: 0 0 0 12px;
    border-left: 1px solid var(--line);
  }

  .stat:first-child {
    padding-left: 0;
    border-left: 0;
  }

  .stat strong {
    font-size: 27px;
  }

  .stat span {
    font-size: 10px;
    letter-spacing: 0.02em;
  }

  .hero-stage {
    height: 430px;
    margin-top: 18px;
  }

  .stage-word {
    font-size: 74px;
    top: 10px;
    right: 0;
  }

  .stage-index {
    font-size: 18px;
    top: 6px;
    left: 2px;
  }

  .feature-cover {
    top: 56px;
    left: 4%;
    width: clamp(200px, 56vw, 262px);
  }

  .feature-cover::before {
    inset: -8px;
    border-radius: 34px;
  }

  .vinyl {
    top: 42px;
    right: 1%;
    width: clamp(200px, 52vw, 250px);
    height: clamp(200px, 52vw, 250px);
  }

  .vinyl-label {
    width: 84px;
    height: 84px;
  }

  .stage-play {
    width: 44px;
    height: 44px;
    right: 13px;
    bottom: 13px;
  }

  .now-card {
    left: 0;
    bottom: 48px;
    padding: 10px 13px 10px 11px;
    gap: 9px;
    max-width: 250px;
    border-radius: 15px;
  }

  .now-eq {
    width: 29px;
    height: 29px;
  }

  .now-copy strong {
    font-size: 12.5px;
  }

  .now-copy span {
    font-size: 10px;
  }

  .pitch-card {
    right: 0;
    bottom: 4px;
    padding: 10px 13px;
  }

  .pitch-card p {
    font-size: 11px;
  }

  .ticker {
    margin-top: 12px;
    padding: 14px 0;
  }

  .ticker-group span {
    padding: 0 18px;
    font-size: 12px;
  }

  .chart-panel {
    padding: 10px 6px 8px;
    border-radius: 22px;
  }

  .chart-row {
    gap: 10px;
    padding: 9px 8px;
    border-radius: 16px;
  }

  .chart-no {
    width: 26px;
    font-size: 19px;
  }

  .chart-cover {
    width: 48px;
    height: 48px;
    border-radius: 12px;
  }

  .chart-text strong {
    font-size: 14px;
  }

  .chart-text span {
    font-size: 11px;
  }

  .chart-go {
    width: 28px;
    height: 28px;
  }

  .chart-dur {
    display: none;
  }

  .editor-pick {
    min-height: 430px;
    padding: 20px;
    border-radius: 24px;
  }

  .pick-art {
    width: min(62%, 220px);
  }

  .pick-sticker {
    left: calc(50% - 140px);
    width: 74px;
    height: 74px;
  }

  .pick-sticker .serif {
    font-size: 21px;
  }

  .pick-sticker small {
    font-size: 6.5px;
  }

  .artist-card-link {
    gap: 17px;
    padding: 18px 64px 18px 18px;
  }

  .artist-portrait {
    width: 92px;
  }

  .artist-play {
    right: 14px;
    bottom: 18px;
    width: 40px;
    height: 40px;
  }

  .artist-card-skeleton {
    padding: 18px;
    gap: 17px;
    min-height: 0;
  }

  .sk-portrait {
    width: 92px;
    height: 92px;
  }

  .album-grid {
    gap: 20px 14px;
  }

  .album-art {
    border-radius: 18px;
  }

  .album-play {
    width: 38px;
    height: 38px;
    right: 10px;
    bottom: 10px;
    opacity: 1;
    transform: none;
  }

  .album-title {
    font-size: 15px;
  }

  .album-copy p {
    font-size: 11.5px;
  }

  .album-arrow {
    display: none;
  }

  .album-top {
    top: 10px;
    left: 10px;
    right: 10px;
  }

  .album-kind {
    display: none;
  }

  .cta-banner {
    padding: 32px 24px;
    border-radius: 26px;
  }

  .cta-banner h2 {
    font-size: 32px;
  }
}

@media (max-width: 400px) {
  .hero-stats .stat strong {
    font-size: 24px;
  }

  .stat span {
    font-size: 9px;
  }

  .hero-stage {
    height: 400px;
  }

  .now-card {
    max-width: 224px;
    bottom: 50px;
  }
}

/* ============ BANNERS ============ */
.banner-section {
  padding-top: 8px;
}

.banner-carousel {
  position: relative;
  overflow: hidden;
  border-radius: 24px;
  border: 1px solid rgba(18, 20, 26, 0.08);
  background: #0d0f15;
}

.banner-track {
  display: flex;
  transition: transform 0.5s var(--ease, ease);
}

.banner-slide {
  position: relative;
  flex: 0 0 100%;
  height: 320px;
  cursor: default;
}

.banner-slide.is-link {
  cursor: pointer;
}

.banner-img {
  position: absolute;
  inset: 0;
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(10, 11, 16, 0.78) 0%, rgba(10, 11, 16, 0.28) 55%, rgba(10, 11, 16, 0) 100%);
}

.banner-info {
  position: absolute;
  left: 40px;
  bottom: 36px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-width: 60%;
  color: #f3f0e8;
}

.banner-info h3 {
  font-family: var(--font-serif);
  font-size: 34px;
  font-weight: 600;
  line-height: 1.1;
}

.banner-cta {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  gap: 6px;
  margin-top: 6px;
  padding: 9px 18px;
  border-radius: 999px;
  background: var(--lime, #d9ff5f);
  color: #0b0c10;
  font-size: 12.5px;
  font-weight: 700;
}

.banner-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: rgba(243, 240, 232, 0.12);
  color: #f3f0e8;
  cursor: pointer;
  backdrop-filter: blur(8px);
  transition: background 0.2s ease;
}

.banner-nav:hover {
  background: rgba(243, 240, 232, 0.24);
}

.banner-nav.is-prev {
  left: 18px;
}

.banner-nav.is-next {
  right: 18px;
}

.banner-dots {
  position: absolute;
  right: 28px;
  bottom: 22px;
  display: flex;
  gap: 8px;
}

.banner-dot {
  width: 8px;
  height: 8px;
  padding: 0;
  border: 0;
  border-radius: 999px;
  background: rgba(243, 240, 232, 0.4);
  cursor: pointer;
  transition: width 0.2s ease, background 0.2s ease;
}

.banner-dot.is-active {
  width: 22px;
  background: var(--lime, #d9ff5f);
}

@media (max-width: 768px) {
  .banner-slide {
    height: 220px;
  }

  .banner-info {
    left: 22px;
    bottom: 22px;
    max-width: 82%;
  }

  .banner-info h3 {
    font-size: 24px;
  }
}
</style>
