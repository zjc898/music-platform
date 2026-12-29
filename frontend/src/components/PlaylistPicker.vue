<template>
  <BaseModal
    :model-value="modelValue"
    eyebrow="SAVE TO PLAYLIST"
    title="加入歌单"
    subtitle="把这首歌收进你的私人收藏夹"
    size="sm"
    @update:model-value="(val) => emit('update:modelValue', val)"
  >
    <div v-if="song" class="pick-song">
      <CoverArt :src="song.coverUrl" :title="song.title" :seed="`song-${song.id}`" :size="52" :radius="13" />
      <div class="pick-song-copy">
        <strong>{{ song.title }}</strong>
        <span>{{ song.artistName || '未知歌手' }} · {{ song.albumName || '未知专辑' }}</span>
      </div>
    </div>

    <div class="pick-body">
      <div v-if="loading" class="pick-loading">
        <span class="spinner"></span>
        <span>正在读取歌单…</span>
      </div>

      <template v-else>
        <div v-if="playlists.length" class="pick-list">
          <button
            v-for="item in playlists"
            :key="item.id"
            type="button"
            class="pick-item"
            :class="{ 'is-selected': selectedId === item.id }"
            @click="selectedId = item.id"
          >
            <CoverArt :src="item.coverUrl" :title="item.name" :seed="`playlist-${item.id}`" kind="album" :size="40" :radius="11" />
            <span class="pick-item-copy">
              <strong>{{ item.name }}</strong>
              <small>{{ item.songCount || 0 }} 首歌曲</small>
            </span>
            <span class="pick-check">
              <Icon v-if="selectedId === item.id" name="check" :size="14" />
            </span>
          </button>
        </div>
        <p v-else class="pick-empty">还没有歌单，在下面输入名称创建一个吧。</p>

        <div class="pick-create">
          <input
            v-model="newName"
            class="form-control"
            maxlength="100"
            placeholder="新建歌单，例如：深夜循环"
            @keyup.enter="createPlaylist"
          />
          <button type="button" class="btn btn-ghost btn-sm" :disabled="creating" @click="createPlaylist">
            <span v-if="creating" class="spinner"></span>
            <Icon v-else name="plus" :size="15" />
            新建
          </button>
        </div>
      </template>
    </div>

    <template #footer>
      <button type="button" class="btn btn-ghost" @click="emit('update:modelValue', false)">取消</button>
      <button type="button" class="btn btn-primary" :disabled="!selectedId || adding" @click="addToPlaylist">
        <span v-if="adding" class="spinner"></span>
        <Icon v-else name="check" :size="16" />
        {{ adding ? '添加中…' : '加入歌单' }}
      </button>
    </template>
  </BaseModal>
</template>

<script setup>
import { ref, watch } from 'vue'
import { userApi } from '@/api/user'
import { useUiStore } from '@/stores/ui'
import BaseModal from './BaseModal.vue'
import CoverArt from './CoverArt.vue'
import Icon from './Icon.vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  song: { type: Object, default: null }
})

const emit = defineEmits(['update:modelValue', 'added'])
const ui = useUiStore()

const loading = ref(false)
const creating = ref(false)
const adding = ref(false)
const playlists = ref([])
const selectedId = ref(null)
const newName = ref('')

async function loadPlaylists() {
  loading.value = true
  try {
    const list = (await userApi.playlists()) || []
    playlists.value = list
    if (!list.some((item) => item.id === selectedId.value)) {
      selectedId.value = list[0]?.id ?? null
    }
  } catch (e) {
    playlists.value = []
  } finally {
    loading.value = false
  }
}

async function createPlaylist() {
  const name = newName.value.trim()
  if (!name) {
    ui.warning('请输入歌单名称')
    return
  }
  creating.value = true
  try {
    const created = await userApi.createPlaylist({ name, description: '', coverUrl: '' })
    ui.success('歌单已创建')
    newName.value = ''
    await loadPlaylists()
    if (created?.id) selectedId.value = created.id
  } catch (e) {
    // 拦截器已提示
  } finally {
    creating.value = false
  }
}

async function addToPlaylist() {
  if (!props.song || !selectedId.value) return
  adding.value = true
  try {
    await userApi.addSongToPlaylist(selectedId.value, props.song.id)
    const target = playlists.value.find((item) => item.id === selectedId.value)
    ui.success(`已加入「${target?.name || '歌单'}」`)
    emit('added', selectedId.value)
    emit('update:modelValue', false)
  } catch (e) {
    // 拦截器已提示
  } finally {
    adding.value = false
  }
}

watch(
  () => props.modelValue,
  (open) => {
    if (open) {
      selectedId.value = null
      newName.value = ''
      loadPlaylists()
    }
  }
)
</script>

<style scoped>
.pick-song {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 12px;
  margin-bottom: 16px;
  border-radius: 16px;
  background: rgba(var(--ink-rgb), 0.045);
  border: 1px solid var(--line);
}

.pick-song-copy {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.pick-song-copy strong {
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pick-song-copy span {
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pick-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.pick-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 26px 0;
  font-size: 13px;
  color: var(--muted);
}

.pick-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-height: 244px;
  overflow-y: auto;
  margin: 0 -4px;
  padding: 2px 4px;
}

.pick-item {
  display: flex;
  align-items: center;
  gap: 11px;
  width: 100%;
  padding: 8px 10px;
  border-radius: 14px;
  border: 1px solid transparent;
  background: transparent;
  color: var(--text);
  text-align: left;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.2s ease;
}

.pick-item:hover {
  background: rgba(var(--ink-rgb), 0.045);
}

.pick-item.is-selected {
  background: rgba(var(--lime-rgb), 0.07);
  border-color: rgba(var(--lime-rgb), 0.3);
}

.pick-item-copy {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.pick-item-copy strong {
  font-size: 13.5px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pick-item-copy small {
  font-size: 11.5px;
  color: var(--muted);
}

.pick-check {
  display: grid;
  place-items: center;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 1px solid var(--line-strong);
  color: #0b0c10;
  flex-shrink: 0;
  transition: all 0.2s ease;
}

.pick-item.is-selected .pick-check {
  background: var(--lime);
  border-color: var(--accent);
}

.pick-empty {
  padding: 14px 4px;
  font-size: 12.5px;
  color: var(--muted);
  line-height: 1.7;
}

.pick-create {
  display: flex;
  gap: 8px;
  padding-top: 4px;
}

.pick-create .form-control {
  height: 42px;
  border-radius: 12px;
  font-size: 13px;
  flex: 1;
  min-width: 0;
}

.pick-create .btn {
  height: 42px;
  flex-shrink: 0;
}
</style>
