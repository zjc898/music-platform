<template>
  <router-link to="/" class="brand" :class="{ 'is-compact': compact }" aria-label="LUMEN 声屿 首页">
    <span class="brand-mark" aria-hidden="true">
      <svg viewBox="0 0 40 40" width="36" height="36">
        <circle cx="20" cy="20" r="20" fill="var(--lime)" />
        <circle cx="20" cy="20" r="12.2" fill="none" stroke="#0b0c10" stroke-width="1.7" opacity=".45" />
        <circle cx="20" cy="20" r="5.2" fill="#0b0c10" />
        <path d="M20 0v9" stroke="#0b0c10" stroke-width="2" opacity=".28" />
        <circle cx="30.6" cy="10.4" r="2.1" fill="#ff7043" />
      </svg>
    </span>
    <span class="brand-copy">
      <strong>LUMEN</strong>
      <small v-if="!compact">声屿 · SOUND ARCHIVE</small>
    </span>
  </router-link>
</template>

<script setup>
defineProps({
  compact: { type: Boolean, default: false }
})
</script>

<style scoped>
.brand {
  display: inline-flex;
  align-items: center;
  gap: 11px;
  text-decoration: none;
  color: inherit;
  flex-shrink: 0;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  transition: transform 0.5s var(--ease);
}

.brand:hover .brand-mark {
  transform: rotate(45deg);
}

.brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1;
}

.brand-copy strong {
  font-size: 19px;
  font-weight: 800;
  letter-spacing: 0.14em;
}

.brand-copy small {
  margin-top: 5px;
  font-size: 9px;
  font-weight: 600;
  letter-spacing: 0.16em;
  color: var(--muted);
  white-space: nowrap;
}
</style>
