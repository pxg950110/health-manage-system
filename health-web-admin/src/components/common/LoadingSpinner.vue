<template>
  <div class="loading-container" :class="{ 'full-screen': fullScreen }">
    <div class="loading-content">
      <!-- 主加载动画 -->
      <div class="loading-spinner">
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
        <div class="spinner-core"></div>
      </div>
      
      <!-- 加载文本 -->
      <div class="loading-text" v-if="text">
        {{ text }}
        <span class="loading-dots">
          <span>.</span>
          <span>.</span>
          <span>.</span>
        </span>
      </div>
      
      <!-- 进度条 -->
      <div class="loading-progress" v-if="showProgress">
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: progress + '%' }"></div>
        </div>
        <div class="progress-text">{{ progress }}%</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  text?: string
  fullScreen?: boolean
  showProgress?: boolean
  progress?: number
}

withDefaults(defineProps<Props>(), {
  text: '加载中',
  fullScreen: false,
  showProgress: false,
  progress: 0
})
</script>

<style scoped lang="scss">
.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  
  &.full-screen {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(10, 20, 50, 0.95);
    z-index: 9999;
  }
}

.loading-content {
  text-align: center;
}

.loading-spinner {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
}

.spinner-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 3px solid transparent;
  
  &:nth-child(1) {
    border-top-color: #00ffff;
    animation: spin 1.5s linear infinite;
  }
  
  &:nth-child(2) {
    border-right-color: #ff00ff;
    animation: spin 1.5s linear infinite reverse;
    animation-delay: 0.2s;
  }
  
  &:nth-child(3) {
    border-bottom-color: #00ff88;
    animation: spin 1.5s linear infinite;
    animation-delay: 0.4s;
  }
}

.spinner-core {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 20px;
  height: 20px;
  background: linear-gradient(135deg, #00ffff, #ff00ff);
  border-radius: 50%;
  animation: pulse 1s ease-in-out infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 1; }
  50% { transform: translate(-50%, -50%) scale(1.2); opacity: 0.7; }
}

.loading-text {
  color: #00ffff;
  font-size: 16px;
  margin-bottom: 16px;
}

.loading-dots {
  span {
    animation: dots 1.4s infinite;
    
    &:nth-child(2) { animation-delay: 0.2s; }
    &:nth-child(3) { animation-delay: 0.4s; }
  }
}

@keyframes dots {
  0%, 20% { opacity: 0; }
  50% { opacity: 1; }
  100% { opacity: 0; }
}

.loading-progress {
  width: 200px;
  margin: 0 auto;
}

.progress-bar {
  height: 4px;
  background: rgba(0, 255, 255, 0.2);
  border-radius: 2px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #00ffff, #00ff88);
  transition: width 0.3s ease;
  border-radius: 2px;
}

.progress-text {
  color: #888;
  font-size: 12px;
  margin-top: 8px;
}
</style>
