<template>
  <Teleport to="body">
    <div class="toast-host" aria-live="polite">
      <TransitionGroup name="toast">
        <div
          v-for="item in ui.toasts"
          :key="item.id"
          class="toast-item"
          :class="`is-${item.type}`"
          role="status"
          @click="ui.dismissToast(item.id)"
        >
          <span class="toast-icon">
            <Icon :name="iconOf(item.type)" :size="15" />
          </span>
          <span class="toast-text">{{ item.message }}</span>
          <button class="toast-close" type="button" aria-label="关闭提示">
            <Icon name="close" :size="13" />
          </button>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>

<script setup>
import { useUiStore } from '@/stores/ui'
import Icon from './Icon.vue'

const ui = useUiStore()

function iconOf(type) {
  if (type === 'success') return 'check'
  if (type === 'error') return 'close'
  if (type === 'warning') return 'info'
  return 'sparkle'
}
</script>

<style scoped>
.toast-host {
  position: fixed;
  top: 22px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 3000;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  width: min(92vw, 460px);
  pointer-events: none;
}

.toast-item {
  pointer-events: auto;
  display: flex;
  align-items: center;
  gap: 11px;
  max-width: 100%;
  padding: 11px 12px 11px 14px;
  border-radius: 999px;
  color: var(--text);
  background: rgba(var(--surface-rgb), 0.96);
  border: 1px solid rgba(var(--ink-rgb), 0.12);
  box-shadow: 0 18px 44px rgba(var(--shadow-rgb), 0.45);
  backdrop-filter: blur(18px);
  font-size: 13px;
  font-weight: 550;
  cursor: pointer;
}

.toast-icon {
  display: grid;
  place-items: center;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  flex-shrink: 0;
  background: rgba(var(--ink-rgb), 0.1);
}

.toast-item.is-success .toast-icon {
  color: #0b0c10;
  background: var(--lime);
}

.toast-item.is-error .toast-icon {
  color: #fff;
  background: var(--orange);
}

.toast-item.is-warning .toast-icon {
  color: #1a1205;
  background: var(--gold);
}

.toast-item.is-info .toast-icon {
  color: #0b0c10;
  background: var(--sky);
}

.toast-text {
  line-height: 1.4;
  word-break: break-word;
}

.toast-close {
  display: grid;
  place-items: center;
  width: 22px;
  height: 22px;
  padding: 0;
  margin-left: 2px;
  border: 0;
  border-radius: 50%;
  color: var(--muted);
  background: transparent;
  cursor: pointer;
  flex-shrink: 0;
}

.toast-close:hover {
  color: var(--text);
  background: rgba(var(--ink-rgb), 0.08);
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.32s var(--ease);
}

.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translateY(-14px) scale(0.96);
}

.toast-move {
  transition: transform 0.3s var(--ease);
}
</style>
