<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { addressDefaultApi, cartListApi, orderSubmitApi } from '@/api'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const toast = useToast()

const address = ref<any>(null)
const cart = ref<any[]>([])
const remark = ref('')
const loading = ref(false)

const amount = computed(() =>
  cart.value.reduce((s, x) => s + Number(x.amount || 0) * Number(x.number || 0), 0),
)

async function load() {
  const picked = sessionStorage.getItem('sku_picked_address')
  if (picked) {
    address.value = JSON.parse(picked)
    sessionStorage.removeItem('sku_picked_address')
  } else {
    try {
      const res: any = await addressDefaultApi()
      address.value = res.data || null
    } catch (e: any) {
      toast.show(e.message)
    }
  }
  try {
    const res: any = await cartListApi()
    cart.value = res.data || []
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function submit() {
  if (!address.value?.id) {
    toast.show('请先选择收货地址')
    return
  }
  if (!cart.value.length) {
    toast.show('购物车为空')
    return
  }
  loading.value = true
  try {
    const now = new Date()
    const pad = (n: number) => String(n).padStart(2, '0')
    const estimated =
      `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ` +
      `${pad(now.getHours() + 1)}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`

    const res: any = await orderSubmitApi({
      addressBookId: address.value.id,
      payMethod: 1,
      remark: remark.value,
      estimatedDeliveryTime: estimated,
      deliveryStatus: 1,
      tablewareNumber: 0,
      tablewareStatus: 0,
      packAmount: 0,
      amount: amount.value,
    })
    sessionStorage.setItem('sku_last_order', JSON.stringify(res.data))
    router.replace('/pay')
  } catch (e: any) {
    toast.show(e.message)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div>
    <header class="topbar">
      <button class="back" @click="router.back()">返回</button>
      <h1>确认订单</h1>
    </header>
    <div class="page-full">
      <div class="card addr" @click="router.push('/address?pick=1')">
        <template v-if="address">
          <strong>{{ address.consignee }} {{ address.phone }}</strong>
          <p class="muted">
            {{ address.provinceName }}{{ address.cityName }}{{ address.districtName }}{{ address.detail }}
          </p>
        </template>
        <template v-else>
          <p>选择收货地址</p>
        </template>
      </div>

      <div class="card">
        <div v-for="item in cart" :key="item.id" class="line">
          <span>{{ item.name }} x{{ item.number }}</span>
          <span class="price">¥{{ (item.amount * item.number).toFixed(2) }}</span>
        </div>
        <div v-if="!cart.length" class="muted">购物车为空</div>
      </div>

      <div class="card">
        <div class="field">
          <label>备注</label>
          <input v-model="remark" placeholder="口味、忌口等" />
        </div>
      </div>

      <div class="paybar">
        <div>
          应付 <span class="price">¥{{ amount.toFixed(2) }}</span>
        </div>
        <button class="btn" :disabled="loading" @click="submit">
          {{ loading ? '提交中...' : '提交订单' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.addr {
  cursor: pointer;
}
.line {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid var(--line);
}
.line:last-child {
  border-bottom: 0;
}
.paybar {
  position: sticky;
  bottom: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-radius: 14px;
  padding: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}
</style>
