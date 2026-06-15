<template>
  <view class="register-page">
    <view class="register-header">
      <text class="register-title">注册账号</text>
      <text class="register-subtitle">创建您的聚商盈账号</text>
    </view>
    <view class="register-form">
      <view class="form-item">
        <text class="form-label">用户名</text>
        <input
          v-model="form.nickname"
          placeholder="请输入用户名（2-20个字符）"
          maxlength="20"
          class="form-input"
        />
      </view>

      <view class="form-item">
        <text class="form-label">手机号</text>
        <input
          v-model="form.phone"
          type="number"
          placeholder="请输入手机号"
          maxlength="11"
          class="form-input"
        />
      </view>

      <view class="form-item">
        <text class="form-label">验证码</text>
        <view class="code-row">
          <input
            v-model="form.code"
            type="number"
            placeholder="请输入验证码"
            maxlength="6"
            class="form-input code-input"
          />
          <view
            class="send-btn"
            :class="{ disabled: countdown > 0 }"
            @click="sendCode"
          >
            {{ countdown > 0 ? `${countdown}s后重发` : '发送验证码' }}
          </view>
        </view>
      </view>

      <view class="form-item">
        <text class="form-label">密码</text>
        <input
          v-model="form.password"
          type="password"
          placeholder="请输入密码（6-20位）"
          maxlength="20"
          class="form-input"
        />
      </view>

      <view class="form-item">
        <text class="form-label">确认密码</text>
        <input
          v-model="form.confirmPassword"
          type="password"
          placeholder="请再次输入密码"
          maxlength="20"
          class="form-input"
        />
      </view>

      <view class="register-btn" :class="{ loading: isSubmitting }" @click="handleRegister">
        <text class="btn-text">{{ isSubmitting ? '注册中...' : '注 册' }}</text>
      </view>

      <view class="login-link" @click="goLogin">
        <text class="link-text">已有账号？<text class="link-highlight">去登录</text></text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { register, sendVerifyCode } from '@/api/user'

const form = ref({
  nickname: '',
  phone: '',
  code: '',
  password: '',
  confirmPassword: ''
})
const countdown = ref(0)
const isSubmitting = ref(false)
let timer = null

const sendCode = async () => {
  if (countdown.value > 0) return
  if (!form.value.phone || form.value.phone.length !== 11) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  try {
    const res = await sendVerifyCode(form.value.phone)
    if (res.data && res.data.devMode === 'true') {
      form.value.code = res.data.code
      uni.showToast({ title: '开发模式，验证码已自动填充: ' + res.data.code, icon: 'none', duration: 3000 })
    } else {
      uni.showToast({ title: '验证码已发送', icon: 'success' })
    }
    countdown.value = 60
    timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
        timer = null
      }
    }, 1000)
  } catch (err) {
    // 错误已在 request 中处理
  }
}

const handleRegister = async () => {
  if (isSubmitting.value) return

  // 表单校验
  if (!form.value.nickname || form.value.nickname.trim().length < 2) {
    uni.showToast({ title: '用户名至少2个字符', icon: 'none' })
    return
  }
  if (!form.value.phone || form.value.phone.length !== 11) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  if (!form.value.code || form.value.code.length < 4) {
    uni.showToast({ title: '请输入验证码', icon: 'none' })
    return
  }
  if (!form.value.password || form.value.password.length < 6) {
    uni.showToast({ title: '密码至少6位', icon: 'none' })
    return
  }
  if (form.value.password !== form.value.confirmPassword) {
    uni.showToast({ title: '两次输入的密码不一致', icon: 'none' })
    return
  }

  isSubmitting.value = true
  try {
    await register({
      nickname: form.value.nickname.trim(),
      phone: form.value.phone,
      password: form.value.password,
      code: form.value.code
    })
    uni.showToast({ title: '注册成功，请登录', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (err) {
    // 错误已在 request 中处理
  } finally {
    isSubmitting.value = false
  }
}

const goLogin = () => {
  uni.navigateBack()
}
</script>

<style scoped>
.register-page { background: #fff; min-height: 100vh; padding: 80rpx 60rpx; }
.register-header { text-align: center; margin-bottom: 60rpx; }
.register-title { font-size: 56rpx; font-weight: bold; color: #ff6b35; }
.register-subtitle { display: block; font-size: 28rpx; color: #999; margin-top: 16rpx; }

.form-item { margin-bottom: 32rpx; }
.form-label { font-size: 28rpx; color: #333; margin-bottom: 16rpx; display: block; }
.form-input { width: 100%; height: 80rpx; border: 2rpx solid #eee; border-radius: 12rpx; padding: 0 24rpx; font-size: 28rpx; }
.code-row { display: flex; gap: 20rpx; }
.code-input { flex: 1; }
.send-btn { width: 240rpx; height: 80rpx; background: #ff6b35; color: #fff; text-align: center; line-height: 80rpx; border-radius: 12rpx; font-size: 26rpx; white-space: nowrap; }
.send-btn.disabled { background: #ccc; }

.register-btn { width: 100%; height: 88rpx; background: linear-gradient(135deg, #ff6b35, #ff8c5a); border-radius: 44rpx; text-align: center; line-height: 88rpx; margin-top: 40rpx; }
.register-btn.loading { opacity: 0.7; }
.btn-text { color: #fff; font-size: 32rpx; font-weight: bold; }

.login-link { text-align: center; margin-top: 30rpx; }
.link-text { font-size: 28rpx; color: #999; }
.link-highlight { color: #ff6b35; font-weight: bold; }
</style>