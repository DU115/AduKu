<template>
  <view class="index-page">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input" @click="goSearch">
        <uni-icons type="search" size="16" color="#999"></uni-icons>
        <text class="search-placeholder">搜索商品</text>
      </view>
    </view>

    <!-- 轮播图 -->
    <swiper class="banner" indicator-dots autoplay circular :interval="3000">
      <swiper-item v-for="(item, index) in banners" :key="index">
        <image :src="item" mode="aspectFill" class="banner-image" />
      </swiper-item>
    </swiper>

    <!-- 快捷功能入口 -->
    <view class="quick-nav">
      <view class="nav-item" v-for="(item, index) in navList" :key="index" @click="goPage(item.path)">
        <view class="nav-icon" :style="{ background: item.color }">{{ item.icon }}</view>
        <text class="nav-text">{{ item.title }}</text>
      </view>
    </view>

    <!-- 热门推荐 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">热门推荐</text>
      </view>
      <view class="product-list">
        <view class="product-card" v-for="item in productList" :key="item.id" @click="goDetail(item.id)">
          <image :src="item.image" mode="aspectFill" class="product-image" />
          <view class="product-info">
            <text class="product-name">{{ item.storeName || item.name }}</text>
            <view class="product-bottom">
              <text class="product-price">¥{{ item.price }}</text>
              <text class="product-sales">已售{{ item.sales || 0 }}件</text>
            </view>
          </view>
        </view>
        <view v-if="productList.length === 0 && !loading" class="empty-tip">
          <text>暂无商品数据</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getProductList } from '@/api/product'

const banners = ref([
  '/static/images/banner1.png',
  '/static/images/banner2.png',
])

const navList = ref([
  { icon: '秒', title: '秒杀活动', path: '/pages/seckill/seckill', color: '#ff4d4f' },
  { icon: '砍', title: '砍价活动', path: '/pages/bargain/bargain', color: '#ff6b35' },
  { icon: '拼', title: '拼团活动', path: '/pages/combination/combination', color: '#52c41a' },
  { icon: '券', title: '领优惠券', path: '/pages/coupon/coupon', color: '#faad14' },
  { icon: '签', title: '每日签到', path: '/pages/sign/sign', color: '#1890ff' },
  { icon: '新', title: '新人专享', path: '/pages/newcomer/newcomer', color: '#eb2f96' },
  { icon: '文', title: '行业资讯', path: '/pages/article/article', color: '#722ed1' },
  { icon: '更', title: '更多功能', path: '', color: '#999' },
])

const productList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const hasMore = ref(true)

// 加载首页商品
const loadProducts = async (isRefresh = false) => {
  if (loading.value) return
  loading.value = true
  try {
    if (isRefresh) {
      pageNum.value = 1
      hasMore.value = true
    }
    const res = await getProductList({ pageNum: pageNum.value, pageSize: 10, sort: 'sales' })
    if (res.code === 200) {
      const records = res.data.records || []
      if (isRefresh) {
        productList.value = records
      } else {
        productList.value = [...productList.value, ...records]
      }
      // 判断是否还有更多
      if (records.length < 10 || productList.value.length >= (res.data.total || 0)) {
        hasMore.value = false
      } else {
        pageNum.value++
      }
    }
  } catch (e) {
    console.error('加载首页商品失败', e)
  } finally {
    loading.value = false
  }
}

// 下拉刷新
onPullDownRefresh(() => {
  loadProducts(true).finally(() => {
    uni.stopPullDownRefresh()
  })
})

// 触底加载更多
onReachBottom(() => {
  if (hasMore.value && !loading.value) {
    loadProducts(false)
  }
})

const goSearch = () => {
  uni.navigateTo({ url: '/pages/search/search' })
}

const goPage = (path) => {
  if (path) {
    uni.navigateTo({ url: path })
  }
}

const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

onShow(() => {
  loadProducts(true)
})
</script>

<style scoped>
.index-page {
  background: #f5f5f5;
  min-height: 100vh;
}
.search-bar {
  padding: 20rpx;
  background: #ff6b35;
}
.search-input {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 40rpx;
  padding: 16rpx 24rpx;
}
.search-placeholder {
  font-size: 26rpx;
  color: #ccc;
  margin-left: 10rpx;
}
.banner {
  height: 360rpx;
}
.banner-image {
  width: 100%;
  height: 360rpx;
}
.quick-nav {
  display: flex;
  flex-wrap: wrap;
  padding: 30rpx 20rpx;
  background: #fff;
  margin-bottom: 20rpx;
}
.nav-item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20rpx;
}
.nav-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  margin-bottom: 10rpx;
}
.nav-text {
  font-size: 24rpx;
  color: #333;
}
.section {
  background: #fff;
  padding: 20rpx;
}
.section-header {
  margin-bottom: 20rpx;
}
.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}
.product-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}
.product-card {
  width: calc(50% - 10rpx);
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.08);
}
.product-image {
  width: 100%;
  height: 340rpx;
}
.product-info {
  padding: 16rpx;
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
.empty-tip {
  width: 100%;
  text-align: center;
  padding: 60rpx 0;
  color: #999;
  font-size: 28rpx;
}
</style>