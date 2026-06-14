<template>
  <view class="detail-page">
    <!-- 订单状态 -->
    <view class="status-section" :class="'bg-status-' + order.status">
      <text class="status-icon">{{ statusIcon }}</text>
      <text class="status-text">{{ statusText(order.status) }}</text>
      <text class="status-desc">{{ statusDesc(order.status) }}</text>
    </view>

    <!-- 收货信息 -->
    <view class="address-section">
      <view class="address-left">
        <uni-icons type="location" size="20" color="#ff6b35"></uni-icons>
      </view>
      <view class="address-info">
        <view class="address-top">
          <text class="address-name">{{ order.realName }}</text>
          <text class="address-phone">{{ order.userPhone }}</text>
        </view>
        <text class="address-detail">{{ order.userAddress }}</text>
      </view>
    </view>

    <!-- 商品信息 -->
    <view class="goods-section">
      <view class="goods-item" v-for="(item, idx) in orderProducts" :key="idx">
        <image :src="item.image" mode="aspectFill" class="goods-image" />
        <view class="goods-info">
          <text class="goods-name">{{ item.productName }}</text>
          <text class="goods-sku" v-if="item.skuInfo">{{ item.skuInfo }}</text>
          <view class="goods-bottom">
            <text class="goods-price">¥{{ item.price }}</text>
            <text class="goods-qty">x{{ item.num || item.quantity }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 价格明细 -->
    <view class="price-section">
      <view class="price-item">
        <text>商品金额</text>
        <text>¥{{ order.totalPrice }}</text>
      </view>
      <view class="price-item">
        <text>运费</text>
        <text>{{ order.freightPrice > 0 ? '¥' + order.freightPrice : '免运费' }}</text>
      </view>
      <view class="price-item" v-if="order.couponPrice > 0">
        <text>优惠券</text>
        <text class="discount">-¥{{ order.couponPrice }}</text>
      </view>
      <view class="price-item" v-if="order.integralPrice > 0">
        <text>积分抵扣</text>
        <text class="discount">-¥{{ order.integralPrice }}</text>
      </view>
      <view class="price-item total">
        <text>实付金额</text>
        <text class="total-price">¥{{ order.payPrice }}</text>
      </view>
    </view>

    <!-- 订单信息 -->
    <view class="info-section">
      <view class="info-item">
        <text class="info-label">订单号</text>
        <text class="info-value">{{ order.orderId }}</text>
        <text class="copy-btn" @click="copyOrderNo">复制</text>
      </view>
      <view class="info-item">
        <text class="info-label">下单时间</text>
        <text class="info-value">{{ order.createTime }}</text>
      </view>
      <view class="info-item" v-if="order.payTime">
        <text class="info-label">付款时间</text>
        <text class="info-value">{{ order.payTime }}</text>
      </view>
      <view class="info-item" v-if="order.deliverySn">
        <text class="info-label">物流单号</text>
        <text class="info-value">{{ order.deliverySn }}</text>
      </view>
    </view>

    <!-- 底部操作栏 -->
    <view class="bottom-bar" v-if="order.status === 0 || order.status === 2 || order.status === 6">
      <view v-if="order.status === 0" class="action-btn" @click="cancelOrd">取消订单</view>
      <view v-if="order.status === 0" class="action-btn primary" @click="payOrd">去付款</view>
      <view v-if="order.status === 2" class="action-btn primary" @click="confirmOrd">确认收货</view>
      <view v-if="order.status === 6" class="action-btn" @click="goDetail">退款详情</view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getOrderDetail, cancelOrder, confirmOrder, payOrder } from '@/api/order'

const orderId = ref(null)
const order = ref({})
const orderProducts = ref([])

const statusIcon = computed(() => {
  const map = { 0: '💰', 1: '📦', 2: '🚚', 3: '✅', 4: '🎉', 5: '❌', 6: '⏳', 7: '↩️' }
  return map[order.value.status] || '❓'
})

const statusText = (status) => {
  const map = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '待评价', 4: '已完成', 5: '已取消', 6: '退款中', 7: '已退款' }
  return map[status] || '未知'
}

const statusDesc = (status) => {
  const map = { 0: '请尽快完成支付', 1: '商家正在打包中', 2: '包裹正在路上', 3: '期待您的评价', 4: '交易已完成', 5: '订单已取消', 6: '退款审核中', 7: '退款已完成' }
  return map[status] || ''
}

const loadDetail = async () => {
  try {
    const res = await getOrderDetail(orderId.value)
    if (res.code === 200) {
      order.value = res.data.order || res.data
      orderProducts.value = res.data.orderProducts || res.data.products || []
    }
  } catch (e) {
    console.error('加载订单详情失败', e)
  }
}

const copyOrderNo = () => {
  uni.setClipboardData({ data: order.value.orderId })
}

const cancelOrd = () => {
  uni.showModal({
    title: '提示', content: '确定取消订单吗？',
    success: async (res) => {
      if (res.confirm) {
        await cancelOrder(orderId.value)
        uni.showToast({ title: '已取消', icon: 'success' })
        loadDetail()
      }
    }
  })
}

const confirmOrd = () => {
  uni.showModal({
    title: '提示', content: '确定已收到商品吗？',
    success: async (res) => {
      if (res.confirm) {
        await confirmOrder(orderId.value)
        uni.showToast({ title: '已确认收货', icon: 'success' })
        loadDetail()
      }
    }
  })
}

const payOrd = () => {
  uni.navigateTo({ url: `/pages/order/pay?orderId=${order.value.id}&totalPrice=${order.value.payPrice}` })
}

onLoad((options) => {
  orderId.value = options.id
  loadDetail()
})
</script>

<style scoped>
.detail-page { background: #f5f5f5; min-height: 100vh; padding-bottom: 120rpx; }
.status-section { padding: 40rpx 30rpx; background: linear-gradient(135deg, #ff6b35, #ff8c5a); color: #fff; }
.status-icon { font-size: 48rpx; display: block; margin-bottom: 10rpx; }
.status-text { font-size: 32rpx; font-weight: bold; display: block; }
.status-desc { font-size: 24rpx; opacity: 0.8; display: block; margin-top: 8rpx; }
.address-section { display: flex; background: #fff; padding: 24rpx; margin-bottom: 16rpx; gap: 16rpx; }
.address-info { flex: 1; }
.address-top { display: flex; gap: 16rpx; margin-bottom: 8rpx; }
.address-name { font-size: 28rpx; font-weight: bold; color: #333; }
.address-phone { font-size: 26rpx; color: #666; }
.address-detail { font-size: 26rpx; color: #666; line-height: 1.4; }
.goods-section { background: #fff; padding: 24rpx; margin-bottom: 16rpx; }
.goods-item { display: flex; gap: 16rpx; padding: 12rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.goods-item:last-child { border-bottom: none; }
.goods-image { width: 140rpx; height: 140rpx; border-radius: 8rpx; flex-shrink: 0; }
.goods-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.goods-name { font-size: 26rpx; color: #333; }
.goods-sku { font-size: 22rpx; color: #999; }
.goods-bottom { display: flex; justify-content: space-between; }
.goods-price { font-size: 26rpx; color: #333; }
.goods-qty { font-size: 24rpx; color: #999; }
.price-section { background: #fff; padding: 24rpx; margin-bottom: 16rpx; }
.price-item { display: flex; justify-content: space-between; padding: 8rpx 0; font-size: 26rpx; color: #666; }
.price-item.total { border-top: 1rpx solid #f0f0f0; margin-top: 12rpx; padding-top: 16rpx; }
.total-price { color: #ff6b35; font-weight: bold; font-size: 30rpx; }
.discount { color: #ff6b35; }
.info-section { background: #fff; padding: 24rpx; }
.info-item { display: flex; align-items: center; padding: 8rpx 0; font-size: 24rpx; }
.info-label { color: #999; width: 140rpx; flex-shrink: 0; }
.info-value { flex: 1; color: #333; }
.copy-btn { color: #ff6b35; border: 1rpx solid #ff6b35; padding: 4rpx 16rpx; border-radius: 20rpx; font-size: 20rpx; margin-left: 12rpx; }
.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; height: 100rpx; background: #fff; display: flex; align-items: center; justify-content: flex-end; gap: 16rpx; padding: 0 24rpx; border-top: 1rpx solid #eee; z-index: 100; }
.action-btn { padding: 14rpx 40rpx; border: 1rpx solid #ddd; border-radius: 36rpx; font-size: 26rpx; color: #666; }
.action-btn.primary { border-color: #ff6b35; color: #ff6b35; background: #fff5f0; }
</style>