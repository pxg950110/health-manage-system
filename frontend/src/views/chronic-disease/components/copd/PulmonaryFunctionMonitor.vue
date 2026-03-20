<template>
  <div class="pulmonary-function-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">肺功能监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 肺功能指标概览 -->
      <el-row :gutter="20" class="pulmonary-metrics">
        <el-col :span="6">
          <div class="metric-card fev1">
            <div class="metric-label">FEV1</div>
            <div class="metric-value">{{ latestRecord?.fev1 || '--' }}</div>
            <div class="metric-unit">L</div>
            <div class="metric-percent">{{ latestRecord?.fev1Percent || '--' }}%预计</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card fvc">
            <div class="metric-label">FVC</div>
            <div class="metric-value">{{ latestRecord?.fvc || '--' }}</div>
            <div class="metric-unit">L</div>
            <div class="metric-percent">{{ latestRecord?.fvcPercent || '--' }}%预计</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card ratio">
            <div class="metric-label">FEV1/FVC</div>
            <div class="metric-value">{{ latestRecord?.fev1FvcRatio || '--' }}</div>
            <div class="metric-unit">%</div>
            <div class="metric-status" :class="ratioClass">{{ ratioStatus }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card grade">
            <div class="metric-label">GOLD分级</div>
            <div class="metric-value">{{ goldGrade }}</div>
            <div class="metric-unit">级</div>
            <div class="metric-desc">{{ goldDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 气流受限评估 -->
      <el-alert
        :title="airflowAlert.title"
        :type="airflowAlert.type"
        :description="airflowAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 肺功能记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="fev1" label="FEV1(L)" width="100" />
        <el-table-column prop="fev1Percent" label="FEV1%预计" width="100" />
        <el-table-column prop="fvc" label="FVC(L)" width="100" />
        <el-table-column prop="fvcPercent" label="FVC%预计" width="100" />
        <el-table-column prop="fev1FvcRatio" label="FEV1/FVC(%)" width="120" />
        <el-table-column prop="dlco" label="DLCO" width="100" />
        <el-table-column label="气流受限" width="120">
          <template #default="{ row }">
            <el-tag :type="getAirflowType(row.airflowLimitation)">
              {{ row.airflowLimitation }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加肺功能检查记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="FEV1">
              <el-input v-model="form.fev1" placeholder="实际值(L)" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="FEV1%预计">
              <el-input v-model="form.fev1Percent" placeholder="占预计值%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="FVC">
              <el-input v-model="form.fvc" placeholder="实际值(L)" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="FVC%预计">
              <el-input v-model="form.fvcPercent" placeholder="占预计值%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="FEV1/FVC">
          <el-input v-model="form.fev1FvcRatio" placeholder="比值(%)" />
        </el-form-item>
        <el-form-item label="DLCO">
          <el-input v-model="form.dlco" placeholder="一氧化碳弥散量" />
        </el-form-item>
        <el-form-item label="支气管舒张试验">
          <el-radio-group v-model="form.bronchodilatorTest">
            <el-radio label="positive">阳性</el-radio>
            <el-radio label="negative">阴性</el-radio>
            <el-radio label="not_done">未做</el-radio>
          </el-radio-group>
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

interface LungFunctionRecord {
  id: string
  testDate: string
  fev1: number
  fev1Percent: number
  fvc: number
  fvcPercent: number
  fev1FvcRatio: number
  dlco: string
  airflowLimitation: string
  bronchodilatorTest: string
  notes?: string
}

const records = ref<LungFunctionRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  fev1: '',
  fev1Percent: '',
  fvc: '',
  fvcPercent: '',
  fev1FvcRatio: '',
  dlco: '',
  bronchodilatorTest: 'not_done',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const ratioStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const ratio = latestRecord.value.fev1FvcRatio
  if (ratio >= 70) return '正常'
  return '降低'
})

const ratioClass = computed(() => {
  return ratioStatus.value === '正常' ? 'status-normal' : 'status-abnormal'
})

const goldGrade = computed(() => {
  if (!latestRecord.value) return '--'
  const fev1Percent = latestRecord.value.fev1Percent
  if (fev1Percent >= 80) return '1'
  if (fev1Percent >= 50) return '2'
  if (fev1Percent >= 30) return '3'
  return '4'
})

const goldDesc = computed(() => {
  if (goldGrade.value === '1') return '轻度'
  if (goldGrade.value === '2') return '中度'
  if (goldGrade.value === '3') return '重度'
  return '极重度'
})

const airflowAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加肺功能检查记录' }
  }
  
  const ratio = latestRecord.value.fev1FvcRatio
  const fev1Percent = latestRecord.value.fev1Percent
  
  if (ratio >= 70) {
    return { title: '肺功能正常', type: 'success', description: 'FEV1/FVC正常，无气流受限' }
  }
  if (fev1Percent >= 80) {
    return { title: '轻度气流受限(GOLD 1级)', type: 'warning', description: '建议戒烟，避免危险因素' }
  }
  if (fev1Percent >= 50) {
    return { title: '中度气流受限(GOLD 2级)', type: 'warning', description: '建议规律使用支气管扩张剂' }
  }
  if (fev1Percent >= 30) {
    return { title: '重度气流受限(GOLD 3级)', type: 'error', description: '建议积极治疗，评估氧疗需求' }
  }
  return { title: '极重度气流受限(GOLD 4级)', type: 'error', description: '建议综合治疗，考虑肺康复' }
})

const getAirflowType = (limitation: string) => {
  if (limitation === '无') return 'success'
  if (limitation.includes('轻度')) return ''
  if (limitation.includes('中度')) return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      fev1: 2.1,
      fev1Percent: 68,
      fvc: 3.5,
      fvcPercent: 85,
      fev1FvcRatio: 60,
      dlco: '75%',
      airflowLimitation: '中度气流受限',
      bronchodilatorTest: 'negative',
      notes: 'GOLD 2级，中度阻塞性通气功能障碍'
    }
  ]
}

const addRecord = async () => {
  try {
    const fev1Percent = parseFloat(form.value.fev1Percent)
    const ratio = parseFloat(form.value.fev1FvcRatio)
    
    let airflowLimitation = '无'
    if (ratio < 70) {
      if (fev1Percent >= 80) airflowLimitation = '轻度气流受限'
      else if (fev1Percent >= 50) airflowLimitation = '中度气流受限'
      else if (fev1Percent >= 30) airflowLimitation = '重度气流受限'
      else airflowLimitation = '极重度气流受限'
    }

    const newRecord: LungFunctionRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      fev1: parseFloat(form.value.fev1),
      fev1Percent,
      fvc: parseFloat(form.value.fvc),
      fvcPercent: parseFloat(form.value.fvcPercent),
      fev1FvcRatio: ratio,
      dlco: form.value.dlco,
      airflowLimitation,
      bronchodilatorTest: form.value.bronchodilatorTest,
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

const viewDetail = (row: LungFunctionRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: LungFunctionRecord) => {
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
    fev1: '',
    fev1Percent: '',
    fvc: '',
    fvcPercent: '',
    fev1FvcRatio: '',
    dlco: '',
    bronchodilatorTest: 'not_done',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.pulmonary-function-monitor {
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

.pulmonary-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.fev1 { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.fvc { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.ratio { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.metric-card.grade { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

.metric-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.metric-unit {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.metric-percent,
.metric-status,
.metric-desc {
  font-size: 11px;
  opacity: 0.9;
}

.status-normal { color: #67C23A; font-weight: bold; }
.status-abnormal { color: #F56C6C; font-weight: bold; }
</style>
