<template>
  <div class="songs-page">
    <section class="container page-hero library-hero">
      <span class="eyebrow"><i></i> THE LIBRARY · 歌曲库</span>
      <h1>所有声音，<span class="serif">在此汇流。</span></h1>
      <p class="lead">
        共 <strong>{{ total }}</strong> 首歌曲，跨越 {{ genres.length || '多' }} 种流派。试听、收藏、评分，或写下你与这首歌的故事。
      </p>
    </section>

    <section ref="toolbarRef" class="container library-body">
      <div class="library-toolbar">
        <form class="search-box" role="search" @submit.prevent="applyFilters">
          <Icon name="search" :size="18" />
          <input
            v-model="filters.keyword"
            type="search"
            placeholder="搜索歌名、歌手或专辑…"
            aria-label="搜索歌曲"
          />
          <button
            v-if="filters.keyword"
            type="button"
            class="search-clear"
            aria-label="清空搜索"
            @click="clearKeyword"
          >
            <Icon name="close" :size="14" />
          </button>
          <button type="submit" class="search-submit">搜索</button>
        </form>

        <div class="toolbar-selects">
          <label class="select-wrap">
            <span>流派</span>
            <select v-model="filters.genre" class="select" aria-label="按流派筛选" @change="applyFilters">
              <option value="">全部</option>
              <option v-for="g in genres" :key="g" :value="g">{{ g }}</option>
            </select>
          </label>
          <label class="select-wrap">
            <span>歌手</span>
            <select v-model="filters.artistId" class="select" aria-label="按歌手筛选" @change="applyFilters">
              <option value="">全部</option>
              <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
            </select>
          </label>
          <label class="select-wrap">
            <span>专辑</span>
            <select v-model="filters.albumId" class="select" aria-label="按专辑筛选" @change="applyFilters">
              <option value="">全部</option>
              <option v-for="al in albums" :key="al.id" :value="al.id">{{ al.title }}</option>
            </select>
          </label>
        </div>

        <div class="view-toggle" role="group" aria-label="切换视图">
          <button
            type="button"
            :class="{ 'is-active': viewMode === 'list' }"
            aria-label="列表视图"
            title="列表视图"
            @click="setView('list')"
          >
            <Icon name="list" :size="17" />
          </button>
          <button
            type="button"
            :class="{ 'is-active': viewMode === 'grid' }"
            aria-label="网格视图"
            title="网格视图"
            @click="setView('grid')"
          >
            <Icon name="grid" :size="16" />
          </button>
        </div>
      </div>

      <div class="genre-row">
        <div class="genre-chips">
          <button
            type="button"
            class="chip chip-sm"
            :class="{ 'is-active': !filters.genre }"
            @click="pickGenre('')"
          >
            全部风格
          </button>
          <button
            v-for="g in genres"
            :key="g"
            type="button"
            class="chip chip-sm"
            :class="{ 'is-active': filters.genre === g }"
            @click="pickGenre(g)"
          >
            {{ g }}
          </button>
        </div>
      </div>

      <div v-if="activeFilters.length" class="active-filter-row">
        <span class="active-label">当前筛选</span>
        <button
          v-for="item in activeFilters"
          :key="item.key"
          type="button"
          class="filter-chip"
          @click="removeFilter(item.key)"
        >
          {{ item.label }}
          <Icon name="close" :size="12" />
        </button>
        <button type="button" class="clear-filters" @click="resetFilters">清除全部</button>
      </div>

      <div class="result-bar">
        <span>
          {{ loading ? '正在读取曲库…' : `找到 ${total} 首歌曲` }}
          <em v-if="!loading">· 第 {{ page }} 页</em>
        </span>
        <button v-if="activeFilters.length" type="button" class="result-reset" @click="resetFilters">
          <Icon name="repeat" :size="13" />
          重置筛选
        </button>
      </div>

      <!-- 列表视图 -->
      <template v-if="viewMode === 'list'">
        <div class="track-panel">
          <template v-if="loading">
            <div v-for="n in 6" :key="n" class="track-skeleton">
              <span class="skeleton tsk-no"></span>
              <span class="skeleton tsk-cover"></span>
              <div class="tsk-lines">
                <span class="skeleton tsk-title"></span>
                <span class="skeleton tsk-sub"></span>
              </div>
              <span class="skeleton tsk-album"></span>
              <span class="skeleton tsk-tag"></span>
              <span class="skeleton tsk-dur"></span>
            </div>
          </template>

          <template v-else-if="songs.length">
            <TrackRow
              v-for="(song, index) in songs"
              :key="song.id"
              :song="song"
              :queue="songs"
              :number="(page - 1) * size + index + 1"
              show-favorite
              show-playlist
              show-detail
              @playlist="openPlaylist"
              @detail="openDetail"
            />
          </template>

          <EmptyState
            v-else
            icon="search"
            title="没有找到匹配的歌曲"
            text="换一个关键词，或者放宽筛选条件再试试。"
          >
            <button type="button" class="btn btn-primary btn-sm" @click="resetFilters">清空筛选条件</button>
          </EmptyState>
        </div>
      </template>

      <!-- 网格视图 -->
      <template v-else>
        <div v-if="loading" class="songs-grid">
          <div v-for="n in 8" :key="n" class="song-card song-card-skeleton">
            <span class="skeleton card-art"></span>
            <span class="skeleton card-title"></span>
            <span class="skeleton card-sub"></span>
          </div>
        </div>

        <div v-else-if="songs.length" class="songs-grid">
          <article
            v-for="(song, index) in songs"
            :key="song.id"
            class="song-card"
            :class="{ 'is-active': isCurrent(song) }"
          >
            <button
              type="button"
              class="song-card-art"
              :aria-label="`${isPlayingSong(song) ? '暂停' : '播放'} ${song.title}`"
              @click="playSong(song)"
            >
              <CoverArt :src="song.coverUrl" :title="song.title" :seed="`song-${song.id}`" :radius="0" />
              <span class="card-index serif">{{ pad2((page - 1) * size + index + 1) }}</span>
              <span class="card-shade"></span>
              <span class="card-play">
                <Icon :name="isPlayingSong(song) ? 'pause' : 'play'" :size="19" />
              </span>
            </button>
            <div class="song-card-body">
              <div class="song-card-top">
                <div class="song-card-copy">
                  <button type="button" class="song-card-title" @click="playSong(song)">{{ song.title }}</button>
                  <p>{{ song.artistName || '未知歌手' }} · {{ song.albumName || '未知专辑' }}</p>
                </div>
                <button
                  type="button"
                  class="icon-btn card-fav"
                  :class="{ 'is-liked': favoriteStore.has(song.id) }"
                  :aria-label="favoriteStore.has(song.id) ? '取消收藏' : '收藏'"
                  @click="favoriteStore.toggle(song.id)"
                >
                  <Icon :name="favoriteStore.has(song.id) ? 'heart-filled' : 'heart'" :size="17" />
                </button>
              </div>
              <div class="song-card-foot">
                <span class="mini-tag">{{ song.genre || '未分类' }}</span>
                <div class="song-card-links">
                  <button type="button" aria-label="加入歌单" @click="openPlaylist(song)">
                    <Icon name="plus" :size="15" />
                  </button>
                  <button type="button" @click="openDetail(song)">
                    歌词 · 评论
                    <Icon name="arrow-up-right" :size="13" />
                  </button>
                </div>
              </div>
            </div>
          </article>
        </div>

        <div v-else class="track-panel">
          <EmptyState
            icon="search"
            title="没有找到匹配的歌曲"
            text="换一个关键词，或者放宽筛选条件再试试。"
          >
            <button type="button" class="btn btn-primary btn-sm" @click="resetFilters">清空筛选条件</button>
          </EmptyState>
        </div>
      </template>

      <Pager
        v-if="!loading && total > 0"
        :page="page"
        :size="size"
        :total="total"
        @change="changePage"
      />
    </section>

    <!-- 歌曲详情 -->
    <BaseModal
      v-model="detailOpen"
      size="xl"
      eyebrow="TRACK NOTES"
      title="歌曲详情"
      :subtitle="detailSong ? `${detailSong.title} · ${detailSong.artistName || '未知歌手'}` : ''"
    >
      <div v-if="detailSong" class="detail-grid">
        <div class="detail-left">
          <div class="detail-cover">
            <CoverArt
              :src="detailSong.coverUrl"
              :title="detailSong.title"
              :seed="`song-${detailSong.id}`"
              kind="album"
              :radius="24"
            />
            <span class="detail-cover-tag serif">LUMEN · TRACK</span>
          </div>

          <div class="detail-titles">
            <h2>{{ detailSong.title }}</h2>
            <p>{{ detailSong.artistName || '未知歌手' }} · {{ detailSong.albumName || '未知专辑' }}</p>
          </div>

          <div class="detail-tags">
            <span class="mini-tag">{{ detailSong.genre || '未分类' }}</span>
            <span class="mini-tag">{{ formatDuration(detailSong.duration) }}</span>
            <span class="mini-tag">{{ formatCount(detailSong.playCount) }} 次播放</span>
            <span class="mini-tag">{{ formatCount(detailSong.downloadCount) }} 次下载</span>
          </div>

          <div class="detail-actions">
            <button type="button" class="btn btn-primary" @click="playDetail">
              <Icon :name="isPlayingSong(detailSong) ? 'pause' : 'play'" :size="16" />
              {{ isPlayingSong(detailSong) ? '暂停播放' : '立即播放' }}
            </button>
            <button
              type="button"
              class="btn btn-ghost"
              :class="{ 'is-liked-btn': favoriteStore.has(detailSong.id) }"
              @click="favoriteStore.toggle(detailSong.id)"
            >
              <Icon :name="favoriteStore.has(detailSong.id) ? 'heart-filled' : 'heart'" :size="16" />
              {{ favoriteStore.has(detailSong.id) ? '已收藏' : '收藏' }}
            </button>
            <button
              type="button"
              class="btn btn-ghost"
              :disabled="downloading || detailSong.isDownloadable !== 1"
              :title="detailSong.isDownloadable === 1 ? '下载这首歌曲' : '该歌曲未开放下载'"
              @click="handleDownload(detailSong)"
            >
              <Icon name="download" :size="16" />
              {{ downloading ? '下载中…' : detailSong.isDownloadable === 1 ? '下载' : '不可下载' }}
            </button>
            <button type="button" class="icon-btn detail-plus" aria-label="加入歌单" title="加入歌单" @click="openPlaylist(detailSong)">
              <Icon name="plus" :size="18" />
            </button>
          </div>

          <div class="detail-block rating-block">
            <div class="detail-block-head">
              <h4>你的评分</h4>
              <span class="serif">Your rating</span>
            </div>
            <template v-if="auth.isLoggedIn && !auth.isGuest">
              <div class="rating-row">
                <Stars v-model="myScore" :size="25" @change="submitRating" />
                <div class="rating-summary">
                  <strong>{{ formatScore(ratingInfo.averageScore) }}</strong>
                  <span>{{ ratingInfo.ratingCount || 0 }} 人参与</span>
                </div>
              </div>
              <p class="rating-hint">{{ ratingSaving ? '正在提交评分…' : '点击星星，为这首歌留下你的分数' }}</p>
            </template>
            <div v-else class="login-tip">
              <span>{{ auth.isGuest ? '游客模式仅可试听，登录后即可为这首歌评分' : '登录后即可为这首歌评分' }}</span>
              <button type="button" class="tip-link" @click="goLogin">去登录</button>
            </div>
          </div>
        </div>

        <div class="detail-right">
          <section class="detail-block lyrics-block">
            <div class="detail-block-head">
              <h4>歌词</h4>
              <span class="serif">Lyrics</span>
            </div>
            <pre class="lyrics" :class="{ 'is-empty': !detailSong.lyrics }">{{ detailSong.lyrics || '这首歌还没有歌词，闭上眼睛听吧。' }}</pre>
          </section>

          <section class="detail-block comments-block">
            <div class="detail-block-head">
              <h4>听众评论 <em>{{ commentTotal }}</em></h4>
              <span class="serif">Voices</span>
            </div>

            <div v-if="replyTarget" class="comment-reply-tip">
              <span>回复 <strong>{{ replyTarget.nickname || replyTarget.username || '听众' }}</strong>：{{ replyTarget.content }}</span>
              <button type="button" @click="cancelReply">取消回复</button>
            </div>

            <div v-if="auth.isLoggedIn && !auth.isGuest" class="comment-form">
              <CoverArt
                :src="auth.user?.avatar"
                :title="auth.displayName"
                :seed="`user-${auth.user?.id || 'me'}`"
                kind="artist"
                :size="36"
                :radius="50"
              />
              <div class="comment-input">
                <textarea
                  ref="commentInputRef"
                  v-model="commentContent"
                  class="form-control"
                  rows="2"
                  maxlength="500"
                  :placeholder="replyTarget ? '写下你的回复…' : '说说这首歌让你想起了什么…'"
                ></textarea>
                <div class="comment-form-foot">
                  <span>{{ commentContent.length }} / 500 · 提交后经审核通过才公开展示</span>
                  <button
                    type="button"
                    class="btn btn-primary btn-sm"
                    :disabled="commentSubmitting || !commentContent.trim()"
                    @click="submitComment"
                  >
                    <span v-if="commentSubmitting" class="spinner"></span>
                    {{ commentSubmitting ? '提交中…' : replyTarget ? '提交回复' : '发表评论' }}
                  </button>
                </div>
              </div>
            </div>
            <div v-else class="login-tip">
              <span>{{ auth.isGuest ? '游客模式仅可试听，登录后即可发表评论' : '登录后即可发表评论，和听众分享你的感受' }}</span>
              <button type="button" class="tip-link" @click="goLogin">去登录</button>
            </div>

            <div class="comment-list">
              <template v-if="commentLoading">
                <div v-for="n in 2" :key="n" class="comment-skeleton">
                  <span class="skeleton csk-avatar"></span>
                  <div class="csk-lines">
                    <span class="skeleton csk-name"></span>
                    <span class="skeleton csk-text"></span>
                  </div>
                </div>
              </template>

              <template v-else-if="comments.length">
                <article v-for="c in comments" :key="c.id" class="comment-item">
                  <CoverArt
                    :src="c.avatar"
                    :title="c.nickname || c.username || '听众'"
                    :seed="`user-${c.userId}`"
                    kind="artist"
                    :size="36"
                    :radius="50"
                  />
                  <div class="comment-main">
                    <div class="comment-meta">
                      <strong>{{ c.nickname || c.username || '匿名听众' }}</strong>
                      <span>{{ formatDateTime(c.createdAt) }}</span>
                      <button
                        v-if="auth.user?.id === c.userId"
                        type="button"
                        class="comment-del"
                        @click="removeComment(c)"
                      >
                        删除
                      </button>
                    </div>
                    <p>{{ c.content }}</p>
                    <div class="comment-actions">
                      <button
                        type="button"
                        class="comment-act"
                        :class="{ 'is-liked': c.likedByMe }"
                        :aria-pressed="!!c.likedByMe"
                        @click="toggleLike(c)"
                      >
                        <Icon :name="c.likedByMe ? 'heart-filled' : 'heart'" :size="13" />
                        {{ c.likeCount || 0 }}
                      </button>
                      <button v-if="auth.isLoggedIn && !auth.isGuest" type="button" class="comment-act" @click="startReply(c)">
                        <Icon name="comment" :size="13" />
                        回复
                      </button>
                    </div>

                    <div v-if="c.replies && c.replies.length" class="comment-replies">
                      <article v-for="r in c.replies" :key="r.id" class="comment-reply">
                        <CoverArt
                          :src="r.avatar"
                          :title="r.nickname || r.username || '听众'"
                          :seed="`user-${r.userId}`"
                          kind="artist"
                          :size="28"
                          :radius="50"
                        />
                        <div class="comment-main">
                          <div class="comment-meta">
                            <strong>{{ r.nickname || r.username || '匿名听众' }}</strong>
                            <span>{{ formatDateTime(r.createdAt) }}</span>
                            <button
                              v-if="auth.user?.id === r.userId"
                              type="button"
                              class="comment-del"
                              @click="removeComment(r)"
                            >
                              删除
                            </button>
                          </div>
                          <p>{{ r.content }}</p>
                        </div>
                      </article>
                    </div>
                  </div>
                </article>
              </template>

              <EmptyState
                v-else
                compact
                icon="comment"
                title="还没有评论"
                text="来写下第一条感受吧。"
              />
            </div>

            <div v-if="commentTotal > commentSize" class="comment-pager">
              <button type="button" :disabled="commentPage <= 1" aria-label="上一页评论" @click="changeCommentPage(commentPage - 1)">
                <Icon name="chevron-left" :size="15" />
              </button>
              <span>{{ commentPage }} / {{ commentPageCount }}</span>
              <button type="button" :disabled="commentPage >= commentPageCount" aria-label="下一页评论" @click="changeCommentPage(commentPage + 1)">
                <Icon name="chevron-right" :size="15" />
              </button>
            </div>
          </section>
        </div>
      </div>
    </BaseModal>

    <PlaylistPicker v-model="playlistOpen" :song="playlistSong" />
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { publicApi } from '@/api/public'
import { userApi } from '@/api/user'
import { useAuthStore } from '@/stores/auth'
import { useFavoriteStore } from '@/stores/favorite'
import { usePlayerStore } from '@/stores/player'
import { useUiStore } from '@/stores/ui'
import BaseModal from '../components/BaseModal.vue'
import CoverArt from '../components/CoverArt.vue'
import EmptyState from '../components/EmptyState.vue'
import Icon from '../components/Icon.vue'
import Pager from '../components/Pager.vue'
import PlaylistPicker from '../components/PlaylistPicker.vue'
import Stars from '../components/Stars.vue'
import TrackRow from '../components/TrackRow.vue'
import {
  formatCount,
  formatDateTime,
  formatDuration,
  formatScore,
  pad2
} from '../utils/format'
import { downloadSong } from '../utils/download'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const favoriteStore = useFavoriteStore()
const player = usePlayerStore()
const ui = useUiStore()

const loading = ref(true)
const songs = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const genres = ref([])
const artists = ref([])
const albums = ref([])

const filters = reactive({
  keyword: '',
  genre: '',
  artistId: '',
  albumId: ''
})

const viewMode = ref(localStorage.getItem('mp_view_mode') === 'grid' ? 'grid' : 'list')
const toolbarRef = ref(null)

const activeFilters = computed(() => {
  const list = []
  if (filters.keyword.trim()) list.push({ key: 'keyword', label: `搜索：${filters.keyword.trim()}` })
  if (filters.genre) list.push({ key: 'genre', label: `流派：${filters.genre}` })
  if (filters.artistId) {
    const found = artists.value.find((item) => item.id === filters.artistId)
    list.push({ key: 'artistId', label: `歌手：${found?.name || `#${filters.artistId}`}` })
  }
  if (filters.albumId) {
    const found = albums.value.find((item) => item.id === filters.albumId)
    list.push({ key: 'albumId', label: `专辑：${found?.title || `#${filters.albumId}`}` })
  }
  return list
})

function toId(value) {
  const num = Number(value)
  return Number.isFinite(num) && num > 0 ? num : ''
}

function syncFromQuery() {
  filters.keyword = typeof route.query.keyword === 'string' ? route.query.keyword : ''
  filters.genre = typeof route.query.genre === 'string' ? route.query.genre : ''
  filters.artistId = toId(route.query.artistId)
  filters.albumId = toId(route.query.albumId)
  page.value = Math.max(1, Number(route.query.page) || 1)
}

function buildQuery(targetPage = 1) {
  const query = {}
  if (filters.keyword.trim()) query.keyword = filters.keyword.trim()
  if (filters.genre) query.genre = filters.genre
  if (filters.artistId) query.artistId = filters.artistId
  if (filters.albumId) query.albumId = filters.albumId
  if (targetPage > 1) query.page = targetPage
  return query
}

async function fetchSongs() {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.genre) params.genre = filters.genre
    if (filters.artistId) params.artistId = filters.artistId
    if (filters.albumId) params.albumId = filters.albumId
    const res = await publicApi.songs(params)
    songs.value = res?.records || []
    total.value = res?.total || 0
  } catch (e) {
    songs.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  const query = buildQuery(1)
  const target = router.resolve({ path: '/songs', query }).fullPath
  if (route.fullPath === target) {
    fetchSongs()
  } else {
    router.push({ path: '/songs', query })
  }
}

function pickGenre(genre) {
  filters.genre = genre
  applyFilters()
}

function clearKeyword() {
  filters.keyword = ''
  applyFilters()
}

function removeFilter(key) {
  filters[key] = ''
  applyFilters()
}

function resetFilters() {
  filters.keyword = ''
  filters.genre = ''
  filters.artistId = ''
  filters.albumId = ''
  applyFilters()
}

function setView(mode) {
  viewMode.value = mode
  try {
    localStorage.setItem('mp_view_mode', mode)
  } catch (e) {
    // ignore
  }
}

function changePage(target) {
  if (target === page.value) return
  router.push({ path: '/songs', query: buildQuery(target) })
  toolbarRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function isCurrent(song) {
  return player.currentSong?.id === song.id
}

function isPlayingSong(song) {
  return !!song && isCurrent(song) && player.isPlaying
}

function playSong(song) {
  player.togglePlay(song, songs.value)
}

// ===== 歌单加入 =====
const playlistOpen = ref(false)
const playlistSong = ref(null)

function openPlaylist(song) {
  if (!auth.isLoggedIn) {
    ui.warning('登录后即可使用歌单功能')
    return
  }
  if (auth.isGuest) {
    ui.warning('游客模式仅支持浏览与试听，请登录后使用歌单功能')
    return
  }
  playlistSong.value = song
  playlistOpen.value = true
}

// ===== 歌曲详情 / 评分 / 评论 =====
const detailOpen = ref(false)
const detailSong = ref(null)
const myScore = ref(0)
const ratingSaving = ref(false)
const ratingInfo = reactive({ averageScore: null, ratingCount: 0 })

const comments = ref([])
const commentTotal = ref(0)
const commentPage = ref(1)
const commentSize = 4
const commentLoading = ref(false)
const commentContent = ref('')
const commentSubmitting = ref(false)
const replyTarget = ref(null)
const commentInputRef = ref(null)
const commentPageCount = computed(() => Math.max(1, Math.ceil(commentTotal.value / commentSize)))

function startReply(comment) {
  replyTarget.value = comment
  nextTick(() => commentInputRef.value?.focus())
}

function cancelReply() {
  replyTarget.value = null
}

async function toggleLike(comment) {
  if (!auth.isLoggedIn) {
    ui.warning('登录后才能点赞评论')
    return
  }
  if (auth.isGuest) {
    ui.warning('游客模式仅支持浏览与试听，登录后才能点赞评论')
    return
  }
  try {
    const res = await userApi.toggleCommentLike(comment.id)
    comment.likedByMe = !!res?.liked
    comment.likeCount = res?.likeCount ?? comment.likeCount ?? 0
  } catch (e) {
    // 拦截器已提示
  }
}

function syncSongRating(songId, averageScore, ratingCount) {
  if (detailSong.value?.id === songId) {
    detailSong.value.averageScore = averageScore
    detailSong.value.ratingCount = ratingCount
  }
  const target = songs.value.find((item) => item.id === songId)
  if (target) {
    target.averageScore = averageScore
    target.ratingCount = ratingCount
  }
}

async function loadComments(songId, targetPage = 1) {
  commentLoading.value = true
  try {
    const res = await publicApi.comments(songId, { page: targetPage, size: commentSize })
    if (detailSong.value?.id !== songId) return
    comments.value = res?.records || []
    commentTotal.value = res?.total || 0
    commentPage.value = targetPage
  } catch (e) {
    if (detailSong.value?.id === songId) {
      comments.value = []
      commentTotal.value = 0
    }
  } finally {
    commentLoading.value = false
  }
}

function openDetail(song) {
  detailSong.value = { ...song }
  detailOpen.value = true
  commentContent.value = ''
  replyTarget.value = null
  myScore.value = 0
  ratingSaving.value = false
  ratingInfo.averageScore = song.averageScore ?? null
  ratingInfo.ratingCount = song.ratingCount ?? 0
  comments.value = []
  commentTotal.value = 0
  commentPage.value = 1
  loadComments(song.id, 1)
  if (auth.isLoggedIn && !auth.isGuest) {
    userApi
      .getRating(song.id)
      .then((res) => {
        if (detailSong.value?.id !== song.id) return
        myScore.value = res?.score || 0
        ratingInfo.averageScore = res?.averageScore ?? null
        ratingInfo.ratingCount = res?.ratingCount ?? 0
        syncSongRating(song.id, res?.averageScore ?? null, res?.ratingCount ?? 0)
      })
      .catch(() => {})
  }
}

function playDetail() {
  if (!detailSong.value) return
  const matched = songs.value.find((item) => item.id === detailSong.value.id) || detailSong.value
  player.togglePlay(matched, songs.value)
}

async function submitRating(score) {
  if (!detailSong.value || !score || ratingSaving.value) return
  const songId = detailSong.value.id
  const previous = myScore.value
  ratingSaving.value = true
  try {
    const res = await userApi.rate(songId, score)
    if (detailSong.value?.id !== songId) return
    myScore.value = res?.score ?? score
    ratingInfo.averageScore = res?.averageScore ?? null
    ratingInfo.ratingCount = res?.ratingCount ?? 0
    syncSongRating(songId, res?.averageScore ?? null, res?.ratingCount ?? 0)
    ui.success('评分已记录，感谢你的分享')
  } catch (e) {
    if (detailSong.value?.id === songId) myScore.value = previous
  } finally {
    ratingSaving.value = false
  }
}

async function submitComment() {
  if (!detailSong.value || commentSubmitting.value) return
  const content = commentContent.value.trim()
  if (!content) {
    ui.warning('评论内容不能为空')
    return
  }
  commentSubmitting.value = true
  try {
    const payload = replyTarget.value ? { content, parentId: replyTarget.value.id } : { content }
    const created = await userApi.createComment(detailSong.value.id, payload)
    ui.success(created?.status === 'PENDING' ? '评论已提交，管理员审核通过后展示' : '评论已发表')
    commentContent.value = ''
    replyTarget.value = null
    await loadComments(detailSong.value.id, 1)
  } catch (e) {
    // 拦截器已提示
  } finally {
    commentSubmitting.value = false
  }
}

async function removeComment(comment) {
  const ok = await ui.ask({
    title: '删除评论',
    message: '确定删除这条评论吗？删除后无法恢复。',
    confirmText: '删除评论',
    cancelText: '保留',
    danger: true
  })
  if (!ok) return
  try {
    await userApi.deleteComment(comment.id)
    ui.success('评论已删除')
    const nextPage = comments.value.length === 1 && commentPage.value > 1 ? commentPage.value - 1 : commentPage.value
    await loadComments(detailSong.value.id, nextPage)
  } catch (e) {
    // 拦截器已提示
  }
}

function changeCommentPage(target) {
  if (target < 1 || target > commentPageCount.value || target === commentPage.value) return
  replyTarget.value = null
  loadComments(detailSong.value.id, target)
}

function goLogin() {
  detailOpen.value = false
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}

const downloading = ref(false)

async function handleDownload(song) {
  if (!song) return
  if (!auth.isLoggedIn) {
    ui.warning('请先登录后再下载')
    goLogin()
    return
  }
  if (auth.isGuest) {
    ui.warning('游客模式仅可浏览与试听，请登录后下载')
    goLogin()
    return
  }
  if (song.isDownloadable !== 1) {
    ui.info('该歌曲暂未开放下载')
    return
  }
  if (downloading.value) return
  downloading.value = true
  try {
    const ok = await downloadSong(song)
    if (ok) {
      ui.success('已开始下载')
      song.downloadCount = (song.downloadCount || 0) + 1
    }
  } finally {
    downloading.value = false
  }
}

watch(
  () => route.query,
  () => {
    detailOpen.value = false
    syncFromQuery()
    fetchSongs()
  },
  { immediate: true }
)

onMounted(async () => {
  try {
    const [genreRes, artistRes, albumRes] = await Promise.all([
      publicApi.genres(),
      publicApi.artists(),
      publicApi.albums()
    ])
    genres.value = genreRes || []
    artists.value = artistRes || []
    albums.value = albumRes || []
  } catch (e) {
    // 拦截器已提示
  }
})
</script>

<style scoped>
.library-hero {
  padding-bottom: 26px;
}

.library-hero h1 {
  max-width: 900px;
}

.library-body {
  scroll-margin-top: 96px;
}

.library-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  padding: 13px;
  border-radius: 24px;
  background: linear-gradient(180deg, rgba(var(--ink-rgb), 0.045), rgba(var(--ink-rgb), 0.02));
  border: 1px solid var(--line);
}

.search-box {
  flex: 1;
  min-width: 250px;
  display: flex;
  align-items: center;
  gap: 9px;
  height: 46px;
  padding: 0 6px 0 15px;
  border-radius: 15px;
  background: var(--field-bg);
  border: 1px solid var(--line);
  color: var(--muted);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.search-box:focus-within {
  color: var(--text);
  border-color: rgba(var(--lime-rgb), 0.45);
  box-shadow: 0 0 0 3px rgba(var(--lime-rgb), 0.07);
}

.search-box input {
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

.search-box input::placeholder {
  color: var(--dim);
}

.search-box input::-webkit-search-cancel-button {
  display: none;
}

.search-clear {
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: rgba(var(--ink-rgb), 0.07);
  color: var(--muted);
  cursor: pointer;
  flex-shrink: 0;
}

.search-clear:hover {
  color: var(--text);
  background: rgba(var(--ink-rgb), 0.12);
}

.search-submit {
  height: 34px;
  padding: 0 17px;
  border: 0;
  border-radius: 11px;
  background: var(--lime);
  color: #0b0c10;
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 700;
  cursor: pointer;
  flex-shrink: 0;
  transition: background 0.2s ease;
}

.search-submit:hover {
  background: var(--lime-soft);
}

.toolbar-selects {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.select-wrap {
  display: flex;
  align-items: center;
  gap: 4px;
  height: 46px;
  padding: 0 2px 0 12px;
  border-radius: 15px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.025);
  transition: border-color 0.2s ease;
}

.select-wrap:hover {
  border-color: var(--line-strong);
}

.select-wrap > span {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: var(--dim);
  flex-shrink: 0;
}

.select {
  height: 44px;
  max-width: 118px;
  padding: 0 28px 0 4px;
  border: 0;
  outline: none;
  background-color: transparent;
  background-position: right 9px center;
  color: var(--text);
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 550;
  cursor: pointer;
  appearance: none;
  -webkit-appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='%238e93a3' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='m6 9 6 6 6-6'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
}

.select:focus {
  box-shadow: none;
}

.select option {
  color: #12141a;
  background: #fff;
}

.view-toggle {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-left: auto;
  padding: 4px;
  border-radius: 14px;
  border: 1px solid var(--line);
  background: var(--field-bg);
}

.view-toggle button {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  padding: 0;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: var(--muted);
  cursor: pointer;
  transition: all 0.2s ease;
}

.view-toggle button:hover {
  color: var(--text);
}

.view-toggle button.is-active {
  color: #0b0c10;
  background: var(--lime);
}

.genre-row {
  margin-top: 16px;
}

.genre-chips {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.active-filter-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.active-label {
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.1em;
  color: var(--dim);
}

.filter-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 29px;
  padding: 0 11px;
  border-radius: 999px;
  border: 1px solid rgba(var(--lime-rgb), 0.22);
  background: rgba(var(--lime-rgb), 0.08);
  color: var(--accent);
  font-family: inherit;
  font-size: 11.5px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s ease;
}

.filter-chip:hover {
  background: rgba(var(--lime-rgb), 0.15);
}

.clear-filters {
  padding: 4px 6px;
  border: 0;
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  font-size: 11.5px;
  cursor: pointer;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.clear-filters:hover {
  color: var(--text);
}

.result-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 22px 4px 12px;
  font-size: 12.5px;
  color: var(--muted);
}

.result-bar em {
  font-style: normal;
  color: var(--dim);
  margin-left: 5px;
}

.result-reset {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 0;
  border: 0;
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  font-size: 12px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.result-reset:hover {
  color: var(--accent);
}

/* ---------- 列表 ---------- */
.track-panel {
  padding: 10px;
  border-radius: 26px;
  background: linear-gradient(180deg, rgba(var(--ink-rgb), 0.038), rgba(var(--ink-rgb), 0.012));
  border: 1px solid var(--line);
  min-height: 200px;
}

.track-skeleton {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
}

.tsk-no {
  width: 26px;
  height: 18px;
  flex-shrink: 0;
}

.tsk-cover {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  flex-shrink: 0;
}

.tsk-lines {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tsk-title {
  width: 36%;
  height: 14px;
}

.tsk-sub {
  width: 50%;
  height: 11px;
  opacity: 0.7;
}

.tsk-album {
  width: 110px;
  height: 12px;
}

.tsk-tag {
  width: 56px;
  height: 24px;
  border-radius: 999px;
}

.tsk-dur {
  width: 36px;
  height: 12px;
}

/* ---------- 网格 ---------- */
.songs-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 22px 18px;
}

.song-card {
  min-width: 0;
}

.song-card-art {
  position: relative;
  display: block;
  width: 100%;
  padding: 0;
  border: 0;
  border-radius: 22px;
  overflow: hidden;
  background: none;
  cursor: pointer;
  box-shadow: 0 22px 44px rgba(var(--shadow-rgb), 0.34);
  transition: transform 0.4s var(--ease), box-shadow 0.4s var(--ease);
}

.song-card-art :deep(.cover-art) {
  transition: transform 0.6s var(--ease);
}

.song-card:hover .song-card-art {
  transform: translateY(-6px);
  box-shadow: 0 30px 54px rgba(var(--shadow-rgb), 0.46);
}

.song-card:hover .song-card-art :deep(.cover-art) {
  transform: scale(1.04);
}

.song-card.is-active .song-card-art {
  box-shadow: 0 0 0 2px var(--accent), 0 26px 50px rgba(var(--shadow-rgb), 0.42);
}

.card-index {
  position: absolute;
  top: 14px;
  left: 15px;
  z-index: 2;
  font-size: 20px;
  color: #fff;
  mix-blend-mode: difference;
}

.card-shade {
  position: absolute;
  inset: 0;
  z-index: 1;
  background: linear-gradient(180deg, transparent 66%, rgba(8, 9, 12, 0.34) 100%);
  pointer-events: none;
}

.card-play {
  position: absolute;
  right: 15px;
  bottom: 15px;
  z-index: 3;
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  color: #0b0c10;
  background: var(--lime);
  box-shadow: 0 12px 24px rgba(var(--shadow-rgb), 0.35);
  transition: transform 0.3s var(--ease), background 0.2s ease;
}

.song-card:hover .card-play {
  transform: scale(1.07);
}

.song-card.is-active .card-play {
  color: #fff;
  background: var(--orange);
}

.song-card-body {
  padding: 14px 3px 0;
}

.song-card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
}

.song-card-copy {
  min-width: 0;
}

.song-card-title {
  display: block;
  max-width: 100%;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--text);
  font-family: inherit;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: -0.02em;
  text-align: left;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  cursor: pointer;
  transition: color 0.2s ease;
}

.song-card-title:hover,
.song-card.is-active .song-card-title {
  color: var(--accent);
}

.song-card-copy p {
  margin-top: 4px;
  font-size: 12.5px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-fav {
  width: 32px;
  height: 32px;
  margin-top: -4px;
}

.card-fav.is-liked {
  color: var(--orange);
}

.song-card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 13px;
  padding-top: 11px;
  border-top: 1px solid var(--line);
}

.song-card-links {
  display: flex;
  align-items: center;
  gap: 2px;
}

.song-card-links button {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 28px;
  padding: 0 8px;
  border: 0;
  border-radius: 999px;
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  font-size: 11.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.song-card-links button:hover {
  color: var(--accent);
  background: rgba(var(--lime-rgb), 0.08);
}

.song-card-skeleton .card-art {
  display: block;
  width: 100%;
  aspect-ratio: 1;
  border-radius: 22px;
  margin-bottom: 16px;
}

.song-card-skeleton .card-title {
  display: block;
  width: 58%;
  height: 16px;
  margin-bottom: 9px;
}

.song-card-skeleton .card-sub {
  display: block;
  width: 42%;
  height: 11px;
  opacity: 0.7;
}

/* ---------- 详情弹窗 ---------- */
.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.82fr) minmax(0, 1.18fr);
  gap: 30px;
}

.detail-left {
  min-width: 0;
}

.detail-cover {
  position: relative;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 28px 56px rgba(var(--shadow-rgb), 0.46);
}

.detail-cover-tag {
  position: absolute;
  left: 16px;
  bottom: 14px;
  z-index: 2;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(11, 12, 16, 0.58);
  border: 1px solid rgba(var(--ink-rgb), 0.14);
  color: #fff;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
  backdrop-filter: blur(10px);
}

.detail-titles {
  margin-top: 20px;
}

.detail-titles h2 {
  font-size: clamp(28px, 3vw, 40px);
  font-weight: 800;
  letter-spacing: -0.035em;
  line-height: 1.08;
}

.detail-titles p {
  margin-top: 8px;
  font-size: 13.5px;
  color: var(--muted);
}

.detail-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 14px;
}

.detail-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 20px;
}

.detail-actions .btn {
  height: 44px;
  padding: 0 18px;
  font-size: 13px;
}

.detail-actions .is-liked-btn {
  color: var(--danger-text);
  border-color: rgba(255, 112, 67, 0.24);
  background: rgba(255, 112, 67, 0.08);
}

.detail-plus {
  width: 44px;
  height: 44px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.04);
}

.detail-block {
  margin-top: 24px;
}

.detail-block-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 10px;
  margin-bottom: 14px;
  border-bottom: 1px solid var(--line);
}

.detail-block-head h4 {
  font-size: 14px;
  font-weight: 700;
  letter-spacing: -0.01em;
}

.detail-block-head h4 em {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 22px;
  height: 20px;
  padding: 0 6px;
  margin-left: 5px;
  border-radius: 999px;
  background: rgba(var(--lime-rgb), 0.11);
  color: var(--accent);
  font-style: normal;
  font-size: 10.5px;
  vertical-align: 1px;
}

.detail-block-head > span {
  font-size: 12.5px;
  color: var(--dim);
}

.rating-row {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.rating-summary {
  display: flex;
  flex-direction: column;
  gap: 1px;
  padding-left: 16px;
  border-left: 1px solid var(--line);
}

.rating-summary strong {
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 25px;
  font-weight: 500;
  line-height: 1.1;
  color: var(--gold);
}

.rating-summary span {
  font-size: 10.5px;
  color: var(--muted);
}

.rating-hint {
  margin-top: 10px;
  font-size: 11.5px;
  color: var(--dim);
}

.login-tip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 13px 15px;
  border-radius: 14px;
  background: rgba(var(--ink-rgb), 0.035);
  border: 1px solid var(--line);
  font-size: 12.5px;
  color: var(--muted);
}

.tip-link {
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--accent);
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 650;
  cursor: pointer;
}

.tip-link:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.lyrics-block {
  margin-top: 0;
}

.lyrics {
  margin: 0;
  max-height: 158px;
  padding-right: 8px;
  overflow-y: auto;
  font-family: inherit;
  font-size: 13.5px;
  line-height: 2;
  color: var(--text-soft);
  white-space: pre-wrap;
  word-break: break-word;
}

.lyrics.is-empty {
  color: var(--dim);
  font-style: italic;
}

.comment-form {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  margin-bottom: 16px;
}

.comment-input {
  flex: 1;
  min-width: 0;
}

.comment-input .form-control {
  min-height: 74px;
  padding: 11px 13px;
  border-radius: 13px;
  font-size: 13px;
  resize: vertical;
}

.comment-form-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 8px;
  font-size: 11px;
  color: var(--dim);
}

.comment-form-foot .btn {
  height: 32px;
  padding: 0 14px;
  font-size: 12px;
}

.comment-list {
  display: flex;
  flex-direction: column;
}

.comment-item {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  padding: 13px 0;
  border-top: 1px solid var(--line);
}

.comment-item:first-child {
  border-top: 0;
}

.comment-main {
  flex: 1;
  min-width: 0;
}

.comment-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.comment-meta strong {
  font-size: 12.5px;
  font-weight: 650;
}

.comment-meta span {
  font-size: 11px;
  color: var(--dim);
}

.comment-del {
  margin-left: auto;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--danger-text);
  font-family: inherit;
  font-size: 11px;
  cursor: pointer;
}

.comment-del:hover {
  text-decoration: underline;
}

.comment-main p {
  margin-top: 5px;
  font-size: 13px;
  line-height: 1.72;
  color: var(--text-soft);
  white-space: pre-wrap;
  word-break: break-word;
}

.comment-reply-tip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
  padding: 8px 12px;
  border-left: 2px solid var(--accent);
  border-radius: 0 10px 10px 0;
  background: rgba(var(--lime-rgb), 0.06);
  font-size: 12px;
  color: var(--muted);
}

.comment-reply-tip span {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.comment-reply-tip strong {
  color: var(--text);
  font-weight: 600;
}

.comment-reply-tip button {
  flex-shrink: 0;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--accent);
  font-family: inherit;
  font-size: 11.5px;
  cursor: pointer;
}

.comment-actions {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 7px;
}

.comment-act {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--dim);
  font-family: inherit;
  font-size: 11.5px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.comment-act:hover {
  color: var(--text);
}

.comment-act.is-liked {
  color: var(--rose);
}

.comment-replies {
  margin-top: 10px;
  padding-left: 14px;
  border-left: 1px solid var(--line-strong);
}

.comment-reply {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 9px 0;
}

.comment-reply + .comment-reply {
  border-top: 1px dashed var(--line);
}

.comment-reply .comment-meta strong {
  font-size: 12px;
}

.comment-reply .comment-main p {
  margin-top: 3px;
  font-size: 12.5px;
}

.comment-skeleton {
  display: flex;
  gap: 11px;
  padding: 13px 0;
}

.csk-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  flex-shrink: 0;
}

.csk-lines {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.csk-name {
  width: 28%;
  height: 11px;
}

.csk-text {
  width: 88%;
  height: 12px;
  opacity: 0.7;
}

.comment-pager {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
  font-size: 11.5px;
  color: var(--muted);
}

.comment-pager button {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  padding: 0;
  border-radius: 50%;
  border: 1px solid var(--line);
  background: transparent;
  color: var(--text-soft);
  cursor: pointer;
  transition: all 0.2s ease;
}

.comment-pager button:hover:not(:disabled) {
  color: var(--accent);
  border-color: rgba(var(--lime-rgb), 0.3);
}

.comment-pager button:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

@media (max-width: 1024px) {
  .songs-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .tsk-album {
    display: none;
  }
}

@media (max-width: 860px) {
  .detail-grid {
    grid-template-columns: 1fr;
    gap: 6px;
  }

  .detail-cover {
    max-width: 280px;
    margin: 0 auto;
  }

  .detail-titles {
    text-align: center;
  }

  .detail-tags,
  .detail-actions {
    justify-content: center;
  }

  .detail-right {
    margin-top: 22px;
  }

  .lyrics-block {
    margin-top: 0;
  }
}

@media (max-width: 760px) {
  .songs-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 22px 14px;
  }

  .view-toggle {
    margin-left: 0;
  }

  .tsk-tag,
  .tsk-dur {
    display: none;
  }

  .track-panel {
    padding: 6px;
    border-radius: 22px;
  }
}

@media (max-width: 560px) {
  .library-toolbar {
    padding: 10px;
    border-radius: 20px;
  }

  .search-box {
    min-width: 100%;
  }

  .toolbar-selects {
    flex: 1;
    flex-wrap: nowrap;
    overflow-x: auto;
    max-width: 100%;
    padding-bottom: 2px;
  }

  .select-wrap {
    flex-shrink: 0;
  }

  .select {
    max-width: 104px;
  }

  .view-toggle {
    margin-left: auto;
  }

  .song-card-art {
    border-radius: 18px;
  }

  .card-play {
    width: 40px;
    height: 40px;
    right: 10px;
    bottom: 10px;
  }

  .card-index {
    top: 10px;
    left: 11px;
    font-size: 17px;
  }

  .song-card-title {
    font-size: 15px;
  }

  .song-card-copy p {
    font-size: 11.5px;
  }

  .song-card-foot {
    margin-top: 10px;
    padding-top: 9px;
  }

  .song-card-links button:first-child {
    display: none;
  }

  .song-card-links button {
    padding: 0 4px;
    font-size: 11px;
  }

  .detail-cover {
    max-width: 220px;
  }
}
</style>
