<template>
  <view class="seckill-page">
    <view class="page-header">
      <text class="header-title">限时秒杀</text>
      <text class="header-sub">先到先得，抢完即止</text>
    </view>
    <view class="seckill-list">
      <view class="seckill-item" v-for="item in seckillList" :key="item.id" @click="goDetail(item.id)">
        <image :src="item.image || item.productImage" mode="aspectFill" class="item-image" />
        <view class="item-info">
          <text class="item-name">{{ item.productName || item.name }}</text>
          <view class="price-row">
            <text class="seckill-price">¥{{ item.seckillPrice || item.price }}</text>
            <text class="original-price">¥{{ item.price || item.otPrice }}</text>
          </view>
          <view class="progress-bar">
            <view class="progress-fill" :style="{ width: (item.stock > 0 ? Math.min(90, Math.random() * 80 + 10) : 100) + '%' }"></view>
            <text class="progress-text">已抢{{ item.sales || 0 }}件</text>
          </view>
          <view class="buy-btn" :class="{ disabled: item.stock <= 0 }">
            {{ item.stock > 0 ? '立即抢购' : '已抢光' }}
          </view>
        </view>
      </view>
    </view>
    <view v-if="seckillList.length === 0 && !loading" class="empty-state">
      <text class="empty-text">暂无秒杀活动</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getSeckillList } from '@/api/marketing'

const seckillList = ref([])
const loading = ref(false)
const pageNum = ref(1)

const loadList = async () => {
  if (loading.value) return
  loading.value = true
  try {
    const res = await getSeckillList({ pageNum: pageNum.value, pageSize: 10 })
    if (res.code === 200) {
      const records = res.data.records || []
      seckillList.value = pageNum.value === 1 ? records : [...seckillList.value, ...records]
      if (records.length >= 10) pageNum.value++
    }
  } catch (e) {} finally { loading.value = false }
}

const goDetail = (id) => uni.navigateTo({ url: `/pages/product/detail?id=${id}` })

loadList()
onReachBottom(() => loadList())
</script>

<style scoped>
.seckill-page { background: #f5f5f5; min-height: 100vh; }
.page-header { background: linear-gradient(135deg, #ff4d4f, #ff7a45); padding: 40rpx 30rpx; }
.header-title { font-size: 40rpx; color: #fff; font-weight: bold; display: block; }
.header-sub { font-size: 24rpx; color: rgba(255,255,255,0.8); display: block; margin-top: 8rpx; }
.seckill-list { padding: 16rpx; }
.seckill-item { display: flex; background: #fff; border-radius: 16rpx; padding: 20rpx; margin-bottom: 16rpx; gap: 20rpx; }
.item-image { width: 200rpx; height: 200rpx; border-radius: 12rpx; flex-shrink: 0; }
.item-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.item-name { font-size: 26rpx; color: #333; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.price-row { display: flex; align-items: baseline; gap: 12rpx; }
.seckill-price { font-size: 36rpx; color: #ff4d4f; font-weight: bold; }
.original-price { font-size: 22rpx; color: #999; text-decoration: line-through; }
.progress-bar { height: 32rpx; background: #ffe8e8; border-radius: 16rpx; position: relative; overflow: hidden; }
.progress-fill { height: 100%; background: linear-gradient(90deg, #ff4d4f, #ff7a45); border-radius: 16rpx; }
.progress-text { position: absolute; top: 0; left: 0; right: 0; text-align: center; font-size: 20rpx; color: #fff; line-height: 32rpx; }
.buy-btn { background: #ff4d4f; color: #fff; text-align: center; padding: 12rpx; border-radius: 30rpx; font-size: 24rpx; }
.buy-btn.disabled { background: #ccc; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>