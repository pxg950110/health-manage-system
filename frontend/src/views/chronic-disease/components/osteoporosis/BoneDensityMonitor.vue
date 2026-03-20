<template>
  <div class="bone-density-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">骨密度监测(DXA)</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 骨密度指标概览 -->
      <el-row :gutter="20" class="bmd-overview">
        <el-col :span="6">
          <div class="bmd-card lumbar">
            <div class="bmd-label">腰椎L1-L4</div>
            <div class="bmd-value">{{ latestRecord?.lumbarTScore || '--' }}</div>
            <div class="bmd-unit">T值</div>
            <div class="bmd-status" :class="getTscoreClass(latestRecord?.lumbarTScore)">
              {{ getTscoreStatus(latestRecord?.lumbarTScore) }}
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="bmd-card hip">
            <div class="bmd-label">全髋</div>
            <div class="bmd-value">{{ latestRecord?.hipTScore || '--' }}</div>
            <div class="bmd-unit">T值</div>
            <div class="bmd-status" :class="getTscoreClass(latestRecord?.hipTScore)">
              {{ getTscoreStatus(latestRecord?.hipTScore) }}
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="bmd-card neck">
            <div class="bmd-label">股骨颈</div>
            <div class="bmd-value">{{ latestRecord?.neckTScore || '--' }}</div>
            <div class="bmd-unit">T值</div>
            <div class="bmd-status" :class="getTscoreClass(latestRecord?.neckTScore)">
              {{ getTscoreStatus(latestRecord?.neckTScore) }}
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="bmd-card risk">
            <div class="bmd-label">骨折风险</div>
            <div class="bmd-value">{{ fractureRisk }}</div>
            <div class="bmd-unit">FRAX评分</div>
            <div class="bmd-status">{{ fractureRiskLevel }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 诊断提示 -->
      <el-alert
        :title="diagnosisAlert.title"
        :type="diagnosisAlert.type"
        :description="diagnosisAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 骨密度记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="lumbarTScore" label="腰椎T值" width="100" />
        <el-table-column prop="hipTScore" label="全髋T值" width="100" />
        <el-table-column prop="neckTScore" label="股骨颈T值" width="110" />
        <el-table-column prop="lumbarBMD" label="腰椎BMD(g/cm²)" width="140" />
        <el-table-column label="诊断" width="120">
          <template #default="{ row }">
            <el-tag :type="getDiagnosisType(row.diagnosis)">
              {{ row.diagnosis }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="institution" label="检查机构" width="150" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加骨密度检测记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="腰椎T值">
              <el-input v-model="form.lumbarTScore" placeholder="如: -2.5" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="腰椎BMD">
              <el-input v-model="form.lumbarBMD" placeholder="g/cm²" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="全髋T值">
              <el-input v-model="form.hipTScore" placeholder="如: -1.8" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="股骨颈T值">
              <el-input v-model="form.neckTScore" placeholder="如: -2.0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="检查机构">
          <el-input v-model="form.institution" placeholder="医院/科室" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="3" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

interface BMDRecord {
  id: string
  testDate: string
  lumbarTScore: number
  hipTScore: number
  neckTScore: number
  lumbarBMD: number
  diagnosis: string
  institution: string
  notes?: string
}

const records = ref<BMDRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  lumbarTScore: '',
  hipTScore: '',
  neckTScore: '',
  lumbarBMD: '',
  institution: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const fractureRisk = computed(() => {
  if (!latestRecord.value) return '--'
  // 简化的FRAX评分估算
  const minTScore = Math.min(
    latestRecord.value.lumbarTScore,
    latestRecord.value.hipTScore,
    latestRecord.value.neckTScore
  )
  if (minTScore > -1) return '10%'
  if (minTScore > -2.5) return '20%'
  return '30%'
})

const fractureRiskLevel = computed(() => {
  if (fractureRisk.value === '10%') return '低风险'
  if (fractureRisk.value === '20%') return '中风险'
  return '高风险'
})

const diagnosisAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加骨密度检测记录' }
  }
  const minTScore = Math.min(
    latestRecord.value.lumbarTScore,
    latestRecord.value.hipTScore,
    latestRecord.value.neckTScore
  )
  if (minTScore >= -1) {
    return { title: '骨量正常', type: 'success', description: '骨密度正常，继续保持健康生活方式' }
  }
  if (minTScore > -2.5) {
    return { title: '骨量减少(低骨量)', type: 'warning', description: '建议补充钙和维生素D，适当运动，定期复查' }
  }
  return { title: '骨质疏松症', type: 'error', description: '建议进行抗骨质疏松治疗，预防骨折' }
})

const getTscoreClass = (tScore?: number) => {
  if (!tScore) return ''
  if (tScore >= -1) return 'status-normal'
  if (tScore > -2.5) return 'status-low'
  return 'status-osteoporosis'
}

const getTscoreStatus = (tScore?: number) => {
  if (!tScore) return '--'
  if (tScore >= -1) return '正常'
  if (tScore > -2.5) return '骨量减少'
  return '骨质疏松'
}

const getDiagnosisType = (diagnosis: string) => {
  if (diagnosis === '正常') return 'success'
  if (diagnosis === '骨量减少') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      lumbarTScore: -2.8,
      hipTScore: -1.8,
      neckTScore: -2.2,
      lumbarBMD: 0.85,
      diagnosis: '骨质疏松',
      institution: '北京协和医院',
      notes: '建议抗骨质疏松治疗'
    }
  ]
}

const addRecord = async () => {
  try {
    const lumbar = parseFloat(form.value.lumbarTScore)
    const hip = parseFloat(form.value.hipTScore)
    const neck = parseFloat(form.value.neckTScore)
    const minTScore = Math.min(lumbar, hip, neck)
    
    let diagnosis = '骨质疏松'
    if (minTScore >= -1) diagnosis = '正常'
    else if (minTScore > -2.5) diagnosis = '骨量减少'

    const newRecord: BMDRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      lumbarTScore: lumbar,
      hipTScore: hip,
      neckTScore: neck,
      lumbarBMD: parseFloat(form.value.lumbarBMD),
      diagnosis,
      institution: form.value.institution,
      notes: form.value.notes
    }
    records.value.unshift(newRecord)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const viewDetail = (row: BMDRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: BMDRecord) => {
  try {
    await ElMessageBox.confirm('确定删除此记录？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    records.value = records.value.filter(r => r.id !== row.id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const resetForm = () => {
  form.value = {
    testDate: '',
    lumbarTScore: '',
    hipTScore: '',
    neckTScore: '',
    lumbarBMD: '',
    institution: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.bone-density-monitor {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: bold;
}

.bmd-overview {
  margin-bottom: 20px;
}

.bmd-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.bmd-card.lumbar { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.bmd-card.hip { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.bmd-card.neck { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.bmd-card.risk { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }

.bmd-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.bmd-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.bmd-unit {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.bmd-status {
  font-size: 12px;
  font-weight: bold;
}

.status-normal { color: #67C23A; }
.status-low { color: #E6A23C; }
.status-osteoporosis { color: #F56C6C; }
</style>
