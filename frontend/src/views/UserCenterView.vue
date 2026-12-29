<template>
  <div class="user-page container">
    <!-- 用户头图 -->
    <section class="user-hero">
      <span class="hero-word serif" aria-hidden="true">ARCHIVE</span>
      <div class="user-identity">
        <div class="user-avatar">
          <CoverArt
            :src="auth.user?.avatar"
            :title="auth.displayName"
            :seed="`user-${auth.user?.id || auth.user?.username || 'me'}`"
            kind="artist"
            :size="104"
            :radius="50"
          />
          <span class="avatar-status" title="在线"></span>
        </div>
        <div class="user-copy">
          <span class="eyebrow"><i></i> MY LUMEN · 个人中心</span>
          <h1>{{ auth.displayName }}<span class="serif">’s Archive</span></h1>
          <p>@{{ auth.user?.username }} · 加入于 {{ formatDateTime(auth.user?.createdAt) }}</p>
        </div>
      </div>
      <div class="user-hero-actions">
        <span class="role-pill" :class="{ 'is-admin': auth.isAdmin }">
          <Icon :name="auth.isAdmin ? 'shield' : 'headphones'" :size="14" />
          {{ auth.isAdmin ? '管理员' : '听众' }}
        </span>
        <router-link v-if="auth.isAdmin" to="/admin" class="btn btn-primary btn-sm">
          进入 STUDIO
          <Icon name="arrow-up-right" :size="14" />
        </router-link>
      </div>
    </section>

    <!-- 数据概览 -->
    <div class="user-stats">
      <div class="stat-card">
        <span class="stat-icon is-lime"><Icon name="heart" :size="20" /></span>
        <div>
          <strong class="serif">{{ pad2(favoriteTotalAll) }}</strong>
          <span>收藏</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-icon is-orange"><Icon name="folder" :size="20" /></span>
        <div>
          <strong class="serif">{{ pad2(playlists.length) }}</strong>
          <span>私人歌单</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-icon is-sky"><Icon name="clock" :size="20" /></span>
        <div>
          <strong class="serif">{{ pad2(historyTotal) }}</strong>
          <span>播放记录</span>
        </div>
      </div>
    </div>

    <!-- 标签页 -->
    <div class="user-tabs" role="tablist" aria-label="个人中心导航">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        type="button"
        role="tab"
        class="user-tab"
        :class="{ 'is-active': activeTab === tab.key }"
        :aria-selected="activeTab === tab.key"
        @click="switchTab(tab.key)"
      >
        <Icon :name="tab.icon" :size="16" />
        {{ tab.label }}
        <em v-if="tab.count !== null">{{ tab.count }}</em>
      </button>
    </div>

    <Transition name="fade" mode="out-in">
      <!-- ============ 我的收藏 ============ -->
      <section v-if="activeTab === 'favorites'" key="favorites" class="tab-panel">
        <div class="panel">
          <div class="panel-head">
            <div>
              <span class="eyebrow"><i></i> LIKED</span>
              <h2>我的收藏<span class="serif">Liked</span></h2>
              <p>共 {{ favoriteTotalAll }} 条收藏，把喜欢的声音、歌手与唱片都留在这里。</p>
            </div>
            <div class="fav-filter" role="tablist" aria-label="收藏类型">
              <button
                v-for="f in favFilters"
                :key="f.key"
                type="button"
                class="fav-filter-btn"
                :class="{ 'is-active': favType === f.key }"
                @click="switchFavType(f.key)"
              >
                {{ f.label }}
              </button>
            </div>
          </div>

          <div v-if="favLoading" class="panel-skeletons">
            <div v-for="n in 4" :key="n" class="row-skeleton">
              <span class="skeleton rsk-cover"></span>
              <div class="rsk-lines">
                <span class="skeleton rsk-title"></span>
                <span class="skeleton rsk-sub"></span>
              </div>
              <span class="skeleton rsk-btn"></span>
            </div>
          </div>

          <!-- 收藏的歌曲 -->
          <template v-else-if="favType === 'SONG'">
            <div v-if="favoriteSongs.length" class="panel-list">
              <TrackRow
                v-for="(item, index) in favorites"
                v-show="item.song"
                :key="item.id"
                :song="item.song || {}"
                :queue="favoriteSongs"
                :number="(favPage - 1) * favSize + index + 1"
                :show-favorite="false"
                show-playlist
                remove-label="取消收藏"
                @playlist="openPlaylistPicker"
                @remove="removeFavoriteBySong"
              />
            </div>
            <EmptyState
              v-else
              icon="heart"
              title="还没有收藏任何歌曲"
              text="遇见喜欢的声音时，点一下红心，它就会住进这里。"
            >
              <router-link to="/songs" class="btn btn-primary btn-sm">去发现音乐</router-link>
            </EmptyState>
          </template>

          <!-- 收藏的歌手 -->
          <template v-else-if="favType === 'ARTIST'">
            <div v-if="favoriteArtists.length" class="fav-artist-grid">
              <article v-for="item in favorites" :key="item.id" class="fav-artist-card">
                <CoverArt
                  :src="item.artist?.avatar"
                  :title="item.artist?.name"
                  :seed="`artist-${item.artist?.id}`"
                  kind="artist"
                  :size="64"
                  :radius="50"
                />
                <div class="fav-artist-copy">
                  <h3>{{ item.artist?.name }}</h3>
                  <p>{{ item.artist?.intro || '这位歌手还没有留下简介。' }}</p>
                </div>
                <router-link :to="{ path: '/songs', query: { artistId: item.artist?.id } }" class="fav-go">
                  听 TA 的歌
                </router-link>
                <button type="button" class="icon-btn fav-remove" aria-label="取消收藏歌手" title="取消收藏" @click="removeFavoriteArtist(item)">
                  <Icon name="heart-filled" :size="16" />
                </button>
              </article>
            </div>
            <EmptyState
              v-else
              icon="mic"
              title="还没有收藏任何歌手"
              text="在歌手页点亮红心，喜欢的嗓音会在这里排排坐。"
            >
              <router-link to="/artists" class="btn btn-primary btn-sm">去逛逛歌手</router-link>
            </EmptyState>
          </template>

          <!-- 收藏的专辑 -->
          <template v-else>
            <div v-if="favoriteAlbums.length" class="fav-album-grid">
              <article v-for="item in favorites" :key="item.id" class="fav-album-card">
                <CoverArt
                  :src="item.album?.coverUrl"
                  :title="item.album?.title"
                  :seed="`album-${item.album?.id}`"
                  kind="album"
                  :radius="14"
                />
                <div class="fav-album-copy">
                  <h3>{{ item.album?.title }}</h3>
                  <p>{{ item.album?.artistName || '未知歌手' }}</p>
                </div>
                <router-link :to="{ path: '/songs', query: { albumId: item.album?.id } }" class="fav-go">
                  听这张专辑
                </router-link>
                <button type="button" class="icon-btn fav-remove" aria-label="取消收藏专辑" title="取消收藏" @click="removeFavoriteAlbum(item)">
                  <Icon name="heart-filled" :size="16" />
                </button>
              </article>
            </div>
            <EmptyState
              v-else
              icon="album"
              title="还没有收藏任何专辑"
              text="把喜欢的唱片放进架子，随时回来完整听一遍。"
            >
              <router-link to="/albums" class="btn btn-primary btn-sm">去逛逛唱片架</router-link>
            </EmptyState>
          </template>

          <Pager
            v-if="!favLoading && favTotal > 0"
            :page="favPage"
            :size="favSize"
            :total="favTotal"
            @change="loadFavorites"
          />
        </div>
      </section>

      <!-- ============ 我的歌单 ============ -->
      <section v-else-if="activeTab === 'playlists'" key="playlists" class="tab-panel">
        <div class="panel">
          <div class="panel-head">
            <div>
              <span class="eyebrow"><i></i> PLAYLISTS</span>
              <h2>我的歌单<span class="serif">Playlists</span></h2>
              <p>共 {{ playlists.length }} 个歌单，把散落的声音收进同一个故事。</p>
            </div>
            <button type="button" class="btn btn-primary btn-sm" @click="openCreatePlaylist">
              <Icon name="plus" :size="16" />
              新建歌单
            </button>
          </div>

          <div v-if="playlistLoading" class="playlist-grid">
            <div v-for="n in 2" :key="n" class="playlist-card playlist-skeleton">
              <span class="skeleton psk-cover"></span>
              <div class="psk-lines">
                <span class="skeleton psk-title"></span>
                <span class="skeleton psk-sub"></span>
              </div>
            </div>
          </div>

          <div v-else class="playlist-grid">
            <article v-for="(p, index) in playlists" :key="p.id" class="playlist-card">
              <div class="playlist-top">
                <div class="playlist-cover">
                  <CoverArt :src="p.coverUrl" :title="p.name" :seed="`playlist-${p.id}`" kind="album" :radius="18" />
                  <span class="playlist-badge">{{ p.songCount || 0 }} 首</span>
                </div>
                <div class="playlist-copy">
                  <span class="pl-cap">PLAYLIST · {{ pad2(index + 1) }}</span>
                  <h3>{{ p.name }}</h3>
                  <p>{{ p.description || '还没有简介，点开编辑写一句吧。' }}</p>
                </div>
              </div>
              <div class="playlist-foot">
                <span class="pl-date">
                  <Icon name="clock" :size="13" />
                  {{ formatDateTime(p.createdAt) }}
                </span>
                <div class="pl-actions">
                  <button type="button" class="pl-main" @click="openPlaylistDetail(p)">
                    查看歌曲
                    <Icon name="arrow-right" :size="14" />
                  </button>
                  <button type="button" class="icon-btn" aria-label="编辑歌单" title="编辑歌单" @click="openEditPlaylist(p)">
                    <Icon name="edit" :size="16" />
                  </button>
                  <button type="button" class="icon-btn pl-del" aria-label="删除歌单" title="删除歌单" @click="removePlaylist(p)">
                    <Icon name="trash" :size="16" />
                  </button>
                </div>
              </div>
            </article>

            <button type="button" class="playlist-card playlist-new" @click="openCreatePlaylist">
              <span class="new-icon"><Icon name="plus" :size="24" /></span>
              <strong>新建歌单</strong>
              <span>为下一段心情，预留一个位置</span>
            </button>
          </div>
        </div>
      </section>

      <!-- ============ 播放历史 ============ -->
      <section v-else-if="activeTab === 'history'" key="history" class="tab-panel">
        <div class="panel">
          <div class="panel-head">
            <div>
              <span class="eyebrow"><i></i> LISTENING HISTORY</span>
              <h2>播放历史<span class="serif">History</span></h2>
              <p>共 {{ historyTotal }} 条播放记录，最近听过的声音都在这里。</p>
            </div>
            <button
              type="button"
              class="btn btn-danger btn-sm"
              :disabled="!history.length || historyLoading"
              @click="clearAllHistory"
            >
              <Icon name="trash" :size="14" />
              清空历史
            </button>
          </div>

          <div v-if="historyLoading" class="panel-skeletons">
            <div v-for="n in 4" :key="n" class="row-skeleton">
              <span class="skeleton rsk-cover"></span>
              <div class="rsk-lines">
                <span class="skeleton rsk-title"></span>
                <span class="skeleton rsk-sub"></span>
              </div>
              <span class="skeleton rsk-btn"></span>
            </div>
          </div>

          <div v-else-if="historySongs.length" class="panel-list">
            <TrackRow
              v-for="(item, index) in history"
              v-show="item.song"
              :key="`${item.song?.id}-${index}`"
              :song="item.song || {}"
              :queue="historySongs"
              :number="(historyPage - 1) * historySize + index + 1"
              :show-album="false"
              :show-genre="false"
              :show-favorite="false"
              :meta="`最近播放 ${formatDateTime(item.lastPlayedAt)} · 累计播放 ${item.playTimes} 次`"
            />
          </div>

          <EmptyState
            v-else
            icon="clock"
            title="暂无播放记录"
            text="播放任意一首歌曲后，这里会记录你的聆听足迹。"
          >
            <router-link to="/songs" class="btn btn-primary btn-sm">去听点什么</router-link>
          </EmptyState>

          <Pager
            v-if="!historyLoading && historyTotal > 0"
            :page="historyPage"
            :size="historySize"
            :total="historyTotal"
            @change="loadHistory"
          />
        </div>
      </section>

      <!-- ============ 个人资料 ============ -->
      <section v-else key="profile" class="tab-panel">
        <div class="profile-grid">
          <div class="panel profile-card">
            <div class="profile-card-head">
              <div>
                <span class="eyebrow"><i></i> PROFILE</span>
                <h2>基本资料</h2>
              </div>
              <span class="profile-card-icon"><Icon name="user" :size="20" /></span>
            </div>

            <div class="profile-preview">
              <CoverArt
                :src="profileForm.avatar"
                :title="profileForm.nickname || auth.displayName"
                :seed="`user-${auth.user?.id || 'me'}`"
                kind="artist"
                :size="68"
                :radius="50"
              />
              <div>
                <strong>{{ profileForm.nickname || auth.displayName }}</strong>
                <span>@{{ auth.user?.username }} · 头像与昵称预览</span>
              </div>
            </div>

            <form class="profile-form" @submit.prevent="saveProfile">
              <label class="form-field">
                <span>昵称</span>
                <input
                  v-model="profileForm.nickname"
                  class="form-control"
                  maxlength="50"
                  placeholder="请输入昵称"
                  autocomplete="nickname"
                />
              </label>
              <label class="form-field">
                <span>头像地址</span>
                <input
                  v-model="profileForm.avatar"
                  class="form-control"
                  placeholder="https://… 或 /uploads/…"
                />
                <small class="form-note">留空时会使用根据昵称生成的专属渐变头像。</small>
              </label>
              <button type="submit" class="btn btn-primary profile-submit" :disabled="profileSaving">
                <span v-if="profileSaving" class="spinner"></span>
                {{ profileSaving ? '保存中…' : '保存资料' }}
              </button>
            </form>
          </div>

          <div class="panel profile-card">
            <div class="profile-card-head">
              <div>
                <span class="eyebrow"><i></i> SECURITY</span>
                <h2>修改密码</h2>
              </div>
              <span class="profile-card-icon"><Icon name="lock" :size="20" /></span>
            </div>

            <form class="profile-form" @submit.prevent="savePassword">
              <label class="form-field">
                <span>原密码</span>
                <input
                  v-model="passwordForm.oldPassword"
                  class="form-control"
                  type="password"
                  placeholder="请输入当前密码"
                  autocomplete="current-password"
                />
              </label>
              <div class="password-row">
                <label class="form-field">
                  <span>新密码</span>
                  <input
                    v-model="passwordForm.newPassword"
                    class="form-control"
                    type="password"
                    placeholder="6-50 个字符"
                    autocomplete="new-password"
                  />
                </label>
                <label class="form-field">
                  <span>确认新密码</span>
                  <input
                    v-model="passwordForm.confirmPassword"
                    class="form-control"
                    type="password"
                    placeholder="请再次输入"
                    autocomplete="new-password"
                  />
                </label>
              </div>
              <small class="form-note">为了账号安全，建议使用字母、数字与符号组合的密码。</small>
              <button type="submit" class="btn btn-ghost profile-submit" :disabled="passwordSaving">
                <span v-if="passwordSaving" class="spinner"></span>
                {{ passwordSaving ? '提交中…' : '更新密码' }}
              </button>
            </form>
          </div>
        </div>
      </section>
    </Transition>

    <!-- 歌单表单弹窗 -->
    <BaseModal
      v-model="playlistFormVisible"
      size="sm"
      :eyebrow="playlistFormMode === 'create' ? 'NEW PLAYLIST' : 'EDIT PLAYLIST'"
      :title="playlistFormMode === 'create' ? '新建歌单' : '编辑歌单'"
      :subtitle="playlistFormMode === 'create' ? '给这段声音组合起一个名字。' : '修改歌单的名称、简介或封面。'"
    >
      <form class="form-stack" @submit.prevent="submitPlaylist">
        <label class="form-field">
          <span>歌单名称<em>*</em></span>
          <input
            v-model="playlistForm.name"
            class="form-control"
            maxlength="100"
            placeholder="例如：深夜循环 / 通勤路上"
            @keyup.enter="submitPlaylist"
          />
        </label>
        <label class="form-field">
          <span>简介</span>
          <textarea
            v-model="playlistForm.description"
            class="form-control"
            rows="3"
            maxlength="255"
            placeholder="选填，用一句话描述这个歌单的气质"
          ></textarea>
        </label>
        <label class="form-field">
          <span>封面地址</span>
          <input
            v-model="playlistForm.coverUrl"
            class="form-control"
            placeholder="选填，图片地址；留空则自动生成封面"
          />
        </label>
      </form>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="playlistFormVisible = false">取消</button>
        <button type="button" class="btn btn-primary" :disabled="playlistSaving" @click="submitPlaylist">
          <span v-if="playlistSaving" class="spinner"></span>
          {{ playlistSaving ? '保存中…' : '保存歌单' }}
        </button>
      </template>
    </BaseModal>

    <!-- 歌单详情弹窗 -->
    <BaseModal
      v-model="detailDialogVisible"
      size="lg"
      eyebrow="PLAYLIST"
      :title="playlistDetail?.name || '歌单详情'"
      :subtitle="playlistDetail?.description || '这是你的私人歌单'"
    >
      <div v-if="detailLoading" class="detail-loading">
        <span class="spinner"></span>
        正在打开歌单…
      </div>

      <template v-else-if="playlistDetail">
        <div class="pd-summary">
          <div class="pd-cover">
            <CoverArt
              :src="playlistDetail.coverUrl"
              :title="playlistDetail.name"
              :seed="`playlist-${playlistDetail.id}`"
              kind="album"
              :radius="18"
            />
          </div>
          <div class="pd-copy">
            <span class="eyebrow"><i></i> {{ playlistDetail.songs?.length || 0 }} {{ (playlistDetail.songs?.length || 0) === 1 ? 'TRACK' : 'TRACKS' }}</span>
            <strong>{{ playlistDetail.name }}</strong>
            <p>{{ playlistDetail.description || '暂无简介' }}</p>
            <small>创建于 {{ formatDateTime(playlistDetail.createdAt) }}</small>
          </div>
        </div>

        <div v-if="playlistDetail.songs?.length" class="pd-list">
          <TrackRow
            v-for="(song, index) in playlistDetail.songs"
            :key="song.id"
            :song="song"
            :queue="playlistDetail.songs"
            :number="index + 1"
            :show-favorite="false"
            :show-genre="false"
            remove-label="移除"
            @remove="removeSongFromDetail"
          />
        </div>
        <EmptyState
          v-else
          compact
          icon="music"
          title="歌单里还没有歌曲"
          text="去歌曲库挑选喜欢的歌，点击「+」加入这里。"
        />
      </template>

      <template #footer>
        <button type="button" class="btn btn-ghost" @click="detailDialogVisible = false">关闭</button>
        <button type="button" class="btn btn-primary" @click="goSongsFromDetail">
          去歌曲库添加
          <Icon name="arrow-right" :size="15" />
        </button>
      </template>
    </BaseModal>

    <PlaylistPicker v-model="playlistPickerOpen" :song="playlistPickerSong" @added="loadPlaylists" />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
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
import TrackRow from '../components/TrackRow.vue'
import { formatDateTime, pad2 } from '../utils/format'

const router = useRouter()
const auth = useAuthStore()
const favoriteStore = useFavoriteStore()
const player = usePlayerStore()
const ui = useUiStore()

const activeTab = ref('favorites')

// 切换到对应标签时刷新数据，保证在歌单选择器里新建 / 添加后的数量与列表立即同步
function switchTab(key) {
  activeTab.value = key
  if (key === 'favorites') {
    loadFavorites(favPage.value)
    favoriteStore.load()
  } else if (key === 'playlists') {
    loadPlaylists()
  } else if (key === 'history') {
    loadHistory(historyPage.value)
  }
}

const tabs = computed(() => [
  { key: 'favorites', label: '我的收藏', icon: 'heart', count: favoriteTotalAll.value },
  { key: 'playlists', label: '我的歌单', icon: 'folder', count: playlists.value.length },
  { key: 'history', label: '播放历史', icon: 'clock', count: historyTotal.value },
  { key: 'profile', label: '个人资料', icon: 'user', count: null }
])

// ===== 我的收藏 =====
const favorites = ref([])
const favTotal = ref(0)
const favPage = ref(1)
const favSize = 6
const favLoading = ref(false)
const favType = ref('SONG')

const favFilters = [
  { key: 'SONG', label: '歌曲' },
  { key: 'ARTIST', label: '歌手' },
  { key: 'ALBUM', label: '专辑' }
]

const favoriteTotalAll = computed(
  () => favoriteStore.songIds.size + favoriteStore.artistIds.size + favoriteStore.albumIds.size
)
const favoriteSongs = computed(() => favorites.value.map((item) => item.song).filter(Boolean))
const favoriteArtists = computed(() => favorites.value.map((item) => item.artist).filter(Boolean))
const favoriteAlbums = computed(() => favorites.value.map((item) => item.album).filter(Boolean))

function switchFavType(key) {
  if (favType.value === key) return
  favType.value = key
  favPage.value = 1
  loadFavorites(1)
}

async function loadFavorites(targetPage = 1) {
  favLoading.value = true
  try {
    const res = await userApi.favorites({ page: targetPage, size: favSize, type: favType.value })
    favorites.value = res?.records || []
    favTotal.value = res?.total || 0
    favPage.value = targetPage
  } catch (e) {
    // 拦截器已提示
  } finally {
    favLoading.value = false
  }
}

async function removeFavoriteBySong(song) {
  const item = favorites.value.find((row) => row.targetId === song.id || row.song?.id === song.id)
  if (!item) return
  const ok = await ui.ask({
    title: '取消收藏',
    message: `确定取消收藏《${item.song?.title || '这首歌'}》吗？`,
    confirmText: '取消收藏',
    cancelText: '再想想',
    danger: true
  })
  if (!ok) return
  try {
    await userApi.removeFavorite('SONG', item.targetId)
    ui.success('已取消收藏')
    if (favorites.value.length === 1 && favPage.value > 1) favPage.value -= 1
    await Promise.all([loadFavorites(favPage.value), favoriteStore.load()])
  } catch (e) {
    // 拦截器已提示
  }
}

async function removeFavoriteArtist(item) {
  const ok = await ui.ask({
    title: '取消收藏',
    message: `确定取消收藏歌手「${item.artist?.name || ''}」吗？`,
    confirmText: '取消收藏',
    cancelText: '再想想',
    danger: true
  })
  if (!ok) return
  try {
    await userApi.removeFavorite('ARTIST', item.targetId)
    ui.success('已取消收藏')
    if (favorites.value.length === 1 && favPage.value > 1) favPage.value -= 1
    await Promise.all([loadFavorites(favPage.value), favoriteStore.load()])
  } catch (e) {
    // 拦截器已提示
  }
}

async function removeFavoriteAlbum(item) {
  const ok = await ui.ask({
    title: '取消收藏',
    message: `确定取消收藏专辑「${item.album?.title || ''}」吗？`,
    confirmText: '取消收藏',
    cancelText: '再想想',
    danger: true
  })
  if (!ok) return
  try {
    await userApi.removeFavorite('ALBUM', item.targetId)
    ui.success('已取消收藏')
    if (favorites.value.length === 1 && favPage.value > 1) favPage.value -= 1
    await Promise.all([loadFavorites(favPage.value), favoriteStore.load()])
  } catch (e) {
    // 拦截器已提示
  }
}

// ===== 我的歌单 =====
const playlists = ref([])
const playlistLoading = ref(false)
const playlistFormVisible = ref(false)
const playlistFormMode = ref('create')
const playlistSaving = ref(false)
const playlistForm = reactive({ id: null, name: '', description: '', coverUrl: '' })

const detailDialogVisible = ref(false)
const detailLoading = ref(false)
const playlistDetail = ref(null)

const playlistPickerOpen = ref(false)
const playlistPickerSong = ref(null)

async function loadPlaylists() {
  playlistLoading.value = true
  try {
    playlists.value = (await userApi.playlists()) || []
  } catch (e) {
    // 拦截器已提示
  } finally {
    playlistLoading.value = false
  }
}

function resetPlaylistForm() {
  playlistForm.id = null
  playlistForm.name = ''
  playlistForm.description = ''
  playlistForm.coverUrl = ''
}

function openCreatePlaylist() {
  resetPlaylistForm()
  playlistFormMode.value = 'create'
  playlistFormVisible.value = true
}

function openEditPlaylist(playlist) {
  playlistForm.id = playlist.id
  playlistForm.name = playlist.name || ''
  playlistForm.description = playlist.description || ''
  playlistForm.coverUrl = playlist.coverUrl || ''
  playlistFormMode.value = 'edit'
  playlistFormVisible.value = true
}

async function submitPlaylist() {
  if (playlistSaving.value) return
  const name = playlistForm.name.trim()
  if (!name) {
    ui.warning('歌单名称不能为空')
    return
  }
  const payload = {
    name,
    description: playlistForm.description.trim(),
    coverUrl: playlistForm.coverUrl.trim()
  }
  playlistSaving.value = true
  try {
    if (playlistFormMode.value === 'create') {
      await userApi.createPlaylist(payload)
      ui.success('歌单创建成功')
    } else {
      await userApi.updatePlaylist(playlistForm.id, payload)
      ui.success('歌单已更新')
    }
    playlistFormVisible.value = false
    await loadPlaylists()
  } catch (e) {
    // 拦截器已提示
  } finally {
    playlistSaving.value = false
  }
}

async function removePlaylist(playlist) {
  const ok = await ui.ask({
    title: '删除歌单',
    message: `确定删除《${playlist.name}》吗？歌单内的歌曲关联会一并删除，且无法恢复。`,
    confirmText: '删除歌单',
    cancelText: '保留',
    danger: true
  })
  if (!ok) return
  try {
    await userApi.deletePlaylist(playlist.id)
    ui.success('歌单已删除')
    await loadPlaylists()
  } catch (e) {
    // 拦截器已提示
  }
}

async function openPlaylistDetail(playlist) {
  detailDialogVisible.value = true
  detailLoading.value = true
  playlistDetail.value = null
  try {
    playlistDetail.value = await userApi.playlistDetail(playlist.id)
  } catch (e) {
    detailDialogVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function removeSongFromDetail(song) {
  if (!playlistDetail.value) return
  const ok = await ui.ask({
    title: '移出歌单',
    message: `确定将《${song.title}》从歌单中移除吗？歌曲本身不会从曲库删除。`,
    confirmText: '移出歌单',
    cancelText: '取消',
    danger: true
  })
  if (!ok) return
  try {
    const playlistId = playlistDetail.value.id
    await userApi.removeSongFromPlaylist(playlistId, song.id)
    ui.success('已移出歌单')
    playlistDetail.value = await userApi.playlistDetail(playlistId)
    await loadPlaylists()
  } catch (e) {
    // 拦截器已提示
  }
}

function goSongsFromDetail() {
  detailDialogVisible.value = false
  router.push('/songs')
}

function openPlaylistPicker(song) {
  playlistPickerSong.value = song
  playlistPickerOpen.value = true
}

// ===== 播放历史 =====
const history = ref([])
const historyTotal = ref(0)
const historyPage = ref(1)
const historySize = 8
const historyLoading = ref(false)

const historySongs = computed(() => history.value.map((item) => item.song).filter(Boolean))

async function loadHistory(targetPage = 1) {
  historyLoading.value = true
  try {
    const res = await userApi.history({ page: targetPage, size: historySize })
    history.value = res?.records || []
    historyTotal.value = res?.total || 0
    historyPage.value = targetPage
  } catch (e) {
    // 拦截器已提示
  } finally {
    historyLoading.value = false
  }
}

async function clearAllHistory() {
  const ok = await ui.ask({
    title: '清空播放历史',
    message: '确定清空全部播放历史吗？此操作无法恢复。',
    confirmText: '清空历史',
    cancelText: '取消',
    danger: true
  })
  if (!ok) return
  try {
    await userApi.clearHistory()
    ui.success('播放历史已清空')
    await loadHistory(1)
  } catch (e) {
    // 拦截器已提示
  }
}

// ===== 个人资料 =====
const profileForm = reactive({ nickname: '', avatar: '' })
const profileSaving = ref(false)
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const passwordSaving = ref(false)

watch(
  () => auth.user,
  (user) => {
    if (user) {
      profileForm.nickname = user.nickname || ''
      profileForm.avatar = user.avatar || ''
    }
  },
  { immediate: true }
)

async function saveProfile() {
  const nickname = profileForm.nickname.trim()
  if (!nickname) {
    ui.warning('昵称不能为空')
    return
  }
  if (profileSaving.value) return
  profileSaving.value = true
  try {
    const avatar = profileForm.avatar.trim()
    const res = await userApi.updateProfile({ nickname, avatar })
    auth.updateUser({ nickname: res?.nickname ?? nickname, avatar: res?.avatar ?? avatar })
    ui.success('个人资料已更新')
  } catch (e) {
    // 拦截器已提示
  } finally {
    profileSaving.value = false
  }
}

async function savePassword() {
  const { oldPassword, newPassword, confirmPassword } = passwordForm
  if (!oldPassword) {
    ui.warning('请输入原密码')
    return
  }
  if (!newPassword || newPassword.length < 6 || newPassword.length > 50) {
    ui.warning('新密码长度需要在 6 到 50 个字符之间')
    return
  }
  if (newPassword !== confirmPassword) {
    ui.warning('两次输入的新密码不一致')
    return
  }
  if (oldPassword === newPassword) {
    ui.warning('新密码不能与原密码相同')
    return
  }
  if (passwordSaving.value) return
  passwordSaving.value = true
  try {
    await userApi.changePassword({ oldPassword, newPassword })
    ui.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (e) {
    // 拦截器已提示
  } finally {
    passwordSaving.value = false
  }
}

onMounted(() => {
  loadFavorites(1)
  loadPlaylists()
  loadHistory(1)
  if (auth.isLoggedIn) favoriteStore.load()
})
</script>

<style scoped>
.user-page {
  padding-top: 44px;
  padding-bottom: 20px;
}

/* ---------- 用户头图 ---------- */
.user-hero {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 34px 36px;
  border-radius: 30px;
  background:
    radial-gradient(circle at 86% 12%, rgba(var(--lime-rgb), 0.14), transparent 44%),
    radial-gradient(circle at 6% 100%, rgba(255, 112, 67, 0.1), transparent 42%),
    linear-gradient(145deg, #1a1d27, #12141b 72%);
  border: 1px solid var(--line);
}

.hero-word {
  position: absolute;
  right: 26px;
  bottom: -22px;
  z-index: 0;
  font-size: clamp(82px, 10vw, 148px);
  line-height: 1;
  letter-spacing: -0.05em;
  color: transparent;
  -webkit-text-stroke: 1px rgba(var(--fg-rgb), 0.075);
  pointer-events: none;
  user-select: none;
  white-space: nowrap;
}

.user-identity {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 24px;
  min-width: 0;
}

.user-avatar {
  position: relative;
  width: 104px;
  height: 104px;
  flex-shrink: 0;
  border-radius: 50%;
  box-shadow: 0 24px 46px rgba(var(--shadow-rgb), 0.44), 0 0 0 4px rgba(var(--lime-rgb), 0.2);
}

.avatar-status {
  position: absolute;
  right: 4px;
  bottom: 6px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--lime);
  border: 4px solid var(--surface);
}

.user-copy {
  min-width: 0;
}

.user-copy h1 {
  margin-top: 11px;
  font-size: clamp(30px, 3.4vw, 46px);
  line-height: 1.06;
  letter-spacing: -0.04em;
  font-weight: 800;
  word-break: break-word;
}

.user-copy h1 .serif {
  font-size: 0.82em;
  font-weight: 500;
  color: var(--accent);
  white-space: nowrap;
}

.user-copy p {
  margin-top: 10px;
  font-size: 13px;
  color: var(--muted);
}

.user-hero-actions {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  flex-wrap: wrap;
}

.role-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 34px;
  padding: 0 14px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.045);
  font-size: 12px;
  font-weight: 650;
  color: var(--text-soft);
}

.role-pill.is-admin {
  color: var(--accent);
  border-color: rgba(var(--lime-rgb), 0.24);
  background: rgba(var(--lime-rgb), 0.08);
}

/* ---------- 统计 ---------- */
.user-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 18px;
  border-radius: 20px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.028);
}

.stat-icon {
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  border-radius: 14px;
  flex-shrink: 0;
}

.stat-icon.is-lime {
  color: var(--accent);
  background: rgba(var(--lime-rgb), 0.1);
}

.stat-icon.is-orange {
  color: var(--orange);
  background: rgba(255, 112, 67, 0.1);
}

.stat-icon.is-sky {
  color: var(--sky);
  background: rgba(125, 211, 252, 0.1);
}

.stat-card > div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-card strong {
  font-size: 26px;
  line-height: 1;
  color: var(--text);
}

.stat-card span:not(.stat-icon) {
  font-size: 11.5px;
  color: var(--muted);
}

/* ---------- 标签页 ---------- */
.user-tabs {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 28px;
  border-bottom: 1px solid var(--line);
  overflow-x: auto;
  overflow-y: hidden;
}

.user-tab {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 48px;
  padding: 0 18px;
  border: 0;
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  font-size: 13.5px;
  font-weight: 650;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.2s ease;
}

.user-tab:hover {
  color: var(--text);
}

.user-tab::after {
  content: '';
  position: absolute;
  left: 14px;
  right: 14px;
  bottom: -1px;
  height: 2px;
  border-radius: 2px;
  background: var(--lime);
  transform: scaleX(0);
  transition: transform 0.28s var(--ease);
}

.user-tab.is-active {
  color: var(--text);
}

.user-tab.is-active::after {
  transform: scaleX(1);
}

.user-tab em {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 21px;
  height: 19px;
  padding: 0 6px;
  border-radius: 999px;
  background: rgba(var(--ink-rgb), 0.07);
  color: var(--muted);
  font-style: normal;
  font-size: 10.5px;
  font-weight: 700;
}

.user-tab.is-active em {
  color: #0b0c10;
  background: var(--lime);
}

.tab-panel {
  margin-top: 22px;
}

/* ---------- 面板 ---------- */
.panel {
  padding: 26px;
  border-radius: 26px;
  border: 1px solid var(--line);
  background: linear-gradient(180deg, rgba(var(--ink-rgb), 0.038), rgba(var(--ink-rgb), 0.012));
}

.panel-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.panel-head h2 {
  margin-top: 10px;
  font-size: clamp(23px, 2.3vw, 30px);
  font-weight: 780;
  letter-spacing: -0.03em;
  line-height: 1.1;
}

.panel-head h2 .serif {
  margin-left: 8px;
  color: var(--accent);
  font-weight: 500;
  font-size: 0.92em;
}

.panel-head p {
  margin-top: 7px;
  font-size: 12.5px;
  color: var(--muted);
}

.panel-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.fav-filter {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px;
  border-radius: 999px;
  background: rgba(var(--ink-rgb), 0.05);
}

.fav-filter-btn {
  height: 30px;
  padding: 0 14px;
  border: 0;
  border-radius: 999px;
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease;
}

.fav-filter-btn:hover {
  color: var(--text);
}

.fav-filter-btn.is-active {
  color: #0b0c10;
  background: var(--lime);
  font-weight: 700;
}

.fav-artist-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.fav-artist-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  border-radius: 18px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.025);
}

.fav-artist-copy {
  flex: 1;
  min-width: 0;
}

.fav-artist-copy h3 {
  font-size: 15px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fav-artist-copy p {
  margin-top: 3px;
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fav-album-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.fav-album-card {
  border-radius: 18px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.025);
  overflow: hidden;
}

.fav-album-card :deep(.cover-art) {
  width: 100%;
  aspect-ratio: 1;
}

.fav-album-copy {
  padding: 12px 14px 4px;
}

.fav-album-copy h3 {
  font-size: 14px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fav-album-copy p {
  margin-top: 2px;
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fav-go {
  display: inline-block;
  margin: 6px 14px 14px;
  font-size: 12px;
  font-weight: 650;
  color: var(--accent);
  text-decoration: none;
}

.fav-go:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.fav-remove {
  margin-left: 2px;
  color: var(--orange);
}

@media (max-width: 720px) {
  .fav-artist-grid,
  .fav-album-grid {
    grid-template-columns: 1fr;
  }

  .panel-head {
    flex-direction: column;
    align-items: flex-start;
  }
}

.panel-skeletons {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.row-skeleton {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 10px;
}

.rsk-cover {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  flex-shrink: 0;
}

.rsk-lines {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.rsk-title {
  width: 32%;
  height: 13px;
}

.rsk-sub {
  width: 48%;
  height: 11px;
  opacity: 0.7;
}

.rsk-btn {
  width: 72px;
  height: 30px;
  border-radius: 999px;
}

/* ---------- 歌单 ---------- */
.playlist-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.playlist-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 18px;
  border-radius: 22px;
  border: 1px solid var(--line);
  background: rgba(var(--ink-rgb), 0.035);
  transition: border-color 0.25s ease, background 0.25s ease, transform 0.3s var(--ease);
}

.playlist-card:hover {
  border-color: rgba(var(--lime-rgb), 0.2);
  background: rgba(var(--ink-rgb), 0.05);
}

.playlist-top {
  display: flex;
  align-items: center;
  gap: 15px;
  min-width: 0;
}

.playlist-cover {
  position: relative;
  width: 96px;
  height: 96px;
  flex-shrink: 0;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 16px 30px rgba(var(--shadow-rgb), 0.34);
}

.playlist-badge {
  position: absolute;
  left: 8px;
  bottom: 8px;
  height: 21px;
  padding: 0 8px;
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  background: rgba(11, 12, 16, 0.72);
  border: 1px solid rgba(var(--ink-rgb), 0.16);
  color: #fff;
  font-size: 9.5px;
  font-weight: 700;
  backdrop-filter: blur(8px);
}

.playlist-copy {
  min-width: 0;
}

.pl-cap {
  font-size: 9px;
  font-weight: 750;
  letter-spacing: 0.15em;
  color: var(--dim);
}

.playlist-copy h3 {
  margin-top: 6px;
  font-size: 20px;
  font-weight: 750;
  letter-spacing: -0.025em;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.playlist-copy p {
  margin-top: 7px;
  font-size: 12.5px;
  line-height: 1.65;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.playlist-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding-top: 13px;
  border-top: 1px solid var(--line);
}

.pl-date {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 11px;
  color: var(--dim);
  white-space: nowrap;
}

.pl-actions {
  display: flex;
  align-items: center;
  gap: 2px;
}

.pl-main {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 34px;
  padding: 0 13px;
  margin-right: 3px;
  border-radius: 999px;
  border: 0;
  background: rgba(var(--lime-rgb), 0.1);
  color: var(--accent);
  font-family: inherit;
  font-size: 12px;
  font-weight: 650;
  cursor: pointer;
  transition: background 0.2s ease, gap 0.2s ease;
}

.pl-main:hover {
  background: rgba(var(--lime-rgb), 0.18);
  gap: 9px;
}

.pl-actions .icon-btn {
  width: 33px;
  height: 33px;
}

.pl-del:hover {
  color: var(--danger-text);
  background: rgba(255, 112, 67, 0.1);
  border-color: rgba(255, 112, 67, 0.2);
}

.playlist-new {
  align-items: center;
  justify-content: center;
  gap: 6px;
  min-height: 178px;
  border-style: dashed;
  border-color: rgba(var(--fg-rgb), 0.16);
  background: transparent;
  color: var(--muted);
  font-family: inherit;
  cursor: pointer;
  transition: all 0.25s ease;
}

.playlist-new:hover {
  border-color: rgba(var(--lime-rgb), 0.42);
  background: rgba(var(--lime-rgb), 0.035);
  color: var(--text);
  transform: translateY(-2px);
}

.new-icon {
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  margin-bottom: 5px;
  border-radius: 50%;
  border: 1px solid var(--line-strong);
  color: var(--accent);
  transition: all 0.25s ease;
}

.playlist-new:hover .new-icon {
  color: #0b0c10;
  background: var(--lime);
  border-color: var(--accent);
  transform: rotate(90deg);
}

.playlist-new strong {
  font-size: 14px;
  font-weight: 650;
}

.playlist-new > span:last-child {
  font-size: 12px;
  color: var(--dim);
}

.playlist-skeleton {
  flex-direction: row;
  align-items: center;
  min-height: 178px;
}

.psk-cover {
  width: 96px;
  height: 96px;
  border-radius: 18px;
  flex-shrink: 0;
}

.psk-lines {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.psk-title {
  width: 52%;
  height: 18px;
}

.psk-sub {
  width: 82%;
  height: 12px;
  opacity: 0.7;
}

/* ---------- 资料 ---------- */
.profile-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.profile-card {
  min-width: 0;
}

.profile-card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.profile-card-head h2 {
  margin-top: 9px;
  font-size: 23px;
  font-weight: 760;
  letter-spacing: -0.025em;
}

.profile-card-icon {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 14px;
  color: var(--accent);
  background: rgba(var(--lime-rgb), 0.09);
  border: 1px solid rgba(var(--lime-rgb), 0.14);
}

.profile-preview {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 13px;
  margin-bottom: 18px;
  border-radius: 18px;
  background: rgba(var(--ink-rgb), 0.035);
  border: 1px solid var(--line);
}

.profile-preview > div {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.profile-preview strong {
  font-size: 15px;
  font-weight: 650;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.profile-preview span {
  font-size: 11.5px;
  color: var(--muted);
}

.profile-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.password-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.profile-submit {
  align-self: flex-start;
  margin-top: 2px;
  height: 44px;
}

/* ---------- 弹窗内容 ---------- */
.form-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 40px 0;
  font-size: 13px;
  color: var(--muted);
}

.pd-summary {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px;
  margin-bottom: 16px;
  border-radius: 20px;
  background: rgba(var(--ink-rgb), 0.04);
  border: 1px solid var(--line);
}

.pd-cover {
  width: 92px;
  height: 92px;
  flex-shrink: 0;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 14px 28px rgba(var(--shadow-rgb), 0.36);
}

.pd-copy {
  min-width: 0;
}

.pd-copy strong {
  display: block;
  margin-top: 7px;
  font-size: 20px;
  font-weight: 750;
  letter-spacing: -0.02em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pd-copy p {
  margin-top: 5px;
  font-size: 12.5px;
  color: var(--muted);
  line-height: 1.6;
}

.pd-copy small {
  display: block;
  margin-top: 5px;
  font-size: 11px;
  color: var(--dim);
}

.pd-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

@media (max-width: 980px) {
  .user-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .profile-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .user-page {
    padding-top: 28px;
  }

  .user-hero {
    padding: 24px 22px;
    border-radius: 24px;
    gap: 18px;
  }

  .user-identity {
    gap: 16px;
    align-items: flex-start;
  }

  .user-avatar {
    width: 78px;
    height: 78px;
  }

  .user-copy h1 {
    font-size: 28px;
  }

  .user-copy h1 .serif {
    display: block;
    margin-left: 0;
    margin-top: 4px;
    font-size: 0.76em;
  }

  .user-stats {
    gap: 8px;
  }

  .stat-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    padding: 13px;
    border-radius: 16px;
  }

  .stat-icon {
    width: 36px;
    height: 36px;
    border-radius: 11px;
  }

  .stat-card strong {
    font-size: 22px;
  }

  .panel {
    padding: 18px 14px;
    border-radius: 22px;
  }

  .panel-head {
    flex-direction: column;
    align-items: flex-start;
    gap: 14px;
    padding: 0 4px;
  }

  .playlist-grid {
    grid-template-columns: 1fr;
  }

  .playlist-skeleton {
    min-height: 150px;
  }

  .password-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .user-copy h1 {
    font-size: 24px;
  }

  .user-hero-actions {
    width: 100%;
  }

  .user-tab {
    padding: 0 12px;
    font-size: 13px;
    gap: 5px;
  }

  .playlist-top {
    gap: 12px;
  }

  .playlist-cover {
    width: 78px;
    height: 78px;
    border-radius: 15px;
  }

  .playlist-copy h3 {
    font-size: 17px;
  }

  .playlist-foot {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .pl-actions {
    width: 100%;
    justify-content: flex-end;
  }

  .pd-summary {
    align-items: flex-start;
  }

  .pd-cover {
    width: 72px;
    height: 72px;
    border-radius: 14px;
  }

  .profile-preview {
    align-items: flex-start;
  }
}
</style>
