<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="page-full success">
    <div class="card center">
      <div class="ok">✓</div>
      <h2>下单成功</h2>
      <p class="muted">商家正在准备，可在订单页查看进度</p>
      <button class="btn btn-block" @click="router.replace('/orders')">查看订单</button>
      <button class="btn btn-block btn-ghost" style="margin-top: 10px" @click="router.replace('/')">
        继续点餐
      </button>
    </div>
  </div>
</template>

<style scoped>
.success {
  display: flex;
  align-items: center;
}
.center {
  width: 100%;
  text-align: center;
}
.ok {
  width: 64px;
  height: 64px;
  margin: 8px auto 12px;
  border-radius: 50%;
  background: var(--ok);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 28px;
}
</style>
