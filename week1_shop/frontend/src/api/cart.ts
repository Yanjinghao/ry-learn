import request from '@/utils/request'
import type { Result } from '@/types/api'

export interface CartItemVO {
  productId: number
  name: string
  price: number
  stock: number
  qty: number
  coverUrl?: string | null
  status?: number
}

export interface CartVO {
  items: CartItemVO[]
  totalCount: number
  totalAmount: number
}

export function fetchCartApi() {
  return request.get<Result<CartVO>>('/api/cart')
}

export function fetchCartCountApi() {
  return request.get<Result<number>>('/api/cart/count')
}

export function addCartApi(body: { productId: number; qty: number }) {
  return request.post<Result<CartVO>>('/api/cart', body)
}

export function updateCartQtyApi(productId: number, qty: number) {
  return request.put<Result<CartVO>>(`/api/cart/${productId}`, { qty })
}

export function removeCartItemApi(productId: number) {
  return request.delete<Result<CartVO>>(`/api/cart/${productId}`)
}

export function clearCartApi() {
  return request.delete<Result<void>>('/api/cart')
}
