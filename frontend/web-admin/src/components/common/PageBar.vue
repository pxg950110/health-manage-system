<template>
  <div class="page-bar">
    <div class="page-bar-left">
      <el-icon v-if="icon" :size="22" color="#3B82F6">
        <component :is="icon" />
      </el-icon>
      <h1 class="page-bar-title">{{ title }}</h1>
      <slot name="badge" />
    </div>
    <div class="page-bar-right">
      <slot name="actions" />
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  icon?: string
}>()
</script>

<style scoped>
.page-bar {
  height: 64px;
  background: #FFFFFF;
  border-bottom: 1px solid #E5E7EB;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
}

.page-bar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-bar-title {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 20px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.page-bar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>