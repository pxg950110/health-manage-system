<template>
  <div class="inhaler-device">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>吸入装置管理</span>
          <el-button type="primary" @click="showAddDialog = true">添加装置</el-button>
        </div>
      </template>
      
      <el-table :data="devices" style="width: 100%">
        <el-table-column prop="name" label="装置名称" width="180" />
        <el-table-column prop="type" label="类型" width="150">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">
              {{ typeMap[row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始使用日期" width="150" />
        <el-table-column prop="remainingDoses" label="剩余剂量" width="120">
          <template #default="{ row }">
            <el-progress 
              :percentage="(row.remainingDoses / row.totalDoses) * 100" 
              :color="getProgressColor(row.remainingDoses, row.totalDoses)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="adherence" label="依从性" width="120">
          <template #default="{ row }">
            <el-tag :type="row.adherence >= 80 ? 'success' : 'warning'">
              {{ row.adherence }}%
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="stats-row">
        <el-statistic title="装置数量" :value="devices.length" />
        <el-statistic title="平均依从性" :value="stats.avgAdherence" suffix="%" />
        <el-statistic title="需更换" :value="stats.needReplace" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface InhalerDevice {
  id: string
  name: string
  type: 'dpi' | 'mdi' | 'nebulizer'
  startDate: string
  totalDoses: number
  remainingDoses: number
  adherence: number
}

const devices = ref<InhalerDevice[]>([])
const showAddDialog = ref(false)

const typeMap = {
  dpi: '干粉吸入器',
  mdi: '定量吸入器',
  nebulizer: '雾化器'
}

const stats = computed(() => {
  const avgAdherence = devices.value.length > 0
    ? (devices.value.reduce((sum, d) => sum + d.adherence, 0) / devices.value.length).toFixed(1)
    : 0
  const needReplace = devices.value.filter(d => d.remainingDoses < 20).length
  
  return { avgAdherence: Number(avgAdherence), needReplace }
})

const getTypeColor = (type: string) => {
  const map = { dpi: 'primary', mdi: 'success', nebulizer: 'warning' }
  return map[type] || 'info'
}

const getProgressColor = (remaining: number, total: number) => {
  const percentage = (remaining / total) * 100
  if (percentage > 50) return '#67C23A'
  if (percentage > 20) return '#E6A23C'
  return '#F56C6C'
}

onMounted(() => {
  devices.value = [
    {
      id: '1',
      name: '布地奈德福莫特罗',
      type: 'dpi',
      startDate: '2024-01-01',
      totalDoses: 60,
      remainingDoses: 45,
      adherence: 92
    }
  ]
})
</script>

<style scoped>
.inhaler-device {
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
