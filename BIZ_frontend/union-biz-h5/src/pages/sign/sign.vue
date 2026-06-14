<template>
  <view class="sign-page">
    <view class="sign-header">
      <text class="sign-title">每日签到</text>
      <text class="integral-info">当前积分：{{ signStatus.integral || 0 }}</text>
      <text class="sign-count">本月已签到 {{ signStatus.signDays || 0 }} 天</text>
    </view>
    <view class="sign-btn-area">
      <view class="sign-btn" :class="{ signed: signStatus.todaySigned }" @click="handleSign">
        {{ signStatus.todaySigned ? '✓ 已签到' : '立即签到' }}
      </view>
    </view>
    <view class="log-section">
      <text class="section-title">积分明细</text>
      <view class="log-list">
        <view class="log-item" v-for="item in logList" :key="item.id">
          <view class="log-info">
            <text class="log-title">{{ item.description || item.type }}</text>
            <text class="log-time">{{ item.createTime }}</text>
          </view>
          <text class="log-amount" :class="{ positive: item.integral > 0 }">
            {{ item.integral > 0 ? '+' : '' }}{{ item.integral }}
          </text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onReachBottom } from '@dcloudio/uni-app'
import { signIn, getSignStatus, getIntegralLog } from '@/api/integral'

const signStatus = ref({ integral: 0, todaySigned: false, signDays: 0 })
const logList = ref([])
const pageNum = ref(1)

const loadStatus = async () => {
  try {
    const res = await getSignStatus()
    if (res.code === 200) signStatus.value = res.data
  } catch (e) {}
}

const loadLog = async () => {
  try {
    const res = await getIntegralLog({ pageNum: pageNum.value, pageSize: 15 })
    if (res.code === 200) {
      const records = res.data.records || []
      logList.value = pageNum.value === 1 ? records : [...logList.value, ...records]
      if (records.length >= 15) pageNum.value++
    }
  } catch (e) {}
}

const handleSign = async () => {
  if (signStatus.value.todaySigned) {
    uni.showToast({ title: '今日已签到', icon: 'none' })
    return
  }
  try {
    await signIn()
    signStatus.value.todaySigned = true
    signStatus.value.signDays = (signStatus.value.signDays || 0) + 1
    signStatus.value.integral = (signStatus.value.integral || 0) + 10
    uni.showToast({ title: '签到成功 +10积分', icon: 'success' })
    pageNum.value = 1
    loadLog()
  } catch (e) {}
}

onShow(() => { loadStatus(); loadLog() })
onReachBottom(() => loadLog())
</script>

<style scoped>
.sign-page { background: #f5f5f5; min-height: 100vh; }
.sign-header { background: linear-gradient(135deg, #1890ff, #40a9ff); padding: 50rpx 30rpx; text-align: center; }
.sign-title { font-size: 40rpx; color: #fff; font-weight: bold; display: block; }
.integral-info { font-size: 28rpx; color: rgba(255,255,255,0.9); display: block; margin-top: 12rpx; }
.sign-count { font-size: 24rpx; color: rgba(255,255,255,0.7); display: block; margin-top: 8rpx; }
.sign-btn-area { padding: 40rpx; text-align: center; }
.sign-btn { background: #1890ff; color: #fff; padding: 24rpx 120rpx; border-radius: 44rpx; font-size: 32rpx; font-weight: bold; display: inline-block; }
.sign-btn.signed { background: #ccc; }
.log-section { background: #fff; margin: 0 20rpx; border-radius: 16rpx; padding: 24rpx; }
.section-title { font-size: 28rpx; font-weight: bold; color: #333; display: block; margin-bottom: 16rpx; }
.log-item { display: flex; justify-content: space-between; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.log-item:last-child { border-bottom: none; }
.log-info { flex: 1; }
.log-title { font-size: 26rpx; color: #333; display: block; }
.log-time { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.log-amount { font-size: 28rpx; font-weight: bold; color: #333; }
.log-amount.positive { color: #52c41a; }
</style>