<template>
  <Teleport to="body">
    <Transition name="confirm">
      <div v-if="ui.confirm" class="confirm-overlay" @mousedown.self="ui.answer(false)">
        <div class="confirm-card" role="alertdialog" aria-modal="true" :aria-label="ui.confirm.title">
          <div class="confirm-icon" :class="{ 'is-danger': ui.confirm.danger }">
            <Icon :name="ui.confirm.danger ? 'trash' : 'info'" :size="22" />
          </div>
          <h3>{{ ui.confirm.title }}</h3>
          <p>{{ ui.confirm.message }}</p>
          <div class="confirm-actions">
            <button type="button" class="btn btn-ghost btn-sm" @click="ui.answer(false)">
              {{ ui.confirm.cancelText }}
            </button>
            <button
              type="button"
              class="btn btn-sm"
              :class="ui.confirm.danger ? 'btn-danger-solid' : 'btn-primary'"
              @click="ui.answer(true)"
            >
              {{ ui.confirm.confirmText }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { onBeforeUnmount, onMounted, watch } from 'vue'
import { useUiStore } from '@/stores/ui'
import { isTopOverlay, pushOverlay, removeOverlay } from '../utils/overlay'
import Icon from './Icon.vue'

const ui = useUiStore()
let overlayId = null

function onKeydown(event) {
  if (!ui.confirm || !isTopOverlay(overlayId)) return
  if (event.key === 'Escape') {
    event.preventDefault()
    ui.answer(false)
  } else if (event.key === 'Enter') {
    event.preventDefault()
    ui.answer(true)
  }
}

watch(
  () => ui.confirm,
  (open) => {
    if (open) {
      if (!overlayId) overlayId = pushOverlay()
    } else if (overlayId) {
      removeOverlay(overlayId)
      overlayId = null
    }
  }
)

onMounted(() => window.addEventListener('keydown', onKeydown))
onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  if (overlayId) {
    removeOverlay(overlayId)
    overlayId = null
  }
})
</script>

<style scoped>
.confirm-overlay {
  position: fixed;
  inset: 0;
  z-index: 2500;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 22px;
  background: var(--backdrop);
  backdrop-filter: blur(12px);
}

.confirm-card {
  width: min(100%, 410px);
  padding: 28px;
  border-radius: 26px;
  background: var(--surface-2);
  border: 1px solid rgba(var(--ink-rgb), 0.1);
  box-shadow: 0 36px 90px rgba(var(--shadow-rgb), 0.6);
  text-align: center;
}

.confirm-icon {
  display: grid;
  place-items: center;
  width: 50px;
  height: 50px;
  margin: 0 auto 16px;
  border-radius: 50%;
  color: #0b0c10;
  background: var(--lime);
}

.confirm-icon.is-danger {
  color: var(--danger-text);
  background: rgba(255, 112, 67, 0.14);
  border: 1px solid rgba(255, 112, 67, 0.24);
}

.confirm-card h3 {
  font-size: 21px;
  letter-spacing: -0.01em;
}

.confirm-card p {
  margin-top: 10px;
  color: var(--muted);
  font-size: 13.5px;
  line-height: 1.75;
}

.confirm-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 24px;
}

.confirm-enter-active,
.confirm-leave-active {
  transition: opacity 0.22s ease;
}

.confirm-enter-active .confirm-card,
.confirm-leave-active .confirm-card {
  transition: transform 0.28s var(--ease), opacity 0.22s ease;
}

.confirm-enter-from,
.confirm-leave-to {
  opacity: 0;
}

.confirm-enter-from .confirm-card,
.confirm-leave-to .confirm-card {
  opacity: 0;
  transform: translateY(12px) scale(0.97);
}
</style>
