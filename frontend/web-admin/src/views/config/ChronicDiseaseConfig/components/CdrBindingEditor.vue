<template>
  <div class="cdr-binding-editor">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>CDR数据绑定</span>
          <el-button type="primary" size="small" @click="addBinding">
            <el-icon><Plus /></el-icon>
            添加绑定
          </el-button>
        </div>
      </template>

      <el-alert
        v-if="!bindings.length"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 16px;"
      >
        <template #title>
          请至少配置一个CDR数据绑定，用于关联临床数据
        </template>
      </el-alert>

      <div class="binding-list">
        <el-collapse v-model="activeCollapse">
          <el-collapse-item
            v-for="(binding, index) in bindings"
            :key="index"
            :name="index"
          >
            <template #title>
              <div class="binding-title">
                <el-tag :type="getSourceTagType(binding.source)" size="small">
                  {{ getSourceLabel(binding.source) }}
                </el-tag>
                <span class="binding-summary">{{ getBindingSummary(binding) }}</span>
                <el-tag v-if="binding.isPrimary" type="success" size="small" style="margin-left: 8px;">
                  主要
                </el-tag>
              </div>
            </template>

            <div class="binding-content">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="数据来源">
                    <el-select v-model="binding.source" placeholder="选择数据来源" style="width: 100%">
                      <el-option label="诊断记录" value="diagnosis" />
                      <el-option label="检验报告" value="lab_report" />
                      <el-option label="处方记录" value="prescription" />
                      <el-option label="检查报告" value="exam_report" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="是否主要绑定">
                    <el-switch v-model="binding.isPrimary" />
                    <el-tooltip content="主要绑定用于患者识别优先级判断" placement="top">
                      <el-icon style="margin-left: 8px; cursor: help;"><QuestionFilled /></el-icon>
                    </el-tooltip>
                  </el-form-item>
                </el-col>
                <el-col :span="8" style="text-align: right;">
                  <el-button type="danger" link @click="removeBinding(index)">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </el-col>
              </el-row>

              <!-- 诊断绑定配置 -->
              <template v-if="binding.source === 'diagnosis'">
                <el-divider content-position="left">ICD代码范围</el-divider>
                <div class="icd-ranges">
                  <div
                    v-for="(range, rangeIndex) in binding.icdRanges"
                    :key="rangeIndex"
                    class="icd-range-item"
                  >
                    <el-row :gutter="12" align="middle">
                      <el-col :span="6">
                        <el-input
                          v-model="range.prefix"
                          placeholder="ICD前缀，如 J44"
                        >
                          <template #prepend>前缀</template>
                        </el-input>
                      </el-col>
                      <el-col :span="14">
                        <el-select
                          v-model="range.codes"
                          multiple
                          filterable
                          allow-create
                          placeholder="选择或输入具体代码"
                          style="width: 100%"
                        >
                          <el-option
                            v-for="code in getIcdSuggestions(range.prefix)"
                            :key="code"
                            :label="code"
                            :value="code"
                          />
                        </el-select>
                      </el-col>
                      <el-col :span="4">
                        <el-button
                          type="danger"
                          link
                          @click="removeIcdRange(binding, rangeIndex)"
                          :disabled="binding.icdRanges.length <= 1"
                        >
                          <el-icon><Delete /></el-icon>
                        </el-button>
                      </el-col>
                    </el-row>
                  </div>
                  <el-button type="primary" link @click="addIcdRange(binding)">
                    <el-icon><Plus /></el-icon>
                    添加ICD范围
                  </el-button>
                </div>
              </template>

              <!-- 检验绑定配置 -->
              <template v-if="binding.source === 'lab_report'">
                <el-divider content-position="left">检验项目</el-divider>
                <el-form-item label="监测项目">
                  <el-select
                    v-model="binding.labItemCodes"
                    multiple
                    filterable
                    allow-create
                    placeholder="选择或输入检验项目代码"
                    style="width: 100%"
                  >
                    <el-option label="空腹血糖 (FPG)" value="FPG" />
                    <el-option label="糖化血红蛋白 (HBA1C)" value="HBA1C" />
                    <el-option label="FEV1" value="FEV1" />
                    <el-option label="FVC" value="FVC" />
                    <el-option label="血肌酐 (Scr)" value="Scr" />
                    <el-option label="eGFR" value="eGFR" />
                    <el-option label="总胆固醇 (TC)" value="TC" />
                    <el-option label="低密度脂蛋白 (LDL-C)" value="LDL-C" />
                  </el-select>
                </el-form-item>
              </template>

              <!-- 处方绑定配置 -->
              <template v-if="binding.source === 'prescription'">
                <el-divider content-position="left">药物类别</el-divider>
                <el-form-item label="药物类别">
                  <el-select
                    v-model="binding.drugCategories"
                    multiple
                    filterable
                    allow-create
                    placeholder="选择或输入药物类别"
                    style="width: 100%"
                  >
                    <el-option label="降糖药" value="antidiabetic" />
                    <el-option label="胰岛素" value="insulin" />
                    <el-option label="降压药" value="antihypertensive" />
                    <el-option label="调脂药" value="lipid_lowering" />
                    <el-option label="支气管扩张剂" value="bronchodilator" />
                    <el-option label="吸入性糖皮质激素" value="inhaled_corticosteroid" />
                    <el-option label="抗血小板药" value="antiplatelet" />
                  </el-select>
                </el-form-item>
              </template>

              <!-- 检查绑定配置 -->
              <template v-if="binding.source === 'exam_report'">
                <el-divider content-position="left">检查类型</el-divider>
                <el-form-item label="检查类型">
                  <el-select
                    v-model="binding.examTypes"
                    multiple
                    filterable
                    allow-create
                    placeholder="选择或输入检查类型"
                    style="width: 100%"
                  >
                    <el-option label="胸部X线" value="chest_xray" />
                    <el-option label="胸部CT" value="chest_ct" />
                    <el-option label="肺功能检查" value="pulmonary_function" />
                    <el-option label="心电图" value="ecg" />
                    <el-option label="超声心动图" value="echocardiography" />
                    <el-option label="眼底检查" value="fundus_exam" />
                    <el-option label="颈动脉超声" value="carotid_ultrasound" />
                  </el-select>
                </el-form-item>
              </template>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { Plus, Delete, QuestionFilled } from '@element-plus/icons-vue'
import type { CdrDataBinding } from '@/api/chronic-disease/types'

const props = defineProps<{
  modelValue: CdrDataBinding[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: CdrDataBinding[]]
}>()

// 绑定列表
const bindings = ref<CdrDataBinding[]>(props.modelValue || [])
const activeCollapse = ref<number[]>([])

// 监听外部变化
watch(() => props.modelValue, (val) => {
  bindings.value = val || []
}, { deep: true })

// 监听内部变化并同步
watch(bindings, (val) => {
  emit('update:modelValue', val)
}, { deep: true })

// 获取来源标签类型
const getSourceTagType = (source: string) => {
  const map: Record<string, string> = {
    diagnosis: 'primary',
    lab_report: 'success',
    prescription: 'warning',
    exam_report: 'info'
  }
  return map[source] || ''
}

// 获取来源标签
const getSourceLabel = (source: string) => {
  const map: Record<string, string> = {
    diagnosis: '诊断',
    lab_report: '检验',
    prescription: '处方',
    exam_report: '检查'
  }
  return map[source] || source
}

// 获取绑定摘要
const getBindingSummary = (binding: CdrDataBinding) => {
  if (binding.source === 'diagnosis' && binding.icdRanges?.length) {
    const prefixes = binding.icdRanges.map(r => r.prefix).join(', ')
    return `ICD: ${prefixes}`
  }
  if (binding.source === 'lab_report' && binding.labItemCodes?.length) {
    return `${binding.labItemCodes.length} 个检验项目`
  }
  if (binding.source === 'prescription' && binding.drugCategories?.length) {
    return `${binding.drugCategories.length} 个药物类别`
  }
  if (binding.source === 'exam_report' && binding.examTypes?.length) {
    return `${binding.examTypes.length} 个检查类型`
  }
  return '未配置'
}

// 获取ICD代码建议
const getIcdSuggestions = (prefix: string) => {
  const suggestions: Record<string, string[]> = {
    'J44': ['J44.0', 'J44.1', 'J44.8', 'J44.9'],
    'J40': ['J40.0', 'J40.1', 'J40.2', 'J40.3', 'J40.4', 'J40.9'],
    'E11': ['E11.0', 'E11.1', 'E11.2', 'E11.3', 'E11.4', 'E11.5', 'E11.6', 'E11.7', 'E11.8', 'E11.9'],
    'E10': ['E10.0', 'E10.1', 'E10.2', 'E10.3', 'E10.4', 'E10.5', 'E10.6', 'E10.7', 'E10.8', 'E10.9'],
    'I10': ['I10.0', 'I10.1', 'I10.9'],
    'I11': ['I11.0', 'I11.9'],
    'M81': ['M81.0', 'M81.1', 'M81.2', 'M81.3', 'M81.4', 'M81.5', 'M81.6', 'M81.7', 'M81.8', 'M81.9'],
    'M80': ['M80.0', 'M80.1', 'M80.2', 'M80.3', 'M80.4', 'M80.5', 'M80.6', 'M80.7', 'M80.8', 'M80.9']
  }
  return suggestions[prefix?.toUpperCase()] || []
}

// 添加绑定
const addBinding = () => {
  const newBinding: CdrDataBinding = {
    source: 'diagnosis',
    icdRanges: [{ prefix: '', codes: [] }],
    isPrimary: bindings.value.length === 0
  }
  bindings.value.push(newBinding)
  activeCollapse.value = [bindings.value.length - 1]
}

// 删除绑定
const removeBinding = (index: number) => {
  bindings.value.splice(index, 1)
  // 确保至少有一个主要绑定
  if (bindings.value.length > 0 && !bindings.value.some(b => b.isPrimary)) {
    bindings.value[0].isPrimary = true
  }
}

// 添加ICD范围
const addIcdRange = (binding: CdrDataBinding) => {
  if (!binding.icdRanges) {
    binding.icdRanges = []
  }
  binding.icdRanges.push({ prefix: '', codes: [] })
}

// 删除ICD范围
const removeIcdRange = (binding: CdrDataBinding, index: number) => {
  binding.icdRanges?.splice(index, 1)
}
</script>

<style scoped lang="scss">
.cdr-binding-editor {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .binding-list {
    .binding-title {
      display: flex;
      align-items: center;
      gap: 8px;
      width: 100%;

      .binding-summary {
        color: #606266;
        font-size: 13px;
      }
    }

    .binding-content {
      padding: 16px 0;
    }
  }

  .icd-ranges {
    .icd-range-item {
      margin-bottom: 12px;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
    }
  }

  :deep(.el-collapse-item__header) {
    height: auto;
    padding: 12px 16px;
    line-height: 1.5;
  }

  :deep(.el-collapse-item__content) {
    padding: 0 16px 16px;
  }
}
</style>
