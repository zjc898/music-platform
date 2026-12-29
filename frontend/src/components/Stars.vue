<template>
  <div class="stars" :class="{ 'is-readonly': readonly }" :style="{ '--star-size': `${size}px` }" role="radiogroup" aria-label="歌曲评分">
    <button
      v-for="n in 5"
      :key="n"
      type="button"
      class="star-btn"
      :class="{ 'is-on': n <= displayValue }"
      :disabled="readonly"
      :aria-label="`${n} 星`"
      :aria-checked="n === modelValue"
      role="radio"
      @mouseenter="onEnter(n)"
      @mouseleave="hover = 0"
      @click="choose(n)"
    >
      <Icon :name="n <= displayValue ? 'star-filled' : 'star'" :size="size" :stroke-width="1.5" />
    </button>
    <span v-if="showText" class="stars-text">{{ text || (modelValue ? `${modelValue} 星` : '点击评分') }}</span>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import Icon from './Icon.vue'

const props = defineProps({
  modelValue: { type: Number, default: 0 },
  size: { type: Number, default: 24 },
  readonly: { type: Boolean, default: false },
  showText: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'change'])
const hover = ref(0)
const displayValue = computed(() => hover.value || Number(props.modelValue) || 0)

function onEnter(n) {
  if (!props.readonly) hover.value = n
}

function choose(n) {
  if (props.readonly) return
  emit('update:modelValue', n)
  emit('change', n)
}
</script>

<style scoped>
.stars {
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.star-btn {
  display: grid;
  place-items: center;
  width: calc(var(--star-size) + 8px);
  height: calc(var(--star-size) + 8px);
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: transparent;
  color: rgba(var(--ink-rgb), 0.22);
  cursor: pointer;
  transition: color 0.18s ease, transform 0.18s ease;
}

.star-btn:hover:not(:disabled) {
  transform: translateY(-2px) scale(1.06);
}

.star-btn.is-on {
  color: var(--gold);
}

.stars.is-readonly .star-btn {
  cursor: default;
  width: calc(var(--star-size) + 2px);
  height: calc(var(--star-size) + 2px);
}

.stars-text {
  margin-left: 8px;
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
}
</style>
