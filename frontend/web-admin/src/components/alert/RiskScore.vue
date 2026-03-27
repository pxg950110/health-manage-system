<template>
  <div class="risk-score">
    <div class="risk-header">
      <h3 class="risk-title">健康风险评估</h3>
      <div class="overall-risk" :class="`risk-${overallRiskLevel}`">
        <span class="risk-label">综合风险</span>
        <span class="risk-value">{{ overallRiskScore }}</span>
        <span class="risk-text">{{ overallRiskText }}</span>
      </div>
    </div>

    <div class="risk-content">
      <div ref="radarChartRef" class="radar-chart"></div>

      <div class="risk-details">
        <div
          v-for="(item, index) in riskItems"
          :key="index"
          class="risk-item"
          :class="`risk-${item.level}`"
        >
          <div class="risk-item-header">
            <span class="risk-item-name">{{ item.name }}</span>
            <span class="risk-item-score">{{ item.score }}</span>
          </div>
          <div class="risk-item-bar">
            <div class="risk-item-fill" :style="{ width: `${(item.score / 100) * 100}%` }"></div>
          </div>
          <div class="risk-item-desc">{{ item.description }}</div>
        </div>
      </div>
    </div>

    <div class="risk-suggestions">
      <h4>健康建议</h4>
      <ul>
        <li v-for="(suggestion, index) in suggestions" :key="index">
          <el-icon class="suggestion-icon"><Check /></el-icon>
          {{ suggestion }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import { Check } from '@element-plus/icons-vue'

interface RiskItem {
  name: string
  score: number
  level: 'low' | 'medium' | 'high' | 'critical'
  description: string
}

interface Props {
  patientId?: string | number
  riskData?: RiskItem[]
}

const props = withDefaults(defineProps<Props>(), {
  riskData: undefined
})

const radarChartRef = ref<HTMLElement>()
let chartInstance: echarts.ECharts | null = null

const defaultRiskItems: RiskItem[] = [
  {
    name: '血压风险',
    score: 75,
    level: 'medium',
    description: '血压略高于正常范围，需关注'
  },
  {
    name: '血糖风险',
    score: 45,
    level: 'low',
    description: '血糖控制良好'
  },
  {
    name: '心率风险',
    score: 60,
    level: 'medium',
    description: '心率偶有异常'
  },
  {
    name: '用药依从性',
    score: 30,
    level: 'low',
    description: '用药规律，依从性好'
  },
  {
    name: '体重指数',
    score: 55,
    level: 'medium',
    description: 'BMI略微偏高'
  },
  {
    name: '运动状况',
    score: 70,
    level: 'medium',
    description: '运动量不足'
  }
]

const riskItems = ref<RiskItem[]>(props.riskData || defaultRiskItems)

const overallRiskScore = computed(() => {
  const total = riskItems.value.reduce((sum, item) => sum + item.score, 0)
  return Math.round(total / riskItems.value.length)
})

const overallRiskLevel = computed(() => {
  const score = overallRiskScore.value
  if (score >= 80) return 'critical'
  if (score >= 60) return 'high'
  if (score >= 40) return 'medium'
  return 'low'
})

const overallRiskText = computed(() => {
  const level = overallRiskLevel.value
  const texts = {
    low: '低风险',
    medium: '中等风险',
    high: '高风险',
    critical: '极高风险'
  }
  return texts[level]
})

const suggestions = computed(() => {
  const result: string[] = []
  riskItems.value.forEach(item => {
    if (item.score >= 60) {
      switch (item.name) {
        case '血压风险':
          result.push('定期监测血压，低盐饮食，保持心情舒畅')
          break
        case '血糖风险':
          result.push('控制碳水化合物摄入，定期检测血糖')
          break
        case '心率风险':
          result.push('避免剧烈运动，保证充足睡眠')
          break
        case '用药依从性':
          result.push('按时服药，设置用药提醒')
          break
        case '体重指数':
          result.push('合理饮食，增加运动量')
          break
        case '运动状况':
          result.push('每周至少进行150分钟中等强度运动')
          break
      }
    }
  })
  return result.length > 0 ? result : ['继续保持健康生活方式']
})

function initChart() {
  if (!radarChartRef.value) return

  chartInstance = echarts.init(radarChartRef.value)

  const option = {
    radar: {
      indicator: riskItems.value.map(item => ({
        name: item.name,
        max: 100
      })),
      shape: 'polygon',
      splitNumber: 4,
      axisLine: {
        lineStyle: {
          color: 'rgba(64, 158, 255, 0.3)'
        }
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(64, 158, 255, 0.2)'
        }
      },
      splitArea: {
        show: true,
        areaStyle: {
          color: ['rgba(64, 158, 255, 0.05)', 'rgba(64, 158, 255, 0.1)']
        }
      }
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: riskItems.value.map(item => item.score),
            name: '健康风险评分',
            areaStyle: {
              color: 'rgba(64, 158, 255, 0.3)'
            },
            lineStyle: {
              color: '#409eff',
              width: 2
            },
            itemStyle: {
              color: '#409eff'
            }
          }
        ]
      }
    ],
    tooltip: {
      trigger: 'item',
      formatter: (params: any) => {
        const data = params.data
        let result = `<strong>${data.name}</strong><br/>`
        riskItems.value.forEach((item, index) => {
          result += `${item.name}: ${data.value[index]}<br/>`
        })
        return result
      }
    }
  }

  chartInstance.setOption(option)
}

function updateChart() {
  if (chartInstance) {
    chartInstance.setOption({
      radar: {
        indicator: riskItems.value.map(item => ({
          name: item.name,
          max: 100
        }))
      },
      series: [
        {
          data: [
            {
              value: riskItems.value.map(item => item.score)
            }
          ]
        }
      ]
    })
  }
}

watch(() => props.riskData, (newData) => {
  if (newData) {
    riskItems.value = newData
    updateChart()
  }
}, { deep: true })

onMounted(() => {
  initChart()
  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
})

onUnmounted(() => {
  chartInstance?.dispose()
})
</script>

<style scoped>
.risk-score {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e4e7ed;
}

.risk-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.risk-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.overall-risk {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
}

.overall-risk.risk-low {
  background: #f0f9ff;
  color: #67c23a;
}

.overall-risk.risk-medium {
  background: #fdf6ec;
  color: #e6a23c;
}

.overall-risk.risk-high {
  background: #fef0f0;
  color: #f56c6c;
}

.overall-risk.risk-critical {
  background: #fee;
  color: #f56c6c;
}

.risk-label {
  font-size: 12px;
  opacity: 0.8;
}

.risk-value {
  font-size: 24px;
  font-weight: 600;
}

.risk-text {
  font-size: 14px;
}

.risk-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  margin-bottom: 24px;
}

.radar-chart {
  height: 300px;
}

.risk-details {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.risk-item {
  padding: 12px;
  border-radius: 8px;
  background: #f5f7fa;
  border-left: 4px solid;
}

.risk-item.risk-low {
  border-left-color: #67c23a;
}

.risk-item.risk-medium {
  border-left-color: #e6a23c;
}

.risk-item.risk-high {
  border-left-color: #f56c6c;
}

.risk-item.risk-critical {
  border-left-color: #f56c6c;
  background: #fef0f0;
}

.risk-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.risk-item-name {
  font-weight: 500;
  color: #303133;
}

.risk-item-score {
  font-weight: 600;
  font-size: 18px;
}

.risk-item.risk-low .risk-item-score {
  color: #67c23a;
}

.risk-item.risk-medium .risk-item-score {
  color: #e6a23c;
}

.risk-item.risk-high .risk-item-score,
.risk-item.risk-critical .risk-item-score {
  color: #f56c6c;
}

.risk-item-bar {
  height: 6px;
  background: #e4e7ed;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 6px;
}

.risk-item-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s ease;
}

.risk-item.risk-low .risk-item-fill {
  background: #67c23a;
}

.risk-item.risk-medium .risk-item-fill {
  background: #e6a23c;
}

.risk-item.risk-high .risk-item-fill,
.risk-item.risk-critical .risk-item-fill {
  background: #f56c6c;
}

.risk-item-desc {
  font-size: 12px;
  color: #909399;
}

.risk-suggestions {
  padding: 16px;
  background: #f0f9ff;
  border-radius: 8px;
  border: 1px solid #d9ecff;
}

.risk-suggestions h4 {
  margin: 0 0 12px;
  font-size: 14px;
  color: #409eff;
}

.risk-suggestions ul {
  margin: 0;
  padding-left: 20px;
  list-style: none;
}

.risk-suggestions li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.suggestion-icon {
  color: #67c23a;
  flex-shrink: 0;
  margin-top: 2px;
}

@media (max-width: 768px) {
  .risk-content {
    grid-template-columns: 1fr;
  }
}
</style>
