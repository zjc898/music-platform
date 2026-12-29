<template>
  <span class="eq" :class="{ 'is-active': active }" aria-hidden="true">
    <i v-for="n in 4" :key="n" :style="{ animationDelay: `${(n - 1) * 0.14}s` }"></i>
  </span>
</template>

<script setup>
defineProps({
  active: { type: Boolean, default: true }
})
</script>

<style scoped>
.eq {
  display: inline-flex;
  align-items: flex-end;
  justify-content: center;
  gap: 2px;
  width: 16px;
  height: 14px;
  flex-shrink: 0;
}

.eq i {
  width: 2.5px;
  height: 45%;
  border-radius: 999px;
  background: currentColor;
  transform-origin: bottom;
}

.eq.is-active i {
  animation: eq-bounce 0.9s ease-in-out infinite alternate;
}

.eq.is-active i:nth-child(2) {
  animation-duration: 0.7s;
}

.eq.is-active i:nth-child(3) {
  animation-duration: 1.05s;
}

.eq.is-active i:nth-child(4) {
  animation-duration: 0.8s;
}

@keyframes eq-bounce {
  0% {
    height: 22%;
  }
  100% {
    height: 100%;
  }
}
</style>
