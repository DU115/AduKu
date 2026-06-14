<template>
  <view class="coupon-page">
    <view class="page-header">
      <text class="header-title">优惠券中心</text>
    </view>
    <!-- Tab切换 -->
    <view class="tab-bar">
      <view class="tab-item" :class="{ active: tabType === 'available' }" @click="tabType = 'available'">可领取</view>
      <view class="tab-item" :class="{ active: tabType === 'mine' }" @click="switchMine">我的优惠券</view>
    </view>

    <!-- 可领取列表 -->
    <view v-if="tabType === 'available'" class="coupon-list">
      <view class="coupon-card" v-for="item in couponList" :key="item.id">
        <view class="coupon-left">
          <text class="coupon-symbol">¥</text>
          <text class="coupon-amount">{{ item.couponPrice || item.discount || 0 }}</text>
        </view>
        <view class="coupon-right">
          <text class="coupon-name">{{ item.name || item.title }}</text>
          <text class="coupon-condition">满{{ item.useMinPrice || 0 }}可用</text>
          <view class="receive-btn" :class="{ received: item.received }" @click="handleReceive(item)">
            {{ item.received ? '已领取' : '立即领取' }}
          </view>
        </view>
      </view>
    </view>

    <!-- 我的优惠券 -->
    <view v-if="tabType === 'mine'" class="coupon-list">
      <view class="mine-tabs">
        <view class="mine-tab" :class="{ active: mineStatus === 0 }" @click="mineStatus = 0; loadMy()">未使用</view>
        <view class="mine-tab" :class="{ active: mineStatus === 1 }" @click="mineStatus = 1; loadMy()">已使用</view>
        <view class="mine-tab" :class="{ active: mineStatus === 2 }" @click="mineStatus = 2; loadMy()">已过期</view>
      </view>
      <view class="coupon-card used" v-for="item in myCouponList" :key="item.id">
        <view class="coupon-left">
          <text class="coupon-symbol">¥</text>
          <text class="coupon-amount">{{ item.couponPrice || 0 }}</text>
        </view>
        <view class="coupon-right">
          <text class="coupon-name">{{ item.couponName || item.name }}</text>
          <text class="coupon-condition">满{{ item.useMinPrice || 0 }}可用</text>
          <text class="coupon-expire">有效期至{{ item.endTime || '长期' }}</text>
        </view>
      </view>
      <view v-if="myCouponList.length === 0" class="empty-state"><text class="empty-text">暂无优惠券</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { getAvailableCoupons, receiveCoupon, getMyCoupons } from '@/api/marketing'

const tabType = ref('available')
const couponList = ref([])
const myCouponList = ref([])
const pageNum = ref(1)
const mineStatus = ref(0)

const loadAvailable = async () => {
  try {
    const res = await getAvailableCoupons({ pageNum: 1, pageSize: 20 })
    if (res.code === 200) couponList.value = res.data.records || []
  } catch (e) {}
}

const loadMy = async () => {
  try {
    const res = await getMyCoupons({ pageNum: 1, pageSize: 20, status: mineStatus.value })
    if (res.code === 200) myCouponList.value = res.data.records || []
  } catch (e) {}
}

const switchMine = () => {
  const token = uni.getStorageSync('token')
  if (!token) { uni.navigateTo({ url: '/pages/login/login' }); return }
  tabType.value = 'mine'
  loadMy()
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

loadAvailable()
</script>

<style scoped>
.coupon-page { background: #f5f5f5; min-height: 100vh; }
.page-header { background: linear-gradient(135deg, #faad14, #ffc53d); padding: 40rpx 30rpx; }
.header-title { font-size: 40rpx; color: #fff; font-weight: bold; }
.tab-bar { display: flex; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.tab-item { flex: 1; text-align: center; padding: 24rpx 0; font-size: 28rpx; color: #666; }
.tab-item.active { color: #faad14; font-weight: bold; border-bottom: 4rpx solid #faad14; }
.mine-tabs { display: flex; padding: 16rpx 20rpx; gap: 16rpx; }
.mine-tab { padding: 10rpx 24rpx; background: #fff; border-radius: 30rpx; font-size: 24rpx; color: #666; }
.mine-tab.active { background: #faad14; color: #fff; }
.coupon-list { padding: 16rpx; }
.coupon-card { display: flex; background: #fff; border-radius: 16rpx; margin-bottom: 16rpx; overflow: hidden; }
.coupon-card.used { opacity: 0.7; }
.coupon-left { width: 200rpx; background: linear-gradient(135deg, #faad14, #ffc53d); display: flex; align-items: center; justify-content: center; padding: 30rpx; }
.coupon-symbol { font-size: 24rpx; color: #fff; }
.coupon-amount { font-size: 56rpx; color: #fff; font-weight: bold; }
.coupon-right { flex: 1; padding: 20rpx; display: flex; flex-direction: column; justify-content: center; gap: 8rpx; }
.coupon-name { font-size: 28rpx; color: #333; font-weight: bold; }
.coupon-condition { font-size: 22rpx; color: #999; }
.coupon-expire { font-size: 20rpx; color: #ccc; }
.receive-btn { background: #faad14; color: #fff; text-align: center; padding: 8rpx 24rpx; border-radius: 30rpx; font-size: 24rpx; align-self: flex-start; }
.receive-btn.received { background: #ddd; color: #999; }
.empty-state { text-align: center; padding: 100rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>