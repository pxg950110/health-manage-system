<template>
  <div class="indicator-monitor">
    <!-- 指标选择器 -->
    <div class="selector-section">
      <span class="selector-label">选择监测指标:</span>
      <el-checkbox-group v-model="selectedIndicators" @change="handleIndicatorChange">
        <el-checkbox
          v-for="ind in diseaseConfig.coreIndicators"
          :key="ind.code"
          :label="ind.code"
        >
          {{ ind.name }} ({{ ind.unit }})
        </el-checkbox>
      </el-checkbox-group>
    </div>

    <!-- 趋势图区域 -->
    <div class="charts-area" v-if="selectedIndicators.length">
      <el-row :gutter="16">
        <el-col
          v-for="code in selectedIndicators"
          :key="code"
          :xs="24"
          :sm="24"
          :md="selectedIndicators.length === 1 ? 24 : 12"
        >
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <div class="chart-header">
                <span class="chart-title">{{ getIndicatorConfig(code)?.name }}</span>
                <el-tag size="small" type="info">
                  正常: {{ getIndicatorConfig(code)?.normalRange }} {{ getIndicatorConfig(code)?.unit }}
                </el-tag>
              </div>
            </template>
            <IndicatorTrendChart
              :indicator-name="getIndicatorConfig(code)?.name || code"
              :unit="getIndicatorConfig(code)?.unit || ''"
              :data="trendDataMap[code] || []"
              :normal-range="getIndicatorConfig(code)?.normalRange || ''"
              :target-range="getIndicatorConfig(code)?.targetRange || ''"
              :height="220"
              :show-legend="true"
            />
            <el-empty v-if="!trendDataMap[code]?.length" :image-size="60" description="暂无趋势数据" />
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 未选择提示 -->
    <el-empty v-else description="请选择需要监测的指标" />

    <!-- 异常指标汇总 -->
    <div v-if="abnormalIndicators.length" class="abnormal-section">
      <el-alert
        type="warning"
        :closable="false"
        show-icon
        title="异常指标汇总"
      >
        <div class="abnormal-tags">
          <el-tag
            v-for="(item, idx) in abnormalIndicators"
            :key="idx"
            type="danger"
            effect="dark"
            size="small"
            class="abnormal-tag"
          >
            {{ item }}
          </el-tag>
        </div>
      </el-alert>
    </div>

    <!-- 指标记录表格 -->
    <div class="record-section">
      <div class="section-title">指标记录</div>
      <el-table :data="indicatorRecords" v-loading="loading" stripe size="small">
        <el-table-column prop="measureDate" label="检测日期" width="120">
          <template #default="{ row }">
            {{ row.measureDate?.slice(0, 10) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="indicatorName" label="指标名称" width="150" />
        <el-table-column label="指标值" width="120">
          <template #default="{ row }">
            <span :class="{ 'value-abnormal': row.isAbnormal }">
              {{ row.indicatorValue }} {{ row.unit }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="referenceRange" label="参考范围" width="120" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isAbnormal ? 'danger' : 'success'" size="small">
              {{ row.isAbnormal ? '异常' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" min-width="150" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import {
  specialDiseaseApi,
  specialDiseaseIndicatorApi,
  type SpecialDiseaseRecord,
  type SpecialDiseaseIndicator,
} from '@/api/special-disease'
import type { DiseaseConfig, IndicatorConfig } from '../../composables/diseaseConfigs'
import IndicatorTrendChart from '../../components/IndicatorTrendChart.vue'

const props = defineProps<{
  diseaseCode: string
  diseaseConfig: DiseaseConfig
}>()

const loading = ref(false)
const selectedIndicators = ref<string[]>(
  props.diseaseConfig.coreIndicators.map(i => i.code)
)
const indicatorRecords = ref<SpecialDiseaseIndicator[]>([])
const abnormalIndicators = ref<string[]>([])

interface TrendItem {
  date: string
  value: number
}
const trendDataMap = reactive<Record<string, TrendItem[]>>({})

function getIndicatorConfig(code: string): IndicatorConfig | undefined {
  return props.diseaseConfig.coreIndicators.find(i => i.code === code)
}

async function loadData() {
  loading.value = true
  try {
    // 获取该病种的记录
    const res = await specialDiseaseApi.getRecords({ diseaseCode: props.diseaseCode, size: 100 })
    const data = res.data as any
    const records: SpecialDiseaseRecord[] = data?.data || data?.records || data || []

    const allIndicators: SpecialDiseaseIndicator[] = []
    const mergedTrend: Record<string, TrendItem[]> = {}
    const abnormals: string[] = []

    for (const record of records.slice(0, 20)) {
      try {
        const indRes = await specialDiseaseIndicatorApi.getIndicators(record.id)
        const indicators: SpecialDiseaseIndicator[] = (indRes.data as any)?.data || indRes.data || []

        for (const ind of indicators) {
          allIndicators.push(ind)

          // 构建趋势数据
          if (ind.measureDate && ind.indicatorValue != null) {
            const code = ind.indicatorCode
            if (!mergedTrend[code]) mergedTrend[code] = []
            mergedTrend[code].push({
              date: ind.measureDate.slice(0, 10),
              value: ind.indicatorValue,
            })
          }

          // 收集异常
          if (ind.isAbnormal) {
            abnormals.push(
              `${ind.indicatorName || ind.indicatorCode}: ${ind.indicatorValue} ${ind.unit || ''}`
            )
          }
        }
      } catch {
        // skip
      }
    }

    indicatorRecords.value = allIndicators
    abnormalIndicators.value = abnormals

    // 更新趋势数据
    for (const code of Object.keys(mergedTrend)) {
      trendDataMap[code] = mergedTrend[code].sort(
        (a, b) => new Date(a.date).getTime() - new Date(b.date).getTime()
      )
    }
  } catch (error) {
    console.error('[IndicatorMonitor] loadData failed:', error)
  } finally {
    loading.value = false
  }
}

function handleIndicatorChange() {
  // 选中指标变化时无需重新加载，图表会自动响应
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.indicator-monitor {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.selector-section {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 16px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-md);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.selector-label {
  font-weight: 500;
  white-space: nowrap;
  line-height: 32px;
  color: var(--color-text-primary);
}

.charts-area {
  .chart-card {
    border-radius: var(--radius-lg);
    margin-bottom: 16px;
    border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  }

  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .chart-title {
    font-weight: 600;
    font-size: 14px;
    color: var(--color-text-primary);
  }
}

.abnormal-section {
  .abnormal-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 8px;
  }

  .abnormal-tag {
    font-size: 12px;
  }
}

.record-section {
  .section-title {
    font-size: 15px;
    font-weight: 600;
    margin-bottom: 12px;
    color: var(--color-text-primary);
  }
}

.value-abnormal {
  color: var(--color-danger);
  font-weight: 600;
}
</style>
