<template>
  <transition :name="transitionName">
    <div v-if="visible" class="notification-container" :class="type">
      <div class="notification-icon">
        <el-icon v-if="type === 'success'"><CircleCheck /></el-icon>
        <el-icon v-else-if="type === 'error'"><CircleClose /></el-icon>
        <el-icon v-else-if="type === 'warning'"><Warning /></el-icon>
        <el-icon v-else><InfoFilled /></el-icon>
      </div>
      <div class="notification-content">
        <div class="notification-title" v-if="title">{{ title }}</div>
        <div class="notification-message">{{ message }}</div>
      </div>
      <button class="notification-close" @click="close">
        <el-icon><Close /></el-icon>
      </button>
      <div class="notification-progress" v-if="showProgress">
        <div class="progress-bar" :style="{ animationDuration: duration + 'ms' }"></div>
      </div>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { CircleCheck, CircleClose, Warning, InfoFilled, Close } from '@element-plus/icons-vue'

interface Props {
  type?: 'success' | 'error' | 'warning' | 'info'
  title?: string
  message: string
  duration?: number
  showProgress?: boolean
  transitionName?: string
}

const props = withDefaults(defineProps<Props>(), {
  type: 'info',
  duration: 3000,
  showProgress: true,
  transitionName: 'notification-fade'
})

const emit = defineEmits(['close'])

const visible = ref(false)

const close = () => {
  visible.value = false
  setTimeout(() => {
    emit('close')
  }, 300)
}

onMounted(() => {
  visible.value = true
  
  if (props.duration > 0) {
    setTimeout(() => {
      close()
    }, props.duration)
  }
})
</script>

<style scoped lang="scss">
.notification-container {
  position: fixed;
  top: 20px;
  right: 20px;
  min-width: 300px;
  max-width: 400px;
  padding: 16px;
  border-radius: 8px;
  background: rgba(10, 20, 50, 0.95);
  border: 1px solid rgba(0, 255, 255, 0.3);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: flex-start;
  gap: 12px;
  z-index: 10000;
  overflow: hidden;
  
  &.success {
    border-color: rgba(0, 255, 136, 0.5);
    
    .notification-icon { color: #00ff88; }
    .progress-bar { background: #00ff88; }
  }
  
  &.error {
    border-color: rgba(255, 68, 68, 0.5);
    
    .notification-icon { color: #ff4444; }
    .progress-bar { background: #ff4444; }
  }
  
  &.warning {
    border-color: rgba(255, 170, 0, 0.5);
    
    .notification-icon { color: #ffaa00; }
    .progress-bar { background: #ffaa00; }
  }
  
  &.info {
    .notification-icon { color: #00ffff; }
    .progress-bar { background: #00ffff; }
  }
}

.notification-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  color: #fff;
  font-weight: 600;
  margin-bottom: 4px;
}

.notification-message {
  color: #ccc;
  font-size: 14px;
  line-height: 1.5;
}

.notification-close {
  background: none;
  border: none;
  color: #888;
  cursor: pointer;
  padding: 4px;
  transition: color 0.2s;
  
  &:hover {
    color: #fff;
  }
}

.notification-progress {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: rgba(255, 255, 255, 0.1);
}

.progress-bar {
  height: 100%;
  animation: progress linear forwards;
}

@keyframes progress {
  from { width: 100%; }
  to { width: 0%; }
}

// 过渡动画
.notification-fade-enter-active,
.notification-fade-leave-active {
  transition: all 0.3s ease;
}

.notification-fade-enter-from {
  opacity: 0;
  transform: translateX(100%);
}

.notification-fade-leave-to {
  opacity: 0;
  transform: translateX(100%);
}
</style>
