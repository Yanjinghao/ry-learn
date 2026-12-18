<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getDishListApi, cartAddApi } from '@/api'
import { useToast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const toast = useToast()

const dish = ref<any>(null)
const selected = ref<Record<string, string>>({})
const loading = ref(false)

const flavorText = computed(() =>
  Object.values(selected.value).filter(Boolean).join(','),
)

function parseFlavorValues(raw: string): string[] {
  try {
    const arr = JSON.parse(raw)
    if (Array.isArray(arr)) {
      return arr.map((x) => (typeof x === 'string' ? x : x.value || x.name)).filter(Boolean)
    }
  } catch {
    /* ignore */
  }
  return String(raw || '')
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
}

async function load() {
  loading.value = true
  try {
    const id = String(route.params.id)
    // 1. 优先用首页写入的缓存（点卡片或点 + 都会写）
    const cache = sessionStorage.getItem('sku_dish_' + id)
    if (cache) {
      dish.value = JSON.parse(cache)
    }

    // 2. 有 categoryId 再请求列表核对/补全（用户端没有按 id 查菜接口）
    const categoryId = route.query.categoryId as string
    if (categoryId) {
      const res: any = await getDishListApi(categoryId)
      const found = (res.data || []).find((d: any) => String(d.id) === id)
      if (found) dish.value = found
    }

    if (!dish.value) {
      toast.show('未找到菜品，请从首页进入')
      return
    }
    for (const f of dish.value.flavors || []) {
      const vals = parseFlavorValues(f.value)
      if (vals.length) selected.value[f.name] = vals[0]
    }
  } catch (e: any) {
    toast.show(e.message)
  } finally {
    loading.value = false
  }
}

async function add() {
  if (!dish.value) return
  try {
    await cartAddApi({
      dishId: dish.value.id,
      dishFlavor: flavorText.value || undefined,
    })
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
      <h1>菜品详情</h1>
    </header>
    <div class="page-full">
      <p v-if="loading" class="muted">加载中...</p>
      <template v-else-if="dish">
        <img class="cover" :src="dish.image || '/vite.svg'" :alt="dish.name" />
        <div class="card">
          <h2>{{ dish.name }}</h2>
          <p class="muted">{{ dish.description || '暂无描述' }}</p>
          <p class="price">¥{{ dish.price }}</p>
        </div>
        <div v-for="f in dish.flavors || []" :key="f.id || f.name" class="card">
          <h3>{{ f.name }}</h3>
          <div class="opts">
            <button
              v-for="v in parseFlavorValues(f.value)"
              :key="v"
              :class="{ on: selected[f.name] === v }"
              @click="selected[f.name] = v"
            >
              {{ v }}
            </button>
          </div>
        </div>
        <button class="btn btn-block" @click="add">加入购物车</button>
      </template>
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
  font-size: 14px;
}
.opts {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.opts button {
  border: 1px solid var(--line);
  background: #fff;
  border-radius: 999px;
  padding: 6px 12px;
  cursor: pointer;
}
.opts button.on {
  border-color: var(--brand);
  color: var(--brand);
  background: #fff1ea;
}
</style>
