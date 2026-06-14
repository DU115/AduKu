<template>
  <view class="favorite-page">
    <view class="fav-list">
      <view class="fav-item" v-for="item in favList" :key="item.id">
        <image :src="item.productImage || item.image" mode="aspectFill" class="fav-image" @click="goDetail(item)" />
        <view class="fav-info">
          <text class="fav-name">{{ item.productName || item.name }}</text>
          <view class="fav-bottom">
            <text class="fav-price" v-if="item.price">¥{{ item.price }}</text>
            <view class="del-btn" @click="removeFav(item)">取消收藏</view>
          </view>
        </view>
      </view>
    </view>
    <view v-if="favList.length === 0 && !loading" class="empty-state">
      <text class="empty-icon">❤️</text>
      <text class="empty-text">暂无收藏</text>
    </view>
    <view v-if="loading" class="loading-more"><text>加载中...</text></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import { getFavoriteList, removeFavorite } from '@/api/product'

const favList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const noMore = ref(false)

const loadList = async (reset = false) => {
  if (loading.value) return
  if (reset) { pageNum.value = 1; noMore.value = false; favList.value = [] }
  if (noMore.value) return
  loading.value = true
  try {
    const res = await getFavoriteList({ pageNum: pageNum.value, pageSize: 10 })
    if (res.code === 200) {
      const records = res.data.records || []
      favList.value = reset ? records : [...favList.value, ...records]
      if (records.length < 10) noMore.value = true
      pageNum.value++
    }
  } catch (e) {} finally { loading.value = false }
}

const removeFav = (item) => {
  uni.showModal({
    title: '提示', content: '确定取消收藏吗？',
    success: async (res) => {
      if (res.confirm) {
        await removeFavorite(item.productId || item.id)
        favList.value = favList.value.filter(i => i.id !== item.id)
        uni.showToast({ title: '已取消', icon: 'success' })
      }
    }
  })
}

const goDetail = (item) => uni.navigateTo({ url: `/pages/product/detail?id=${item.productId || item.id}` })

onShow(() => loadList(true))
onReachBottom(() => loadList())
</script>

<style scoped>
.favorite-page { background: #f5f5f5; min-height: 100vh; }
.fav-list { padding: 16rpx; }
.fav-item { display: flex; background: #fff; border-radius: 16rpx; padding: 20rpx; margin-bottom: 16rpx; gap: 20rpx; }
.fav-image { width: 180rpx; height: 180rpx; border-radius: 12rpx; flex-shrink: 0; }
.fav-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.fav-name { font-size: 26rpx; color: #333; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.fav-bottom { display: flex; justify-content: space-between; align-items: center; }
.fav-price { font-size: 30rpx; color: #ff6b35; font-weight: bold; }
.del-btn { font-size: 22rpx; color: #999; padding: 8rpx 20rpx; border: 1rpx solid #ddd; border-radius: 20rpx; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-icon { font-size: 80rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; display: block; margin-top: 16rpx; }
.loading-more { text-align: center; padding: 30rpx 0; font-size: 24rpx; color: #999; }
</style>