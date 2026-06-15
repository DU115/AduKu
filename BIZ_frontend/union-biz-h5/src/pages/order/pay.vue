<template>
  <view class="pay-page">
    <view class="pay-amount">
      <text class="pay-label">支付金额</text>
      <text class="pay-price">¥{{ totalPrice }}</text>
    </view>

    <view class="pay-methods">
      <view class="method-item" :class="{ active: payType === 'balance' }" @click="payType = 'balance'">
        <view class="method-left">
          <text class="method-icon">💰</text>
          <text class="method-name">余额支付</text>
        </view>
        <view class="method-check" :class="{ checked: payType === 'balance' }"></view>
      </view>
      <view class="method-item" :class="{ active: payType === 'wechat' }" @click="payType = 'wechat'">
        <view class="method-left">
          <text class="method-icon">💚</text>
          <text class="method-name">微信支付</text>
        </view>
        <view class="method-check" :class="{ checked: payType === 'wechat' }"></view>
      </view>
      <view class="method-item" :class="{ active: payType === 'alipay' }" @click="payType = 'alipay'">
        <view class="method-left">
          <text class="method-icon">💙</text>
          <text class="method-name">支付宝</text>
        </view>
        <view class="method-check" :class="{ checked: payType === 'alipay' }"></view>
      </view>
    </view>

    <view class="pay-btn" @click="handlePay">确认支付</view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { payOrder } from '@/api/order'

const orderId = ref(null)
const totalPrice = ref('0.00')
const payType = ref('balance')
const paying = ref(false)

const handlePay = async () => {
  if (paying.value) return
  paying.value = true
  try {
    uni.showLoading({ title: '支付中...' })
    await payOrder({
      orderId: orderId.value,
      payType: payType.value
    })
    uni.hideLoading()
    uni.redirectTo({ url: `/pages/order/pay-result?status=success&orderId=${orderId.value}` })
  } catch (e) {
    uni.hideLoading()
    uni.redirectTo({ url: `/pages/order/pay-result?status=fail&orderId=${orderId.value}` })
  } finally {
    paying.value = false
  }
}

onLoad((options) => {
  orderId.value = options.orderId
  totalPrice.value = options.totalPrice || '0.00'
})
</script>

<style scoped>
.pay-page { background: #f5f5f5; min-height: 100vh; padding: 30rpx; }
.pay-amount { background: #fff; border-radius: 16rpx; padding: 40rpx; text-align: center; margin-bottom: 30rpx; }
.pay-label { font-size: 28rpx; color: #999; display: block; margin-bottom: 16rpx; }
.pay-price { font-size: 56rpx; color: #ff6b35; font-weight: bold; }
.pay-methods { background: #fff; border-radius: 16rpx; overflow: hidden; margin-bottom: 60rpx; }
.method-item { display: flex; align-items: center; justify-content: space-between; padding: 30rpx; border-bottom: 1rpx solid #f5f5f5; }
.method-item:last-child { border-bottom: none; }
.method-left { display: flex; align-items: center; gap: 20rpx; }
.method-icon { font-size: 40rpx; }
.method-name { font-size: 28rpx; color: #333; }
.method-check { width: 40rpx; height: 40rpx; border: 2rpx solid #ddd; border-radius: 50%; }
.method-check.checked { background: #ff6b35; border-color: #ff6b35; }
.pay-btn { background: #ff6b35; color: #fff; text-align: center; padding: 28rpx; border-radius: 44rpx; font-size: 32rpx; font-weight: bold; }
</style>