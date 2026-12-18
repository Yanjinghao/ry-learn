<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { orderPaymentApi } from '@/api'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const toast = useToast()
const order = ref<any>(null)
const loading = ref(false)

onMounted(() => {
  const raw = sessionStorage.getItem('sku_last_order')
  if (!raw) {
    toast.show('没有待支付订单')
    router.replace('/orders')
    return
  }
  order.value = JSON.parse(raw)
})

async function pay() {
  if (!order.value?.orderNumber) return
  loading.value = true
  try {
    await orderPaymentApi({
      orderNumber: order.value.orderNumber,
      payMethod: 1,
    })
    toast.show('支付成功（本地占位）')
    router.replace('/success')
  } catch (e: any) {
    toast.show(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <header class="topbar">
      <button class="back" @click="router.replace('/orders')">返回</button>
      <h1>收银台</h1>
    </header>
    <div class="page-full">
      <div class="card center">
        <p class="muted">订单号</p>
        <h2>{{ order?.orderNumber || '-' }}</h2>
        <p class="price big">¥{{ Number(order?.orderAmount || 0).toFixed(2) }}</p>
        <p class="muted">本地环境不走真实微信支付，点击即调用 PUT /user/order/payment</p>
        <button class="btn btn-block" :disabled="loading" @click="pay">
          {{ loading ? '支付中...' : '确认支付' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.center {
  text-align: center;
  margin-top: 40px;
}
h2 {
  margin: 8px 0 16px;
  word-break: break-all;
  font-size: 16px;
}
.big {
  font-size: 32px;
  margin: 0 0 16px;
}
</style>
