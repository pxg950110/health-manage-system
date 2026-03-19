<template>
  <div class="antihypertensive-plan">
    <!-- 页面标题 -->
    <el-card class="header-card">
      <div class="header-content">
        <div class="title-section">
          <el-icon class="icon"><FirstAidKit /></el-icon>
          <h2>降压方案管理</h2>
        </div>
        <p class="description">科学用药，精准降压</p>
      </div>
    </el-card>

    <el-row :gutter="20">
      <!-- 左侧：当前用药方案 -->
      <el-col :xs="24" :lg="16">
        <!-- 当前用药卡片 -->
        <el-card class="medications-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <span class="header-title">当前用药方案</span>
                <el-tag :type="controlStatusType" size="small">
                  {{ controlStatusLabel }}
                </el-tag>
              </div>
              <el-button type="primary" size="small" @click="showAddMedicationDialog">
                <el-icon><Plus /></el-icon>
                添加药物
              </el-button>
            </div>
          </template>

          <!-- 药物卡片列表 -->
          <div v-if="activeMedications.length > 0" class="medication-list">
            <el-timeline>
              <el-timeline-item
                v-for="med in activeMedications"
                :key="med.id"
                :timestamp="formatDate(med.startDate)"
                placement="top"
                :color="getDrugClassColor(med.drug.drugClass)"
              >
                <el-card class="medication-item" shadow="hover">
                  <div class="medication-header">
                    <div class="medication-info">
                      <h3 class="medication-name">{{ med.drug.name }}</h3>
                      <el-tag size="small" :color="getDrugClassColor(med.drug.drugClass)" style="color: white">
                        {{ getDrugClassName(med.drug.drugClass) }}
                      </el-tag>
                    </div>
                    <div class="medication-actions">
                      <el-button link type="primary" @click="editMedication(med)">
                        <el-icon><Edit /></el-icon>
                        编辑
                      </el-button>
                      <el-button link type="danger" @click="stopMedication(med)">
                        <el-icon><VideoPause /></el-icon>
                        停药
                      </el-button>
                    </div>
                  </div>

                  <el-divider style="margin: 12px 0" />

                  <div class="medication-details">
                    <el-row :gutter="16">
                      <el-col :span="12">
                        <div class="detail-item">
                          <span class="label">剂量：</span>
                          <span class="value">{{ med.dosage }} {{ med.dosageUnit }}</span>
                        </div>
                      </el-col>
                      <el-col :span="12">
                        <div class="detail-item">
                          <span class="label">频率：</span>
                          <span class="value">{{ med.frequency }}</span>
                        </div>
                      </el-col>
                      <el-col :span="24">
                        <div class="detail-item">
                          <span class="label">服药时间：</span>
                          <span class="value">{{ med.timingPoints.join('、') }}</span>
                        </div>
                      </el-col>
                    </el-row>
                  </div>

                  <!-- 不良反应 -->
                  <div v-if="med.adverseReactions && med.adverseReactions.length > 0" class="adverse-reactions">
                    <el-alert
                      type="warning"
                      :closable="false"
                      show-icon
                    >
                      <template #title>
                        <span>已记录 {{ med.adverseReactions.length }} 个不良反应</span>
                      </template>
                    </el-alert>
                    <el-button
                      size="small"
                      type="warning"
                      plain
                      style="margin-top: 8px"
                      @click="showAdverseReactions(med)"
                    >
                      查看详情
                    </el-button>
                  </div>

                  <div class="medication-footer">
                    <el-button size="small" type="danger" plain @click="showAddAdverseReactionDialog(med)">
                      <el-icon><Warning /></el-icon>
                      记录不良反应
                    </el-button>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>

          <!-- 无用药提示 -->
          <el-empty v-else description="暂无用药记录，请添加降压药物" />
        </el-card>

        <!-- 药物相互作用检查 -->
        <el-card v-if="activeMedications.length > 1" class="interaction-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">药物相互作用检查</span>
              <el-button size="small" @click="checkInteractions">
                <el-icon><Refresh /></el-icon>
                重新检查
              </el-button>
            </div>
          </template>

          <div v-if="interactionAlert" class="interaction-alert">
            <el-alert
              :type="interactionAlert.hasRisk ? 'warning' : 'success'"
              :closable="false"
              show-icon
            >
              <template #title>
                {{ interactionAlert.summary }}
              </template>
            </el-alert>
          </div>

          <div v-if="interactions.length > 0" class="interaction-list">
            <div
              v-for="(interaction, index) in sortedInteractions"
              :key="index"
              class="interaction-item"
            >
              <div class="interaction-header">
                <div class="drug-names">
                  {{ interaction.drug1 }} + {{ interaction.drug2 }}
                </div>
                <el-tag
                  :color="getInteractionColor(interaction.severity)"
                  style="color: white"
                  size="small"
                >
                  {{ getInteractionLabel(interaction.severity) }}
                </el-tag>
              </div>
              <div class="interaction-content">
                <p class="description">{{ interaction.description }}</p>
                <p class="recommendation">
                  <el-icon><InfoFilled /></el-icon>
                  {{ interaction.recommendation }}
                </p>
              </div>
            </div>
          </div>

          <el-empty v-else description="未发现明显药物相互作用" :image-size="80" />
        </el-card>
      </el-col>

      <!-- 右侧：分析和建议 -->
      <el-col :xs="24" :lg="8">
        <!-- 血压控制情况 -->
        <el-card class="control-analysis-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">血压控制分析</span>
              <el-tag size="small">最近30天</el-tag>
            </div>
          </template>

          <div v-if="controlAnalysis" class="control-content">
            <div class="control-status">
              <el-progress
                type="circle"
                :percentage="controlAnalysis.achievementRate"
                :color="getControlColor(controlAnalysis.controlStatus)"
                :width="120"
              >
                <template #default>
                  <div class="progress-content">
                    <div class="percentage">{{ controlAnalysis.achievementRate }}%</div>
                    <div class="label">达标率</div>
                  </div>
                </template>
              </el-progress>
            </div>

            <el-divider />

            <div class="bp-info">
              <div class="bp-item">
                <span class="label">平均收缩压</span>
                <span class="value">{{ controlAnalysis.avgSystolic }}</span>
                <span class="unit">mmHg</span>
              </div>
              <div class="bp-item">
                <span class="label">平均舒张压</span>
                <span class="value">{{ controlAnalysis.avgDiastolic }}</span>
                <span class="unit">mmHg</span>
              </div>
              <div class="bp-item">
                <span class="label">目标血压</span>
                <span class="value target">
                  {{ controlAnalysis.targetBP.systolic }}/{{ controlAnalysis.targetBP.diastolic }}
                </span>
                <span class="unit">mmHg</span>
              </div>
            </div>
          </div>

          <el-empty v-else description="暂无血压数据" :image-size="60" />
        </el-card>

        <!-- 方案调整建议 -->
        <el-card class="recommendations-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">方案调整建议</span>
              <el-button
                size="small"
                type="primary"
                @click="generateRecommendations"
                :loading="generatingRecommendations"
              >
                生成建议
              </el-button>
            </div>
          </template>

          <div v-if="adjustmentRecommendations.length > 0" class="recommendations-list">
            <div
              v-for="rec in adjustmentRecommendations"
              :key="rec.id"
              class="recommendation-item"
              @click="showRecommendationDetail(rec)"
            >
              <div class="rec-header">
                <el-tag :type="getPriorityType(rec.priority)" size="small">
                  {{ getPriorityLabel(rec.priority) }}
                </el-tag>
                <el-tag size="small" effect="plain">
                  {{ getTypeLabel(rec.type) }}
                </el-tag>
              </div>
              <h4 class="rec-title">{{ rec.title }}</h4>
              <p class="rec-content">{{ rec.content }}</p>
            </div>
          </div>

          <el-empty v-else description="点击生成建议按钮获取个性化调整建议" :image-size="60" />
        </el-card>

        <!-- 用药历史 -->
        <el-card class="history-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">用药历史</span>
            </div>
          </template>

          <div v-if="medicationHistory.length > 0" class="history-list">
            <div
              v-for="med in medicationHistory"
              :key="med.id"
              class="history-item"
            >
              <div class="history-header">
                <span class="drug-name">{{ med.drug.name }}</span>
                <el-tag v-if="!med.isActive" type="info" size="small">已停药</el-tag>
              </div>
              <div class="history-dates">
                {{ formatDate(med.startDate) }}
                <span v-if="med.endDate"> - {{ formatDate(med.endDate) }}</span>
              </div>
            </div>
          </div>

          <el-empty v-else description="暂无历史记录" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 添加/编辑药物对话框 -->
    <el-dialog
      v-model="medicationDialogVisible"
      :title="editingMedication ? '编辑药物' : '添加药物'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="medicationFormRef"
        :model="medicationForm"
        :rules="medicationRules"
        label-width="100px"
      >
        <el-form-item label="选择药物" prop="drugId">
          <el-select
            v-model="medicationForm.drugId"
            placeholder="请选择降压药物"
            style="width: 100%"
            filterable
            @change="handleDrugChange"
          >
            <el-option-group
              v-for="group in drugGroups"
              :key="group.label"
              :label="group.label"
            >
              <el-option
                v-for="drug in group.options"
                :key="drug.id"
                :label="drug.name"
                :value="drug.id"
              />
            </el-option-group>
          </el-select>
        </el-form-item>

        <el-form-item label="剂量" prop="dosage">
          <el-input-number
            v-model="medicationForm.dosage"
            :min="selectedDrug?.dosageRange.min || 0"
            :max="selectedDrug?.dosageRange.max || 100"
            :step="0.5"
            style="width: 200px"
          />
          <span class="unit">{{ selectedDrug?.dosageRange.unit || '' }}</span>
        </el-form-item>

        <el-form-item label="服药频率" prop="frequency">
          <el-input v-model="medicationForm.frequency" placeholder="如：每日1次" />
        </el-form-item>

        <el-form-item label="服药时间" prop="timingPoints">
          <el-checkbox-group v-model="medicationForm.timingPoints">
            <el-checkbox label="早餐前" />
            <el-checkbox label="早餐后" />
            <el-checkbox label="午餐后" />
            <el-checkbox label="晚餐后" />
            <el-checkbox label="睡前" />
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="medicationForm.startDate"
            type="date"
            placeholder="选择开始日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="medicationForm.notes"
            type="textarea"
            :rows="2"
            placeholder="可选：记录特殊情况"
          />
        </el-form-item>

        <!-- 药物信息提示 -->
        <el-alert
          v-if="selectedDrug"
          type="info"
          :closable="false"
          style="margin-top: 10px"
        >
          <template #title>
            <div class="drug-info-alert">
              <p><strong>适应症：</strong>{{ selectedDrug.indications.join('、') }}</p>
              <p><strong>禁忌症：</strong>{{ selectedDrug.contraindications.join('、') }}</p>
              <p><strong>常见不良反应：</strong>{{ selectedDrug.sideEffects.join('、') }}</p>
            </div>
          </template>
        </el-alert>
      </el-form>

      <template #footer>
        <el-button @click="medicationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMedication" :loading="saving">
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 不良反应记录对话框 -->
    <el-dialog
      v-model="adverseReactionDialogVisible"
      title="记录不良反应"
      width="500px"
    >
      <el-form
        ref="adverseReactionFormRef"
        :model="adverseReactionForm"
        :rules="adverseReactionRules"
        label-width="100px"
      >
        <el-form-item label="反应描述" prop="description">
          <el-input
            v-model="adverseReactionForm.description"
            type="textarea"
            :rows="3"
            placeholder="请描述不良反应症状"
          />
        </el-form-item>

        <el-form-item label="严重程度" prop="severity">
          <el-radio-group v-model="adverseReactionForm.severity">
            <el-radio label="mild">轻度</el-radio>
            <el-radio label="moderate">中度</el-radio>
            <el-radio label="severe">重度</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="发生时间" prop="occurredAt">
          <el-date-picker
            v-model="adverseReactionForm.occurredAt"
            type="datetime"
            placeholder="选择发生时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="处理措施" prop="action">
          <el-input
            v-model="adverseReactionForm.action"
            type="textarea"
            :rows="2"
            placeholder="描述采取的处理措施"
          />
        </el-form-item>

        <el-form-item label="是否停药">
          <el-switch v-model="adverseReactionForm.stoppedMedication" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="adverseReactionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAdverseReaction" :loading="saving">
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 不良反应详情对话框 -->
    <el-dialog
      v-model="adverseReactionDetailVisible"
      title="不良反应记录"
      width="600px"
    >
      <el-timeline>
        <el-timeline-item
          v-for="reaction in currentAdverseReactions"
          :key="reaction.id"
          :timestamp="formatDateTime(reaction.occurredAt)"
          placement="top"
          :color="getSeverityColor(reaction.severity)"
        >
          <el-card>
            <div class="reaction-detail">
              <el-tag
                :color="getSeverityColor(reaction.severity)"
                style="color: white"
                size="small"
              >
                {{ getSeverityLabel(reaction.severity) }}
              </el-tag>
              <p class="description">{{ reaction.description }}</p>
              <p class="action"><strong>处理措施：</strong>{{ reaction.action }}</p>
              <el-tag v-if="reaction.stoppedMedication" type="danger" size="small">
                已停药
              </el-tag>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>

    <!-- 调整建议详情对话框 -->
    <el-dialog
      v-model="recommendationDetailVisible"
      title="调整建议详情"
      width="600px"
    >
      <div v-if="currentRecommendation" class="recommendation-detail">
        <el-alert
          :type="getPriorityAlertType(currentRecommendation.priority)"
          :closable="false"
          show-icon
        >
          <template #title>
            {{ currentRecommendation.title }}
          </template>
        </el-alert>

        <div class="detail-section">
          <h4>建议内容</h4>
          <p>{{ currentRecommendation.content }}</p>
        </div>

        <div class="detail-section">
          <h4>依据</h4>
          <p>{{ currentRecommendation.rationale }}</p>
        </div>

        <div v-if="currentRecommendation.guidelineReference" class="detail-section">
          <h4>指南参考</h4>
          <p>{{ currentRecommendation.guidelineReference }}</p>
        </div>

        <div v-if="currentRecommendation.relatedDrugs" class="detail-section">
          <h4>相关药物</h4>
          <el-tag
            v-for="drug in currentRecommendation.relatedDrugs"
            :key="drug"
            style="margin-right: 8px"
          >
            {{ drug }}
          </el-tag>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  FirstAidKit,
  Plus,
  Edit,
  VideoPause,
  Warning,
  Refresh,
  InfoFilled
} from '@element-plus/icons-vue'
import {
  AntihypertensiveDrugClass,
  DRUG_CLASS_NAMES,
  COMMON_ANTIHYPERTENSIVE_DRUGS,
  type MedicationRecord,
  type AntihypertensiveDrug,
  type AdverseReaction,
  type BloodPressureControlAnalysis,
  type TreatmentAdjustment,
  type DrugInteraction
} from '@/types/hypertension'
import {
  checkAllInteractions,
  sortInteractionsBySeverity,
  getInteractionSeverityColor,
  getInteractionSeverityLabel,
  generateInteractionAlert,
  getRecommendedCombinations
} from '@/utils/drug-interaction-checker'

// Props
interface Props {
  patientId?: number
}

const props = withDefaults(defineProps<Props>(), {
  patientId: undefined
})

// 响应式数据
const saving = ref(false)
const generatingRecommendations = ref(false)
const medicationDialogVisible = ref(false)
const adverseReactionDialogVisible = ref(false)
const adverseReactionDetailVisible = ref(false)
const recommendationDetailVisible = ref(false)

// 用药记录
const medications = ref<MedicationRecord[]>([])
const editingMedication = ref<MedicationRecord | null>(null)
const currentMedicationForReaction = ref<MedicationRecord | null>(null)
const currentAdverseReactions = ref<AdverseReaction[]>([])
const currentRecommendation = ref<TreatmentAdjustment | null>(null)

// 药物相互作用
const interactions = ref<DrugInteraction[]>([])
const interactionAlert = ref<ReturnType<typeof generateInteractionAlert> | null>(null)

// 血压控制分析
const controlAnalysis = ref<BloodPressureControlAnalysis | null>(null)

// 调整建议
const adjustmentRecommendations = ref<TreatmentAdjustment[]>([])

// 表单引用
const medicationFormRef = ref<FormInstance>()
const adverseReactionFormRef = ref<FormInstance>()

// 药物表单
const medicationForm = reactive({
  drugId: '',
  dosage: 0,
  dosageUnit: 'mg',
  frequency: '',
  startDate: new Date().toISOString().slice(0, 10),
  timingPoints: [] as string[],
  notes: ''
})

// 不良反应表单
const adverseReactionForm = reactive({
  description: '',
  severity: 'mild' as 'mild' | 'moderate' | 'severe',
  occurredAt: new Date().toISOString().slice(0, 19).replace('T', ' '),
  action: '',
  stoppedMedication: false
})

// 选中的药物
const selectedDrug = computed(() => {
  return COMMON_ANTIHYPERTENSIVE_DRUGS.find(d => d.id === medicationForm.drugId)
})

// 药物分组（用于选择器）
const drugGroups = computed(() => {
  const groups: Record<string, AntihypertensiveDrug[]> = {}
  
  COMMON_ANTIHYPERTENSIVE_DRUGS.forEach(drug => {
    const className = DRUG_CLASS_NAMES[drug.drugClass]
    if (!groups[className]) {
      groups[className] = []
    }
    groups[className].push(drug)
  })
  
  return Object.entries(groups).map(([label, options]) => ({
    label,
    options
  }))
})

// 当前使用的药物
const activeMedications = computed(() => {
  return medications.value.filter(m => m.isActive)
})

// 用药历史
const medicationHistory = computed(() => {
  return medications.value.filter(m => !m.isActive)
})

// 排序后的相互作用
const sortedInteractions = computed(() => {
  return sortInteractionsBySeverity(interactions.value)
})

// 控制状态标签
const controlStatusLabel = computed(() => {
  if (!controlAnalysis.value) return ''
  const labels = {
    controlled: '血压达标',
    partially_controlled: '部分达标',
    uncontrolled: '未达标'
  }
  return labels[controlAnalysis.value.controlStatus]
})

const controlStatusType = computed(() => {
  if (!controlAnalysis.value) return 'info'
  const types = {
    controlled: 'success',
    partially_controlled: 'warning',
    uncontrolled: 'danger'
  }
  return types[controlAnalysis.value.controlStatus]
})

// 表单验证规则
const medicationRules: FormRules = {
  drugId: [
    { required: true, message: '请选择药物', trigger: 'change' }
  ],
  dosage: [
    { required: true, message: '请输入剂量', trigger: 'blur' }
  ],
  frequency: [
    { required: true, message: '请输入服药频率', trigger: 'blur' }
  ],
  startDate: [
    { required: true, message: '请选择开始日期', trigger: 'change' }
  ]
}

const adverseReactionRules: FormRules = {
  description: [
    { required: true, message: '请描述不良反应', trigger: 'blur' }
  ],
  severity: [
    { required: true, message: '请选择严重程度', trigger: 'change' }
  ],
  occurredAt: [
    { required: true, message: '请选择发生时间', trigger: 'change' }
  ],
  action: [
    { required: true, message: '请描述处理措施', trigger: 'blur' }
  ]
}

// 工具函数：格式化日期
const formatDate = (dateStr: string): string => {
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const formatDateTime = (dateStr: string): string => {
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 工具函数：获取药物分类名称
const getDrugClassName = (drugClass: AntihypertensiveDrugClass): string => {
  return DRUG_CLASS_NAMES[drugClass]
}

// 工具函数：获取药物分类颜色
const getDrugClassColor = (drugClass: AntihypertensiveDrugClass): string => {
  const colors = {
    [AntihypertensiveDrugClass.CCB]: '#409eff',
    [AntihypertensiveDrugClass.ACEI]: '#67c23a',
    [AntihypertensiveDrugClass.ARB]: '#67c23a',
    [AntihypertensiveDrugClass.DIURETIC]: '#e6a23c',
    [AntihypertensiveDrugClass.BETA_BLOCKER]: '#f56c6c',
    [AntihypertensiveDrugClass.ALPHA_BLOCKER]: '#909399',
    [AntihypertensiveDrugClass.CENTRAL]: '#909399'
  }
  return colors[drugClass] || '#909399'
}

// 工具函数：获取相互作用颜色
const getInteractionColor = getInteractionSeverityColor

// 工具函数：获取相互作用标签
const getInteractionLabel = getInteractionSeverityLabel

// 工具函数：获取控制状态颜色
const getControlColor = (status: string): string => {
  const colors = {
    controlled: '#67c23a',
    partially_controlled: '#e6a23c',
    uncontrolled: '#f56c6c'
  }
  return colors[status as keyof typeof colors] || '#909399'
}

// 工具函数：获取严重程度颜色
const getSeverityColor = (severity: string): string => {
  const colors = {
    mild: '#e6a23c',
    moderate: '#f56c6c',
    severe: '#f5222d'
  }
  return colors[severity as keyof typeof colors] || '#909399'
}

// 工具函数：获取严重程度标签
const getSeverityLabel = (severity: string): string => {
  const labels = {
    mild: '轻度',
    moderate: '中度',
    severe: '重度'
  }
  return labels[severity as keyof typeof labels] || '未知'
}

// 工具函数：获取优先级类型
const getPriorityType = (priority: string): 'danger' | 'warning' | 'info' => {
  const types = {
    high: 'danger',
    medium: 'warning',
    low: 'info'
  }
  return types[priority as keyof typeof types] || 'info'
}

// 工具函数：获取优先级标签
const getPriorityLabel = (priority: string): string => {
  const labels = {
    high: '高优先级',
    medium: '中优先级',
    low: '低优先级'
  }
  return labels[priority as keyof typeof labels] || priority
}

// 工具函数：获取优先级Alert类型
const getPriorityAlertType = (priority: string): 'error' | 'warning' | 'info' => {
  const types = {
    high: 'error',
    medium: 'warning',
    low: 'info'
  }
  return types[priority as keyof typeof types] || 'info'
}

// 工具函数：获取建议类型标签
const getTypeLabel = (type: string): string => {
  const labels = {
    add: '添加药物',
    remove: '停用药物',
    adjust_dose: '调整剂量',
    change_drug: '更换药物',
    monitoring: '加强监测'
  }
  return labels[type as keyof typeof labels] || type
}

// 显示添加药物对话框
const showAddMedicationDialog = () => {
  editingMedication.value = null
  resetMedicationForm()
  medicationDialogVisible.value = true
}

// 重置药物表单
const resetMedicationForm = () => {
  medicationForm.drugId = ''
  medicationForm.dosage = 0
  medicationForm.dosageUnit = 'mg'
  medicationForm.frequency = ''
  medicationForm.startDate = new Date().toISOString().slice(0, 10)
  medicationForm.timingPoints = []
  medicationForm.notes = ''
  medicationFormRef.value?.clearValidate()
}

// 处理药物选择变化
const handleDrugChange = (drugId: string) => {
  const drug = COMMON_ANTIHYPERTENSIVE_DRUGS.find(d => d.id === drugId)
  if (drug) {
    medicationForm.dosage = drug.dosageRange.min
    medicationForm.dosageUnit = drug.dosageRange.unit
    medicationForm.frequency = drug.frequency
  }
}

// 编辑药物
const editMedication = (med: MedicationRecord) => {
  editingMedication.value = med
  medicationForm.drugId = med.drug.id
  medicationForm.dosage = med.dosage
  medicationForm.dosageUnit = med.dosageUnit
  medicationForm.frequency = med.frequency
  medicationForm.startDate = med.startDate
  medicationForm.timingPoints = [...med.timingPoints]
  medicationForm.notes = med.notes || ''
  medicationDialogVisible.value = true
}

// 保存药物
const saveMedication = async () => {
  if (!medicationFormRef.value) return
  
  await medicationFormRef.value.validate(async (valid) => {
    if (valid && selectedDrug.value) {
      saving.value = true
      try {
        if (editingMedication.value) {
          // 编辑现有记录
          const index = medications.value.findIndex(m => m.id === editingMedication.value!.id)
          if (index !== -1) {
            medications.value[index] = {
              ...editingMedication.value,
              drug: selectedDrug.value,
              dosage: medicationForm.dosage,
              dosageUnit: medicationForm.dosageUnit,
              frequency: medicationForm.frequency,
              startDate: medicationForm.startDate,
              timingPoints: medicationForm.timingPoints,
              notes: medicationForm.notes,
              updatedAt: new Date().toISOString()
            }
          }
        } else {
          // 添加新记录
          const newMedication: MedicationRecord = {
            id: `med_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`,
            patientId: props.patientId,
            drug: selectedDrug.value,
            dosage: medicationForm.dosage,
            dosageUnit: medicationForm.dosageUnit,
            frequency: medicationForm.frequency,
            startDate: medicationForm.startDate,
            isActive: true,
            timingPoints: medicationForm.timingPoints,
            notes: medicationForm.notes,
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString()
          }
          medications.value.unshift(newMedication)
        }
        
        saveToStorage()
        medicationDialogVisible.value = false
        checkInteractions()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
        console.error('保存失败:', error)
      } finally {
        saving.value = false
      }
    }
  })
}

// 停药
const stopMedication = async (med: MedicationRecord) => {
  try {
    await ElMessageBox.confirm(
      `确定要停用 ${med.drug.name} 吗？`,
      '确认停药',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    med.isActive = false
    med.endDate = new Date().toISOString().slice(0, 10)
    med.updatedAt = new Date().toISOString()
    
    saveToStorage()
    checkInteractions()
    ElMessage.success('已停药')
  } catch (error) {
    // 用户取消
  }
}

// 显示不良反应记录对话框
const showAddAdverseReactionDialog = (med: MedicationRecord) => {
  currentMedicationForReaction.value = med
  adverseReactionForm.description = ''
  adverseReactionForm.severity = 'mild'
  adverseReactionForm.occurredAt = new Date().toISOString().slice(0, 19).replace('T', ' ')
  adverseReactionForm.action = ''
  adverseReactionForm.stoppedMedication = false
  adverseReactionDialogVisible.value = true
}

// 保存不良反应
const saveAdverseReaction = async () => {
  if (!adverseReactionFormRef.value || !currentMedicationForReaction.value) return
  
  await adverseReactionFormRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        const reaction: AdverseReaction = {
          id: `ar_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`,
          medicationRecordId: currentMedicationForReaction.value!.id,
          description: adverseReactionForm.description,
          severity: adverseReactionForm.severity,
          occurredAt: adverseReactionForm.occurredAt,
          action: adverseReactionForm.action,
          stoppedMedication: adverseReactionForm.stoppedMedication,
          recordedAt: new Date().toISOString()
        }
        
        if (!currentMedicationForReaction.value.adverseReactions) {
          currentMedicationForReaction.value.adverseReactions = []
        }
        currentMedicationForReaction.value.adverseReactions.push(reaction)
        
        // 如果需要停药
        if (adverseReactionForm.stoppedMedication) {
          currentMedicationForReaction.value.isActive = false
          currentMedicationForReaction.value.endDate = new Date().toISOString().slice(0, 10)
        }
        
        saveToStorage()
        adverseReactionDialogVisible.value = false
        ElMessage.success('不良反应已记录')
      } catch (error) {
        ElMessage.error('保存失败')
        console.error('保存失败:', error)
      } finally {
        saving.value = false
      }
    }
  })
}

// 显示不良反应详情
const showAdverseReactions = (med: MedicationRecord) => {
  currentAdverseReactions.value = med.adverseReactions || []
  adverseReactionDetailVisible.value = true
}

// 检查药物相互作用
const checkInteractions = () => {
  const drugs = activeMedications.value.map(m => m.drug)
  interactions.value = checkAllInteractions(drugs)
  interactionAlert.value = generateInteractionAlert(interactions.value)
}

// 生成调整建议
const generateRecommendations = async () => {
  generatingRecommendations.value = true
  try {
    // 模拟生成过程
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const recommendations: TreatmentAdjustment[] = []
    
    // 基于血压控制情况
    if (controlAnalysis.value) {
      if (controlAnalysis.value.controlStatus === 'uncontrolled') {
        recommendations.push({
          id: `rec_${Date.now()}_1`,
          type: 'add',
          title: '考虑联合用药',
          content: '当前血压未达标，建议考虑联合使用另一种降压药物',
          rationale: '单药治疗效果不佳时，联合用药可提高达标率',
          priority: 'high',
          guidelineReference: '中国高血压防治指南2018'
        })
      } else if (controlAnalysis.value.controlStatus === 'partially_controlled') {
        recommendations.push({
          id: `rec_${Date.now()}_2`,
          type: 'adjust_dose',
          title: '调整药物剂量',
          content: '血压部分达标，可考虑调整当前药物剂量',
          rationale: '优化剂量可能提高血压达标率',
          priority: 'medium',
          guidelineReference: '中国高血压防治指南2018'
        })
      }
    }
    
    // 基于用药方案
    if (activeMedications.value.length === 1) {
      recommendations.push({
        id: `rec_${Date.now()}_3`,
        type: 'monitoring',
        title: '定期监测血压',
        content: '单药治疗期间，建议每日监测血压，评估治疗效果',
        rationale: '定期监测有助于及时调整治疗方案',
        priority: 'medium'
      })
    }
    
    // 基于相互作用
    if (interactions.value.some(i => i.severity === 'moderate' || i.severity === 'major')) {
      recommendations.push({
        id: `rec_${Date.now()}_4`,
        type: 'change_drug',
        title: '优化用药方案',
        content: '当前存在药物相互作用风险，建议咨询医生调整用药方案',
        rationale: '减少药物相互作用可提高治疗安全性',
        priority: 'high',
        relatedDrugs: interactions.value
          .filter(i => i.severity === 'moderate' || i.severity === 'major')
          .map(i => [i.drug1, i.drug2])
          .flat()
      })
    }
    
    // 推荐联合方案
    if (activeMedications.value.length === 1) {
      const currentClass = activeMedications.value[0].drug.drugClass
      const isACEIorARB = 
        currentClass === AntihypertensiveDrugClass.ACEI || 
        currentClass === AntihypertensiveDrugClass.ARB
      
      if (isACEIorARB) {
        recommendations.push({
          id: `rec_${Date.now()}_5`,
          type: 'add',
          title: '考虑A+C联合方案',
          content: '可考虑联合使用钙通道阻滞剂(CCB)，这是优选联合方案',
          rationale: 'A+C方案协同降压效果好，不良反应少',
          priority: 'medium',
          guidelineReference: '中国高血压防治指南2018 - A+C是优选联合方案'
        })
      }
    }
    
    adjustmentRecommendations.value = recommendations
    ElMessage.success(`已生成 ${recommendations.length} 条建议`)
  } catch (error) {
    ElMessage.error('生成建议失败')
    console.error('生成建议失败:', error)
  } finally {
    generatingRecommendations.value = false
  }
}

// 显示建议详情
const showRecommendationDetail = (rec: TreatmentAdjustment) => {
  currentRecommendation.value = rec
  recommendationDetailVisible.value = true
}

// 保存到localStorage
const saveToStorage = () => {
  try {
    const storageKey = `medications_${props.patientId || 'default'}`
    localStorage.setItem(storageKey, JSON.stringify(medications.value))
  } catch (error) {
    console.error('保存失败:', error)
    throw error
  }
}

// 从localStorage加载
const loadFromStorage = () => {
  try {
    const storageKey = `medications_${props.patientId || 'default'}`
    const stored = localStorage.getItem(storageKey)
    if (stored) {
      medications.value = JSON.parse(stored)
    }
  } catch (error) {
    console.error('加载失败:', error)
  }
}

// 模拟血压控制分析
const loadControlAnalysis = () => {
  // 模拟数据
  controlAnalysis.value = {
    controlStatus: 'partially_controlled',
    avgSystolic: 138,
    avgDiastolic: 85,
    achievementRate: 65,
    analysisPeriod: {
      startDate: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().slice(0, 10),
      endDate: new Date().toISOString().slice(0, 10)
    },
    targetBP: {
      systolic: 130,
      diastolic: 80
    },
    adjustmentRecommendations: []
  }
}

// 组件挂载
onMounted(() => {
  loadFromStorage()
  loadControlAnalysis()
  if (activeMedications.value.length > 1) {
    checkInteractions()
  }
})
</script>

<style scoped lang="scss">
.antihypertensive-plan {
  padding: 20px;

  .header-card {
    margin-bottom: 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .header-content {
      color: white;
      
      .title-section {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        
        .icon {
          font-size: 32px;
          margin-right: 12px;
        }
        
        h2 {
          margin: 0;
          font-size: 24px;
          font-weight: 600;
        }
      }
      
      .description {
        margin: 0;
        font-size: 14px;
        opacity: 0.9;
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .header-left {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    
    .header-title {
      font-size: 16px;
      font-weight: 600;
    }
  }

  .medications-card {
    margin-bottom: 20px;
    
    .medication-list {
      margin-top: 20px;
      
      .medication-item {
        .medication-header {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          
          .medication-info {
            display: flex;
            align-items: center;
            gap: 12px;
            
            .medication-name {
              margin: 0;
              font-size: 18px;
              font-weight: 600;
            }
          }
          
          .medication-actions {
            display: flex;
            gap: 8px;
          }
        }
        
        .medication-details {
          .detail-item {
            margin-bottom: 8px;
            
            .label {
              color: #909399;
              font-size: 14px;
            }
            
            .value {
              color: #303133;
              font-weight: 500;
              margin-left: 8px;
            }
          }
        }
        
        .adverse-reactions {
          margin-top: 16px;
          padding-top: 16px;
          border-top: 1px dashed #e4e7ed;
        }
        
        .medication-footer {
          margin-top: 16px;
          padding-top: 16px;
          border-top: 1px solid #e4e7ed;
        }
      }
    }
  }

  .interaction-card {
    margin-bottom: 20px;
    
    .interaction-alert {
      margin-bottom: 20px;
    }
    
    .interaction-list {
      .interaction-item {
        padding: 16px;
        margin-bottom: 12px;
        background: #f5f7fa;
        border-radius: 8px;
        border-left: 3px solid #e6a23c;
        
        .interaction-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;
          
          .drug-names {
            font-weight: 600;
            font-size: 15px;
          }
        }
        
        .interaction-content {
          .description {
            margin: 0 0 8px;
            font-size: 14px;
            color: #606266;
          }
          
          .recommendation {
            display: flex;
            align-items: flex-start;
            gap: 6px;
            margin: 0;
            font-size: 13px;
            color: #909399;
            
            .el-icon {
              margin-top: 2px;
            }
          }
        }
      }
    }
  }

  .control-analysis-card {
    margin-bottom: 20px;
    
    .control-content {
      .control-status {
        display: flex;
        justify-content: center;
        padding: 20px 0;
        
        .progress-content {
          text-align: center;
          
          .percentage {
            font-size: 24px;
            font-weight: bold;
            color: #303133;
          }
          
          .label {
            font-size: 12px;
            color: #909399;
            margin-top: 4px;
          }
        }
      }
      
      .bp-info {
        .bp-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12px 0;
          border-bottom: 1px solid #f0f0f0;
          
          &:last-child {
            border-bottom: none;
          }
          
          .label {
            color: #909399;
            font-size: 14px;
          }
          
          .value {
            font-size: 18px;
            font-weight: 600;
            color: #303133;
            
            &.target {
              color: #409eff;
              font-size: 16px;
            }
          }
          
          .unit {
            font-size: 12px;
            color: #909399;
            margin-left: 4px;
          }
        }
      }
    }
  }

  .recommendations-card {
    margin-bottom: 20px;
    
    .recommendations-list {
      .recommendation-item {
        padding: 16px;
        margin-bottom: 12px;
        background: #f5f7fa;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
          transform: translateY(-2px);
        }
        
        .rec-header {
          display: flex;
          gap: 8px;
          margin-bottom: 8px;
        }
        
        .rec-title {
          margin: 0 0 8px;
          font-size: 15px;
          font-weight: 600;
        }
        
        .rec-content {
          margin: 0;
          font-size: 13px;
          color: #606266;
          line-height: 1.6;
        }
      }
    }
  }

  .history-card {
    .history-list {
      max-height: 300px;
      overflow-y: auto;
      
      .history-item {
        padding: 12px;
        margin-bottom: 8px;
        background: #f5f7fa;
        border-radius: 6px;
        
        .history-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 4px;
          
          .drug-name {
            font-weight: 500;
            font-size: 14px;
          }
        }
        
        .history-dates {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }

  .unit {
    margin-left: 10px;
    color: #909399;
    font-size: 14px;
  }

  .drug-info-alert {
    p {
      margin: 4px 0;
      font-size: 13px;
    }
  }

  .recommendation-detail {
    .detail-section {
      margin-top: 20px;
      
      h4 {
        margin: 0 0 8px;
        font-size: 14px;
        color: #909399;
      }
      
      p {
        margin: 0;
        font-size: 14px;
        color: #303133;
        line-height: 1.6;
      }
    }
  }

  .reaction-detail {
    .description {
      margin: 12px 0;
      font-size: 14px;
      line-height: 1.6;
    }
    
    .action {
      margin: 8px 0;
      font-size: 13px;
      color: #606266;
    }
  }
}

// 响应式适配
@media (max-width: 768px) {
  .antihypertensive-plan {
    padding: 10px;
    
    .header-card {
      .header-content {
        .title-section {
          h2 {
            font-size: 20px;
          }
          
          .icon {
            font-size: 24px;
          }
        }
      }
    }
    
    .medication-item {
      .medication-header {
        flex-direction: column;
        gap: 12px;
        
        .medication-actions {
          width: 100%;
          justify-content: flex-end;
        }
      }
    }
  }
}
</style>
