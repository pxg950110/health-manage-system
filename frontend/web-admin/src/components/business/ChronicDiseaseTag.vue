<template>
  <div class="chronic-disease-tag" :class="`status-${status}`">
    <div class="disease-icon">
      <el-icon :size="20"><component :is="icon" /></el-icon>
    </div>
    <div class="disease-info">
      <div class="disease-name">{{ disease.name }}</div>
      <div class="disease-meta">
        <span v-if="disease.diagnosisDate">确诊: {{ disease.diagnosisDate }}</span>
        <span v-if="disease.severity" class="severity">严重程度: {{ severityText }}</span>
      </div>
    </div>
    <div class="disease-status">
      <el-tag :type="statusTagType" size="small">{{ statusText }}</el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { FirstAidKit } from '@element-plus/icons-vue'

interface Disease {
  name: string
  diagnosisDate?: string
  severity?: 'mild' | 'moderate' | 'severe'
  status?: 'active' | 'controlled' | 'remission'
}

const props = withDefaults(defineProps<{
  disease: Disease
  icon?: any
  status?: 'active' | 'controlled' | 'remission'
}>(), {
  icon: FirstAidKit
})

const statusTagType = computed(() => {
  const s = props.status || props.disease.status
  if (s === 'active') return 'danger'
  if (s === 'controlled') return 'warning'
  return 'success'
})

const statusText = computed(() => {
  const s = props.status || props.disease.status
  if (s === 'active') return '活动期'
  if (s === 'controlled') return '控制中'
  return '缓解期'
})

const severityText = computed(() => {
  const s = props.disease.severity
  if (s === 'mild') return '轻度'
  if (s === 'moderate') return '中度'
  if (s === 'severe') return '重度'
  return ''
})
</script>

<style scoped>
.chronic-disease-tag {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  transition: all 0.3s;
}

.chronic-disease-tag:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chronic-disease-tag.status-active {
  border-left: 3px solid #f56c6c;
}

.chronic-disease-tag.status-controlled {
  border-left: 3px solid #e6a23c;
}

.chronic-disease-tag.status-remission {
  border-left: 3px solid #67c23a;
}

.disease-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  color: #606266;
}

.disease-info {
  flex: 1;
}

.disease-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.disease-meta {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  display: flex;
  gap: 12px;
}

.disease-status {
  margin-left: 12px;
}
</style>
