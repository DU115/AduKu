<template>
  <view class="profile-page">
    <view class="form-section">
      <view class="form-item avatar-item" @click="chooseAvatar">
        <text class="form-label">头像</text>
        <image :src="form.avatar || '/static/avatar-default.png'" class="avatar" mode="aspectFill" />
        <uni-icons type="right" size="16" color="#ccc"></uni-icons>
      </view>
      <view class="form-item">
        <text class="form-label">昵称</text>
        <input class="form-input" v-model="form.nickname" placeholder="请输入昵称" />
      </view>
      <view class="form-item">
        <text class="form-label">手机号</text>
        <text class="form-value">{{ form.phone || '未绑定' }}</text>
      </view>
      <view class="form-item">
        <text class="form-label">ID</text>
        <text class="form-value">{{ form.id }}</text>
      </view>
    </view>
    <view class="save-btn" @click="saveProfile">保存</view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getUserInfo, updateUserInfo } from '@/api/user'

const form = ref({ id: '', nickname: '', avatar: '', phone: '' })

const loadInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) form.value = res.data
  } catch (e) {}
}

const chooseAvatar = () => {
  uni.chooseImage({
    count: 1,
    success: (res) => {
      form.value.avatar = res.tempFilePaths[0]
    }
  })
}

const saveProfile = async () => {
  try {
    await updateUserInfo({ nickname: form.value.nickname, avatar: form.value.avatar })
    uni.setStorageSync('userInfo', form.value)
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 1500)
  } catch (e) {}
}

onShow(() => loadInfo())
</script>

<style scoped>
.profile-page { background: #f5f5f5; min-height: 100vh; padding: 20rpx; }
.form-section { background: #fff; border-radius: 16rpx; padding: 0 24rpx; }
.form-item { display: flex; align-items: center; padding: 28rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.form-item:last-child { border-bottom: none; }
.avatar-item { padding: 20rpx 0; }
.form-label { width: 140rpx; font-size: 28rpx; color: #333; flex-shrink: 0; }
.form-input { flex: 1; font-size: 28rpx; color: #333; text-align: right; }
.form-value { flex: 1; font-size: 28rpx; color: #999; text-align: right; }
.avatar { width: 100rpx; height: 100rpx; border-radius: 50%; margin-left: auto; margin-right: 16rpx; }
.save-btn { background: #ff6b35; color: #fff; text-align: center; padding: 28rpx; border-radius: 44rpx; font-size: 30rpx; margin-top: 60rpx; }
</style>