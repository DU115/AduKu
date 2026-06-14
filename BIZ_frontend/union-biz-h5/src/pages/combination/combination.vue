<template>
  <view class="combination-page">
    <view class="page-header">
      <text class="header-title">拼团活动</text>
      <text class="header-sub">和好友一起拼，价格更优惠</text>
    </view>
    <view class="combination-list">
      <view class="combo-item" v-for="item in comboList" :key="item.id">
        <image :src="item.image || item.productImage" mode="aspectFill" class="item-image" @click="goDetail(item)" />
        <view class="item-info">
          <text class="item-name">{{ item.productName || item.name }}</text>
          <view class="price-row">
            <view class="combo-price-box">
              <text class="combo-label">拼团价</text>
              <text class="combo-price">¥{{ item.combinationPrice || item.price }}</text>
            </view>
            <text class="original-price">¥{{ item.price || item.otPrice }}</text>
          </view>
          <view class="combo-info">
            <text class="combo-count">{{ item.combinationNum || 2 }}人成团</text>
            <text class="combo-sold">已拼{{ item.sales || 0 }}件</text>
          </view>
          <view class="buy-btn" @click="startCombo(item)">发起拼团</view>
        </view>
      </view>
    </view>
    <view v-if="comboList.length === 0 && !loading" class="empty-state">
      <text class="empty-text">暂无拼团活动</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getCombinationList, startCombination } from '@/api/marketing'

const comboList = ref([])
const loading = ref(false)
const pageNum = ref(1)

const loadList = async () => {
  if (loading.value) return
  loading.value = true
  try {
    const res = await getCombinationList({ pageNum: pageNum.value, pageSize: 10 })
    if (res.code === 200) {
      const records = res.data.records || []
      comboList.value = pageNum.value === 1 ? records : [...comboList.value, ...records]
      if (records.length >= 10) pageNum.value++
    }
  } catch (e) {} finally { loading.value = false }
}

const goDetail = (item) => uni.navigateTo({ url: `/pages/product/detail?id=${item.productId || item.id}` })

const startCombo = async (item) => {
  const token = uni.getStorageSync('token')
  if (!token) { uni.navigateTo({ url: '/pages/login/login' }); return }
  try {
    const res = await startCombination({ activityId: item.id })
    if (res.code === 200) {
      uni.showToast({ title: '开团成功！', icon: 'success' })
    }
  } catch (e) {}
}

loadList()
onReachBottom(() => loadList())
</script>

<style scoped>
.combination-page { background: #f5f5f5; min-height: 100vh; }
.page-header { background: linear-gradient(135deg, #52c41a, #73d13d); padding: 40rpx 30rpx; }
.header-title { font-size: 40rpx; color: #fff; font-weight: bold; display: block; }
.header-sub { font-size: 24rpx; color: rgba(255,255,255,0.8); display: block; margin-top: 8rpx; }
.combination-list { padding: 16rpx; }
.combo-item { display: flex; background: #fff; border-radius: 16rpx; padding: 20rpx; margin-bottom: 16rpx; gap: 20rpx; }
.item-image { width: 200rpx; height: 200rpx; border-radius: 12rpx; flex-shrink: 0; }
.item-info { flex: 1; display: flex; flex-direction: column; gap: 8rpx; }
.item-name { font-size: 26rpx; color: #333; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.price-row { display: flex; align-items: center; gap: 16rpx; }
.combo-price-box { display: flex; align-items: baseline; gap: 8rpx; }
.combo-label { font-size: 20rpx; color: #fff; background: #52c41a; padding: 2rpx 8rpx; border-radius: 4rpx; }
.combo-price { font-size: 32rpx; color: #52c41a; font-weight: bold; }
.original-price { font-size: 22rpx; color: #999; text-decoration: line-through; }
.combo-info { display: flex; gap: 16rpx; }
.combo-count, .combo-sold { font-size: 22rpx; color: #999; }
.buy-btn { background: #52c41a; color: #fff; text-align: center; padding: 10rpx; border-radius: 30rpx; font-size: 24rpx; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>