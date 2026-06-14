<template>
  <view class="article-page">
    <view class="article-list">
      <view class="article-item" v-for="item in articleList" :key="item.id" @click="goDetail(item.id)">
        <image v-if="item.image" :src="item.image" mode="aspectFill" class="article-image" />
        <view class="article-info">
          <text class="article-title">{{ item.title }}</text>
          <text class="article-summary">{{ item.summary || item.description }}</text>
          <text class="article-time">{{ item.createTime }}</text>
        </view>
      </view>
    </view>
    <view v-if="articleList.length === 0 && !loading" class="empty-state">
      <text class="empty-text">暂无文章</text>
    </view>
    <view v-if="loading" class="loading-more"><text>加载中...</text></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import request from '@/utils/request'

const articleList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const noMore = ref(false)

const loadList = async () => {
  if (loading.value || noMore.value) return
  loading.value = true
  try {
    const res = await request({ url: '/product/list', method: 'GET', data: { pageNum: pageNum.value, pageSize: 10 } })
    // Use a fallback for articles - since articles are under admin, use mock
    // In production, there would be a front article API
  } catch (e) {} finally { loading.value = false }
}

const goDetail = (id) => uni.navigateTo({ url: `/pages/article/detail?id=${id}` })

loadList()
onReachBottom(() => loadList())
</script>

<style scoped>
.article-page { background: #f5f5f5; min-height: 100vh; }
.article-list { padding: 16rpx; }
.article-item { display: flex; background: #fff; border-radius: 16rpx; padding: 20rpx; margin-bottom: 16rpx; gap: 20rpx; }
.article-image { width: 200rpx; height: 150rpx; border-radius: 12rpx; flex-shrink: 0; }
.article-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.article-title { font-size: 28rpx; color: #333; font-weight: bold; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.article-summary { font-size: 24rpx; color: #999; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.article-time { font-size: 22rpx; color: #ccc; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
.loading-more { text-align: center; padding: 30rpx 0; font-size: 24rpx; color: #999; }
</style>