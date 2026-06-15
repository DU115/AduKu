<template>
  <view class="seckill-page">
    <view class="page-header">
      <text class="header-title">限时秒杀</text>
      <text class="header-sub">先到先得，抢完即止</text>
    </view>
    <view class="seckill-list">
      <view
        class="seckill-item"
        v-for="item in seckillList"
        :key="item.seckillProductId || item.id"
        @click="goDetail(item.seckillProductId || item.id)"
      >
        <image :src="item.image || item.productImage" mode="aspectFill" class="item-image" />
        <view class="item-info">
          <text class="item-name">{{ item.productName || item.name }}</text>
          <view class="price-row">
            <text class="seckill-price">¥{{ item.seckillPrice }}</text>
            <text class="original-price">¥{{ item.price }}</text>
          </view>
          <view class="progress-bar">
            <view
              class="progress-fill"
              :style="{ width: calcProgress(item) + '%' }"
            ></view>
            <text class="progress-text">
              剩余 {{ item.remainStock ?? item.stock ?? 0 }} 件
            </text>
          </view>
          <view
            class="buy-btn"
            :class="{ disabled: (item.remainStock ?? item.stock ?? 0) <= 0 }"
            @click.stop="handleBuy(item)"
          >
            {{ (item.remainStock ?? item.stock ?? 0) > 0 ? '立即抢购' : '已抢光' }}
          </view>
        </view>
      </view>
    </view>
    <view v-if="seckillList.length === 0 && !loading" class="empty-state">
      <text class="empty-text">暂无秒杀活动</text>
    </view>
    <!-- 加载更多提示 -->
    <view v-if="loading && seckillList.length > 0" class="loading-tip">
      <text class="loading-text">加载中...</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getSeckillList, seckillBuy } from '@/api/marketing'

const seckillList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const noMore = ref(false)

const loadList = async () => {
  if (loading.value || noMore.value) return
  loading.value = true
  try {
    const res = await getSeckillList({ pageNum: pageNum.value, pageSize: 10 })
    if (res.code === 200) {
      const records = res.data?.records || []
      if (pageNum.value === 1) {
        seckillList.value = records
      } else {
        seckillList.value = [...seckillList.value, ...records]
      }
      if (records.length < 10) {
        noMore.value = true
      } else {
        pageNum.value++
      }
    }
  } catch (e) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

/** 计算进度条百分比（基于初始库存和剩余库存） */
const calcProgress = (item) => {
  const total = item.seckillStock || 100
  const remain = item.remainStock ?? item.stock ?? 0
  const sold = total - remain
  const pct = total > 0 ? Math.round((sold / total) * 100) : 0
  return Math.min(pct, 100)
}

/** 跳转秒杀详情页 */
const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/seckill/detail?id=${id}` })
}

/** 秒杀抢购 */
const handleBuy = async (item) => {
  const stock = item.remainStock ?? item.stock ?? 0
  if (stock <= 0) {
    uni.showToast({ title: '已抢光', icon: 'none' })
    return
  }
  uni.showModal({
    title: '确认抢购',
    content: `确定以 ¥${item.seckillPrice} 抢购「${item.productName || item.name}」？`,
    success: async (res) => {
      if (!res.confirm) return
      try {
        const resp = await seckillBuy({ seckillProductId: item.seckillProductId || item.id })
        if (resp.code === 200) {
          uni.showToast({ title: '抢购成功！', icon: 'success' })
          // 刷新列表以更新库存
          pageNum.value = 1
          noMore.value = false
          await loadList()
          // 跳转订单详情
          if (resp.data?.id) {
            setTimeout(() => {
              uni.navigateTo({ url: `/pages/order/detail?id=${resp.data.id}` })
            }, 1000)
          }
        } else {
          uni.showToast({ title: resp.msg || '抢购失败', icon: 'none' })
        }
      } catch (e) {
        uni.showToast({ title: e?.message || '抢购失败，请稍后重试', icon: 'none' })
      }
    }
  })
}

// 首次加载
loadList()

// 触底加载更多
onReachBottom(() => loadList())
</script>

<style scoped>
.seckill-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 30rpx;
}
.page-header {
  background: linear-gradient(135deg, #ff4d4f, #ff7a45);
  padding: 40rpx 30rpx;
}
.header-title {
  font-size: 40rpx;
  color: #fff;
  font-weight: bold;
  display: block;
}
.header-sub {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  display: block;
  margin-top: 8rpx;
}
.seckill-list {
  padding: 20rpx 16rpx;
}
.seckill-item {
  display: flex;
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 16rpx;
  gap: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}
.item-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}
.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 8rpx;
}
.item-name {
  font-size: 26rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 12rpx;
}
.seckill-price {
  font-size: 36rpx;
  color: #ff4d4f;
  font-weight: bold;
}
.original-price {
  font-size: 22rpx;
  color: #999;
  text-decoration: line-through;
}
.progress-bar {
  height: 32rpx;
  background: #ffe8e8;
  border-radius: 16rpx;
  position: relative;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff4d4f, #ff7a45);
  border-radius: 16rpx;
  transition: width 0.3s ease;
}
.progress-text {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 20rpx;
  color: #fff;
  line-height: 32rpx;
}
.buy-btn {
  background: linear-gradient(135deg, #ff4d4f, #ff7a45);
  color: #fff;
  text-align: center;
  padding: 14rpx;
  border-radius: 30rpx;
  font-size: 26rpx;
  font-weight: 500;
}
.buy-btn.disabled {
  background: #ccc;
}
.empty-state {
  text-align: center;
  padding: 200rpx 0;
}
.empty-text {
  font-size: 28rpx;
  color: #999;
}
.loading-tip {
  text-align: center;
  padding: 20rpx 0;
}
.loading-text {
  font-size: 24rpx;
  color: #999;
}
</style>