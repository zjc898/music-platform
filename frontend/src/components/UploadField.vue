<template>
  <div class="upload-field">
    <div class="upload-row">
      <input
        class="form-control"
        :value="modelValue"
        :placeholder="placeholder"
        @input="onInput"
      />
      <button type="button" class="btn btn-ghost btn-sm upload-btn" :disabled="loading" @click="pickFile">
        <span v-if="loading" class="spinner"></span>
        <Icon v-else name="upload" :size="15" />
        {{ loading ? '上传中…' : buttonText }}
      </button>
    </div>
    <input
      ref="fileInput"
      class="file-input"
      type="file"
      :accept="accept"
      @change="onFileChange"
    />
    <p class="upload-hint">{{ hint }}</p>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { adminApi } from '@/api/admin'
import { useUiStore } from '@/stores/ui'
import Icon from './Icon.vue'

const props = defineProps({
  modelValue: { type: String, default: '' },
  type: { type: String, default: 'image' }, // image | audio
  buttonText: { type: String, default: '上传' },
  placeholder: { type: String, default: '请输入或上传文件地址' }
})

const emit = defineEmits(['update:modelValue'])
const ui = useUiStore()
const loading = ref(false)
const fileInput = ref(null)

const accept = computed(() => (props.type === 'audio' ? '.mp3,.wav' : '.jpg,.jpeg,.png,.gif,.webp'))
const hint = computed(() =>
  props.type === 'audio'
    ? '支持 mp3 / wav，单个文件不超过 50MB；也可以直接粘贴外链地址。'
    : '支持 jpg / jpeg / png / gif / webp，单个文件不超过 5MB。'
)

function onInput(event) {
  emit('update:modelValue', event.target.value)
}

function pickFile() {
  if (loading.value) return
  fileInput.value?.click()
}

async function onFileChange(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return

  if (props.type === 'audio') {
    if (!/\.(mp3|wav)$/i.test(file.name)) {
      ui.warning('音频仅支持 mp3、wav 格式')
      return
    }
    if (file.size > 50 * 1024 * 1024) {
      ui.warning('音频文件不能超过 50MB')
      return
    }
  } else {
    if (!/\.(jpg|jpeg|png|gif|webp)$/i.test(file.name)) {
      ui.warning('图片仅支持 jpg、jpeg、png、gif、webp 格式')
      return
    }
    if (file.size > 5 * 1024 * 1024) {
      ui.warning('图片文件不能超过 5MB')
      return
    }
  }

  loading.value = true
  try {
    const data = await adminApi.upload(file, props.type)
    if (data?.url) {
      emit('update:modelValue', data.url)
      ui.success('文件上传成功')
    }
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.upload-field {
  width: 100%;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.upload-row .form-control {
  flex: 1;
  min-width: 0;
  height: 44px;
  border-radius: 12px;
  font-size: 13px;
}

.upload-btn {
  flex-shrink: 0;
  height: 44px;
  border-radius: 12px;
}

.file-input {
  display: none;
}

.upload-hint {
  margin-top: 7px;
  font-size: 11.5px;
  line-height: 1.5;
  color: var(--dim);
}
</style>
