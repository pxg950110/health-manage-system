<template>
  <el-descriptions
    :column="column"
    :border="border"
    :size="size"
    :title="title"
    v-bind="$attrs"
  >
    <slot></slot>
  </el-descriptions>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  column?: number
  border?: boolean
  size?: 'large' | 'default' | 'small'
  title?: string
}>(), {
  column: 3,
  border: true,
  size: 'default'
})
</script>
