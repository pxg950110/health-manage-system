<template>
  <view class="login-page">
    <!-- 顶部装饰 -->
    <view class="login-header">
      <view class="logo-wrapper">
        <text class="logo-emoji">🏥</text>
      </view>
      <text class="app-name">健康管家</text>
      <text class="app-slogan">您的智能健康助手</text>
    </view>

    <!-- 登录表单 -->
    <view class="login-form">
      <view class="form-item">
        <view class="input-wrapper">
          <text class="icon-emoji">📱</text>
          <input
            class="input"
            type="number"
            v-model="phone"
            placeholder="请输入手机号"
            maxlength="11"
          />
        </view>
      </view>

      <view class="form-item">
        <view class="input-wrapper">
          <text class="icon-emoji">🔐</text>
          <input
            class="input"
            type="number"
            v-model="code"
            placeholder="请输入验证码"
            maxlength="6"
          />
          <text
            class="code-btn"
            :class="{ disabled: countdown > 0 }"
            @click="sendCode"
          >
            {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
          </text>
        </view>
      </view>

      <button class="login-btn" :class="{ loading: loading }" @click="handleLogin">
        {{ loading ? '登录中...' : '登 录' }}
      </button>

      <!-- 微信登录 -->
      <view class="wechat-login" v-if="isMpWeixin">
        <view class="divider">
          <text class="divider-text">其他登录方式</text>
        </view>
        <button class="wechat-btn" open-type="getUserInfo" @getuserinfo="handleWechatLogin">
          <text class="icon-wechat">💬</text>
          微信一键登录
        </button>
      </view>

      <!-- 协议 -->
      <view class="agreement">
        <checkbox-group @change="handleAgreementChange">
          <label class="agreement-label">
            <checkbox value="1" :checked="agreed" color="#4F95FF" />
            <text>我已阅读并同意</text>
            <text class="link" @click.stop="goToAgreement('user')">《用户协议》</text>
            <text>和</text>
            <text class="link" @click.stop="goToAgreement('privacy')">《隐私政策》</text>
          </label>
        </checkbox-group>
      </view>
    </view>

    <!-- 底部装饰 -->
    <view class="login-footer">
      <view class="decoration-circle circle-1"></view>
      <view class="decoration-circle circle-2"></view>
      <view class="decoration-circle circle-3"></view>
      <text class="copyright">© 2024 健康管理系统 All Rights Reserved</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '@/store/user'
import api from '@/services'

const userStore = useUserStore()

// 表单数据
const phone = ref('')
const code = ref('')
const agreed = ref(false)
const loading = ref(false)
const countdown = ref(0)
let timer = null

// 判断是否为微信小程序
const isMpWeixin = computed(() => {
  // #ifdef MP-WEIXIN
  return true
  // #endif
  // #ifndef MP-WEIXIN
  return false
  // #endif
})

/**
 * 发送验证码
 */
const sendCode = async () => {
  if (countdown.value > 0) return

  // 验证手机号
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    uni.showToast({
      title: '请输入正确的手机号',
      icon: 'none'
    })
    return
  }

  try {
    await api.auth.sendSmsCode(phone.value)
    uni.showToast({
      title: '验证码已发送',
      icon: 'success'
    })

    // 开始倒计时
    countdown.value = 60
    timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
        timer = null
      }
    }, 1000)
  } catch (error) {
    console.error('Send code error:', error)
  }
}

/**
 * 手机号登录
 */
const handleLogin = async () => {
  if (!agreed.value) {
    uni.showToast({
      title: '请先阅读并同意用户协议和隐私政策',
      icon: 'none'
    })
    return
  }

  // 验证手机号
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    uni.showToast({
      title: '请输入正确的手机号',
      icon: 'none'
    })
    return
  }

  // 验证验证码
  if (!code.value || code.value.length < 4) {
    uni.showToast({
      title: '请输入正确的验证码',
      icon: 'none'
    })
    return
  }

  try {
    loading.value = true
    await userStore.login({
      phone: phone.value,
      code: code.value
    })

    uni.showToast({
      title: '登录成功',
      icon: 'success'
    })

    setTimeout(() => {
      uni.switchTab({
        url: '/pages/index/index'
      })
    }, 500)
  } catch (error) {
    console.error('Login error:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 微信登录
 */
const handleWechatLogin = async (e) => {
  if (!agreed.value) {
    uni.showToast({
      title: '请先阅读并同意用户协议和隐私政策',
      icon: 'none'
    })
    return
  }

  try {
    loading.value = true
    await userStore.loginWithWechat()

    uni.showToast({
      title: '登录成功',
      icon: 'success'
    })

    setTimeout(() => {
      uni.switchTab({
        url: '/pages/index/index'
      })
    }, 500)
  } catch (error) {
    console.error('Wechat login error:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 协议勾选
 */
const handleAgreementChange = (e) => {
  agreed.value = e.detail.value.includes('1')
}

/**
 * 跳转协议页面
 */
const goToAgreement = (type) => {
  uni.navigateTo({
    url: `/pages/common/agreement?type=${type}`
  })
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #4F95FF 0%, #6BA8FF 100%);
  padding: 0 60rpx;
  display: flex;
  flex-direction: column;
}

.login-header {
  padding-top: 120rpx;
  padding-bottom: 80rpx;
  text-align: center;

  .logo-wrapper {
    width: 160rpx;
    height: 160rpx;
    margin: 0 auto 30rpx;
    background: #FFFFFF;
    border-radius: 40rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8rpx 24rpx rgba(79, 149, 255, 0.3);

    .logo-emoji {
      font-size: 96rpx;
    }
  }

  .app-name {
    display: block;
    font-size: 48rpx;
    font-weight: bold;
    color: #FFFFFF;
    margin-bottom: 16rpx;
  }

  .app-slogan {
    display: block;
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.8);
  }
}

.login-form {
  flex: 1;
  padding-bottom: 40rpx;

  .form-item {
    margin-bottom: 30rpx;

    .input-wrapper {
      display: flex;
      align-items: center;
      background: #FFFFFF;
      border-radius: 16rpx;
      padding: 0 30rpx;
      height: 100rpx;
      box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

      .icon-emoji {
        font-size: 40rpx;
        margin-right: 20rpx;
      }

      .input {
        flex: 1;
        height: 100%;
        font-size: 32rpx;
      }

      .code-btn {
        padding: 12rpx 24rpx;
        background: #4F95FF;
        color: #FFFFFF;
        border-radius: 8rpx;
        font-size: 26rpx;

        &.disabled {
          background: #CCCCCC;
        }
      }
    }
  }

  .login-btn {
    width: 100%;
    height: 100rpx;
    background: #4F95FF;
    color: #FFFFFF;
    border-radius: 50rpx;
    font-size: 36rpx;
    font-weight: bold;
    margin-top: 60rpx;
    border: none;

    &.loading {
      opacity: 0.7;
    }

    &::after {
      border: none;
    }
  }

  .wechat-login {
    margin-top: 80rpx;

    .divider {
      display: flex;
      align-items: center;
      margin-bottom: 40rpx;

      &::before,
      &::after {
        content: '';
        flex: 1;
        height: 1rpx;
        background: #E8E8E8;
      }

      .divider-text {
        padding: 0 20rpx;
        font-size: 24rpx;
        color: #999;
      }
    }

    .wechat-btn {
      width: 100%;
      height: 90rpx;
      background: #07C160;
      color: #FFFFFF;
      border-radius: 45rpx;
      font-size: 32rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      border: none;

      .icon-wechat {
        font-size: 32rpx;
        margin-right: 16rpx;
      }

      &::after {
        border: none;
      }
    }
  }

  .agreement {
    margin-top: 60rpx;
    text-align: center;

    .agreement-label {
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24rpx;
      color: #999;

      checkbox {
        margin-right: 8rpx;
      }

      .link {
        color: #4F95FF;
      }
    }
  }
}

.login-footer {
  position: relative;
  padding: 40rpx 0;
  text-align: center;
  overflow: hidden;

  .decoration-circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
    pointer-events: none;

    &.circle-1 {
      width: 300rpx;
      height: 300rpx;
      bottom: -100rpx;
      left: -100rpx;
    }

    &.circle-2 {
      width: 200rpx;
      height: 200rpx;
      bottom: -50rpx;
      right: -50rpx;
    }

    &.circle-3 {
      width: 100rpx;
      height: 100rpx;
      bottom: 100rpx;
      right: 100rpx;
      background: rgba(255, 255, 255, 0.05);
    }
  }

  .copyright {
    position: relative;
    z-index: 1;
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.6);
  }
}
</style>
