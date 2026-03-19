<template>
  <div class="lung-function-test">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>肺功能检查</span>
          <el-button type="primary" @click="showAddDialog = true">添加检查</el-button>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="date" label="检查日期" width="180" />
        <el-table-column prop="fev1" label="FEV1(L)" width="120" />
        <el-table-column prop="fev1Predicted" label="FEV1占预计值%" width="140" />
        <el-table-column prop="fvc" label="FVC(L)" width="120" />
        <el-table-column prop="fev1fvc" label="FEV1/FVC%" width="130" />
        <el-table-column prop="grade" label="GOLD分级" width="120">
          <template #default="{ row }">
            <el-tag :type="getGradeType(row.grade)">
              {{ row.grade }}级
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="stats-row">
        <el-statistic title="检查次数" :value="records.length" />
        <el-statistic title="平均FEV1%" :value="stats.avgFEV1" suffix="%" />
        <el-statistic title="当前分级" :value="'GOLD ' + stats.currentGrade" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface LungFunctionRecord {
  id: string
  date: string
  fev1: number
  fev1Predicted: number
  fvc: number
  fev1fvc: number
  grade: number
}

const records = ref<LungFunctionRecord[]>([])
const showAddDialog = ref(false)

const stats = computed(() => {
  const avgFEV1 = records.value.length > 0
    ? (records.value.reduce((sum, r) => sum + r.fev1Predicted, 0) / records.value.length).toFixed(1)
    : 0
  const currentGrade = records.value.length > 0 ? records.value[0].grade : '-'
  
  return { avgFEV1: Number(avgFEV1), currentGrade }
})

const getGradeType = (grade: number) => {
  const map = { 1: 'success', 2: 'info', 3: 'warning', 4: 'danger' }
  return map[grade] || 'info'
}

onMounted(() => {
  records.value = [
    {
      id: '1',
      date: '2024-01-15',
      fev1: 2.1,
      fev1Predicted: 68,
      fvc: 3.2,
      fev1fvc: 65,
      grade: 2
    }
  ]
})
</script>

<style scoped>
.lung-function-test {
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
