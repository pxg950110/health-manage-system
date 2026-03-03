<template>
  <teleport to="body">
    <transition-group name="message" tag="div" class="h-message-container">
      <div
        v-for="msg in messages"
        :key="msg.id"
        class="h-message"
        :class="[`h-message--${msg.type}`, { 'is-closable': msg.showClose }]"
      >
        <el-icon class="h-message__icon">
          <component :is="getMessageIcon(msg.type)" />
        </el-icon>
        <span class="h-message__content">{{ msg.content }}</span>
        <el-icon v-if="msg.showClose" class="h-message__close" @click="close(msg.id)">
          <Close />
        </el-icon>
      </div>
    </transition-group>
  </teleport>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Close, Success, Warning, InfoFilled, CircleClose } from '@element-plus/icons-vue'

export interface MessageOptions {
  type?: 'success' | 'warning' | 'info' | 'error'
  content: string
  duration?: number
  showClose?: boolean
}

interface MessageItem extends MessageOptions {
  id: number
}

const messages = ref<MessageItem[]>([])
let messageId = 0

function getMessageIcon(type: string) {
  const iconMap: Record<string, any> = {
    success: Success,
    warning: Warning,
    info: InfoFilled,
    error: CircleClose
  }
  return iconMap[type] || InfoFilled
}

function close(id: number) {
  const index = messages.value.findIndex((m) => m.id === id)
  if (index > -1) {
    messages.value.splice(index, 1)
  }
}

function show(options: MessageOptions) {
  const id = ++messageId
  const msg: MessageItem = {
    id,
    type: options.type || 'info',
    content: options.content,
    duration: options.duration ?? 3000,
    showClose: options.showClose ?? false
  }
  messages.value.push(msg)

  if (msg.duration > 0) {
    setTimeout(() => close(id), msg.duration)
  }

  return { close: () => close(id) }
}

function success(content: string) {
  return show({ type: 'success', content })
}

function warning(content: string) {
  return show({ type: 'warning', content })
}

function info(content: string) {
  return show({ type: 'info', content })
}

function error(content: string) {
  return show({ type: 'error', content })
}

defineExpose({
  show,
  success,
  warning,
  info,
  error
})
</script>

<style lang="scss" scoped>
.h-message-container {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 9999;
  display: flex;
  flex-direction: column;
  gap: 10px;
  pointer-events: none;
}

.h-message {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background-color: #fff;
  border-radius: $border-radius-base;
  box-shadow: $box-shadow-dark;
  min-width: 300px;
  pointer-events: auto;

  &__icon {
    font-size: 18px;
  }

  &__content {
    flex: 1;
    font-size: 14px;
  }

  &__close {
    cursor: pointer;
    font-size: 16px;
    color: $text-secondary;

    &:hover {
      color: $text-primary;
    }
  }

  &--success {
    border-left: 4px solid $success-color;
    .h-message__icon {
      color: $success-color;
    }
  }

  &--warning {
    border-left: 4px solid $warning-color;
    .h-message__icon {
      color: $warning-color;
    }
  }

  &--info {
    border-left: 4px solid $info-color;
    .h-message__icon {
      color: $info-color;
    }
  }

  &--error {
    border-left: 4px solid $danger-color;
    .h-message__icon {
      color: $danger-color;
    }
  }

  &.is-closable {
    min-width: 350px;
  }
}

.message-enter-active,
.message-leave-active {
  transition: all 0.3s;
}

.message-enter-from,
.message-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}
</style>
