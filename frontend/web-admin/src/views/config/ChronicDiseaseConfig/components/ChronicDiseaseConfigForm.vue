<template>
  <div class="chronic-disease-config-form">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      class="config-form"
    >
      <!-- 步骤指示器 -->
      <el-steps :active="currentStep" finish-status="success" simple class="form-steps">
        <el-step title="基本信息" />
        <el-step title="CDR绑定" />
        <el-step title="指标定义" />
        <el-step title="患者识别" />
        <el-step title="风险分层" />
      </el-steps>

      <div class="form-content">
        <!-- 步骤1: 基本信息 -->
        <div v-show="currentStep === 0" class="step-content">
          <el-card header="基本信息" shadow="never">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="专病名称" prop="name">
                  <el-input v-model="formData.name" placeholder="请输入专病名称" maxlength="50" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="专病代码" prop="code">
                  <el-input
                    v-model="formData.code"
                    placeholder="唯一标识，如 COPD、DIABETES"
                    maxlength="30"
                    :disabled="!!configId"
                  >
                    <template #append>
                      <el-button @click="validateCode" :loading="validatingCode">
                        验证
                      </el-button>
                    </template>
                  </el-input>
                  <div v-if="codeValidationMsg" :class="['code-validation', codeValid ? 'valid' : 'invalid']">
                    {{ codeValidationMsg }}
                  </div>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="描述" prop="description">
              <el-input
                v-model="formData.description"
                type="textarea"
                :rows="3"
                placeholder="请输入专病描述"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>

            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="图标" prop="icon">
                  <el-select v-model="formData.icon" placeholder="选择图标" style="width: 100%">
                    <el-option
                      v-for="icon in availableIcons"
                      :key="icon.value"
                      :label="icon.label"
                      :value="icon.value"
                    >
                      <div style="display: flex; align-items: center; gap: 8px;">
                        <el-icon><component :is="icon.value" /></el-icon>
                        <span>{{ icon.label }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="主题色" prop="color">
                  <el-color-picker v-model="formData.color" :predefine="predefineColors" />
                  <span style="margin-left: 10px;">{{ formData.color }}</span>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="状态">
                  <el-tag :type="formData.status === 'DRAFT' ? 'info' : formData.status === 'PUBLISHED' ? 'success' : 'warning'">
                    {{ statusText[formData.status] || '草稿' }}
                  </el-tag>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="24">
                <el-form-item label="关联指南">
                  <el-select
                    v-model="formData.linkedGuidelineIds"
                    multiple
                    filterable
                    placeholder="选择关联的临床指南"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="guideline in availableGuidelines"
                      :key="guideline.id"
                      :label="guideline.title"
                      :value="guideline.id"
                    >
                      <div style="display: flex; flex-direction: column;">
                        <span>{{ guideline.title }}</span>
                        <span style="font-size: 12px; color: #909399;">{{ guideline.category || '未分类' }}</span>
                      </div>
                    </el-option>
                  </el-select>
                  <el-alert
                    v-if="formData.linkedGuidelineIds?.length"
                    type="success"
                    :closable="false"
                    style="margin-top: 8px;"
                  >
                    已选择 {{ formData.linkedGuidelineIds.length }} 个关联指南
                  </el-alert>
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>
        </div>

        <!-- 步骤2: CDR绑定 -->
        <div v-show="currentStep === 1" class="step-content">
          <CdrBindingEditor v-model="formData.cdrBindings" />
        </div>

        <!-- 步骤3: 指标定义 -->
        <div v-show="currentStep === 2" class="step-content">
          <IndicatorEditor v-model="formData.indicators" />
        </div>

        <!-- 步骤4: 患者识别规则 -->
        <div v-show="currentStep === 3" class="step-content">
          <PatientIdRulesEditor
            v-model="formData.patientIdentification"
            :cdr-bindings="formData.cdrBindings"
          />
        </div>

        <!-- 步骤5: 风险分层 -->
        <div v-show="currentStep === 4" class="step-content">
          <el-card header="风险分层配置" shadow="never">
            <el-alert
              type="info"
              :closable="false"
              show-icon
              style="margin-bottom: 16px;"
            >
              <template #title>
                配置风险分层规则，用于自动评估患者风险等级
              </template>
            </el-alert>

            <el-form-item label="低风险条件">
              <el-select
                v-model="formData.riskStratification.low"
                multiple
                filterable
                allow-create
                placeholder="选择或输入低风险条件"
                style="width: 100%"
              >
                <el-option label="指标全部正常" value="all_indicators_normal" />
                <el-option label="无急性加重记录" value="no_acute_exacerbation" />
                <el-option label="规律随访" value="regular_followup" />
              </el-select>
            </el-form-item>

            <el-form-item label="中风险条件">
              <el-select
                v-model="formData.riskStratification.medium"
                multiple
                filterable
                allow-create
                placeholder="选择或输入中风险条件"
                style="width: 100%"
              >
                <el-option label="1-2项指标异常" value="1-2_abnormal_indicators" />
                <el-option label="近期有急性加重" value="recent_exacerbation" />
                <el-option label="不规律随访" value="irregular_followup" />
              </el-select>
            </el-form-item>

            <el-form-item label="高风险条件">
              <el-select
                v-model="formData.riskStratification.high"
                multiple
                filterable
                allow-create
                placeholder="选择或输入高风险条件"
                style="width: 100%"
              >
                <el-option label="3项以上指标异常" value="3+_abnormal_indicators" />
                <el-option label="关键指标达到危急值" value="critical_indicator" />
                <el-option label="频繁急性加重" value="frequent_exacerbation" />
                <el-option label="合并严重并发症" value="severe_complication" />
              </el-select>
            </el-form-item>
          </el-card>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="form-actions">
        <el-button @click="handleCancel">取消</el-button>
        <el-button v-if="currentStep > 0" @click="prevStep">上一步</el-button>
        <el-button v-if="currentStep < 4" type="primary" @click="nextStep">下一步</el-button>
        <el-button v-if="currentStep === 4" type="primary" :loading="saving" @click="handleSave">
          {{ configId ? '保存' : '创建' }}
        </el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Document, Heart, Lungs, Cpu, FirstAidKit,
  Stethoscope, Opportunity, DataAnalysis
} from '@element-plus/icons-vue'
import CdrBindingEditor from './CdrBindingEditor.vue'
import IndicatorEditor from './IndicatorEditor.vue'
import PatientIdRulesEditor from './PatientIdRulesEditor.vue'
import { chronicDiseaseConfigApi } from '@/api/chronic-disease/config'
import { guidelineApi } from '@/api/config-center'
import type { ChronicDiseaseConfigV2 } from '@/api/chronic-disease/types'

const props = defineProps<{
  configId?: string | null
}>()

const emit = defineEmits<{
  success: []
  cancel: []
}>()

// 表单引用
const formRef = ref()
const currentStep = ref(0)
const saving = ref(false)
const validatingCode = ref(false)
const codeValid = ref(false)
const codeValidationMsg = ref('')

// 状态文本
const statusText: Record<string, string> = {
  DRAFT: '草稿',
  PUBLISHED: '已发布',
  ARCHIVED: '已归档'
}

// 可用指南列表
const availableGuidelines = ref<Array<{ id: string; title: string; category?: string; status?: string }>>([])

// 加载可用指南
const loadGuidelines = async () => {
  try {
    const response = await guidelineApi.getList({ status: 'PUBLISHED', size: 100 })
    // 适配 API 响应格式
    const list = response.list || response.data?.list || []
    availableGuidelines.value = list.map((g: any) => ({
      id: g.id,
      title: g.title,
      category: g.category || g.subCategory,
      status: g.status
    }))
  } catch (error) {
    console.warn('加载指南列表失败:', error)
    // 如果 API 调用失败，使用空列表
    availableGuidelines.value = []
  }
}

// 可用图标
const availableIcons = [
  { label: '文档', value: 'Document' },
  { label: '心脏', value: 'Heart' },
  { label: '肺部', value: 'Lungs' },
  { label: 'CPU', value: 'Cpu' },
  { label: '急救箱', value: 'FirstAidKit' },
  { label: '听诊器', value: 'Stethoscope' },
  { label: '检测', value: 'Opportunity' },
  { label: '数据分析', value: 'DataAnalysis' }
]

// 预定义颜色
const predefineColors = [
  '#3B82F6', '#10B981', '#F59E0B', '#EF4444',
  '#8B5CF6', '#EC4899', '#06B6D4', '#84CC16'
]

// 表单数据
const formData = reactive<Partial<ChronicDiseaseConfigV2>>({
  name: '',
  code: '',
  description: '',
  icon: 'Document',
  color: '#3B82F6',
  status: 'DRAFT',
  version: '1.0.0',
  cdrBindings: [],
  indicators: [],
  patientIdentification: {
    primaryIcdRanges: [],
    labCriteria: [],
    minCriteriaCount: 1
  },
  riskStratification: {
    low: [],
    medium: [],
    high: []
  },
  components: [],
  linkedGuidelineIds: []
})

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入专病名称', trigger: 'blur' },
    { min: 2, max: 50, message: '名称长度为2-50个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入专病代码', trigger: 'blur' },
    { pattern: /^[A-Z][A-Z0-9_]*$/, message: '代码必须以大写字母开头，只能包含大写字母、数字和下划线', trigger: 'blur' }
  ]
}

// 加载配置数据
const loadConfig = async () => {
  if (!props.configId) return

  try {
    const response = await chronicDiseaseConfigApi.get(props.configId)
    const config = response.data.data

    // 填充表单数据
    Object.assign(formData, {
      name: config.name,
      code: config.code,
      description: config.description,
      icon: config.icon,
      color: config.color,
      status: config.status,
      version: config.version,
      cdrBindings: config.cdrBindings || [],
      indicators: config.indicators || [],
      patientIdentification: config.patientIdentification || {
        primaryIcdRanges: [],
        labCriteria: [],
        minCriteriaCount: 1
      },
      riskStratification: config.riskStratification || {
        low: [],
        medium: [],
        high: []
      },
      components: config.components || []
    })

    codeValid.value = true
    codeValidationMsg.value = '代码有效'
  } catch (error) {
    ElMessage.error('加载配置失败')
  }
}

// 验证代码唯一性
const validateCode = async () => {
  if (!formData.code) {
    codeValidationMsg.value = '请先输入代码'
    codeValid.value = false
    return
  }

  validatingCode.value = true
  try {
    const response = await chronicDiseaseConfigApi.validateCode(
      formData.code,
      props.configId || undefined
    )
    codeValid.value = response.data.data.valid
    codeValidationMsg.value = codeValid.value ? '代码可用' : '代码已存在'
  } catch (error) {
    codeValidationMsg.value = '验证失败'
    codeValid.value = false
  } finally {
    validatingCode.value = false
  }
}

// 下一步
const nextStep = async () => {
  if (currentStep.value === 0) {
    // 验证基本信息
    const valid = await formRef.value?.validate().catch(() => false)
    if (!valid) return

    if (!codeValid.value) {
      ElMessage.warning('请先验证代码唯一性')
      return
    }
  }

  if (currentStep.value < 4) {
    currentStep.value++
  }
}

// 上一步
const prevStep = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

// 保存
const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  // 验证CDR绑定
  if (!formData.cdrBindings || formData.cdrBindings.length === 0) {
    ElMessage.warning('请至少配置一个CDR数据绑定')
    currentStep.value = 1
    return
  }

  // 验证患者识别规则
  if (!formData.patientIdentification?.primaryIcdRanges?.length) {
    ElMessage.warning('请配置患者识别的主要ICD范围')
    currentStep.value = 3
    return
  }

  saving.value = true
  try {
    if (props.configId) {
      await chronicDiseaseConfigApi.update(props.configId, formData)
      ElMessage.success('配置更新成功')
    } else {
      await chronicDiseaseConfigApi.create(formData as any)
      ElMessage.success('配置创建成功')
    }
    emit('success')
  } catch (error: any) {
    ElMessage.error(error.message || '保存失败')
  } finally {
    saving.value = false
  }
}

// 取消
const handleCancel = () => {
  emit('cancel')
}

onMounted(() => {
  loadConfig()
  loadGuidelines()
})
</script>

<style scoped lang="scss">
.chronic-disease-config-form {
  .form-steps {
    margin-bottom: 24px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 4px;
  }

  .form-content {
    min-height: 400px;
    margin-bottom: 24px;
  }

  .step-content {
    :deep(.el-card__header) {
      padding: 12px 16px;
      background: #f5f7fa;
      font-weight: 600;
    }
  }

  .code-validation {
    font-size: 12px;
    margin-top: 4px;

    &.valid {
      color: #67c23a;
    }

    &.invalid {
      color: #f56c6c;
    }
  }

  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 16px;
    border-top: 1px solid #ebeef5;
  }
}
</style>
