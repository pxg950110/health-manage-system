<template>
  <div class="guideline-detail">
    <div class="page-header">
      <el-button @click="goBack" text>
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
      <h2 class="page-title">指南详情: {{ id }}</h2>
    </div>
    <div class="content-area">
      <el-empty description="指南详情页面开发中..." />
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const id = route.params.id as string

function goBack() {
  router.push('/config-center/guideline/list')
}
</script>

<style scoped lang="scss">
.guideline-detail {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.content-area {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 40px;
  border: 1px solid var(--color-border-light);
}
</style>
