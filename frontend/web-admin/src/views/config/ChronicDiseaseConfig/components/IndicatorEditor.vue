<template>
  <div class="indicator-editor">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>指标定义</span>
          <el-button type="primary" size="small" @click="addIndicator">
            <el-icon><Plus /></el-icon>
            添加指标
          </el-button>
        </div>
      </template>

      <el-alert
        v-if="!indicators.length"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 16px;"
      >
        <template #title>
          定义需要监测的临床指标，支持从检验数据、检查数据或计算值获取
        </template>
      </el-alert>

      <el-table
        :data="indicators"
        border
        stripe
        style="width: 100%"
        v-if="indicators.length"
      >
        <el-table-column type="expand">
          <template #default="{ row, $index }">
            <div class="indicator-detail">
              <el-divider content-position="left">参考范围</el-divider>
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="最小值">
                    <el-input-number
                      v-model="row.referenceRange.min"
                      :precision="2"
                      placeholder="无限制"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="最大值">
                    <el-input-number
                      v-model="row.referenceRange.max"
                      :precision="2"
                      placeholder="无限制"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="范围类型">
                    <el-select v-model="row.referenceRange.type" style="width: 100%">
                      <el-option label="正常范围" value="normal" />
                      <el-option label="危急值" value="critical" />
                      <el-option label="目标值" value="target" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-divider content-position="left">告警阈值</el-divider>
              <div class="thresholds-list">
                <div
                  v-for="(threshold, tIndex) in row.thresholds"
                  :key="tIndex"
                  class="threshold-item"
                >
                  <el-row :gutter="12" align="middle">
                    <el-col :span="4">
                      <el-select v-model="threshold.level" style="width: 100%">
                        <el-option label="警告" value="warning" />
                        <el-option label="危急" value="critical" />
                      </el-select>
                    </el-col>
                    <el-col :span="4">
                      <el-select v-model="threshold.operator" style="width: 100%">
                        <el-option label="大于" value=">" />
                        <el-option label="大于等于" value=">=" />
                        <el-option label="小于" value="<" />
                        <el-option label="小于等于" value="<=" />
                      </el-select>
                    </el-col>
                    <el-col :span="6">
                      <el-input-number
                        v-model="threshold.value"
                        :precision="2"
                        placeholder="阈值"
                        style="width: 100%"
                      />
                    </el-col>
                    <el-col :span="8">
                      <el-input v-model="threshold.message" placeholder="告警消息" />
                    </el-col>
                    <el-col :span="2">
                      <el-button
                        type="danger"
                        link
                        @click="removeThreshold(row, tIndex)"
                      >
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </el-col>
                  </el-row>
                </div>
                <el-button type="primary" link @click="addThreshold(row)">
                  <el-icon><Plus /></el-icon>
                  添加阈值
                </el-button>
              </div>

              <el-divider content-position="left">显示配置</el-divider>
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="小数位数">
                    <el-input-number
                      v-model="row.display.decimalPlaces"
                      :min="0"
                      :max="4"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="显示趋势">
                    <el-switch v-model="row.display.showTrend" />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="图表类型">
                    <el-select v-model="row.display.chartType" style="width: 100%">
                      <el-option label="折线图" value="line" />
                      <el-option label="柱状图" value="bar" />
                      <el-option label="仪表盘" value="gauge" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="指标名称" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.name" placeholder="名称" />
          </template>
        </el-table-column>

        <el-table-column prop="code" label="指标代码" min-width="100">
          <template #default="{ row }">
            <el-input v-model="row.code" placeholder="代码" />
          </template>
        </el-table-column>

        <el-table-column prop="dataSource" label="数据来源" width="120">
          <template #default="{ row }">
            <el-select v-model="row.dataSource" style="width: 100%">
              <el-option label="检验" value="lab" />
              <el-option label="检查" value="exam" />
              <el-option label="计算" value="calculated" />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column prop="labItemCode" label="检验项目" width="140">
          <template #default="{ row }">
            <el-select
              v-if="row.dataSource === 'lab'"
              v-model="row.labItemCode"
              filterable
              allow-create
              placeholder="选择或输入"
              style="width: 100%"
            >
              <el-option label="空腹血糖 (FPG)" value="FPG" />
              <el-option label="糖化血红蛋白 (HBA1C)" value="HBA1C" />
              <el-option label="FEV1" value="FEV1" />
              <el-option label="FVC" value="FVC" />
              <el-option label="FEV1/FVC" value="FEV1_FVC" />
              <el-option label="血肌酐 (Scr)" value="Scr" />
              <el-option label="eGFR" value="eGFR" />
              <el-option label="总胆固醇 (TC)" value="TC" />
              <el-option label="低密度脂蛋白 (LDL-C)" value="LDL-C" />
              <el-option label="高密度脂蛋白 (HDL-C)" value="HDL-C" />
              <el-option label="甘油三酯 (TG)" value="TG" />
            </el-select>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column prop="unit" label="单位" width="80">
          <template #default="{ row }">
            <el-input v-model="row.unit" placeholder="单位" />
          </template>
        </el-table-column>

        <el-table-column label="操作" width="80" align="center">
          <template #default="{ $index }">
            <el-button type="danger" link @click="removeIndicator($index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 快速添加常用指标 -->
      <el-divider content-position="left">快速添加常用指标</el-divider>
      <div class="quick-add">
        <el-button
          v-for="preset in presetIndicators"
          :key="preset.code"
          size="small"
          @click="addPresetIndicator(preset)"
        >
          {{ preset.name }}
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { Plus, Delete } from '@element-plus/icons-vue'
import type { IndicatorDefinitionV2 } from '@/api/chronic-disease/types'

const props = defineProps<{
  modelValue: IndicatorDefinitionV2[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: IndicatorDefinitionV2[]]
}>()

// 指标列表
const indicators = ref<IndicatorDefinitionV2[]>(props.modelValue || [])

// 监听外部变化
watch(() => props.modelValue, (val) => {
  indicators.value = val || []
}, { deep: true })

// 监听内部变化并同步
watch(indicators, (val) => {
  emit('update:modelValue', val)
}, { deep: true })

// 预设指标
const presetIndicators = [
  { name: '空腹血糖', code: 'FPG', dataSource: 'lab', labItemCode: 'FPG', unit: 'mmol/L' },
  { name: '糖化血红蛋白', code: 'HBA1C', dataSource: 'lab', labItemCode: 'HBA1C', unit: '%' },
  { name: 'FEV1', code: 'FEV1', dataSource: 'lab', labItemCode: 'FEV1', unit: 'L' },
  { name: 'FVC', code: 'FVC', dataSource: 'lab', labItemCode: 'FVC', unit: 'L' },
  { name: '血肌酐', code: 'Scr', dataSource: 'lab', labItemCode: 'Scr', unit: 'μmol/L' },
  { name: 'eGFR', code: 'eGFR', dataSource: 'calculated', unit: 'ml/min/1.73m²' },
  { name: '总胆固醇', code: 'TC', dataSource: 'lab', labItemCode: 'TC', unit: 'mmol/L' },
  { name: 'LDL-C', code: 'LDL-C', dataSource: 'lab', labItemCode: 'LDL-C', unit: 'mmol/L' },
  { name: '血压(收缩压)', code: 'SBP', dataSource: 'exam', unit: 'mmHg' },
  { name: '血压(舒张压)', code: 'DBP', dataSource: 'exam', unit: 'mmHg' },
  { name: 'BMI', code: 'BMI', dataSource: 'calculated', unit: 'kg/m²' }
]

// 创建默认指标
const createDefaultIndicator = (): IndicatorDefinitionV2 => ({
  id: `IND_${Date.now()}`,
  name: '',
  code: '',
  dataSource: 'lab',
  labItemCode: '',
  unit: '',
  referenceRange: {
    min: undefined,
    max: undefined,
    type: 'normal'
  },
  thresholds: [],
  display: {
    decimalPlaces: 1,
    showTrend: true,
    chartType: 'line'
  }
})

// 添加指标
const addIndicator = () => {
  indicators.value.push(createDefaultIndicator())
}

// 删除指标
const removeIndicator = (index: number) => {
  indicators.value.splice(index, 1)
}

// 添加预设指标
const addPresetIndicator = (preset: any) => {
  // 检查是否已存在
  if (indicators.value.some(i => i.code === preset.code)) {
    return
  }

  const indicator: IndicatorDefinitionV2 = {
    ...createDefaultIndicator(),
    ...preset,
    id: `IND_${Date.now()}_${preset.code}`
  }
  indicators.value.push(indicator)
}

// 添加阈值
const addThreshold = (indicator: IndicatorDefinitionV2) => {
  if (!indicator.thresholds) {
    indicator.thresholds = []
  }
  indicator.thresholds.push({
    level: 'warning',
    operator: '>',
    value: 0,
    message: ''
  })
}

// 删除阈值
const removeThreshold = (indicator: IndicatorDefinitionV2, index: number) => {
  indicator.thresholds?.splice(index, 1)
}
</script>

<style scoped lang="scss">
.indicator-editor {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .indicator-detail {
    padding: 16px 24px;
    background: #fafafa;
  }

  .thresholds-list {
    .threshold-item {
      margin-bottom: 12px;
    }
  }

  .quick-add {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .text-muted {
    color: #909399;
  }

  :deep(.el-table__expanded-cell) {
    padding: 0 !important;
  }
}
</style>
