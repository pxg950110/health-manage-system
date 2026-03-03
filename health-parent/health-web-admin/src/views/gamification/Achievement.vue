<template>
  <main-layout>
    <div class="achievement">
      <!-- 头部统计 -->
      <div class="achievement-stats">
        <div class="stat-card">
          <div class="stat-icon gold">
            <el-icon><Medal /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ userStats.totalBadges }}</div>
            <div class="stat-label">获得勋章</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon primary">
            <el-icon><Star /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ userStats.totalPoints }}</div>
            <div class="stat-label">积分</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon success">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ userStats.completedTasks }}</div>
            <div class="stat-label">完成任务</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon warning">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ userStats.currentLevel }}</div>
            <div class="stat-label">等级</div>
          </div>
        </div>
      </div>

      <!-- 成就分类 -->
      <div class="achievement-sections">
        <div
          v-for="section in achievementSections"
          :key="section.id"
          class="achievement-section"
        >
          <div class="section-header">
            <el-icon><component :is="section.icon" /></el-icon>
            <span class="section-title">{{ section.title }}</span>
            <span class="section-count">{{ section.unlocked }}/{{ section.total }}</span>
          </div>
          <div class="section-badges">
            <div
              v-for="badge in section.badges"
              :key="badge.id"
              class="badge-item"
              :class="{ 'is-locked': !badge.unlocked }"
            >
              <div class="badge-icon">
                <el-icon v-if="badge.unlocked"><Trophy /></el-icon>
                <el-icon v-else><Lock /></el-icon>
              </div>
              <div class="badge-info">
                <div class="badge-name">{{ badge.name }}</div>
                <div class="badge-desc">{{ badge.description }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </main-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import MainLayout from '@/components/layout/MainLayout.vue'
import { Medal, Star, CircleCheck, TrendCharts, Trophy, Lock, List } from '@element-plus/icons-vue'

const userStats = ref({
  totalBadges: 15,
  totalPoints: 3450,
  completedTasks: 42,
  currentLevel: 8
})

const achievementSections = ref([
  {
    id: 'daily',
    title: '每日成就',
    icon: List,
    unlocked: 8,
    total: 10,
    badges: [
      { id: 1, name: '早起鸟', description: '早上6点前打卡', unlocked: true },
      { id: 2, name: '运动达人', description: '每日运动30分钟', unlocked: true },
      { id: 3, name: '健康饮食', description: '记录三餐', unlocked: true },
      { id: 4, name: '规律作息', description: '23点前入睡', unlocked: false },
      { id: 5, name: '准时服药', description: '按时服药', unlocked: true }
    ]
  },
  {
    id: 'weekly',
    title: '每周成就',
    icon: TrendCharts,
    unlocked: 4,
    total: 8,
    badges: [
      { id: 1, name: '全勤奖', description: '完成每日任务7天', unlocked: true },
      { id: 2, name: '运动之星', description: '每周运动5次', unlocked: true },
      { id: 3, name: '血压达标', description: '血压正常7天', unlocked: true },
      { id: 4, name: '血糖稳定', description: '血糖正常7天', unlocked: false }
    ]
  },
  {
    id: 'milestone',
    title: '里程碑成就',
    icon: Trophy,
    unlocked: 3,
    total: 10,
    badges: [
      { id: 1, name: '初来乍到', description: '注册账号', unlocked: true },
      { id: 2, name: '第一周', description: '连续使用7天', unlocked: true },
      { id: 3, name: '满月纪念', description: '连续使用30天', unlocked: true },
      { id: 4, name: '百日坚持', description: '连续使用100天', unlocked: false }
    ]
  }
])
</script>

<style lang="scss" scoped>
.achievement {
  .achievement-stats {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 24px;

    .stat-card {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 20px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: $border-radius-base;
      color: #fff;

      .stat-icon {
        width: 48px;
        height: 48px;
        display: flex;
        align-items: center;
        justify-content: center;
        background-color: rgba(255, 255, 255, 0.2);
        border-radius: 50%;
      }

      .stat-content {
        .stat-value {
          font-size: 24px;
          font-weight: bold;
        }

        .stat-label {
          font-size: 14px;
          opacity: 0.8;
        }
      }
    }
  }

  .achievement-sections {
    display: flex;
    flex-direction: column;
    gap: 24px;

    .achievement-section {
      background-color: #fff;
      border-radius: $border-radius-base;
      padding: 20px;
      box-shadow: $box-shadow-base;

      .section-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 16px;
        padding-bottom: 12px;
        border-bottom: 1px solid $border-lighter;

        .section-title {
          font-size: 16px;
          font-weight: 500;
          color: $text-primary;
          flex: 1;
        }

        .section-count {
          font-size: 14px;
          color: $text-secondary;
        }
      }

      .section-badges {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
        gap: 16px;

        .badge-item {
          display: flex;
          gap: 12px;
          padding: 12px;
          border-radius: $border-radius-base;
          background-color: $bg-page;
          border: 1px solid $border-lighter;

          &.is-locked {
            opacity: 0.6;
          }

          .badge-icon {
            width: 40px;
            height: 40px;
            display: flex;
            align-items: center;
            justify-content: center;
            background-color: #fff;
            border-radius: 50%;
            color: $primary-color;
          }

          .badge-info {
            .badge-name {
              font-size: 14px;
              font-weight: 500;
              color: $text-primary;
            }

            .badge-desc {
              font-size: 12px;
              color: $text-secondary;
              margin-top: 4px;
            }
          }
        }
      }
    }
  }
}
</style>
