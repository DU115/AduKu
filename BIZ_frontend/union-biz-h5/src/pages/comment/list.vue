<template>
  <view class="comment-list-page">
    <!-- 评论列表 -->
    <view class="comment-list">
      <view class="comment-item" v-for="item in commentList" :key="item.id">
        <view class="comment-user">
          <image :src="item.avatar || '/static/avatar-default.png'" class="comment-avatar" mode="aspectFill" />
          <view class="comment-user-info">
            <text class="comment-nickname">{{ item.nickname || '匿名用户' }}</text>
            <view class="comment-stars" v-if="item.star">
              <text
                v-for="s in 5"
                :key="s"
                class="comment-star-char"
                :class="{ filled: s <= item.star, empty: s > item.star }"
              >★</text>
              <text class="comment-star-score">{{ item.star }}分</text>
            </view>
          </view>
          <text class="comment-time">{{ item.createTime }}</text>
        </view>
        <text class="comment-content">{{ item.content }}</text>
        <view class="comment-images" v-if="item.pictures && item.pictures.length > 0">
          <image
            v-for="(pic, pIdx) in item.pictures"
            :key="pIdx"
            :src="pic"
            mode="aspectFill"
            class="comment-pic"
            @click="previewImage(item.pictures, pIdx)"
          />
        </view>
        <!-- 商家回复 -->
        <view class="reply-section" v-if="item.replyContent">
          <text class="reply-label">商家回复：</text>
          <text class="reply-content">{{ item.replyContent }}</text>
        </view>
      </view>
    </view>

    <view v-if="commentList.length === 0 && !loading" class="empty-state">
      <text class="empty-text">暂无评价</text>
    </view>
    <view v-if="loading" class="loading-more"><text>加载中...</text></view>
    <view v-if="noMore && commentList.length > 0" class="no-more"><text>—— 已经到底了 ——</text></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onReachBottom } from '@dcloudio/uni-app'
import { getProductComments } from '@/api/product'

const productId = ref(null)
const commentList = ref([])
const loading = ref(false)
const noMore = ref(false)
const pageNum = ref(1)

const loadComments = async () => {
  if (loading.value || noMore.value) return
  loading.value = true
  try {
    const res = await getProductComments(productId.value, {
      pageNum: pageNum.value,
      pageSize: 10
    })
    if (res.code === 200) {
      const records = res.data.records || []
      if (pageNum.value === 1) {
        commentList.value = records
      } else {
        commentList.value = [...commentList.value, ...records]
      }
      if (records.length < 10) noMore.value = true
      pageNum.value++
    }
  } catch (e) {
    console.error('加载评论失败', e)
  } finally {
    loading.value = false
  }
}

const previewImage = (pics, index) => {
  uni.previewImage({
    current: index,
    urls: pics
  })
}

onLoad((options) => {
  productId.value = options.productId
  loadComments()
})

onReachBottom(() => loadComments())
</script>

<style scoped>
.comment-list-page {
  background: #f5f5f5;
  min-height: 100vh;
}
.comment-list {
  background: #fff;
}
.comment-item {
  padding: 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}
.comment-item:last-child {
  border-bottom: none;
}
.comment-user {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16rpx;
}
.comment-avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  margin-right: 16rpx;
  flex-shrink: 0;
}
.comment-user-info {
  flex: 1;
}
.comment-nickname {
  font-size: 26rpx;
  color: #333;
  display: block;
}
.comment-stars {
  display: flex;
  align-items: center;
  gap: 4rpx;
  margin-top: 6rpx;
}
.comment-star-char {
  font-size: 24rpx;
  line-height: 1;
}
.comment-star-char.filled {
  color: #FFB800;
  text-shadow: 0 2rpx 6rpx rgba(255, 184, 0, 0.3);
}
.comment-star-char.empty {
  color: #ddd;
}
.comment-star-score {
  font-size: 22rpx;
  color: #999;
  margin-left: 8rpx;
}
.comment-time {
  font-size: 22rpx;
  color: #999;
  flex-shrink: 0;
}
.comment-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  display: block;
}
.comment-images {
  display: flex;
  gap: 12rpx;
  margin-top: 16rpx;
  flex-wrap: wrap;
}
.comment-pic {
  width: 180rpx;
  height: 180rpx;
  border-radius: 8rpx;
}
.reply-section {
  background: #f8f8f8;
  padding: 16rpx 20rpx;
  border-radius: 8rpx;
  margin-top: 16rpx;
}
.reply-label {
  font-size: 24rpx;
  color: #ff6b35;
  font-weight: bold;
}
.reply-content {
  font-size: 24rpx;
  color: #666;
  line-height: 1.5;
}
.empty-state {
  text-align: center;
  padding: 200rpx 0;
}
.empty-text {
  font-size: 28rpx;
  color: #999;
}
.loading-more, .no-more {
  text-align: center;
  padding: 30rpx 0;
  font-size: 24rpx;
  color: #999;
}
</style>