<template>
  <div class="achievement-center">
    <div class="center-header">
      <h2>成就中心</h2>
      <div class="user-stats">
        <div class="stat-item">
          <span class="stat-value">{{ userStats.points }}</span>
          <span class="stat-label">积分</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ userStats.level }}</span>
          <span class="stat-label">等级</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ userStats.badges }}</span>
          <span class="stat-label">勋章</span>
        </div>
      </div>
    </div>

    <!-- 等级进度 -->
    <div class="level-progress">
      <div class="progress-info">
        <span class="current-level">Lv.{{ userStats.level }}</span>
        <span class="next-level">Lv.{{ userStats.level + 1 }}</span>
        <span class="progress-text">{{ userStats.exp }} / {{ userStats.nextLevelExp }} EXP</span>
      </div>
      <el-progress :percentage="expPercentage" :stroke-width="12" />
    </div>

    <!-- 勋章展示 -->
    <div class="badges-section">
      <div class="section-header">
        <h3>我的勋章</h3>
        <el-link type="primary" @click="goToBadges">查看全部</el-link>
      </div>
      <div class="badges-grid">
        <div
          v-for="badge in earnedBadges"
          :key="badge.id"
          class="badge-item earned"
        >
          <div class="badge-icon" :style="{ background: badge.color }">
            <span class="badge-emoji">{{ badge.emoji }}</span>
          </div>
          <div class="badge-info">
            <span class="badge-name">{{ badge.name }}</span>
            <span class="badge-date">{{ formatDate(badge.earnedAt) }}</span>
          </div>
        </div>
        <div
          v-for="badge in lockedBadges.slice(0, 2)"
          :key="badge.id"
          class="badge-item locked"
        >
          <div class="badge-icon">
            <el-icon><Lock /></el-icon>
          </div>
          <div class="badge-info">
            <span class="badge-name">{{ badge.name }}</span>
            <span class="badge-require">{{ badge.requirement }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 每日任务 -->
    <div class="tasks-section">
      <div class="section-header">
        <h3>每日任务</h3>
        <el-tag type="success">{{ completedTasks }}/{{ totalTasks }} 完成</el-tag>
      </div>
      <div class="tasks-list">
        <div
          v-for="task in dailyTasks"
          :key="task.id"
          :class="['task-item', { completed: task.completed }]"
        >
          <div class="task-icon">
            <el-icon v-if="task.completed" color="#67c23a"><CircleCheck /></el-icon>
            <div v-else class="task-progress" :style="{ width: task.progress + '%' }"></div>
          </div>
          <div class="task-info">
            <span class="task-name">{{ task.name }}</span>
            <span class="task-reward">+{{ task.points }} 积分</span>
          </div>
          <el-button
            v-if="!task.completed"
            size="small"
            :type="task.claimable ? 'primary' : 'info'"
            :disabled="!task.claimable"
            @click="claimTask(task)"
          >
            {{ task.claimable ? '领取' : '进行中' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 每周挑战 -->
    <div class="challenges-section">
      <div class="section-header">
        <h3>每周挑战</h3>
        <el-tag>剩余 {{ daysRemaining }} 天</el-tag>
      </div>
      <div class="challenges-grid">
        <div
          v-for="challenge in weeklyChallenges"
          :key="challenge.id"
          class="challenge-card"
        >
          <div class="challenge-header">
            <el-icon :size="24" :color="challenge.color">
              <component :is="challenge.icon" />
            </el-icon>
            <span class="challenge-title">{{ challenge.title }}</span>
          </div>
          <div class="challenge-progress">
            <el-progress
              :percentage="challenge.progress"
              :stroke-width="8"
              :show-text="false"
            />
            <span class="progress-text">{{ challenge.current }} / {{ challenge.target }}</span>
          </div>
          <div class="challenge-reward">
            <el-tag type="warning" size="small">{{ challenge.points }} 积分</el-tag>
            <span v-if="challenge.badge" class="reward-badge">
              <el-tag size="small">{{ challenge.badge }}</el-tag>
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Lock, CircleCheck, TrendCharts, Monitor, Trophy } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

interface Badge {
  id: string
  name: string
  emoji: string
  color: string
  earnedAt?: string
  requirement?: string
}

interface Task {
  id: string
  name: string
  points: number
  progress: number
  completed: boolean
  claimable: boolean
}

interface Challenge {
  id: string
  title: string
  icon: any
  color: string
  current: number
  target: number
  progress: number
  points: number
  badge?: string
}

const router = useRouter()

const userStats = ref({
  points: 2580,
  level: 12,
  badges: 15,
  exp: 3200,
  nextLevelExp: 5000
})

const expPercentage = computed(() => {
  return Math.floor((userStats.value.exp / userStats.value.nextLevelExp) * 100)
})

const earnedBadges = ref<Badge[]>([
  { id: '1', name: '健康先锋', emoji: '🏃', color: '#67c23a', earnedAt: '2024-02-15' },
  { id: '2', name: '血压达标', emoji: '❤️', color: '#f56c6c', earnedAt: '2024-02-20' },
  { id: '3', name: '运动达人', emoji: '🏅', color: '#409eff', earnedAt: '2024-02-28' },
  { id: '4', name: '连续签到7天', emoji: '🔥', color: '#e6a23c', earnedAt: '2024-03-01' }
])

const lockedBadges = ref<Badge[]>([
  { id: '5', name: '百日坚持', emoji: '💯', color: '#909399', requirement: '连续记录100天' },
  { id: '6', name: '全能冠军', emoji: '🏆', color: '#ffd700', requirement: '获得所有勋章' }
])

const dailyTasks = ref<Task[]>([
  { id: '1', name: '测量血压', points: 10, progress: 100, completed: true, claimable: true },
  { id: '2', name: '测量血糖', points: 10, progress: 100, completed: true, claimable: true },
  { id: '3', name: '运动30分钟', points: 20, progress: 60, completed: false, claimable: false },
  { id: '4', name: '记录饮食', points: 15, progress: 0, completed: false, claimable: false }
])

const weeklyChallenges = ref<Challenge[]>([
  {
    id: '1',
    title: '血压达标',
    icon: TrendCharts,
    color: '#f56c6c',
    current: 5,
    target: 7,
    progress: 71,
    points: 100,
    badge: '血压之星'
  },
  {
    id: '2',
    title: '完成所有每日任务',
    icon: Trophy,
    color: '#e6a23c',
    current: 3,
    target: 7,
    progress: 43,
    points: 200
  },
  {
    id: '3',
    title: '运动5次',
    icon: Monitor,
    color: '#67c23a',
    current: 2,
    target: 5,
    progress: 40,
    points: 150
  }
])

const daysRemaining = ref(4)

const completedTasks = computed(() => {
  return dailyTasks.value.filter(t => t.completed).length
})

const totalTasks = computed(() => {
  return dailyTasks.value.length
})

function claimTask(task: Task) {
  if (!task.claimable) return

  task.completed = true
  userStats.value.points += task.points
  ElMessage.success(`领取成功！获得 ${task.points} 积分`)
}

function goToBadges() {
  // 跳转到勋章页面
}

function formatDate(dateStr: string): string {
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}
</script>

<style scoped>
.achievement-center {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.center-header {
  text-align: center;
  margin-bottom: 24px;
}

.center-header h2 {
  margin: 0 0 16px;
  font-size: 28px;
  color: #303133;
}

.user-stats {
  display: flex;
  justify-content: center;
  gap: 32px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: 600;
  color: #409eff;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

.level-progress {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 24px;
  border: 1px solid #e4e7ed;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.current-level {
  font-weight: 600;
  color: #409eff;
}

.next-level {
  color: #909399;
}

.progress-text {
  color: #606266;
}

.badges-section,
.tasks-section,
.challenges-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  border: 1px solid #e4e7ed;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.badges-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
}

.badge-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.badge-item.locked {
  opacity: 0.6;
}

.badge-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  border-radius: 50%;
  font-size: 24px;
}

.badge-item.locked .badge-icon {
  background: #e4e7ed;
  color: #909399;
}

.badge-emoji {
  font-size: 24px;
}

.badge-info {
  flex: 1;
}

.badge-name {
  display: block;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.badge-date,
.badge-require {
  font-size: 12px;
  color: #909399;
}

.tasks-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.task-item.completed {
  opacity: 0.6;
}

.task-icon {
  width: 24px;
  height: 24px;
  flex-shrink: 0;
}

.task-progress {
  height: 24px;
  border-radius: 50%;
  background: conic-gradient(#409eff var(--progress, 0), #e4e7ed 0);
}

.task-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-name {
  color: #303133;
}

.task-reward {
  font-size: 12px;
  color: #e6a23c;
  font-weight: 500;
}

.challenges-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.challenge-card {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.challenge-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.challenge-title {
  font-weight: 500;
  color: #303133;
}

.challenge-progress {
  margin-bottom: 12px;
}

.progress-text {
  display: block;
  text-align: right;
  font-size: 12px;
  color: #606266;
  margin-top: 4px;
}

.challenge-reward {
  display: flex;
  align-items: center;
  gap: 8px;
}

.reward-badge .el-tag {
  background: #fdf6ec;
  border-color: #e6a23c;
}
</style>
