<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  addressListApi,
  addressSetDefaultApi,
  addressDeleteApi,
} from '@/api'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const route = useRoute()
const toast = useToast()
const list = ref<any[]>([])
const pickMode = ref(route.query.pick === '1')

async function load() {
  try {
    const res: any = await addressListApi()
    list.value = res.data || []
  } catch (e: any) {
    list.value = []
    toast.show(e.message)
  }
}

async function setDefault(id: number) {
  try {
    await addressSetDefaultApi(id)
    toast.show('已设为默认')
    await load()
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function remove(id: number) {
  try {
    await addressDeleteApi(id)
    toast.show('已删除')
    await load()
  } catch (e: any) {
    toast.show(e.message)
  }
}

function pick(item: any) {
  if (!pickMode.value) return
  sessionStorage.setItem('sku_picked_address', JSON.stringify(item))
  router.replace('/checkout')
}

onMounted(load)
</script>

<template>
  <div>
    <header class="topbar">
      <button class="back" @click="router.back()">返回</button>
      <h1>{{ pickMode ? '选择地址' : '收货地址' }}</h1>
    </header>
    <div class="page-full">
      <div v-if="!list.length" class="empty">暂无地址</div>
      <div
        v-for="item in list"
        :key="item.id"
        class="card"
        @click="pick(item)"
      >
        <div class="head">
          <strong>{{ item.consignee }}</strong>
          <span>{{ item.phone }}</span>
          <span v-if="item.isDefault === 1" class="tag">默认</span>
        </div>
        <p class="muted">
          {{ item.provinceName }}{{ item.cityName }}{{ item.districtName }}{{ item.detail }}
        </p>
        <div v-if="!pickMode" class="actions">
          <button class="btn btn-sm btn-ghost" @click.stop="setDefault(item.id)">设默认</button>
          <button
            class="btn btn-sm btn-ghost"
            @click.stop="router.push({ path: '/address/edit', query: { id: item.id } })"
          >
            编辑
          </button>
          <button class="btn btn-sm btn-ghost" @click.stop="remove(item.id)">删除</button>
        </div>
      </div>
      <button class="btn btn-block" @click="router.push('/address/edit')">新增地址</button>
    </div>
  </div>
</template>

<style scoped>
.head {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 6px;
}
.actions {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}
</style>
