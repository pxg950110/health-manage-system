<template>
  <div class="health-goal">
    <div class="goal-header">
      <span class="goal-title">{{ goal.title }}</span>
      <el-tag v-if="goal.status" :type="getStatusType(goal.status)" size="small">
        {{ getStatusLabel(goal.status) }}
      </el-tag>
    </div>
    <div class="goal-progress">
      <div class="progress-info">
        <span class="progress-current">{{ goal.current }}{{ goal.unit }}</span>
        <span class="progress-divider">/</span>
        <span class="progress-target">{{ goal.target }}{{ goal.unit }}</span>
      </div>
      <el-progress
        :percentage="progressPercentage"
        :color="progressColor"
        :stroke-width="8"
        :show-text="false"
      />
    </div>
    <div v-if="showDeadline && goal.deadline" class="goal-footer">
      <span class="deadline-label">截止日期：</span>
      <span class="deadline-value" :class="{ 'overdue': isOverdue }">
        {{ formatDate(goal.deadline) }}
      </span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { getRelativeTime, formatDate as formatDateString } from '@/utils/date'

interface HealthGoal {
  title: string
  current: number
  target: number
  unit: string
  status?: 'not-started' | 'in-progress' | 'completed' | 'paused'
  deadline?: string
}

interface Props {
  goal: HealthGoal
  showDeadline?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showDeadline: true
})

const progressPercentage = computed(() => {
  const percentage = (props.goal.current / props.goal.target) * 100
  return Math.min(100, Math.max(0, percentage))
})

const progressColor = computed(() => {
  const p = progressPercentage.value
  if (p >= 100) return '#67C23A'
  if (p >= 50) return '#409EFF'
  if (p >= 25) return '#E6A23C'
  return '#F56C6C'
})

const isOverdue = computed(() => {
  if (!props.goal.deadline) return false
  return new Date(props.goal.deadline) < new Date()
})

function formatDate(date: string): string {
  return formatDateString(date)
}

function getStatusType(status: string): string {
  const map: Record<string, string> = {
    'not-started': 'info',
    'in-progress': 'warning',
    'completed': 'success',
    'paused': 'info'
  }
  return map[status] || 'info'
}

function getStatusLabel(status: string): string {
  const map: Record<string, string> = {
    'not-started': '未开始',
    'in-progress': '进行中',
    'completed': '已完成',
    'paused': '已暂停'
  }
  return map[status] || status
}
</script>

<style scoped>
.health-goal {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #EBEEF5;
}

.goal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.goal-title {
  font-weight: 500;
  color: #303133;
}

.goal-progress {
  margin-bottom: 12px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 12px;
  color: #606266;
}

.progress-current {
  font-weight: 500;
  color: #409EFF;
}

.progress-target {
  color: #909399;
}

.progress-divider {
  color: #DCDFE6;
  margin: 0 4px;
}

.goal-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  padding-top: 8px;
  border-top: 1px solid #F5F7FA;
}

.deadline-label {
  color: #909399;
}

.deadline-value {
  color: #606266;
}

.deadline-value.overdue {
  color: #F56C6C;
}
</style>
