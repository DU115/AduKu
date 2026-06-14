<template>
  <view class="bargain-page">
    <view class="page-header">
      <text class="header-title">砍价活动</text>
      <text class="header-sub">邀请好友砍价，低价拿好货</text>
    </view>
    <view class="bargain-list">
      <view class="bargain-item" v-for="item in bargainList" :key="item.id" @click="goDetail(item)">
        <image :src="item.image || item.productImage" mode="aspectFill" class="item-image" />
        <view class="item-info">
          <text class="item-name">{{ item.productName || item.name }}</text>
          <view class="price-row">
            <text class="current-price">¥{{ item.bargainPrice || item.price }}</text>
            <text class="original-price">¥{{ item.price || item.otPrice }}</text>
          </view>
          <view class="progress-bar">
            <view class="progress-fill" :style="{ width: Math.min(100, ((item.price - (item.bargainPrice || 0)) / item.price) * 100) + '%' }"></view>
          </view>
          <text class="bargain-tip">还差¥{{ item.bargainPrice || item.price }}，快去邀请好友</text>
          <view class="buy-btn">参与砍价</view>
        </view>
      </view>
    </view>
    <view v-if="bargainList.length === 0 && !loading" class="empty-state">
      <text class="empty-text">暂无砍价活动</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getBargainList } from '@/api/marketing'

const bargainList = ref([])
const loading = ref(false)
const pageNum = ref(1)

const loadList = async () => {
  if (loading.value) return
  loading.value = true
  try {
    const res = await getBargainList({ pageNum: pageNum.value, pageSize: 10 })
    if (res.code === 200) {
      const records = res.data.records || []
      bargainList.value = pageNum.value === 1 ? records : [...bargainList.value, ...records]
      if (records.length >= 10) pageNum.value++
    }
  } catch (e) {} finally { loading.value = false }
}

const goDetail = (item) => uni.navigateTo({ url: `/pages/product/detail?id=${item.productId || item.id}` })

loadList()
onReachBottom(() => loadList())
</script>

<style scoped>
.bargain-page { background: #f5f5f5; min-height: 100vh; }
.page-header { background: linear-gradient(135deg, #ff6b35, #ff9500); padding: 40rpx 30rpx; }
.header-title { font-size: 40rpx; color: #fff; font-weight: bold; display: block; }
.header-sub { font-size: 24rpx; color: rgba(255,255,255,0.8); display: block; margin-top: 8rpx; }
.bargain-list { padding: 16rpx; }
.bargain-item { display: flex; background: #fff; border-radius: 16rpx; padding: 20rpx; margin-bottom: 16rpx; gap: 20rpx; }
.item-image { width: 200rpx; height: 200rpx; border-radius: 12rpx; flex-shrink: 0; }
.item-info { flex: 1; display: flex; flex-direction: column; gap: 8rpx; }
.item-name { font-size: 26rpx; color: #333; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.price-row { display: flex; align-items: baseline; gap: 12rpx; }
.current-price { font-size: 32rpx; color: #ff6b35; font-weight: bold; }
.original-price { font-size: 22rpx; color: #999; text-decoration: line-through; }
.progress-bar { height: 12rpx; background: #f0f0f0; border-radius: 6rpx; overflow: hidden; }
.progress-fill { height: 100%; background: linear-gradient(90deg, #ff6b35, #ff9500); border-radius: 6rpx; }
.bargain-tip { font-size: 22rpx; color: #ff6b35; }
.buy-btn { background: #ff6b35; color: #fff; text-align: center; padding: 10rpx; border-radius: 30rpx; font-size: 24rpx; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>