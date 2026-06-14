<template>
  <view class="about-page">
    <view class="about-header">
      <text class="app-name">聚商盈</text>
      <text class="app-version">v1.0.0</text>
    </view>
    <view class="about-content">
      <view class="about-item">
        <text class="item-title">关于我们</text>
        <text class="item-desc">聚商盈一体化电商系统，集商品管理、订单处理、营销活动、用户运营于一体的综合性电商平台。致力于为商家提供高效、便捷的电商解决方案，为用户提供优质的购物体验。</text>
      </view>
      <view class="about-item">
        <text class="item-title">技术栈</text>
        <view class="tech-list">
          <text class="tech-item">Spring Boot 3.2 + MyBatis-Plus 3.5</text>
          <text class="tech-item">Vue 3 + Element Plus + UniApp</text>
          <text class="tech-item">MySQL 8.0 + Redis 7.0</text>
          <text class="tech-item">JDK 17 + Vite 5</text>
        </view>
      </view>
      <view class="about-item">
        <text class="item-title">联系我们</text>
        <text class="item-desc">客服邮箱：support@unionbiz.com</text>
        <text class="item-desc">客服电话：400-888-8888</text>
        <text class="item-desc">工作时间：周一至周五 9:00-18:00</text>
      </view>
    </view>
  </view>
</template>

<style scoped>
.about-page { background: #f5f5f5; min-height: 100vh; }
.about-header { background: #ff6b35; padding: 60rpx 30rpx; text-align: center; }
.app-name { font-size: 48rpx; color: #fff; font-weight: bold; display: block; }
.app-version { font-size: 24rpx; color: rgba(255,255,255,0.8); display: block; margin-top: 10rpx; }
.about-content { padding: 20rpx; }
.about-item { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 16rpx; }
.item-title { font-size: 30rpx; font-weight: bold; color: #333; display: block; margin-bottom: 16rpx; }
.item-desc { font-size: 26rpx; color: #666; line-height: 1.8; display: block; }
.tech-list { display: flex; flex-direction: column; gap: 10rpx; }
.tech-item { font-size: 26rpx; color: #666; background: #f5f5f5; padding: 12rpx 20rpx; border-radius: 8rpx; }
</style>