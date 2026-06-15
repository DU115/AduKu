<template>
  <view class="detail-page">
    <!-- 商品图片 -->
    <view class="product-image-wrap">
      <image
        :src="product?.image || product?.productImage || ''"
        mode="aspectFill"
        class="product-image"
      />
    </view>

    <!-- 活动倒计时 -->
    <view class="countdown-bar" v-if="activity">
      <text class="countdown-label">{{ countdownLabel }}</text>
      <view class="countdown-timer" v-if="countdownTime > 0">
        <text class="time-block">{{ countdownStr }}</text>
      </view>
    </view>

    <!-- 价格信息 -->
    <view class="price-card">
      <view class="price-main">
        <text class="seckill-price">¥{{ seckillProduct?.seckillPrice || '0.00' }}</text>
        <text class="original-price">¥{{ product?.price || '0.00' }}</text>
        <view class="discount-tag">秒杀价</view>
      </view>
      <text class="product-name">{{ product?.name || '加载中...' }}</text>
    </view>

    <!-- 库存信息 -->
    <view class="info-card">
      <view class="info-row">
        <text class="info-label">秒杀库存</text>
        <text class="info-value">{{ seckillProduct?.seckillStock || 0 }} 件</text>
      </view>
      <view class="info-row">
        <text class="info-label">剩余库存</text>
        <text class="info-value danger">{{ remainStock }} 件</text>
      </view>
      <view class="info-row">
        <text class="info-label">活动名称</text>
        <text class="info-value">{{ activity?.name || '-' }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">活动时间</text>
        <text class="info-value">{{ formatTime(activity?.startTime) }} ~ {{ formatTime(activity?.endTime) }}</text>
      </view>
      <view class="info-row" v-if="bought">
        <text class="info-label">抢购状态</text>
        <text class="info-value danger">您已参与过此秒杀</text>
      </view>
    </view>

    <!-- 商品详情 -->
    <view class="info-card" v-if="product?.description">
      <view class="section-title">商品详情</view>
      <text class="product-desc">{{ product.description }}</text>
    </view>

    <!-- 底部操作栏 -->
    <view class="bottom-bar">
      <view class="buy-btn" :class="{ disabled: !canBuy }" @click="handleBuy">
        {{ buyBtnText }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getSeckillDetail, seckillBuy } from '@/api/marketing'

const seckillProduct = ref(null)
const product = ref(null)
const activity = ref(null)
const remainStock = ref(0)
const bought = ref(false)
const seckillProductId = ref(null)
const loading = ref(false)
const submitting = ref(false)

// 倒计时相关
const countdownTime = ref(0) // 毫秒
const countdownLabel = ref('')
let timer = null

/** 倒计时格式化 */
const countdownStr = computed(() => {
  const total = Math.max(0, Math.floor(countdownTime.value / 1000))
  const h = Math.floor(total / 3600)
  const m = Math.floor((total % 3600) / 60)
  const s = total % 60
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(h)}:${pad(m)}:${pad(s)}`
})

/** 是否可以抢购 */
const canBuy = computed(() => {
  if (bought.value) return false
  if (remainStock.value <= 0) return false
  if (submitting.value) return false
  if (!activity.value) return false
  const now = Date.now()
  const start = new Date(activity.value.startTime).getTime()
  const end = new Date(activity.value.endTime).getTime()
  return now >= start && now <= end
})

/** 按钮文案 */
const buyBtnText = computed(() => {
  if (submitting.value) return '抢购中...'
  if (bought.value) return '已参与过'
  if (remainStock.value <= 0) return '已抢光'
  if (!activity.value) return '加载中...'
  const now = Date.now()
  const start = new Date(activity.value.startTime).getTime()
  const end = new Date(activity.value.endTime).getTime()
  if (now < start) return '未开始'
  if (now > end) return '已结束'
  return '立即抢购'
})

/** 格式化时间 */
const formatTime = (t) => {
  if (!t) return '-'
  return t.replace('T', ' ').substring(0, 16)
}

/** 更新倒计时 */
const updateCountdown = () => {
  if (!activity.value) return
  const now = Date.now()
  const start = new Date(activity.value.startTime).getTime()
  const end = new Date(activity.value.endTime).getTime()

  if (now < start) {
    countdownLabel.value = '距开始'
    countdownTime.value = start - now
  } else if (now < end) {
    countdownLabel.value = '距结束'
    countdownTime.value = end - now
  } else {
    countdownLabel.value = '已结束'
    countdownTime.value = 0
    stopTimer()
  }
}

const startTimer = () => {
  stopTimer()
  updateCountdown()
  timer = setInterval(() => {
    updateCountdown()
  }, 1000)
}

const stopTimer = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

/** 加载秒杀详情 */
const loadDetail = async () => {
  if (!seckillProductId.value) return
  loading.value = true
  try {
    const res = await getSeckillDetail(seckillProductId.value)
    if (res.code === 200) {
      const data = res.data || {}
      seckillProduct.value = data.seckillProduct || null
      product.value = data.product || null
      activity.value = data.activity || null
      remainStock.value = data.remainStock ?? 0
      bought.value = data.bought ?? false
      startTimer()
    }
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

/** 秒杀抢购 */
const handleBuy = async () => {
  if (!canBuy.value) {
    if (bought.value) {
      uni.showToast({ title: '您已参与过此秒杀', icon: 'none' })
    } else if (remainStock.value <= 0) {
      uni.showToast({ title: '已抢光', icon: 'none' })
    }
    return
  }
  submitting.value = true
  try {
    const res = await seckillBuy({ seckillProductId: seckillProductId.value })
    if (res.code === 200) {
      uni.showToast({ title: '抢购成功！', icon: 'success' })
      bought.value = true
      remainStock.value = Math.max(0, remainStock.value - 1)
      // 跳转订单详情
      if (res.data?.id) {
        setTimeout(() => {
          uni.navigateTo({ url: `/pages/order/detail?id=${res.data.id}` })
        }, 1500)
      }
    } else {
      uni.showToast({ title: res.msg || '抢购失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: e?.message || '抢购失败，请稍后重试', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

// 页面加载
onLoad((options) => {
  if (options?.id) {
    seckillProductId.value = Number(options.id)
    loadDetail()
  }
})

onUnmounted(() => {
  stopTimer()
})
</script>

<style scoped>
.detail-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 120rpx;
}

/* 商品图片 */
.product-image-wrap {
  width: 100%;
  background: #fff;
}
.product-image {
  width: 100%;
  height: 600rpx;
}

/* 倒计时 */
.countdown-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  background: linear-gradient(135deg, #ff4d4f, #ff7a45);
  padding: 16rpx 30rpx;
}
.countdown-label {
  color: #fff;
  font-size: 26rpx;
}
.countdown-timer {
  display: flex;
  align-items: center;
  gap: 4rpx;
}
.time-block {
  background: rgba(0, 0, 0, 0.3);
  color: #fff;
  font-size: 28rpx;
  font-weight: bold;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  letter-spacing: 2rpx;
}

/* 价格卡片 */
.price-card {
  background: #fff;
  padding: 24rpx 30rpx;
}
.price-main {
  display: flex;
  align-items: baseline;
  gap: 16rpx;
}
.seckill-price {
  font-size: 48rpx;
  color: #ff4d4f;
  font-weight: bold;
}
.original-price {
  font-size: 26rpx;
  color: #999;
  text-decoration: line-through;
}
.discount-tag {
  background: #fff0f0;
  color: #ff4d4f;
  font-size: 20rpx;
  padding: 2rpx 12rpx;
  border-radius: 6rpx;
  border: 1rpx solid #ffccc7;
}
.product-name {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
  margin-top: 16rpx;
  line-height: 1.5;
  display: block;
}

/* 信息卡片 */
.info-card {
  background: #fff;
  margin-top: 16rpx;
  padding: 24rpx 30rpx;
}
.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 16rpx;
}
.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.info-row:last-child {
  border-bottom: none;
}
.info-label {
  font-size: 26rpx;
  color: #666;
  flex-shrink: 0;
}
.info-value {
  font-size: 26rpx;
  color: #333;
  text-align: right;
  flex: 1;
  margin-left: 20rpx;
}
.info-value.danger {
  color: #ff4d4f;
  font-weight: 500;
}
.product-desc {
  font-size: 26rpx;
  color: #666;
  line-height: 1.8;
}

/* 底部操作栏 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 16rpx 30rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.06);
}
.buy-btn {
  background: linear-gradient(135deg, #ff4d4f, #ff7a45);
  color: #fff;
  text-align: center;
  padding: 24rpx;
  border-radius: 44rpx;
  font-size: 32rpx;
  font-weight: 600;
}
.buy-btn.disabled {
  background: #ccc;
}
</style>