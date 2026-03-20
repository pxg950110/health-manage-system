<template>
  <div class="pulmonary-function-monitor">
    <el-card class="monitor-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon class="title-icon"><Odometer /></el-icon>
            <span>肺功能监测</span>
          </div>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 肺功能指标概览 -->
      <div class="pulmonary-metrics">
        <div class="metric-card fev1">
          <div class="metric-icon">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="metric-content">
            <div class="metric-label">FEV1</div>
            <div class="metric-value">{{ latestRecord?.fev1 || '--' }}</div>
            <div class="metric-unit">L</div>
            <div class="metric-percent">{{ latestRecord?.fev1Percent || '--' }}%预计</div>
          </div>
        </div>
        <div class="metric-card fvc">
          <div class="metric-icon">
            <el-icon><DataLine /></el-icon>
          </div>
          <div class="metric-content">
            <div class="metric-label">FVC</div>
            <div class="metric-value">{{ latestRecord?.fvc || '--' }}</div>
            <div class="metric-unit">L</div>
            <div class="metric-percent">{{ latestRecord?.fvcPercent || '--' }}%预计</div>
          </div>
        </div>
        <div class="metric-card ratio">
          <div class="metric-icon">
            <el-icon><DataAnalysis /></el-icon>
          </div>
          <div class="metric-content">
            <div class="metric-label">FEV1/FVC</div>
            <div class="metric-value">{{ latestRecord?.fev1FvcRatio || '--' }}</div>
            <div class="metric-unit">%</div>
            <div class="metric-status" :class="ratioClass">{{ ratioStatus }}</div>
          </div>
        </div>
        <div class="metric-card grade">
          <div class="metric-icon">
            <el-icon><Medal /></el-icon>
          </div>
          <div class="metric-content">
            <div class="metric-label">GOLD分级</div>
            <div class="metric-value">{{ goldGrade }}</div>
            <div class="metric-unit">级</div>
            <div class="metric-desc">{{ goldDesc }}</div>
          </div>
        </div>
      </div>

      <!-- 气流受限评估 -->
      <el-alert
        :title="airflowAlert.title"
        :type="airflowAlert.type"
        :description="airflowAlert.description"
        show-icon
        :closable="false"
        class="airflow-alert"
      />

      <!-- 肺功能记录表 -->
      <div class="records-section">
        <h3 class="section-title">
          <el-icon><Document /></el-icon>
          检查记录
        </h3>
        <el-table :data="records" style="width: 100%" stripe>
          <el-table-column prop="testDate" label="检查日期" width="120" />
          <el-table-column prop="fev1" label="FEV1(L)" width="100" />
          <el-table-column prop="fev1Percent" label="FEV1%预计" width="100">
            <template #default="{ row }">
              <span class="percent-value" :class="getPercentClass(row.fev1Percent)">
                {{ row.fev1Percent }}%
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="fvc" label="FVC(L)" width="100" />
          <el-table-column prop="fvcPercent" label="FVC%预计" width="100" />
          <el-table-column prop="fev1FvcRatio" label="FEV1/FVC(%)" width="120">
            <template #default="{ row }">
              <span :class="{ 'ratio-warning': row.fev1FvcRatio < 70 }">
                {{ row.fev1FvcRatio }}%
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="dlco" label="DLCO" width="100" />
          <el-table-column label="气流受限" width="120">
            <template #default="{ row }">
              <el-tag :type="getAirflowType(row.airflowLimitation)" effect="plain">
                {{ row.airflowLimitation }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button size="small" text type="primary" @click="viewDetail(row)">
                <el-icon><View /></el-icon>
              </el-button>
              <el-button size="small" text type="danger" @click="deleteRecord(row)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加肺功能检查记录" width="600px" class="record-dialog">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="FEV1">
              <el-input v-model="form.fev1" placeholder="实际值(L)">
                <template #append>L</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="FEV1%预计">
              <el-input v-model="form.fev1Percent" placeholder="占预计值%">
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="FVC">
              <el-input v-model="form.fvc" placeholder="实际值(L)">
                <template #append>L</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="FVC%预计">
              <el-input v-model="form.fvcPercent" placeholder="占预计值%">
                <template #append>%</template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="FEV1/FVC">
          <el-input v-model="form.fev1FvcRatio" placeholder="比值(%)">
            <template #append>%</template>
          </el-input>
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
import {
  Plus,
  Odometer,
  TrendCharts,
  DataLine,
  DataAnalysis,
  Medal,
  Document,
  View,
  Delete
} from '@element-plus/icons-vue'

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

const getPercentClass = (percent: number) => {
  if (percent >= 80) return 'percent-good'
  if (percent >= 50) return 'percent-moderate'
  return 'percent-poor'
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

<style scoped lang="scss">
.pulmonary-function-monitor {
  --disease-color: var(--disease-copd);
}

.monitor-card {
  border: 1px solid var(--color-border-light);

  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid var(--color-border-light);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);

  .title-icon {
    color: var(--disease-color);
    font-size: 22px;
  }
}

/* 指标卡片 */
.pulmonary-metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;

  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 600px) {
    grid-template-columns: 1fr;
  }
}

.metric-card {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 20px;
  border-radius: var(--radius-lg);
  color: white;

  &.fev1 {
    background: var(--metric-info);
  }

  &.fvc {
    background: var(--metric-purple);
  }

  &.ratio {
    background: var(--metric-cyan);
  }

  &.grade {
    background: var(--metric-success);
  }
}

.metric-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  .el-icon {
    font-size: 20px;
  }
}

.metric-content {
  flex: 1;
  min-width: 0;
}

.metric-label {
  font-size: 13px;
  opacity: 0.9;
  margin-bottom: 6px;
}

.metric-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
  margin-bottom: 4px;
}

.metric-unit {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 4px;
}

.metric-percent,
.metric-status,
.metric-desc {
  font-size: 12px;
  opacity: 0.9;
}

.metric-status {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  margin-top: 4px;

  &.status-normal {
    background: rgba(255, 255, 255, 0.25);
  }

  &.status-abnormal {
    background: rgba(239, 68, 68, 0.5);
  }
}

.airflow-alert {
  margin-bottom: 24px;
}

/* 记录区域 */
.records-section {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border-light);

  .el-icon {
    color: var(--disease-color);
  }
}

/* 百分比样式 */
.percent-value {
  font-weight: 600;

  &.percent-good {
    color: var(--color-success);
  }

  &.percent-moderate {
    color: var(--color-warning);
  }

  &.percent-poor {
    color: var(--color-danger);
  }
}

.ratio-warning {
  color: var(--color-danger);
  font-weight: 600;
}
</style>
