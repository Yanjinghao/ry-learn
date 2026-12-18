<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  getCategoryListApi,
  getDishListApi,
  getSetmealListApi,
  getShopStatusApi,
  cartAddApi,
} from '@/api'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const toast = useToast()

const shopStatus = ref<number | null>(null)
const tab = ref<'dish' | 'setmeal'>('dish')
const categories = ref<any[]>([])
const activeCategoryId = ref<number | string>('')
const items = ref<any[]>([])
const loading = ref(false)

async function loadShop() {
  try {
    const res: any = await getShopStatusApi()
    shopStatus.value = res.data
  } catch {
    shopStatus.value = null
  }
}

async function loadCategories() {
  const type = tab.value === 'dish' ? 1 : 2
  try {
    const res: any = await getCategoryListApi(type)
    categories.value = res.data || []
    activeCategoryId.value = categories.value[0]?.id || ''
  } catch (e: any) {
    categories.value = []
    toast.show(e.message)
  }
}

async function loadItems() {
  if (!activeCategoryId.value) {
    items.value = []
    return
  }
  loading.value = true
  try {
    const res: any =
      tab.value === 'dish'
        ? await getDishListApi(activeCategoryId.value)
        : await getSetmealListApi(activeCategoryId.value)
    items.value = res.data || []
  } catch (e: any) {
    items.value = []
    toast.show(e.message)
  } finally {
    loading.value = false
  }
}

async function switchTab(next: 'dish' | 'setmeal') {
  tab.value = next
  await loadCategories()
  await loadItems()
}

async function quickAdd(item: any) {
  try {
    if (tab.value === 'dish') {
      // 有口味时进详情选；无口味直接加购
      if (item.flavors && item.flavors.length) {
        // 必须带上缓存和 categoryId，详情页才找得到菜、才会发 list 请求
        openDetail(item)
        return
      }
      await cartAddApi({ dishId: item.id })
      toast.show('已加入购物车')
    } else {
      await cartAddApi({ setmealId: item.id })
      toast.show('已加入购物车')
    }
  } catch (e: any) {
    toast.show(e.message)
  }
}

function openDetail(item: any) {
  if (tab.value === 'dish') {
    sessionStorage.setItem('sku_dish_' + item.id, JSON.stringify(item))
    router.push({ path: `/dish/${item.id}`, query: { categoryId: String(activeCategoryId.value) } })
  } else {
    sessionStorage.setItem('sku_setmeal_' + item.id, JSON.stringify(item))
    router.push({ path: `/setmeal/${item.id}`, query: { categoryId: String(activeCategoryId.value) } })
  }
}

watch(activeCategoryId, () => {
  loadItems()
})

onMounted(async () => {
  await loadShop()
  await loadCategories()
  await loadItems()
})
</script>

<template>
  <div>
    <header class="topbar">
      <h1>外卖</h1>
      <span class="status" :class="{ off: shopStatus === 0 }">
        {{ shopStatus === 1 ? '营业中' : shopStatus === 0 ? '打烊中' : '状态未知' }}
      </span>
    </header>

    <div class="page home">
      <div class="seg">
        <button :class="{ on: tab === 'dish' }" @click="switchTab('dish')">菜品</button>
        <button :class="{ on: tab === 'setmeal' }" @click="switchTab('setmeal')">套餐</button>
      </div>

      <div class="menu">
        <aside class="cats">
          <button
            v-for="c in categories"
            :key="c.id"
            :class="{ on: activeCategoryId === c.id }"
            @click="activeCategoryId = c.id"
          >
            {{ c.name }}
          </button>
          <p v-if="!categories.length" class="muted empty-side">暂无分类</p>
        </aside>

        <section class="list">
          <p v-if="loading" class="muted">加载中...</p>
          <div v-else-if="!items.length" class="empty">暂无起售商品</div>
          <article
            v-for="item in items"
            :key="item.id"
            class="item card"
            @click="openDetail(item)"
          >
            <img :src="item.image || '/vite.svg'" :alt="item.name" />
            <div class="meta">
              <h3>{{ item.name }}</h3>
              <p class="muted">{{ item.description || '暂无描述' }}</p>
              <div class="row">
                <span class="price">¥{{ item.price }}</span>
                <button class="btn btn-sm" @click.stop="quickAdd(item)">+</button>
              </div>
            </div>
          </article>
        </section>
      </div>
    </div>
  </div>
</template>

<style scoped>
.topbar {
  justify-content: space-between;
}
.status {
  font-size: 12px;
  background: rgba(255, 255, 255, 0.22);
  padding: 4px 10px;
  border-radius: 999px;
}
.status.off {
  background: rgba(0, 0, 0, 0.25);
}
.seg {
  display: grid;
  grid-template-columns: 1fr 1fr;
  background: #fff;
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 10px;
}
.seg button {
  border: 0;
  background: transparent;
  padding: 8px;
  border-radius: 10px;
  cursor: pointer;
  color: var(--muted);
}
.seg button.on {
  background: #fff1ea;
  color: var(--brand);
  font-weight: 700;
}
.menu {
  display: grid;
  grid-template-columns: 88px 1fr;
  gap: 8px;
  min-height: 60vh;
}
.cats {
  background: #efeae6;
  border-radius: 12px;
  overflow: hidden;
  align-self: start;
}
.cats button {
  display: block;
  width: 100%;
  border: 0;
  background: transparent;
  padding: 14px 8px;
  text-align: center;
  font-size: 13px;
  color: #555;
  cursor: pointer;
}
.cats button.on {
  background: #fff;
  color: var(--brand);
  font-weight: 700;
}
.empty-side {
  padding: 16px 8px;
  text-align: center;
}
.item {
  display: grid;
  grid-template-columns: 78px 1fr;
  gap: 10px;
  margin-bottom: 8px;
  cursor: pointer;
}
.item img {
  width: 78px;
  height: 78px;
  object-fit: cover;
  border-radius: 10px;
  background: #f0f0f0;
}
.meta h3 {
  margin: 0 0 4px;
  font-size: 15px;
}
.meta .muted {
  margin: 0 0 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 34px;
}
.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
