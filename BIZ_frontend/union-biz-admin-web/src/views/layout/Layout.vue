<template>
  <el-container class="layout-container">
    <!-- 左侧菜单 -->
    <el-aside :width="appStore.sidebarCollapsed ? '64px' : '220px'" class="layout-aside">
      <div class="logo" :class="{ collapsed: appStore.sidebarCollapsed }">
        <span v-if="!appStore.sidebarCollapsed" class="logo-text">聚商盈</span>
        <span v-else class="logo-short">聚</span>
      </div>
      <el-scrollbar class="sidebar-scroll">
        <el-menu
          :default-active="currentRoute"
          :collapse="appStore.sidebarCollapsed"
          :collapse-transition="false"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
        >
          <template v-for="menu in permissionStore.menus" :key="menu.path || menu.title">
            <!-- 无子菜单 -->
            <el-menu-item v-if="!menu.children" :index="menu.path">
              <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
              <span>{{ menu.title }}</span>
            </el-menu-item>
            <!-- 有子菜单 -->
            <el-sub-menu v-else :index="menu.title">
              <template #title>
                <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
                <span>{{ menu.title }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.path"
                :index="child.path"
              >{{ child.title }}</el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧内容 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="layout-header" height="auto">
        <div class="header-top">
          <div class="header-left">
            <el-icon class="collapse-btn" @click="appStore.toggleSidebar">
              <Fold v-if="!appStore.sidebarCollapsed" />
              <Expand v-else />
            </el-icon>
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-if="currentTitle !== '首页'">{{ currentTitle }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-tooltip content="全屏" placement="bottom">
              <el-icon class="header-icon" @click="toggleFullscreen"><FullScreen /></el-icon>
            </el-tooltip>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" icon="UserFilled" />
                <span class="username">{{ userStore.userInfo.nickname || userStore.userInfo.realName || '管理员' }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        <!-- 标签页导航 -->
        <div class="tab-bar">
          <div
            v-for="tab in appStore.tabs"
            :key="tab.path"
            class="tab-item"
            :class="{ active: appStore.activeTab === tab.path }"
            @click="handleTabClick(tab)"
            @contextmenu.prevent="openTabMenu($event, tab)"
          >
            <span>{{ tab.title }}</span>
            <el-icon
              v-if="tab.closable !== false"
              class="tab-close"
              :size="12"
              @click.stop="appStore.removeTab(tab.path)"
            ><Close /></el-icon>
          </div>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <keep-alive>
              <component :is="Component" :key="route.path" />
            </keep-alive>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import { usePermissionStore } from '@/stores/permission'
import {
  Fold, Expand, ArrowDown, Close, FullScreen
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()
const permissionStore = usePermissionStore()

const currentRoute = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '首页')

// 监听路由变化，自动添加标签页
watch(
  () => route.path,
  (path) => {
    if (path === '/login') return
    const title = route.meta.title || '页面'
    appStore.addTab({ path, title, closable: path !== '/dashboard' })
    appStore.activeTab = path
  },
  { immediate: true }
)

function handleTabClick(tab) {
  appStore.activeTab = tab.path
  router.push(tab.path)
}

function openTabMenu(e, tab) {
  // 可扩展右键菜单
}

function toggleFullscreen() {
  if (document.fullscreenElement) {
    document.exitFullscreen()
  } else {
    document.documentElement.requestFullscreen()
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    appStore.resetTabs()
    router.push('/login')
  } else if (command === 'profile') {
    // 跳转个人信息页
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
}
.layout-aside {
  background: #304156;
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  font-weight: 600;
  border-bottom: 1px solid #3d4a5a;
  flex-shrink: 0;
  letter-spacing: 2px;
}
.logo.collapsed {
  font-size: 18px;
}
.sidebar-scroll {
  flex: 1;
  overflow: hidden;
}
.sidebar-scroll :deep(.el-scrollbar__wrap) {
  overflow-x: hidden;
}

/* Header */
.layout-header {
  background: #fff;
  padding: 0;
  display: flex;
  flex-direction: column;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  z-index: 10;
}
.header-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  padding: 0 20px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
  transition: color 0.3s;
}
.collapse-btn:hover {
  color: #409EFF;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.header-icon {
  font-size: 18px;
  color: #606266;
  cursor: pointer;
  padding: 6px;
  border-radius: 4px;
  transition: all 0.3s;
}
.header-icon:hover {
  background: #f5f7fa;
  color: #409EFF;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.username {
  font-size: 14px;
  color: #606266;
}

/* Tab Bar */
.tab-bar {
  display: flex;
  align-items: center;
  height: 36px;
  padding: 0 12px;
  border-top: 1px solid #f2f6fc;
  background: #fafafa;
  overflow-x: auto;
  gap: 4px;
}
.tab-bar::-webkit-scrollbar {
  height: 0;
}
.tab-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 0 12px;
  height: 28px;
  font-size: 12px;
  color: #606266;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
  flex-shrink: 0;
}
.tab-item:hover {
  color: #409EFF;
  border-color: #c6e2ff;
}
.tab-item.active {
  color: #fff;
  background: #409EFF;
  border-color: #409EFF;
}
.tab-close {
  border-radius: 50%;
  transition: all 0.2s;
}
.tab-close:hover {
  background: rgba(0, 0, 0, 0.15);
}
.tab-item.active .tab-close:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* Main */
.layout-main {
  background: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}

/* Transitions */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.25s ease;
}
.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
