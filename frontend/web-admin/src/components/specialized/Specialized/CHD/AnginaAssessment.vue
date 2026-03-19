<template>
  <div class="angina-assessment">
    <div class="assessment-header">
      <h3>{{ title }}</h3>
      <el-button type="primary" size="small" @click="handleAddAttack">
        <el-icon><Plus /></el-icon>
        记录发作
      </el-button>
    </div>

    <!-- CCSS分级概览 -->
    <el-alert
      :type="ccssStatus.type"
      :title="ccssStatus.message"
      :closable="false"
      show-icon
      class="status-alert"
    />

    <!-- CCSS分级显示 -->
    <div class="ccss-display">
      <h4>CCSS分级评估</h4>
      <div class="ccss-cards">
        <el-card
          v-for="grade in ccssGrades"
          :key="grade.level"
          :class="['ccss-card', { active: currentGrade === grade.level }]"
          shadow="hover"
        >
          <div class="ccss-level">CCSS {{ grade.level }}级</div>
          <div class="ccss-title">{{ grade.title }}</div>
          <div class="ccss-desc">{{ grade.description }}</div>
        </el-card>
      </div>
    </div>

    <!-- 近期心绞痛发作记录 -->
    <div class="attack-records">
      <h4>近期心绞痛发作记录</h4>
      <el-table :data="attackRecords" stripe style="width: 100%" size="small">
        <el-table-column prop="date" label="日期" width="110" />
        <el-table-column prop="time" label="时间" width="90" />
        <el-table-column prop="trigger" label="诱因" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getTriggerType(row.trigger)">
              {{ row.trigger }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-rate
              v-model="row.severity"
              disabled
              show-score
              text-color="#ff9900"
              score-template="{value}分"
            />
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="持续时间" width="100" />
        <el-table-column prop="nitroglycerinUsed" label="硝酸甘油" width="100">
          <template #default="{ row }">
            <el-tag :type="row.nitroglycerinUsed ? 'warning' : 'success'" size="small">
              {{ row.nitroglycerinUsed ? '已使用' : '未使用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="relief" label="缓解情况" width="100" />
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
      </el-table>
    </div>

    <!-- 硝酸甘油使用统计 -->
    <div class="nitroglycerin-stats">
      <h4>硝酸甘油使用统计（近30天）</h4>
      <div class="stats-grid">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon">💊</div>
          <div class="stat-value">{{ nitroglycerinStats.usageCount }}</div>
          <div class="stat-label">使用次数</div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon">📊</div>
          <div class="stat-value">{{ nitroglycerinStats.avgPerDay }}次</div>
          <div class="stat-label">日均使用</div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon">⚠️</div>
          <div class="stat-value" :class="{ 'text-danger': nitroglycerinStats.overuseRisk }">
            {{ nitroglycerinStats.overuseRisk ? '偏高' : '正常' }}
          </div>
          <div class="stat-label">过度使用风险</div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon">📈</div>
          <div class="stat-value">{{ nitroglycerinStats.trend }}</div>
          <div class="stat-label">使用趋势</div>
        </el-card>
      </div>
    </div>

    <!-- 生活质量评估 -->
    <div class="quality-of-life">
      <h4>生活质量评估</h4>
      <div ref="qolChartRef" class="chart-wrapper" style="height: 280px;"></div>
    </div>

    <!-- 发作频率趋势 -->
    <div class="attack-trend">
      <h4>心绞痛发作频率趋势</h4>
      <div ref="attackTrendChartRef" class="chart-wrapper" style="height: 250px;"></div>
    </div>

    <!-- 风险分层 -->
    <el-card class="risk-card">
      <template #header>
        <div class="card-header">
          <el-icon><Warning /></el-icon>
          <span>风险分层</span>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="当前风险等级" :span="2">
          <el-tag :type="riskLevel.type" size="large" effect="dark">
            {{ riskLevel.label }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发作频率">{{ riskData.frequency }}</el-descriptions-item>
        <el-descriptions-item label="CCSS分级">{{ riskData.ccss }}</el-descriptions-item>
        <el-descriptions-item label="硝酸甘油使用">{{ riskData.ntgUsage }}</el-descriptions-item>
        <el-descriptions-item label="运动耐量">{{ riskData.exerciseTolerance }}</el-descriptions-item>
        <el-descriptions-item label="建议" :span="2">
          {{ riskData.recommendation }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 临床指南 -->
    <el-card class="guideline-card">
      <template #header>
        <div class="card-header">
          <el-icon><Reading /></el-icon>
          <span>CCSS分级临床指南</span>
        </div>
      </template>
      <el-collapse>
        <el-collapse-item
          v-for="(guide, index) in ccssGuides"
          :key="index"
          :title="guide.title"
          :name="index"
        >
          <div class="guide-content">
            <p><strong>定义：</strong>{{ guide.definition }}</p>
            <p><strong>特征：</strong>{{ guide.features }}</p>
            <p><strong>治疗建议：</strong>{{ guide.treatment }}</p>
          </div>
        </el-collapse-item>
      </el-collapse>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { Plus, Warning, Reading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null
})

// 组件状态
const title = ref('心绞痛评估')
const qolChartRef = ref<HTMLElement>()
const attackTrendChartRef = ref<HTMLElement>()
let qolChart: echarts.ECharts | null = null
let attackTrendChart: echarts.ECharts | null = null

// CCSS分级定义
interface CCSSGrade {
  level: number
  title: string
  description: string
}

const ccssGrades: CCSSGrade[] = [
  {
    level: 1,
    title: '轻度心绞痛',
    description: '一般体力活动不引起心绞痛，但在剧烈、快速或长时间劳力时发生心绞痛'
  },
  {
    level: 2,
    title: '轻度受限',
    description: '日常体力活动稍受限，快步、饭后、寒冷、精神刺激或醒后数小时内步行或登楼'
  },
  {
    level: 3,
    title: '明显受限',
    description: '日常体力活动明显受限，以一般速度在一般条件下平地步行1-2个街区或登楼一层'
  },
  {
    level: 4,
    title: '严重受限',
    description: '任何体力活动均可诱发心绞痛，或休息时出现心绞痛'
  }
]

// 心绞痛发作记录
interface AttackRecord {
  date: string
  time: string
  trigger: string
  severity: number
  duration: string
  nitroglycerinUsed: boolean
  relief: string
  notes: string
}

const attackRecords = ref<AttackRecord[]>([
  {
    date: '2024-03-19',
    time: '09:30',
    trigger: '情绪激动',
    severity: 3,
    duration: '5分钟',
    nitroglycerinUsed: false,
    relief: '休息后缓解',
    notes: '因家庭琐事产生争执'
  },
  {
    date: '2024-03-18',
    time: '14:15',
    trigger: '剧烈活动',
    severity: 4,
    duration: '8分钟',
    nitroglycerinUsed: true,
    relief: '含服硝酸甘油后缓解',
    notes: '爬楼梯3层'
  },
  {
    date: '2024-03-15',
    time: '11:00',
    trigger: '饱餐',
    severity: 2,
    duration: '3分钟',
    nitroglycerinUsed: false,
    relief: '休息后缓解',
    notes: ''
  },
  {
    date: '2024-03-10',
    time: '16:45',
    trigger: '寒冷刺激',
    severity: 3,
    duration: '6分钟',
    nitroglycerinUsed: true,
    relief: '含服硝酸甘油后缓解',
    notes: '外出吹风'
  }
])

// 当前CCSS分级
const currentGrade = computed(() => {
  // 根据发作记录和严重程度计算
  if (attackRecords.value.length === 0) return 1

  const recentAttacks = attackRecords.value.slice(0, 5)
  const avgSeverity = recentAttacks.reduce((sum, r) => sum + r.severity, 0) / recentAttacks.length

  // 基于发作频率、严重程度和活动受限程度评估
  if (avgSeverity >= 4 || recentAttacks.some(r => r.nitroglycerinUsed && r.severity >= 4)) {
    return 4
  } else if (avgSeverity >= 3) {
    return 3
  } else if (avgSeverity >= 2) {
    return 2
  }
  return 1
})

// CCSS状态
const ccssStatus = computed(() => {
  const grade = currentGrade.value
  if (grade === 1) {
    return { type: 'success', message: '心绞痛轻度，生活不受限' }
  } else if (grade === 2) {
    return { type: 'info', message: '心绞痛轻度受限，注意避免诱因' }
  } else if (grade === 3) {
    return { type: 'warning', message: '心绞痛明显受限，建议调整治疗方案' }
  } else {
    return { type: 'error', message: '心绞痛严重受限，请及时就医' }
  }
})

// 硝酸甘油统计
const nitroglycerinStats = computed(() => {
  const usedCount = attackRecords.value.filter(r => r.nitroglycerinUsed).length
  const days = 30 // 假设统计30天
  const avgPerDay = (usedCount / days).toFixed(1)
  const overuseRisk = parseFloat(avgPerDay) > 0.5 // 日均使用超过0.5次认为风险偏高

  // 简单趋势判断
  const recent = attackRecords.value.slice(0, 2).filter(r => r.nitroglycerinUsed).length
  const earlier = attackRecords.value.slice(2, 4).filter(r => r.nitroglycerinUsed).length
  let trend = '稳定'
  if (recent > earlier) trend = '增加'
  if (recent < earlier) trend = '减少'

  return {
    usageCount: usedCount,
    avgPerDay,
    overuseRisk,
    trend
  }
})

// 风险分层
const riskLevel = computed(() => {
  const grade = currentGrade.value
  const ntgUsage = nitroglycerinStats.value.usageCount

  if (grade >= 4 || ntgUsage > 10) {
    return { type: 'danger', label: '高危' }
  } else if (grade >= 3 || ntgUsage > 5) {
    return { type: 'warning', label: '中危' }
  }
  return { type: 'success', label: '低危' }
})

const riskData = computed(() => {
  const grade = currentGrade.value
  const ntg = nitroglycerinStats.value

  return {
    frequency: `${attackRecords.value.length}次/30天`,
    ccss: `CCSS ${grade}级`,
    ntgUsage: `${ntg.usageCount}次`,
    exerciseTolerance: grade <= 2 ? '良好' : grade === 3 ? '一般' : '差',
    recommendation: grade <= 2
      ? '继续当前治疗方案，定期随访'
      : grade === 3
      ? '考虑优化药物治疗，加强生活方式干预'
      : '建议尽快就医，评估是否需要介入治疗'
  }
})

// CCSS临床指南
const ccssGuides = ref([
  {
    title: 'CCSS I级 - 轻度心绞痛',
    definition: '一般体力活动不引起心绞痛，但在剧烈、快速或长时间劳力时发生',
    features: '心绞痛发作稀少，对日常生活无明显影响',
    treatment: '生活方式干预，必要时短期使用硝酸酯类药物'
  },
  {
    title: 'CCSS II级 - 轻度受限',
    definition: '日常体力活动稍受限，包括快步、饭后、寒冷、精神刺激或醒后数小时内',
    features: '心绞痛发作较为频繁，部分活动受限',
    treatment: '药物治疗为主，β受体阻滞剂+硝酸酯类药物'
  },
  {
    title: 'CCSS III级 - 明显受限',
    definition: '日常体力活动明显受限，以一般速度在一般条件下平地步行1-2个街区或登楼一层',
    features: '心绞痛频繁发作，生活明显受限',
   治疗: '强化药物治疗，评估血运重建指征'
  },
  {
    title: 'CCSS IV级 - 严重受限',
    definition: '任何体力活动均可诱发心绞痛，或休息时出现心绞痛',
    features: '心绞痛频繁发作，生活严重受限，可能有静息型心绞痛',
    treatment: '紧急评估，积极抗缺血治疗，尽快血运重建'
  }
])

// 获取诱因标签类型
function getTriggerType(trigger: string): string {
  const map: Record<string, string> = {
    '剧烈活动': 'danger',
    '情绪激动': 'warning',
    '饱餐': 'info',
    '寒冷刺激': 'info',
    '休息': 'warning',
    '其他': ''
  }
  return map[trigger] || ''
}

// 添加发作记录
function handleAddAttack() {
  console.log('[AnginaAssessment] 添加心绞痛发作记录')
  ElMessage.info('打开发作记录表单（待实现）')
  // TODO: 打开表单对话框
}

// 初始化生活质量图表
function initQolChart() {
  if (!qolChartRef.value) return

  qolChart = echarts.init(qolChartRef.value)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis'
    },
    radar: {
      indicator: [
        { name: '体力活动', max: 100 },
        { name: '情绪状态', max: 100 },
        { name: '睡眠质量', max: 100 },
        { name: '社交能力', max: 100 },
        { name: '工作效率', max: 100 },
        { name: '生活满意度', max: 100 }
      ]
    },
    series: [
      {
        name: '生活质量评分',
        type: 'radar',
        data: [
          {
            value: [75, 80, 70, 85, 75, 78],
            name: '当前状态'
          },
          {
            value: [90, 90, 85, 95, 90, 88],
            name: '目标状态'
          }
        ]
      }
    ]
  }

  qolChart.setOption(option)
}

// 初始化发作趋势图表
function initAttackTrendChart() {
  if (!attackTrendChartRef.value) return

  attackTrendChart = echarts.init(attackTrendChartRef.value)

  // 模拟30天数据
  const dates = Array.from({ length: 30 }, (_, i) => {
    const date = new Date()
    date.setDate(date.getDate() - (29 - i))
    return `${date.getMonth() + 1}/${date.getDate()}`
  })

  const severityData = dates.map(() => Math.floor(Math.random() * 5) + 1)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: {
      type: 'value',
      name: '严重程度',
      min: 0,
      max: 5
    },
    series: [
      {
        name: '发作严重程度',
        type: 'line',
        data: severityData,
        smooth: true,
        markPoint: {
          data: [
            { type: 'max', name: '最大值' },
            { type: 'min', name: '最小值' }
          ]
        }
      }
    ]
  }

  attackTrendChart.setOption(option)
}

// 窗口大小变化时调整图表
function handleResize() {
  qolChart?.resize()
  attackTrendChart?.resize()
}

// 监听props变化
watch(() => props.diseaseCode, (newCode) => {
  if (newCode && newCode !== 'CHD') {
    console.warn('[AnginaAssessment] 非冠心病疾病，组件可能不适用')
  }
}, { immediate: true })

onMounted(() => {
  // 初始化图表
  setTimeout(() => {
    initQolChart()
    initAttackTrendChart()
  }, 100)

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  qolChart?.dispose()
  attackTrendChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.angina-assessment {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.assessment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.assessment-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.status-alert {
  margin-bottom: 16px;
}

.ccss-display,
.attack-records,
.nitroglycerin-stats,
.quality-of-life,
.attack-trend {
  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }
}

.ccss-display {
  .ccss-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;
  }

  .ccss-card {
    text-align: center;
    transition: all 0.3s;
    border: 2px solid transparent;

    &.active {
      border-color: #409eff;
      background: linear-gradient(135deg, #e6f7ff 0%, #f0f9ff 100%);
    }

    .ccss-level {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }

    .ccss-title {
      font-size: 13px;
      font-weight: 500;
      color: #606266;
      margin-bottom: 6px;
    }

    .ccss-desc {
      font-size: 12px;
      color: #909399;
      line-height: 1.5;
    }
  }
}

.nitroglycerin-stats {
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
  }

  .stat-card {
    text-align: center;

    .stat-icon {
      font-size: 24px;
      margin-bottom: 8px;
    }

    .stat-value {
      font-size: 24px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }

    .stat-label {
      font-size: 13px;
      color: #909399;
    }
  }
}

.text-danger {
  color: #f56c6c;
  font-weight: 600;
}

.chart-wrapper {
  width: 100%;
}

.risk-card {
  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 500;
  }

  :deep(.el-descriptions__label) {
    font-weight: 500;
  }
}

.guideline-card {
  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 500;
  }

  .guide-content {
    p {
      margin: 8px 0;
      font-size: 13px;
      color: #606266;
      line-height: 1.6;
    }
  }
}
</style>
