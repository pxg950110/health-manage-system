<template>
  <div class="leaderboard">
    <div class="leaderboard-header">
      <h2>排行榜</h2>
      <el-radio-group v-model="activeTab" size="small">
        <el-radio-button label="points">积分榜</el-radio-button>
        <el-radio-button label="badges">勋章榜</el-radio-button>
        <el-radio-button label="streak">坚持榜</el-radio-button>
      </el-radio-group>
    </div>

    <div class="leaderboard-list">
      <div
        v-for="(user, index) in currentList"
        :key="user.id"
        :class="['leaderboard-item', { 'top-3': index < 3 }]"
      >
        <div class="rank-badge" :class="`rank-${index + 1}`">
          <span v-if="index < 3" class="medal">{{ ['🥇', '🥈', '🥉'][index] }}</span>
          <span v-else class="number">{{ index + 1 }}</span>
        </div>

        <el-avatar class="user-avatar" :src="user.avatar" :size="48">
          <img v-if="user.avatar" :src="user.avatar" />
          <span v-else>{{ user.name.charAt(0) }}</span>
        </el-avatar>

        <div class="user-info">
          <div class="user-name">{{ user.name }}</div>
          <div class="user-level">Lv.{{ user.level }}</div>
        </div>

        <div class="user-stats">
          <div v-if="activeTab === 'points'" class="stat-value">
            {{ user.points }} 积分
          </div>
          <div v-else-if="activeTab === 'badges'" class="stat-value">
            {{ user.badges }} 勋章
          </div>
          <div v-else class="stat-value">
            {{ user.streak }} 天
          </div>
        </div>

        <div class="user-trend">
          <el-icon v-if="user.trend === 'up'" color="#67c23a"><CaretTop /></el-icon>
          <el-icon v-else-if="user.trend === 'down'" color="#f56c6c"><CaretBottom /></el-icon>
          <el-icon v-else color="#909399"><Minus /></el-icon>
        </div>
      </div>
    </div>

    <!-- 个人排名 -->
    <div class="my-ranking">
      <div class="my-rank-info">
        <span class="rank-label">我的排名</span>
        <span class="rank-number">第 {{ myRank }} 名</span>
      </div>
      <div class="my-rank-stats">
        <span>{{ myStats.points }} 积分</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { CaretTop, CaretBottom, Minus } from '@element-plus/icons-vue'

interface LeaderboardUser {
  id: string
  name: string
  avatar?: string
  level: number
  points: number
  badges: number
  streak: number
  trend: 'up' | 'down' | 'same'
}

const activeTab = ref('points')

const leaderboardData = {
  points: [
    { id: '1', name: '张三', level: 15, points: 5280, badges: 12, streak: 30, trend: 'up' },
    { id: '2', name: '李四', level: 14, points: 4890, badges: 10, streak: 25, trend: 'up' },
    { id: '3', name: '王五', level: 13, points: 4520, badges: 11, streak: 20, trend: 'down' },
    { id: '4', name: '赵六', level: 12, points: 4100, badges: 9, streak: 18, trend: 'same' },
    { id: '5', name: '钱七', level: 12, points: 3850, badges: 8, streak: 15, trend: 'up' },
    { id: '6', name: '孙八', level: 11, points: 3600, badges: 8, streak: 12, trend: 'down' }
  ],
  badges: [
    { id: '1', name: '张三', level: 15, points: 5280, badges: 12, streak: 30, trend: 'up' },
    { id: '2', name: '李四', level: 14, points: 4890, badges: 10, streak: 25, trend: 'up' },
    { id: '3', name: '王五', level: 13, points: 4520, badges: 11, streak: 20, trend: 'down' },
    { id: '4', name: '钱七', level: 12, points: 3850, badges: 8, streak: 15, trend: 'up' }
  ],
  streak: [
    { id: '1', name: '张三', level: 15, points: 5280, badges: 12, streak: 30, trend: 'up' },
    { id: '2', name: '李四', level: 14, points: 4890, badges: 10, streak: 25, trend: 'up' },
    { id: '3', name: '王五', level: 13, points: 4520, badges: 11, streak: 20, trend: 'down' },
    { id: '4', name: '赵六', level: 12, points: 4100, badges: 9, streak: 18, trend: 'same' }
  ]
}

const currentList = computed(() => leaderboardData[activeTab.value as keyof typeof leaderboardData] as LeaderboardUser[])

const myRank = ref(15)
const myStats = ref({ points: 2580 })
</script>

<style scoped>
.leaderboard {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.leaderboard-header {
  text-align: center;
  margin-bottom: 24px;
}

.leaderboard-header h2 {
  margin: 0 0 16px;
  font-size: 24px;
  color: #303133;
}

.leaderboard-list {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #e4e7ed;
}

.leaderboard-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 8px;
  border-bottom: 1px solid #f5f7fa;
}

.leaderboard-item:last-child {
  border-bottom: none;
}

.leaderboard-item.top-3 {
  background: linear-gradient(90deg, #fff9e6 0%, #fff 100%);
}

.rank-badge {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.rank-badge .medal {
  font-size: 24px;
}

.rank-badge .number {
  font-size: 16px;
  font-weight: 600;
  color: #909399;
}

.user-avatar {
  flex-shrink: 0;
}

.user-info {
  flex: 1;
}

.user-name {
  font-weight: 500;
  color: #303133;
}

.user-level {
  font-size: 12px;
  color: #909399;
}

.user-stats {
  font-weight: 600;
  color: #409eff;
}

.user-trend {
  flex-shrink: 0;
}

.my-ranking {
  margin-top: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.my-rank-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.rank-label {
  font-size: 12px;
  color: #909399;
}

.rank-number {
  font-size: 20px;
  font-weight: 600;
  color: #409eff;
}

.my-rank-stats {
  font-size: 14px;
  color: #606266;
}
</style>
