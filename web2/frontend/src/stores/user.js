import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getInfo } from '@/api/auth'
import { setToken, removeToken, getToken } from '@/utils/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 1)
  const userId = computed(() => userInfo.value?.id)

  async function login(username, password) {
    const data = await loginApi({ username, password })
    token.value = data.token
    userInfo.value = data.userInfo
    setToken(data.token)
  }

  async function register(username, password, nickname) {
    await registerApi({ username, password, nickname })
  }

  async function fetchUserInfo() {
    if (!token.value) return
    try {
      userInfo.value = await getInfo()
    } catch {
      logout()
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    removeToken()
    router.push('/login')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    userId,
    login,
    register,
    fetchUserInfo,
    logout
  }
})
