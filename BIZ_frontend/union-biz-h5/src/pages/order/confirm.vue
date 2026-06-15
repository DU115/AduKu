<template>
  <view class="confirm-page">
    <!-- 收货地址 -->
    <view class="address-section" @click="selectAddress">
      <view v-if="address" class="address-info">
        <view class="address-top">
          <text class="address-name">{{ address.realName }}</text>
          <text class="address-phone">{{ address.phone }}</text>
          <text v-if="address.isDefault === 1" class="default-tag">默认</text>
        </view>
        <text class="address-detail">{{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}</text>
      </view>
      <view v-else class="no-address">
        <text class="no-address-text">请选择收货地址</text>
      </view>
      <uni-icons type="right" size="16" color="#999"></uni-icons>
    </view>

    <!-- 商品清单 -->
    <view class="goods-section">
      <view class="goods-item" v-for="item in cartList" :key="item.id">
        <image :src="item.productImage" mode="aspectFill" class="goods-image" />
        <view class="goods-info">
          <text class="goods-name">{{ item.productName }}</text>
          <text class="goods-sku" v-if="item.skuInfo">{{ item.skuInfo }}</text>
          <view class="goods-bottom">
            <text class="goods-price">¥{{ item.price }}</text>
            <text class="goods-qty">x{{ item.num }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 优惠券 -->
    <view class="coupon-section" @click="showCouponPicker = true">
      <text class="section-label">优惠券</text>
      <text class="coupon-text" v-if="selectedCoupon">-¥{{ couponDiscount }}</text>
      <text class="coupon-text no-coupon" v-else>暂无可用</text>
      <uni-icons type="right" size="16" color="#999"></uni-icons>
    </view>

    <!-- 积分抵扣 -->
    <view class="integral-section">
      <view class="integral-left">
        <text class="section-label">积分抵扣</text>
        <text class="integral-info">可用{{ userIntegral }}积分，抵¥{{ integralDeduct }}</text>
      </view>
      <switch :checked="useIntegral" @change="useIntegral = $event.detail.value" color="#ff6b35" />
    </view>

    <!-- 运费 -->
    <view class="freight-section">
      <text class="section-label">运费</text>
      <text class="freight-text">{{ computedFreight > 0 ? '¥' + computedFreight : '免运费' }}</text>
    </view>

    <!-- 备注 -->
    <view class="remark-section">
      <text class="section-label">订单备注</text>
      <input class="remark-input" v-model="remark" placeholder="选填，请先与商家协商" maxlength="100" />
    </view>

    <!-- 价格汇总 -->
    <view class="total-section">
      <view class="total-item">
        <text>商品金额</text>
        <text>¥{{ goodsTotal }}</text>
      </view>
      <view class="total-item" v-if="couponDiscount > 0">
        <text>优惠券</text>
        <text class="discount">-¥{{ couponDiscount }}</text>
      </view>
      <view class="total-item" v-if="integralDeduct > 0">
        <text>积分抵扣</text>
        <text class="discount">-¥{{ integralDeduct }}</text>
      </view>
      <view class="total-item">
        <text>运费</text>
        <text>{{ computedFreight > 0 ? '¥' + computedFreight : '免运费' }}</text>
      </view>
    </view>

    <!-- 底部提交栏 -->
    <view class="submit-bar">
      <view class="submit-left">
        <text class="pay-label">需付：</text>
        <text class="pay-price">¥{{ payTotal }}</text>
      </view>
      <view class="submit-btn" @click="submitOrder">提交订单</view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getCartList } from '@/api/cart'
import { getAddressList } from '@/api/address'
import { createOrder } from '@/api/order'
import { useCartStore } from '@/stores/cart'

const cartStore = useCartStore()
const cartList = ref([])
const address = ref(null)
const remark = ref('')
const submitting = ref(false)
const useIntegral = ref(false)
const userIntegral = ref(1000)
const selectedCoupon = ref(null)
const couponDiscount = ref(0)
const showCouponPicker = ref(false)

const goodsTotal = computed(() => cartList.value.reduce((sum, i) => sum + Number(i.price) * i.num, 0))
const integralDeduct = computed(() => useIntegral.value ? Math.floor(userIntegral.value / 100) * 1 : 0)
const computedFreight = computed(() => goodsTotal.value >= 99 ? 0 : 10)
const payTotal = computed(() => {
  let total = goodsTotal.value - couponDiscount.value - integralDeduct.value + computedFreight.value
  if (total < 0) total = 0
  return total.toFixed(2)
})

// 加载购物车选中商品
const loadCart = async () => {
  try {
    const res = await getCartList()
    if (res.code === 200) {
      cartList.value = (res.data || []).filter(i => i.checked === 1)
    }
  } catch (e) {}
}

// 加载默认地址
const loadAddress = async () => {
  try {
    const res = await getAddressList()
    if (res.code === 200) {
      const list = res.data || []
      address.value = list.find(i => i.isDefault === 1) || list[0] || null
    }
  } catch (e) {}
}

// 选择地址
const selectAddress = () => {
  uni.navigateTo({
    url: '/pages/address/address?select=1',
    events: {
      selectAddress(data) {
        address.value = data
      }
    }
  })
}

// 提交订单
const submitOrder = async () => {
  if (submitting.value) return
  if (!address.value) {
    uni.showToast({ title: '请选择收货地址', icon: 'none' })
    return
  }
  if (cartList.value.length === 0) {
    uni.showToast({ title: '购物车为空', icon: 'none' })
    return
  }
  submitting.value = true
  uni.showLoading({ title: '提交中...' })
  try {
    const res = await createOrder({
      addressId: address.value.id,
      couponId: selectedCoupon.value?.id || null,
      couponDiscount: couponDiscount.value,
      useIntegral: useIntegral.value ? userIntegral.value : 0,
      remark: remark.value
    })
    if (res.code === 200) {
      // 订单创建成功，后端已清理已下单的购物车项，同步前端购物车Store
      const orderedNum = cartList.value.reduce((sum, i) => sum + i.num, 0)
      cartStore.decrement(orderedNum)
      uni.hideLoading()
      uni.redirectTo({ url: `/pages/order/pay?orderId=${res.data.id}&totalPrice=${res.data.payPrice || payTotal.value}` })
    }
  } catch (e) {
    uni.hideLoading()
    console.error('创建订单失败', e)
  } finally {
    submitting.value = false
  }
}

onLoad(() => {
  loadCart()
  loadAddress()
})
</script>

<style scoped>
.confirm-page { background: #f5f5f5; min-height: 100vh; padding-bottom: 120rpx; }
.address-section { display: flex; align-items: center; background: #fff; padding: 24rpx; margin-bottom: 16rpx; gap: 16rpx; }
.address-info { flex: 1; }
.address-top { display: flex; align-items: center; gap: 16rpx; margin-bottom: 8rpx; }
.address-name { font-size: 28rpx; font-weight: bold; color: #333; }
.address-phone { font-size: 26rpx; color: #666; }
.default-tag { font-size: 20rpx; color: #ff6b35; border: 1rpx solid #ff6b35; padding: 2rpx 8rpx; border-radius: 4rpx; }
.address-detail { font-size: 26rpx; color: #666; line-height: 1.4; }
.no-address { flex: 1; }
.no-address-text { font-size: 28rpx; color: #999; }
.goods-section { background: #fff; padding: 24rpx; margin-bottom: 16rpx; }
.goods-item { display: flex; gap: 16rpx; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.goods-item:last-child { border-bottom: none; }
.goods-image { width: 160rpx; height: 160rpx; border-radius: 12rpx; flex-shrink: 0; }
.goods-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.goods-name { font-size: 26rpx; color: #333; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.goods-sku { font-size: 22rpx; color: #999; }
.goods-bottom { display: flex; justify-content: space-between; align-items: center; }
.goods-price { font-size: 28rpx; color: #ff6b35; font-weight: bold; }
.goods-qty { font-size: 24rpx; color: #999; }
.coupon-section, .freight-section, .remark-section { display: flex; align-items: center; background: #fff; padding: 24rpx; margin-bottom: 2rpx; }
.section-label { font-size: 28rpx; color: #333; margin-right: 16rpx; }
.coupon-text { flex: 1; font-size: 26rpx; color: #ff6b35; text-align: right; }
.coupon-text.no-coupon { color: #999; }
.integral-section { display: flex; align-items: center; justify-content: space-between; background: #fff; padding: 24rpx; margin-bottom: 16rpx; }
.integral-left { flex: 1; }
.integral-info { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.freight-text { flex: 1; text-align: right; font-size: 26rpx; color: #333; }
.remark-input { flex: 1; font-size: 26rpx; text-align: right; }
.total-section { background: #fff; padding: 24rpx; margin-bottom: 16rpx; }
.total-item { display: flex; justify-content: space-between; padding: 8rpx 0; font-size: 26rpx; color: #666; }
.discount { color: #ff6b35; }
.submit-bar { position: fixed; bottom: 0; left: 0; right: 0; height: 100rpx; background: #fff; display: flex; align-items: center; justify-content: flex-end; padding: 0 20rpx; border-top: 1rpx solid #eee; z-index: 100; }
.submit-left { margin-right: 20rpx; }
.pay-label { font-size: 26rpx; color: #333; }
.pay-price { font-size: 36rpx; color: #ff6b35; font-weight: bold; }
.submit-btn { padding: 16rpx 60rpx; background: #ff6b35; color: #fff; border-radius: 40rpx; font-size: 28rpx; }
</style>