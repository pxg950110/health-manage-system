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
                <el-alert
                  type="info"
                  :closable="false"
                  style="margin-bottom: 12px;"
                >
                  <template #title>
                    <span style="font-size: 12px;">
                      ICD代码从数据字典 <el-tag size="small" type="primary">icd10</el-tag> 获取，
                      前缀示例：J44 (COPD)、E11 (2型糖尿病)、I63 (脑梗死)
                    </span>
                  </template>
                </el-alert>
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
                          @input="range.prefix = range.prefix?.toUpperCase()"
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
                          :loading="icdLoading"
                        >
                          <el-option
                            v-for="item in getIcdSuggestions(range.prefix)"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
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
import { ref, watch, computed, onMounted } from 'vue'
import { Plus, Delete, QuestionFilled } from '@element-plus/icons-vue'
import type { CdrDataBinding } from '@/api/chronic-disease/types'
import { entryApi, type DictionaryEntry } from '@/api/config-center/dictionary'

const props = defineProps<{
  modelValue: CdrDataBinding[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: CdrDataBinding[]]
}>()

// 绑定列表
const bindings = ref<CdrDataBinding[]>(props.modelValue || [])
const activeCollapse = ref<number[]>([])

// ICD 字典条目缓存
const icdEntries = ref<DictionaryEntry[]>([])
const icdLoading = ref(false)
const icdEntriesByPrefix = ref<Map<string, DictionaryEntry[]>>(new Map())

// 监听外部变化
watch(() => props.modelValue, (val) => {
  bindings.value = val || []
}, { deep: true })

// 监听内部变化并同步
watch(bindings, (val) => {
  emit('update:modelValue', val)
}, { deep: true })

// 加载 ICD-10 字典条目
const loadIcdEntries = async () => {
  if (icdEntries.value.length > 0) return // 已加载

  icdLoading.value = true
  try {
    // 尝试从字典 API 获取 ICD-10 条目
    const entries = await entryApi.getAll('icd10')
    icdEntries.value = entries

    // 构建前缀索引
    entries.forEach(entry => {
      const code = entry.code
      if (code) {
        // 提取前缀（如 J44, E11, I10 等）
        const prefixMatch = code.match(/^([A-Z]\d{1,2})/)
        if (prefixMatch) {
          const prefix = prefixMatch[1]
          if (!icdEntriesByPrefix.value.has(prefix)) {
            icdEntriesByPrefix.value.set(prefix, [])
          }
          icdEntriesByPrefix.value.get(prefix)!.push(entry)
        }
      }
    })
  } catch (error) {
    console.warn('Failed to load ICD-10 dictionary, using fallback:', error)
    // 使用备用数据
    icdEntriesByPrefix.value = new Map([
      ['J44', [{ code: 'J44.0', name: 'J44.0 - 慢性阻塞性肺病伴急性下呼吸道感染' }, { code: 'J44.1', name: 'J44.1 - 慢性阻塞性肺病伴急性加重' }, { code: 'J44.8', name: 'J44.8 - 其他特指的慢性阻塞性肺病' }, { code: 'J44.9', name: 'J44.9 - 慢性阻塞性肺病，未特指' }] as DictionaryEntry[]],
      ['E11', [{ code: 'E11.0', name: 'E11.0 - 2型糖尿病伴昏迷' }, { code: 'E11.1', name: 'E11.1 - 2型糖尿病伴酮症酸中毒' }, { code: 'E11.9', name: 'E11.9 - 2型糖尿病，未特指' }] as DictionaryEntry[]],
      ['E10', [{ code: 'E10.0', name: 'E10.0 - 1型糖尿病伴昏迷' }, { code: 'E10.1', name: 'E10.1 - 1型糖尿病伴酮症酸中毒' }, { code: 'E10.9', name: 'E10.9 - 1型糖尿病，未特指' }] as DictionaryEntry[]],
      ['I10', [{ code: 'I10', name: 'I10 - 原发性高血压' }, { code: 'I10.1', name: 'I10.1 - 良性高血压' }] as DictionaryEntry[]],
      ['I11', [{ code: 'I11.0', name: 'I11.0 - 高血压性心脏病伴心力衰竭' }, { code: 'I11.9', name: 'I11.9 - 高血压性心脏病，未特指' }] as DictionaryEntry[]],
      ['I63', [{ code: 'I63.0', name: 'I63.0 - 脑血栓形成' }, { code: 'I63.1', name: 'I63.1 - 脑栓塞' }, { code: 'I63.9', name: 'I63.9 - 脑梗死，未特指' }] as DictionaryEntry[]],
    ])
  } finally {
    icdLoading.value = false
  }
}

// 组件挂载时加载字典
onMounted(() => {
  loadIcdEntries()
})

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

// 获取ICD代码建议（从字典获取）
const getIcdSuggestions = (prefix: string) => {
  if (!prefix) return []
  const upperPrefix = prefix.toUpperCase()
  const entries = icdEntriesByPrefix.value.get(upperPrefix) || []
  // 返回格式：code - name
  return entries.map(e => ({
    value: e.code,
    label: `${e.code} - ${e.name}`
  }))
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
