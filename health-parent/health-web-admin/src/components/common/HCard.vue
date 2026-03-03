<template>
  <div class="h-card" :class="{ 'is-shadow': shadow, 'is-hoverable': hoverable }">
    <div v-if="$slots.header || title" class="h-card__header">
      <slot name="header">
        <span class="h-card__title">{{ title }}</span>
        <div class="h-card__extra">
          <slot name="extra" />
        </div>
      </slot>
    </div>
    <div class="h-card__body" :class="{ 'no-padding': noPadding }">
      <slot />
    </div>
    <div v-if="$slots.footer" class="h-card__footer">
      <slot name="footer" />
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  title?: string
  shadow?: boolean
  hoverable?: boolean
  noPadding?: boolean
}

withDefaults(defineProps<Props>(), {
  shadow: true,
  hoverable: false,
  noPadding: false
})
</script>

<style lang="scss" scoped>
.h-card {
  background-color: #fff;
  border-radius: $border-radius-base;
  border: 1px solid $border-lighter;
  transition: all 0.3s;

  &.is-shadow {
    box-shadow: $box-shadow-base;
  }

  &.is-hoverable:hover {
    box-shadow: $box-shadow-light;
    transform: translateY(-2px);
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

  &__extra {
    display: flex;
    gap: 8px;
  }

  &__body {
    padding: 20px;

    &.no-padding {
      padding: 0;
    }
  }

  &__footer {
    padding: 12px 20px;
    border-top: 1px solid $border-lighter;
  }
}
</style>
