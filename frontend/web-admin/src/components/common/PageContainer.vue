<template>
  <div class="page-container">
    <slot></slot>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.page-container {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}
</style>
