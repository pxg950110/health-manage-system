<template>
  <transition name="dialog-fade">
    <div v-if="modelValue" class="h-dialog-overlay" @click.self="handleClose">
      <div class="h-dialog" :class="[`h-dialog--${size}`]" :style="dialogStyle">
        <div class="h-dialog__header">
          <slot name="title">
            <span class="h-dialog__title">{{ title }}</span>
          </slot>
          <el-icon class="h-dialog__close" @click="handleClose">
            <Close />
          </el-icon>
        </div>
        <div class="h-dialog__body">
          <slot />
        </div>
        <div v-if="$slots.footer" class="h-dialog__footer">
          <slot name="footer" />
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Close } from '@element-plus/icons-vue'

interface Props {
  modelValue: boolean
  title?: string
  width?: string | number
  size?: 'small' | 'default' | 'large'
  fullscreen?: boolean
  closeOnClickModal?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'default',
  closeOnClickModal: true
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  close: []
}>()

const dialogStyle = computed(() => {
  if (props.fullscreen) return {}
  return props.width ? { width: typeof props.width === 'number' ? `${props.width}px` : props.width } : {}
})

function handleClose() {
  if (props.closeOnClickModal) {
    emit('update:modelValue', false)
    emit('close')
  }
}
</script>

<style lang="scss" scoped>
.h-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
}

.h-dialog {
  background-color: #fff;
  border-radius: $border-radius-base;
  box-shadow: $box-shadow-dark;
  display: flex;
  flex-direction: column;
  max-height: 90vh;

  &--small {
    width: 400px;
  }

  &--default {
    width: 600px;
  }

  &--large {
    width: 800px;
  }

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    border-bottom: 1px solid $border-lighter;
  }

  &__title {
    font-size: 16px;
    font-weight: 500;
    color: $text-primary;
  }

  &__close {
    font-size: 20px;
    cursor: pointer;
    color: $text-secondary;
    transition: color 0.3s;

    &:hover {
      color: $text-primary;
    }
  }

  &__body {
    padding: 20px;
    overflow-y: auto;
    flex: 1;
  }

  &__footer {
    padding: 12px 20px;
    border-top: 1px solid $border-lighter;
    display: flex;
    justify-content: flex-end;
    gap: 12px;
  }
}

.dialog-fade-enter-active,
.dialog-fade-leave-active {
  transition: opacity 0.3s;

  .h-dialog {
    transition: transform 0.3s, opacity 0.3s;
  }
}

.dialog-fade-enter-from,
.dialog-fade-leave-to {
  opacity: 0;

  .h-dialog {
    transform: scale(0.9);
  }
}
</style>
