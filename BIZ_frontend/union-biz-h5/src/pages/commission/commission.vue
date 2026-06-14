<template>
  <view class="commission-page">
    <view class="commission-header">
      <text class="commission-label">累计佣金(元)</text>
      <text class="commission-value">{{ commissionInfo.totalCommission || '0.00' }}</text>
      <view class="commission-stats">
        <view class="stat-item">
          <text class="stat-value">{{ commissionInfo.freezeCommission || '0.00' }}</text>
          <text class="stat-label">冻结佣金</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ commissionInfo.withdrawAmount || '0.00' }}</text>
          <text class="stat-label">已提现</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ commissionInfo.commissionCount || 0 }}</text>
          <text class="stat-label">推广人数</text>
        </view>
      </view>
    </view>
    <view class="log-section">
      <text class="section-title">佣金明细</text>
      <view class="log-list">
        <view class="log-item" v-for="item in logList" :key="item.id">
          <view class="log-info">
            <text class="log-title">{{ item.description || '佣金变动' }}</text>
            <text class="log-time">{{ item.createTime }}</text>
          </view>
          <text class="log-amount" :class="{ positive: (item.afterMoney - item.beforeMoney) > 0 }">
            {{ (item.afterMoney - item.beforeMoney) > 0 ? '+' : '' }}{{ (item.afterMoney - item.beforeMoney).toFixed(2) }}
          </text>
        </view>
      </view>
      <view v-if="logList.length === 0" class="empty-state"><text class="empty-text">暂无记录</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onReachBottom } from '@dcloudio/uni-app'
import { getCommissionInfo, getCommissionLog } from '@/api/finance'

const commissionInfo = ref({})
const logList = ref([])
const pageNum = ref(1)
const noMore = ref(false)

const loadInfo = async () => {
  try {
    const res = await getCommissionInfo()
    if (res.code === 200) commissionInfo.value = res.data || {}
  } catch (e) {}
}

const loadLog = async () => {
  if (noMore.value) return
  try {
    const res = await getCommissionLog({ pageNum: pageNum.value, pageSize: 15 })
    if (res.code === 200) {
      const records = res.data.records || []
      logList.value = pageNum.value === 1 ? records : [...logList.value, ...records]
      if (records.length < 15) noMore.value = true
      pageNum.value++
    }
  } catch (e) {}
}

onShow(() => { loadInfo(); loadLog() })
onReachBottom(() => loadLog())
</script>

<style scoped>
.commission-page { background: #f5f5f5; min-height: 100vh; }
.commission-header { background: linear-gradient(135deg, #722ed1, #9254de); padding: 40rpx 30rpx; text-align: center; }
.commission-label { font-size: 26rpx; color: rgba(255,255,255,0.8); display: block; }
.commission-value { font-size: 60rpx; color: #fff; font-weight: bold; display: block; margin: 10rpx 0 20rpx; }
.commission-stats { display: flex; }
.stat-item { flex: 1; }
.stat-value { font-size: 32rpx; color: #fff; font-weight: bold; display: block; }
.stat-label { font-size: 22rpx; color: rgba(255,255,255,0.7); display: block; margin-top: 4rpx; }
.log-section { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 24rpx; }
.section-title { font-size: 28rpx; font-weight: bold; color: #333; display: block; margin-bottom: 16rpx; }
.log-item { display: flex; justify-content: space-between; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.log-item:last-child { border-bottom: none; }
.log-info { flex: 1; }
.log-title { font-size: 26rpx; color: #333; display: block; }
.log-time { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.log-amount { font-size: 28rpx; font-weight: bold; color: #333; }
.log-amount.positive { color: #52c41a; }
.empty-state { text-align: center; padding: 60rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>