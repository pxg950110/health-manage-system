<template>
  <div class="badge-grid">
    <div
      v-for="badge in badges"
      :key="badge.id"
      :class="['badge-card', { earned: badge.earned, locked: !badge.earned && badge.locked }]"
      @click="handleBadgeClick(badge)"
    >
      <div class="badge-icon" :style="{ background: badge.color }">
        <span v-if="badge.earned" class="badge-emoji">{{ badge.emoji }}</span>
        <el-icon v-else><Lock /></el-icon>
      </div>
      <div class="badge-info">
        <div class="badge-name">{{ badge.name }}</div>
        <div class="badge-desc">{{ badge.description }}</div>
        <div v-if="badge.earned" class="badge-earned-date">
          获得于 {{ formatDate(badge.earnedAt) }}
        </div>
        <div v-else-if="badge.locked" class="badge-requirement">
          {{ badge.requirement }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Lock } from '@element-plus/icons-vue'
import { ElDialog } from 'element-plus'

interface Badge {
  id: string
  name: string
  description: string
  emoji: string
  color: string
  earned: boolean
  locked: boolean
  earnedAt?: string
  requirement?: string
  category?: string
}

const props = defineProps<{
  category?: string
}>()

const badges = ref<Badge[]>([
  {
    id: '1',
    name: '健康先锋',
    description: '连续记录健康数据7天',
    emoji: '🏃',
    color: '#67c23a',
    earned: true,
    locked: false,
    earnedAt: '2024-02-15'
  },
  {
    id: '2',
    name: '血压达标',
    description: '血压连续7天在正常范围',
    emoji: '❤️',
    color: '#f56c6c',
    earned: true,
    locked: false,
    earnedAt: '2024-02-20'
  },
  {
    id: '3',
    name: '运动达人',
    description: '本月运动累计达标',
    emoji: '🏅',
    color: '#409eff',
    earned: true,
    locked: false,
    earnedAt: '2024-02-28'
  },
  {
    id: '4',
    name: '饮食控制',
    description: '饮食记录达标30天',
    emoji: '🥗',
    color: '#e6a23c',
    earned: false,
    locked: true,
    requirement: '还需记录18天'
  },
  {
    id: '5',
    name: '百日坚持',
    description: '连续记录健康数据100天',
    emoji: '💯',
    color: '#909399',
    earned: false,
    locked: true,
    requirement: '进度: 45/100天'
  },
  {
    id: '6',
    name: '血糖控制',
    description: '血糖连续30天达标',
    emoji: '🩺',
    color: '#f56c6c',
    earned: false,
    locked: true,
    requirement: '需连续30天达标'
  },
  {
    id: '7',
    name: '按时服药',
    description: '服药依从性达到95%',
    emoji: '💊',
    color: '#67c23a',
    earned: true,
    locked: false,
    earnedAt: '2024-03-01'
  },
  {
    id: '8',
    name: '全能冠军',
    description: '获得所有基础勋章',
    emoji: '🏆',
    color: '#ffd700',
    earned: false,
    locked: true,
    requirement: '需先获得其他7个勋章'
  }
])

function handleBadgeClick(badge: Badge) {
  if (badge.earned) {
    // 显示详情
  }
}

function formatDate(dateStr: string): string {
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}
</script>

<style scoped>
.badge-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 16px;
}

.badge-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.badge-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.badge-card.earned {
  background: linear-gradient(135deg, #fff 0%, #f0f9ff 100%);
  border-color: #409eff;
}

.badge-card.locked {
  opacity: 0.6;
}

.badge-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  border-radius: 50%;
  margin-bottom: 12px;
}

.badge-card.locked .badge-icon {
  background: #e4e7ed;
  color: #909399;
}

.badge-emoji {
  font-size: 32px;
}

.badge-info {
  text-align: center;
}

.badge-name {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.badge-desc {
  font-size: 12px;
  color: #606266;
  margin-bottom: 8px;
}

.badge-earned-date {
  font-size: 11px;
  color: #67c23a;
}

.badge-requirement {
  font-size: 11px;
  color: #909399;
}
</style>
