<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const user = useUserStore()
const toast = useToast()

function logout() {
  user.logout()
  toast.show('已退出')
  router.replace('/login')
}
</script>

<template>
  <div>
    <header class="topbar"><h1>我的</h1></header>
    <div class="page">
      <div class="card profile">
        <div class="avatar">外</div>
        <div>
          <strong>用户 {{ user.id || '-' }}</strong>
          <p class="muted">openid: {{ user.openid || '-' }}</p>
        </div>
      </div>
      <div class="card menu">
        <button @click="router.push('/address')">收货地址</button>
        <button @click="router.push('/orders')">历史订单</button>
        <button @click="router.push('/cart')">购物车</button>
      </div>
      <button class="btn btn-block btn-ghost" @click="logout">退出登录</button>
      <p class="muted tip">
        本 H5 对应小程序用户端能力。未完成的后端接口会提示 404，可按 plans/day-10 起继续补齐。
      </p>
    </div>
  </div>
</template>

<style scoped>
.profile {
  display: flex;
  gap: 12px;
  align-items: center;
}
.avatar {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: var(--brand);
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
}
.menu button {
  display: block;
  width: 100%;
  text-align: left;
  border: 0;
  background: transparent;
  padding: 14px 0;
  border-bottom: 1px solid var(--line);
  cursor: pointer;
}
.menu button:last-child {
  border-bottom: 0;
}
.tip {
  margin-top: 16px;
}
</style>
