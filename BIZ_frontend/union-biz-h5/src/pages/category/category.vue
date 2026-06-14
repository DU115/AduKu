<template>
  <view class="category-page">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input" @click="goSearch">
        <uni-icons type="search" size="16" color="#999"></uni-icons>
        <text class="search-placeholder">搜索商品</text>
      </view>
    </view>

    <!-- 分类内容区 -->
    <view class="category-content">
      <!-- 左侧一级分类导航 -->
      <scroll-view scroll-y class="left-nav">
        <view
          v-for="(item, index) in categoryList"
          :key="item.id"
          :class="['nav-item', currentIndex === index ? 'active' : '']"
          @click="selectCategory(index)"
        >
          <view class="nav-indicator" v-if="currentIndex === index"></view>
          <text>{{ item.name }}</text>
        </view>
      </scroll-view>

      <!-- 右侧子分类及商品展示区 -->
      <scroll-view scroll-y class="right-content" :scroll-top="rightScrollTop">
        <!-- 二级分类列表 -->
        <view v-if="currentCategory && currentCategory.children && currentCategory.children.length > 0">
          <view class="sub-category" v-for="sub in currentCategory.children" :key="sub.id">
            <view class="sub-header">
              <text class="sub-title">{{ sub.name }}</text>
              <text class="sub-more" @click="goProductList(sub.id)">查看全部 ></text>
            </view>

            <!-- 三级分类网格 -->
            <view class="sub-list" v-if="sub.children && sub.children.length > 0">
              <view
                class="sub-item"
                v-for="child in sub.children"
                :key="child.id"
                @click="goProductList(child.id)"
              >
                <image :src="child.icon || '/static/default-category.png'" mode="aspectFill" class="sub-icon" />
                <text class="sub-name">{{ child.name }}</text>
              </view>
            </view>

            <!-- 无三级分类时显示二级分类本身 -->
            <view class="sub-list" v-else>
              <view class="sub-item" @click="goProductList(sub.id)">
                <image :src="sub.icon || '/static/default-category.png'" mode="aspectFill" class="sub-icon" />
                <text class="sub-name">{{ sub.name }}</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-else class="empty-tip">
          <image src="/static/empty.png" mode="aspectFit" class="empty-icon" />
          <text class="empty-text">暂无分类数据</text>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCategoryList } from '@/api/category'

// 当前选中的分类索引
const currentIndex = ref(0)
// 分类列表
const categoryList = ref([])
// 右侧滚动位置
const rightScrollTop = ref(0)

// 当前选中的分类
const currentCategory = computed(() => categoryList.value[currentIndex.value] || null)

// 选择分类
const selectCategory = (index) => {
  currentIndex.value = index
  rightScrollTop.value = rightScrollTop.value ? 0 : 0.1 // 触发滚动
}

// 跳转搜索页
const goSearch = () => {
  uni.navigateTo({ url: '/pages/search/search' })
}

// 跳转商品列表
const goProductList = (categoryId) => {
  uni.navigateTo({ url: `/pages/product/list?categoryId=${categoryId}` })
}

// 获取分类数据
const fetchCategoryList = async () => {
  try {
    const res = await getCategoryList()
    if (res.code === 200) {
      categoryList.value = res.data || []
    }
  } catch (e) {
    console.error('获取分类数据失败', e)
    uni.showToast({ title: '获取分类数据失败', icon: 'none' })
  }
}

onMounted(() => {
  fetchCategoryList()
})
</script>

<style scoped>
.category-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}

/* 搜索栏 */
.search-bar {
  padding: 16rpx 24rpx;
  background: linear-gradient(135deg, #ff6b35, #ff8c42);
}
.search-input {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 40rpx;
  padding: 16rpx 24rpx;
  gap: 12rpx;
}
.search-placeholder {
  font-size: 26rpx;
  color: #999;
}

/* 分类内容区 */
.category-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* 左侧导航 */
.left-nav {
  width: 200rpx;
  background: #f5f5f5;
  height: 100%;
}
.nav-item {
  position: relative;
  padding: 30rpx 20rpx;
  text-align: center;
  font-size: 26rpx;
  color: #666;
  transition: all 0.3s;
}
.nav-item.active {
  background: #fff;
  color: #ff6b35;
  font-weight: bold;
}
.nav-indicator {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 40rpx;
  background: #ff6b35;
  border-radius: 0 3rpx 3rpx 0;
}

/* 右侧内容 */
.right-content {
  flex: 1;
  background: #fff;
  padding: 20rpx;
  height: 100%;
}

/* 二级分类 */
.sub-category {
  margin-bottom: 40rpx;
}
.sub-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}
.sub-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
}
.sub-more {
  font-size: 24rpx;
  color: #999;
}

/* 三级分类网格 */
.sub-list {
  display: flex;
  flex-wrap: wrap;
}
.sub-item {
  width: 33.33%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30rpx;
}
.sub-icon {
  width: 100rpx;
  height: 100rpx;
  border-radius: 16rpx;
  margin-bottom: 10rpx;
  background: #f5f5f5;
}
.sub-name {
  font-size: 24rpx;
  color: #666;
  text-align: center;
}

/* 空状态 */
.empty-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}
.empty-icon {
  width: 200rpx;
  height: 200rpx;
  margin-bottom: 20rpx;
}
.empty-text {
  font-size: 28rpx;
  color: #999;
}
</style>
