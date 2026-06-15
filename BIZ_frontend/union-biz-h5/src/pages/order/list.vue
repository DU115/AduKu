<template>
  <view class="order-list-page">
    <!-- Tab切换 -->
    <view class="tab-bar">
      <view class="tab-item" :class="{ active: currentTab === -1 }" @click="switchTab(-1)">
        <text>全部</text>
      </view>
      <view class="tab-item" :class="{ active: currentTab === 0 }" @click="switchTab(0)">
        <text>待付款</text>
      </view>
      <view class="tab-item" :class="{ active: currentTab === 1 }" @click="switchTab(1)">
        <text>待发货</text>
      </view>
      <view class="tab-item" :class="{ active: currentTab === 2 }" @click="switchTab(2)">
        <text>待收货</text>
      </view>
      <view class="tab-item" :class="{ active: currentTab === 3 }" @click="switchTab(3)">
        <text>待评价</text>
      </view>
    </view>

    <!-- 订单列表 -->
    <view class="order-list">
      <view class="order-card" v-for="order in orderList" :key="order.id" @click="goDetail(order.id)">
        <view class="order-header">
          <text class="order-no">订单号：{{ order.orderNo }}</text>
          <text class="order-status" :class="'status-' + order.status">{{ statusText(order.status) }}</text>
        </view>
        <view class="order-goods" v-if="order.orderProducts">
          <view class="goods-item" v-for="(goods, gIdx) in order.orderProducts" :key="gIdx">
            <image :src="goods.image" mode="aspectFill" class="goods-image" />
            <view class="goods-info">
              <text class="goods-name">{{ goods.productName }}</text>
              <view class="goods-bottom">
                <text class="goods-price">¥{{ goods.price }}</text>
                <text class="goods-qty">x{{ goods.num || goods.quantity }}</text>
              </view>
            </view>
          </view>
          <view v-if="!order.orderProducts" class="goods-item">
            <view class="goods-info">
              <text class="goods-name">共{{ order.totalNum || 0 }}件商品</text>
            </view>
          </view>
        </view>
        <view class="order-footer">
          <text class="order-total">合计: <text class="total-price">¥{{ order.payPrice || order.totalPrice }}</text></text>
          <view class="order-actions">
            <view v-if="order.status === 0" class="action-btn primary" @click.stop="payOrder(order)">去付款</view>
            <view v-if="order.status === 0" class="action-btn" @click.stop="cancelOrd(order)">取消</view>
            <view v-if="order.status === 1 || order.status === 2" class="action-btn" @click.stop="refundOrd(order)">申请退款</view>
            <view v-if="order.status === 2" class="action-btn primary" @click.stop="confirmOrd(order)">确认收货</view>
            <view v-if="order.status === 3" class="action-btn primary" @click.stop="goComment(order)">去评价</view>
            <view v-if="order.status === 6 || order.status === 7" class="action-btn" @click.stop="goDetail(order.id)">查看详情</view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="orderList.length === 0 && !loading" class="empty-state">
      <text class="empty-text">暂无订单</text>
    </view>
    <view v-if="loading" class="loading-more"><text>加载中...</text></view>
    <view v-if="noMore && orderList.length > 0" class="no-more"><text>—— 已经到底了 ——</text></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onReachBottom } from '@dcloudio/uni-app'
import { getOrderList, getOrderDetail, cancelOrder, confirmOrder } from '@/api/order'

const currentTab = ref(-1)
const orderList = ref([])
const loading = ref(false)
const noMore = ref(false)
const pageNum = ref(1)

const statusText = (status) => {
  const map = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '待评价', 4: '已完成', 5: '已取消', 6: '退款中', 7: '已退款' }
  return map[status] || '未知'
}

const switchTab = (tab) => {
  currentTab.value = tab
  pageNum.value = 1
  noMore.value = false
  orderList.value = []
  loadOrders()
}

const loadOrders = async () => {
  if (loading.value || noMore.value) return
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: 10 }
    if (currentTab.value >= 0) params.status = currentTab.value
    const res = await getOrderList(params)
    if (res.code === 200) {
      const records = res.data.records || []
      if (pageNum.value === 1) {
        orderList.value = records
      } else {
        orderList.value = [...orderList.value, ...records]
      }
      if (records.length < 10) noMore.value = true
      pageNum.value++
    }
  } catch (e) {} finally {
    loading.value = false
  }
}

const goDetail = (id) => uni.navigateTo({ url: `/pages/order/detail?id=${id}` })

const payOrder = (order) => {
  uni.navigateTo({ url: `/pages/order/pay?orderId=${order.id}&totalPrice=${order.payPrice || order.totalPrice}` })
}

const cancelOrd = (order) => {
  uni.showModal({
    title: '提示', content: '确定取消订单吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await cancelOrder(order.id)
          uni.showToast({ title: '已取消', icon: 'success' })
          order.status = 5
        } catch (e) {}
      }
    }
  })
}

// 申请退款 - 跳转到详情页的退款弹窗
const refundOrd = (order) => {
  uni.navigateTo({ url: `/pages/order/detail?id=${order.id}` })
}

const goComment = async (order) => {
  try {
    const res = await getOrderDetail(order.id)
    if (res.code === 200) {
      const products = res.data.products || res.data.orderProducts || []
      if (products.length > 0) {
        uni.navigateTo({
          url: `/pages/comment/submit?productId=${products[0].productId}&orderId=${order.id}`
        })
        return
      }
    }
  } catch (e) {}
  uni.showToast({ title: '暂无可评价商品', icon: 'none' })
}

const confirmOrd = (order) => {
  uni.showModal({
    title: '提示', content: '确定已收到商品吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await confirmOrder(order.id)
          uni.showToast({ title: '已确认收货', icon: 'success' })
          order.status = 3
        } catch (e) {}
      }
    }
  })
}

onLoad((options) => {
  if (options.status) currentTab.value = parseInt(options.status)
  if (currentTab.value === -1) currentTab.value = -1
  loadOrders()
})

onReachBottom(() => loadOrders())
</script>

<style scoped>
.order-list-page { background: #f5f5f5; min-height: 100vh; }
.tab-bar { display: flex; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.tab-item { flex: 1; text-align: center; padding: 24rpx 0; font-size: 26rpx; color: #666; position: relative; }
.tab-item.active { color: #ff6b35; font-weight: bold; }
.tab-item.active::after { content: ''; position: absolute; bottom: 0; left: 30%; right: 30%; height: 4rpx; background: #ff6b35; border-radius: 2rpx; }
.order-card { background: #fff; margin: 16rpx; border-radius: 16rpx; overflow: hidden; }
.order-header { display: flex; justify-content: space-between; align-items: center; padding: 20rpx 24rpx; border-bottom: 1rpx solid #f5f5f5; }
.order-no { font-size: 24rpx; color: #999; }
.order-status { font-size: 24rpx; font-weight: bold; }
.status-0 { color: #ff6b35; }
.status-1, .status-2 { color: #1890ff; }
.status-3 { color: #52c41a; }
.status-4 { color: #999; }
.status-5 { color: #999; }
.status-6, .status-7 { color: #ff4d4f; }
.order-goods { padding: 16rpx 24rpx; }
.goods-item { display: flex; gap: 16rpx; padding: 8rpx 0; }
.goods-image { width: 140rpx; height: 140rpx; border-radius: 8rpx; flex-shrink: 0; }
.goods-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.goods-name { font-size: 26rpx; color: #333; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.goods-bottom { display: flex; justify-content: space-between; align-items: center; }
.goods-price { font-size: 26rpx; color: #333; }
.goods-qty { font-size: 24rpx; color: #999; }
.order-footer { display: flex; justify-content: space-between; align-items: center; padding: 20rpx 24rpx; border-top: 1rpx solid #f5f5f5; }
.order-total { font-size: 26rpx; color: #333; }
.total-price { color: #ff6b35; font-weight: bold; font-size: 28rpx; }
.order-actions { display: flex; gap: 16rpx; }
.action-btn { padding: 10rpx 28rpx; border: 1rpx solid #ddd; border-radius: 30rpx; font-size: 24rpx; color: #666; }
.action-btn.primary { border-color: #ff6b35; color: #ff6b35; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
.loading-more, .no-more { text-align: center; padding: 30rpx 0; font-size: 24rpx; color: #999; }
</style>