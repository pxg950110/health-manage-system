<template>
  <div class="h-loading" :class="{ 'is-fullscreen': fullscreen }" v-if="modelValue">
    <div class="h-loading__spinner">
      <div class="spinner-item" v-for="i in 12" :key="i" :style="{ animationDelay: `${i * 0.1}s` }"></div>
    </div>
    <div v-if="text" class="h-loading__text">{{ text }}</div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  modelValue: boolean
  text?: string
  fullscreen?: boolean
}

defineProps<Props>()
</script>

<style lang="scss" scoped>
.h-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;

  &.is-fullscreen {
    position: fixed;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
    background-color: rgba(255, 255, 255, 0.9);
    z-index: 9999;
  }

  &__spinner {
    position: relative;
    width: 40px;
    height: 40px;

    .spinner-item {
      position: absolute;
      width: 3px;
      height: 12px;
      background-color: $primary-color;
      border-radius: 2px;
      top: 0;
      left: 50%;
      transform-origin: center 20px;
      animation: spinner-fade 1s linear infinite;

      @for $i from 1 through 12 {
        &:nth-child(#{$i}) {
          transform: rotate(#{$i * 30}deg) translateY(-10px);
        }
      }
    }
  }

  &__text {
    margin-top: 16px;
    color: $text-secondary;
    font-size: 14px;
  }
}

@keyframes spinner-fade {
  0%, 100% {
    opacity: 0.3;
  }
  50% {
    opacity: 1;
  }
}
</style>
