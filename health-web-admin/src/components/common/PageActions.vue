<template>
  <div class="page-actions">
    <slot />
  </div>
</template>

<script setup lang="ts">
// 页面操作按钮容器组件
// 用于放置页面级别的操作按钮，标题已在 Layout.vue 的 header 中显示
</script>

<style scoped>
.page-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
</style>
