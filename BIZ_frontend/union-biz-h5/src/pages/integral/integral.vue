<template>
  <view class="integral-page">
    <view class="integral-header">
      <text class="integral-label">当前积分</text>
      <text class="integral-value">{{ integral }}</text>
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
      <view v-if="logList.length === 0 && !loading" class="empty-state"><text class="empty-text">暂无积分记录</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onReachBottom } from '@dcloudio/uni-app'
import { getIntegralLog } from '@/api/integral'
import { getUserInfo } from '@/api/user'

const integral = ref(0)
const logList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const noMore = ref(false)

const loadInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) integral.value = res.data.integral || 0
  } catch (e) {}
}

const loadLog = async () => {
  if (loading.value || noMore.value) return
  loading.value = true
  try {
    const res = await getIntegralLog({ pageNum: pageNum.value, pageSize: 15 })
    if (res.code === 200) {
      const records = res.data.records || []
      logList.value = pageNum.value === 1 ? records : [...logList.value, ...records]
      if (records.length < 15) noMore.value = true
      pageNum.value++
    }
  } catch (e) {} finally { loading.value = false }
}

onShow(() => { loadInfo(); loadLog() })
onReachBottom(() => loadLog())
</script>

<style scoped>
.integral-page { background: #f5f5f5; min-height: 100vh; }
.integral-header { background: linear-gradient(135deg, #1890ff, #40a9ff); padding: 50rpx 30rpx; text-align: center; }
.integral-label { font-size: 26rpx; color: rgba(255,255,255,0.8); display: block; }
.integral-value { font-size: 60rpx; color: #fff; font-weight: bold; display: block; margin-top: 10rpx; }
.log-section { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 24rpx; }
.section-title { font-size: 28rpx; font-weight: bold; color: #333; display: block; margin-bottom: 16rpx; }
.log-item { display: flex; justify-content: space-between; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.log-item:last-child { border-bottom: none; }
.log-info { flex: 1; }
.log-title { font-size: 26rpx; color: #333; display: block; }
.log-time { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.log-amount { font-size: 28rpx; font-weight: bold; color: #333; }
.log-amount.positive { color: #52c41a; }
.empty-state { text-align: center; padding: 100rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>