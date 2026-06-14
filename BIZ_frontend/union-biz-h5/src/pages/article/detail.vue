<template>
  <view class="article-detail-page">
    <text class="article-title">{{ article.title }}</text>
    <text class="article-meta">{{ article.createTime }} · {{ article.author || '聚商盈' }}</text>
    <view class="article-content">
      <rich-text :nodes="article.content || '<p>暂无内容</p>'"></rich-text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import request from '@/utils/request'

const article = ref({})

onLoad((options) => {
  if (options.id) {
    // Load article detail
    request({ url: `/article/${options.id}`, method: 'GET' }).then(res => {
      if (res.code === 200) article.value = res.data
    }).catch(() => {})
  }
})
</script>

<style scoped>
.article-detail-page { background: #fff; min-height: 100vh; padding: 30rpx; }
.article-title { font-size: 36rpx; color: #333; font-weight: bold; line-height: 1.5; display: block; }
.article-meta { font-size: 24rpx; color: #999; display: block; margin: 16rpx 0 30rpx; }
.article-content { font-size: 28rpx; color: #333; line-height: 1.8; }
</style>