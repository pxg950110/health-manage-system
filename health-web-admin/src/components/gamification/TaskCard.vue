<template>
  <div class="task-card">
    <div class="task-header">
      <div class="task-type">
        <el-icon :color="task.color">
          <component :is="task.icon" />
        </el-icon>
        <span>{{ task.type }}</span>
      </div>
      <el-tag :type="task.status === 'completed' ? 'success' : task.status === 'available' ? 'primary' : 'info'" size="small">
        {{ getStatusText(task.status) }}
      </el-tag>
    </div>

    <h4 class="task-title">{{ task.title }}</h4>
    <p class="task-description">{{ task.description }}</p>

    <div class="task-progress">
      <div class="progress-bar">
        <div class="progress-fill" :style="{ width: `${task.progress}%`, background: task.color }"></div>
      </div>
      <span class="progress-text">{{ task.current }} / {{ task.target }}</span>
    </div>

    <div class="task-reward">
      <span class="reward-label">奖励</span>
      <div class="reward-items">
        <span class="reward-points">+{{ task.points }} 积分</span>
        <span v-if="task.exp" class="reward-exp">+{{ task.exp }} EXP</span>
        <span v-if="task.badge" class="reward-badge">
          <el-tag size="small">{{ task.badge }}</el-tag>
        </span>
      </div>
    </div>

    <div class="task-footer">
      <span class="task-deadline">{{ task.deadline }}</span>
      <el-button
        v-if="task.status === 'available'"
        type="primary"
        size="small"
        @click="acceptTask(task)"
      >
        接受
      </el-button>
      <el-button
        v-else-if="task.status === 'in_progress' && task.progress >= 100"
        type="success"
        size="small"
        @click="claimTask(task)"
      >
        领取
      </el-button>
      <el-button
        v-else-if="task.status === 'in_progress'"
        size="small"
        @click="goToTask(task)"
      >
        去完成
      </el-button>
      <el-button
        v-else-if="task.status === 'completed'"
        size="small"
        disabled
      >
        已完成
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { TrendCharts, Monitor, Moon, Trophy } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

interface Task {
  id: string
  type: string
  icon: any
  color: string
  title: string
  description: string
  current: number
  target: number
  progress: number
  status: 'available' | 'in_progress' | 'completed'
  points: number
  exp?: number
  badge?: string
  deadline: string
}

const props = defineProps<{
  task: Task
}>()

const emit = defineEmits<{
  accept: [task: Task]
  claim: [task: Task]
  navigate: [task: Task]
}>()

function getStatusText(status: string): string {
  const statusMap: Record<string, string> = {
    available: '可接受',
    in_progress: '进行中',
    completed: '已完成'
  }
  return statusMap[status] || status
}

function acceptTask(task: Task) {
  emit('accept', task)
}

function claimTask(task: Task) {
  emit('claim', task)
  ElMessage.success(`领取成功！获得 ${task.points} 积分`)
}

function goToTask(task: Task) {
  emit('navigate', task)
}
</script>

<style scoped>
.task-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s;
}

.task-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.task-type {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #606266;
}

.task-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.task-description {
  margin: 0 0 16px;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.task-progress {
  margin-bottom: 12px;
}

.progress-bar {
  height: 6px;
  background: #e4e7ed;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 4px;
}

.progress-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 12px;
  color: #606266;
  text-align: right;
}

.task-reward {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 6px;
  margin-bottom: 12px;
}

.reward-label {
  font-size: 12px;
  color: #909399;
}

.reward-items {
  display: flex;
  gap: 12px;
}

.reward-points {
  font-size: 14px;
  font-weight: 600;
  color: #e6a23c;
}

.reward-exp {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-deadline {
  font-size: 12px;
  color: #909399;
}
</style>
