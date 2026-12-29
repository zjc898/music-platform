<template>
  <button
    type="button"
    class="mode-toggle"
    :class="{ 'is-day': mode.isDay }"
    :title="`当前为${mode.isDay ? '日间' : '夜间'}模式，点击切换为${mode.isDay ? '夜间' : '日间'}模式`"
    :aria-label="mode.isDay ? '切换为夜间模式' : '切换为日间模式'"
    :aria-pressed="mode.isDay"
    @click="mode.toggle()"
  >
    <Icon :name="mode.isDay ? 'moon' : 'sun'" :size="16" />
    <span class="mode-toggle__text">{{ mode.isDay ? '夜间' : '日间' }}</span>
  </button>
</template>

<script setup>
import { useModeStore } from '@/stores/mode'
import Icon from './Icon.vue'

const mode = useModeStore()
</script>

<style scoped>
.mode-toggle {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 38px;
  padding: 0 13px;
  flex-shrink: 0;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: rgba(var(--ink-rgb), 0.04);
  color: var(--text-soft);
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.mode-toggle:hover {
  color: var(--accent);
  border-color: rgba(var(--lime-rgb), 0.45);
  background: rgba(var(--lime-rgb), 0.08);
}

.mode-toggle:active {
  transform: scale(0.97);
}

.mode-toggle__text {
  line-height: 1;
}

@media (max-width: 720px) {
  .mode-toggle {
    width: 38px;
    padding: 0;
  }

  .mode-toggle__text {
    display: none;
  }
}
</style>
