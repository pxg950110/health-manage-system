<script setup>
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

onLaunch(() => {
  console.log('App Launch')
  // 检查登录状态
  userStore.checkLogin()
})

onShow(() => {
  console.log('App Show')
})

onHide(() => {
  console.log('App Hide')
})
</script>

<style lang="scss">
/* 全局样式 */
@import '@/static/styles/common.scss';

:root {
  --color-primary: #4F95FF;
  --color-primary-light: #EFF6FF;
  --color-secondary: #0EA5E9;
  --color-success: #10B981;
  --color-success-light: #ECFDF5;
  --color-warning: #F59E0B;
  --color-warning-light: #FFFBEB;
  --color-danger: #EF4444;
  --color-danger-light: #FEF2F2;
  --color-bg: #F8FAFC;
  --color-card: #FFFFFF;
  --color-text: #18181B;
  --color-text-secondary: #71717A;
  --color-text-tertiary: #A1A1AA;
  --color-border: #E4E4E7;
  --color-border-light: #F4F4F5;
}

page {
  background-color: var(--color-bg);
  font-size: 14px;
  line-height: 1.6;
  color: var(--color-text);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

/* 重置样式 */
* {
  box-sizing: border-box;
}

/* 通用类 */
.container {
  padding: 0 30rpx;
}

.flex {
  display: flex;
}

.flex-row {
  flex-direction: row;
}

.flex-column {
  flex-direction: column;
}

.justify-center {
  justify-content: center;
}

.justify-between {
  justify-content: space-between;
}

.align-center {
  align-items: center;
}

.text-center {
  text-align: center;
}

.text-primary {
  color: #4F95FF;
}

.text-success {
  color: #52C41A;
}

.text-warning {
  color: #FAAD14;
}

.text-danger {
  color: #FF4D4F;
}

.text-info {
  color: #999;
}

.bg-primary {
  background-color: #4F95FF;
}

.bg-white {
  background-color: #FFFFFF;
}

/* 卡片样式 */
.card {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

/* 按钮样式 */
.btn {
  padding: 20rpx 40rpx;
  border-radius: 12rpx;
  font-size: 32rpx;
  text-align: center;
  transition: all 0.3s;
}

.btn-primary {
  background-color: #4F95FF;
  color: #FFFFFF;
}

.btn-default {
  background-color: #F5F5F5;
  color: #333;
}

.btn-outline {
  border: 2rpx solid #4F95FF;
  color: #4F95FF;
  background-color: transparent;
}

/* 标签样式 */
.tag {
  display: inline-block;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
}

.tag-primary {
  background-color: rgba(79, 149, 255, 0.1);
  color: #4F95FF;
}

.tag-success {
  background-color: rgba(16, 185, 129, 0.1);
  color: #10B981;
}

.tag-warning {
  background-color: rgba(245, 158, 11, 0.1);
  color: #F59E0B;
}

.tag-danger {
  background-color: rgba(239, 68, 68, 0.1);
  color: #EF4444;
}

/* 分割线 */
.divider {
  height: 1rpx;
  background-color: #E8E8E8;
  margin: 30rpx 0;
}

/* 安全区域 */
.safe-area-inset-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;

  .empty-icon {
    width: 200rpx;
    height: 200rpx;
    margin-bottom: 30rpx;
    opacity: 0.5;
  }

  .empty-text {
    color: #999;
    font-size: 28rpx;
  }
}

/* 加载状态 */
.loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 0;

  .loading-spinner {
    width: 40rpx;
    height: 40rpx;
    border: 4rpx solid #F3F3F3;
    border-top: 4rpx solid #4F95FF;
    border-radius: 50%;
    animation: spin 1s linear infinite;
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
