<template>
  <main-layout>
    <h-card class="rank-list">
      <template #header>
        <span>排行榜</span>
      </template>
      <template #extra>
        <el-radio-group v-model="activeTab" @change="handleTabChange">
          <el-radio-button label="points">积分榜</el-radio-button>
          <el-radio-button label="badges">勋章榜</el-radio-button>
          <el-radio-button label="tasks">任务榜</el-radio-button>
        </el-radio-group>
      </template>

      <!-- 前三名 -->
      <div class="top-three">
        <div
          v-for="(item, index) in topThree"
          :key="item.userId"
          class="top-item"
          :class="`top-item--${index}`"
        >
          <div class="top-rank">{{ index + 1 }}</div>
          <el-avatar :size="60" :src="item.avatar">
            {{ item.realName?.[0] }}
          </el-avatar>
          <div class="top-info">
            <div class="top-name">{{ item.realName }}</div>
            <div class="top-value">{{ item.value }}</div>
          </div>
        </div>
      </div>

      <!-- 排行列表 -->
      <div class="rank-list-content">
        <div
          v-for="(item, index) in rankedUsers"
          :key="item.userId"
          class="rank-item"
          :class="{ 'is-self': item.isSelf }"
        >
          <div class="rank-index">{{ index + 4 }}</div>
          <el-avatar :size="40" :src="item.avatar">
            {{ item.realName?.[0] }}
          </el-avatar>
          <div class="rank-info">
            <div class="rank-name">{{ item.realName }}</div>
            <div class="rank-value">{{ item.value }}</div>
          </div>
        </div>
      </div>

      <!-- 自己的排名 -->
      <div v-if="myRank" class="my-rank">
        <div class="rank-index">{{ myRank.index }}</div>
        <el-avatar :size="40" :src="myRank.avatar">
          {{ myRank.realName?.[0] }}
        </el-avatar>
        <div class="rank-info">
          <div class="rank-name">{{ myRank.realName }}</div>
          <div class="rank-value">{{ myRank.value }}</div>
        </div>
      </div>
    </h-card>
  </main-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import MainLayout from '@/components/layout/MainLayout.vue'
import HCard from '@/components/common/HCard.vue'

const activeTab = ref('points')

const topThree = ref([
  { userId: '1', realName: '张三', avatar: '', value: '12450积分' },
  { userId: '2', realName: '李四', avatar: '', value: '11230积分' },
  { userId: '3', realName: '王五', avatar: '', value: '10890积分' }
])

const rankedUsers = ref([
  { userId: '4', realName: '赵六', avatar: '', value: '9870积分', isSelf: false },
  { userId: '5', realName: '孙七', avatar: '', value: '9540积分', isSelf: false },
  { userId: '6', realName: '周八', avatar: '', value: '9120积分', isSelf: false },
  { userId: '7', realName: '吴九', avatar: '', value: '8890积分', isSelf: false }
])

const myRank = ref({
  index: 12,
  userId: 'me',
  realName: '我',
  avatar: '',
  value: '7560积分'
})

function handleTabChange() {
  // 切换榜单类型
}
</script>

<style lang="scss" scoped>
.rank-list {
  .top-three {
    display: flex;
    justify-content: center;
    align-items: flex-end;
    gap: 24px;
    padding: 40px 0;
    margin-bottom: 24px;
    background: linear-gradient(to bottom, transparent 0%, transparent 60%, rgba(64, 158, 255, 0.05) 100%);

    .top-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;

      &--0 {
        order: 1;
        .top-rank {
          background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
          width: 48px;
          height: 48px;
          font-size: 24px;
        }
      }

      &--1 {
        order: 0;
        .top-rank {
          background: linear-gradient(135deg, #c0c0c0 0%, #e0e0e0 100%);
          width: 44px;
          height: 44px;
          font-size: 20px;
        }
      }

      &--2 {
        order: 2;
        .top-rank {
          background: linear-gradient(135deg, #cd7f32 0%, #daa520 100%);
          width: 40px;
          height: 40px;
          font-size: 18px;
        }
      }

      .top-rank {
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        border-radius: 50%;
        font-weight: bold;
      }

      .top-name {
        font-size: 14px;
        color: $text-primary;
        font-weight: 500;
      }

      .top-value {
        font-size: 14px;
        color: $primary-color;
        font-weight: bold;
      }
    }
  }

  .rank-list-content {
    .rank-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 12px 16px;
      border-radius: $border-radius-base;
      transition: background-color 0.3s;

      &:hover {
        background-color: $bg-page;
      }

      &.is-self {
        background-color: rgba(64, 158, 255, 0.1);
      }

      .rank-index {
        width: 32px;
        height: 32px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 14px;
        font-weight: 500;
        color: $text-secondary;
      }

      .rank-info {
        flex: 1;
        display: flex;
        justify-content: space-between;

        .rank-name {
          font-size: 14px;
          color: $text-primary;
        }

        .rank-value {
          font-size: 14px;
          color: $primary-color;
          font-weight: 500;
        }
      }
    }
  }

  .my-rank {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-top: 16px;
    padding: 16px;
    background-color: rgba(64, 158, 255, 0.1);
    border-radius: $border-radius-base;
    border: 1px solid $primary-color;

    .rank-index {
      width: 32px;
      height: 32px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 14px;
      font-weight: bold;
      color: $primary-color;
    }

    .rank-info {
      flex: 1;
      display: flex;
      justify-content: space-between;

      .rank-name {
        font-size: 14px;
        color: $text-primary;
      }

      .rank-value {
        font-size: 14px;
        color: $primary-color;
        font-weight: bold;
      }
    }
  }
}
</style>
