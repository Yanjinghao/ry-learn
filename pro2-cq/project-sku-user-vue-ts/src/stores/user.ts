import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const TOKEN_KEY = 'sku_user_token'
const PROFILE_KEY = 'sku_user_profile'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const id = ref<number | null>(null)
  const openid = ref('')

  const saved = localStorage.getItem(PROFILE_KEY)
  if (saved) {
    try {
      const p = JSON.parse(saved)
      id.value = p.id ?? null
      openid.value = p.openid || ''
    } catch {
      /* ignore */
    }
  }

  const isLogin = computed(() => !!token.value)

  function setLogin(payload: { id: number; openid: string; token: string }) {
    token.value = payload.token
    id.value = payload.id
    openid.value = payload.openid
    localStorage.setItem(TOKEN_KEY, payload.token)
    localStorage.setItem(
      PROFILE_KEY,
      JSON.stringify({ id: payload.id, openid: payload.openid }),
    )
  }

  function logout() {
    token.value = ''
    id.value = null
    openid.value = ''
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(PROFILE_KEY)
  }

  return { token, id, openid, isLogin, setLogin, logout }
})
