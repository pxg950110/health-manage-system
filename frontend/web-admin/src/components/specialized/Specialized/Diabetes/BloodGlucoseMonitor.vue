<template>
  <div class="blood-glucose-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>血糖监测</span>
          <el-button type="primary" @click="showAddDialog = true">添加记录</el-button>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="date" label="日期" width="180" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            {{ typeMap[row.type] }}
          </template>
        </el-table-column>
        <el-table-column prop="value" label="血糖值(mmol/L)" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ statusMap[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="stats-card">
        <el-statistic title="记录数" :value="records.length" />
        <el-statistic title="达标率" :value="passRate" suffix="%" />
      </div>
    </el-card>

    <el-dialog v-model="showAddDialog" title="添加血糖记录" width="600px">
      <el-form :model="newRecord" label-width="100px">
        <el-form-item label="日期时间">
          <el-date-picker v-model="newRecord.date" type="datetime" />
        </el-form-item>
        <el-form-item label="测量类型">
          <el-select v-model="newRecord.type">
            <el-option label="空腹" value="fasting" />
            <el-option label="餐后2小时" value="postprandial" />
            <el-option label="睡前" value="bedtime" />
            <el-option label="随机" value="random" />
          </el-select>
        </el-form-item>
        <el-form-item label="血糖值">
          <el-input-number v-model="newRecord.value" :min="0" :max="30" :precision="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addRecord">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

interface BloodGlucoseRecord {
  id: string
  patientId: string
  date: string
  type: 'fasting' | 'postprandial' | 'bedtime' | 'random'
  value: number
  status: 'normal' | 'high' | 'low'
}

const records = ref<BloodGlucoseRecord[]>([])
const showAddDialog = ref(false)
const newRecord = ref<Partial<BloodGlucoseRecord>>({
  type: 'fasting',
  value: 6.0
})

const typeMap = {
  fasting: '空腹',
  postprandial: '餐后2小时',
  bedtime: '睡前',
  random: '随机'
}

const statusMap = {
  normal: '正常',
  high: '偏高',
  low: '偏低'
}

const passRate = computed(() => {
  if (records.value.length === 0) return 0
  const passCount = records.value.filter(r => r.status === 'normal').length
  return ((passCount / records.value.length) * 100).toFixed(1)
})

const getStatusType = (status: string) => {
  const map = { normal: 'success', high: 'warning', low: 'danger' }
  return map[status] || 'info'
}

const addRecord = () => {
  const value = newRecord.value.value || 0
  let status: 'normal' | 'high' | 'low' = 'normal'
  
  // 根据测量类型判断血糖状态
  if (newRecord.value.type === 'fasting') {
    if (value < 4.4) status = 'low'
    else if (value > 7.0) status = 'high'
  } else {
    if (value < 3.9) status = 'low'
    else if (value > 10.0) status = 'high'
  }
  
  const record: BloodGlucoseRecord = {
    id: Date.now().toString(),
    patientId: 'patient_001',
    date: newRecord.value.date?.toISOString() || new Date().toISOString(),
    type: newRecord.value.type || 'fasting',
    value: value,
    status: status
  }
  
  records.value.unshift(record)
  showAddDialog.value = false
  ElMessage.success('添加成功')
}

onMounted(() => {
  // 加载示例数据
  records.value = [
    {
      id: '1',
      patientId: 'patient_001',
      date: '2024-01-15T08:00:00',
      type: 'fasting',
      value: 5.5,
      status: 'normal'
    },
    {
      id: '2',
      patientId: 'patient_001',
      date: '2024-01-16T10:00:00',
      type: 'postprandial',
      value: 8.5,
      status: 'high'
    }
  ]
})
</script>

<style scoped>
.blood-glucose-monitor {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stats-card {
  margin-top: 20px;
  display: flex;
  gap: 20px;
}
</style>
