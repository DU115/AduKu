import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref({})
  const roles = ref([])
  const permissions = ref([])

  const isAdmin = computed(() => {
    return roles.value.includes('admin') || roles.value.includes('super_admin')
  })

  function setToken(newToken) {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  function setUserInfo(info) {
    userInfo.value = info || {}
    if (info?.roleCode) {
      roles.value = [info.roleCode]
    }
  }

  function setRoles(list) {
    roles.value = list || []
  }

  function setPermissions(list) {
    permissions.value = list || []
  }

  function hasPermission(code) {
    if (isAdmin.value) return true
    return permissions.value.includes(code)
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    roles.value = []
    permissions.value = []
    localStorage.removeItem('token')
  }

  return {
    token, userInfo, roles, permissions, isAdmin,
    setToken, setUserInfo, setRoles, setPermissions, hasPermission, logout
  }
})
