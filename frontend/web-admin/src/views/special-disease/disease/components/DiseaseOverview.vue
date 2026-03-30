<template>
  <div class="disease-overview">
    <!-- 统计卡片 -->
    <div class="overview-stats">
      <div class="stat-card" v-for="stat in statsCards" :key="stat.key">
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <el-icon :size="24"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-body">
          <el-statistic :value="stat.value" />
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </div>
    </div>

    <!-- 核心指标趋势图 -->
    <div class="section-title">核心指标趋势</div>
    <div class="indicator-charts-grid">
      <el-card
        v-for="indicator in diseaseConfig.coreIndicators"
        :key="indicator.code"
        shadow="hover"
        class="chart-card"
      >
        <template #header>
          <div class="chart-header">
            <span class="chart-title">{{ indicator.name }}</span>
            <el-tag size="small" type="info">
              正常范围: {{ indicator.normalRange }} {{ indicator.unit }}
            </el-tag>
          </div>
        </template>
        <IndicatorTrendChart
          :indicator-name="indicator.name"
          :unit="indicator.unit"
          :data="trendDataMap[indicator.code] || []"
          :normal-range="indicator.normalRange"
          :target-range="indicator.targetRange"
          :height="180"
          :show-legend="true"
        />
        <el-empty v-if="!trendDataMap[indicator.code]?.length" :image-size="60" description="暂无数据" />
      </el-card>
    </div>

    <!-- 近期预警摘要 -->
    <div class="section-title">近期预警摘要</div>
    <el-card shadow="never" class="alert-card">
      <template v-if="abnormalList.length">
        <div class="alert-list">
          <el-alert
            v-for="(item, idx) in abnormalList"
            :key="idx"
            :title="`${item.patientName} - ${item.indicatorName}: ${item.value} ${item.unit} (正常范围: ${item.normalRange})`"
            :type="item.level === 'very_high' ? 'error' : 'warning'"
            :closable="false"
            show-icon
            class="alert-item"
          />
        </div>
      </template>
      <el-empty v-else :image-size="60" description="暂无异常指标" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { User, DataAnalysis, Warning, Calendar } from '@element-plus/icons-vue'
import {
  specialDiseaseApi,
  specialDiseaseIndicatorApi,
  type SpecialDiseaseRecord,
  type SpecialDiseaseIndicator,
} from '@/api/special-disease'
import { getDiseaseConfig, type DiseaseConfig } from '../../composables/diseaseConfigs'
import IndicatorTrendChart from '../../components/IndicatorTrendChart.vue'

const props = defineProps<{
  diseaseCode: string
  diseaseConfig: DiseaseConfig
}>()

interface TrendItem {
  date: string
  value: number
}

const loading = ref(false)
const records = ref<SpecialDiseaseRecord[]>([])
const trendDataMap = reactive<Record<string, TrendItem[]>>({})
const abnormalList = ref<{
  patientName: string
  indicatorName: string
  value: number | string
  unit: string
  normalRange: string
  level: string
}[]>([])

// 统计数据
const statsCards = computed(() => {
  const total = records.value.length
  const active = records.value.filter(r => r.status === 'active').length
  const highRisk = records.value.filter(r => r.riskLevel === 'high' || r.riskLevel === 'very_high').length
  const now = new Date()
  const pendingFollowUp = records.value.filter(r => {
    if (!r.nextFollowUp) return false
    const d = new Date(r.nextFollowUp)
    return d <= new Date(now.getTime() + 7 * 24 * 3600 * 1000)
  }).length

  return [
    { key: 'total', label: '管理患者', value: total, icon: User, gradient: 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)' },
    { key: 'active', label: '活跃管理', value: active, icon: DataAnalysis, gradient: 'linear-gradient(135deg, #22C55E 0%, #16A34A 100%)' },
    { key: 'highRisk', label: '高危', value: highRisk, icon: Warning, gradient: 'linear-gradient(135deg, #EF4444 0%, #DC2626 100%)' },
    { key: 'pending', label: '待随访', value: pendingFollowUp, icon: Calendar, gradient: 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)' },
  ]
})

// 加载数据
async function loadData() {
  loading.value = true
  try {
    // 获取该病种所有记录
    const res = await specialDiseaseApi.getRecords({ diseaseCode: props.diseaseCode, size: 1000 })
    const data = res.data as any
    records.value = data?.data || data?.records || data || []

    // 加载前几条记录的指标趋势数据
    const sampleRecords = records.value.slice(0, 5)
    const allAbnormals: typeof abnormalList.value = []

    for (const record of sampleRecords) {
      try {
        const indicatorRes = await specialDiseaseIndicatorApi.getIndicators(record.id)
        const indicators: SpecialDiseaseIndicator[] = (indicatorRes.data as any)?.data || indicatorRes.data || []

        // 按指标分类趋势数据
        const indicatorMap = new Map<string, TrendItem[]>()
        for (const ind of indicators) {
          if (!ind.measureDate || ind.indicatorValue == null) continue
          const arr = indicatorMap.get(ind.indicatorCode) || []
          arr.push({ date: ind.measureDate.slice(0, 10), value: ind.indicatorValue })
          indicatorMap.set(ind.indicatorCode, arr)
        }

        // 合并到全局 trendDataMap
        for (const [code, arr] of indicatorMap) {
          if (!trendDataMap[code]) {
            trendDataMap[code] = []
          }
          trendDataMap[code].push(...arr)
        }

        // 收集异常指标
        for (const ind of indicators) {
          if (ind.isAbnormal) {
            const cfg = props.diseaseConfig.coreIndicators.find(c => c.code === ind.indicatorCode)
            allAbnormals.push({
              patientName: record.patientName || `患者${record.patientId}`,
              indicatorName: ind.indicatorName || cfg?.name || ind.indicatorCode,
              value: ind.indicatorValue ?? '-',
              unit: ind.unit || cfg?.unit || '',
              normalRange: cfg?.normalRange || ind.referenceRange || '',
              level: 'high',
            })
          }
        }
      } catch {
        // 单个记录加载失败不阻塞
      }
    }

    abnormalList.value = allAbnormals

    // 为没有API数据的指标生成空数组
    for (const ind of props.diseaseConfig.coreIndicators) {
      if (!trendDataMap[ind.code]) {
        trendDataMap[ind.code] = []
      }
    }
  } catch (error) {
    console.error('[DiseaseOverview] loadData failed:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.disease-overview {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.overview-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  box-shadow: var(--shadow-sm);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.stat-body {
  :deep(.el-statistic__content) {
    font-size: 24px;
    font-weight: 700;
  }
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-top: 4px;
}

.indicator-charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.chart-card {
  border-radius: var(--radius-lg);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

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

.alert-card {
  border-radius: var(--radius-lg);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

@media (max-width: 1200px) {
  .overview-stats {
    grid-template-columns: repeat(2, 1fr);
  }
  .indicator-charts-grid {
    grid-template-columns: 1fr;
  }
}
</style>
