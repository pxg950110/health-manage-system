<template>
  <div class="kidney-function-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>肾功能监测</span>
          <el-button type="primary" @click="showAddDialog = true">添加记录</el-button>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="date" label="检测日期" width="180" />
        <el-table-column prop="creatinine" label="血肌酐(μmol/L)" width="150" />
        <el-table-column prop="eGFR" label="eGFR(ml/min)" width="140" />
        <el-table-column prop="albumin" label="尿白蛋白(mg/L)" width="150" />
        <el-table-column prop="ckdStage" label="CKD分期" width="120">
          <template #default="{ row }">
            <el-tag :type="getStageType(row.ckdStage)">
              {{ row.ckdStage }}期
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="stats-row">
        <el-statistic title="记录数" :value="records.length" />
        <el-statistic title="平均eGFR" :value="stats.avgEGFR" suffix=" ml/min" />
        <el-statistic title="CKD分期" :value="stats.currentStage" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface KidneyRecord {
  id: string
  date: string
  creatinine: number
  eGFR: number
  albumin: number
  ckdStage: number
}

const records = ref<KidneyRecord[]>([])
const showAddDialog = ref(false)

const stats = computed(() => {
  const avgEGFR = records.value.length > 0
    ? (records.value.reduce((sum, r) => sum + r.eGFR, 0) / records.value.length).toFixed(1)
    : 0
  const currentStage = records.value.length > 0
    ? records.value[0].ckdStage
    : '-'
  
  return { avgEGFR: Number(avgEGFR), currentStage }
})

const getStageType = (stage: number) => {
  const map = { 1: 'success', 2: 'info', 3: 'warning', 4: 'danger', 5: 'danger' }
  return map[stage] || 'info'
}

onMounted(() => {
  records.value = [
    {
      id: '1',
      date: '2024-01-15',
      creatinine: 120,
      eGFR: 65,
      albumin: 25,
      ckdStage: 2
    }
  ]
})
</script>

<style scoped>
.kidney-function-monitor {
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
