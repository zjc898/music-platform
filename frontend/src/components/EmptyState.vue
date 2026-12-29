<template>
  <div class="empty-state" :class="{ 'is-compact': compact }">
    <div class="empty-icon">
      <Icon :name="icon" :size="compact ? 22 : 28" />
    </div>
    <h3>{{ title }}</h3>
    <p v-if="text">{{ text }}</p>
    <div v-if="$slots.default" class="empty-action">
      <slot />
    </div>
  </div>
</template>

<script setup>
import Icon from './Icon.vue'

defineProps({
  title: { type: String, default: '这里还没有内容' },
  text: { type: String, default: '' },
  icon: { type: String, default: 'music' },
  compact: { type: Boolean, default: false }
})
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 58px 24px;
  color: var(--muted);
}

.empty-state.is-compact {
  padding: 34px 18px;
}

.empty-icon {
  display: grid;
  place-items: center;
  width: 66px;
  height: 66px;
  margin-bottom: 18px;
  border-radius: 50%;
  color: var(--accent);
  background: rgba(var(--lime-rgb), 0.08);
  border: 1px solid rgba(var(--lime-rgb), 0.16);
}

.is-compact .empty-icon {
  width: 48px;
  height: 48px;
  margin-bottom: 14px;
}

.empty-state h3 {
  color: var(--text);
  font-size: 17px;
  font-weight: 650;
  letter-spacing: -0.01em;
}

.is-compact h3 {
  font-size: 14px;
}

.empty-state p {
  max-width: 360px;
  margin-top: 8px;
  font-size: 13px;
  line-height: 1.7;
}

.empty-action {
  margin-top: 20px;
}
</style>
