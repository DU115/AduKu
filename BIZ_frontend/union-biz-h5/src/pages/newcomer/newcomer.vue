<template>
  <view class="newcomer-page">
    <view class="page-header">
      <text class="header-title">新人专享</text>
      <text class="header-sub">新用户专属优惠，限时领取</text>
    </view>
    <view class="newcomer-list">
      <view class="newcomer-item" v-for="item in couponList" :key="item.id">
        <view class="item-left">
          <text class="item-symbol">¥</text>
          <text class="item-amount">{{ item.couponPrice || item.discount || 10 }}</text>
        </view>
        <view class="item-right">
          <text class="item-name">{{ item.name || '新人专属优惠券' }}</text>
          <text class="item-condition">满{{ item.useMinPrice || 0 }}可用</text>
          <view class="receive-btn" :class="{ received: item.received }" @click="handleReceive(item)">
            {{ item.received ? '已领取' : '立即领取' }}
          </view>
        </view>
      </view>
      <view v-if="couponList.length === 0" class="empty-state">
        <text class="empty-icon">🎁</text>
        <text class="empty-text">暂无新人优惠</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { getAvailableCoupons, receiveCoupon } from '@/api/marketing'

const couponList = ref([])

const loadCoupons = async () => {
  try {
    const res = await getAvailableCoupons({ pageNum: 1, pageSize: 5 })
    if (res.code === 200) couponList.value = (res.data.records || []).map(i => ({ ...i, received: false }))
  } catch (e) {}
}

const handleReceive = async (item) => {
  if (item.received) return
  const token = uni.getStorageSync('token')
  if (!token) { uni.navigateTo({ url: '/pages/login/login' }); return }
  try {
    await receiveCoupon(item.id)
    item.received = true
    uni.showToast({ title: '领取成功', icon: 'success' })
  } catch (e) {}
}

loadCoupons()
</script>

<style scoped>
.newcomer-page { background: #f5f5f5; min-height: 100vh; }
.page-header { background: linear-gradient(135deg, #eb2f96, #f759ab); padding: 40rpx 30rpx; }
.header-title { font-size: 40rpx; color: #fff; font-weight: bold; display: block; }
.header-sub { font-size: 24rpx; color: rgba(255,255,255,0.8); display: block; margin-top: 8rpx; }
.newcomer-list { padding: 16rpx; }
.newcomer-item { display: flex; background: #fff; border-radius: 16rpx; margin-bottom: 16rpx; overflow: hidden; }
.item-left { width: 200rpx; background: linear-gradient(135deg, #eb2f96, #f759ab); display: flex; align-items: center; justify-content: center; padding: 30rpx; }
.item-symbol { font-size: 24rpx; color: #fff; }
.item-amount { font-size: 56rpx; color: #fff; font-weight: bold; }
.item-right { flex: 1; padding: 20rpx; display: flex; flex-direction: column; justify-content: center; gap: 8rpx; }
.item-name { font-size: 28rpx; color: #333; font-weight: bold; }
.item-condition { font-size: 22rpx; color: #999; }
.receive-btn { background: #eb2f96; color: #fff; text-align: center; padding: 8rpx 24rpx; border-radius: 30rpx; font-size: 24rpx; align-self: flex-start; }
.receive-btn.received { background: #ddd; color: #999; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-icon { font-size: 80rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; display: block; margin-top: 16rpx; }
</style>