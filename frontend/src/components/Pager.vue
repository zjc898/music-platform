<template>
  <div v-if="total > 0" class="pager">
    <span class="pager-meta">第 {{ page }} / {{ pageCount }} 页 · 共 {{ total }} 条</span>
    <div v-if="pageCount > 1" class="pager-btns">
      <button
        type="button"
        class="pager-btn pager-arrow"
        :disabled="page <= 1"
        aria-label="上一页"
        @click="go(page - 1)"
      >
        <Icon name="chevron-left" :size="16" />
      </button>
      <template v-for="(item, index) in pages" :key="`${item}-${index}`">
        <span v-if="item === '...'" class="pager-dots">···</span>
        <button
          v-else
          type="button"
          class="pager-btn"
          :class="{ 'is-active': item === page }"
          :aria-current="item === page ? 'page' : undefined"
          @click="go(item)"
        >
          {{ item }}
        </button>
      </template>
      <button
        type="button"
        class="pager-btn pager-arrow"
        :disabled="page >= pageCount"
        aria-label="下一页"
        @click="go(page + 1)"
      >
        <Icon name="chevron-right" :size="16" />
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import Icon from './Icon.vue'

const props = defineProps({
  page: { type: Number, default: 1 },
  size: { type: Number, default: 10 },
  total: { type: Number, default: 0 }
})

const emit = defineEmits(['change'])

const pageCount = computed(() => Math.max(1, Math.ceil((Number(props.total) || 0) / (Number(props.size) || 10))))

const pages = computed(() => {
  const count = pageCount.value
  const current = props.page
  if (count <= 7) return Array.from({ length: count }, (_, i) => i + 1)
  const list = [1]
  if (current > 4) list.push('...')
  const start = Math.max(2, current - 1)
  const end = Math.min(count - 1, current + 1)
  for (let i = start; i <= end; i += 1) list.push(i)
  if (current < count - 3) list.push('...')
  list.push(count)
  return list
})

function go(target) {
  if (target === '...' || target < 1 || target > pageCount.value || target === props.page) return
  emit('change', target)
}
</script>

<style scoped>
.pager {
  --pg-text: var(--text);
  --pg-muted: var(--muted);
  --pg-border: var(--line);
  --pg-hover: rgba(var(--ink-rgb), 0.07);
  --pg-active-bg: var(--lime);
  --pg-active-text: #0b0c10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-top: 24px;
}

.pager-meta {
  font-size: 12px;
  color: var(--pg-muted);
  letter-spacing: 0.02em;
}

.pager-btns {
  display: flex;
  align-items: center;
  gap: 6px;
}

.pager-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 36px;
  height: 36px;
  padding: 0 8px;
  border-radius: 11px;
  border: 1px solid var(--pg-border);
  background: transparent;
  color: var(--pg-text);
  font-family: inherit;
  font-size: 13px;
  font-weight: 650;
  cursor: pointer;
  transition: all 0.2s ease;
}

.pager-btn:hover:not(:disabled):not(.is-active) {
  background: var(--pg-hover);
}

.pager-btn.is-active {
  background: var(--pg-active-bg);
  color: var(--pg-active-text);
  border-color: var(--pg-active-bg);
  box-shadow: 0 6px 16px rgba(var(--lime-rgb), 0.14);
}

.pager-btn:disabled {
  opacity: 0.32;
  cursor: not-allowed;
}

.pager-dots {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  color: var(--pg-muted);
  font-size: 12px;
}
</style>
