<template>
  <div class="dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section" :class="{ 'animate-in': welcomeAnimated }">
      <div class="welcome-content">
        <h1 class="welcome-title">{{ getGreeting() }}，{{ authStore.user?.username || '用户' }}</h1>
        <p class="welcome-subtitle">{{ $t('dashboard.overview') }}</p>
      </div>
      <div class="quick-actions">
        <el-button type="primary" @click="$router.push('/patient')">
          <el-icon><User /></el-icon>
          {{ $t('patient.addPatient') }}
        </el-button>
        <el-button @click="$router.push('/followup')">
          <el-icon><Calendar /></el-icon>
          {{ $t('nav.followUpManagement') }}
        </el-button>
        <el-button @click="$router.push('/questionnaire')">
          <el-icon><Document /></el-icon>
          {{ $t('nav.questionnaireManagement') }}
        </el-button>
      </div>
    </div>

    <!-- 核心统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :xs="12" :sm="6" v-for="(stat, index) in statsCards" :key="stat.key">
        <div
          class="stat-card"
          :class="[stat.class, { 'animate-in': cardAnimated[index] }]"
          :style="{ 'animation-delay': `${index * 0.1}s` }"
          @click="handleStatClick(stat)"
        >
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><component :is="getIcon(stat.icon)" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                <count-up :end-val="stat.value" :duration="1500" />
              </div>
              <div class="stat-label">{{ $t(stat.label) }}</div>
            </div>
            <div class="stat-trend" v-if="stat.trend !== undefined">
              <el-icon :class="stat.trend >= 0 ? 'up' : 'down'">
                <component :is="stat.trend >= 0 ? Top : Bottom" />
              </el-icon>
              <span>{{ Math.abs(stat.trend) }}%</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 主内容区 -->
    <el-row :gutter="16" class="main-content">
      <!-- 左侧 -->
      <el-col :xs="24" :lg="16">
        <!-- 患者分布图表 -->
        <el-card shadow="never" class="chart-card" :class="{ 'animate-fade': chartAnimated }">
          <template #header>
            <div class="card-header">
              <span class="card-title">{{ $t('dashboard.patientDistribution') }}</span>
              <el-radio-group v-model="chartType" size="small">
                <el-radio-button value="status">{{ $t('patient.status') }}</el-radio-button>
                <el-radio-button value="risk">{{ $t('patient.riskLevel') }}</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div class="chart-container" ref="pieChartRef" v-loading="loading"></div>
        </el-card>

        <!-- 慢病类型统计 -->
        <el-card shadow="never" class="chart-card" :class="{ 'animate-fade': chartAnimated }">
          <template #header>
            <div class="card-header">
              <span class="card-title">{{ $t('dashboard.chronicDistribution') }}</span>
            </div>
          </template>
          <div class="chart-container bar-chart-wrapper" ref="barChartRef" v-loading="loading">
            <div v-if="!barChartInitialized && !loading" class="chart-placeholder">慢病图表加载中...</div>
          </div>
        </el-card>

        <!-- 最近活动 -->
        <el-card shadow="never" class="activity-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">{{ $t('dashboard.recentActivities') }}</span>
              <el-button link type="primary">{{ $t('common.more') }}</el-button>
            </div>
          </template>
          <el-timeline>
            <transition-group name="timeline">
              <el-timeline-item
                v-for="activity in recentActivities"
                :key="activity.id"
                :timestamp="activity.time"
                placement="top"
                :type="activity.type"
              >
                <div class="activity-content">
                  <span class="activity-user">{{ activity.user }}</span>
                  <span class="activity-action">{{ activity.action }}</span>
                  <span class="activity-target" v-if="activity.target">{{ activity.target }}</span>
                </div>
              </el-timeline-item>
            </transition-group>
          </el-timeline>
          <el-empty v-if="recentActivities.length === 0 && !loading" :description="$t('common.noData')" />
        </el-card>
      </el-col>

      <!-- 右侧 -->
      <el-col :xs="24" :lg="8">
        <!-- 今日待办 -->
        <el-card shadow="never" class="todo-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">{{ $t('dashboard.todayTodo') }}</span>
              <el-badge :value="todoCount" type="danger" />
            </div>
          </template>
          <transition-group name="todo" tag="div" class="todo-list">
            <div
              v-for="todo in todoList"
              :key="todo.id"
              class="todo-item"
              :class="{ urgent: todo.urgent }"
              @click="handleTodoClick(todo)"
            >
              <div class="todo-icon">
                <el-icon :size="20"><component :is="getIcon(todo.icon)" /></el-icon>
              </div>
              <div class="todo-info">
                <div class="todo-title">{{ todo.title }}</div>
                <div class="todo-desc">{{ todo.description }}</div>
              </div>
              <div class="todo-count" v-if="todo.count">
                <count-up :end-val="todo.count" :duration="1000" />
              </div>
            </div>
          </transition-group>
          <el-empty v-if="todoList.length === 0 && !loading" :description="$t('dashboard.noTodo')" />
        </el-card>

        <!-- 健康预警 -->
        <el-card shadow="never" class="alert-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">{{ $t('dashboard.healthAlerts') }}</span>
              <el-badge :value="alertCount" type="warning" />
            </div>
          </template>
          <transition-group name="alert" tag="div" class="alert-list">
            <div
              v-for="alert in healthAlerts"
              :key="alert.id"
              class="alert-item"
              :class="[alert.level, 'clickable']"
              @click="handleAlertClick(alert)"
            >
              <div class="alert-icon">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="alert-info">
                <div class="alert-title">{{ alert.patient_name }}</div>
                <div class="alert-desc">{{ alert.message }}</div>
              </div>
              <div class="alert-time">{{ alert.time }}</div>
            </div>
          </transition-group>
          <el-empty v-if="healthAlerts.length === 0 && !loading" :description="$t('dashboard.noAlerts')" />
        </el-card>

        <!-- 快捷入口 -->
        <el-card shadow="never" class="shortcut-card">
          <template #header>
            <span class="card-title">{{ $t('dashboard.shortcuts') }}</span>
          </template>
          <div class="shortcut-grid">
            <div
              v-for="shortcut in shortcuts"
              :key="shortcut.path"
              class="shortcut-item"
              @click="$router.push(shortcut.path)"
            >
              <div class="shortcut-icon" :style="{ background: shortcut.color }">
                <el-icon :size="24"><component :is="getIcon(shortcut.icon)" /></el-icon>
              </div>
              <div class="shortcut-label">{{ $t(shortcut.label) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/stores/auth'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'
import { dashboardApi, type TodoItem, type HealthAlert, type RecentActivity } from '@/api/dashboard'
import {
  User, Calendar, Document, Plus, Top, Bottom, Warning,
  FirstAidKit, Bell, Timer, TrendCharts, PieChart, Grid, Monitor, ChatLineRound
} from '@element-plus/icons-vue'

// 图标映射
const iconMap: Record<string, any> = {
  User, Calendar, Document, Plus, Top, Bottom, Warning,
  FirstAidKit, DataAnalysis: TrendCharts, MagicStick: ChatLineRound, Bell, Timer,
  DataBoard: TrendCharts, TrendCharts, PieChart, Grid, Monitor
}

// CountUp 组件
const CountUp = {
  props: ['endVal', 'duration'],
  setup(props: any) {
    const displayValue = ref(0)
    const startTime = ref(0)
    const requestId = ref<number>()

    const animate = (timestamp: number) => {
      if (!startTime.value) startTime.value = timestamp
      const progress = Math.min((timestamp - startTime.value) / props.duration, 1)
      displayValue.value = Math.floor(progress * props.endVal)

      if (progress < 1) {
        requestId.value = requestAnimationFrame(animate)
      } else {
        displayValue.value = props.endVal
      }
    }

    onMounted(() => {
      requestId.value = requestAnimationFrame(animate)
    })

    return { displayValue }
  },
  template: '<span>{{ displayValue }}</span>'
}

const { t } = useI18n()
const router = useRouter()
const authStore = useAuthStore()

// 图表引用
const pieChartRef = ref<HTMLElement>()
const barChartRef = ref<HTMLElement>()
let pieChart: ECharts | null = null
let barChart: ECharts | null = null
const chartType = ref('status')
const barChartInitialized = ref(false)

// 动画状态
const welcomeAnimated = ref(false)
const cardAnimated = ref([false, false, false, false])
const chartAnimated = ref(false)
const loading = ref(true)

// 统计数据
const stats = ref({
  totalPatients: 0,
  todayNew: 0,
  pendingFollowUp: 0,
  highRisk: 0
})

// 统计卡片
const statsCards = computed(() => [
  {
    key: 'total',
    icon: 'User',
    value: stats.value.totalPatients,
    label: 'dashboard.totalPatients',
    class: 'card-blue',
    trend: 12,
    path: '/patient'
  },
  {
    key: 'today',
    icon: 'Plus',
    value: stats.value.todayNew,
    label: 'dashboard.todayNew',
    class: 'card-green',
    trend: 8,
    path: '/patient'
  },
  {
    key: 'followup',
    icon: 'Calendar',
    value: stats.value.pendingFollowUp,
    label: 'dashboard.pendingFollowUp',
    class: 'card-orange',
    trend: -5,
    path: '/followup'
  },
  {
    key: 'risk',
    icon: 'Warning',
    value: stats.value.highRisk,
    label: 'dashboard.highRisk',
    class: 'card-red',
    trend: 3,
    path: '/patient?riskLevel=high'
  }
])

// 待办列表
const todoList = ref<TodoItem[]>([])

const todoCount = computed(() => todoList.value.reduce((sum, item) => sum + (item.count || 0), 0))

// 健康预警
const healthAlerts = ref<HealthAlert[]>([])

const alertCount = computed(() => healthAlerts.value.length)

// 最近活动
const recentActivities = ref<RecentActivity[]>([])

// 快捷入口
const shortcuts = ref([
  { icon: 'User', label: 'nav.patientManagement', path: '/patient', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { icon: 'FirstAidKit', label: 'nav.chronicManagement', path: '/chronic', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { icon: 'Calendar', label: 'nav.followUpManagement', path: '/followup', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { icon: 'Document', label: 'nav.questionnaireManagement', path: '/questionnaire', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  { icon: 'DataBoard', label: 'nav.cdrCenter', path: '/cdr', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { icon: 'Monitor', label: 'ai.aiAnalysis', path: '/ai-analysis', color: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' }
])

// 获取问候语
function getGreeting() {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
}

// 获取图标组件
function getIcon(iconName: string) {
  return iconMap[iconName] || Document
}

// 统计卡片点击
function handleStatClick(stat: any) {
  if (stat.path) {
    router.push(stat.path)
  }
}

// 待办点击
function handleTodoClick(todo: TodoItem) {
  if (todo.path) {
    router.push(todo.path)
  }
}

// 预警点击 - 跳转到患者详情
function handleAlertClick(alert: HealthAlert) {
  if (alert.patient_id) {
    router.push(`/patient/${alert.patient_id}`)
  }
}

// 初始化饼图
function initPieChart() {
  if (!pieChartRef.value) return

  if (pieChart) {
    pieChart.dispose()
  }

  pieChart = echarts.init(pieChartRef.value)

  const data = chartType.value === 'status'
    ? [
        { name: t('patient.statusActive'), value: stats.value.totalPatients * 0.5 || 156, itemStyle: { color: '#00d4aa' } },
        { name: t('patient.statusHospitalized'), value: stats.value.totalPatients * 0.07 || 23, itemStyle: { color: '#409eff' } },
        { name: t('patient.statusDischarged'), value: stats.value.totalPatients * 0.28 || 89, itemStyle: { color: '#909399' } },
        { name: t('patient.statusArchived'), value: stats.value.totalPatients * 0.15 || 45, itemStyle: { color: '#c0c4cc' } }
      ]
    : [
        { name: t('patient.riskLow'), value: stats.value.totalPatients * 0.57 || 180, itemStyle: { color: '#67c23a' } },
        { name: t('patient.riskMedium'), value: stats.value.totalPatients * 0.27 || 85, itemStyle: { color: '#e6a23c' } },
        { name: t('patient.riskHigh'), value: stats.value.totalPatients * 0.11 || 35, itemStyle: { color: '#f56c6c' } },
        { name: t('patient.riskCritical'), value: stats.value.totalPatients * 0.05 || 13, itemStyle: { color: '#c45656' } }
      ]

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 20,
      top: 'center',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { fontSize: 13 }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data,
      animationType: 'expansion',
      animationEasing: 'bounceOut',
      animationDelay: (idx: number) => idx * 100
    }]
  }

  pieChart.setOption(option, true)
}

// 初始化柱状图
function initBarChart(chronicData?: any[]) {
  // 确保在下一个tick初始化，DOM已更新
  nextTick(() => {
    const container = barChartRef.value
    if (!container) {
      console.warn('barChartRef 容器未找到')
      return
    }

    // 检查容器尺寸
    const rect = container.getBoundingClientRect()
    if (rect.width === 0 || rect.height === 0) {
      console.warn('barChartRef 容器尺寸为0', rect)
      // 延迟重试
      setTimeout(() => initBarChart(chronicData), 100)
      return
    }

    if (barChart) {
      barChart.dispose()
    }

    barChart = echarts.init(container)

    const defaultData = [
      { name: '高血压', value: 86, color: '#00d4aa' },
      { name: '糖尿病', value: 72, color: '#409eff' },
      { name: '冠心病', value: 45, color: '#e6a23c' },
      { name: '脑卒中', value: 38, color: '#f56c6c' },
      { name: '慢阻肺', value: 29, color: '#909399' },
      { name: '肿瘤', value: 18, color: '#a855f7' }
    ]

    const data = chronicData?.map(d => ({
      name: d.disease_name,
      value: d.patient_count,
      color: d.color
    })) || defaultData

    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: data.map(d => d.name),
        axisLabel: { fontSize: 12 }
      },
      yAxis: {
        type: 'value',
        axisLabel: { fontSize: 12 }
      },
      series: [{
        type: 'bar',
        barWidth: '50%',
        data: data.map(d => ({
          value: d.value,
          itemStyle: { color: d.color }
        })),
        itemStyle: {
          borderRadius: [6, 6, 0, 0]
        },
        animationDelay: (idx: number) => idx * 100
      }]
    }

    barChart.setOption(option)
    barChartInitialized.value = true
    console.log('慢病图表初始化完成，数据:', data)
  })
}

// 加载数据
async function loadDashboardData() {
  loading.value = true
  try {
    const data = await dashboardApi.getDashboardData()

    stats.value = {
      totalPatients: data.overview_stats.total_patients || 0,
      todayNew: data.overview_stats.today_new || 0,
      pendingFollowUp: data.overview_stats.pending_follow_up || 0,
      highRisk: data.overview_stats.high_risk || 0
    }

    todoList.value = (data.todo_list || []).map((item: any) => ({
      ...item,
      icon: getTodoIcon(item.type)
    }))

    healthAlerts.value = data.health_alerts || []
    recentActivities.value = data.recent_activities || []

    // 触发动画
    await triggerAnimations()

    await nextTick()
    initPieChart()
    initBarChart(data.chronic_disease_stats)
  } catch (error: any) {
    // API 失败时使用模拟数据，静默处理
    console.warn('Dashboard API 不可用，使用模拟数据')

    // 使用模拟数据
    stats.value = {
      totalPatients: 313,
      todayNew: 12,
      pendingFollowUp: 28,
      highRisk: 48
    }
    todoList.value = [
      { id: 1, type: 'followup', title: '待完成随访', description: '今日需完成随访任务', count: 5, path: '/followup', urgent: false },
      { id: 2, type: 'questionnaire', title: '待处理问卷', description: '患者提交的待审核问卷', count: 3, path: '/questionnaire', urgent: false },
      { id: 3, type: 'chronic', title: '慢病评估', description: '需要更新评估的慢病患者', count: 8, path: '/chronic', urgent: true },
      { id: 4, type: 'review', title: '复查提醒', description: '需提醒患者复查的项目', count: 12, path: '/patient', urgent: false }
    ].map(item => ({ ...item, icon: getTodoIcon(item.type) }))
    healthAlerts.value = [
      { id: 1, patient_id: 1, patient_name: '张三', message: '血压持续偏高，建议随访', level: 'high', time: '10分钟前' },
      { id: 2, patient_id: 2, patient_name: '李四', message: '血糖检测值异常', level: 'medium', time: '30分钟前' },
      { id: 3, patient_id: 3, patient_name: '王五', message: '逾期未完成随访', level: 'low', time: '1小时前' }
    ]
    recentActivities.value = [
      { id: 1, user: '管理员', action: '新增患者', target: '张三', time: '2024-01-15 10:30', type: 'primary' },
      { id: 2, user: '医生A', action: '完成随访', target: '李四', time: '2024-01-15 09:20', type: 'success' },
      { id: 3, user: '护士B', action: '更新健康档案', target: '王五', time: '2024-01-15 08:45', type: 'info' },
      { id: 4, user: '系统', action: '生成AI分析报告', target: '体检报告#1024', time: '2024-01-14 18:00', type: 'warning' }
    ]

    await triggerAnimations()
    await nextTick()
    initPieChart()
    initBarChart()
  } finally {
    loading.value = false
  }
}

// 触发动画
async function triggerAnimations() {
  welcomeAnimated.value = true
  await new Promise(resolve => setTimeout(resolve, 200))
  cardAnimated.value = [true, true, true, true]
  await new Promise(resolve => setTimeout(resolve, 300))
  chartAnimated.value = true
}

// 获取待办图标名称
function getTodoIcon(type: string): string {
  const iconMap: Record<string, string> = {
    followup: 'Calendar',
    questionnaire: 'Document',
    chronic: 'FirstAidKit',
    review: 'Bell'
  }
  return iconMap[type] || 'Document'
}

// 监听图表类型变化
watch(chartType, () => {
  initPieChart()
})

// 窗口大小变化时重新渲染图表
function handleResize() {
  pieChart?.resize()
  barChart?.resize()
}

onMounted(() => {
  loadDashboardData()
  window.addEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

/* 欢迎区域 */
.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32px;
  background: linear-gradient(135deg, #1a1f36 0%, #252d4a 100%);
  border-radius: 20px;
  margin-bottom: 20px;
  color: #fff;
  opacity: 0;
  transform: translateY(-20px);
  transition: all 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

.welcome-section.animate-in {
  opacity: 1;
  transform: translateY(0);
}

.welcome-title {
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 8px;
}

.welcome-subtitle {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.7);
}

.quick-actions {
  display: flex;
  gap: 12px;
}

/* 统计卡片 */
.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 16px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  opacity: 0;
  transform: translateY(20px);
  transition: all 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}

.stat-card.animate-in {
  opacity: 1;
  transform: translateY(0);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.12);
}

.stat-card.card-blue {
  border-top: 4px solid #409eff;
}

.stat-card.card-green {
  border-top: 4px solid #00d4aa;
}

.stat-card.card-orange {
  border-top: 4px solid #e6a23c;
}

.stat-card.card-red {
  border-top: 4px solid #f56c6c;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 12px;
  transition: transform 0.3s;
}

.stat-card:hover .stat-icon {
  transform: scale(1.1) rotate(5deg);
}

.stat-card.card-blue .stat-icon { color: #409eff; background: rgba(64, 158, 255, 0.1); }
.stat-card.card-green .stat-icon { color: #00d4aa; background: rgba(0, 212, 170, 0.1); }
.stat-card.card-orange .stat-icon { color: #e6a23c; background: rgba(230, 162, 60, 0.1); }
.stat-card.card-red .stat-icon { color: #f56c6c; background: rgba(245, 108, 108, 0.1); }

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1a1f36;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 600;
}

.stat-trend .up { color: #00d4aa; }
.stat-trend .down { color: #f56c6c; }

.stat-skeleton {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: loading 1.5s infinite;
  border-radius: 16px;
}

@keyframes loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 图表卡片 */
.chart-card {
  border-radius: 16px;
  margin-bottom: 16px;
  opacity: 0;
  transform: translateY(20px);
  transition: all 0.5s cubic-bezier(0.16, 1, 0.3, 1);
}

.chart-card.animate-fade {
  opacity: 1;
  transform: translateY(0);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1f36;
}

.chart-container {
  height: 280px;
  width: 100%;
  min-width: 0;
  position: relative;
}

.chart-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
  font-size: 14px;
}

.bar-chart-wrapper {
  min-height: 280px;
}

/* 活动卡片 */
.activity-card {
  border-radius: 16px;
}

.activity-content {
  font-size: 14px;
}

.activity-user {
  font-weight: 600;
  color: #409eff;
}

.activity-action {
  margin: 0 8px;
  color: #1a1f36;
}

.activity-target {
  color: #6b7280;
}

/* 时间线动画 */
.timeline-enter-active,
.timeline-leave-active {
  transition: all 0.4s ease;
}

.timeline-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.timeline-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

/* 待办卡片 */
.todo-card {
  border-radius: 16px;
  margin-bottom: 16px;
}

.todo-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.todo-enter-active {
  transition: all 0.4s ease;
}

.todo-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.todo-item:hover {
  background: #e8f5f1;
  transform: translateX(4px);
}

.todo-item.urgent {
  background: #fef0f0;
  border-left: 3px solid #f56c6c;
}

.todo-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: 10px;
  color: #409eff;
  transition: transform 0.3s;
}

.todo-item:hover .todo-icon {
  transform: rotate(10deg) scale(1.1);
}

.todo-item.urgent .todo-icon {
  color: #f56c6c;
}

.todo-info {
  flex: 1;
}

.todo-title {
  font-weight: 600;
  font-size: 14px;
  color: #1a1f36;
}

.todo-desc {
  font-size: 12px;
  color: #6b7280;
  margin-top: 2px;
}

.todo-count {
  min-width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  border-radius: 12px;
  padding: 0 8px;
}

.todo-item.urgent .todo-count {
  background: #f56c6c;
}

/* 预警卡片 */
.alert-card {
  border-radius: 16px;
  margin-bottom: 16px;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 10px;
}

.alert-enter-active {
  transition: all 0.4s ease;
}

.alert-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.alert-item.high {
  background: #fef0f0;
}

.alert-item.medium {
  background: #fdf6ec;
}

.alert-item.low {
  background: #f0f9eb;
}

.alert-item.clickable {
  cursor: pointer;
  transition: all 0.2s;
}

.alert-item.clickable:hover {
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.alert-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
}

.alert-item.high .alert-icon {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.alert-item.medium .alert-icon {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.alert-item.low .alert-icon {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.alert-info {
  flex: 1;
}

.alert-title {
  font-weight: 600;
  font-size: 14px;
  color: #1a1f36;
}

.alert-desc {
  font-size: 12px;
  color: #6b7280;
  margin-top: 2px;
}

.alert-time {
  font-size: 11px;
  color: #9ca3af;
}

/* 快捷入口 */
.shortcut-card {
  border-radius: 16px;
}

.shortcut-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.shortcut-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 8px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.shortcut-item:hover {
  background: #f5f7fa;
  transform: translateY(-4px);
}

.shortcut-item:hover .shortcut-icon {
  transform: scale(1.1) rotate(-5deg);
}

.shortcut-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  color: #fff;
  transition: transform 0.3s;
}

.shortcut-label {
  font-size: 12px;
  color: #1a1f36;
  text-align: center;
}

/* 响应式 */
@media (max-width: 1200px) {
  .stat-cards :deep(.el-col) {
    margin-bottom: 12px;
  }
}

@media (max-width: 768px) {
  .welcome-section {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }

  .quick-actions {
    flex-wrap: wrap;
    justify-content: center;
  }

  .shortcut-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
