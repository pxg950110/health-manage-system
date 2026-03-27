<template>
  <div class="dictionary-detail">
    <div class="page-header">
      <el-button @click="goBack" text>
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
      <h2 class="page-title">字典详情: {{ code }}</h2>
    </div>
    <div class="content-area">
      <el-empty description="字典详情页面开发中..." />
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const code = route.params.code as string

function goBack() {
  router.push('/config-center/dictionary/list')
}
</script>

<style scoped lang="scss">
.dictionary-detail {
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
