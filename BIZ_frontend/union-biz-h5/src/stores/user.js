import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(uni.getStorageSync('token') || '')
  const userInfo = ref(
    (() => {
      try {
        const raw = uni.getStorageSync('userInfo')
        return raw ? JSON.parse(raw) : null
      } catch {
        return null
      }
    })()
  )

  const isLogin = computed(() => !!token.value)

  function setToken(val) {
    token.value = val
    if (val) {
      uni.setStorageSync('token', val)
    } else {
      uni.removeStorageSync('token')
    }
  }

  function setUserInfo(info) {
    userInfo.value = info
    if (info) {
      uni.setStorageSync('userInfo', JSON.stringify(info))
    } else {
      uni.removeStorageSync('userInfo')
    }
  }

  async function login(tokenVal, info) {
    setToken(tokenVal)
    setUserInfo(info)
  }

  async function fetchUserInfo() {
    try {
      const res = await getUserInfo()
      setUserInfo(res.data)
      return res.data
    } catch {
      return null
    }
  }

  function logout() {
    setToken('')
    setUserInfo(null)
  }

  return {
    token,
    userInfo,
    isLogin,
    setToken,
    setUserInfo,
    login,
    fetchUserInfo,
    logout
  }
})
