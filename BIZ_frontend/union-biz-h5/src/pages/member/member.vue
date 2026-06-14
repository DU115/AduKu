<template>
  <view class="member-page">
    <view class="member-header">
      <image :src="userInfo.avatar || '/static/avatar-default.png'" class="member-avatar" mode="aspectFill" />
      <text class="member-name">{{ userInfo.nickname || '用户' }}</text>
      <view class="level-badge">
        <text class="level-text">{{ userInfo.levelName || '普通会员' }}</text>
      </view>
      <view class="exp-bar">
        <view class="exp-fill" :style="{ width: expPercent + '%' }"></view>
        <text class="exp-text">{{ userInfo.exp || 0 }}/{{ nextLevelExp }}</text>
      </view>
      <text class="exp-tip">距下一级还需 {{ Math.max(0, nextLevelExp - (userInfo.exp || 0)) }} 经验值</text>
    </view>
    <view class="member-benefits">
      <text class="section-title">会员权益</text>
      <view class="benefits-grid">
        <view class="benefit-item">
          <text class="benefit-icon">🎁</text>
          <text class="benefit-name">专享优惠</text>
          <text class="benefit-desc">会员专属折扣</text>
        </view>
        <view class="benefit-item">
          <text class="benefit-icon">🚀</text>
          <text class="benefit-name">优先发货</text>
          <text class="benefit-desc">订单优先处理</text>
        </view>
        <view class="benefit-item">
          <text class="benefit-icon">💰</text>
          <text class="benefit-name">积分加倍</text>
          <text class="benefit-desc">消费积分翻倍</text>
        </view>
        <view class="benefit-item">
          <text class="benefit-icon">🎫</text>
          <text class="benefit-name">专属券</text>
          <text class="benefit-desc">每月领取优惠券</text>
        </view>
      </view>
    </view>
    <view class="exp-rules">
      <text class="section-title">经验获取</text>
      <view class="rule-list">
        <view class="rule-item"><text>每日签到</text><text class="rule-exp">+10经验值</text></view>
        <view class="rule-item"><text>消费1元</text><text class="rule-exp">+1经验值</text></view>
        <view class="rule-item"><text>评价订单</text><text class="rule-exp">+5经验值</text></view>
        <view class="rule-item"><text>邀请好友</text><text class="rule-exp">+50经验值</text></view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getUserInfo } from '@/api/user'

const userInfo = ref({})
const nextLevelExp = ref(1000)

const expPercent = computed(() => Math.min(100, ((userInfo.value.exp || 0) / nextLevelExp.value) * 100))

const loadInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) userInfo.value = res.data
  } catch (e) {}
}

onShow(() => loadInfo())
</script>

<style scoped>
.member-page { background: #f5f5f5; min-height: 100vh; }
.member-header { background: linear-gradient(135deg, #ff6b35, #ff9500); padding: 50rpx 30rpx 40rpx; text-align: center; }
.member-avatar { width: 120rpx; height: 120rpx; border-radius: 50%; border: 4rpx solid rgba(255,255,255,0.5); }
.member-name { font-size: 32rpx; color: #fff; font-weight: bold; display: block; margin-top: 12rpx; }
.level-badge { display: inline-block; background: rgba(255,255,255,0.3); padding: 4rpx 20rpx; border-radius: 20rpx; margin-top: 10rpx; }
.level-text { font-size: 22rpx; color: #fff; }
.exp-bar { margin: 20rpx 40rpx 0; height: 20rpx; background: rgba(255,255,255,0.3); border-radius: 10rpx; position: relative; overflow: hidden; }
.exp-fill { height: 100%; background: #fff; border-radius: 10rpx; transition: width 0.3s; }
.exp-text { position: absolute; top: 0; left: 0; right: 0; text-align: center; font-size: 16rpx; color: #fff; line-height: 20rpx; }
.exp-tip { font-size: 22rpx; color: rgba(255,255,255,0.8); display: block; margin-top: 10rpx; }
.member-benefits { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 24rpx; }
.section-title { font-size: 28rpx; font-weight: bold; color: #333; display: block; margin-bottom: 20rpx; }
.benefits-grid { display: flex; flex-wrap: wrap; }
.benefit-item { width: 50%; display: flex; flex-direction: column; align-items: center; padding: 20rpx 0; }
.benefit-icon { font-size: 48rpx; }
.benefit-name { font-size: 26rpx; color: #333; margin-top: 8rpx; }
.benefit-desc { font-size: 20rpx; color: #999; margin-top: 4rpx; }
.exp-rules { background: #fff; margin: 0 20rpx 20rpx; border-radius: 16rpx; padding: 24rpx; }
.rule-item { display: flex; justify-content: space-between; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; font-size: 26rpx; color: #333; }
.rule-item:last-child { border-bottom: none; }
.rule-exp { color: #ff6b35; }
</style>