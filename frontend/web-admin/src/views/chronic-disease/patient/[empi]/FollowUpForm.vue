<template>
  <div class="follow-up-form">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="loading"
    >
      <!-- 基本信息 -->
      <el-divider content-position="left">基本信息</el-divider>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="随访日期" prop="followUpDate">
            <el-date-picker
              v-model="formData.followUpDate"
              type="date"
              placeholder="选择随访日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="随访方式" prop="followUpType">
            <el-select v-model="formData.followUpType" placeholder="选择随访方式" style="width: 100%">
              <el-option value="routine" label="常规随访" />
              <el-option value="phone" label="电话随访" />
              <el-option value="home_visit" label="上门随访" />
              <el-option value="outpatient" label="门诊随访" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="随访状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio value="completed">已完成</el-radio>
              <el-radio value="pending">待完成</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="随访人" prop="followUpBy">
            <el-input v-model="formData.followUpBy" placeholder="随访人姓名" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 指标记录 -->
      <el-divider content-position="left">指标记录</el-divider>

      <div class="indicators-section" v-if="indicatorDefinitions.length">
        <el-row :gutter="20">
          <el-col
            :xs="24"
            :sm="12"
            v-for="indicator in indicatorDefinitions"
            :key="indicator.code"
          >
            <el-form-item
              :label="indicator.name"
              :prop="`indicatorValues.${indicator.code}.value`"
            >
              <div class="indicator-input">
                <el-input-number
                  v-model="formData.indicatorValues[indicator.code].value"
                  :precision="1"
                  :step="0.1"
                  placeholder="输入数值"
                  style="flex: 1"
                />
                <span class="unit">{{ indicator.unit }}</span>
                <el-tag
                  v-if="getIndicatorStatus(indicator.code) !== 'unknown'"
                  :type="getStatusTagType(getIndicatorStatus(indicator.code))"
                  size="small"
                >
                  {{ getStatusText(getIndicatorStatus(indicator.code)) }}
                </el-tag>
              </div>
              <div class="reference-range" v-if="indicator.referenceRange">
                参考范围: {{ formatRange(indicator.referenceRange) }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <!-- 随访内容 -->
      <el-divider content-position="left">随访内容</el-divider>

      <el-form-item label="主诉" prop="chiefComplaint">
        <el-input
          v-model="formData.chiefComplaint"
          type="textarea"
          :rows="2"
          placeholder="患者主诉症状"
        />
      </el-form-item>

      <el-form-item label="用药情况" prop="medicationStatus">
        <el-radio-group v-model="formData.medicationStatus">
          <el-radio value="regular">规律用药</el-radio>
          <el-radio value="irregular">不规律用药</el-radio>
          <el-radio value="stopped">已停药</el-radio>
          <el-radio value="not_prescribed">未开药</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="生活方式" prop="lifestyleAssessment">
        <el-checkbox-group v-model="formData.lifestyleAssessment">
          <el-checkbox value="smoking">吸烟</el-checkbox>
          <el-checkbox value="drinking">饮酒</el-checkbox>
          <el-checkbox value="exercise">规律运动</el-checkbox>
          <el-checkbox value="diet">饮食控制</el-checkbox>
          <el-checkbox value="sleep">睡眠良好</el-checkbox>
        </el-checkbox-group>
      </el-form-item>

      <el-form-item label="不良反应" prop="adverseReactions">
        <el-input
          v-model="formData.adverseReactions"
          type="textarea"
          :rows="2"
          placeholder="如有不良反应请记录"
        />
      </el-form-item>

      <el-form-item label="健康指导" prop="healthGuidance">
        <el-input
          v-model="formData.healthGuidance"
          type="textarea"
          :rows="2"
          placeholder="给患者的健康指导建议"
        />
      </el-form-item>

      <el-form-item label="随访摘要" prop="summary">
        <el-input
          v-model="formData.summary"
          type="textarea"
          :rows="3"
          placeholder="本次随访总结"
        />
      </el-form-item>

      <!-- 下次随访 -->
      <el-divider content-position="left">下次随访</el-divider>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="下次随访日期" prop="nextFollowUpDate">
            <el-date-picker
              v-model="formData.nextFollowUpDate"
              type="date"
              placeholder="选择下次随访日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              :disabled-date="disabledFutureDate"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="随访提醒">
            <el-switch v-model="formData.reminderEnabled" />
            <el-text v-if="formData.reminderEnabled" type="info" style="margin-left: 8px">
              将在随访日期前3天提醒
            </el-text>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 操作按钮 -->
      <el-form-item class="form-actions">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEdit ? '保存修改' : '创建随访' }}
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { chronicDiseasePatientApi } from '@/api/chronic-disease/patient'
import { chronicDiseaseConfigApi } from '@/api/chronic-disease/config'
import type { IndicatorDefinitionV2 } from '@/api/chronic-disease/types'

const props = defineProps<{
  empi: string
  diseaseCode: string
  followUpId?: string | null
}>()

const emit = defineEmits<{
  success: []
  cancel: []
}>()

// 状态
const loading = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const indicatorDefinitions = ref<IndicatorDefinitionV2[]>([])

// 是否编辑模式
const isEdit = computed(() => !!props.followUpId)

// 表单数据
const formData = reactive({
  followUpDate: new Date().toISOString().split('T')[0],
  followUpType: 'routine',
  status: 'completed',
  followUpBy: '',
  indicatorValues: {} as Record<string, { value: number | null; status: string }>,
  chiefComplaint: '',
  medicationStatus: 'regular',
  lifestyleAssessment: [] as string[],
  adverseReactions: '',
  healthGuidance: '',
  summary: '',
  nextFollowUpDate: '',
  reminderEnabled: true
})

// 表单验证规则
const formRules: FormRules = {
  followUpDate: [
    { required: true, message: '请选择随访日期', trigger: 'change' }
  ],
  followUpType: [
    { required: true, message: '请选择随访方式', trigger: 'change' }
  ],
  followUpBy: [
    { required: true, message: '请输入随访人姓名', trigger: 'blur' }
  ],
  summary: [
    { required: true, message: '请输入随访摘要', trigger: 'blur' }
  ]
}

// 加载指标定义
async function loadIndicatorDefinitions() {
  try {
    const response = await chronicDiseaseConfigApi.getByCode(props.diseaseCode)
    indicatorDefinitions.value = response.data.data?.indicators || []

    // 初始化指标值对象
    indicatorDefinitions.value.forEach(def => {
      if (!formData.indicatorValues[def.code]) {
        formData.indicatorValues[def.code] = {
          value: null,
          status: 'unknown'
        }
      }
    })
  } catch (error) {
    console.error('加载指标定义失败:', error)
  }
}

// 加载随访详情（编辑模式）
async function loadFollowUpDetail() {
  if (!props.followUpId) return

  loading.value = true
  try {
    const response = await chronicDiseasePatientApi.getFollowUpDetail(
      props.empi,
      props.diseaseCode,
      props.followUpId
    )
    const data = response.data.data

    // 填充表单
    Object.assign(formData, {
      followUpDate: data.followUpDate,
      followUpType: data.followUpType,
      status: data.status,
      followUpBy: data.followUpBy,
      chiefComplaint: data.chiefComplaint || '',
      medicationStatus: data.medicationStatus || 'regular',
      lifestyleAssessment: data.lifestyleAssessment || [],
      adverseReactions: data.adverseReactions || '',
      healthGuidance: data.healthGuidance || '',
      summary: data.summary,
      nextFollowUpDate: data.nextFollowUpDate || '',
      reminderEnabled: data.reminderEnabled ?? true
    })

    // 填充指标值
    if (data.indicatorValues) {
      Object.keys(data.indicatorValues).forEach(code => {
        formData.indicatorValues[code] = data.indicatorValues[code]
      })
    }
  } catch (error) {
    console.error('加载随访详情失败:', error)
    ElMessage.error('加载随访详情失败')
  } finally {
    loading.value = false
  }
}

// 获取指标状态
function getIndicatorStatus(code: string): string {
  const value = formData.indicatorValues[code]?.value
  if (value === null || value === undefined) return 'unknown'

  const def = indicatorDefinitions.value.find(d => d.code === code)
  if (!def?.referenceRange) return 'unknown'

  const { min, max } = def.referenceRange

  // 检查危急阈值
  if (def.thresholds) {
    for (const threshold of def.thresholds) {
      let triggered = false
      switch (threshold.operator) {
        case '>': triggered = value > threshold.value; break
        case '<': triggered = value < threshold.value; break
        case '>=': triggered = value >= threshold.value; break
        case '<=': triggered = value <= threshold.value; break
      }
      if (triggered) {
        return threshold.level
      }
    }
  }

  // 检查参考范围
  if (min !== undefined && value < min) return 'warning'
  if (max !== undefined && value > max) return 'warning'

  return 'normal'
}

// 获取状态标签类型
function getStatusTagType(status: string): string {
  const map: Record<string, string> = {
    normal: 'success',
    warning: 'warning',
    critical: 'danger',
    unknown: 'info'
  }
  return map[status] || 'info'
}

// 获取状态文本
function getStatusText(status: string): string {
  const map: Record<string, string> = {
    normal: '正常',
    warning: '偏高',
    critical: '危急',
    unknown: '未知'
  }
  return map[status] || status
}

// 格式化范围
function formatRange(range?: { min?: number; max?: number }): string {
  if (!range) return '未设置'
  const { min, max } = range
  if (min !== undefined && max !== undefined) {
    return `${min} - ${max}`
  }
  if (min !== undefined) return `≥ ${min}`
  if (max !== undefined) return `≤ ${max}`
  return '未设置'
}

// 禁用过去的日期
function disabledFutureDate(time: Date): boolean {
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// 提交表单
async function handleSubmit() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      // 更新指标状态
      Object.keys(formData.indicatorValues).forEach(code => {
        formData.indicatorValues[code].status = getIndicatorStatus(code)
      })

      const submitData = {
        ...formData,
        empi: props.empi,
        diseaseCode: props.diseaseCode
      }

      if (isEdit.value) {
        await chronicDiseasePatientApi.updateFollowUp(
          props.empi,
          props.diseaseCode,
          props.followUpId!,
          submitData
        )
        ElMessage.success('随访记录更新成功')
      } else {
        await chronicDiseasePatientApi.createFollowUp(
          props.empi,
          props.diseaseCode,
          submitData
        )
        ElMessage.success('随访记录创建成功')
      }

      emit('success')
    } catch (error) {
      console.error('保存随访记录失败:', error)
      ElMessage.error('保存失败，请重试')
    } finally {
      submitting.value = false
    }
  })
}

// 取消
function handleCancel() {
  emit('cancel')
}

// 监听props变化
watch(() => props.followUpId, () => {
  if (props.followUpId) {
    loadFollowUpDetail()
  }
})

// 初始化
onMounted(() => {
  loadIndicatorDefinitions().then(() => {
    if (props.followUpId) {
      loadFollowUpDetail()
    }
  })
})
</script>

<style scoped lang="scss">
.follow-up-form {
  .indicators-section {
    .indicator-input {
      display: flex;
      align-items: center;
      gap: 8px;

      .unit {
        color: var(--el-text-color-secondary);
        font-size: 14px;
        min-width: 30px;
      }
    }

    .reference-range {
      font-size: 12px;
      color: var(--el-text-color-secondary);
      margin-top: 4px;
    }
  }

  .form-actions {
    margin-top: 24px;
    text-align: right;
  }
}
</style>
