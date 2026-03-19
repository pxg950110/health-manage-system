<template>
  <div class="asthma-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>哮喘发作监测</span>
          <el-button type="primary" @click="showAddDialog = true">记录发作</el-button>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="date" label="发作日期" width="180" />
        <el-table-column prop="trigger" label="诱因" width="150" />
        <el-table-column prop="severity" label="严重程度" width="120">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)">
              {{ severityMap[row.severity] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pef" label="PEF占预计值%" width="140" />
        <el-table-column prop="medication" label="用药情况" />
      </el-table>
      
      <div class="stats-row">
        <el-statistic title="总发作次数" :value="stats.total" />
        <el-statistic title="平均PEF" :value="stats.avgPEF" suffix="%" />
        <el-statistic title="控制状态" :value="stats.controlStatus" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface AsthmaRecord {
  id: string
  date: string
  trigger: string
  severity: 'mild' | 'moderate' | 'severe'
  pef: number
  medication: string
}

const records = ref<AsthmaRecord[]>([])
const showAddDialog = ref(false)

const severityMap = {
  mild: '轻度',
  moderate: '中度',
  severe: '重度'
}

const stats = computed(() => {
  const total = records.value.length
  const avgPEF = total > 0
    ? (records.value.reduce((sum, r) => sum + r.pef, 0) / total).toFixed(1)
    : 0
  
  const controlStatus = avgPEF >= 80 ? '控制良好' : '部分控制'
  
  return { total, avgPEF: Number(avgPEF), controlStatus }
})

const getSeverityType = (severity: string) => {
  const map = { mild: 'success', moderate: 'warning', severe: 'danger' }
  return map[severity] || 'info'
}

onMounted(() => {
  records.value = [
    {
      id: '1',
      date: '2024-01-15',
      trigger: '冷空气',
      severity: 'mild',
      pef: 85,
      medication: '沙丁胺醇'
    }
  ]
})
</script>

<style scoped>
.asthma-monitor {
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
