<template>
  <div class="diet-exercise-plan">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>饮食运动方案</span>
          <el-button type="primary" @click="showEditDialog = true">编辑方案</el-button>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <span>饮食方案</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="每日总热量">{{ diet.totalCalories }} kcal</el-descriptions-item>
              <el-descriptions-item label="碳水化合物占比">{{ diet.carbRatio }}%</el-descriptions-item>
              <el-descriptions-item label="蛋白质占比">{{ diet.proteinRatio }}%</el-descriptions-item>
              <el-descriptions-item label="脂肪占比">{{ diet.fatRatio }}%</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <span>运动方案</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="每周运动次数">{{ exercise.weeklyFrequency }} 次</el-descriptions-item>
              <el-descriptions-item label="每次时长">{{ exercise.duration }} 分钟</el-descriptions-item>
              <el-descriptions-item label="运动强度">{{ exercise.intensity }}</el-descriptions-item>
              <el-descriptions-item label="运动类型">{{ exercise.type }}</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
      
      <div class="stats-row">
        <el-statistic title="本周达标天数" :value="stats.adherenceDays" suffix=" 天" />
        <el-statistic title="依从性评分" :value="stats.adherenceScore" suffix=" 分" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const diet = ref({
  totalCalories: 1800,
  carbRatio: 55,
  proteinRatio: 20,
  fatRatio: 25
})

const exercise = ref({
  weeklyFrequency: 5,
  duration: 30,
  intensity: '中等强度',
  type: '快走、游泳'
})

const stats = ref({
  adherenceDays: 4,
  adherenceScore: 85
})

const showEditDialog = ref(false)

onMounted(() => {
  // 加载方案数据
})
</script>

<style scoped>
.diet-exercise-plan {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stats-row {
  margin-top: 20px;
  display: flex;
  gap: 40px;
  justify-content: center;
}
</style>
