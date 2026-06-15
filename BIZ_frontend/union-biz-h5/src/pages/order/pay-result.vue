<template>
  <view class="result-page">
    <view class="result-section">
      <text class="result-icon">{{ isSuccess ? '✅' : '❌' }}</text>
      <text class="result-text">{{ isSuccess ? '支付成功' : '支付失败' }}</text>
      <text class="result-desc">{{ isSuccess ? '感谢您的购买，我们会尽快为您发货' : '支付遇到问题，请重新尝试' }}</text>
    </view>

    <view class="action-section">
      <view v-if="isSuccess" class="action-btn primary" @click="viewOrder">查看订单</view>
      <view v-else class="action-btn primary" @click="retryPay">重新支付</view>
      <view v-if="isSuccess" class="action-btn" @click="goCart">继续购物</view>
      <view class="action-btn" @click="goHome">返回首页</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'

const isSuccess = ref(true)
const orderId = ref(null)

const viewOrder = () => {
  uni.redirectTo({ url: `/pages/order/detail?id=${orderId.value}` })
}

const retryPay = () => {
  uni.navigateBack()
}

const goCart = () => {
  uni.switchTab({ url: '/pages/cart/cart' })
}

const goHome = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

onLoad((options) => {
  isSuccess.value = options.status === 'success'
  orderId.value = options.orderId
})
</script>

<style scoped>
.result-page { background: #f5f5f5; min-height: 100vh; padding: 60rpx 30rpx; }
.result-section { background: #fff; border-radius: 16rpx; padding: 60rpx 30rpx; text-align: center; margin-bottom: 60rpx; }
.result-icon { font-size: 100rpx; display: block; margin-bottom: 20rpx; }
.result-text { font-size: 36rpx; font-weight: bold; color: #333; display: block; margin-bottom: 16rpx; }
.result-desc { font-size: 26rpx; color: #999; display: block; }
.action-section { display: flex; flex-direction: column; gap: 20rpx; }
.action-btn { text-align: center; padding: 28rpx; border-radius: 44rpx; font-size: 28rpx; border: 1rpx solid #ddd; color: #666; background: #fff; }
.action-btn.primary { background: #ff6b35; color: #fff; border-color: #ff6b35; }
</style>