<template>
  <view class="cart-page">
    <view class="cart-header">
      <text class="header-title">购物车</text>
    </view>
    <view v-if="cartList.length === 0 && !loading" class="empty-cart">
      <text class="empty-icon">🛒</text>
      <text class="empty-text">购物车空空如也</text>
      <view class="empty-btn" @click="goHome">去逛逛</view>
    </view>
    <view v-else class="cart-list">
      <view class="cart-item" v-for="(item, index) in cartList" :key="item.id">
        <view class="item-check" :class="{ checked: item.checked === 1 }" @click="toggleCheck(item)"></view>
        <image :src="item.image" mode="aspectFill" class="item-image" @click="goDetail(item.productId)" />
        <view class="item-info">
          <text class="item-name">{{ item.productName }}</text>
          <text class="item-sku" v-if="item.skuInfo">{{ item.skuInfo }}</text>
          <view class="item-bottom">
            <text class="item-price">¥{{ item.price }}</text>
            <view class="item-quantity">
              <view class="qty-btn" @click="changeQty(item, -1)">-</view>
              <text class="qty-num">{{ item.num }}</text>
              <view class="qty-btn" @click="changeQty(item, 1)">+</view>
            </view>
          </view>
        </view>
        <view class="item-delete" @click="deleteItem(item)">
          <uni-icons type="trash" size="18" color="#ccc"></uni-icons>
        </view>
      </view>
    </view>
    <view v-if="cartList.length > 0" class="cart-footer">
      <view class="footer-left">
        <view class="check-all" :class="{ checked: isAllChecked }" @click="toggleAll"></view>
        <text>全选</text>
      </view>
      <view class="footer-right">
        <text class="total-text">合计: <text class="total-price">¥{{ totalPrice }}</text></text>
        <view class="submit-btn" @click="goConfirm">去结算({{ checkedCount }})</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getCartList, updateCartNum, deleteCartItem, checkCart } from '@/api/cart'
import { useCartStore } from '@/stores/cart'

const cartStore = useCartStore()
const cartList = ref([])
const loading = ref(false)

const isAllChecked = computed(() => cartList.value.length > 0 && cartList.value.every(i => i.checked === 1))
const totalPrice = computed(() => cartList.value.filter(i => i.checked === 1).reduce((sum, i) => sum + i.price * i.num, 0).toFixed(2))
const checkedCount = computed(() => cartList.value.filter(i => i.checked === 1).reduce((sum, i) => sum + i.num, 0))

// 加载购物车
const loadCart = async () => {
  loading.value = true
  try {
    const res = await getCartList()
    if (res.code === 200) {
      cartList.value = res.data || []
      // 同步购物车数量到 Pinia store
      cartStore.setCount(cartList.value.reduce((sum, i) => sum + i.num, 0))
    }
  } catch (e) {
    console.error('加载购物车失败', e)
  } finally {
    loading.value = false
  }
}

// 勾选/取消勾选
const toggleCheck = async (item) => {
  const newChecked = item.checked === 1 ? 0 : 1
  try {
    await checkCart({ cartIds: [item.id], checked: newChecked })
    item.checked = newChecked
  } catch (e) {}
}

// 全选/取消全选
const toggleAll = async () => {
  const newChecked = isAllChecked.value ? 0 : 1
  try {
    const ids = cartList.value.map(i => i.id)
    await checkCart({ cartIds: ids, checked: newChecked })
    cartList.value.forEach(i => i.checked = newChecked)
  } catch (e) {}
}

// 修改数量
const changeQty = async (item, delta) => {
  const newNum = item.num + delta
  if (newNum < 1) return
  try {
    await updateCartNum({ cartId: item.id, num: newNum })
    item.num = newNum
  } catch (e) {}
}

// 删除购物车项
const deleteItem = (item) => {
  uni.showModal({
    title: '提示',
    content: '确定删除该商品吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await deleteCartItem(item.id)
          cartList.value = cartList.value.filter(i => i.id !== item.id)
          cartStore.decrement(item.num)
          uni.showToast({ title: '已删除', icon: 'success' })
        } catch (e) {}
      }
    }
  })
}

const goHome = () => uni.switchTab({ url: '/pages/index/index' })
const goDetail = (id) => uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
const goConfirm = () => {
  if (checkedCount.value === 0) {
    uni.showToast({ title: '请选择商品', icon: 'none' })
    return
  }
  uni.navigateTo({ url: '/pages/order/confirm' })
}

onShow(() => {
  loadCart()
})
</script>

<style scoped>
.cart-page { background: #f5f5f5; min-height: 100vh; padding-bottom: 120rpx; }
.cart-header { padding: 30rpx 20rpx; background: #ff6b35; }
.header-title { font-size: 36rpx; color: #fff; font-weight: bold; }
.empty-cart { display: flex; flex-direction: column; align-items: center; padding: 200rpx 0; }
.empty-icon { font-size: 120rpx; }
.empty-text { font-size: 28rpx; color: #999; margin: 20rpx 0; }
.empty-btn { padding: 16rpx 60rpx; background: #ff6b35; color: #fff; border-radius: 40rpx; font-size: 28rpx; }
.cart-item { display: flex; align-items: center; background: #fff; padding: 20rpx; margin-bottom: 2rpx; }
.item-check { width: 40rpx; height: 40rpx; border: 2rpx solid #ddd; border-radius: 50%; margin-right: 16rpx; flex-shrink: 0; }
.item-check.checked { background: #ff6b35; border-color: #ff6b35; }
.item-image { width: 180rpx; height: 180rpx; border-radius: 12rpx; margin-right: 16rpx; flex-shrink: 0; }
.item-info { flex: 1; min-width: 0; }
.item-name { font-size: 26rpx; color: #333; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.item-sku { font-size: 22rpx; color: #999; margin-top: 8rpx; display: block; }
.item-bottom { display: flex; justify-content: space-between; align-items: center; margin-top: 16rpx; }
.item-price { font-size: 30rpx; color: #ff6b35; font-weight: bold; }
.item-quantity { display: flex; align-items: center; }
.qty-btn { width: 48rpx; height: 48rpx; border: 1rpx solid #ddd; text-align: center; line-height: 48rpx; font-size: 28rpx; border-radius: 8rpx; }
.qty-num { width: 60rpx; text-align: center; font-size: 26rpx; }
.item-delete { padding: 10rpx; margin-left: 8rpx; flex-shrink: 0; }
.cart-footer { position: fixed; bottom: 0; left: 0; right: 0; height: 100rpx; background: #fff; display: flex; align-items: center; justify-content: space-between; padding: 0 20rpx; border-top: 1rpx solid #eee; z-index: 100; }
.footer-left { display: flex; align-items: center; gap: 12rpx; }
.check-all { width: 40rpx; height: 40rpx; border: 2rpx solid #ddd; border-radius: 50%; }
.check-all.checked { background: #ff6b35; border-color: #ff6b35; }
.footer-right { display: flex; align-items: center; gap: 20rpx; }
.total-text { font-size: 26rpx; color: #333; }
.total-price { color: #ff6b35; font-weight: bold; font-size: 30rpx; }
.submit-btn { padding: 16rpx 40rpx; background: #ff6b35; color: #fff; border-radius: 40rpx; font-size: 28rpx; }
</style>