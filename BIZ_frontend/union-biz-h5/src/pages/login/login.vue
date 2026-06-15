<template>
  <view class="login-page">
    <view class="login-header">
      <text class="login-title">聚商盈</text>
      <text class="login-subtitle">欢迎回来</text>
    </view>
    <view class="login-form">
      <!-- 登录方式切换 -->
      <view class="login-tabs">
        <view
          class="tab-item"
          :class="{ active: loginType === 'sms' }"
          @click="loginType = 'sms'"
        >
          验证码登录
        </view>
        <view
          class="tab-item"
          :class="{ active: loginType === 'password' }"
          @click="loginType = 'password'"
        >
          密码登录
        </view>
      </view>

      <view class="form-item">
        <text class="form-label">手机号</text>
        <input
          v-model="phone"
          type="number"
          placeholder="请输入手机号"
          maxlength="11"
          class="form-input"
        />
      </view>

      <!-- 验证码登录 -->
      <view v-if="loginType === 'sms'" class="form-item">
        <text class="form-label">验证码</text>
        <view class="code-row">
          <input
            v-model="code"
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

      <!-- 密码登录 -->
      <view v-else class="form-item">
        <text class="form-label">密码</text>
        <input
          v-model="password"
          type="password"
          placeholder="请输入密码"
          class="form-input"
        />
      </view>

      <view class="login-btn" :class="{ loading: isLogging }" @click="handleLogin">
        <text class="btn-text">{{ isLogging ? '登录中...' : '登 录' }}</text>
      </view>

      <!-- 注册入口 -->
      <view class="register-link" @click="goRegister">
        <text class="link-text">还没有账号？<text class="link-highlight">立即注册</text></text>
      </view>

      <!-- 分割线 -->
      <view class="divider">
        <view class="divider-line"></view>
        <text class="divider-text">其他登录方式</text>
        <view class="divider-line"></view>
      </view>

      <!-- 微信登录 -->
      <view class="wechat-btn" @click="handleWechatLogin">
        <text class="wechat-icon">微</text>
        <text class="wechat-text">微信登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { loginByPhone, loginByPassword, loginByWechat } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const phone = ref('')
const code = ref('')
const password = ref('')
const loginType = ref('sms')
const countdown = ref(0)
const isLogging = ref(false)
let timer = null

const sendCode = async () => {
  if (countdown.value > 0) return
  if (!phone.value || phone.value.length !== 11) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  try {
    const { sendVerifyCode } = await import('@/api/user')
    const res = await sendVerifyCode(phone.value)
    // 开发环境：后端返回验证码，自动填充
    if (res.data && res.data.devMode === 'true') {
      code.value = res.data.code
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

const handleLogin = async () => {
  if (isLogging.value) return
  if (!phone.value || phone.value.length !== 11) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }

  if (loginType.value === 'sms') {
    if (!code.value || code.value.length < 4) {
      uni.showToast({ title: '请输入验证码', icon: 'none' })
      return
    }
  } else {
    if (!password.value || password.value.length < 6) {
      uni.showToast({ title: '请输入密码', icon: 'none' })
      return
    }
  }

  isLogging.value = true
  try {
    let res
    if (loginType.value === 'sms') {
      res = await loginByPhone({ phone: phone.value, code: code.value })
    } else {
      res = await loginByPassword({ phone: phone.value, password: password.value })
    }
    userStore.login(res.data.token, res.data.userInfo)
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/index/index' })
    }, 1000)
  } catch (err) {
    // 错误已在 request 中处理
  } finally {
    isLogging.value = false
  }
}

const goRegister = () => {
  uni.navigateTo({ url: '/pages/register/register' })
}

const handleWechatLogin = async () => {
  // #ifdef H5
  uni.showToast({ title: '微信登录功能暂未开放，敬请期待', icon: 'none', duration: 2000 })
  // #endif

  // #ifdef MP-WEIXIN
  // 小程序环境下使用 wx.login 获取 code
  uni.login({
    provider: 'weixin',
    success: async (loginRes) => {
      try {
        const res = await loginByWechat({ code: loginRes.code })
        userStore.login(res.data.token, res.data.userInfo)
        uni.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => {
          uni.switchTab({ url: '/pages/index/index' })
        }, 1000)
      } catch (err) {
        // 错误已在 request 中处理
      }
    },
    fail: () => {
      uni.showToast({ title: '微信授权失败', icon: 'none' })
    }
  })
  // #endif
}
</script>

<style scoped>
.login-page { background: #fff; min-height: 100vh; padding: 80rpx 60rpx; }
.login-header { text-align: center; margin-bottom: 80rpx; }
.login-title { font-size: 56rpx; font-weight: bold; color: #ff6b35; }
.login-subtitle { display: block; font-size: 28rpx; color: #999; margin-top: 16rpx; }

.login-tabs {
  display: flex;
  justify-content: center;
  gap: 40rpx;
  margin-bottom: 40rpx;
}
.tab-item {
  font-size: 28rpx;
  color: #999;
  padding-bottom: 16rpx;
  position: relative;
}
.tab-item.active {
  color: #ff6b35;
  font-weight: bold;
}
.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 48rpx;
  height: 4rpx;
  background: #ff6b35;
  border-radius: 2rpx;
}

.form-item { margin-bottom: 40rpx; }
.form-label { font-size: 28rpx; color: #333; margin-bottom: 16rpx; display: block; }
.form-input { width: 100%; height: 80rpx; border: 2rpx solid #eee; border-radius: 12rpx; padding: 0 24rpx; font-size: 28rpx; }
.code-row { display: flex; gap: 20rpx; }
.code-input { flex: 1; }
.send-btn { width: 240rpx; height: 80rpx; background: #ff6b35; color: #fff; text-align: center; line-height: 80rpx; border-radius: 12rpx; font-size: 26rpx; white-space: nowrap; }
.send-btn.disabled { background: #ccc; }
.login-btn { width: 100%; height: 88rpx; background: linear-gradient(135deg, #ff6b35, #ff8c5a); border-radius: 44rpx; text-align: center; line-height: 88rpx; margin-top: 40rpx; }
.login-btn.loading { opacity: 0.7; }
.btn-text { color: #fff; font-size: 32rpx; font-weight: bold; }

.register-link { text-align: center; margin-top: 30rpx; }
.link-text { font-size: 28rpx; color: #999; }
.link-highlight { color: #ff6b35; font-weight: bold; }

.divider {
  display: flex;
  align-items: center;
  margin: 50rpx 0 40rpx;
}
.divider-line {
  flex: 1;
  height: 1rpx;
  background: #eee;
}
.divider-text {
  font-size: 24rpx;
  color: #ccc;
  padding: 0 24rpx;
}

.wechat-btn {
  width: 100%;
  height: 88rpx;
  border: 2rpx solid #07c160;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}
.wechat-icon {
  width: 48rpx;
  height: 48rpx;
  background: #07c160;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: bold;
}
.wechat-text {
  font-size: 30rpx;
  color: #07c160;
  font-weight: bold;
}
</style>