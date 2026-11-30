import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import {
  addCartApi,
  clearCartApi,
  fetchCartApi,
  fetchCartCountApi,
  removeCartItemApi,
  updateCartQtyApi,
  type CartItemVO,
} from '@/api/cart'

/** MySQL 购物车：界面字段不变，数据走后端接口 */
export const useCartStore = defineStore('cart', () => {
  const items = ref<CartItemVO[]>([])
  const totalCount = ref(0)
  const totalAmountNum = ref(0)
  const loading = ref(false)

  const totalAmount = computed(() => Number(totalAmountNum.value) || 0)

  function applyCart(data?: {
    items?: CartItemVO[]
    totalCount?: number
    totalAmount?: number
  } | null) {
    items.value = data?.items || []
    totalCount.value = data?.totalCount ?? 0
    totalAmountNum.value = Number(data?.totalAmount ?? 0)
  }

  /** 登录后 / 刷新页面：只拉角标 */
  async function refreshCount() {
    try {
      const { data } = await fetchCartCountApi()
      totalCount.value = data.data ?? 0
    } catch {
      totalCount.value = 0
    }
  }

  /** 进购物车页：拉全量 */
  async function loadCart() {
    loading.value = true
    try {
      const { data } = await fetchCartApi()
      applyCart(data.data)
    } finally {
      loading.value = false
    }
  }

  async function addItem(productId: number, qty: number) {
    const { data } = await addCartApi({ productId, qty })
    applyCart(data.data)
  }

  async function updateQty(productId: number, qty: number) {
    if (qty < 1) {
      await removeItem(productId)
      return
    }
    const { data } = await updateCartQtyApi(productId, qty)
    applyCart(data.data)
  }

  async function removeItem(productId: number) {
    const { data } = await removeCartItemApi(productId)
    applyCart(data.data)
  }

  /** 下单成功：清服务端 + 本地 */
  async function clear() {
    try {
      await clearCartApi()
    } catch {
      // 本地仍清
    }
    items.value = []
    totalCount.value = 0
    totalAmountNum.value = 0
  }

  /** 退出登录：只清本地角标，库里的车保留 */
  function resetLocal() {
    items.value = []
    totalCount.value = 0
    totalAmountNum.value = 0
  }

  function toOrderItems() {
    return items.value.map((it) => ({
      productId: it.productId,
      qty: it.qty,
    }))
  }

  return {
    items,
    totalCount,
    totalAmount,
    loading,
    refreshCount,
    loadCart,
    addItem,
    updateQty,
    removeItem,
    clear,
    resetLocal,
    toOrderItems,
  }
})
