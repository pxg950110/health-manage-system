<template>
  <div class="h-button" :class="[`h-button--${type}`, `h-button--${size}`, { 'is-disabled': disabled }]" @click="handleClick">
    <el-icon v-if="loading" class="is-loading"><Loading /></el-icon>
    <el-icon v-else-if="icon"><component :is="icon" /></el-icon>
    <span v-if="$slots.default"><slot /></span>
  </div>
</template>

<script setup lang="ts">
import { Loading } from '@element-plus/icons-vue'

interface Props {
  type?: 'primary' | 'success' | 'warning' | 'danger' | 'info' | 'text'
  size?: 'small' | 'default' | 'large'
  icon?: string
  loading?: boolean
  disabled?: boolean
}

defineProps<Props>()

const emit = defineEmits<{
  click: [event: MouseEvent]
}>()

function handleClick(event: MouseEvent) {
  emit('click', event)
}
</script>

<style lang="scss" scoped>
.h-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px 16px;
  font-size: 14px;
  border-radius: $border-radius-base;
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.3s;
  user-select: none;

  &:hover {
    opacity: 0.8;
  }

  &:active {
    transform: scale(0.98);
  }

  &.is-disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }

  // 类型
  &--primary {
    background-color: $primary-color;
    color: #fff;

    &:hover {
      background-color: lighten($primary-color, 10%);
    }
  }

  &--success {
    background-color: $success-color;
    color: #fff;
  }

  &--warning {
    background-color: $warning-color;
    color: #fff;
  }

  &--danger {
    background-color: $danger-color;
    color: #fff;
  }

  &--info {
    background-color: $info-color;
    color: #fff;
  }

  &--text {
    background-color: transparent;
    color: $primary-color;

    &:hover {
      background-color: rgba($primary-color, 0.1);
    }
  }

  // 尺寸
  &--small {
    padding: 6px 12px;
    font-size: 12px;
  }

  &--large {
    padding: 10px 20px;
    font-size: 16px;
  }

  .el-icon {
    font-size: inherit;

    &.is-loading {
      animation: rotating 1s linear infinite;
    }
  }
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
