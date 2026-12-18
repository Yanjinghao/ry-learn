<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { addressAddApi, addressGetByIdApi, addressUpdateApi } from '@/api'
import { useToast } from '@/composables/useToast'

const route = useRoute()
const router = useRouter()
const toast = useToast()
const id = ref(route.query.id as string | undefined)
const form = reactive({
  consignee: '',
  sex: '1',
  phone: '',
  provinceCode: '11',
  provinceName: '北京市',
  cityCode: '1101',
  cityName: '市辖区',
  districtCode: '110101',
  districtName: '东城区',
  detail: '',
  label: '公司',
})

async function load() {
  if (!id.value) return
  try {
    const res: any = await addressGetByIdApi(id.value)
    Object.assign(form, res.data || {})
  } catch (e: any) {
    toast.show(e.message)
  }
}

async function save() {
  if (!form.consignee || !form.phone || !form.detail) {
    toast.show('请填写收货人、手机号和详细地址')
    return
  }
  try {
    if (id.value) {
      await addressUpdateApi({ ...form, id: Number(id.value) })
    } else {
      await addressAddApi(form)
    }
    toast.show('保存成功')
    router.back()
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
      <h1>{{ id ? '编辑地址' : '新增地址' }}</h1>
    </header>
    <div class="page-full">
      <div class="card">
        <div class="field">
          <label>收货人</label>
          <input v-model="form.consignee" />
        </div>
        <div class="field">
          <label>性别</label>
          <select v-model="form.sex">
            <option value="1">男</option>
            <option value="0">女</option>
          </select>
        </div>
        <div class="field">
          <label>手机号</label>
          <input v-model="form.phone" maxlength="11" />
        </div>
        <div class="field">
          <label>省 / 市 / 区（可先用默认）</label>
          <div class="triple">
            <input v-model="form.provinceName" />
            <input v-model="form.cityName" />
            <input v-model="form.districtName" />
          </div>
        </div>
        <div class="field">
          <label>详细地址</label>
          <textarea v-model="form.detail" rows="3" />
        </div>
        <div class="field">
          <label>标签</label>
          <input v-model="form.label" placeholder="家 / 公司 / 学校" />
        </div>
      </div>
      <button class="btn btn-block" @click="save">保存</button>
    </div>
  </div>
</template>

<style scoped>
.triple {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 6px;
}
</style>
