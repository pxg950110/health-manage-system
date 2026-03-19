<template>
  <div class="pci-records">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>冠脉介入记录</span>
          <el-button type="primary" @click="showAddDialog = true">添加记录</el-button>
        </div>
      </template>
      
      <el-timeline>
        <el-timeline-item
          v-for="record in records"
          :key="record.id"
          :timestamp="record.date"
          placement="top"
        >
          <el-card>
            <h4>{{ record.hospital }} - {{ record.vessel }}</h4>
            <p>支架数量: {{ record.stentCount }}</p>
            <p>DAPT结束日期: {{ record.daptEndDate }}</p>
            <el-tag :type="getDAPTStatus(record.daptEndDate)">
              {{ getDAPTText(record.daptEndDate) }}
            </el-tag>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      
      <div class="stats-row">
        <el-statistic title="PCI手术次数" :value="stats.total" />
        <el-statistic title="支架总数" :value="stats.stentTotal" />
        <el-statistic title="DAPT进行中" :value="stats.daptOngoing" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

interface PCIRecord {
  id: string
  patientId: string
  date: string
  hospital: string
  vessel: string
  stentCount: number
  daptEndDate: string
}

const records = ref<PCIRecord[]>([])
const showAddDialog = ref(false)
const newRecord = ref<Partial<PCIRecord>>({})

const stats = computed(() => {
  const total = records.value.length
  const stentTotal = records.value.reduce((sum, r) => sum + r.stentCount, 0)
  const today = new Date()
  const daptOngoing = records.value.filter(r => new Date(r.daptEndDate) > today).length
  
  return { total, stentTotal, daptOngoing }
})

const getDAPTStatus = (endDate: string) => {
  return new Date(endDate) > new Date() ? 'success' : 'info'
}

const getDAPTText = (endDate: string) => {
  return new Date(endDate) > new Date() ? 'DAPT进行中' : 'DAPT已结束'
}

const addRecord = () => {
  ElMessage.success('添加成功')
  showAddDialog.value = false
}

onMounted(() => {
  records.value = [
    {
      id: '1',
      patientId: 'patient_001',
      date: '2024-01-15',
      hospital: '北京协和医院',
      vessel: '前降支',
      stentCount: 2,
      daptEndDate: '2025-01-15'
    }
  ]
})
</script>

<style scoped>
.pci-records {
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
