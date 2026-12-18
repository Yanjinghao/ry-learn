<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getSetmealDishApi, cartAddApi } from '@/api'
import { useToast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const toast = useToast()

const setmeal = ref<any>(null)
const dishes = ref<any[]>([])

async function load() {
  const cache = sessionStorage.getItem('sku_setmeal_' + route.params.id)
  if (cache) setmeal.value = JSON.parse(cache)
  try {
    const res: any = await getSetmealDishApi(route.params.id as string)
    dishes.value = res.data || []
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function add() {
  if (!setmeal.value) {
    toast.show('套餐信息缺失，请从首页进入')
    return
  }
  try {
    await cartAddApi({ setmealId: setmeal.value.id })
    toast.show('已加入购物车')
    router.push('/cart')
  } catch (e: any) {
    toast.show(e.message)
  }
}

onMounted(load)
</script>

<template>
  <div>
    <header class="topbar">
      <button class="back" @click="router.back()">返回</button>
      <h1>套餐详情</h1>
    </header>
    <div class="page-full">
      <template v-if="setmeal">
        <img class="cover" :src="setmeal.image || '/vite.svg'" :alt="setmeal.name" />
        <div class="card">
          <h2>{{ setmeal.name }}</h2>
          <p class="muted">{{ setmeal.description || '暂无描述' }}</p>
          <p class="price">¥{{ setmeal.price }}</p>
        </div>
      </template>
      <div class="card">
        <h3>包含菜品</h3>
        <div v-if="!dishes.length" class="muted">暂无明细或接口未实现</div>
        <div v-for="d in dishes" :key="d.id || d.dishId" class="row">
          <span>{{ d.name }}</span>
          <span class="muted">x{{ d.copies }}</span>
        </div>
      </div>
      <button class="btn btn-block" @click="add">加入购物车</button>
    </div>
  </div>
</template>

<style scoped>
.cover {
  width: 100%;
  height: 220px;
  object-fit: cover;
  border-radius: 14px;
  background: #eee;
  margin-bottom: 10px;
}
h2 {
  margin: 0 0 6px;
}
.price {
  margin: 8px 0 0;
  font-size: 20px;
}
h3 {
  margin: 0 0 10px;
  font-size: 15px;
}
.row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid var(--line);
}
.row:last-child {
  border-bottom: 0;
}
</style>
