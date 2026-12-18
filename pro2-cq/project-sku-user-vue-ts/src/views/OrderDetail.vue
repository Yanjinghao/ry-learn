<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  orderDetailApi,
  orderCancelApi,
  orderRepetitionApi,
  orderReminderApi,
  orderPaymentApi,
} from '@/api'
import { useToast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const toast = useToast()
const order = ref<any>(null)

const statusText: Record<number, string> = {
  1: '待付款',
  2: '待接单',
  3: '待派送',
  4: '派送中',
  5: '已完成',
  6: '已取消',
}

async function load() {
  try {
    const res: any = await orderDetailApi(route.params.id as string)
    order.value = res.data
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function cancel() {
  try {
    await orderCancelApi(route.params.id as string)
    toast.show('已取消')
    await load()
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function pay() {
  try {
    await orderPaymentApi({ orderNumber: order.value.number, payMethod: 1 })
    toast.show('支付成功')
    await load()
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function again() {
  try {
    await orderRepetitionApi(route.params.id as string)
    toast.show('已加入购物车')
    router.push('/cart')
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function remind() {
  try {
    await orderReminderApi(route.params.id as string)
    toast.show('已催单')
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
      <h1>订单详情</h1>
    </header>
    <div v-if="order" class="page-full">
      <div class="card">
        <span class="tag">{{ statusText[order.status] || order.status }}</span>
        <p class="muted">订单号 {{ order.number }}</p>
        <p class="price">¥{{ order.amount }}</p>
      </div>
      <div class="card">
        <h3>菜品明细</h3>
        <div v-for="d in order.orderDetailList || order.orderDetails || []" :key="d.id" class="line">
          <span>{{ d.name }} x{{ d.number }}</span>
          <span>¥{{ d.amount }}</span>
        </div>
      </div>
      <div class="actions">
        <button v-if="order.status === 1" class="btn" @click="pay">去支付</button>
        <button v-if="order.status === 1 || order.status === 2" class="btn btn-ghost" @click="cancel">
          取消订单
        </button>
        <button v-if="order.status === 2 || order.status === 3 || order.status === 4" class="btn btn-ghost" @click="remind">
          催单
        </button>
        <button v-if="order.status === 5 || order.status === 6" class="btn" @click="again">
          再来一单
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
h3 {
  margin: 0 0 8px;
  font-size: 15px;
}
.line {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid var(--line);
}
.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
