<template>
  <view class="cart-page">
    <!-- 顶部导航栏 -->
    <view class="cart-header">
      <view class="header-left">
        <text class="header-title">购物车</text>
        <text class="header-count" v-if="cartList.length > 0">({{ cartList.length }})</text>
      </view>
      <view class="header-right" @click="toggleEditMode" v-if="cartList.length > 0">
        <text class="edit-btn">{{ isEditMode ? '完成' : '管理' }}</text>
      </view>
    </view>

    <!-- 空购物车 -->
    <view v-if="cartList.length === 0 && !loading" class="empty-cart">
      <image src="/static/images/empty-cart.png" class="empty-image" mode="aspectFit" v-if="false" />
      <text class="empty-icon">🛒</text>
      <text class="empty-text">购物车空空如也</text>
      <text class="empty-sub">快去挑选心仪的商品吧~</text>
      <view class="empty-btn" @click="goHome">去逛逛</view>
    </view>

    <!-- 购物车列表 -->
    <view v-else class="cart-content">
      <!-- 购物车项 -->
      <view class="cart-item" v-for="(item, index) in cartList" :key="item.id" @touchstart="touchStart($event, index)" @touchmove="touchMove($event, index)" @touchend="touchEnd(index)">
        <view class="item-main">
          <!-- 勾选框 -->
          <view class="item-check" @click="toggleCheck(item)">
            <view class="check-icon" :class="{ checked: item.checked === 1 }">
              <text v-if="item.checked === 1" class="check-mark">✓</text>
            </view>
          </view>
          <!-- 商品图片 -->
          <image :src="item.productImage" mode="aspectFill" class="item-image" @click="goDetail(item.productId)" />
          <!-- 商品信息 -->
          <view class="item-info">
            <text class="item-name" @click="goDetail(item.productId)">{{ item.productName }}</text>
            <text class="item-sku" v-if="item.skuInfo">{{ item.skuInfo }}</text>
            <view class="item-bottom">
              <text class="item-price">
                <text class="price-symbol">¥</text>{{ item.price }}
              </text>
              <view class="item-quantity">
                <view class="qty-btn minus" :class="{ disabled: item.num <= 0 }" @click="changeQty(item, -1)">
                  <text class="qty-icon">-</text>
                </view>
                <text class="qty-num">{{ item.num }}</text>
                <view class="qty-btn plus" @click="changeQty(item, 1)">
                  <text class="qty-icon">+</text>
                </view>
              </view>
            </view>
          </view>
        </view>
        <!-- 左滑删除 -->
        <view class="item-delete-action" :style="{ transform: `translateX(${item._slideX || 0}rpx)` }">
          <view class="delete-btn" @click="deleteItem(item)">
            <text class="delete-text">删除</text>
          </view>
        </view>
      </view>

      <!-- 猜你喜欢提示 -->
      <view class="recommend-tip" v-if="cartList.length > 0">
        <view class="recommend-line"></view>
        <text class="recommend-text">—— 以下商品你可能还喜欢 ——</text>
        <view class="recommend-line"></view>
      </view>
    </view>

    <!-- 底部操作栏 -->
    <view class="cart-footer" v-if="cartList.length > 0">
      <!-- 全选 -->
      <view class="footer-left" @click="toggleAll">
        <view class="check-icon" :class="{ checked: isAllChecked }">
          <text v-if="isAllChecked" class="check-mark">✓</text>
        </view>
        <text class="all-text">全选</text>
      </view>

      <!-- 普通模式：结算 -->
      <view class="footer-right" v-if="!isEditMode">
        <view class="total-section">
          <text class="total-label">合计：</text>
          <text class="total-price">
            <text class="price-symbol">¥</text>{{ totalPrice }}
          </text>
        </view>
        <view class="settle-btn" :class="{ disabled: checkedCount === 0 }" @click="goConfirm">
          <text class="settle-text">结算</text>
          <text class="settle-count" v-if="checkedCount > 0">({{ checkedCount }})</text>
        </view>
      </view>

      <!-- 编辑模式：删除/清空 -->
      <view class="footer-right" v-else>
        <view class="edit-actions">
          <view class="delete-checked-btn" @click="deleteChecked" v-if="checkedCount > 0">
            <text class="delete-checked-text">删除({{ checkedCount }})</text>
          </view>
          <view class="clear-all-btn" @click="clearAllCart">
            <text class="clear-all-text">清空购物车</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getCartList, updateCartNum, deleteCartItem, checkCart, clearCart } from '@/api/cart'
import { useCartStore } from '@/stores/cart'

const cartStore = useCartStore()
const cartList = ref([])
const loading = ref(false)
const isEditMode = ref(false)
const isClearing = ref(false)
const isDeleting = ref(false)
const touchStartX = ref(0)

const isAllChecked = computed(() => cartList.value.length > 0 && cartList.value.every(i => i.checked === 1))
const totalPrice = computed(() => {
  return cartList.value
    .filter(i => i.checked === 1)
    .reduce((sum, i) => sum + Number(i.price) * i.num, 0)
    .toFixed(2)
})
const checkedCount = computed(() => cartList.value.filter(i => i.checked === 1).reduce((sum, i) => sum + i.num, 0))

// 加载购物车
const loadCart = async () => {
  loading.value = true
  try {
    const res = await getCartList()
    if (res.code === 200) {
      cartList.value = (res.data || []).map(item => ({ ...item, _slideX: 0 }))
      cartStore.setCount(cartList.value.reduce((sum, i) => sum + i.num, 0))
    }
  } catch (e) {
    console.error('加载购物车失败', e)
  } finally {
    loading.value = false
  }
}

// 切换编辑模式
const toggleEditMode = () => {
  isEditMode.value = !isEditMode.value
  // 退出编辑模式时重置滑动状态
  if (!isEditMode.value) {
    cartList.value.forEach(item => { item._slideX = 0 })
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
    cartList.value.forEach(i => { i.checked = newChecked })
  } catch (e) {}
}

// 修改数量
const changeQty = async (item, delta) => {
  const newNum = item.num + delta
  if (newNum < 0) return
  // 数量减到0时，自动删除该商品
  if (newNum === 0) {
    try {
      await deleteCartItem(item.id)
      cartList.value = cartList.value.filter(i => i.id !== item.id)
      cartStore.setCount(cartList.value.reduce((sum, i) => sum + i.num, 0))
      uni.showToast({ title: '已移除', icon: 'success' })
    } catch (e) {
      console.error('删除失败', e)
    }
    return
  }
  try {
    await updateCartNum({ cartId: item.id, num: newNum })
    item.num = newNum
    cartStore.setCount(cartList.value.reduce((sum, i) => sum + i.num, 0))
  } catch (e) {}
}

// 左滑手势
const touchStart = (e, index) => {
  touchStartX.value = e.touches[0].clientX
}
const touchMove = (e, index) => {
  const deltaX = e.touches[0].clientX - touchStartX.value
  if (deltaX < -30) {
    cartList.value[index]._slideX = -150
  } else if (deltaX > 30) {
    cartList.value[index]._slideX = 0
  }
}
const touchEnd = (index) => {
  // 保持当前滑动状态
}

// 删除单个购物车项
const deleteItem = (item) => {
  uni.showModal({
    title: '提示',
    content: '确定删除该商品吗？',
    confirmColor: '#ff6b35',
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

// 删除选中的商品
const deleteChecked = () => {
  const checkedItems = cartList.value.filter(i => i.checked === 1)
  if (checkedItems.length === 0) return
  if (isDeleting.value) return
  uni.showModal({
    title: '提示',
    content: `确定删除选中的${checkedItems.length}件商品吗？`,
    confirmColor: '#ff6b35',
    success: async (res) => {
      if (res.confirm) {
        isDeleting.value = true
        try {
          await Promise.all(checkedItems.map(item => deleteCartItem(item.id)))
          const deletedNum = checkedItems.reduce((sum, i) => sum + i.num, 0)
          cartList.value = cartList.value.filter(i => i.checked !== 1)
          cartStore.decrement(deletedNum)
          uni.showToast({ title: '已删除', icon: 'success' })
        } catch (e) {
          console.error('删除失败', e)
          // 删除部分失败时重新加载列表
          loadCart()
        } finally {
          isDeleting.value = false
        }
      }
    }
  })
}

// 清空购物车
const clearAllCart = () => {
  if (isClearing.value) return
  uni.showModal({
    title: '提示',
    content: '确定清空购物车吗？此操作不可恢复',
    confirmColor: '#ff6b35',
    success: async (res) => {
      if (res.confirm) {
        isClearing.value = true
        try {
          await clearCart()
          cartList.value = []
          cartStore.setCount(0)
          isEditMode.value = false
          uni.showToast({ title: '已清空', icon: 'success' })
        } catch (e) {
          console.error('清空购物车失败', e)
        } finally {
          isClearing.value = false
        }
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
.cart-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 230rpx;
}

/* 顶部导航栏 */
.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30rpx;
  height: 88rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}
.header-left {
  display: flex;
  align-items: center;
}
.header-title {
  font-size: 34rpx;
  color: #333;
  font-weight: bold;
}
.header-count {
  font-size: 28rpx;
  color: #999;
  margin-left: 8rpx;
}
.header-right {
  padding: 10rpx 0;
}
.edit-btn {
  font-size: 28rpx;
  color: #ff6b35;
}

/* 空购物车 */
.empty-cart {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}
.empty-icon {
  font-size: 140rpx;
}
.empty-text {
  font-size: 32rpx;
  color: #333;
  margin-top: 30rpx;
  font-weight: bold;
}
.empty-sub {
  font-size: 26rpx;
  color: #999;
  margin-top: 12rpx;
}
.empty-btn {
  margin-top: 40rpx;
  padding: 20rpx 80rpx;
  background: linear-gradient(135deg, #ff6b35, #ff8c5a);
  color: #fff;
  border-radius: 44rpx;
  font-size: 30rpx;
}

/* 购物车内容 */
.cart-content {
  padding: 16rpx;
}

/* 购物车项 */
.cart-item {
  position: relative;
  margin-bottom: 16rpx;
  overflow: hidden;
  border-radius: 16rpx;
}
.item-main {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 20rpx;
  position: relative;
  z-index: 1;
}
.item-check {
  padding: 10rpx 16rpx 10rpx 0;
  flex-shrink: 0;
}
.check-icon {
  width: 44rpx;
  height: 44rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}
.check-icon.checked {
  background: linear-gradient(135deg, #ff6b35, #ff8c5a);
  border-color: #ff6b35;
}
.check-mark {
  color: #fff;
  font-size: 24rpx;
  font-weight: bold;
}
.item-image {
  width: 180rpx;
  height: 180rpx;
  border-radius: 12rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
  background: #f5f5f5;
}
.item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 180rpx;
}
.item-name {
  font-size: 26rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}
.item-sku {
  font-size: 22rpx;
  color: #999;
  background: #f7f7f7;
  padding: 4rpx 12rpx;
  border-radius: 4rpx;
  margin-top: 8rpx;
  display: inline-block;
  align-self: flex-start;
}
.item-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}
.item-price {
  font-size: 32rpx;
  color: #ff6b35;
  font-weight: bold;
}
.price-symbol {
  font-size: 22rpx;
}
.item-quantity {
  display: flex;
  align-items: center;
  background: #f7f7f7;
  border-radius: 28rpx;
  height: 52rpx;
}
.qty-btn {
  width: 52rpx;
  height: 52rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.qty-btn.minus {
  border-radius: 28rpx 0 0 28rpx;
}
.qty-btn.plus {
  border-radius: 0 28rpx 28rpx 0;
}
.qty-btn.disabled {
  opacity: 0.4;
}
.qty-icon {
  font-size: 32rpx;
  color: #333;
  line-height: 1;
}
.qty-num {
  width: 60rpx;
  text-align: center;
  font-size: 26rpx;
  color: #333;
  font-weight: bold;
}

/* 左滑删除 */
.item-delete-action {
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 150rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 0;
  transition: transform 0.2s ease;
}
.delete-btn {
  width: 150rpx;
  height: 100%;
  background: #ff4d4f;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 0 16rpx 16rpx 0;
}
.delete-text {
  color: #fff;
  font-size: 28rpx;
}

/* 推荐提示 */
.recommend-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx 0;
  gap: 16rpx;
}
.recommend-line {
  width: 60rpx;
  height: 2rpx;
  background: #ddd;
}
.recommend-text {
  font-size: 24rpx;
  color: #999;
}

/* 底部操作栏 */
.cart-footer {
  position: fixed;
  bottom: 50px;
  left: 0;
  right: 0;
  height: 110rpx;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24rpx;
  padding-bottom: env(safe-area-inset-bottom);
  border-top: 1rpx solid #f0f0f0;
  z-index: 100;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
}
.footer-left {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 10rpx 0;
}
.all-text {
  font-size: 28rpx;
  color: #333;
}
.footer-right {
  display: flex;
  align-items: center;
}
.total-section {
  display: flex;
  align-items: baseline;
  margin-right: 20rpx;
}
.total-label {
  font-size: 26rpx;
  color: #333;
}
.total-price {
  font-size: 36rpx;
  color: #ff6b35;
  font-weight: bold;
}
.settle-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 40rpx;
  height: 72rpx;
  background: linear-gradient(135deg, #ff6b35, #ff8c5a);
  border-radius: 36rpx;
  min-width: 160rpx;
}
.settle-btn.disabled {
  opacity: 0.5;
}
.settle-text {
  color: #fff;
  font-size: 30rpx;
  font-weight: bold;
}
.settle-count {
  color: #fff;
  font-size: 24rpx;
  margin-left: 4rpx;
}

/* 编辑模式按钮 */
.edit-actions {
  display: flex;
  align-items: center;
  gap: 20rpx;
}
.delete-checked-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 30rpx;
  height: 68rpx;
  background: #ff4d4f;
  border-radius: 34rpx;
}
.delete-checked-text {
  color: #fff;
  font-size: 26rpx;
}
.clear-all-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 30rpx;
  height: 68rpx;
  border: 1rpx solid #ddd;
  border-radius: 34rpx;
}
.clear-all-text {
  color: #666;
  font-size: 26rpx;
}
</style>