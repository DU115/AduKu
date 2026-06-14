<template>
  <view class="search-page">
    <!-- 搜索栏 -->
    <view class="search-header">
      <view class="search-input-wrap">
        <uni-icons type="search" size="16" color="#999"></uni-icons>
        <input class="search-input" v-model="keyword" placeholder="搜索商品" 
               confirm-type="search" focus @confirm="doSearch" @input="onInput" />
        <uni-icons v-if="keyword" type="clear" size="16" color="#ccc" @click="keyword = ''"></uni-icons>
      </view>
      <text class="search-btn" @click="doSearch">搜索</text>
    </view>

    <!-- 搜索建议 -->
    <view class="suggest-list" v-if="keyword && showSuggest">
      <view class="suggest-item" v-for="item in suggestList" :key="item" @click="searchKeyword(item)">
        <text class="suggest-text">{{ item }}</text>
      </view>
    </view>

    <!-- 搜索历史 + 热门搜索（无搜索结果时显示） -->
    <view class="search-panel" v-if="!showResult">
      <!-- 搜索历史 -->
      <view class="panel-section" v-if="historyList.length > 0">
        <view class="panel-header">
          <text class="panel-title">搜索历史</text>
          <uni-icons type="trash" size="18" color="#999" @click="clearHistory"></uni-icons>
        </view>
        <view class="tag-list">
          <view class="tag-item" v-for="(item, index) in historyList" :key="index" @click="searchKeyword(item)">
            <text>{{ item }}</text>
          </view>
        </view>
      </view>

      <!-- 热门搜索 -->
      <view class="panel-section">
        <view class="panel-header">
          <text class="panel-title">热门搜索</text>
        </view>
        <view class="tag-list">
          <view class="tag-item hot" v-for="(item, index) in hotList" :key="index" @click="searchKeyword(item)">
            <text>{{ item }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 搜索结果列表 -->
    <view class="result-list" v-if="showResult">
      <view class="sort-bar">
        <view class="sort-item" :class="{ active: sortType === 'default' }" @click="changeSort('default')">综合</view>
        <view class="sort-item" :class="{ active: sortType === 'sales' }" @click="changeSort('sales')">销量</view>
        <view class="sort-item" :class="{ active: sortType.startsWith('price') }" @click="changePriceSort">
          <text>价格</text>
          <view class="sort-arrows">
            <text class="arrow" :class="{ active: sortType === 'price_asc' }">↑</text>
            <text class="arrow" :class="{ active: sortType === 'price_desc' }">↓</text>
          </view>
        </view>
      </view>
      <view class="product-list">
        <view class="product-card" v-for="item in productList" :key="item.id" @click="goDetail(item.id)">
          <image :src="item.image" mode="aspectFill" class="product-image" />
          <view class="product-info">
            <text class="product-name">{{ item.storeName || item.name }}</text>
            <view class="product-bottom">
              <text class="product-price">¥{{ item.price }}</text>
              <text class="product-sales">已售{{ item.sales || 0 }}件</text>
            </view>
          </view>
        </view>
      </view>
      <view v-if="productList.length === 0 && !loading" class="empty-result">
        <text class="empty-text">未找到相关商品</text>
      </view>
      <view v-if="loading" class="loading-more"><text>加载中...</text></view>
      <view v-if="noMore && productList.length > 0" class="no-more"><text>—— 已经到底了 ——</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getProductList } from '@/api/product'

const keyword = ref('')
const showSuggest = ref(false)
const showResult = ref(false)
const suggestList = ref([])
const historyList = ref([])
const hotList = ref(['手机', '笔记本', '耳机', '连衣裙', '运动鞋', '零食', '口红', '背包'])
const productList = ref([])
const sortType = ref('default')
const loading = ref(false)
const noMore = ref(false)
const pageNum = ref(1)
const pageSize = 10

// 加载搜索历史
const loadHistory = () => {
  const history = uni.getStorageSync('searchHistory')
  if (history) {
    historyList.value = JSON.parse(history)
  }
}

// 保存搜索历史
const saveHistory = (kw) => {
  let history = historyList.value.filter(item => item !== kw)
  history.unshift(kw)
  if (history.length > 10) history = history.slice(0, 10)
  historyList.value = history
  uni.setStorageSync('searchHistory', JSON.stringify(history))
}

// 清除历史
const clearHistory = () => {
  historyList.value = []
  uni.removeStorageSync('searchHistory')
}

// 执行搜索
const doSearch = () => {
  if (!keyword.value.trim()) return
  showSuggest.value = false
  showResult.value = true
  saveHistory(keyword.value.trim())
  pageNum.value = 1
  noMore.value = false
  productList.value = []
  loadProducts()
}

// 搜索关键词
const searchKeyword = (kw) => {
  keyword.value = kw
  doSearch()
}

// 输入建议（简单实现：用本地关键词匹配）
const onInput = () => {
  showSuggest.value = keyword.value.length > 0 && !showResult.value
  if (showSuggest.value) {
    // 简单建议：从历史中筛选
    suggestList.value = historyList.value.filter(item => item.includes(keyword.value)).slice(0, 5)
  }
}

// 加载商品
const loadProducts = async () => {
  if (loading.value || noMore.value) return
  loading.value = true
  try {
    const res = await getProductList({
      pageNum: pageNum.value,
      pageSize,
      keyword: keyword.value,
      sort: sortType.value
    })
    if (res.code === 200) {
      const records = res.data.records || []
      if (pageNum.value === 1) {
        productList.value = records
      } else {
        productList.value = [...productList.value, ...records]
      }
      if (records.length < pageSize) noMore.value = true
      pageNum.value++
    }
  } catch (e) {
    console.error('搜索失败', e)
  } finally {
    loading.value = false
  }
}

const changeSort = (type) => {
  sortType.value = type
  pageNum.value = 1
  noMore.value = false
  productList.value = []
  loadProducts()
}

const changePriceSort = () => {
  sortType.value = sortType.value === 'price_asc' ? 'price_desc' : 'price_asc'
  pageNum.value = 1
  noMore.value = false
  productList.value = []
  loadProducts()
}

const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

// 触底加载
onReachBottom(() => {
  if (showResult.value) loadProducts()
})

loadHistory()
</script>

<style scoped>
.search-page { background: #f5f5f5; min-height: 100vh; }
.search-header { display: flex; align-items: center; padding: 16rpx 20rpx; background: #fff; gap: 16rpx; }
.search-input-wrap { flex: 1; display: flex; align-items: center; background: #f5f5f5; border-radius: 32rpx; padding: 14rpx 24rpx; gap: 10rpx; }
.search-input { flex: 1; font-size: 26rpx; }
.search-btn { font-size: 28rpx; color: #ff6b35; padding: 0 10rpx; }
.suggest-list { background: #fff; }
.suggest-item { padding: 20rpx 24rpx; border-bottom: 1rpx solid #f5f5f5; }
.suggest-text { font-size: 26rpx; color: #333; }
.search-panel { padding: 20rpx; }
.panel-section { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 20rpx; }
.panel-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.panel-title { font-size: 30rpx; font-weight: bold; color: #333; }
.tag-list { display: flex; flex-wrap: wrap; gap: 16rpx; }
.tag-item { padding: 10rpx 24rpx; background: #f5f5f5; border-radius: 30rpx; font-size: 24rpx; color: #666; }
.tag-item.hot { background: #fff5f0; color: #ff6b35; }
.result-list { }
.sort-bar { display: flex; background: #fff; padding: 0 20rpx; border-bottom: 1rpx solid #f0f0f0; }
.sort-item { flex: 1; display: flex; align-items: center; justify-content: center; padding: 20rpx 0; font-size: 26rpx; color: #666; }
.sort-item.active { color: #ff6b35; font-weight: bold; }
.sort-arrows { display: flex; flex-direction: column; margin-left: 4rpx; }
.arrow { font-size: 18rpx; color: #ccc; line-height: 16rpx; }
.arrow.active { color: #ff6b35; }
.product-list { display: flex; flex-wrap: wrap; gap: 16rpx; padding: 16rpx; }
.product-card { width: calc(50% - 8rpx); background: #fff; border-radius: 16rpx; overflow: hidden; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.product-image { width: 100%; height: 340rpx; }
.product-info { padding: 16rpx; }
.product-name { font-size: 26rpx; color: #333; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; line-height: 1.4; height: 72rpx; }
.product-bottom { display: flex; justify-content: space-between; align-items: center; margin-top: 12rpx; }
.product-price { font-size: 32rpx; color: #ff6b35; font-weight: bold; }
.product-sales { font-size: 22rpx; color: #999; }
.empty-result { text-align: center; padding: 200rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
.loading-more, .no-more { text-align: center; padding: 30rpx 0; font-size: 24rpx; color: #999; }
</style>