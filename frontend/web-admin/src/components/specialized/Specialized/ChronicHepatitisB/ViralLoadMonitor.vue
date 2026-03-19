<template>
  <div class="viral-load-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>病毒载量监测</span>
          <el-button type="primary" @click="showAddDialog = true">添加记录</el-button>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="date" label="检测日期" width="180" />
        <el-table-column prop="hbvDNA" label="HBV DNA(IU/mL)" width="180">
          <template #default="{ row }">
            <el-tag :type="getDNAType(row.hbvDNA)">
              {{ row.hbvDNA > 0 ? row.hbvDNA + ' IU/mL' : '阴性' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hbsag" label="HBsAg" width="120">
          <template #default="{ row }">
            <el-tag :type="row.hbsag ? 'danger' : 'success'">
              {{ row.hbsag ? '阳性' : '阴性' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hbeag" label="HBeAg" width="120">
          <template #default="{ row }">
            <el-tag :type="row.hbeag ? 'warning' : 'success'">
              {{ row.hbeag ? '阳性' : '阴性' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="stats-row">
        <el-statistic title="检测次数" :value="records.length" />
        <el-statistic title="病毒抑制率" :value="stats.suppressionRate" suffix="%" />
        <el-statistic title="治疗应答" :value="stats.responseStatus" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface ViralRecord {
  id: string
  date: string
  hbvDNA: number
  hbsag: boolean
  hbeag: boolean
}

const records = ref<ViralRecord[]>([])
const showAddDialog = ref(false)

const stats = computed(() => {
  const suppressed = records.value.filter(r => r.hbvDNA < 20).length
  const rate = records.value.length > 0
    ? ((suppressed / records.value.length) * 100).toFixed(1)
    : 0
  
  return {
    suppressionRate: Number(rate),
    responseStatus: suppressed > 0 ? '良好' : '待评估'
  }
})

const getDNAType = (dna: number) => {
  return dna < 20 ? 'success' : dna < 2000 ? 'warning' : 'danger'
}

onMounted(() => {
  records.value = [
    {
      id: '1',
      date: '2024-01-15',
      hbvDNA: 25,
      hbsag: true,
      hbeag: false
    }
  ]
})
</script>

<style scoped>
.viral-load-monitor {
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
