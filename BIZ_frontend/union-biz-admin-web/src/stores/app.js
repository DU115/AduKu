import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const activeTab = ref('/dashboard')
  const tabs = ref([
    { path: '/dashboard', title: '首页', closable: false }
  ])

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function addTab(tab) {
    if (!tabs.value.find(t => t.path === tab.path)) {
      tabs.value.push(tab)
    }
    activeTab.value = tab.path
  }

  function removeTab(path) {
    const idx = tabs.value.findIndex(t => t.path === path)
    if (idx === -1) return
    tabs.value.splice(idx, 1)
    if (activeTab.value === path) {
      activeTab.value = tabs.value[Math.min(idx, tabs.value.length - 1)]?.path || '/dashboard'
    }
  }

  function resetTabs() {
    tabs.value = [{ path: '/dashboard', title: '首页', closable: false }]
    activeTab.value = '/dashboard'
  }

  return {
    sidebarCollapsed,
    activeTab,
    tabs,
    toggleSidebar,
    addTab,
    removeTab,
    resetTabs
  }
})
