<template>
  <div class="health-dashboard">
    <page-header title="健康仪表板" :subtitle="patientName ? `患者: ${patientName}` : ''">
      <template #extra>
        <el-button-group>
          <el-button :icon="Refresh" @click="refreshData">刷新</el-button>
          <el-button :icon="Download" @click="exportReport">导出报告</el-button>
        </el-button-group>
      </template>
    </page-header>

    <!-- 顶部指标卡片 -->
    <div class="dashboard-metrics">
      <health-metric-card
        v-if="healthData.bloodPressure"
        type="blood_pressure"
        title="血压"
        :value="healthData.bloodPressure.systolic"
        :value2="healthData.bloodPressure.diastolic"
        unit="mmHg"
        :time="healthData.bloodPressure.time"
        :normal-range="[90, 140]"
        :trend="healthData.bloodPressure.trend"
        :chart-data="healthData.bloodPressure.history"
        :show-chart="true"
      />
      <health-metric-card
        v-if="healthData.bloodGlucose"
        type="blood_glucose"
        title="血糖"
        :value="healthData.bloodGlucose.value"
        unit="mmol/L"
        :time="healthData.bloodGlucose.time"
        :normal-range="[3.9, 7.0]"
        :trend="healthData.bloodGlucose.trend"
        :chart-data="healthData.bloodGlucose.history"
        :show-chart="true"
      />
      <health-metric-card
        v-if="healthData.heartRate"
        type="heart_rate"
        title="心率"
        :value="healthData.heartRate.value"
        unit="次/分"
        :time="healthData.heartRate.time"
        :normal-range="[60, 100]"
        :trend="healthData.heartRate.trend"
        :chart-data="healthData.heartRate.history"
        :show-chart="true"
      />
      <health-metric-card
        v-if="healthData.weight"
        type="weight"
        title="体重"
        :value="healthData.weight.value"
        unit="kg"
        :time="healthData.weight.time"
        :trend="healthData.weight.trend"
        :chart-data="healthData.weight.history"
        :show-chart="true"
      />
    </div>

    <!-- 中部内容区域 -->
    <div class="dashboard-content">
      <!-- 左侧：用药依从性和健康目标 -->
      <div class="dashboard-left">
        <medication-compliance
          :compliance="medicationData.compliance"
          :taken-count="medicationData.takenCount"
          :total-count="medicationData.totalCount"
          :medications="medicationData.list"
        />

        <div v-for="goal in healthGoals" :key="goal.id" class="goal-item">
          <health-goal :goal="goal" />
        </div>
      </div>

      <!-- 右侧：趋势图表 -->
      <div class="dashboard-right">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>血压趋势 (近30天)</span>
              <el-radio-group v-model="bpChartRange" size="small">
                <el-radio-button label="7">7天</el-radio-button>
                <el-radio-button label="30">30天</el-radio-button>
                <el-radio-button label="90">90天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <bp-trend-chart :data="bpTrendData" height="300px" />
        </el-card>

        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>血糖分布</span>
            </div>
          </template>
          <glucose-chart :data="glucoseDistributionData" />
        </el-card>
      </div>
    </div>

    <!-- 底部：预警列表 -->
    <div class="dashboard-alerts">
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>最近预警</span>
            <el-link type="primary" @click="goToAlerts">查看全部</el-link>
          </div>
        </template>
        <alert-list v-if="patientId" :patient-id="patientId" :limit="5" />
        <el-empty v-else description="请选择患者" />
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import { HealthMetricCard, MedicationCompliance, HealthGoal } from '@/components/dashboard'
import { AlertList } from '@/components/alert'
import { BPTrendChart, GlucoseChart } from '@/components/charts'
import { healthDataApi } from '@/api/healthData'

interface Props {
  patientId?: number
}

const props = defineProps<Props>()
const router = useRouter()

const patientName = ref('')
const bpChartRange = ref('30')

// 健康数据
const healthData = ref<{
  bloodPressure?: {
    systolic: number
    diastolic: number
    time: string
    trend: number
    history: number[]
  }
  bloodGlucose?: {
    value: number
    time: string
    trend: number
    history: number[]
  }
  heartRate?: {
    value: number
    time: string
    trend: number
    history: number[]
  }
  weight?: {
    value: number
    time: string
    trend: number
    history: number[]
  }
}>({})

// 用药数据
const medicationData = ref({
  compliance: 85,
  takenCount: 17,
  totalCount: 21,
  list: [
    { id: '1', name: '阿司匹林', dosage: '100mg', taken: true, skipped: false, time: '08:00' },
    { id: '2', name: '降压药', dosage: '5mg', taken: true, skipped: false, time: '08:00' },
    { id: '3', name: '二甲双胍', dosage: '500mg', taken: false, skipped: false, time: '12:00' }
  ]
})

// 健康目标
const healthGoals = ref([
  {
    id: 1,
    title: '控制血压',
    target: '< 130/80 mmHg',
    current: '125/78 mmHg',
    currentPercent: 90,
    color: '#f56c6c',
    icon: 'TrendCharts',
    milestones: [
      { title: '开始监测', completed: true },
      { title: '调整用药', completed: true },
      { title: '达标维持', completed: false }
    ]
  },
  {
    id: 2,
    title: '控制血糖',
    target: '< 7.0 mmol/L',
    current: '6.8 mmol/L',
    currentPercent: 85,
    color: '#e6a23c',
    icon: 'Monitor',
    milestones: [
      { title: '饮食控制', completed: true },
      { title: '规律运动', completed: true },
      { title: '血糖达标', completed: false }
    ]
  }
])

// 血压趋势数据
const bpTrendData = computed(() => {
  const days = parseInt(bpChartRange.value)
  // 生成模拟数据
  return Array.from({ length: days }, (_, i) => ({
    date: `-${days - i}天`,
    systolic: 120 + Math.random() * 30,
    diastolic: 75 + Math.random() * 20
  }))
})

// 血糖分布数据
const glucoseDistributionData = computed(() => {
  return {
    normal: 65,
    high: 25,
    low: 10
  }
})

async function refreshData() {
  if (!props.patientId) return

  try {
    // 获取最新健康数据
    const [bpData, glucoseData, hrData] = await Promise.all([
      healthDataApi.getBloodPressure(props.patientId, { limit: 1 }),
      healthDataApi.getBloodGlucose(props.patientId, { limit: 1 }),
      healthDataApi.getHeartRate(props.patientId, { limit: 1 })
    ])

    if (bpData.length > 0) {
      healthData.value.bloodPressure = {
        systolic: bpData[0].systolic,
        diastolic: bpData[0].diastolic,
        time: bpData[0].measured_at,
        trend: 5,
        history: [120, 125, 122, 128, 125]
      }
    }

    if (glucoseData.length > 0) {
      healthData.value.bloodGlucose = {
        value: glucoseData[0].value,
        time: glucoseData[0].measured_at,
        trend: -2,
        history: [6.5, 6.8, 7.0, 6.7, 6.5]
      }
    }

    if (hrData.length > 0) {
      healthData.value.heartRate = {
        value: hrData[0].value,
        time: hrData[0].measured_at,
        trend: 0,
        history: [72, 75, 70, 73, 72]
      }
    }

    ElMessage.success('数据已刷新')
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

function exportReport() {
  ElMessage.info('导出功能开发中...')
}

function goToAlerts() {
  router.push({ name: 'HealthAlerts', query: { patientId: props.patientId } })
}

onMounted(() => {
  refreshData()
})
</script>

<style scoped>
.health-dashboard {
  padding: 20px;
}

.dashboard-metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.dashboard-content {
  display: grid;
  grid-template-columns: 350px 1fr;
  gap: 16px;
  margin-bottom: 20px;
}

.dashboard-left {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.goal-item {
  flex-shrink: 0;
}

.dashboard-right {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chart-card {
  flex-shrink: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dashboard-alerts {
  flex-shrink: 0;
}

@media (max-width: 1400px) {
  .dashboard-metrics {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .dashboard-metrics {
    grid-template-columns: 1fr;
  }

  .dashboard-content {
    grid-template-columns: 1fr;
  }
}
</style>
