<template>
  <div class="disease-overview">
    <div class="overview-header">
      <h3>{{ title }}</h3>
      <el-select v-model="selectedPeriod" size="small" style="width: 120px">
        <el-option label="最近7天" value="7d" />
        <el-option label="最近30天" value="30d" />
        <el-option label="最近90天" value="90d" />
      </el-select>
    </div>

    <!-- 核心指标卡片 -->
    <div class="metrics-grid">
      <el-card shadow="hover" class="metric-card" v-for="metric in metrics" :key="metric.key">
        <div class="metric-content">
          <div class="metric-icon" :style="{ background: metric.color }">
            <el-icon :size="24">
              <component :is="metric.icon" />
            </el-icon>
          </div>
          <div class="metric-details">
            <div class="metric-value">{{ metric.value }}</div>
            <div class="metric-label">{{ metric.label }}</div>
            <div class="metric-trend" :class="metric.trendClass">
              <el-icon><component :is="metric.trendIcon" /></el-icon>
              <span>{{ metric.trend }}</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 综合评估 -->
    <el-card shadow="never" class="assessment-card">
      <template #header>
        <div class="card-header">
          <span>综合评估</span>
          <el-rate v-model="assessmentScore" :max="5" disabled show-score text-color="#ff9900" />
        </div>
      </template>
      <div class="assessment-content">
        <el-progress
          :percentage="assessmentPercentage"
          :color="assessmentColor"
          :stroke-width="20"
          :show-text="false"
        />
        <div class="assessment-text">
          <span class="percentage">{{ assessmentPercentage }}%</span>
          <span class="label">整体控制率</span>
        </div>
      </div>
    </el-card>

    <!-- 风险提示 -->
    <el-alert
      v-for="risk in riskAlerts"
      :key="risk.id"
      :title="risk.title"
      :type="risk.type"
      :description="risk.description"
      show-icon
      :closable="false"
      style="margin-bottom: 12px"
    />

    <!-- 行动建议 -->
    <div class="actions-section">
      <h4>行动建议</h4>
      <div class="action-list">
        <div class="action-item" v-for="(action, index) in actions" :key="index">
          <div class="action-icon" :class="action.priority">
            <el-icon><component :is="action.icon" /></el-icon>
          </div>
          <div class="action-content">
            <div class="action-title">{{ action.title }}</div>
            <div class="action-desc">{{ action.description }}</div>
          </div>
          <el-button
            type="primary"
            link
            size="small"
            @click="handleAction(action)"
          >
            查看
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import {
  TrendCharts,
  Calendar,
  Warning,
  CircleCheck,
  ArrowUp,
  ArrowDown,
  Document,
  User,
  ChatLineSquare
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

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
const title = ref('疾病综合概览')
const selectedPeriod = ref('30d')
const assessmentScore = ref(4)

// 评估百分比
const assessmentPercentage = computed(() => {
  return assessmentScore.value * 20
})

// 评估颜色
const assessmentColor = computed(() => {
  const percentage = assessmentPercentage.value
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
})

// 核心指标
const metrics = ref([
  {
    key: 'followup',
    label: '随访次数',
    value: '12',
    trend: '+2',
    trendClass: 'trend-up',
    trendIcon: ArrowUp,
    icon: Calendar,
    color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    key: 'assessment',
    label: '评估次数',
    value: '8',
    trend: '+1',
    trendClass: 'trend-up',
    trendIcon: ArrowUp,
    icon: TrendCharts,
    color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    key: 'normal',
    label: '正常指标',
    value: '85%',
    trend: '+5%',
    trendClass: 'trend-up',
    trendIcon: ArrowUp,
    icon: CircleCheck,
    color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    key: 'abnormal',
    label: '异常指标',
    value: '15%',
    trend: '-3%',
    trendClass: 'trend-down',
    trendIcon: ArrowDown,
    icon: Warning,
    color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  }
])

// 风险提示
const riskAlerts = ref([
  {
    id: 1,
    type: 'warning',
    title: '近期血糖波动较大',
    description: '最近7天血糖值波动范围超过20%，建议调整饮食和运动计划'
  },
  {
    id: 2,
    type: 'info',
    title: '下次随访提醒',
    description: '距离下次随访还有3天，请准备好相关检查资料'
  }
])

// 行动建议
const actions = ref([
  {
    icon: Document,
    title: '完善病历记录',
    description: '补充最近的检查结果和用药情况',
    priority: 'high'
  },
  {
    icon: User,
    title: '预约专家门诊',
    description: '建议内分泌科专科门诊复查',
    priority: 'medium'
  },
  {
    icon: ChatLineSquare,
    title: '健康咨询',
    description: '在线咨询健康管理师获取个性化建议',
    priority: 'low'
  }
])

// 处理行动建议
function handleAction(action: any) {
  console.log('[DiseaseOverview] 执行行动建议:', action.title)
  ElMessage.info(`打开${action.title}页面（待实现）`)
}

// 监听疾病代码变化
watch(() => props.diseaseCode, (newCode) => {
  if (newCode) {
    // 根据不同疾病调整指标和建议
    loadDiseaseMetrics(newCode)
  }
}, { immediate: true })

// 根据疾病代码加载指标
function loadDiseaseMetrics(code: string) {
  console.log('[DiseaseOverview] 加载疾病指标:', code)

  // 根据不同疾病调整显示内容
  switch (code) {
    case 'DIABETES':
      title.value = '糖尿病综合概览'
      break
    case 'HYPERTENSION':
      title.value = '高血压综合概览'
      // 可以针对高血压调整指标
      break
    case 'CHD':
      title.value = '冠心病综合概览'
      break
    case 'STROKE':
      title.value = '脑卒中综合概览'
      break
    case 'COPD':
      title.value = '慢阻肺综合概览'
      break
    default:
      title.value = '疾病综合概览'
  }
}
</script>

<style scoped lang="scss">
.disease-overview {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.overview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.overview-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.metric-card {
  :deep(.el-card__body) {
    padding: 16px;
  }
}

.metric-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.metric-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.metric-details {
  flex: 1;
}

.metric-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.metric-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.metric-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 500;

  &.trend-up {
    color: #67c23a;
  }

  &.trend-down {
    color: #f56c6c;
  }
}

.assessment-card {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
  }

  :deep(.el-card__header) {
    padding: 16px;
  }
}

.assessment-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.assessment-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.assessment-text .percentage {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.assessment-text .label {
  font-size: 12px;
  color: #909399;
}

.actions-section {
  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }
}

.action-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.action-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;

  &.high {
    background: #fef0f0;
    color: #f56c6c;
  }

  &.medium {
    background: #fdf6ec;
    color: #e6a23c;
  }

  &.low {
    background: #f0f9ff;
    color: #409eff;
  }
}

.action-content {
  flex: 1;
}

.action-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.action-desc {
  font-size: 12px;
  color: #909399;
}
</style>
