<template>
  <view class="detail-page">
    <!-- 商品图片轮播 -->
    <swiper class="banner" indicator-dots autoplay circular :interval="3000" v-if="sliderImages.length > 0">
      <swiper-item v-for="(img, index) in sliderImages" :key="index">
        <image :src="img" mode="aspectFill" class="banner-image" @click="previewImage(index)" />
      </swiper-item>
    </swiper>

    <!-- 价格信息 -->
    <view class="price-section">
      <view class="price-row">
        <text class="price">¥{{ product.price }}</text>
        <text v-if="product.otPrice" class="original-price">¥{{ product.otPrice }}</text>
      </view>
      <view class="sales-row">
        <text class="sales">已售{{ product.sales || 0 }}件</text>
        <text class="stock">库存{{ product.stock || 0 }}件</text>
      </view>
      <text class="product-title">{{ product.storeName || product.name }}</text>
    </view>

    <!-- 规格选择 -->
    <view class="spec-section" @click="showSpecPopup = true">
      <text class="section-label">选择</text>
      <text class="spec-text">已选：{{ selectedSpec || '默认' }}</text>
      <uni-icons type="right" size="16" color="#999"></uni-icons>
    </view>

    <!-- 商品详情富文本 -->
    <view class="detail-section">
      <view class="detail-header">
        <text class="detail-title">商品详情</text>
      </view>
      <view class="detail-content">
        <rich-text :nodes="product.description || product.content || '<p>暂无详情</p>'"></rich-text>
      </view>
    </view>

    <!-- 评论区域 -->
    <view class="comment-section" v-if="commentList.length > 0">
      <view class="section-header">
        <text class="section-title">用户评价({{ commentTotal }})</text>
        <view class="section-more" @click="goCommentList">
          <text class="more-text">查看全部</text>
          <uni-icons type="right" size="14" color="#999"></uni-icons>
        </view>
      </view>
      <view class="comment-item" v-for="item in commentList" :key="item.id">
        <view class="comment-user">
          <image :src="item.avatar || '/static/avatar-default.png'" class="comment-avatar" mode="aspectFill" />
          <text class="comment-nickname">{{ item.nickname || '匿名用户' }}</text>
          <text class="comment-time">{{ item.createTime }}</text>
        </view>
        <view class="comment-stars" v-if="item.star">
          <uni-icons
            v-for="s in 5"
            :key="s"
            :type="s <= item.star ? 'star-filled' : 'star'"
            size="14"
            :color="s <= item.star ? '#ff6b35' : '#ddd'"
          />
        </view>
        <text class="comment-content">{{ item.content || item.comment }}</text>
        <view class="comment-images" v-if="item.pictures && item.pictures.length > 0">
          <image
            v-for="(pic, pIdx) in item.pictures"
            :key="pIdx"
            :src="pic"
            mode="aspectFill"
            class="comment-pic"
            @click="previewCommentImage(item.pictures, pIdx)"
          />
        </view>
      </view>
    </view>

    <!-- 底部操作栏 -->
    <view class="bottom-bar">
      <view class="bar-left">
        <view class="bar-icon" @click="goHome">
          <uni-icons type="home" size="22" color="#666"></uni-icons>
          <text class="icon-text">首页</text>
        </view>
        <view class="bar-icon" @click="toggleFavorite">
          <uni-icons :type="isFavorite ? 'heart-filled' : 'heart'" size="22" :color="isFavorite ? '#ff6b35' : '#666'"></uni-icons>
          <text class="icon-text">{{ isFavorite ? '已收藏' : '收藏' }}</text>
        </view>
      </view>
      <view class="bar-right">
        <view class="btn-cart" @click="addToCart">加入购物车</view>
        <view class="btn-buy" @click="buyNow">立即购买</view>
      </view>
    </view>

    <!-- 规格选择弹窗 -->
    <view class="popup-mask" v-if="showSpecPopup" @click="showSpecPopup = false"></view>
    <view class="spec-popup" :class="{ show: showSpecPopup }">
      <view class="popup-header">
        <image :src="product.image" mode="aspectFill" class="popup-image" />
        <view class="popup-info">
          <text class="popup-price">¥{{ product.price }}</text>
          <text class="popup-stock">库存：{{ product.stock || 0 }}</text>
        </view>
        <view class="popup-close" @click="showSpecPopup = false">
          <uni-icons type="closeempty" size="20" color="#999"></uni-icons>
        </view>
      </view>
      <view class="popup-body">
        <text class="popup-label">数量</text>
        <view class="quantity-control">
          <view class="qty-btn" @click="quantity > 1 && quantity--">-</view>
          <text class="qty-num">{{ quantity }}</text>
          <view class="qty-btn" @click="quantity++">+</view>
        </view>
      </view>
      <view class="popup-footer">
        <view class="popup-btn-cart" @click="addToCart">加入购物车</view>
        <view class="popup-btn-buy" @click="buyNow">立即购买</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getProductDetail, getProductComments, checkFavorite, addFavorite, removeFavorite } from '@/api/product'
import { addToCart as addToCartApi } from '@/api/cart'

const productId = ref(null)
const product = ref({})
const sliderImages = ref([])
const commentList = ref([])
const commentTotal = ref(0)
const isFavorite = ref(false)
const selectedSpec = ref('')
const quantity = ref(1)
const showSpecPopup = ref(false)

// 加载商品详情
const loadProduct = async () => {
  try {
    const res = await getProductDetail(productId.value)
    if (res.code === 200) {
      product.value = res.data
      // 解析轮播图（优先使用images图片集，fallback到image主图）
      if (res.data.images && res.data.images.length > 0) {
        sliderImages.value = res.data.images
      } else if (res.data.image) {
        sliderImages.value = [res.data.image]
      }
    }
  } catch (e) {
    console.error('加载商品详情失败', e)
  }
}

// 加载评论
const loadComments = async () => {
  try {
    const res = await getProductComments(productId.value, { pageNum: 1, pageSize: 3 })
    if (res.code === 200) {
      commentList.value = res.data.records || []
      commentTotal.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载评论失败', e)
  }
}

// 检查收藏状态
const checkFavStatus = async () => {
  const token = uni.getStorageSync('token')
  if (!token) return
  try {
    const res = await checkFavorite(productId.value)
    if (res.code === 200) {
      isFavorite.value = res.data.isFavorite || false
    }
  } catch (e) {}
}

// 切换收藏
const toggleFavorite = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  try {
    if (isFavorite.value) {
      await removeFavorite(productId.value)
      isFavorite.value = false
      uni.showToast({ title: '已取消收藏', icon: 'none' })
    } else {
      await addFavorite(productId.value)
      isFavorite.value = true
      uni.showToast({ title: '收藏成功', icon: 'success' })
    }
  } catch (e) {
    console.error('收藏操作失败', e)
  }
}

// 加入购物车
const addToCart = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  try {
    await addToCartApi({
      productId: productId.value,
      skuId: product.value.skuId || null,
      num: quantity.value
    })
    uni.showToast({ title: '已加入购物车', icon: 'success' })
    showSpecPopup.value = false
  } catch (e) {
    console.error('加入购物车失败', e)
  }
}

// 立即购买
const buyNow = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  // 先加购物车再跳转订单确认
  try {
    await addToCartApi({
      productId: productId.value,
      skuId: product.value.skuId || null,
      num: quantity.value
    })
    showSpecPopup.value = false
    uni.navigateTo({ url: '/pages/order/confirm?from=buyNow' })
  } catch (e) {}
}

// 预览图片
const previewImage = (index) => {
  uni.previewImage({
    current: index,
    urls: sliderImages.value
  })
}

// 跳转首页
const goHome = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

// 跳转评论列表（加载更多评论）
const goCommentList = () => {
  uni.navigateTo({ url: `/pages/comment/list?productId=${productId.value}` })
}

// 预览评论图片
const previewCommentImage = (pics, index) => {
  uni.previewImage({
    current: index,
    urls: pics
  })
}

onLoad((options) => {
  productId.value = options.id
  loadProduct()
  loadComments()
  checkFavStatus()
})
</script>

<style scoped>
.detail-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 120rpx;
}
.banner {
  height: 600rpx;
}
.banner-image {
  width: 100%;
  height: 600rpx;
}
.price-section {
  background: #fff;
  padding: 24rpx;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 16rpx;
}
.price {
  font-size: 44rpx;
  color: #ff6b35;
  font-weight: bold;
}
.original-price {
  font-size: 26rpx;
  color: #999;
  text-decoration: line-through;
}
.sales-row {
  display: flex;
  gap: 24rpx;
  margin-top: 12rpx;
}
.sales, .stock {
  font-size: 24rpx;
  color: #999;
}
.product-title {
  font-size: 30rpx;
  color: #333;
  font-weight: bold;
  margin-top: 16rpx;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.spec-section {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 24rpx;
  margin-top: 16rpx;
  gap: 16rpx;
}
.section-label {
  font-size: 26rpx;
  color: #999;
}
.spec-text {
  flex: 1;
  font-size: 26rpx;
  color: #333;
}
.detail-section {
  background: #fff;
  margin-top: 16rpx;
}
.detail-header {
  padding: 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.detail-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}
.detail-content {
  padding: 24rpx;
}
.comment-section {
  background: #fff;
  margin-top: 16rpx;
  padding: 24rpx;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}
.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}
.section-more {
  display: flex;
  align-items: center;
  gap: 4rpx;
}
.more-text {
  font-size: 24rpx;
  color: #999;
}
.comment-item {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.comment-item:last-child {
  border-bottom: none;
}
.comment-user {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}
.comment-avatar {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  margin-right: 12rpx;
}
.comment-nickname {
  font-size: 24rpx;
  color: #333;
  flex: 1;
}
.comment-time {
  font-size: 22rpx;
  color: #999;
}
.comment-stars {
  display: flex;
  gap: 4rpx;
  margin-bottom: 8rpx;
}
.comment-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}
.comment-images {
  display: flex;
  gap: 12rpx;
  margin-top: 12rpx;
  flex-wrap: wrap;
}
.comment-pic {
  width: 160rpx;
  height: 160rpx;
  border-radius: 8rpx;
}
/* 底部操作栏 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background: #fff;
  display: flex;
  align-items: center;
  border-top: 1rpx solid #eee;
  z-index: 100;
}
.bar-left {
  display: flex;
  width: 200rpx;
}
.bar-icon {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.icon-text {
  font-size: 20rpx;
  color: #666;
  margin-top: 2rpx;
}
.bar-right {
  flex: 1;
  display: flex;
}
.btn-cart {
  flex: 1;
  height: 72rpx;
  line-height: 72rpx;
  text-align: center;
  background: #ff9500;
  color: #fff;
  font-size: 28rpx;
  border-radius: 36rpx 0 0 36rpx;
}
.btn-buy {
  flex: 1;
  height: 72rpx;
  line-height: 72rpx;
  text-align: center;
  background: #ff6b35;
  color: #fff;
  font-size: 28rpx;
  border-radius: 0 36rpx 36rpx 0;
}
/* 规格弹窗 */
.popup-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  z-index: 200;
}
.spec-popup {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  z-index: 201;
  transform: translateY(100%);
  transition: transform 0.3s ease;
}
.spec-popup.show {
  transform: translateY(0);
}
.popup-header {
  display: flex;
  padding: 30rpx;
  gap: 20rpx;
  align-items: center;
  border-bottom: 1rpx solid #f0f0f0;
}
.popup-image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
}
.popup-info {
  flex: 1;
}
.popup-price {
  font-size: 36rpx;
  color: #ff6b35;
  font-weight: bold;
  display: block;
}
.popup-stock {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
  display: block;
}
.popup-close {
  padding: 10rpx;
}
.popup-body {
  padding: 30rpx;
}
.popup-label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 20rpx;
  display: block;
}
.quantity-control {
  display: flex;
  align-items: center;
}
.qty-btn {
  width: 56rpx;
  height: 56rpx;
  border: 1rpx solid #ddd;
  text-align: center;
  line-height: 56rpx;
  font-size: 28rpx;
  border-radius: 8rpx;
}
.qty-num {
  width: 80rpx;
  text-align: center;
  font-size: 28rpx;
}
.popup-footer {
  display: flex;
  padding: 20rpx 30rpx 50rpx;
  gap: 20rpx;
}
.popup-btn-cart {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  background: #ff9500;
  color: #fff;
  font-size: 28rpx;
  border-radius: 40rpx;
}
.popup-btn-buy {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  background: #ff6b35;
  color: #fff;
  font-size: 28rpx;
  border-radius: 40rpx;
}
</style>