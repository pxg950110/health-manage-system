<template>
  <div class="guideline-list">
    <div class="page-header">
      <h2 class="page-title">{{ $t('configCenter.guidelineList') }}</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        {{ $t('configCenter.createGuideline') }}
      </el-button>
    </div>
    <div class="content-area">
      <el-empty description="指南文件管理功能开发中...">
        <el-button type="primary" @click="handleCreate">创建指南文档</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()

function handleCreate() {
  router.push('/config-center/guideline/new/edit')
}
</script>

<style scoped lang="scss">
.guideline-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
