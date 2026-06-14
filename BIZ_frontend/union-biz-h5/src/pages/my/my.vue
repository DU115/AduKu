<template>
  <view class="my-page">
    <!-- 用户信息区 -->
    <view class="user-header">
      <view class="user-info" v-if="isLogin" @click="goPage('/pages/profile/profile')">
        <image :src="userInfo.avatar || '/static/avatar-default.png'" class="avatar" mode="aspectFill" />
        <view class="user-detail">
          <text class="nickname">{{ userInfo.nickname || '用户' }}</text>
          <view class="user-level" v-if="userInfo.levelName">
            <uni-icons type="vip" size="14" color="#ffc107"></uni-icons>
            <text class="level-text">{{ userInfo.levelName }}</text>
          </view>
          <text class="user-id">ID: {{ userInfo.id || '' }}</text>
        </view>
        <uni-icons type="right" size="16" color="rgba(255,255,255,0.8)"></uni-icons>
      </view>
      <view class="user-info" v-else @click="goLogin">
        <image src="/static/avatar-default.png" class="avatar" mode="aspectFill" />
        <view class="user-detail">
          <text class="nickname">点击登录</text>
          <text class="user-id">登录后享受更多权益</text>
        </view>
        <uni-icons type="right" size="16" color="rgba(255,255,255,0.8)"></uni-icons>
      </view>
    </view>

    <!-- 资产信息 -->
    <view class="asset-bar">
      <view class="asset-item" @click="goPage('/pages/balance/balance')">
        <text class="asset-value">{{ userInfo.balance || '0.00' }}</text>
        <text class="asset-label">余额(元)</text>
      </view>
      <view class="asset-divider"></view>
      <view class="asset-item" @click="goPage('/pages/integral/integral')">
        <text class="asset-value">{{ userInfo.integral || 0 }}</text>
        <text class="asset-label">积分</text>
      </view>
      <view class="asset-divider"></view>
      <view class="asset-item" @click="goPage('/pages/coupon/coupon')">
        <text class="asset-value">{{ couponCount || 0 }}</text>
        <text class="asset-label">优惠券</text>
      </view>
      <view class="asset-divider"></view>
      <view class="asset-item" @click="goPage('/pages/favorite/favorite')">
        <text class="asset-value">{{ favoriteCount || 0 }}</text>
        <text class="asset-label">收藏</text>
      </view>
    </view>

    <!-- 订单入口 -->
    <view class="order-section">
      <view class="section-header">
        <text class="section-title">我的订单</text>
        <view class="section-more" @click="goOrder(-1)">
          <text class="more-text">全部订单</text>
          <uni-icons type="right" size="14" color="#999"></uni-icons>
        </view>
      </view>
      <view class="order-nav">
        <view class="order-item" @click="goOrder(1)">
          <view class="order-icon-wrapper">
            <uni-icons type="wallet" size="24" color="#ff6b35"></uni-icons>
          </view>
          <text class="order-text">待付款</text>
        </view>
        <view class="order-item" @click="goOrder(2)">
          <view class="order-icon-wrapper">
            <uni-icons type="gift" size="24" color="#ff6b35"></uni-icons>
          </view>
          <text class="order-text">待发货</text>
        </view>
        <view class="order-item" @click="goOrder(3)">
          <view class="order-icon-wrapper">
            <uni-icons type="car" size="24" color="#ff6b35"></uni-icons>
          </view>
          <text class="order-text">待收货</text>
        </view>
        <view class="order-item" @click="goOrder(4)">
          <view class="order-icon-wrapper">
            <uni-icons type="chat" size="24" color="#ff6b35"></uni-icons>
          </view>
          <text class="order-text">待评价</text>
        </view>
        <view class="order-item" @click="goOrder(5)">
          <view class="order-icon-wrapper">
            <uni-icons type="undo" size="24" color="#ff6b35"></uni-icons>
          </view>
          <text class="order-text">售后</text>
        </view>
      </view>
    </view>

    <!-- 我的服务 -->
    <view class="func-section">
      <view class="section-header">
        <text class="section-title">我的服务</text>
      </view>
      <view class="func-grid">
        <view class="func-item" @click="goPage('/pages/address/address')">
          <uni-icons type="location" size="22" color="#ff6b35"></uni-icons>
          <text class="func-text">收货地址</text>
        </view>
        <view class="func-item" @click="goPage('/pages/favorite/favorite')">
          <uni-icons type="heart" size="22" color="#ff6b35"></uni-icons>
          <text class="func-text">我的收藏</text>
        </view>
        <view class="func-item" @click="goPage('/pages/balance/balance')">
          <uni-icons type="wallet" size="22" color="#ff6b35"></uni-icons>
          <text class="func-text">余额明细</text>
        </view>
        <view class="func-item" @click="goPage('/pages/sign/sign')">
          <uni-icons type="calendar" size="22" color="#ff6b35"></uni-icons>
          <text class="func-text">签到中心</text>
        </view>
        <view class="func-item" @click="goPage('/pages/commission/commission')">
          <uni-icons type="money" size="22" color="#ff6b35"></uni-icons>
          <text class="func-text">佣金记录</text>
        </view>
        <view class="func-item" @click="goPage('/pages/member/member')">
          <uni-icons type="vip" size="22" color="#ff6b35"></uni-icons>
          <text class="func-text">会员中心</text>
        </view>
        <view class="func-item" @click="goPage('/pages/help/help')">
          <uni-icons type="help" size="22" color="#ff6b35"></uni-icons>
          <text class="func-text">帮助中心</text>
        </view>
        <view class="func-item" @click="goPage('/pages/about/about')">
          <uni-icons type="info" size="22" color="#ff6b35"></uni-icons>
          <text class="func-text">关于我们</text>
        </view>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section" v-if="isLogin">
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const userStore = useUserStore()
const cartStore = useCartStore()

const couponCount = ref(0)
const favoriteCount = ref(0)

// 从 Pinia 获取状态
const isLogin = computed(() => userStore.isLogin)
const userInfo = computed(() => userStore.userInfo || {})

// 跳转登录
const goLogin = () => {
  uni.navigateTo({ url: '/pages/login/login' })
}

// 跳转订单列表
const goOrder = (status) => {
  if (!isLogin.value) { goLogin(); return }
  uni.navigateTo({ url: `/pages/order/list?status=${status}` })
}

// 跳转页面
const goPage = (url) => {
  if (!isLogin.value) { goLogin(); return }
  uni.navigateTo({ url })
}

// 退出登录
const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        cartStore.setCount(0)
        uni.showToast({ title: '已退出登录', icon: 'success' })
      }
    }
  })
}

onMounted(() => {
  if (isLogin.value) {
    userStore.fetchUserInfo()
  }
})
</script>

<style scoped>
.my-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 120rpx;
}

/* 用户头部 */
.user-header {
  background: linear-gradient(135deg, #ff6b35, #ff8c5a);
  padding: 60rpx 30rpx 40rpx;
}
.user-info {
  display: flex;
  align-items: center;
}
.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(255, 255, 255, 0.5);
}
.user-detail {
  flex: 1;
  margin-left: 24rpx;
}
.nickname {
  font-size: 36rpx;
  color: #fff;
  font-weight: bold;
  display: block;
}
.user-level {
  display: flex;
  align-items: center;
  margin-top: 8rpx;
  gap: 6rpx;
}
.level-text {
  font-size: 22rpx;
  color: #ffc107;
}
.user-id {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 8rpx;
  display: block;
}

/* 资产信息 */
.asset-bar {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 30rpx 0;
  margin: -20rpx 20rpx 20rpx;
  border-radius: 16rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}
.asset-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.asset-value {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}
.asset-label {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}
.asset-divider {
  width: 1rpx;
  height: 60rpx;
  background: #eee;
}

/* 订单区域 */
.order-section {
  background: #fff;
  padding: 30rpx;
  margin: 0 20rpx 20rpx;
  border-radius: 16rpx;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}
.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}
.section-more {
  display: flex;
  align-items: center;
  gap: 4rpx;
}
.more-text {
  font-size: 24rpx;
  color: #999;
}
.order-nav {
  display: flex;
}
.order-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.order-icon-wrapper {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12rpx;
}
.order-text {
  font-size: 24rpx;
  color: #666;
}

/* 服务功能 */
.func-section {
  background: #fff;
  padding: 30rpx;
  margin: 0 20rpx 20rpx;
  border-radius: 16rpx;
}
.func-grid {
  display: flex;
  flex-wrap: wrap;
}
.func-item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 0;
}
.func-text {
  font-size: 24rpx;
  color: #666;
  margin-top: 12rpx;
}

/* 退出登录 */
.logout-section {
  padding: 40rpx 20rpx;
}
.logout-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: #fff;
  color: #ff6b35;
  font-size: 30rpx;
  border-radius: 44rpx;
  border: 1rpx solid #ff6b35;
}
</style>
