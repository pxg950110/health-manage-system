<template>
  <div class="exacerbation-assessment">
    <!-- 标题栏 -->
    <div class="assessment-header">
      <h3>
        <el-icon><WarningFilled /></el-icon>
        急性加重评估
      </h3>
      <div class="header-actions">
        <el-button type="danger" size="small" @click="handleReportExacerbation">
          <el-icon><Plus /></el-icon>
          报告急性加重
        </el-button>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 当前状态概览 -->
    <el-row :gutter="16" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">急性加重风险</div>
          <div class="stat-value" :class="riskClass">{{ riskLevel }}</div>
          <div class="stat-desc">{{ riskDesc }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">近1年加重次数</div>
          <div class="stat-value">{{ yearlyExacerbations }}</div>
          <div class="stat-desc">次</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">最近加重日期</div>
          <div class="stat-value date-value">{{ lastExacerbationDate }}</div>
          <div class="stat-desc">{{ daysSinceLastExacerbation }}天前</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">住院次数</div>
          <div class="stat-value">{{ hospitalizations }}</div>
          <div class="stat-desc">次</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 急性加重风险评估 -->
    <el-card class="risk-assessment-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><DataAnalysis /></el-icon>
            风险因素评估
          </span>
          <el-tag :type="overallRiskType" size="small">{{ overallRiskText }}</el-tag>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="8" v-for="factor in riskFactors" :key="factor.id">
          <div class="risk-factor-item" :class="{ 'is-high': factor.isHigh }">
            <div class="factor-header">
              <span class="factor-name">{{ factor.name }}</span>
              <el-tag :type="factor.isHigh ? 'danger' : 'success'" size="small">
                {{ factor.isHigh ? '高风险' : '低风险' }}
              </el-tag>
            </div>
            <div class="factor-value">{{ factor.value }}</div>
            <div class="factor-desc">{{ factor.description }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 预警症状识别 -->
    <el-card class="warning-signs-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Bell /></el-icon>
            预警症状识别
          </span>
        </div>
      </template>

      <el-alert
        type="warning"
        title="以下症状提示可能发生急性加重，请及时就医"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      />

      <el-row :gutter="12">
        <el-col :span="6" v-for="sign in warningSigns" :key="sign.id">
          <div class="sign-item" :class="{ 'is-present': sign.isPresent }">
            <el-checkbox v-model="sign.isPresent" :label="sign.name" />
            <div class="sign-desc">{{ sign.description }}</div>
          </div>
        </el-col>
      </el-row>

      <div class="action-buttons" v-if="presentSignsCount > 0">
        <el-button type="warning" @click="handleConsultDoctor">
          <el-icon><Phone /></el-icon>
          联系医生
        </el-button>
        <el-button type="primary" @click="handleStartActionPlan">
          <el-icon><Document /></el-icon>
          启动行动计划
        </el-button>
      </div>
    </el-card>

    <!-- 急性加重历史记录 -->
    <el-card class="history-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Clock /></el-icon>
            急性加重历史
          </span>
          <el-select v-model="historyFilter" size="small" style="width: 120px">
            <el-option label="近1年" value="1year" />
            <el-option label="近2年" value="2year" />
            <el-option label="全部" value="all" />
          </el-select>
        </div>
      </template>

      <el-table :data="exacerbationHistory" stripe style="width: 100%" size="small" v-loading="loading">
        <el-table-column prop="date" label="发生日期" width="110" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)" size="small">
              {{ row.severity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="trigger" label="诱因" width="120" />
        <el-table-column prop="symptoms" label="主要症状" show-overflow-tooltip />
        <el-table-column prop="treatment" label="处理方式" width="120">
          <template #default="{ row }">
            <el-tag :type="getTreatmentType(row.treatment)" size="small">
              {{ row.treatment }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="持续时间" width="100" />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 预防措施 -->
    <el-card class="prevention-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><SetUp /></el-icon>
            急性加重预防措施
          </span>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="12">
          <div class="prevention-section">
            <div class="section-title">药物预防</div>
            <el-checkbox-group v-model="medicationPrevention">
              <div class="checkbox-item" v-for="item in medicationOptions" :key="item">
                <el-checkbox :label="item" />
              </div>
            </el-checkbox-group>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="prevention-section">
            <div class="section-title">非药物预防</div>
            <el-checkbox-group v-model="nonMedicationPrevention">
              <div class="checkbox-item" v-for="item in nonMedicationOptions" :key="item">
                <el-checkbox :label="item" />
              </div>
            </el-checkbox-group>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 报告急性加重对话框 -->
    <el-dialog
      v-model="showReportDialog"
      title="报告急性加重"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="reportForm" :rules="formRules" ref="formRef" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="发生日期" prop="date">
              <el-date-picker
                v-model="reportForm.date"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="严重程度" prop="severity">
              <el-select v-model="reportForm.severity" placeholder="选择严重程度" style="width: 100%">
                <el-option label="轻度" value="轻度" />
                <el-option label="中度" value="中度" />
                <el-option label="重度" value="重度" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="诱因" prop="trigger">
          <el-checkbox-group v-model="reportForm.triggers">
            <el-checkbox label="呼吸道感染" />
            <el-checkbox label="空气污染" />
            <el-checkbox label="过敏原" />
            <el-checkbox label="气候变化" />
            <el-checkbox label="用药不规范" />
            <el-checkbox label="其他" />
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="主要症状" prop="symptoms">
          <el-input
            v-model="reportForm.symptoms"
            type="textarea"
            :rows="2"
            placeholder="描述主要症状，如：呼吸困难加重、痰量增多、痰色变黄等"
          />
        </el-form-item>

        <el-form-item label="处理方式" prop="treatment">
          <el-radio-group v-model="reportForm.treatment">
            <el-radio label="自行用药">自行用药</el-radio>
            <el-radio label="门诊就诊">门诊就诊</el-radio>
            <el-radio label="急诊就诊">急诊就诊</el-radio>
            <el-radio label="住院治疗">住院治疗</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="持续时间" prop="duration">
          <el-input v-model="reportForm.duration" placeholder="如：5天" />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="reportForm.notes"
            type="textarea"
            :rows="2"
            placeholder="其他需要记录的内容"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitReport" :loading="submitting">
          提交
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="showDetailDialog"
      title="急性加重详情"
      width="500px"
    >
      <el-descriptions :column="1" border v-if="currentRecord">
        <el-descriptions-item label="发生日期">{{ currentRecord.date }}</el-descriptions-item>
        <el-descriptions-item label="严重程度">
          <el-tag :type="getSeverityType(currentRecord.severity)" size="small">
            {{ currentRecord.severity }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="诱因">{{ currentRecord.trigger }}</el-descriptions-item>
        <el-descriptions-item label="主要症状">{{ currentRecord.symptoms }}</el-descriptions-item>
        <el-descriptions-item label="处理方式">{{ currentRecord.treatment }}</el-descriptions-item>
        <el-descriptions-item label="持续时间">{{ currentRecord.duration }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import {
  Plus, Refresh, WarningFilled, DataAnalysis, Bell, Phone, Document, Clock, SetUp
} from '@element-plus/icons-vue'
import { copdApi } from '@/api/copd'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
  recordId?: number
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null,
  recordId: 0
})

// 组件状态
const loading = ref(false)
const submitting = ref(false)
const showReportDialog = ref(false)
const showDetailDialog = ref(false)
const historyFilter = ref('1year')
const formRef = ref<FormInstance>()
const currentRecord = ref<any>(null)

// 概览数据
const riskLevel = ref('高风险')
const riskClass = computed(() => riskLevel.value === '高风险' ? 'risk-high' : 'risk-low')
const riskDesc = computed(() => riskLevel.value === '高风险' ? '需加强预防措施' : '继续维持治疗')
const yearlyExacerbations = ref(2)
const lastExacerbationDate = ref('2024-01-18')
const daysSinceLastExacerbation = computed(() => 65)
const hospitalizations = ref(1)

const overallRiskType = computed(() => yearlyExacerbations.value >= 2 ? 'danger' : 'success')
const overallRiskText = computed(() => yearlyExacerbations.value >= 2 ? '高风险' : '低风险')

// 风险因素
const riskFactors = ref([
  { id: 1, name: 'FEV1', value: '57.8%', isHigh: false, description: 'GOLD II级，气流受限中度' },
  { id: 2, name: 'CAT评分', value: '15分', isHigh: false, description: '症状影响中等' },
  { id: 3, name: 'mMRC评分', value: '2级', isHigh: false, description: '气促症状中等' },
  { id: 4, name: '既往加重史', value: '2次/年', isHigh: true, description: '过去1年≥2次急性加重' },
  { id: 5, name: '吸烟状态', value: '已戒烟', isHigh: false, description: '戒烟超过6个月' },
  { id: 6, name: '合并症', value: '高血压', isHigh: false, description: '合并心血管疾病' }
])

// 预警症状
const warningSigns = ref([
  { id: 1, name: '呼吸困难加重', isPresent: false, description: '比平时更气促' },
  { id: 2, name: '痰量增多', isPresent: false, description: '痰量明显增加' },
  { id: 3, name: '痰色改变', isPresent: true, description: '痰变黄或变绿' },
  { id: 4, name: '咳嗽加重', isPresent: false, description: '咳嗽频率或程度增加' },
  { id: 5, name: '发热', isPresent: false, description: '体温超过37.3℃' },
  { id: 6, name: '乏力纳差', isPresent: true, description: '全身不适感' },
  { id: 7, name: '水肿加重', isPresent: false, description: '脚踝或腿部水肿' },
  { id: 8, name: '意识模糊', isPresent: false, description: '嗜睡或定向力障碍' }
])

const presentSignsCount = computed(() => warningSigns.value.filter(s => s.isPresent).length)

// 急性加重历史
const exacerbationHistory = ref([
  { id: 1, date: '2024-01-18', severity: '中度', trigger: '呼吸道感染', symptoms: '呼吸困难加重，痰量增多，痰色变黄', treatment: '住院治疗', duration: '8天' },
  { id: 2, date: '2023-09-05', severity: '轻度', trigger: '气候变化', symptoms: '咳嗽加重，轻度气促', treatment: '门诊就诊', duration: '5天' },
  { id: 3, date: '2023-04-20', severity: '中度', trigger: '空气污染', symptoms: '呼吸困难加重，需要增加吸入药物', treatment: '门诊就诊', duration: '7天' }
])

// 预防措施
const medicationPrevention = ref(['规律使用吸入药物', '接种流感疫苗', '接种肺炎疫苗'])
const medicationOptions = [
  '规律使用吸入药物',
  '接种流感疫苗',
  '接种肺炎疫苗',
  '预防性使用抗生素',
  '长期氧疗'
]

const nonMedicationPrevention = ref(['戒烟', '避免空气污染', '呼吸康复训练'])
const nonMedicationOptions = [
  '戒烟',
  '避免空气污染',
  '呼吸康复训练',
  '营养支持',
  '避免受凉感冒',
  '保持室内通风'
]

// 表单数据
const reportForm = ref({
  date: '',
  severity: '',
  triggers: [] as string[],
  symptoms: '',
  treatment: '',
  duration: '',
  notes: ''
})

const formRules: FormRules = {
  date: [{ required: true, message: '请选择发生日期', trigger: 'change' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }],
  symptoms: [{ required: true, message: '请描述主要症状', trigger: 'blur' }],
  treatment: [{ required: true, message: '请选择处理方式', trigger: 'change' }]
}

// 辅助函数
function getSeverityType(severity: string) {
  const map: Record<string, string> = {
    '轻度': 'success',
    '中度': 'warning',
    '重度': 'danger'
  }
  return map[severity] || 'info'
}

function getTreatmentType(treatment: string) {
  const map: Record<string, string> = {
    '自行用药': 'info',
    '门诊就诊': 'primary',
    '急诊就诊': 'warning',
    '住院治疗': 'danger'
  }
  return map[treatment] || ''
}

// 事件处理
function handleReportExacerbation() {
  reportForm.value = {
    date: new Date().toISOString().split('T')[0],
    severity: '',
    triggers: [],
    symptoms: '',
    treatment: '',
    duration: '',
    notes: ''
  }
  showReportDialog.value = true
}

async function handleRefresh() {
  loading.value = true
  try {
    if (props.recordId) {
      const data = await copdApi.getExacerbationAssessment(props.recordId)
      if (data) {
        // 更新数据
      }
    }
    ElMessage.success('数据已刷新')
  } catch (error) {
    console.error('刷新失败:', error)
    ElMessage.error('刷新失败')
  } finally {
    loading.value = false
  }
}

async function handleSubmitReport() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      if (props.recordId) {
        await copdApi.reportExacerbation(props.recordId, reportForm.value)
      }
      ElMessage.success('急性加重记录已提交')
      showReportDialog.value = false
      handleRefresh()
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    } finally {
      submitting.value = false
    }
  })
}

function handleViewDetail(row: any) {
  currentRecord.value = row
  showDetailDialog.value = true
}

function handleConsultDoctor() {
  ElMessage.info('正在联系医生...')
}

function handleStartActionPlan() {
  ElMessage.info('启动急性加重行动计划...')
}

// 生命周期
onMounted(() => {
  // 初始化
})
</script>

<style scoped lang="scss">
.exacerbation-assessment {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.assessment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  h3 {
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 0;
    font-size: 16px;
    font-weight: 500;
    color: #303133;
  }
}

.header-actions {
  display: flex;
  gap: 8px;
}

.overview-cards {
  .stat-card {
    text-align: center;

    :deep(.el-card__body) {
      padding: 16px;
    }

    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }

    .stat-value {
      font-size: 24px;
      font-weight: 600;
      color: #303133;

      &.risk-high { color: #f56c6c; }
      &.risk-low { color: #67c23a; }
      &.date-value { font-size: 16px; }
    }

    .stat-desc {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.risk-assessment-card, .warning-signs-card, .history-card, .prevention-card {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .card-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 500;
  }
}

.risk-factor-item {
  padding: 12px;
  background: #f0f9eb;
  border-radius: 8px;
  margin-bottom: 12px;

  &.is-high {
    background: #fef0f0;
  }

  .factor-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;

    .factor-name {
      font-weight: 500;
    }
  }

  .factor-value {
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 4px;
  }

  .factor-desc {
    font-size: 12px;
    color: #909399;
  }
}

.sign-item {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 8px;

  &.is-present {
    background: #fef0f0;
  }

  .sign-desc {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
    padding-left: 24px;
  }
}

.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

.prevention-section {
  .section-title {
    font-size: 14px;
    font-weight: 500;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid #ebeef5;
  }

  .checkbox-item {
    margin-bottom: 8px;
  }
}
</style>
