<template>
  <div class="s-page overview-page">
    <div class="s-page-head">
      <div>
        <span class="s-kicker">OVERVIEW · 总览</span>
        <h1>{{ greeting }}，{{ auth.displayName }}<em>.</em></h1>
        <p>这里是 LUMEN 的今日运营快照。查看曲库热度、处理待审核评论，或者开始维护内容。</p>
      </div>
      <div class="s-head-actions">
        <router-link to="/admin/songs" class="s-btn s-btn-dark">
          <Icon name="plus" :size="15" />
          管理歌曲
        </router-link>
        <router-link to="/admin/comments" class="s-btn s-btn-line">
          评论审核
          <span v-if="stats.pending" class="pending-dot">{{ stats.pending }}</span>
        </router-link>
      </div>
    </div>

    <div class="overview-stats">
      <router-link to="/admin/songs" class="ov-stat is-feature">
        <div class="ov-stat-top">
          <span class="ov-stat-icon"><Icon name="music" :size="20" /></span>
          <Icon name="arrow-up-right" :size="18" class="ov-stat-arrow" />
        </div>
        <span class="ov-stat-label">TRACKS · 歌曲</span>
        <strong class="serif">{{ loading ? '—' : stats.songs }}</strong>
        <small>首歌曲在库 · 点击进入歌曲管理</small>
      </router-link>

      <router-link to="/admin/artists" class="ov-stat">
        <div class="ov-stat-top">
          <span class="ov-stat-icon is-orange"><Icon name="mic" :size="19" /></span>
          <Icon name="arrow-up-right" :size="17" class="ov-stat-arrow" />
        </div>
        <span class="ov-stat-label">ARTISTS · 歌手</span>
        <strong class="serif">{{ loading ? '—' : stats.artists }}</strong>
        <small>位声音创作者</small>
      </router-link>

      <router-link to="/admin/albums" class="ov-stat">
        <div class="ov-stat-top">
          <span class="ov-stat-icon is-blue"><Icon name="album" :size="19" /></span>
          <Icon name="arrow-up-right" :size="17" class="ov-stat-arrow" />
        </div>
        <span class="ov-stat-label">ALBUMS · 专辑</span>
        <strong class="serif">{{ loading ? '—' : stats.albums }}</strong>
        <small>张唱片在架</small>
      </router-link>

      <router-link to="/admin/users" class="ov-stat">
        <div class="ov-stat-top">
          <span class="ov-stat-icon is-lime"><Icon name="users" :size="19" /></span>
          <Icon name="arrow-up-right" :size="17" class="ov-stat-arrow" />
        </div>
        <span class="ov-stat-label">USERS · 用户</span>
        <strong class="serif">{{ loading ? '—' : stats.users }}</strong>
        <small>个已注册账号</small>
      </router-link>
    </div>

    <div class="ov-grid">
      <!-- 热门歌曲 -->
      <section class="s-card">
        <div class="ov-card-head">
          <div>
            <span class="s-kicker">TOP TRACKS</span>
            <h2>热门歌曲 <em class="serif">Most Played</em></h2>
          </div>
          <router-link to="/admin/songs" class="s-btn s-btn-line s-btn-sm">全部歌曲</router-link>
        </div>

        <div v-if="loading" class="ov-track-skeletons">
          <div v-for="n in 5" :key="n" class="ov-track">
            <span class="skeleton sk-rank"></span>
            <span class="skeleton sk-art"></span>
            <div class="sk-lines">
              <span class="skeleton sk-name"></span>
              <span class="skeleton sk-meta"></span>
            </div>
          </div>
        </div>

        <div v-else-if="topSongs.length" class="ov-track-list">
          <div v-for="(song, index) in topSongs" :key="song.id" class="ov-track">
            <span class="ov-rank serif">{{ pad2(index + 1) }}</span>
            <span class="ov-track-art">
              <CoverArt :src="song.coverUrl" :title="song.title" :seed="`song-${song.id}`" :size="44" :radius="12" />
            </span>
            <div class="ov-track-copy">
              <strong>{{ song.title }}</strong>
              <small>{{ song.artistName || '未知歌手' }} · {{ song.albumName || '未知专辑' }}</small>
            </div>
            <div class="ov-track-bar">
              <i :style="{ width: `${playPercent(song)}%` }"></i>
            </div>
            <span class="ov-track-plays">{{ formatCount(song.playCount) }}</span>
          </div>
        </div>

        <div v-else class="s-empty">
          <span class="s-empty-icon"><Icon name="music" :size="24" /></span>
          <strong>暂无歌曲数据</strong>
          <p>新增第一首歌曲后，这里会展示播放热度排行。</p>
        </div>
      </section>

      <!-- 待审核评论 -->
      <section class="s-card">
        <div class="ov-card-head">
          <div>
            <span class="s-kicker">MODERATION</span>
            <h2>
              待审核评论
              <span v-if="stats.pending" class="s-badge is-orange is-plain pending-badge">{{ stats.pending }} 条待处理</span>
            </h2>
          </div>
          <router-link to="/admin/comments" class="s-btn s-btn-line s-btn-sm">去审核</router-link>
        </div>

        <div v-if="loading" class="ov-comment-skeletons">
          <div v-for="n in 3" :key="n" class="ov-comment-skeleton">
            <span class="skeleton sk-avatar"></span>
            <div class="sk-lines">
              <span class="skeleton sk-name"></span>
              <span class="skeleton sk-text"></span>
            </div>
          </div>
        </div>

        <div v-else-if="pendingComments.length" class="ov-comment-list">
          <article v-for="comment in pendingComments" :key="comment.id" class="ov-comment">
            <CoverArt
              :src="comment.avatar"
              :title="comment.nickname || comment.username || '听众'"
              :seed="`user-${comment.userId}`"
              kind="artist"
              :size="38"
              :radius="50"
            />
            <div class="ov-comment-copy">
              <div class="ov-comment-meta">
                <strong>{{ comment.nickname || comment.username || '匿名听众' }}</strong>
                <span>评论了《{{ comment.songTitle || '未知歌曲' }}》</span>
              </div>
              <p>{{ comment.content }}</p>
              <div class="ov-comment-foot">
                <span>{{ formatDateTime(comment.createdAt) }}</span>
                <router-link to="/admin/comments" class="s-link-btn is-positive">去处理</router-link>
              </div>
            </div>
          </article>
        </div>

        <div v-else class="s-empty ov-empty">
          <span class="s-empty-icon is-lime"><Icon name="check" :size="24" /></span>
          <strong>评论队列已清空</strong>
          <p>当前没有待审核的评论，社区氛围保持得很好。</p>
        </div>
      </section>
    </div>

    <!-- 快捷入口 -->
    <div class="ov-shortcuts">
      <router-link to="/admin/songs" class="ov-shortcut">
        <span class="ov-shortcut-icon"><Icon name="music" :size="19" /></span>
        <div>
          <strong>歌曲管理</strong>
          <small>编辑歌曲信息、上下架与上传文件</small>
        </div>
        <Icon name="arrow-right" :size="16" class="ov-shortcut-arrow" />
      </router-link>
      <router-link to="/admin/artists" class="ov-shortcut">
        <span class="ov-shortcut-icon"><Icon name="mic" :size="19" /></span>
        <div>
          <strong>歌手管理</strong>
          <small>维护歌手资料与头像</small>
        </div>
        <Icon name="arrow-right" :size="16" class="ov-shortcut-arrow" />
      </router-link>
      <router-link to="/admin/albums" class="ov-shortcut">
        <span class="ov-shortcut-icon"><Icon name="album" :size="19" /></span>
        <div>
          <strong>专辑管理</strong>
          <small>维护专辑封面、歌手与发行日期</small>
        </div>
        <Icon name="arrow-right" :size="16" class="ov-shortcut-arrow" />
      </router-link>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { adminApi } from '@/api/admin'
import { publicApi } from '@/api/public'
import { useAuthStore } from '@/stores/auth'
import CoverArt from '../../components/CoverArt.vue'
import Icon from '../../components/Icon.vue'
import { formatCount, formatDateTime, pad2 } from '../../utils/format'

const auth = useAuthStore()
const loading = ref(true)
const topSongs = ref([])
const pendingComments = ref([])
const stats = reactive({ songs: 0, artists: 0, albums: 0, users: 0, pending: 0 })

const hour = new Date().getHours()
const greeting = computed(() => {
  if (hour < 6) return '夜深了'
  if (hour < 12) return '早上好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const maxPlays = computed(() => Math.max(1, ...topSongs.value.map((song) => Number(song.playCount) || 0)))

function playPercent(song) {
  return Math.max(6, Math.round(((Number(song.playCount) || 0) / maxPlays.value) * 100))
}

onMounted(async () => {
  try {
    const [songRes, artistRes, albumRes, userRes, commentRes, hotRes] = await Promise.all([
      adminApi.songs({ page: 1, size: 1 }),
      adminApi.artists({ page: 1, size: 1 }),
      adminApi.albums({ page: 1, size: 1 }),
      adminApi.users({ page: 1, size: 1 }),
      adminApi.comments({ page: 1, size: 4, status: 'PENDING' }),
      publicApi.songs({ page: 1, size: 5 })
    ])
    stats.songs = songRes?.total || 0
    stats.artists = artistRes?.total || 0
    stats.albums = albumRes?.total || 0
    stats.users = userRes?.total || 0
    stats.pending = commentRes?.total || 0
    pendingComments.value = commentRes?.records || []
    topSongs.value = hotRes?.records || []
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.overview-page {
  padding-bottom: 32px;
}

.s-page-head h1 em {
  font-family: var(--font-serif);
  font-style: italic;
  font-weight: 500;
  color: #7f9a3c;
}

.pending-dot {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 999px;
  background: #ffe3d5;
  color: #9d3510;
  font-size: 10.5px;
  font-weight: 750;
}

.overview-stats {
  display: grid;
  grid-template-columns: 1.22fr repeat(3, 1fr);
  gap: 14px;
  margin-bottom: 20px;
}

.ov-stat {
  display: flex;
  flex-direction: column;
  padding: 19px 20px 18px;
  border-radius: 22px;
  border: 1px solid rgba(18, 20, 26, 0.07);
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 12px 30px rgba(18, 20, 26, 0.04);
  color: var(--ink);
  text-decoration: none;
  transition: transform 0.28s var(--ease), box-shadow 0.28s ease, border-color 0.2s ease;
}

.ov-stat:hover {
  transform: translateY(-4px);
  border-color: rgba(18, 20, 26, 0.16);
  box-shadow: 0 20px 38px rgba(18, 20, 26, 0.08);
}

.ov-stat.is-feature {
  color: #fff;
  border-color: transparent;
  background:
    radial-gradient(circle at 90% 8%, rgba(217, 255, 95, 0.22), transparent 40%),
    #14171f;
  box-shadow: 0 18px 36px rgba(18, 20, 26, 0.18);
}

.ov-stat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 18px;
}

.ov-stat-icon {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 12px;
  color: #c7ef4d;
  background: rgba(217, 255, 95, 0.1);
}

.ov-stat-icon.is-orange {
  color: #b54722;
  background: #ffe7dc;
}

.ov-stat-icon.is-blue {
  color: #2557ad;
  background: #e3edff;
}

.ov-stat-icon.is-lime {
  color: #4e6d12;
  background: #e6f7ba;
}

.ov-stat.is-feature .ov-stat-icon {
  color: var(--ink);
  background: var(--lime);
}

.ov-stat-arrow {
  color: #a3a095;
  transition: transform 0.25s ease, color 0.2s ease;
}

.ov-stat:hover .ov-stat-arrow {
  color: inherit;
  transform: translate(2px, -2px);
}

.ov-stat.is-feature .ov-stat-arrow {
  color: rgba(255, 255, 255, 0.5);
}

.ov-stat-label {
  font-size: 9.5px;
  font-weight: 750;
  letter-spacing: 0.13em;
  color: #8f8b80;
}

.ov-stat.is-feature .ov-stat-label {
  color: rgba(217, 255, 95, 0.74);
}

.ov-stat strong {
  margin-top: 5px;
  font-size: 42px;
  line-height: 1;
  font-weight: 500;
  letter-spacing: -0.02em;
}

.ov-stat.is-feature strong {
  color: var(--lime);
}

.ov-stat small {
  margin-top: 7px;
  font-size: 11.5px;
  color: #8a867b;
}

.ov-stat.is-feature small {
  color: rgba(255, 255, 255, 0.48);
}

.ov-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(0, 0.85fr);
  gap: 16px;
}

.ov-card-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 16px;
}

.ov-card-head h2 {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
  font-size: 23px;
  font-weight: 780;
  letter-spacing: -0.025em;
}

.ov-card-head h2 em {
  font-weight: 500;
  font-size: 0.84em;
  color: #7c8663;
}

.pending-badge {
  height: 23px;
  font-size: 10.5px;
}

.ov-track {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 11px 0;
  border-top: 1px solid #efebe2;
}

.ov-track-list .ov-track:first-child,
.ov-track-skeletons .ov-track:first-child {
  border-top: 0;
}

.ov-rank {
  width: 26px;
  flex-shrink: 0;
  font-size: 17px;
  color: #9c988c;
}

.ov-track-list .ov-track:first-child .ov-rank {
  color: #4f6a15;
}

.ov-track-art {
  width: 44px;
  height: 44px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 6px 14px rgba(18, 20, 26, 0.14);
}

.ov-track-copy {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.ov-track-copy strong {
  font-size: 13.5px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ov-track-copy small {
  font-size: 11.5px;
  color: #8a867b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ov-track-bar {
  width: 88px;
  height: 5px;
  flex-shrink: 0;
  border-radius: 999px;
  background: #eeebe3;
  overflow: hidden;
}

.ov-track-bar i {
  display: block;
  height: 100%;
  border-radius: 999px;
  background: #1b1f28;
}

.ov-track-list .ov-track:first-child .ov-track-bar i {
  background: #8db52c;
}

.ov-track-plays {
  width: 52px;
  flex-shrink: 0;
  text-align: right;
  font-size: 12px;
  font-weight: 650;
  color: #555b68;
  font-variant-numeric: tabular-nums;
}

/* 评论 */
.ov-comment {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  padding: 13px 0;
  border-top: 1px solid #efebe2;
}

.ov-comment-list .ov-comment:first-child {
  border-top: 0;
  padding-top: 4px;
}

.ov-comment-copy {
  flex: 1;
  min-width: 0;
}

.ov-comment-meta {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 5px 7px;
}

.ov-comment-meta strong {
  font-size: 12.5px;
  font-weight: 700;
}

.ov-comment-meta span {
  font-size: 11px;
  color: #8a867b;
}

.ov-comment-copy p {
  margin-top: 5px;
  font-size: 12.5px;
  line-height: 1.68;
  color: #424755;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
}

.ov-comment-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 3px;
  font-size: 11px;
  color: #9b978c;
}

.ov-empty {
  padding: 38px 16px 30px;
}

.s-empty-icon.is-lime {
  color: #344a0c;
  background: #e8f9bd;
  border-color: #d8eda1;
}

/* 快捷入口 */
.ov-shortcuts {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 16px;
}

.ov-shortcut {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 17px;
  border-radius: 20px;
  border: 1px solid rgba(18, 20, 26, 0.07);
  background: rgba(255, 255, 255, 0.62);
  color: var(--ink);
  text-decoration: none;
  transition: transform 0.26s var(--ease), background 0.2s ease, border-color 0.2s ease;
}

.ov-shortcut:hover {
  transform: translateY(-3px);
  background: #fff;
  border-color: rgba(18, 20, 26, 0.16);
}

.ov-shortcut-icon {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border-radius: 12px;
  background: #eceae3;
  color: var(--ink);
}

.ov-shortcut > div {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.ov-shortcut strong {
  font-size: 13px;
  font-weight: 700;
}

.ov-shortcut small {
  font-size: 11px;
  color: #8a867b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ov-shortcut-arrow {
  margin-left: auto;
  flex-shrink: 0;
  color: #a09c91;
  transition: transform 0.22s ease, color 0.2s ease;
}

.ov-shortcut:hover .ov-shortcut-arrow {
  color: var(--ink);
  transform: translateX(3px);
}

/* 骨架 */
.sk-rank {
  width: 22px;
  height: 16px;
  flex-shrink: 0;
}

.sk-art {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  flex-shrink: 0;
}

.sk-lines {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.sk-name {
  display: block;
  width: 42%;
  height: 12px;
}

.sk-meta {
  display: block;
  width: 62%;
  height: 10px;
  opacity: 0.7;
}

.ov-comment-skeleton {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  padding: 13px 0;
  border-top: 1px solid #efebe2;
}

.ov-comment-skeleton:first-child {
  border-top: 0;
}

.sk-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  flex-shrink: 0;
}

.sk-text {
  display: block;
  width: 88%;
  height: 11px;
  opacity: 0.7;
}

@media (max-width: 1180px) {
  .overview-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .ov-track-bar {
    display: none;
  }
}

@media (max-width: 900px) {
  .ov-grid {
    grid-template-columns: 1fr;
  }

  .ov-shortcuts {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .overview-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }

  .ov-stat {
    padding: 15px 14px;
  }

  .ov-stat-top {
    margin-bottom: 13px;
  }

  .ov-stat strong {
    font-size: 34px;
  }

  .ov-stat small {
    font-size: 10.5px;
    line-height: 1.45;
  }

  .ov-card-head {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
