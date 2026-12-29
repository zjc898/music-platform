<template>
  <Teleport to="body">
    <Transition name="modal">
      <div v-if="modelValue" class="modal-overlay" @mousedown.self="tryClose">
        <section
          class="modal-surface"
          :class="`size-${size}`"
          role="dialog"
          aria-modal="true"
          :aria-label="title || ariaLabel"
        >
          <header v-if="title || eyebrow || subtitle || $slots.header" class="modal-head">
            <slot name="header">
              <div class="modal-head-copy">
                <span v-if="eyebrow" class="modal-eyebrow">{{ eyebrow }}</span>
                <h2 v-if="title">{{ title }}</h2>
                <p v-if="subtitle">{{ subtitle }}</p>
              </div>
            </slot>
            <button type="button" class="modal-close" aria-label="关闭弹窗" @click="tryClose">
              <Icon name="close" :size="18" />
            </button>
          </header>
          <div class="modal-body" :class="bodyClass">
            <slot />
          </div>
          <footer v-if="$slots.footer" class="modal-foot">
            <slot name="footer" />
          </footer>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { onBeforeUnmount, watch } from 'vue'
import { isTopOverlay, pushOverlay, removeOverlay } from '../utils/overlay'
import Icon from './Icon.vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '' },
  eyebrow: { type: String, default: '' },
  subtitle: { type: String, default: '' },
  size: { type: String, default: 'md' }, // sm | md | lg | xl
  persistent: { type: Boolean, default: false },
  bodyClass: { type: [String, Array, Object], default: '' },
  ariaLabel: { type: String, default: '弹窗' }
})

const emit = defineEmits(['update:modelValue'])

function close() {
  emit('update:modelValue', false)
}

function tryClose() {
  if (!props.persistent) close()
}

let overlayId = null

function onKeydown(event) {
  if (event.key !== 'Escape') return
  if (!isTopOverlay(overlayId)) return
  event.preventDefault()
  tryClose()
}

function bind(open) {
  if (open) {
    if (!overlayId) overlayId = pushOverlay()
    window.addEventListener('keydown', onKeydown)
  } else {
    if (overlayId) {
      removeOverlay(overlayId)
      overlayId = null
    }
    window.removeEventListener('keydown', onKeydown)
  }
}

watch(
  () => props.modelValue,
  (open) => bind(open),
  { immediate: true }
)

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  if (overlayId) {
    removeOverlay(overlayId)
    overlayId = null
  }
})
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 1200;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: var(--backdrop);
  backdrop-filter: blur(12px);
}

.modal-surface {
  width: 100%;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  background: var(--surface);
  border: 1px solid rgba(var(--ink-rgb), 0.1);
  border-radius: 28px;
  box-shadow: 0 44px 110px rgba(var(--shadow-rgb), 0.66);
  overflow: hidden;
  color: var(--text);
}

.size-sm {
  max-width: 460px;
}

.size-md {
  max-width: 600px;
}

.size-lg {
  max-width: 760px;
}

.size-xl {
  max-width: 1080px;
}

.modal-head {
  position: relative;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  padding: 26px 28px 0;
  flex-shrink: 0;
}

.modal-head-copy {
  min-width: 0;
}

.modal-eyebrow {
  display: block;
  margin-bottom: 8px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--accent);
}

.modal-head h2 {
  font-size: 24px;
  font-weight: 750;
  letter-spacing: -0.02em;
  line-height: 1.25;
}

.modal-head p {
  margin-top: 7px;
  font-size: 13px;
  color: var(--muted);
  line-height: 1.6;
}

.modal-close {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  border-radius: 50%;
  border: 1px solid var(--line);
  color: var(--muted);
  background: rgba(var(--ink-rgb), 0.04);
  cursor: pointer;
  transition: all 0.2s ease;
}

.modal-close:hover {
  color: var(--text);
  background: rgba(var(--ink-rgb), 0.1);
  transform: rotate(90deg);
}

.modal-body {
  padding: 20px 28px 28px;
  overflow-y: auto;
  overscroll-behavior: contain;
}

.modal-foot {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  padding: 16px 28px 22px;
  border-top: 1px solid var(--line);
  flex-shrink: 0;
}

.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.24s ease;
}

.modal-enter-active .modal-surface,
.modal-leave-active .modal-surface {
  transition: transform 0.34s var(--ease), opacity 0.24s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from .modal-surface,
.modal-leave-to .modal-surface {
  opacity: 0;
  transform: translateY(18px) scale(0.975);
}

@media (max-width: 640px) {
  .modal-overlay {
    align-items: flex-end;
    padding: 0;
  }

  .modal-surface {
    max-width: 100%;
    max-height: 94vh;
    border-radius: 26px 26px 0 0;
    border-bottom: 0;
  }

  .modal-head {
    padding: 22px 20px 0;
  }

  .modal-head h2 {
    font-size: 21px;
  }

  .modal-body {
    padding: 18px 20px 24px;
  }

  .modal-foot {
    padding: 14px 20px 20px;
  }
}
</style>
