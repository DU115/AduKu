<template>
  <view class="product-list-page">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input" @click="goSearch">
        <uni-icons type="search" size="16" color="#999"></uni-icons>
        <text class="search-placeholder">{{ keyword || '搜索商品' }}</text>
      </view>
    </view>

    <!-- 筛选排序 -->
    <view class="sort-bar">
      <view class="sort-item" :class="{ active: sortType === 'default' }" @click="changeSort('default')">
        <text>综合</text>
      </view>
      <view class="sort-item" :class="{ active: sortType === 'sales' }" @click="changeSort('sales')">
        <text>销量</text>
      </view>
      <view class="sort-item" :class="{ active: sortType.startsWith('price') }" @click="changePriceSort">
        <text>价格</text>
        <view class="sort-arrows">
          <text class="arrow-up" :class="{ active: sortType === 'price_asc' }">↑</text>
          <text class="arrow-down" :class="{ active: sortType === 'price_desc' }">↓</text>
        </view>
      </view>
    </view>

    <!-- 商品列表 -->
    <view class="product-grid">
      <view class="product-card" v-for="item in productList" :key="item.id" @click="goDetail(item.id)">
        <image :src="item.image" mode="aspectFill" class="product-image" />
        <view class="product-info">
          <view class="product-tags" v-if="item.tag">
            <text class="tag">{{ item.tag }}</text>
          </view>
          <text class="product-name">{{ item.storeName || item.name }}</text>
          <view class="product-bottom">
            <text class="product-price">¥{{ item.price }}</text>
            <text class="product-sales">已售{{ item.sales || 0 }}件</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 空状态 -->
    <view v-if="productList.length === 0 && !loading" class="empty-state">
      <text class="empty-icon">📦</text>
      <text class="empty-text">暂无商品</text>
    </view>

    <!-- 加载更多 -->
    <view v-if="loading" class="loading-more">
      <text>加载中...</text>
    </view>
    <view v-if="noMore && productList.length > 0" class="no-more">
      <text>—— 已经到底了 ——</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getProductList } from '@/api/product'

const categoryId = ref(null)
const keyword = ref('')
const sortType = ref('default')
const productList = ref([])
const loading = ref(false)
const noMore = ref(false)
const pageNum = ref(1)
const pageSize = 10

// 加载商品列表
const loadProducts = async (reset = false) => {
  if (loading.value) return
  if (reset) {
    pageNum.value = 1
    noMore.value = false
    productList.value = []
  }
  if (noMore.value) return

  loading.value = true
  try {
    const res = await getProductList({
      pageNum: pageNum.value,
      pageSize,
      categoryId: categoryId.value,
      keyword: keyword.value,
      sort: sortType.value
    })
    if (res.code === 200) {
      const records = res.data.records || []
      if (reset) {
        productList.value = records
      } else {
        productList.value = [...productList.value, ...records]
      }
      if (records.length < pageSize) {
        noMore.value = true
      }
      pageNum.value++
    }
  } catch (e) {
    console.error('加载商品列表失败', e)
  } finally {
    loading.value = false
  }
}

// 切换排序
const changeSort = (type) => {
  sortType.value = type
  loadProducts(true)
}

// 价格排序切换
const changePriceSort = () => {
  if (sortType.value === 'price_asc') {
    sortType.value = 'price_desc'
  } else {
    sortType.value = 'price_asc'
  }
  loadProducts(true)
}

// 跳转搜索
const goSearch = () => {
  uni.navigateTo({ url: '/pages/search/search' })
}

// 跳转商品详情
const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

// 页面加载参数
onLoad((options) => {
  if (options.categoryId) categoryId.value = options.categoryId
  if (options.keyword) keyword.value = options.keyword
  loadProducts(true)
})

// 下拉刷新
onPullDownRefresh(() => {
  loadProducts(true)
  uni.stopPullDownRefresh()
})

// 触底加载更多
onReachBottom(() => {
  loadProducts()
})
</script>

<style scoped>
.product-list-page {
  background: #f5f5f5;
  min-height: 100vh;
}
.search-bar {
  padding: 16rpx 20rpx;
  background: #fff;
}
.search-input {
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 32rpx;
  padding: 14rpx 24rpx;
}
.search-placeholder {
  font-size: 26rpx;
  color: #999;
  margin-left: 10rpx;
}
.sort-bar {
  display: flex;
  background: #fff;
  padding: 0 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.sort-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20rpx 0;
  font-size: 26rpx;
  color: #666;
}
.sort-item.active {
  color: #ff6b35;
  font-weight: bold;
}
.sort-arrows {
  display: flex;
  flex-direction: column;
  margin-left: 4rpx;
  line-height: 1;
}
.arrow-up, .arrow-down {
  font-size: 18rpx;
  color: #ccc;
  line-height: 16rpx;
}
.arrow-up.active, .arrow-down.active {
  color: #ff6b35;
}
.product-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  padding: 16rpx;
}
.product-card {
  width: calc(50% - 8rpx);
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.product-image {
  width: 100%;
  height: 340rpx;
}
.product-info {
  padding: 16rpx;
}
.product-tags {
  margin-bottom: 8rpx;
}
.tag {
  display: inline-block;
  font-size: 20rpx;
  color: #ff6b35;
  background: rgba(255, 107, 53, 0.1);
  padding: 2rpx 10rpx;
  border-radius: 4rpx;
}
.product-name {
  font-size: 26rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  height: 72rpx;
}
.product-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12rpx;
}
.product-price {
  font-size: 32rpx;
  color: #ff6b35;
  font-weight: bold;
}
.product-sales {
  font-size: 22rpx;
  color: #999;
}
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 200rpx 0;
}
.empty-icon {
  font-size: 100rpx;
}
.empty-text {
  font-size: 28rpx;
  color: #999;
  margin-top: 20rpx;
}
.loading-more, .no-more {
  text-align: center;
  padding: 30rpx 0;
  font-size: 24rpx;
  color: #999;
}
</style>