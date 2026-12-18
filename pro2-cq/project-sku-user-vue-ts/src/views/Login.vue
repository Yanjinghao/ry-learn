<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { loginApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { useToast } from '@/composables/useToast'

const code = ref('dev-user-001')
const loading = ref(false)
const user = useUserStore()
const router = useRouter()
const route = useRoute()
const toast = useToast()

async function submit() {
  if (!code.value.trim()) {
    toast.show('请输入 code')
    return
  }
  loading.value = true
  try {
    const res: any = await loginApi(code.value.trim())
    user.setLogin(res.data)
    toast.show('登录成功')
    const redirect = (route.query.redirect as string) || '/'
    router.replace(redirect)
  } catch (e: any) {
    toast.show(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page-full login">
    <div class="hero">
      <div class="brand">外卖</div>
      <p>H5 用户端 · 模拟小程序本地登录</p>
    </div>
    <div class="card">
      <div class="field">
        <label>登录 code（本地模式会当作 openid）</label>
        <input v-model="code" placeholder="例如 dev-user-001" />
      </div>
      <button class="btn btn-block" :disabled="loading" @click="submit">
        {{ loading ? '登录中...' : '进入点餐' }}
      </button>
      <p class="muted tip">对应接口：POST /user/user/login，请求头后续使用 authentication</p>
    </div>
  </div>
</template>

<style scoped>
.login {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 16px;
  background:
    radial-gradient(circle at 20% 10%, #ffd7c2 0%, transparent 40%),
    linear-gradient(180deg, #fff7f2 0%, var(--bg) 55%);
  min-height: 100vh;
}
.hero {
  padding: 12px 8px 0;
}
.brand {
  font-size: 42px;
  font-weight: 800;
  letter-spacing: 2px;
  color: var(--brand-dark);
}
.hero p {
  margin: 6px 0 0;
  color: var(--muted);
}
.tip {
  margin: 12px 0 0;
}
</style>
