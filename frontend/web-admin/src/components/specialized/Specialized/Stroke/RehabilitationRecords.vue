<template>
  <div class="rehabilitation-records">
    <!-- 标题栏 -->
    <div class="rehab-header">
      <h3>
        <el-icon><SetUp /></el-icon>
        康复训练记录
      </h3>
      <div class="header-actions">
        <el-button type="primary" size="small" @click="handleAddRecord">
          <el-icon><Plus /></el-icon>
          添加训练记录
        </el-button>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 康复进度概览 -->
    <el-row :gutter="16" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">当前康复阶段</div>
          <div class="stat-value stage-current">{{ currentStage }}</div>
          <div class="stat-desc">{{ currentStageDesc }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">本周训练次数</div>
          <div class="stat-value">{{ weeklySessions }}</div>
          <div class="stat-desc">次</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">康复进度</div>
          <div class="stat-value progress-value">{{ rehabilitationProgress }}%</div>
          <el-progress :percentage="rehabilitationProgress" :stroke-width="6" :show-text="false" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">下次评估日期</div>
          <div class="stat-value date-value">{{ nextAssessmentDate }}</div>
          <div class="stat-desc">剩余{{ daysUntilAssessment }}天</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 康复训练计划 -->
    <el-card class="plan-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Calendar /></el-icon>
            康复训练计划
          </span>
          <el-tag :type="planStatusType" size="small">{{ planStatusText }}</el-tag>
        </div>
      </template>

      <el-timeline>
        <el-timeline-item
          v-for="phase in rehabilitationPhases"
          :key="phase.id"
          :type="phase.status === 'completed' ? 'success' : phase.status === 'current' ? 'primary' : 'info'"
          :hollow="phase.status !== 'current'"
          :timestamp="phase.dateRange"
          placement="top"
        >
          <el-card shadow="never" class="phase-card" :class="{ 'is-current': phase.status === 'current' }">
            <div class="phase-header">
              <span class="phase-name">{{ phase.name }}</span>
              <el-tag :type="getPhaseTagType(phase.status)" size="small">
                {{ getPhaseStatusText(phase.status) }}
              </el-tag>
            </div>
            <div class="phase-content">{{ phase.description }}</div>
            <div class="phase-goals">
              <span class="goal-label">康复目标：</span>
              <el-tag v-for="goal in phase.goals" :key="goal" size="small" class="goal-tag">
                {{ goal }}
              </el-tag>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 训练记录表格 -->
    <el-card class="records-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Document /></el-icon>
            训练记录
          </span>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索训练类型"
            clearable
            style="width: 200px"
            size="small"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </template>

      <el-table
        :data="filteredRecords"
        stripe
        style="width: 100%"
        size="small"
        v-loading="loading"
      >
        <el-table-column prop="trainingDate" label="训练日期" width="110" />
        <el-table-column prop="trainingType" label="训练类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTrainingTypeTag(row.trainingType)" size="small">
              {{ row.trainingType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="intensity" label="强度" width="80">
          <template #default="{ row }">
            <el-rate
              v-model="row.intensity"
              :max="3"
              disabled
              size="small"
            />
          </template>
        </el-table-column>
        <el-table-column prop="therapist" label="治疗师" width="100" />
        <el-table-column prop="effect" label="效果评价" width="120">
          <template #default="{ row }">
            <el-tag :type="getEffectTagType(row.effect)" size="small">
              {{ row.effect }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="improvement" label="改善情况" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
            <el-button type="danger" link size="small" @click="handleDeleteRecord(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="totalRecords"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>

    <!-- 添加训练记录对话框 -->
    <el-dialog
      v-model="showRecordDialog"
      title="添加康复训练记录"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="recordForm" :rules="formRules" ref="formRef" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="训练日期" prop="trainingDate">
              <el-date-picker
                v-model="recordForm.trainingDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="训练类型" prop="trainingType">
              <el-select v-model="recordForm.trainingType" placeholder="选择类型" style="width: 100%">
                <el-option label="运动功能训练" value="运动功能训练" />
                <el-option label="言语训练" value="言语训练" />
                <el-option label="认知训练" value="认知训练" />
                <el-option label="吞咽训练" value="吞咽训练" />
                <el-option label="日常生活能力训练" value="日常生活能力训练" />
                <el-option label="平衡协调训练" value="平衡协调训练" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="训练时长" prop="duration">
              <el-input-number
                v-model="recordForm.duration"
                :min="5"
                :max="180"
                :step="5"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="训练强度" prop="intensity">
              <el-radio-group v-model="recordForm.intensity">
                <el-radio :label="1">轻度</el-radio>
                <el-radio :label="2">中度</el-radio>
                <el-radio :label="3">重度</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="治疗师" prop="therapist">
              <el-input v-model="recordForm.therapist" placeholder="治疗师姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="效果评价" prop="effect">
              <el-select v-model="recordForm.effect" placeholder="选择评价" style="width: 100%">
                <el-option label="显著改善" value="显著改善" />
                <el-option label="改善" value="改善" />
                <el-option label="无变化" value="无变化" />
                <el-option label="恶化" value="恶化" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="改善情况" prop="improvement">
          <el-input
            v-model="recordForm.improvement"
            type="textarea"
            :rows="3"
            placeholder="描述患者训练后的改善情况"
          />
        </el-form-item>

        <el-form-item label="下次计划" prop="nextPlan">
          <el-input
            v-model="recordForm.nextPlan"
            type="textarea"
            :rows="2"
            placeholder="下次训练计划"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showRecordDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRecord" :loading="submitting">
          提交
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="showDetailDialog"
      title="训练记录详情"
      width="500px"
    >
      <el-descriptions :column="1" border v-if="currentRecord">
        <el-descriptions-item label="训练日期">{{ currentRecord.trainingDate }}</el-descriptions-item>
        <el-descriptions-item label="训练类型">{{ currentRecord.trainingType }}</el-descriptions-item>
        <el-descriptions-item label="训练时长">{{ currentRecord.duration }}分钟</el-descriptions-item>
        <el-descriptions-item label="训练强度">
          <el-rate v-model="currentRecord.intensity" :max="3" disabled />
        </el-descriptions-item>
        <el-descriptions-item label="治疗师">{{ currentRecord.therapist }}</el-descriptions-item>
        <el-descriptions-item label="效果评价">{{ currentRecord.effect }}</el-descriptions-item>
        <el-descriptions-item label="改善情况">{{ currentRecord.improvement }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Plus, Refresh, Calendar, Document, Search, SetUp
} from '@element-plus/icons-vue'
import { strokeApi } from '@/api/stroke'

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
const showRecordDialog = ref(false)
const showDetailDialog = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const totalRecords = ref(0)
const formRef = ref<FormInstance>()
const currentRecord = ref<any>(null)

// 康复概览数据
const currentStage = ref('恢复期')
const currentStageDesc = ref('运动功能恢复中')
const weeklySessions = ref(5)
const rehabilitationProgress = ref(65)
const nextAssessmentDate = ref('2024-04-15')
const daysUntilAssessment = computed(() => {
  const today = new Date()
  const next = new Date(nextAssessmentDate.value)
  return Math.ceil((next.getTime() - today.getTime()) / (1000 * 60 * 60 * 24))
})

const planStatusType = computed(() => rehabilitationProgress.value >= 80 ? 'success' : 'warning')
const planStatusText = computed(() => rehabilitationProgress.value >= 80 ? '即将完成' : '进行中')

// 康复阶段
const rehabilitationPhases = ref([
  {
    id: 1,
    name: '急性期康复',
    dateRange: '2024-03-01 - 2024-03-07',
    status: 'completed',
    description: '床边康复，预防并发症，维持关节活动度',
    goals: ['预防压疮', '维持关节活动', '早期被动运动']
  },
  {
    id: 2,
    name: '恢复早期',
    dateRange: '2024-03-08 - 2024-03-21',
    status: 'completed',
    description: '主动运动训练，提高肌力，促进神经功能恢复',
    goals: ['提高肌力', '平衡训练', '坐站转移']
  },
  {
    id: 3,
    name: '恢复期',
    dateRange: '2024-03-22 - 2024-04-21',
    status: 'current',
    description: '强化运动功能训练，提高日常生活能力',
    goals: ['步行训练', '精细动作', 'ADL训练']
  },
  {
    id: 4,
    name: '后遗症期',
    dateRange: '2024-04-22 - 2024-06-22',
    status: 'pending',
    description: '巩固康复效果，回归家庭和社会',
    goals: ['社区康复', '职业训练', '生活质量']
  }
])

// 训练记录
const trainingRecords = ref([
  {
    id: 1,
    trainingDate: '2024-03-19',
    trainingType: '运动功能训练',
    duration: 45,
    intensity: 2,
    therapist: '李康复师',
    effect: '改善',
    improvement: '下肢肌力提高，可独立站立2分钟'
  },
  {
    id: 2,
    trainingDate: '2024-03-18',
    trainingType: '言语训练',
    duration: 30,
    intensity: 1,
    therapist: '王言语师',
    effect: '显著改善',
    improvement: '发音清晰度提高，可完成简单对话'
  },
  {
    id: 3,
    trainingDate: '2024-03-17',
    trainingType: '认知训练',
    duration: 40,
    intensity: 2,
    therapist: '张认知师',
    effect: '改善',
    improvement: '记忆力改善，可记住3个日常事项'
  },
  {
    id: 4,
    trainingDate: '2024-03-16',
    trainingType: '平衡协调训练',
    duration: 35,
    intensity: 2,
    therapist: '李康复师',
    effect: '改善',
    improvement: '平衡能力提高，可单脚站立5秒'
  }
])

const filteredRecords = computed(() => {
  if (!searchKeyword.value) return trainingRecords.value
  return trainingRecords.value.filter(r =>
    r.trainingType.includes(searchKeyword.value)
  )
})

// 表单数据
const recordForm = ref({
  trainingDate: '',
  trainingType: '',
  duration: 30,
  intensity: 2,
  therapist: '',
  effect: '',
  improvement: '',
  nextPlan: ''
})

const formRules: FormRules = {
  trainingDate: [{ required: true, message: '请选择训练日期', trigger: 'change' }],
  trainingType: [{ required: true, message: '请选择训练类型', trigger: 'change' }],
  duration: [{ required: true, message: '请输入训练时长', trigger: 'blur' }],
  therapist: [{ required: true, message: '请输入治疗师姓名', trigger: 'blur' }],
  effect: [{ required: true, message: '请选择效果评价', trigger: 'change' }]
}

// 辅助函数
function getPhaseTagType(status: string) {
  const map: Record<string, string> = {
    completed: 'success',
    current: 'primary',
    pending: 'info'
  }
  return map[status] || 'info'
}

function getPhaseStatusText(status: string) {
  const map: Record<string, string> = {
    completed: '已完成',
    current: '进行中',
    pending: '待开始'
  }
  return map[status] || '未知'
}

function getTrainingTypeTag(type: string) {
  const map: Record<string, string> = {
    '运动功能训练': 'primary',
    '言语训练': 'success',
    '认知训练': 'warning',
    '吞咽训练': 'danger',
    '日常生活能力训练': 'info',
    '平衡协调训练': ''
  }
  return map[type] || ''
}

function getEffectTagType(effect: string) {
  const map: Record<string, string> = {
    '显著改善': 'success',
    '改善': 'primary',
    '无变化': 'warning',
    '恶化': 'danger'
  }
  return map[effect] || 'info'
}

// 事件处理
function handleAddRecord() {
  recordForm.value = {
    trainingDate: new Date().toISOString().split('T')[0],
    trainingType: '',
    duration: 30,
    intensity: 2,
    therapist: '',
    effect: '',
    improvement: '',
    nextPlan: ''
  }
  showRecordDialog.value = true
}

async function handleRefresh() {
  loading.value = true
  try {
    if (props.recordId) {
      const data = await strokeApi.getRehabilitationRecords(props.recordId)
      if (data) {
        trainingRecords.value = data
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

async function handleSubmitRecord() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      if (props.recordId) {
        await strokeApi.createRehabilitationRecord(props.recordId, recordForm.value)
      }
      ElMessage.success('训练记录已保存')
      showRecordDialog.value = false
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

async function handleDeleteRecord(row: any) {
  try {
    await ElMessageBox.confirm('确定要删除该训练记录吗？', '确认删除', {
      type: 'warning'
    })
    // 删除记录
    trainingRecords.value = trainingRecords.value.filter(r => r.id !== row.id)
    ElMessage.success('记录已删除')
  } catch (error) {
    // 用户取消
  }
}

// 生命周期
onMounted(() => {
  totalRecords.value = trainingRecords.value.length
})
</script>

<style scoped lang="scss">
.rehabilitation-records {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rehab-header {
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

      &.stage-current {
        color: #409eff;
      }

      &.progress-value {
        color: #67c23a;
      }

      &.date-value {
        font-size: 16px;
      }
    }

    .stat-desc {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.plan-card, .records-card {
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

.phase-card {
  &.is-current {
    border-color: #409eff;
    background: #ecf5ff;
  }

  .phase-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;

    .phase-name {
      font-weight: 500;
      font-size: 14px;
    }
  }

  .phase-content {
    font-size: 13px;
    color: #606266;
    margin-bottom: 8px;
  }

  .phase-goals {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-wrap: wrap;

    .goal-label {
      font-size: 12px;
      color: #909399;
    }

    .goal-tag {
      margin: 0;
    }
  }
}
</style>
