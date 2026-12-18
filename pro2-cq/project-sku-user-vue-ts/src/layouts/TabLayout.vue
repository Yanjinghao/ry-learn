<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const tabs = [
  { name: 'home', path: '/', label: '点餐' },
  { name: 'cart', path: '/cart', label: '购物车' },
  { name: 'orders', path: '/orders', label: '订单' },
  { name: 'mine', path: '/mine', label: '我的' },
]

const active = computed(() => route.name)

function go(path: string) {
  router.push(path)
}
</script>

<template>
  <div>
    <router-view />
    <nav class="tabbar">
      <button
        v-for="t in tabs"
        :key="t.name"
        :class="{ active: active === t.name }"
        @click="go(t.path)"
      >
        {{ t.label }}
      </button>
    </nav>
  </div>
</template>

<style scoped>
.tabbar {
  position: fixed;
  left: 50%;
  bottom: 0;
  transform: translateX(-50%);
  width: min(430px, 100vw);
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  background: #fff;
  border-top: 1px solid var(--line);
  padding-bottom: var(--safe-bottom);
  z-index: 30;
}
.tabbar button {
  border: 0;
  background: transparent;
  padding: 10px 0 8px;
  color: var(--muted);
  font-size: 12px;
  cursor: pointer;
}
.tabbar button.active {
  color: var(--brand);
  font-weight: 700;
}
</style>
