<template>
  <view class="balance-page">
    <view class="balance-header">
      <text class="balance-label">账户余额(元)</text>
      <text class="balance-value">{{ balance }}</text>
    </view>
    <view class="log-tabs">
      <view class="tab-item" :class="{ active: logType === '' }" @click="logType = ''; loadLog()">全部</view>
      <view class="tab-item" :class="{ active: logType === 'recharge' }" @click="logType = 'recharge'; loadLog()">充值</view>
      <view class="tab-item" :class="{ active: logType === 'pay' }" @click="logType = 'pay'; loadLog()">消费</view>
      <view class="tab-item" :class="{ active: logType === 'refund' }" @click="logType = 'refund'; loadLog()">退款</view>
    </view>
    <view class="log-list">
      <view class="log-item" v-for="item in logList" :key="item.id">
        <view class="log-info">
          <text class="log-title">{{ item.description || item.type || '余额变动' }}</text>
          <text class="log-time">{{ item.createTime }}</text>
        </view>
        <text class="log-amount" :class="{ positive: (item.afterMoney - item.beforeMoney) > 0 }">
          {{ (item.afterMoney - item.beforeMoney) > 0 ? '+' : '' }}{{ (item.afterMoney - item.beforeMoney).toFixed(2) }}
        </text>
      </view>
    </view>
    <view v-if="logList.length === 0 && !loading" class="empty-state"><text class="empty-text">暂无记录</text></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onReachBottom } from '@dcloudio/uni-app'
import { getBalanceLog } from '@/api/finance'
import { getUserInfo } from '@/api/user'

const balance = ref('0.00')
const logList = ref([])
const logType = ref('')
const loading = ref(false)
const pageNum = ref(1)
const noMore = ref(false)

const loadInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) balance.value = (res.data.balance || 0).toFixed(2)
  } catch (e) {}
}

const loadLog = async () => {
  if (loading.value) return
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: 15 }
    if (logType.value) params.type = logType.value
    const res = await getBalanceLog(params)
    if (res.code === 200) {
      const records = res.data.records || []
      if (pageNum.value === 1) logList.value = records
      else logList.value = [...logList.value, ...records]
      if (records.length < 15) noMore.value = true
      pageNum.value++
    }
  } catch (e) {} finally { loading.value = false }
}

onShow(() => { loadInfo(); loadLog() })
onReachBottom(() => { if (!noMore.value) loadLog() })
</script>

<style scoped>
.balance-page { background: #f5f5f5; min-height: 100vh; }
.balance-header { background: linear-gradient(135deg, #ff6b35, #ff8c5a); padding: 40rpx 30rpx; text-align: center; }
.balance-label { font-size: 26rpx; color: rgba(255,255,255,0.8); display: block; }
.balance-value { font-size: 60rpx; color: #fff; font-weight: bold; display: block; margin-top: 10rpx; }
.log-tabs { display: flex; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.tab-item { flex: 1; text-align: center; padding: 20rpx 0; font-size: 26rpx; color: #666; }
.tab-item.active { color: #ff6b35; font-weight: bold; border-bottom: 4rpx solid #ff6b35; }
.log-list { padding: 0 20rpx; background: #fff; }
.log-item { display: flex; justify-content: space-between; align-items: center; padding: 24rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.log-info { flex: 1; }
.log-title { font-size: 26rpx; color: #333; display: block; }
.log-time { font-size: 22rpx; color: #999; display: block; margin-top: 6rpx; }
.log-amount { font-size: 30rpx; font-weight: bold; color: #333; }
.log-amount.positive { color: #ff6b35; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>