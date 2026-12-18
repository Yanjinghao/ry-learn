import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/login', name: 'login', component: () => import('@/views/Login.vue'), meta: { public: true } },
    {
      path: '/',
      component: () => import('@/layouts/TabLayout.vue'),
      children: [
        { path: '', name: 'home', component: () => import('@/views/Home.vue') },
        { path: 'cart', name: 'cart', component: () => import('@/views/Cart.vue') },
        { path: 'orders', name: 'orders', component: () => import('@/views/Orders.vue') },
        { path: 'mine', name: 'mine', component: () => import('@/views/Mine.vue') },
      ],
    },
    { path: '/dish/:id', name: 'dish', component: () => import('@/views/DishDetail.vue') },
    { path: '/setmeal/:id', name: 'setmeal', component: () => import('@/views/SetmealDetail.vue') },
    { path: '/address', name: 'address', component: () => import('@/views/AddressList.vue') },
    { path: '/address/edit', name: 'addressEdit', component: () => import('@/views/AddressEdit.vue') },
    { path: '/checkout', name: 'checkout', component: () => import('@/views/Checkout.vue') },
    { path: '/pay', name: 'pay', component: () => import('@/views/Pay.vue') },
    { path: '/success', name: 'success', component: () => import('@/views/Success.vue') },
    { path: '/order/:id', name: 'orderDetail', component: () => import('@/views/OrderDetail.vue') },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  const user = useUserStore()
  if (!to.meta.public && !user.isLogin) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
