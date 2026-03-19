<template>
  <div class="angina-assessment">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>心绞痛评估</span>
          <el-button type="primary" @click="showAddDialog = true">记录发作</el-button>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="date" label="发作日期" width="180" />
        <el-table-column prop="ccssGrade" label="CCSS分级" width="120">
          <template #default="{ row }">
            <el-tag :type="getGradeType(row.ccssGrade)">
              {{ gradeMap[row.ccssGrade] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="持续时间(分钟)" width="140" />
        <el-table-column prop="nitroUsed" label="硝酸甘油" width="100">
          <template #default="{ row }">
            {{ row.nitroUsed ? '使用' : '未使用' }}
          </template>
        </el-table-column>
      </el-table>
      
      <div class="stats-row">
        <el-statistic title="总发作次数" :value="stats.total" />
        <el-statistic title="平均持续时间" :value="stats.avgDuration" suffix=" 分钟" />
        <el-statistic title="硝酸甘油使用率" :value="stats.nitroRate" suffix="%" />
      </div>
    </el-card>

    <el-dialog v-model="showAddDialog" title="记录心绞痛发作" width="600px">
      <el-form :model="newRecord" label-width="120px">
        <el-form-item label="发作日期">
          <el-date-picker v-model="newRecord.date" type="datetime" />
        </el-form-item>
        <el-form-item label="CCSS分级">
          <el-select v-model="newRecord.ccssGrade">
            <el-option label="I级 - 一般活动不引起" value="I" />
            <el-option label="II级 - 日常活动稍受限" value="II" />
            <el-option label="III级 - 日常活动明显受限" value="III" />
            <el-option label="IV级 - 任何活动均可诱发" value="IV" />
          </el-select>
        </el-form-item>
        <el-form-item label="持续时间(分钟)">
          <el-input-number v-model="newRecord.duration" :min="1" :max="60" />
        </el-form-item>
        <el-form-item label="是否使用硝酸甘油">
          <el-switch v-model="newRecord.nitroUsed" />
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

interface AnginaRecord {
  id: string
  patientId: string
  date: string
  ccssGrade: 'I' | 'II' | 'III' | 'IV'
  duration: number
  nitroUsed: boolean
}

const records = ref<AnginaRecord[]>([])
const showAddDialog = ref(false)
const newRecord = ref<Partial<AnginaRecord>>({
  ccssGrade: 'II',
  nitroUsed: false
})

const gradeMap = {
  I: 'I级',
  II: 'II级',
  III: 'III级',
  IV: 'IV级'
}

const stats = computed(() => {
  const total = records.value.length
  const avgDuration = total > 0 
    ? (records.value.reduce((sum, r) => sum + r.duration, 0) / total).toFixed(1)
    : 0
  const nitroRate = total > 0
    ? ((records.value.filter(r => r.nitroUsed).length / total) * 100).toFixed(1)
    : 0
  
  return { total: Number(total), avgDuration: Number(avgDuration), nitroRate: Number(nitroRate) }
})

const getGradeType = (grade: string) => {
  const map = { I: 'success', II: 'info', III: 'warning', IV: 'danger' }
  return map[grade] || 'info'
}

const addRecord = () => {
  const record: AnginaRecord = {
    id: Date.now().toString(),
    patientId: 'patient_001',
    date: newRecord.value.date?.toISOString() || new Date().toISOString(),
    ccssGrade: newRecord.value.ccssGrade || 'II',
    duration: newRecord.value.duration || 5,
    nitroUsed: newRecord.value.nitroUsed || false
  }
  records.value.unshift(record)
  showAddDialog.value = false
  ElMessage.success('记录成功')
}

onMounted(() => {
  records.value = [
    {
      id: '1',
      patientId: 'patient_001',
      date: '2024-01-15T10:30:00',
      ccssGrade: 'II',
      duration: 5,
      nitroUsed: true
    }
  ]
})
</script>

<style scoped>
.angina-assessment {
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
