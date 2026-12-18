<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { orderHistoryApi } from '@/api'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const toast = useToast()

const tabs = [
  { label: '全部', value: '' },
  { label: '待付款', value: 1 },
  { label: '待接单', value: 2 },
  { label: '待派送', value: 3 },
  { label: '派送中', value: 4 },
  { label: '已完成', value: 5 },
  { label: '已取消', value: 6 },
]

const status = ref<number | string>('')
const list = ref<any[]>([])
const loading = ref(false)

const statusText: Record<number, string> = {
  1: '待付款',
  2: '待接单',
  3: '待派送',
  4: '派送中',
  5: '已完成',
  6: '已取消',
}

async function load() {
  loading.value = true
  try {
    const res: any = await orderHistoryApi({
      page: 1,
      pageSize: 50,
      status: status.value === '' ? undefined : status.value,
    })
    // PageResult: { total, records } 或直接数组，兼容两种
    const data = res.data
    list.value = data?.records || data?.list || (Array.isArray(data) ? data : [])
  } catch (e: any) {
    list.value = []
    toast.show(e.message)
  } finally {
    loading.value = false
  }
}

function switchTab(v: number | string) {
  status.value = v
  load()
}

onMounted(load)
</script>

<template>
  <div>
    <header class="topbar"><h1>我的订单</h1></header>
    <div class="tabs">
      <button
        v-for="t in tabs"
        :key="String(t.value)"
        :class="{ on: status === t.value }"
        @click="switchTab(t.value)"
      >
        {{ t.label }}
      </button>
    </div>
    <div class="page">
      <p v-if="loading" class="muted">加载中...</p>
      <div v-else-if="!list.length" class="empty">暂无订单</div>
      <div
        v-for="item in list"
        :key="item.id"
        class="card"
        @click="router.push(`/order/${item.id}`)"
      >
        <div class="head">
          <span class="muted">{{ item.orderTime || item.checkoutTime || '' }}</span>
          <span class="tag">{{ statusText[item.status] || item.status }}</span>
        </div>
        <p>{{ item.orderDishes || item.number || '查看详情' }}</p>
        <div class="foot">
          <span class="price">¥{{ item.amount }}</span>
          <span class="muted">{{ item.number }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.tabs {
  display: flex;
  gap: 6px;
  overflow-x: auto;
  padding: 8px 12px;
  background: #fff;
  border-bottom: 1px solid var(--line);
}
.tabs button {
  flex: 0 0 auto;
  border: 0;
  background: #f3f0ed;
  border-radius: 999px;
  padding: 6px 12px;
  color: #666;
  cursor: pointer;
}
.tabs button.on {
  background: #fff1ea;
  color: var(--brand);
  font-weight: 700;
}
.head,
.foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.head {
  margin-bottom: 8px;
}
.foot {
  margin-top: 8px;
}
</style>
