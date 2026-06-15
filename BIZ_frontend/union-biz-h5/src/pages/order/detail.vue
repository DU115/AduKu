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
          <text class="address-name">{{ order.receiverName }}</text>
          <text class="address-phone">{{ order.receiverPhone }}</text>
        </view>
        <text class="address-detail">{{ order.receiverAddress }}</text>
      </view>
    </view>

    <!-- 商品信息 -->
    <view class="goods-section">
      <view class="goods-item" v-for="(item, idx) in orderProducts" :key="idx">
        <image :src="item.productImage || item.image" mode="aspectFill" class="goods-image" />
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
        <text class="info-value">{{ order.orderNo }}</text>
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
      <view class="info-item" v-if="order.logisticsNo">
        <text class="info-label">物流单号</text>
        <text class="info-value">{{ order.logisticsNo }}</text>
      </view>
    </view>

    <!-- 底部操作栏 -->
    <view class="bottom-bar" v-if="order.status === 0 || order.status === 1 || order.status === 2 || order.status === 3 || order.status === 6 || order.status === 7">
      <view v-if="order.status === 0" class="action-btn" @click="cancelOrd">取消订单</view>
      <view v-if="order.status === 0" class="action-btn primary" @click="payOrd">去付款</view>
      <view v-if="order.status === 1 || order.status === 2" class="action-btn" @click="showRefundModal = true">申请退款</view>
      <view v-if="order.status === 2" class="action-btn primary" @click="confirmOrd">确认收货</view>
      <view v-if="order.status === 3" class="action-btn primary" @click="goComment">去评价</view>
      <view v-if="order.status === 6" class="action-btn disabled">退款审核中</view>
      <view v-if="order.status === 7" class="action-btn disabled">已退款</view>
    </view>

    <!-- 退款弹窗 -->
    <view class="refund-mask" v-if="showRefundModal" @click.self="showRefundModal = false">
      <view class="refund-modal">
        <view class="refund-header">
          <text class="refund-title">申请退款</text>
          <text class="refund-close" @click="showRefundModal = false">✕</text>
        </view>

        <view class="refund-amount">
          <text class="refund-amount-label">退款金额</text>
          <text class="refund-amount-value">¥{{ order.payPrice }}</text>
        </view>

        <view class="refund-reasons">
          <text class="refund-reasons-label">退款原因</text>
          <view class="refund-reason-list">
            <view
              v-for="(item, idx) in reasonOptions"
              :key="idx"
              class="refund-reason-item"
              :class="{ active: selectedReason === item }"
              @click="selectedReason = item"
            >
              <text class="reason-text">{{ item }}</text>
              <view class="reason-check" v-if="selectedReason === item">✓</view>
            </view>
          </view>
        </view>

        <view class="refund-other" v-if="selectedReason === '其他原因'">
          <textarea
            class="refund-textarea"
            v-model="customReason"
            placeholder="请详细描述退款原因..."
            maxlength="200"
            :auto-height="false"
          />
          <text class="refund-textarea-count">{{ customReason.length }}/200</text>
        </view>

        <view class="refund-tip">
          <text class="refund-tip-text">退款申请提交后，库存将自动恢复</text>
        </view>

        <view class="refund-actions">
          <view class="refund-cancel-btn" @click="showRefundModal = false">取消</view>
          <view class="refund-submit-btn" @click="submitRefund">确认提交</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getOrderDetail, cancelOrder, confirmOrder, applyRefund } from '@/api/order'

const orderId = ref(null)
const order = ref({})
const orderProducts = ref([])

// 退款弹窗相关
const showRefundModal = ref(false)
const selectedReason = ref('')
const customReason = ref('')
const reasonOptions = [
  '不想要了/买错了',
  '商品质量问题',
  '商品与描述不符',
  '收到商品损坏',
  '其他原因'
]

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
  uni.setClipboardData({ data: order.value.orderNo })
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

// 提交退款
const submitRefund = async () => {
  if (!selectedReason.value) {
    uni.showToast({ title: '请选择退款原因', icon: 'none' })
    return
  }
  let reason = selectedReason.value
  if (reason === '其他原因') {
    if (!customReason.value.trim()) {
      uni.showToast({ title: '请填写退款原因', icon: 'none' })
      return
    }
    reason = customReason.value.trim()
  }
  try {
    await applyRefund(orderId.value, { reason })
    showRefundModal.value = false
    selectedReason.value = ''
    customReason.value = ''
    uni.showToast({ title: '退款申请已提交', icon: 'success' })
    loadDetail()
  } catch (e) {
    console.error('退款申请失败', e)
  }
}

const payOrd = () => {
  uni.navigateTo({ url: `/pages/order/pay?orderId=${order.value.id}&totalPrice=${order.value.payPrice}` })
}

const goComment = () => {
  if (orderProducts.value.length > 0) {
    const firstProduct = orderProducts.value[0]
    uni.navigateTo({
      url: `/pages/comment/submit?productId=${firstProduct.productId || firstProduct.id}&orderId=${order.value.id}`
    })
  } else {
    uni.showToast({ title: '暂无可评价商品', icon: 'none' })
  }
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
.action-btn.disabled { opacity: 0.5; pointer-events: none; }

/* 退款弹窗 */
.refund-mask {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 200;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}
.refund-modal {
  width: 100%;
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  padding: 0 0 env(safe-area-inset-bottom) 0;
  max-height: 85vh;
  overflow-y: auto;
}
.refund-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx 32rpx 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.refund-title { font-size: 34rpx; font-weight: bold; color: #333; }
.refund-close { font-size: 36rpx; color: #999; padding: 10rpx; }
.refund-amount {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 32rpx;
  background: #fff8f5;
  margin: 0 32rpx;
  margin-top: 24rpx;
  border-radius: 16rpx;
}
.refund-amount-label { font-size: 28rpx; color: #666; }
.refund-amount-value { font-size: 40rpx; font-weight: bold; color: #ff6b35; }
.refund-reasons { padding: 24rpx 32rpx 0; }
.refund-reasons-label { font-size: 28rpx; color: #333; font-weight: bold; display: block; margin-bottom: 20rpx; }
.refund-reason-list { display: flex; flex-direction: column; gap: 16rpx; }
.refund-reason-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 28rpx;
  background: #f7f7f7;
  border-radius: 16rpx;
  border: 2rpx solid transparent;
  transition: all 0.2s;
}
.refund-reason-item.active {
  background: #fff5f0;
  border-color: #ff6b35;
}
.reason-text { font-size: 28rpx; color: #333; }
.reason-check {
  width: 40rpx;
  height: 40rpx;
  background: #ff6b35;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: bold;
}
.refund-other { padding: 20rpx 32rpx 0; position: relative; }
.refund-textarea {
  width: 100%;
  height: 160rpx;
  background: #f7f7f7;
  border-radius: 16rpx;
  padding: 20rpx;
  font-size: 28rpx;
  color: #333;
  box-sizing: border-box;
}
.refund-textarea-count {
  position: absolute;
  right: 48rpx;
  bottom: 16rpx;
  font-size: 22rpx;
  color: #ccc;
}
.refund-tip { padding: 20rpx 32rpx; }
.refund-tip-text { font-size: 22rpx; color: #999; }
.refund-actions {
  display: flex;
  gap: 20rpx;
  padding: 20rpx 32rpx 28rpx;
}
.refund-cancel-btn {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  border: 1rpx solid #ddd;
  border-radius: 44rpx;
  font-size: 30rpx;
  color: #666;
}
.refund-submit-btn {
  flex: 2;
  text-align: center;
  padding: 24rpx 0;
  background: linear-gradient(135deg, #ff6b35, #ff8c5a);
  border-radius: 44rpx;
  font-size: 30rpx;
  color: #fff;
  font-weight: bold;
}
</style>