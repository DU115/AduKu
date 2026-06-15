<template>
  <view class="comment-page">
    <!-- 商品信息 -->
    <view class="product-info" v-if="product.name">
      <image :src="product.image" mode="aspectFill" class="product-image" />
      <view class="product-detail">
        <text class="product-name">{{ product.name }}</text>
        <text class="product-price">¥{{ product.price }}</text>
      </view>
    </view>

    <!-- 星级评分 -->
    <view class="star-section">
      <view class="star-header">
        <view class="star-header-dot"></view>
        <text class="section-label">商品评分</text>
      </view>
      <view class="star-content">
        <view class="star-left">
          <text class="star-number">{{ star }}<text class="star-number-unit">分</text></text>
          <view class="star-row">
            <view
              v-for="i in 5"
              :key="i"
              class="star-item"
              :class="{ active: i <= star, empty: i > star }"
              @click="handleStarClick(i)"
            >
              <text class="star-char">★</text>
            </view>
          </view>
        </view>
        <view class="star-right">
          <view class="star-tag" :style="{ backgroundColor: starTagBg, color: starTagColor }">
            <text class="star-tag-text">{{ starText }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 评论内容 -->
    <view class="content-section">
      <view class="content-header">
        <view class="content-header-dot"></view>
        <text class="section-label">评价内容</text>
      </view>
      <view class="textarea-wrapper">
        <textarea
          v-model="content"
          class="comment-textarea"
          placeholder="分享您的购物体验，您的评价将帮助更多买家做出选择~"
          maxlength="500"
          :auto-height="false"
        />
        <text class="word-count">{{ content.length }}/500</text>
      </view>
    </view>

    <!-- 评论图片 -->
    <view class="image-section">
      <view class="image-header">
        <view class="image-header-dot"></view>
        <text class="section-label">上传图片</text>
        <text class="section-hint">（可选，最多9张）</text>
      </view>
      <view class="image-grid">
        <view
          class="image-item"
          v-for="(img, index) in pictures"
          :key="index"
        >
          <image :src="img" mode="aspectFill" class="preview-image" @click="previewImage(index)" />
          <view class="delete-btn" @click="removeImage(index)">
            <text class="delete-icon">×</text>
          </view>
        </view>
        <view
          class="image-item add-btn"
          v-if="pictures.length < 9"
          @click="chooseImage"
        >
          <text class="add-icon">+</text>
          <text class="add-text">添加图片</text>
        </view>
      </view>
    </view>

    <!-- 提交按钮 -->
    <view class="submit-section">
      <view class="submit-btn" :class="{ disabled: submitting }" @click="handleSubmit">
        <text class="submit-btn-text">{{ submitting ? '提交中...' : '提交评价' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getProductDetail, submitComment, uploadCommentImage } from '@/api/product'

const orderId = ref(null)
const productId = ref(null)
const product = ref({})
const star = ref(5)
const content = ref('')
const pictures = ref([])
const submitting = ref(false)
const starClicked = ref(false)

const starText = computed(() => {
  const map = { 1: '非常差', 2: '差', 3: '一般', 4: '好', 5: '非常好' }
  return map[star.value] || ''
})

const starTagBg = computed(() => {
  const map = { 1: '#fff0f0', 2: '#fff5e6', 3: '#fff5e6', 4: '#fff8f0', 5: '#fff0e0' }
  return map[star.value] || '#f5f5f5'
})

const starTagColor = computed(() => {
  const map = { 1: '#e8453a', 2: '#f5a623', 3: '#f5a623', 4: '#ff7e00', 5: '#ff6600' }
  return map[star.value] || '#999'
})

const handleStarClick = (i) => {
  star.value = i
  starClicked.value = true
}

// 加载商品信息
const loadProduct = async () => {
  if (!productId.value) return
  try {
    const res = await getProductDetail(productId.value)
    if (res.code === 200) {
      product.value = res.data
    }
  } catch (e) {
    console.error('加载商品信息失败', e)
  }
}

// 选择图片
const chooseImage = () => {
  const remaining = 9 - pictures.value.length
  if (remaining <= 0) return

  uni.chooseImage({
    count: remaining,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: async (res) => {
      for (const filePath of res.tempFilePaths) {
        try {
          uni.showLoading({ title: '上传中...' })
          const uploadRes = await uploadCommentImage(filePath)
          if (uploadRes.code === 200) {
            pictures.value.push(uploadRes.data)
          }
        } catch (e) {
          uni.showToast({ title: '图片上传失败', icon: 'none' })
        } finally {
          uni.hideLoading()
        }
      }
    }
  })
}

// 预览图片
const previewImage = (index) => {
  uni.previewImage({
    current: index,
    urls: pictures.value
  })
}

// 删除图片
const removeImage = (index) => {
  pictures.value.splice(index, 1)
}

// 提交评论
const handleSubmit = async () => {
  if (submitting.value) return

  // 校验
  if (!content.value.trim()) {
    uni.showToast({ title: '请输入评论内容', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    const data = {
      productId: parseInt(productId.value),
      star: star.value,
      content: content.value.trim(),
      pictures: pictures.value.length > 0 ? pictures.value : null
    }
    if (orderId.value) {
      data.orderId = parseInt(orderId.value)
    }

    const res = await submitComment(data)
    if (res.code === 200) {
      uni.showToast({ title: '评价成功', icon: 'success' })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    } else {
      uni.showToast({ title: res.msg || '提交失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: e.message || '提交失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

onLoad((options) => {
  productId.value = options.productId
  orderId.value = options.orderId || null
  loadProduct()
})
</script>

<style scoped>
.comment-page {
  background: #f6f6f8;
  min-height: 100vh;
  padding-bottom: 40rpx;
}

/* 商品信息 */
.product-info {
  display: flex;
  align-items: center;
  gap: 20rpx;
  background: #fff;
  padding: 28rpx 24rpx;
  margin-bottom: 20rpx;
}
.product-image {
  width: 120rpx;
  height: 120rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
}
.product-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.product-name {
  font-size: 28rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}
.product-price {
  font-size: 32rpx;
  color: #ff4d4f;
  font-weight: 700;
  margin-top: 12rpx;
}

/* 通用 section header */
.star-header,
.content-header,
.image-header {
  display: flex;
  align-items: center;
  margin-bottom: 28rpx;
}
.star-header-dot,
.content-header-dot,
.image-header-dot {
  width: 8rpx;
  height: 32rpx;
  background: linear-gradient(180deg, #ff8c42, #ff6600);
  border-radius: 4rpx;
  margin-right: 14rpx;
  flex-shrink: 0;
}
.section-label {
  font-size: 30rpx;
  color: #1a1a1a;
  font-weight: 700;
}
.section-hint {
  font-size: 24rpx;
  color: #bbb;
  margin-left: 8rpx;
}

/* 星级评分 */
.star-section {
  background: #fff;
  padding: 32rpx 28rpx;
  margin-bottom: 20rpx;
  border-radius: 20rpx;
  margin-left: 16rpx;
  margin-right: 16rpx;
}
.star-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.star-left {
  display: flex;
  align-items: center;
  gap: 28rpx;
}
.star-number {
  font-size: 48rpx;
  font-weight: 800;
  color: #FF9500;
  line-height: 1;
  min-width: 80rpx;
  text-align: center;
  background: linear-gradient(135deg, #FFD700, #FF9500);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.star-number-unit {
  font-size: 22rpx;
  font-weight: 600;
  background: linear-gradient(135deg, #FFD700, #FF9500);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.star-row {
  display: flex;
  align-items: center;
  gap: 18rpx;
}
.star-item {
  width: 52rpx;
  height: 52rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12rpx;
  transition: all 0.15s ease;
}
.star-item:active {
  transform: scale(0.85);
}
.star-item.active .star-char {
  color: #FFB800;
  text-shadow: 0 4rpx 12rpx rgba(255, 184, 0, 0.45);
}
.star-item.empty .star-char {
  color: #ddd;
  text-shadow: none;
}
.star-char {
  font-size: 50rpx;
  line-height: 1;
  transition: all 0.2s ease;
}
.star-right {
  flex-shrink: 0;
}
.star-tag {
  padding: 10rpx 24rpx;
  border-radius: 30rpx;
}
.star-tag-text {
  font-size: 24rpx;
  font-weight: 600;
  white-space: nowrap;
}

/* 评论内容 */
.content-section {
  background: #fff;
  padding: 32rpx 28rpx;
  margin-bottom: 20rpx;
  border-radius: 20rpx;
  margin-left: 16rpx;
  margin-right: 16rpx;
}
.textarea-wrapper {
  position: relative;
}
.comment-textarea {
  width: 100%;
  min-height: 240rpx;
  font-size: 28rpx;
  color: #333;
  line-height: 1.7;
  padding: 24rpx;
  background: #f6f7fb;
  border-radius: 16rpx;
  box-sizing: border-box;
  border: none;
}
.word-count {
  position: absolute;
  bottom: 20rpx;
  right: 20rpx;
  font-size: 22rpx;
  color: #ccc;
}

/* 评论图片 */
.image-section {
  background: #fff;
  padding: 32rpx 28rpx;
  margin-bottom: 40rpx;
  border-radius: 20rpx;
  margin-left: 16rpx;
  margin-right: 16rpx;
}
.image-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}
.image-item {
  position: relative;
  width: 180rpx;
  height: 180rpx;
  border-radius: 16rpx;
  overflow: hidden;
}
.preview-image {
  width: 100%;
  height: 100%;
}
.delete-btn {
  position: absolute;
  top: 0;
  right: 0;
  width: 40rpx;
  height: 40rpx;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 0 16rpx 0 16rpx;
}
.delete-icon {
  color: #fff;
  font-size: 28rpx;
  line-height: 1;
  font-weight: bold;
}
.add-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f6f7fb;
  border: 3rpx dashed #d4d4d4;
}
.add-icon {
  font-size: 48rpx;
  color: #ccc;
  line-height: 1;
  font-weight: 300;
}
.add-text {
  font-size: 20rpx;
  color: #bbb;
  margin-top: 8rpx;
}

/* 提交按钮 */
.submit-section {
  padding: 0 40rpx;
}
.submit-btn {
  height: 92rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF8C42, #FF6600);
  border-radius: 46rpx;
  box-shadow: 0 8rpx 24rpx rgba(255, 102, 0, 0.35);
}
.submit-btn:active {
  transform: scale(0.97);
  opacity: 0.9;
}
.submit-btn.disabled {
  opacity: 0.5;
  box-shadow: none;
}
.submit-btn-text {
  color: #fff;
  font-size: 32rpx;
  font-weight: 700;
  letter-spacing: 2rpx;
}
</style>