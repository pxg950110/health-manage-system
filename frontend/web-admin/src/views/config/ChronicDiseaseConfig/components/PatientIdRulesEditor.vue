<template>
  <div class="patient-id-rules-editor">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>患者识别规则</span>
        </div>
      </template>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      >
        <template #title>
          配置患者识别规则，系统将基于这些规则从CDR数据中自动识别专病患者
        </template>
      </el-alert>

      <!-- 主要ICD范围 -->
      <div class="rule-section">
        <div class="section-header">
          <el-icon class="header-icon"><Collection /></el-icon>
          <span>主要识别条件</span>
          <el-tag type="danger" size="small" style="margin-left: 8px;">必填</el-tag>
        </div>

        <el-form-item label="ICD代码范围">
          <div class="icd-ranges-container">
            <div
              v-for="(range, index) in rules.primaryIcdRanges"
              :key="index"
              class="icd-range-tag"
            >
              <el-input
                v-model="rules.primaryIcdRanges[index]"
                placeholder="如 J44 或 J44-J46"
                style="width: 150px;"
              >
                <template #append>
                  <el-button
                    :icon="Delete"
                    @click="removeIcdRange(index)"
                    :disabled="rules.primaryIcdRanges.length <= 1"
                  />
                </template>
              </el-input>
            </div>
            <el-button type="primary" link @click="addIcdRange">
              <el-icon><Plus /></el-icon>
              添加ICD范围
            </el-button>
          </div>
          <div class="form-tip">
            支持单个代码（如 J44）、代码范围（如 J44-J46）或前缀匹配（如 J44 表示所有 J44.x）
          </div>
        </el-form-item>

        <!-- 从CDR绑定快速导入 -->
        <el-form-item label="从CDR导入">
          <el-button
            v-for="binding in diagnosisBindings"
            :key="binding.source"
            size="small"
            @click="importFromCdrBinding(binding)"
          >
            导入 {{ getBindingLabel(binding) }}
          </el-button>
          <span v-if="!diagnosisBindings.length" class="text-muted">
            请先在CDR绑定中配置诊断数据源
          </span>
        </el-form-item>
      </div>

      <!-- 次要条件（检验标准） -->
      <div class="rule-section">
        <div class="section-header">
          <el-icon class="header-icon"><DataAnalysis /></el-icon>
          <span>次要识别条件</span>
          <el-tag type="info" size="small" style="margin-left: 8px;">可选</el-tag>
        </div>

        <el-form-item label="检验标准">
          <div class="lab-criteria-container">
            <div
              v-for="(criteria, index) in rules.labCriteria"
              :key="index"
              class="lab-criteria-item"
            >
              <el-row :gutter="12" align="middle">
                <el-col :span="8">
                  <el-select
                    v-model="criteria.itemCode"
                    filterable
                    allow-create
                    placeholder="检验项目"
                    style="width: 100%"
                  >
                    <el-option label="空腹血糖 (FPG)" value="FPG" />
                    <el-option label="糖化血红蛋白 (HBA1C)" value="HBA1C" />
                    <el-option label="FEV1" value="FEV1" />
                    <el-option label="FEV1/FVC比值" value="FEV1_FVC" />
                    <el-option label="血肌酐 (Scr)" value="Scr" />
                    <el-option label="eGFR" value="eGFR" />
                  </el-select>
                </el-col>
                <el-col :span="4">
                  <el-select v-model="criteria.operator" style="width: 100%">
                    <el-option label="大于" value=">" />
                    <el-option label="大于等于" value=">=" />
                    <el-option label="小于" value="<" />
                    <el-option label="小于等于" value="<=" />
                  </el-select>
                </el-col>
                <el-col :span="6">
                  <el-input-number
                    v-model="criteria.value"
                    :precision="2"
                    placeholder="阈值"
                    style="width: 100%"
                  />
                </el-col>
                <el-col :span="4">
                  <el-button
                    type="danger"
                    link
                    @click="removeLabCriteria(index)"
                  >
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </el-col>
              </el-row>
            </div>
            <el-button type="primary" link @click="addLabCriteria">
              <el-icon><Plus /></el-icon>
              添加检验标准
            </el-button>
          </div>
        </el-form-item>
      </div>

      <!-- 最小条件数 -->
      <div class="rule-section">
        <div class="section-header">
          <el-icon class="header-icon"><Setting /></el-icon>
          <span>识别规则设置</span>
        </div>

        <el-form-item label="最少满足条件">
          <el-input-number
            v-model="rules.minCriteriaCount"
            :min="1"
            :max="getMaxCriteriaCount"
            style="width: 150px;"
          />
          <span class="form-tip" style="margin-left: 12px;">
            患者需满足至少 {{ rules.minCriteriaCount }} 项条件才会被识别为该专病患者
          </span>
        </el-form-item>

        <el-form-item label="识别逻辑">
          <el-radio-group v-model="rules.matchLogic">
            <el-radio value="any">满足任意条件</el-radio>
            <el-radio value="all">满足全部条件</el-radio>
            <el-radio value="custom">自定义数量</el-radio>
          </el-radio-group>
          <div class="form-tip">
            <template v-if="rules.matchLogic === 'any'">
              患者只要满足任意一项主要或次要条件即可被识别
            </template>
            <template v-else-if="rules.matchLogic === 'all'">
              患者需要满足所有配置的条件才会被识别
            </template>
            <template v-else>
              患者需要满足至少指定数量的条件才会被识别
            </template>
          </div>
        </el-form-item>
      </div>

      <!-- 规则预览 -->
      <div class="rule-preview">
        <el-divider content-position="left">规则预览</el-divider>
        <div class="preview-content">
          <pre>{{ getRulePreview }}</pre>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { Plus, Delete, Collection, DataAnalysis, Setting } from '@element-plus/icons-vue'
import type { PatientIdentificationRules, CdrDataBinding } from '@/api/chronic-disease/types'

const props = defineProps<{
  modelValue: PatientIdentificationRules
  cdrBindings?: CdrDataBinding[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: PatientIdentificationRules]
}>()

// 规则数据
const rules = ref<PatientIdentificationRules>({
  primaryIcdRanges: props.modelValue?.primaryIcdRanges || [''],
  labCriteria: props.modelValue?.labCriteria || [],
  minCriteriaCount: props.modelValue?.minCriteriaCount || 1,
  matchLogic: props.modelValue?.matchLogic || 'any'
})

// 监听外部变化
watch(() => props.modelValue, (val) => {
  if (val) {
    rules.value = {
      primaryIcdRanges: val.primaryIcdRanges || [''],
      labCriteria: val.labCriteria || [],
      minCriteriaCount: val.minCriteriaCount || 1,
      matchLogic: val.matchLogic || 'any'
    }
  }
}, { deep: true })

// 监听内部变化并同步
watch(rules, (val) => {
  emit('update:modelValue', val)
}, { deep: true })

// 获取诊断类型的CDR绑定
const diagnosisBindings = computed(() => {
  return (props.cdrBindings || []).filter(b => b.source === 'diagnosis')
})

// 获取最大条件数
const getMaxCriteriaCount = computed(() => {
  return rules.value.primaryIcdRanges.length + (rules.value.labCriteria?.length || 0)
})

// 获取绑定标签
const getBindingLabel = (binding: CdrDataBinding) => {
  if (binding.icdRanges?.length) {
    return binding.icdRanges.map(r => r.prefix).join(', ')
  }
  return '诊断绑定'
}

// 添加ICD范围
const addIcdRange = () => {
  rules.value.primaryIcdRanges.push('')
}

// 删除ICD范围
const removeIcdRange = (index: number) => {
  rules.value.primaryIcdRanges.splice(index, 1)
  // 确保至少有一个
  if (rules.value.primaryIcdRanges.length === 0) {
    rules.value.primaryIcdRanges.push('')
  }
}

// 从CDR绑定导入
const importFromCdrBinding = (binding: CdrDataBinding) => {
  if (binding.icdRanges) {
    binding.icdRanges.forEach(range => {
      if (range.prefix && !rules.value.primaryIcdRanges.includes(range.prefix)) {
        rules.value.primaryIcdRanges.push(range.prefix)
      }
      // 添加具体代码
      range.codes?.forEach(code => {
        if (!rules.value.primaryIcdRanges.includes(code)) {
          rules.value.primaryIcdRanges.push(code)
        }
      })
    })
    // 移除空值
    rules.value.primaryIcdRanges = rules.value.primaryIcdRanges.filter(r => r)
    if (rules.value.primaryIcdRanges.length === 0) {
      rules.value.primaryIcdRanges.push('')
    }
  }
}

// 添加检验标准
const addLabCriteria = () => {
  if (!rules.value.labCriteria) {
    rules.value.labCriteria = []
  }
  rules.value.labCriteria.push({
    itemCode: '',
    operator: '>',
    value: 0
  })
}

// 删除检验标准
const removeLabCriteria = (index: number) => {
  rules.value.labCriteria?.splice(index, 1)
}

// 获取规则预览
const getRulePreview = computed(() => {
  const lines: string[] = ['患者识别规则：', '']

  lines.push('【主要条件 - ICD诊断】')
  const validIcd = rules.value.primaryIcdRanges.filter(r => r)
  if (validIcd.length > 0) {
    validIcd.forEach(icd => {
      lines.push(`  - 诊断代码匹配: ${icd}`)
    })
  } else {
    lines.push('  (未配置)')
  }

  lines.push('')
  lines.push('【次要条件 - 检验标准】')
  if (rules.value.labCriteria && rules.value.labCriteria.length > 0) {
    rules.value.labCriteria.forEach(criteria => {
      if (criteria.itemCode) {
        lines.push(`  - ${criteria.itemCode} ${criteria.operator} ${criteria.value}`)
      }
    })
  } else {
    lines.push('  (未配置)')
  }

  lines.push('')
  lines.push('【匹配规则】')
  if (rules.value.matchLogic === 'any') {
    lines.push('  满足任意一项条件即可识别')
  } else if (rules.value.matchLogic === 'all') {
    lines.push('  需要满足全部条件')
  } else {
    lines.push(`  至少满足 ${rules.value.minCriteriaCount} 项条件`)
  }

  return lines.join('\n')
})
</script>

<style scoped lang="scss">
.patient-id-rules-editor {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .rule-section {
    padding: 16px;
    margin-bottom: 16px;
    background: #fafafa;
    border-radius: 4px;

    .section-header {
      display: flex;
      align-items: center;
      margin-bottom: 16px;
      font-weight: 600;
      font-size: 14px;

      .header-icon {
        margin-right: 8px;
        color: #409eff;
      }
    }
  }

  .icd-ranges-container {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    align-items: center;

    .icd-range-tag {
      display: inline-flex;
    }
  }

  .lab-criteria-container {
    .lab-criteria-item {
      margin-bottom: 12px;
    }
  }

  .form-tip {
    color: #909399;
    font-size: 12px;
    margin-top: 4px;
  }

  .text-muted {
    color: #909399;
    font-size: 13px;
  }

  .rule-preview {
    .preview-content {
      background: #1e1e1e;
      border-radius: 4px;
      padding: 16px;
      color: #d4d4d4;
      font-family: 'Consolas', 'Monaco', monospace;
      font-size: 13px;
      line-height: 1.6;
      overflow-x: auto;

      pre {
        margin: 0;
        white-space: pre-wrap;
      }
    }
  }
}
</style>
