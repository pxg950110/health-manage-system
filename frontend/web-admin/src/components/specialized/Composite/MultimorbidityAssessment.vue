<template>
  <div class="multimorbidity-assessment">
    <div class="assessment-header">
      <h3>{{ title }}</h3>
      <div class="header-actions">
        <el-button type="primary" size="small" @click="handleGenerateCarePlan">
          <el-icon><Document /></el-icon>
          生成照护计划
        </el-button>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 综合健康风险评分 -->
    <el-card class="risk-score-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><DataAnalysis /></el-icon>
            综合健康风险评分
          </span>
          <el-tag :type="getOverallRiskLevel(overallRiskScore).type" size="large">
            {{ getOverallRiskLevel(overallRiskScore).label }}
          </el-tag>
        </div>
      </template>
      <div class="risk-score-content">
        <div class="score-ring-container" ref="riskChartRef"></div>
        <div class="score-details">
          <div class="score-item" v-for="item in riskScoreDetails" :key="item.key">
            <div class="score-label">
              <el-icon :style="{ color: item.color }">
                <component :is="item.icon" />
              </el-icon>
              {{ item.label }}
            </div>
            <div class="score-bar">
              <el-progress
                :percentage="item.score"
                :color="item.color"
                :stroke-width="10"
                :show-text="false"
              />
            </div>
            <div class="score-value" :style="{ color: item.color }">
              {{ item.score }}分
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 多种疾病综合评估 -->
    <el-card class="diseases-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><TrendCharts /></el-icon>
            疾病控制状态
          </span>
          <span class="disease-count">共 {{ patientDiseases.length }} 种慢性病</span>
        </div>
      </template>
      <div class="diseases-grid">
        <div
          class="disease-item"
          v-for="disease in patientDiseases"
          :key="disease.code"
          :class="disease.controlStatus"
        >
          <div class="disease-header">
            <el-icon class="disease-icon" :style="{ color: disease.iconColor }">
              <component :is="disease.icon" />
            </el-icon>
            <span class="disease-name">{{ disease.name }}</span>
            <el-tag :type="getControlStatusType(disease.controlStatus)" size="small">
              {{ getControlStatusLabel(disease.controlStatus) }}
            </el-tag>
          </div>
          <div class="disease-metrics">
            <div class="metric" v-for="metric in disease.metrics" :key="metric.code">
              <span class="metric-name">{{ metric.name }}</span>
              <span class="metric-value" :class="{ abnormal: metric.isAbnormal }">
                {{ metric.value }}{{ metric.unit }}
              </span>
              <span class="metric-target">目标: {{ metric.target }}{{ metric.unit }}</span>
            </div>
          </div>
          <div class="disease-progress">
            <el-progress
              :percentage="disease.controlPercentage"
              :color="getControlColor(disease.controlPercentage)"
              :stroke-width="8"
            />
          </div>
        </div>
      </div>
    </el-card>

    <!-- 疾病交互影响分析 -->
    <el-card class="interaction-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Connection /></el-icon>
            疾病交互影响分析
          </span>
        </div>
      </template>

      <!-- 交互影响矩阵 -->
      <div class="interaction-matrix" ref="matrixChartRef"></div>

      <!-- 交互影响详情 -->
      <div class="interaction-details">
        <div class="interaction-item" v-for="interaction in diseaseInteractions" :key="interaction.id">
          <div class="interaction-header">
            <div class="diseases-involved">
              <el-tag size="small" effect="plain">{{ interaction.disease1 }}</el-tag>
              <el-icon class="interaction-arrow"><Right /></el-icon>
              <el-tag size="small" effect="plain">{{ interaction.disease2 }}</el-tag>
            </div>
            <el-tag :type="getInteractionLevelType(interaction.level)" size="small">
              {{ getInteractionLevelLabel(interaction.level) }}影响
            </el-tag>
          </div>
          <div class="interaction-content">
            <p class="interaction-desc">{{ interaction.description }}</p>
            <div class="interaction-risks" v-if="interaction.risks.length > 0">
              <span class="risk-label">潜在风险:</span>
              <el-tag
                v-for="risk in interaction.risks"
                :key="risk"
                type="danger"
                size="small"
                effect="plain"
                class="risk-tag"
              >
                {{ risk }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 整合型照护计划 -->
    <el-card class="care-plan-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Calendar /></el-icon>
            整合型照护计划
          </span>
          <el-button type="primary" link size="small" @click="handleEditCarePlan">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
        </div>
      </template>

      <!-- 治疗建议 -->
      <div class="care-section">
        <h4 class="section-title">
          <el-icon><FirstAidKit /></el-icon>
          综合治疗建议
        </h4>
        <div class="treatment-list">
          <div
            class="treatment-item"
            v-for="(treatment, index) in carePlan.treatments"
            :key="index"
            :class="'priority-' + treatment.priority"
          >
            <div class="treatment-priority">
              <el-icon v-if="treatment.priority === 'high'" color="#f56c6c"><WarningFilled /></el-icon>
              <el-icon v-else-if="treatment.priority === 'medium'" color="#e6a23c"><Warning /></el-icon>
              <el-icon v-else color="#409eff"><InfoFilled /></el-icon>
            </div>
            <div class="treatment-content">
              <div class="treatment-title">{{ treatment.title }}</div>
              <div class="treatment-desc">{{ treatment.description }}</div>
              <div class="treatment-related" v-if="treatment.relatedDiseases">
                <span class="related-label">相关疾病:</span>
                <el-tag
                  v-for="disease in treatment.relatedDiseases"
                  :key="disease"
                  size="small"
                  effect="plain"
                >
                  {{ disease }}
                </el-tag>
              </div>
            </div>
            <div class="treatment-status">
              <el-tag :type="treatment.completed ? 'success' : 'info'" size="small">
                {{ treatment.completed ? '已完成' : '待执行' }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>

      <!-- 随访计划 -->
      <div class="care-section">
        <h4 class="section-title">
          <el-icon><Clock /></el-icon>
          随访计划安排
        </h4>
        <el-table :data="carePlan.followUpSchedule" stripe size="small">
          <el-table-column prop="date" label="日期" width="120" />
          <el-table-column prop="type" label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getFollowUpTypeTag(row.type)" size="small">
                {{ row.type }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="department" label="科室" width="120" />
          <el-table-column prop="content" label="内容" show-overflow-tooltip />
          <el-table-column prop="relatedDisease" label="相关疾病" width="100" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 'completed' ? 'success' : 'warning'" size="small">
                {{ row.status === 'completed' ? '已完成' : '待执行' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 健康风险组合提示 -->
    <el-alert
      v-for="alert in riskAlerts"
      :key="alert.id"
      :title="alert.title"
      :type="alert.type"
      :description="alert.description"
      show-icon
      :closable="false"
      class="risk-alert"
    />

    <!-- 照护计划生成对话框 -->
    <el-dialog
      v-model="showCarePlanDialog"
      title="生成整合型照护计划"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :model="carePlanForm" label-width="100px">
        <el-form-item label="计划周期">
          <el-date-picker
            v-model="carePlanForm.period"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="重点关注">
          <el-checkbox-group v-model="carePlanForm.focusAreas">
            <el-checkbox label="血压控制" value="blood_pressure" />
            <el-checkbox label="血糖控制" value="blood_glucose" />
            <el-checkbox label="心血管保护" value="cardiovascular" />
            <el-checkbox label="呼吸功能" value="respiratory" />
            <el-checkbox label="康复训练" value="rehabilitation" />
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="随访频率">
          <el-select v-model="carePlanForm.followUpFrequency" style="width: 100%">
            <el-option label="每周一次" value="weekly" />
            <el-option label="每两周一次" value="biweekly" />
            <el-option label="每月一次" value="monthly" />
            <el-option label="每季度一次" value="quarterly" />
          </el-select>
        </el-form-item>
        <el-form-item label="特殊需求">
          <el-input
            v-model="carePlanForm.specialNeeds"
            type="textarea"
            :rows="3"
            placeholder="请输入患者的特殊需求或注意事项"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCarePlanDialog = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmCarePlan" :loading="generatingPlan">
          生成计划
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import {
  Document,
  Refresh,
  DataAnalysis,
  TrendCharts,
  Connection,
  Calendar,
  Edit,
  FirstAidKit,
  Clock,
  Warning,
  WarningFilled,
  InfoFilled,
  Right,
  Odometer,
  Aim,
  Monitor,
  Cpu,
  Sunny
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
  recordId?: number
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null,
  recordId: 0
})

// 组件状态
const title = ref('多病共存评估')
const showCarePlanDialog = ref(false)
const generatingPlan = ref(false)
const riskChartRef = ref<HTMLElement>()
const matrixChartRef = ref<HTMLElement>()
let riskChart: ECharts | null = null
let matrixChart: ECharts | null = null

// 综合风险评分
const overallRiskScore = ref(72)

// 风险评分详情
const riskScoreDetails = ref([
  { key: 'cardiovascular', label: '心血管风险', score: 25, maxScore: 30, color: '#f56c6c', icon: TrendCharts },
  { key: 'metabolic', label: '代谢风险', score: 18, maxScore: 25, color: '#e6a23c', icon: Odometer },
  { key: 'neurological', label: '神经风险', score: 15, maxScore: 20, color: '#409eff', icon: Cpu },
  { key: 'respiratory', label: '呼吸风险', score: 14, maxScore: 25, color: '#67c23a', icon: Sunny }
])

// 患者疾病列表
interface DiseaseMetric {
  code: string
  name: string
  value: string
  unit: string
  target: string
  isAbnormal: boolean
}

interface PatientDisease {
  code: string
  name: string
  icon: any
  iconColor: string
  controlStatus: 'well' | 'moderate' | 'poor'
  metrics: DiseaseMetric[]
  controlPercentage: number
}

const patientDiseases = ref<PatientDisease[]>([
  {
    code: 'HYPERTENSION',
    name: '高血压',
    icon: TrendCharts,
    iconColor: '#f56c6c',
    controlStatus: 'moderate',
    metrics: [
      { code: 'sbp', name: '收缩压', value: '138', unit: 'mmHg', target: '<130', isAbnormal: true },
      { code: 'dbp', name: '舒张压', value: '85', unit: 'mmHg', target: '<80', isAbnormal: true }
    ],
    controlPercentage: 68
  },
  {
    code: 'DIABETES',
    name: '糖尿病',
    icon: Odometer,
    iconColor: '#e6a23c',
    controlStatus: 'well',
    metrics: [
      { code: 'fpg', name: '空腹血糖', value: '6.5', unit: 'mmol/L', target: '4.4-7.0', isAbnormal: false },
      { code: 'hba1c', name: '糖化血红蛋白', value: '6.8', unit: '%', target: '<7.0', isAbnormal: false }
    ],
    controlPercentage: 85
  },
  {
    code: 'CHD',
    name: '冠心病',
    icon: Monitor,
    iconColor: '#409eff',
    controlStatus: 'moderate',
    metrics: [
      { code: 'angina', name: '心绞痛发作', value: '1', unit: '次/周', target: '0', isAbnormal: true }
    ],
    controlPercentage: 60
  }
])

// 疾病交互影响
interface DiseaseInteraction {
  id: number
  disease1: string
  disease2: string
  level: 'high' | 'medium' | 'low'
  description: string
  risks: string[]
}

const diseaseInteractions = ref<DiseaseInteraction[]>([
  {
    id: 1,
    disease1: '高血压',
    disease2: '糖尿病',
    level: 'high',
    description: '高血压与糖尿病并存会显著增加心血管事件风险，需同时严格控制血压和血糖',
    risks: ['心血管事件', '肾功能损害', '视网膜病变']
  },
  {
    id: 2,
    disease1: '高血压',
    disease2: '冠心病',
    level: 'high',
    description: '高血压是冠心病的重要危险因素，血压控制不佳会加重心肌缺血',
    risks: ['心肌梗死', '心力衰竭', '心律失常']
  },
  {
    id: 3,
    disease1: '糖尿病',
    disease2: '冠心病',
    level: 'medium',
    description: '糖尿病会加速动脉粥样硬化进程，增加冠心病不良预后风险',
    risks: ['冠脉病变进展', '无症状性心肌缺血']
  }
])

// 照护计划
const carePlan = ref({
  treatments: [
    {
      title: '优化降压方案',
      description: '考虑联合使用ACEI/ARB与钙通道阻滞剂，目标血压<130/80mmHg',
      priority: 'high',
      relatedDiseases: ['高血压', '冠心病'],
      completed: false
    },
    {
      title: '强化血糖管理',
      description: '继续二甲双胍治疗，监测血糖，必要时调整用药',
      priority: 'high',
      relatedDiseases: ['糖尿病'],
      completed: true
    },
    {
      title: '抗血小板治疗',
      description: '阿司匹林100mg/d，注意出血风险监测',
      priority: 'high',
      relatedDiseases: ['冠心病'],
      completed: true
    },
    {
      title: '他汀类药物治疗',
      description: '阿托伐他汀20mg/d，LDL-C目标<1.8mmol/L',
      priority: 'medium',
      relatedDiseases: ['高血压', '糖尿病', '冠心病'],
      completed: false
    },
    {
      title: '心脏康复训练',
      description: '建议进行适度有氧运动，每周3-5次，每次30分钟',
      priority: 'low',
      relatedDiseases: ['冠心病'],
      completed: false
    }
  ],
  followUpSchedule: [
    { date: '2024-03-25', type: '门诊', department: '心内科', content: '血压监测、心电图复查', relatedDisease: '高血压', status: 'pending' },
    { date: '2024-03-28', type: '门诊', department: '内分泌科', content: '血糖监测、糖化血红蛋白检测', relatedDisease: '糖尿病', status: 'pending' },
    { date: '2024-04-01', type: '门诊', department: '心内科', content: '心脏超声、血脂检测', relatedDisease: '冠心病', status: 'pending' },
    { date: '2024-04-15', type: '电话', department: '全科', content: '用药依从性评估、症状监测', relatedDisease: '综合', status: 'pending' }
  ]
})

// 风险提醒
const riskAlerts = ref([
  {
    id: 1,
    type: 'warning',
    title: '血压控制不达标',
    description: '当前血压138/85mmHg，建议调整降压方案，注意低盐饮食'
  },
  {
    id: 2,
    type: 'error',
    title: '心血管高风险组合',
    description: '高血压+糖尿病+冠心病三病共存，心血管事件风险显著增加，需加强综合管理'
  },
  {
    id: 3,
    type: 'info',
    title: '下次随访提醒',
    description: '您有3项随访计划即将到期，请及时安排就诊'
  }
])

// 照护计划表单
const carePlanForm = ref({
  period: [] as Date[],
  focusAreas: [] as string[],
  followUpFrequency: 'monthly',
  specialNeeds: ''
})

// 获取综合风险等级
function getOverallRiskLevel(score: number) {
  if (score >= 80) return { type: 'success' as const, label: '低风险' }
  if (score >= 60) return { type: 'warning' as const, label: '中等风险' }
  if (score >= 40) return { type: 'danger' as const, label: '高风险' }
  return { type: 'danger' as const, label: '极高风险' }
}

// 获取控制状态类型
function getControlStatusType(status: string) {
  const types: Record<string, string> = {
    well: 'success',
    moderate: 'warning',
    poor: 'danger'
  }
  return types[status] || 'info'
}

// 获取控制状态标签
function getControlStatusLabel(status: string) {
  const labels: Record<string, string> = {
    well: '控制良好',
    moderate: '控制一般',
    poor: '控制不佳'
  }
  return labels[status] || '未知'
}

// 获取控制颜色
function getControlColor(percentage: number) {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
}

// 获取交互影响等级类型
function getInteractionLevelType(level: string) {
  const types: Record<string, string> = {
    high: 'danger',
    medium: 'warning',
    low: 'info'
  }
  return types[level] || 'info'
}

// 获取交互影响等级标签
function getInteractionLevelLabel(level: string) {
  const labels: Record<string, string> = {
    high: '高',
    medium: '中',
    low: '低'
  }
  return labels[level] || '未知'
}

// 获取随访类型标签
function getFollowUpTypeTag(type: string) {
  const types: Record<string, string> = {
    '门诊': 'primary',
    '电话': 'success',
    '上门': 'warning'
  }
  return types[type] || 'info'
}

// 初始化风险评分图表
function initRiskChart() {
  if (!riskChartRef.value) return

  riskChart = echarts.init(riskChartRef.value)

  const option = {
    series: [
      {
        type: 'gauge',
        startAngle: 200,
        endAngle: -20,
        min: 0,
        max: 100,
        splitNumber: 10,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#67c23a' },
            { offset: 0.5, color: '#e6a23c' },
            { offset: 1, color: '#f56c6c' }
          ])
        },
        progress: {
          show: true,
          width: 20
        },
        pointer: {
          show: false
        },
        axisLine: {
          lineStyle: {
            width: 20,
            color: [[1, '#f0f0f0']]
          }
        },
        axisTick: {
          show: false
        },
        splitLine: {
          show: false
        },
        axisLabel: {
          show: false
        },
        anchor: {
          show: false
        },
        title: {
          show: false
        },
        detail: {
          valueAnimation: true,
          width: '60%',
          lineHeight: 40,
          borderRadius: 8,
          offsetCenter: [0, '-5%'],
          fontSize: 36,
          fontWeight: 'bolder',
          formatter: '{value}分',
          color: 'inherit'
        },
        data: [
          {
            value: overallRiskScore.value
          }
        ]
      }
    ]
  }

  riskChart.setOption(option)
}

// 初始化交互影响矩阵图
function initMatrixChart() {
  if (!matrixChartRef.value) return

  matrixChart = echarts.init(matrixChartRef.value)

  const diseases = ['高血压', '糖尿病', '冠心病', '脑梗死', '慢阻肺']
  const data = [
    [0, 1, 85], [0, 2, 90], [0, 3, 75], [0, 4, 40],
    [1, 0, 85], [1, 2, 70], [1, 3, 80], [1, 4, 30],
    [2, 0, 90], [2, 1, 70], [2, 3, 85], [2, 4, 35],
    [3, 0, 75], [3, 1, 80], [3, 2, 85], [3, 4, 25],
    [4, 0, 40], [4, 1, 30], [4, 2, 35], [4, 3, 25]
  ]

  const option = {
    tooltip: {
      position: 'top',
      formatter: function (params: any) {
        return `${diseases[params.data[0]]} - ${diseases[params.data[1]]}<br/>交互影响度: ${params.data[2]}%`
      }
    },
    grid: {
      top: 30,
      bottom: 10,
      left: 80,
      right: 20
    },
    xAxis: {
      type: 'category',
      data: diseases,
      splitArea: {
        show: true
      },
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'category',
      data: diseases,
      splitArea: {
        show: true
      }
    },
    visualMap: {
      min: 0,
      max: 100,
      calculable: true,
      orient: 'horizontal',
      left: 'center',
      bottom: 0,
      inRange: {
        color: ['#e8f5e9', '#fff3e0', '#ffebee']
      },
      show: false
    },
    series: [
      {
        name: '交互影响度',
        type: 'heatmap',
        data: data,
        label: {
          show: true,
          formatter: function (params: any) {
            return params.data[2]
          }
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }

  matrixChart.setOption(option)
}

// 生成照护计划
function handleGenerateCarePlan() {
  carePlanForm.value = {
    period: [],
    focusAreas: ['blood_pressure', 'cardiovascular'],
    followUpFrequency: 'monthly',
    specialNeeds: ''
  }
  showCarePlanDialog.value = true
}

// 确认照护计划
async function handleConfirmCarePlan() {
  generatingPlan.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1500))
    ElMessage.success('照护计划已生成')
    showCarePlanDialog.value = false
  } catch (error) {
    console.error('[MultimorbidityAssessment] 生成照护计划失败:', error)
    ElMessage.error('生成照护计划失败')
  } finally {
    generatingPlan.value = false
  }
}

// 刷新数据
async function handleRefresh() {
  console.log('[MultimorbidityAssessment] 刷新数据')
  ElMessage.success('数据已刷新')
}

// 编辑照护计划
function handleEditCarePlan() {
  ElMessage.info('编辑照护计划功能待实现')
}

// 监听props变化
watch(() => props.patientData, (newData) => {
  if (newData) {
    // 根据患者数据更新组件状态
    console.log('[MultimorbidityAssessment] 患者数据更新:', newData)
  }
}, { immediate: true, deep: true })

// 组件挂载
onMounted(() => {
  nextTick(() => {
    initRiskChart()
    initMatrixChart()
  })

  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    riskChart?.resize()
    matrixChart?.resize()
  })
})
</script>

<style scoped lang="scss">
.multimorbidity-assessment {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.assessment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 500;
    color: #303133;
  }
}

.header-actions {
  display: flex;
  gap: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 500;
}

// 风险评分卡片
.risk-score-card {
  .risk-score-content {
    display: flex;
    gap: 24px;
    align-items: center;
  }

  .score-ring-container {
    width: 200px;
    height: 200px;
    flex-shrink: 0;
  }

  .score-details {
    flex: 1;

    .score-item {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 16px;

      &:last-child {
        margin-bottom: 0;
      }

      .score-label {
        display: flex;
        align-items: center;
        gap: 4px;
        width: 100px;
        font-size: 13px;
        color: #606266;
      }

      .score-bar {
        flex: 1;
      }

      .score-value {
        width: 50px;
        text-align: right;
        font-size: 14px;
        font-weight: 500;
      }
    }
  }
}

// 疾病控制状态卡片
.diseases-card {
  .disease-count {
    font-size: 12px;
    color: #909399;
  }

  .diseases-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 16px;
  }

  .disease-item {
    padding: 16px;
    border-radius: 8px;
    border: 1px solid #e4e7ed;
    transition: all 0.3s;

    &:hover {
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    }

    &.well {
      border-left: 3px solid #67c23a;
    }

    &.moderate {
      border-left: 3px solid #e6a23c;
    }

    &.poor {
      border-left: 3px solid #f56c6c;
    }

    .disease-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 12px;

      .disease-icon {
        font-size: 20px;
      }

      .disease-name {
        flex: 1;
        font-size: 14px;
        font-weight: 500;
        color: #303133;
      }
    }

    .disease-metrics {
      margin-bottom: 12px;

      .metric {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 6px 0;
        font-size: 12px;

        .metric-name {
          color: #909399;
        }

        .metric-value {
          font-weight: 500;
          color: #303133;

          &.abnormal {
            color: #f56c6c;
          }
        }

        .metric-target {
          color: #c0c4cc;
          font-size: 11px;
        }
      }
    }

    .disease-progress {
      margin-top: 8px;
    }
  }
}

// 交互影响卡片
.interaction-card {
  .interaction-matrix {
    height: 300px;
    margin-bottom: 20px;
  }

  .interaction-details {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .interaction-item {
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;

    .interaction-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 12px;

      .diseases-involved {
        display: flex;
        align-items: center;
        gap: 8px;

        .interaction-arrow {
          color: #909399;
        }
      }
    }

    .interaction-content {
      .interaction-desc {
        margin: 0 0 8px 0;
        font-size: 13px;
        color: #606266;
        line-height: 1.6;
      }

      .interaction-risks {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        gap: 8px;

        .risk-label {
          font-size: 12px;
          color: #909399;
        }

        .risk-tag {
          margin: 0;
        }
      }
    }
  }
}

// 照护计划卡片
.care-plan-card {
  .care-section {
    margin-bottom: 24px;

    &:last-child {
      margin-bottom: 0;
    }

    .section-title {
      display: flex;
      align-items: center;
      gap: 8px;
      margin: 0 0 16px 0;
      font-size: 14px;
      font-weight: 500;
      color: #303133;
    }
  }

  .treatment-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .treatment-item {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
    border-left: 3px solid #909399;

    &.priority-high {
      border-left-color: #f56c6c;
      background: #fef0f0;
    }

    &.priority-medium {
      border-left-color: #e6a23c;
      background: #fdf6ec;
    }

    &.priority-low {
      border-left-color: #409eff;
      background: #ecf5ff;
    }

    .treatment-priority {
      flex-shrink: 0;
    }

    .treatment-content {
      flex: 1;

      .treatment-title {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 4px;
      }

      .treatment-desc {
        font-size: 13px;
        color: #606266;
        margin-bottom: 8px;
        line-height: 1.5;
      }

      .treatment-related {
        display: flex;
        align-items: center;
        gap: 8px;
        flex-wrap: wrap;

        .related-label {
          font-size: 12px;
          color: #909399;
        }
      }
    }

    .treatment-status {
      flex-shrink: 0;
    }
  }
}

// 风险提醒
.risk-alert {
  margin-bottom: 0;

  &:not(:last-child) {
    margin-bottom: 12px;
  }
}
</style>
