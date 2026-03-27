<template>
  <div :class="['alert-card', `alert-card--${alert.severity?.toLowerCase()}`, { 'alert-card--unread': !isRead }]">
    <div class="alert-card__header">
      <div class="alert-card__type">
        <el-icon :size="20">
          <Warning v-if="alert.severity === 'CRITICAL'" />
          <WarningFilled v-else-if="alert.severity === 'HIGH'" />
          <InfoFilled v-else />
        </el-icon>
        <span class="alert-card__type-text">{{ getAlertTypeName(alert.alert_type) }}</span>
      </div>
      <div :class="['alert-card__severity', `severity--${alert.severity?.toLowerCase()}`]">
        {{ getSeverityText(alert.severity) }}
      </div>
    </div>

    <div class="alert-card__body">
      <h4 class="alert-card__title">{{ alert.metric_name || '健康预警' }}</h4>
      <p class="alert-card__message">{{ alert.message }}</p>

      <div v-if="alert.detected_value" class="alert-card__value">
        <span class="value-label">检测值:</span>
        <span class="value-number">{{ alert.detected_value }}</span>
        <span v-if="alert.normal_min || alert.normal_max" class="value-range">
          (正常范围: {{ alert.normal_min || '-' }} ~ {{ alert.normal_max || '-' }})
        </span>
      </div>
    </div>

    <div class="alert-card__footer">
      <span class="alert-card__time">{{ formatTime(alert.created_at) }}</span>
      <div class="alert-card__actions">
        <el-button v-if="!isRead" size="small" text @click="handleMarkRead">标记已读</el-button>
        <el-button v-if="!alert.is_resolved" size="small" type="primary" @click="handleResolve">处理</el-button>
        <el-tag v-else type="success" size="small">已解决</el-tag>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Warning, WarningFilled, InfoFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { healthAlertApi } from '@/api/healthAlert'
import type { HealthAlert } from '@/api/healthAlert'

interface Props {
  alert: HealthAlert
}

const props = defineProps<Props>()
const emit = defineEmits<{
  refresh: []
  resolve: [alert: HealthAlert]
}>()

const isRead = computed(() => props.alert.is_read)

function getAlertTypeName(type: string): string {
  const typeMap: Record<string, string> = {
    BLOOD_PRESSURE: '血压预警',
    BLOOD_GLUCOSE: '血糖预警',
    HEART_RATE: '心率预警',
    WEIGHT: '体重预警',
    MEDICATION: '用药提醒'
  }
  return typeMap[type] || type
}

function getSeverityText(severity?: string): string {
  const severityMap: Record<string, string> = {
    CRITICAL: '紧急',
    HIGH: '高',
    MEDIUM: '中',
    LOW: '低'
  }
  return severityMap[severity || ''] || severity || '未知'
}

function formatTime(time: string): string {
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  return date.toLocaleDateString('zh-CN')
}

async function handleMarkRead() {
  try {
    await healthAlertApi.markAsRead(props.alert.id)
    emit('refresh')
    ElMessage.success('已标记为已读')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

function handleResolve() {
  emit('resolve', props.alert)
}
</script>

<style scoped>
.alert-card {
  border-radius: 8px;
  padding: 16px;
  background: #fff;
  border: 1px solid #e4e7ed;
  transition: all 0.3s;
  cursor: pointer;
}

.alert-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.alert-card--unread {
  border-left: 4px solid var(--el-color-primary);
}

.alert-card--critical {
  background: linear-gradient(135deg, #fff5f5 0%, #fff 100%);
}

.alert-card--high {
  background: linear-gradient(135deg, #fff7e6 0%, #fff 100%);
}

.alert-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.alert-card__type {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 14px;
}

.alert-card__severity {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.severity--critical {
  background: #fef0f0;
  color: #f56c6c;
}

.severity--high {
  background: #fdf6ec;
  color: #e6a23c;
}

.severity--medium {
  background: #f4f4f5;
  color: #909399;
}

.severity--low {
  background: #f0f9ff;
  color: #409eff;
}

.alert-card__title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.alert-card__message {
  margin: 0 0 12px;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.alert-card__value {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
  font-size: 14px;
}

.value-number {
  font-weight: 600;
  color: #303133;
}

.value-range {
  color: #909399;
  font-size: 12px;
}

.alert-card__footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
}

.alert-card__time {
  font-size: 12px;
  color: #909399;
}

.alert-card__actions {
  display: flex;
  gap: 8px;
}
</style>
