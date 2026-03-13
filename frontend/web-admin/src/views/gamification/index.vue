<template>
  <div class="achievement-center-page">
    <el-row :gutter="20">
      <el-col :span="18">
        <!-- 用户等级和进度 -->
        <el-card class="user-level-card">
          <div class="level-header">
            <div class="level-info">
              <div class="level-badge">
                <span class="level-number">{{ userInfo.level }}</span>
                <span class="level-label">LEVEL</span>
              </div>
              <div class="level-details">
                <h3>{{ userInfo.name }}</h3>
                <div class="exp-bar">
                  <div class="exp-fill" :style="{ width: `${(userInfo.currentExp / userInfo.nextLevelExp) * 100}%` }"></div>
                </div>
                <div class="exp-text">
                  <span>{{ userInfo.currentExp }} / {{ userInfo.nextLevelExp }} EXP</span>
                  <span class="exp-remaining">还需 {{ userInfo.nextLevelExp - userInfo.currentExp }} EXP 升级</span>
                </div>
              </div>
            </div>
            <div class="points-summary">
              <div class="points-item">
                <span class="points-value">{{ userInfo.totalPoints }}</span>
                <span class="points-label">总积分</span>
              </div>
              <div class="points-item">
                <span class="points-value">{{ userInfo.availablePoints }}</span>
                <span class="points-label">可用积分</span>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 每日任务 -->
        <el-card class="daily-tasks-card">
          <template #header>
            <div class="card-header">
              <span>每日任务</span>
              <el-tag type="success">{{ completedTasksCount }}/{{ tasks.length }} 已完成</el-tag>
            </div>
          </template>
          <el-row :gutter="16">
            <el-col :span="12" v-for="task in tasks" :key="task.id">
              <TaskCard :task="task" @accept="handleAcceptTask" @claim="handleClaimTask" @navigate="handleNavigateTask" />
            </el-col>
          </el-row>
        </el-card>

        <!-- 勋章收集 -->
        <el-card class="badges-card">
          <template #header>
            <div class="card-header">
              <span>勋章收集</span>
              <div class="header-actions">
                <el-radio-group v-model="selectedBadgeCategory" size="small">
                  <el-radio-button label="">全部</el-radio-button>
                  <el-radio-button label="health">健康</el-radio-button>
                  <el-radio-button label="activity">活动</el-radio-button>
                  <el-radio-button label="social">社交</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </template>
          <BadgeGrid :category="selectedBadgeCategory" />
        </el-card>
      </el-col>

      <el-col :span="6">
        <!-- 快速统计 -->
        <el-card class="stats-card">
          <div class="stat-item">
            <el-icon class="stat-icon" color="#67c23a"><Trophy /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ earnedBadgesCount }}</span>
              <span class="stat-label">获得勋章</span>
            </div>
          </div>
          <div class="stat-item">
            <el-icon class="stat-icon" color="#409eff"><Calendar /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ userInfo.streak }}</span>
              <span class="stat-label">连续打卡</span>
            </div>
          </div>
          <div class="stat-item">
            <el-icon class="stat-icon" color="#e6a23c"><Star /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ userInfo.totalTasks }}</span>
              <span class="stat-label">完成任务</span>
            </div>
          </div>
          <div class="stat-item">
            <el-icon class="stat-icon" color="#f56c6c"><Rank /></el-icon>
            <div class="stat-info">
              <span class="stat-value">#{{ userInfo.rank }}</span>
              <span class="stat-label">当前排名</span>
            </div>
          </div>
        </el-card>

        <!-- 排行榜入口 -->
        <el-card class="leaderboard-card">
          <div class="leaderboard-preview">
            <h4>排行榜</h4>
            <div class="leaderboard-tabs">
              <el-button
                :type="leaderboardTab === 'points' ? 'primary' : 'default'"
                size="small"
                @click="leaderboardTab = 'points'"
              >
                积分榜
              </el-button>
              <el-button
                :type="leaderboardTab === 'badges' ? 'primary' : 'default'"
                size="small"
                @click="leaderboardTab = 'badges'"
              >
                勋章榜
              </el-button>
            </div>
            <div class="top-users">
              <div v-for="(user, index) in topUsers" :key="user.id" class="top-user-item">
                <span class="user-rank" :class="`rank-${index + 1}`">{{ index + 1 }}</span>
                <el-avatar :size="32">{{ user.name.charAt(0) }}</el-avatar>
                <span class="user-name">{{ user.name }}</span>
                <span class="user-score">{{ leaderboardTab === 'points' ? user.points : user.badges }}</span>
              </div>
            </div>
            <el-button type="primary" class="view-full-btn" @click="goToLeaderboard">
              查看完整排行榜
            </el-button>
          </div>
        </el-card>

        <!-- 积分商城入口 -->
        <el-card class="mall-card">
          <div class="mall-preview">
            <h4>积分商城</h4>
            <p>使用积分兑换健康好礼</p>
            <div class="featured-products">
              <div v-for="product in featuredProducts" :key="product.id" class="product-preview">
                <span class="product-emoji">{{ product.emoji }}</span>
                <div class="product-info">
                  <span class="product-name">{{ product.name }}</span>
                  <span class="product-points">{{ product.points }}积分</span>
                </div>
              </div>
            </div>
            <el-button type="warning" class="view-mall-btn" @click="goToPointsMall">
              进入积分商城
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Trophy, Calendar, Star, Rank } from '@element-plus/icons-vue'
import { TaskCard } from '@/components/gamification'
import { BadgeGrid } from '@/components/gamification'
import { gamificationApi, type Task, type UserPoints } from '@/api/gamification'

const router = useRouter()

const userInfo = ref<UserPoints>({
  userId: 1,
  totalPoints: 5280,
  availablePoints: 2580,
  level: 15,
  currentExp: 1250,
  nextLevelExp: 2000
})

userInfo.value.streak = 30
userInfo.value.totalTasks = 156
userInfo.value.rank = 15
userInfo.value.name = '张三'

const selectedBadgeCategory = ref('')
const leaderboardTab = ref<'points' | 'badges'>('points')

const tasks = ref<Task[]>([
  {
    id: '1',
    type: '每日打卡',
    title: '完成每日健康打卡',
    description: '记录今日血压、血糖、体重等健康数据',
    points: 20,
    exp: 10,
    status: 'completed',
    progress: 100,
    current: 1,
    target: 1,
    deadline: '今日 23:59'
  },
  {
    id: '2',
    type: '运动',
    title: '完成30分钟运动',
    description: '进行散步、跑步或其他运动',
    points: 30,
    exp: 15,
    status: 'in_progress',
    progress: 60,
    current: 18,
    target: 30,
    deadline: '今日 23:59'
  },
  {
    id: '3',
    type: '用药',
    title: '按时服药',
    description: '按照医嘱服用所有药物',
    points: 25,
    exp: 10,
    status: 'pending',
    progress: 0,
    current: 0,
    target: 3,
    deadline: '今日 23:59'
  },
  {
    id: '4',
    type: '学习',
    title: '阅读健康文章',
    description: '阅读一篇健康知识文章',
    points: 15,
    exp: 5,
    status: 'available',
    progress: 0,
    current: 0,
    target: 1,
    deadline: '今日 23:59'
  }
])

const topUsers = ref([
  { id: '1', name: '李四', points: 5890, badges: 15 },
  { id: '2', name: '王五', points: 5420, badges: 13 },
  { id: '3', name: '赵六', points: 5150, badges: 12 }
])

const featuredProducts = ref([
  { id: '1', name: '体检套餐', emoji: '📋', points: 5000 },
  { id: '2', name: '健康早餐券', emoji: '🥪', points: 300 }
])

const earnedBadgesCount = computed(() => 8) // 模拟数据
const completedTasksCount = computed(() => tasks.value.filter(t => t.status === 'completed').length)

async function handleAcceptTask(task: Task) {
  try {
    await gamificationApi.acceptTask(task.id)
    const taskIndex = tasks.value.findIndex(t => t.id === task.id)
    if (taskIndex !== -1) {
      tasks.value[taskIndex].status = 'in_progress'
    }
  } catch (error) {
    console.error('Failed to accept task:', error)
  }
}

async function handleClaimTask(task: Task) {
  try {
    const result = await gamificationApi.claimTask(task.id)
    const taskIndex = tasks.value.findIndex(t => t.id === task.id)
    if (taskIndex !== -1) {
      tasks.value[taskIndex].status = 'completed'
    }
    userInfo.value.availablePoints += result.points
    userInfo.value.currentExp += result.exp
  } catch (error) {
    console.error('Failed to claim task:', error)
  }
}

function handleNavigateTask(task: Task) {
  // 根据任务类型导航到相应页面
  console.log('Navigate to task:', task)
}

function goToLeaderboard() {
  router.push('/gamification/leaderboard')
}

function goToPointsMall() {
  router.push('/gamification/points-mall')
}

onMounted(async () => {
  try {
    const points = await gamificationApi.getUserPoints()
    userInfo.value = { ...userInfo.value, ...points }
    const taskList = await gamificationApi.getTasks()
    if (taskList.length > 0) {
      tasks.value = taskList.slice(0, 4)
    }
  } catch (error) {
    console.error('Failed to load user data:', error)
  }
})
</script>

<style scoped lang="scss">
.achievement-center-page {
  padding: 20px;
}

.user-level-card {
  margin-bottom: 20px;
}

.level-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.level-info {
  display: flex;
  gap: 20px;
  align-items: center;
}

.level-badge {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.level-number {
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.level-label {
  font-size: 10px;
  opacity: 0.8;
  margin-top: 4px;
}

.level-details h3 {
  margin: 0 0 12px;
  font-size: 20px;
  color: var(--color-text-primary);
}

.exp-bar {
  width: 300px;
  height: 10px;
  background: var(--color-border-light);
  border-radius: 5px;
  overflow: hidden;
  margin-bottom: 8px;
}

.exp-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 5px;
  transition: width 0.3s ease;
}

.exp-text {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.exp-remaining {
  color: #67c23a;
}

.points-summary {
  display: flex;
  gap: 40px;
}

.points-item {
  text-align: center;
}

.points-value {
  display: block;
  font-size: 28px;
  font-weight: 600;
  color: #e6a23c;
}

.points-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.daily-tasks-card,
.badges-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-card {
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-icon {
  font-size: 24px;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.leaderboard-card,
.mall-card {
  margin-bottom: 20px;
}

.leaderboard-preview h4,
.mall-preview h4 {
  margin: 0 0 12px;
  font-size: 16px;
  color: var(--color-text-primary);
}

.leaderboard-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.leaderboard-tabs .el-button {
  flex: 1;
}

.top-users {
  margin-bottom: 16px;
}

.top-user-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
}

.user-rank {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  border-radius: 50%;
  background: var(--color-border-light);
  color: var(--color-text-tertiary);
}

.user-rank.rank-1 {
  background: #ffd700;
  color: #fff;
}

.user-rank.rank-2 {
  background: #c0c0c0;
  color: #fff;
}

.user-rank.rank-3 {
  background: #cd7f32;
  color: #fff;
}

.user-name {
  flex: 1;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.user-score {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
}

.view-full-btn,
.view-mall-btn {
  width: 100%;
}

.mall-preview p {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.featured-products {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.product-preview {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  background: var(--color-bg-page);
  border-radius: 8px;
}

.product-emoji {
  font-size: 24px;
}

.product-info {
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 13px;
  color: var(--color-text-primary);
}

.product-points {
  font-size: 12px;
  color: #e6a23c;
}
</style>
