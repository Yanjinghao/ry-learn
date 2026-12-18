<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { cartListApi, cartAddApi, cartSubApi, cartCleanApi } from '@/api'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const toast = useToast()
const list = ref<any[]>([])
const loading = ref(false)

const total = computed(() =>
  list.value.reduce((sum, x) => sum + Number(x.amount || 0) * Number(x.number || 0), 0),
)

async function load() {
  loading.value = true
  try {
    const res: any = await cartListApi()
    list.value = res.data || []
  } catch (e: any) {
    list.value = []
    toast.show(e.message)
  } finally {
    loading.value = false
  }
}

function payload(item: any) {
  return {
    dishId: item.dishId || undefined,
    setmealId: item.setmealId || undefined,
    dishFlavor: item.dishFlavor || undefined,
  }
}

async function plus(item: any) {
  try {
    await cartAddApi(payload(item))
    await load()
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function minus(item: any) {
  try {
    await cartSubApi(payload(item))
    await load()
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function clean() {
  try {
    await cartCleanApi()
    await load()
    toast.show('已清空')
  } catch (e: any) {
    toast.show(e.message)
  }
}

onMounted(load)
</script>

<template>
  <div>
    <header class="topbar">
      <h1>购物车</h1>
      <button class="back" @click="clean">清空</button>
    </header>
    <div class="page">
      <p v-if="loading" class="muted">加载中...</p>
      <div v-else-if="!list.length" class="empty">购物车是空的</div>
      <div v-for="item in list" :key="item.id" class="card row">
        <img :src="item.image || '/vite.svg'" :alt="item.name" />
        <div class="meta">
          <h3>{{ item.name }}</h3>
          <p v-if="item.dishFlavor" class="muted">{{ item.dishFlavor }}</p>
          <div class="bottom">
            <span class="price">¥{{ item.amount }}</span>
            <div class="qty">
              <button @click="minus(item)">-</button>
              <span>{{ item.number }}</span>
              <button @click="plus(item)">+</button>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div v-if="list.length" class="footer">
      <div>
        合计 <span class="price">¥{{ total.toFixed(2) }}</span>
      </div>
      <button class="btn" @click="router.push('/checkout')">去结算</button>
    </div>
  </div>
</template>

<style scoped>
.topbar {
  justify-content: space-between;
}
.row {
  display: grid;
  grid-template-columns: 72px 1fr;
  gap: 10px;
}
.row img {
  width: 72px;
  height: 72px;
  border-radius: 10px;
  object-fit: cover;
  background: #eee;
}
.meta h3 {
  margin: 0 0 4px;
  font-size: 15px;
}
.bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}
.footer {
  position: fixed;
  left: 50%;
  bottom: calc(56px + var(--safe-bottom));
  transform: translateX(-50%);
  width: min(430px, 100vw);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 14px;
  background: #fff;
  border-top: 1px solid var(--line);
}
</style>
