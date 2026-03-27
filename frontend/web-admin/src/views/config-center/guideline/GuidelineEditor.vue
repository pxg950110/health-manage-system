<template>
  <div class="guideline-editor">
    <div class="editor-header">
      <div class="header-left">
        <el-button @click="goBack" text>
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <h2 class="page-title">{{ isNew ? '新建指南' : '编辑指南' }}</h2>
      </div>
      <div class="header-actions">
        <el-button @click="handleSaveDraft">保存草稿</el-button>
        <el-button type="primary" @click="handleSubmitReview">提交审核</el-button>
      </div>
    </div>
    <div class="editor-content">
      <el-empty description="指南编辑器开发中...">
        <template #image>
          <el-icon :size="64" color="var(--color-text-tertiary)"><Edit /></el-icon>
        </template>
      </el-empty>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const isNew = computed(() => route.params.id === 'new' || !route.params.id)

function goBack() {
  router.back()
}

function handleSaveDraft() {
  ElMessage.info('保存草稿功能开发中...')
}

function handleSubmitReview() {
  ElMessage.info('提交审核功能开发中...')
}
</script>

<style scoped lang="scss">
.guideline-editor {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 220px);
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.editor-content {
  flex: 1;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
