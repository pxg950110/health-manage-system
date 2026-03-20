<template>
  <div class="guidelines-widget">
    <div class="widget-header">
      <h4 class="widget-title">
        <el-icon><Document /></el-icon>
        诊疗指南
      </h4>
      <el-button text size="small" @click="showAllGuidelines">
        查看全部
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </div>

    <div class="guidelines-list">
      <div
        v-for="guideline in guidelines"
        :key="guideline.id"
        class="guideline-item"
        @click="openGuideline(guideline)"
      >
        <div class="guideline-icon" :class="guideline.type">
          <el-icon><component :is="getTypeIcon(guideline.type)" /></el-icon>
        </div>
        <div class="guideline-content">
          <div class="guideline-title">{{ guideline.title }}</div>
          <div class="guideline-meta">
            <span class="guideline-source">{{ guideline.source }}</span>
            <span class="guideline-date">{{ guideline.publishDate }}</span>
          </div>
        </div>
        <el-icon class="guideline-arrow"><ArrowRight /></el-icon>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, ArrowRight, Reading, Collection, WarningFilled } from '@element-plus/icons-vue'

interface Guideline {
  id: string
  title: string
  type: 'clinical' | 'drug' | 'emergency'
  source: string
  publishDate: string
  url?: string
}

const props = defineProps<{
  diseaseType?: string
  config?: Record<string, any>
}>()

const guidelines = ref<Guideline[]>([
  {
    id: '1',
    title: '慢阻肺诊断、治疗与预防全球策略(GOLD) 2024',
    type: 'clinical',
    source: 'GOLD',
    publishDate: '2024-01'
  },
  {
    id: '2',
    title: '中国慢阻肺诊治指南(2021年修订版)',
    type: 'clinical',
    source: '中华医学会',
    publishDate: '2021-03'
  },
  {
    id: '3',
    title: '慢阻肺急性加重(AECOPD)诊治专家共识',
    type: 'emergency',
    source: '中国呼吸科专家组',
    publishDate: '2023-06'
  }
])

const getTypeIcon = (type: string) => {
  const icons: Record<string, any> = {
    clinical: Reading,
    drug: Collection,
    emergency: WarningFilled
  }
  return icons[type] || Document
}

const openGuideline = (guideline: Guideline) => {
  if (guideline.url) {
    window.open(guideline.url, '_blank')
  } else {
    ElMessage.info(`打开指南: ${guideline.title}`)
  }
}

const showAllGuidelines = () => {
  ElMessage.info('查看所有诊疗指南')
}

onMounted(() => {
  // TODO: Load guidelines from API based on diseaseType
})
</script>

<style scoped lang="scss">
.guidelines-widget {
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  padding: 16px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.widget-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.widget-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;

  .el-icon {
    color: var(--disease-color, var(--color-primary));
  }
}

.guidelines-list {
  flex: 1;
  overflow-y: auto;
}

.guideline-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);

  &:hover {
    background: var(--color-bg-secondary);

    .guideline-arrow {
      opacity: 1;
      transform: translateX(4px);
    }
  }

  &:not(:last-child) {
    border-bottom: 1px solid var(--color-border-light);
  }
}

.guideline-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  .el-icon {
    font-size: 18px;
  }

  &.clinical {
    background: rgba(59, 130, 246, 0.1);
    color: #3B82F6;
  }

  &.drug {
    background: rgba(139, 92, 246, 0.1);
    color: #8B5CF6;
  }

  &.emergency {
    background: rgba(239, 68, 68, 0.1);
    color: #EF4444;
  }
}

.guideline-content {
  flex: 1;
  min-width: 0;
}

.guideline-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.guideline-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.guideline-arrow {
  flex-shrink: 0;
  color: var(--color-text-tertiary);
  opacity: 0;
  transition: all var(--transition-fast);
}
</style>
