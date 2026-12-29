<template>
  <div class="cover-art" :class="[`kind-${kind}`, { 'has-image': showImage }]" :style="styleObj">
    <img
      v-if="showImage"
      :src="finalSrc"
      :alt="title || 'cover'"
      loading="lazy"
      @error="failed = true"
    />
    <div v-else class="cover-art__art" v-html="svg"></div>
    <slot />
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { buildCoverSvg } from '../utils/art'
import { resolveAssetUrl } from '../utils/format'

const props = defineProps({
  src: { type: String, default: '' },
  title: { type: String, default: '' },
  seed: { type: [String, Number], default: '' },
  kind: { type: String, default: 'song' }, // song | album | artist
  radius: { type: [Number, String], default: 18 },
  size: { type: [Number, String], default: null }
})

const failed = ref(false)

watch(
  () => props.src,
  () => {
    failed.value = false
  }
)

const finalSrc = computed(() => resolveAssetUrl(props.src))
const showImage = computed(() => !!finalSrc.value && !failed.value)
const svg = computed(() => buildCoverSvg(props.title || 'Lumen', props.seed || props.title || 'lumen', props.kind))

const styleObj = computed(() => {
  const style = {
    borderRadius: typeof props.radius === 'number' ? `${props.radius}px` : props.radius
  }
  if (props.size !== null) {
    style.width = typeof props.size === 'number' ? `${props.size}px` : props.size
    style.height = typeof props.size === 'number' ? `${props.size}px` : props.size
    style.flexShrink = 0
  }
  return style
})
</script>

<style scoped>
.cover-art {
  position: relative;
  width: 100%;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  flex-shrink: 0;
  background: var(--surface-3);
  user-select: none;
  isolation: isolate;
}

.cover-art[style*='width'] {
  aspect-ratio: auto;
}

.cover-art img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cover-art__art {
  position: absolute;
  inset: 0;
}

.cover-art__art :deep(svg) {
  width: 100%;
  height: 100%;
  display: block;
}
</style>
