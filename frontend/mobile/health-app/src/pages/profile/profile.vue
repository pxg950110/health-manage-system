<template>
  <view class="profile-page">
    <scroll-view class="profile-content" scroll-y>
      <!-- 用户信息卡片 -->
      <view class="user-card">
        <!-- 装饰圆圈 -->
        <view class="decoration-circle circle-1"></view>
        <view class="decoration-circle circle-2"></view>

        <view class="user-info" @click="goToEditProfile">
          <view class="avatar-wrapper">
            <text class="avatar-emoji">👤</text>
          </view>
          <view class="info">
            <text class="name">{{ userStore.userName }}</text>
            <text class="phone">{{ userInfo.phone || '' }}</text>
          </view>
          <text class="edit-icon">›</text>
        </view>

        <view class="health-tags" v-if="userInfo.tags && userInfo.tags.length > 0">
          <view
            class="tag-item"
            v-for="tag in userInfo.tags.slice(0, 3)"
            :key="tag.id"
            :style="{ background: tag.color }"
          >
            {{ tag.name }}
          </view>
        </view>
      </view>

      <!-- 健康数据概览 -->
      <view class="stats-card">
        <view class="stat-item">
          <text class="stat-icon">📋</text>
          <text class="stat-value">{{ healthStats.followupCount || 0 }}</text>
          <text class="stat-label">随访次数</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-icon">📊</text>
          <text class="stat-value">{{ healthStats.recordCount || 0 }}</text>
          <text class="stat-label">健康记录</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-icon">💊</text>
          <text class="stat-value">{{ healthStats.questionnaireCount || 0 }}</text>
          <text class="stat-label">已填问卷</text>
        </view>
      </view>

      <!-- 功能菜单 -->
      <view class="menu-section">
        <view class="menu-item" @click="goToPage('/pages/profile/edit')">
          <view class="menu-icon" style="background: rgba(79, 149, 255, 0.1)">
            <text class="icon-emoji">👤</text>
          </view>
          <text class="menu-label">个人信息</text>
          <text class="menu-arrow">›</text>
        </view>

        <view class="menu-item" @click="goToPage('/pages/profile/health-info')">
          <view class="menu-icon" style="background: rgba(82, 196, 26, 0.1)">
            <text class="icon-emoji">❤️</text>
          </view>
          <text class="menu-label">健康信息</text>
          <text class="menu-arrow">›</text>
        </view>

        <view class="menu-item" @click="goToPage('/pages/profile/tags')">
          <view class="menu-icon" style="background: rgba(250, 173, 20, 0.1)">
            <text class="icon-emoji">🏷️</text>
          </view>
          <text class="menu-label">健康标签</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>

      <!-- 设备管理 -->
      <view class="menu-section">
        <view class="menu-item" @click="goToPage('/pages/profile/devices')">
          <view class="menu-icon" style="background: rgba(255, 77, 79, 0.1)">
            <text class="icon-emoji">📱</text>
          </view>
          <text class="menu-label">绑定设备</text>
          <text class="menu-desc">已绑定{{ deviceCount }}台设备</text>
          <text class="menu-arrow">›</text>
        </view>

        <view class="menu-item" @click="goToPage('/pages/profile/family')">
          <view class="menu-icon" style="background: rgba(114, 46, 209, 0.1)">
            <text class="icon-emoji">👨‍👩‍👧‍👦</text>
          </view>
          <text class="menu-label">家庭成员</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>

      <!-- 系统设置 -->
      <view class="menu-section">
        <view class="menu-item" @click="goToPage('/pages/profile/settings')">
          <view class="menu-icon" style="background: rgba(153, 153, 153, 0.1)">
            <text class="icon-emoji">⚙️</text>
          </view>
          <text class="menu-label">设置</text>
          <text class="menu-arrow">›</text>
        </view>

        <view class="menu-item" @click="goToPage('/pages/profile/about')">
          <view class="menu-icon" style="background: rgba(153, 153, 153, 0.1)">
            <text class="icon-emoji">ℹ️</text>
          </view>
          <text class="menu-label">关于</text>
          <text class="menu-desc">v{{ appVersion }}</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>

      <!-- 退出登录 -->
      <view class="logout-section">
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </view>

      <!-- 版权信息 -->
      <view class="copyright">
        <text>© 2024 健康管理系统</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import api from '@/services'

const userStore = useUserStore()

const userInfo = ref({})
const healthStats = ref({})
const deviceCount = ref(0)
const appVersion = ref('1.0.0')

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const info = await api.patient.getProfile()
    userInfo.value = info || {}
  } catch (error) {
    console.error('Load user info error:', error)
  }
}

// 加载健康统计
const loadHealthStats = async () => {
  try {
    const stats = await api.followup.getStats()
    if (stats) {
      healthStats.value = {
        followupCount: stats.completed || 0,
        recordCount: stats.recordCount || 0,
        questionnaireCount: stats.questionnaireCount || 0
      }
    } else {
      // Use mock data when API returns empty
      console.warn('API returned empty data, using mock stats')
      healthStats.value = {
        followupCount: 12,
        recordCount: 48,
        questionnaireCount: 8
      }
    }
  } catch (error) {
    console.error('Load health stats error:', error)
    // Use mock data on error
    console.warn('API failed, using mock stats')
    healthStats.value = {
      followupCount: 12,
      recordCount: 48,
      questionnaireCount: 8
    }
  }
}

// 跳转编辑页面
const goToEditProfile = () => {
  uni.navigateTo({
    url: '/pages/profile/edit'
  })
}

// 跳转页面
const goToPage = (url) => {
  uni.navigateTo({ url })
}

// 退出登录
const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}

onMounted(() => {
  if (userStore.hasLogin) {
    loadUserInfo()
    loadHealthStats()
  }

  // 获取应用版本
  const accountInfo = uni.getAccountInfoSync?.()
  if (accountInfo) {
    appVersion.value = accountInfo.miniProgram?.version || '1.0.0'
  }
})
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: 100vh;
  background: #F8F9FA;
}

.profile-content {
  height: 100vh;
}

.user-card {
  position: relative;
  background: linear-gradient(135deg, #4F95FF 0%, #6BA8FF 100%);
  padding: 60rpx 30rpx 40rpx;
  overflow: hidden;

  .decoration-circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
    pointer-events: none;

    &.circle-1 {
      width: 200rpx;
      height: 200rpx;
      top: -50rpx;
      right: -50rpx;
    }

    &.circle-2 {
      width: 150rpx;
      height: 150rpx;
      bottom: 20rpx;
      left: -30rpx;
      background: rgba(255, 255, 255, 0.05);
    }
  }

  .user-info {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    margin-bottom: 30rpx;

    .avatar-wrapper {
      width: 120rpx;
      height: 120rpx;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.3);
      border: 6rpx solid rgba(255, 255, 255, 0.5);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 24rpx;

      .avatar-emoji {
        font-size: 64rpx;
      }
    }

    .info {
      flex: 1;
      display: flex;
      flex-direction: column;

      .name {
        font-size: 36rpx;
        font-weight: bold;
        color: #FFFFFF;
        margin-bottom: 8rpx;
      }

      .phone {
        font-size: 26rpx;
        color: rgba(255, 255, 255, 0.8);
      }
    }

    .edit-icon {
      font-size: 48rpx;
      color: rgba(255, 255, 255, 0.8);
    }
  }

  .health-tags {
    position: relative;
    z-index: 1;
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;

    .tag-item {
      padding: 8rpx 16rpx;
      background: rgba(255, 255, 255, 0.2);
      color: #FFFFFF;
      border-radius: 8rpx;
      font-size: 24rpx;
    }
  }
}

.stats-card {
  display: flex;
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 40rpx 20rpx;
  margin: -30rpx 30rpx 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);

  .stat-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;

    .stat-icon {
      font-size: 40rpx;
      margin-bottom: 8rpx;
    }

    .stat-value {
      font-size: 48rpx;
      font-weight: bold;
      color: #4F95FF;
      margin-bottom: 8rpx;
    }

    .stat-label {
      font-size: 24rpx;
      color: #999;
    }
  }

  .stat-divider {
    width: 1rpx;
    background: #E8E8E8;
  }
}

.menu-section {
  background: #FFFFFF;
  border-radius: 20rpx;
  margin: 0 30rpx 30rpx;
  overflow: hidden;

  .menu-item {
    display: flex;
    align-items: center;
    padding: 30rpx;
    border-bottom: 1rpx solid #F0F0F0;

    &:last-child {
      border-bottom: none;
    }

    .menu-icon {
      width: 64rpx;
      height: 64rpx;
      border-radius: 12rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20rpx;

      .icon-emoji {
        font-size: 36rpx;
      }
    }

    .menu-label {
      flex: 1;
      font-size: 28rpx;
      color: #333;
    }

    .menu-desc {
      font-size: 24rpx;
      color: #999;
      margin-right: 16rpx;
    }

    .menu-arrow {
      font-size: 40rpx;
      color: #DDD;
    }
  }
}

.logout-section {
  padding: 0 30rpx 30rpx;

  .logout-btn {
    width: 100%;
    height: 88rpx;
    background: #FFFFFF;
    color: #FF4D4F;
    border: 2rpx solid #FF4D4F;
    border-radius: 44rpx;
    font-size: 32rpx;

    &::after {
      border: none;
    }
  }
}

.copyright {
  padding: 40rpx 0;
  text-align: center;

  text {
    font-size: 24rpx;
    color: #CCC;
  }
}
</style>
