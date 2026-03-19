<template>
  <div class="liver-function-test">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>肝功能检查</span>
          <el-button type="primary" @click="showAddDialog = true">添加检查</el-button>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="date" label="检查日期" width="180" />
        <el-table-column prop="alt" label="ALT(U/L)" width="120" />
        <el-table-column prop="ast" label="AST(U/L)" width="120" />
        <el-table-column prop="tbil" label="TBil(μmol/L)" width="140" />
        <el-table-column prop="alb" label="Alb(g/L)" width="120" />
        <el-table-column prop="fibrosisScore" label="肝纤维化评分" width="130">
          <template #default="{ row }">
            <el-tag :type="getFibrosisType(row.fibrosisScore)">
              F{{ row.fibrosisScore }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="stats-row">
        <el-statistic title="检查次数" :value="records.length" />
        <el-statistic title="平均ALT" :value="stats.avgALT" suffix=" U/L" />
        <el-statistic title="纤维化分期" :value="'F' + stats.currentFibrosis" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface LiverFunctionRecord {
  id: string
  date: string
  alt: number
  ast: number
  tbil: number
  alb: number
  fibrosisScore: number
}

const records = ref<LiverFunctionRecord[]>([])
const showAddDialog = ref(false)

const stats = computed(() => {
  const avgALT = records.value.length > 0
    ? (records.value.reduce((sum, r) => sum + r.alt, 0) / records.value.length).toFixed(1)
    : 0
  const currentFibrosis = records.value.length > 0 ? records.value[0].fibrosisScore : '-'
  
  return { avgALT: Number(avgALT), currentFibrosis }
})

const getFibrosisType = (score: number) => {
  const map = { 0: 'success', 1: 'info', 2: 'info', 3: 'warning', 4: 'danger' }
  return map[score] || 'info'
}

onMounted(() => {
  records.value = [
    {
      id: '1',
      date: '2024-01-15',
      alt: 45,
      ast: 38,
      tbil: 15,
      alb: 42,
      fibrosisScore: 1
    }
  ]
})
</script>

<style scoped>
.liver-function-test {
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
