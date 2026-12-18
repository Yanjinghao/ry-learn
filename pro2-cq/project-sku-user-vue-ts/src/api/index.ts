import request from '@/utils/request'

/** 登录 */
export const loginApi = (code: string) =>
  request({ url: '/user/user/login', method: 'post', data: { code } })

/** 营业状态 */
export const getShopStatusApi = () =>
  request({ url: '/user/shop/status', method: 'get' })

/** 分类 type: 1菜品 2套餐 */
export const getCategoryListApi = (type?: number) =>
  request({ url: '/user/category/list', method: 'get', params: { type } })

/** 菜品列表（带口味） */
export const getDishListApi = (categoryId: number | string) =>
  request({ url: '/user/dish/list', method: 'get', params: { categoryId } })

/** 套餐列表 */
export const getSetmealListApi = (categoryId: number | string) =>
  request({ url: '/user/setmeal/list', method: 'get', params: { categoryId } })

/** 套餐内菜品 */
export const getSetmealDishApi = (id: number | string) =>
  request({ url: `/user/setmeal/dish/${id}`, method: 'get' })

/** 购物车 */
export const cartAddApi = (data: {
  dishId?: number
  setmealId?: number
  dishFlavor?: string
}) => request({ url: '/user/shoppingCart/add', method: 'post', data })

export const cartListApi = () =>
  request({ url: '/user/shoppingCart/list', method: 'get' })

export const cartSubApi = (data: {
  dishId?: number
  setmealId?: number
  dishFlavor?: string
}) => request({ url: '/user/shoppingCart/sub', method: 'post', data })

export const cartCleanApi = () =>
  request({ url: '/user/shoppingCart/clean', method: 'delete' })

/** 地址簿 */
export const addressListApi = () =>
  request({ url: '/user/addressBook/list', method: 'get' })

export const addressDefaultApi = () =>
  request({ url: '/user/addressBook/default', method: 'get' })

export const addressGetByIdApi = (id: number | string) =>
  request({ url: `/user/addressBook/${id}`, method: 'get' })

export const addressAddApi = (data: Record<string, unknown>) =>
  request({ url: '/user/addressBook', method: 'post', data })

export const addressUpdateApi = (data: Record<string, unknown>) =>
  request({ url: '/user/addressBook', method: 'put', data })

export const addressSetDefaultApi = (id: number | string) =>
  request({ url: '/user/addressBook/default', method: 'put', data: { id } })

export const addressDeleteApi = (id: number | string) =>
  request({ url: '/user/addressBook', method: 'delete', params: { id } })

/** 订单 */
export const orderSubmitApi = (data: Record<string, unknown>) =>
  request({ url: '/user/order/submit', method: 'post', data })

export const orderPaymentApi = (data: { orderNumber: string; payMethod: number }) =>
  request({ url: '/user/order/payment', method: 'put', data })

export const orderHistoryApi = (params: {
  page: number
  pageSize: number
  status?: number | string
}) => request({ url: '/user/order/historyOrders', method: 'get', params })

export const orderDetailApi = (id: number | string) =>
  request({ url: `/user/order/orderDetail/${id}`, method: 'get' })

export const orderCancelApi = (id: number | string, cancelReason?: string) =>
  request({
    url: `/user/order/cancel/${id}`,
    method: 'put',
    data: { cancelReason: cancelReason || '用户取消' },
  })

export const orderRepetitionApi = (id: number | string) =>
  request({ url: `/user/order/repetition/${id}`, method: 'post' })

export const orderReminderApi = (id: number | string) =>
  request({ url: `/user/order/reminder/${id}`, method: 'get' })
