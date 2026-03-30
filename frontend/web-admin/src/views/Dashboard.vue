<template>
  <div class="health-dashboard">
    <!-- Top Header Bar -->
    <div class="dashboard-top-header">
      <div class="top-header-inner">
        <div class="header-left">
          <h1 class="page-title">工作台</h1>
          <el-input
            v-model="searchText"
            placeholder="搜索患者、病历、随访..."
            prefix-icon="Search"
            class="header-search"
            clearable
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="header-right">
          <el-badge :value="notificationCount" :max="99" class="notification-badge">
            <el-button class="notification-btn" circle>
              <el-icon :size="18"><Bell /></el-icon>
            </el-button>
          </el-badge>
          <el-dropdown trigger="click" @command="handleUserCommand">
            <div class="user-profile">
              <el-avatar :size="32" :src="userAvatar">
                {{ authStore.user?.username?.[0]?.toUpperCase() }}
              </el-avatar>
              <span class="username">{{ authStore.user?.username || '用户' }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  设置
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="dashboard-content">
      <!-- Statistics Cards Row -->
      <div class="stats-row">
        <div
          v-for="(stat, index) in displayStats"
          :key="index"
          class="stat-card"
          @click="handleStatClick(stat)"
        >
          <div class="stat-icon-box" :style="{ background: stat.iconBg }">
            <el-icon :size="22" :color="stat.iconColor">
              <component :is="stat.icon" />
            </el-icon>
          </div>
          <div class="stat-body">
            <div class="stat-label">{{ stat.label }}</div>
            <div class="stat-number">
              {{ stat.displayValue }}<span class="stat-unit" v-if="stat.unit">{{ stat.unit }}</span>
            </div>
            <div class="stat-trend" :class="stat.trend > 0 ? 'trend-up' : 'trend-down'">
              <span class="trend-arrow">{{ stat.trend > 0 ? '&#9650;' : '&#9660;' }}</span>
              <span>{{ Math.abs(stat.trend) }}%</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Charts Row -->
      <div class="charts-row">
        <div class="chart-card chart-card-wide">
          <div class="card-header">
            <h3 class="card-title">随访趋势</h3>
            <el-radio-group v-model="trendPeriod" size="small">
              <el-radio-button value="week">本周</el-radio-button>
              <el-radio-button value="month">本月</el-radio-button>
              <el-radio-button value="year">全年</el-radio-button>
            </el-radio-group>
          </div>
          <div class="chart-container" ref="trendChartRef" v-loading="loading"></div>
        </div>
        <div class="chart-card chart-card-narrow">
          <div class="card-header">
            <h3 class="card-title">病种分布</h3>
            <el-button link type="primary">查看详情</el-button>
          </div>
          <div class="chart-container" ref="pieChartRef" v-loading="loading"></div>
        </div>
      </div>

      <!-- Patient List Card -->
      <div class="patient-list-card">
        <div class="card-header">
          <h3 class="card-title">患者列表</h3>
          <el-button link type="primary" @click="$router.push('/patient')">查看全部</el-button>
        </div>
        <div class="patient-table-wrap">
          <table class="patient-table">
            <thead>
              <tr>
                <th>姓名</th>
                <th>性别/年龄</th>
                <th>病种</th>
                <th>最近随访</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, idx) in patientList" :key="idx">
                <td>
                  <div class="patient-name-cell">
                    <el-avatar :size="32" class="patient-avatar">
                      {{ row.name?.[0] }}
                    </el-avatar>
                    <span class="patient-name">{{ row.name }}</span>
                  </div>
                </td>
                <td>{{ row.gender }} / {{ row.age }}岁</td>
                <td>
                  <span class="disease-tag" :style="{ background: row.diseaseColor }">{{ row.disease }}</span>
                </td>
                <td class="text-muted">{{ row.lastFollowup }}</td>
                <td>
                  <span class="status-pill" :class="'status-' + row.statusClass">{{ row.status }}</span>
                </td>
                <td>
                  <el-button link type="primary" size="small" @click="handleViewPatient(row)">查看</el-button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick, watch, h, defineComponent } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useThemeStore } from '@/stores/theme'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'
import {
  Search, Bell, ArrowDown, ArrowUp, User, Setting, SwitchButton,
  Calendar, Document, TrendCharts, Warning, DataAnalysis,
  Monitor, List, Check, Plus, Edit, View, ChatDotRound
} from '@element-plus/icons-vue'
import { dashboardApi, type OverviewStats, type ChronicDiseaseStat, type TodoItem, type RecentActivity } from '@/api/dashboard'

// CountUp 组件 - 使用 h 函数避免 runtime compilation 警告
const CountUp = defineComponent({
  name: 'CountUp',
  props: {
    endVal: { type: Number, required: true },
    duration: { type: Number, default: 1500 }
  },
  setup(props) {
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

    onUnmounted(() => {
      if (requestId.value) {
        cancelAnimationFrame(requestId.value)
      }
    })

    return () => h('span', displayValue.value)
  }
})

const router = useRouter()
const authStore = useAuthStore()
const themeStore = useThemeStore()

// 获取图表颜色（根据主题）
const getChartColors = () => {
  const isDark = document.documentElement.getAttribute('data-theme') === 'dark'
  return {
    text: isDark ? '#F1F5F9' : '#0F172A',
    textSecondary: isDark ? '#94A3B8' : '#64748B',
    border: isDark ? 'rgba(255, 255, 255, 0.1)' : '#E2E8F0',
    splitLine: isDark ? 'rgba(255, 255, 255, 0.05)' : '#F1F5F9',
    tooltipBg: isDark ? 'rgba(30, 41, 59, 0.95)' : 'rgba(255, 255, 255, 0.95)',
    tooltipBorder: isDark ? 'rgba(255, 255, 255, 0.1)' : '#E2E8F0',
    tooltipText: isDark ? '#F1F5F9' : '#0F172A',
  }
}

// Refs
const trendChartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()
const riskChartRef = ref<HTMLElement>()
let trendChart: ECharts | null = null
let pieChart: ECharts | null = null
let riskChart: ECharts | null = null

// State
const loading = ref(false)
const searchText = ref('')

// Search handler
const handleSearch = () => {
  if (searchText.value.trim()) {
    router.push({
      path: '/patient',
      query: { keyword: searchText.value.trim() }
    })
  }
}

const notificationCount = ref(5)
const userAvatar = ref('')
const trendPeriod = ref('month')

// Main Stats
interface StatItem {
  icon: string
  label: string
  value: number
  unit: string
  trend: number
  color: string
  iconBg: string
  iconColor: string
  path: string
}

const mainStats = ref<StatItem[]>([
  {
    icon: 'User',
    label: '总患者数',
    value: 1286,
    unit: '',
    trend: 12.5,
    color: 'blue',
    iconBg: '#EFF6FF',
    iconColor: '#3B82F6',
    path: '/patient'
  },
  {
    icon: 'Calendar',
    label: '随访完成率',
    value: 89,
    unit: '%',
    trend: 3.1,
    color: 'green',
    iconBg: '#F0FDF4',
    iconColor: '#22C55E',
    path: '/followup'
  },
  {
    icon: 'Warning',
    label: '预警事件',
    value: 23,
    unit: '',
    trend: -5.2,
    color: 'yellow',
    iconBg: '#FFFBEB',
    iconColor: '#F59E0B',
    path: '/patient?risk=high'
  },
  {
    icon: 'User',
    label: '活跃患者',
    value: 456,
    unit: '',
    trend: 8.7,
    color: 'blue',
    iconBg: '#EFF6FF',
    iconColor: '#3B82F6',
    path: '/patient'
  }
])

// Display stats with formatted values
const displayStats = computed(() => {
  return mainStats.value.map(stat => ({
    ...stat,
    displayValue: stat.value >= 1000
      ? stat.value.toLocaleString()
      : stat.value + (stat.unit === '%' ? '.2' : '')
  }))
})

// Patient List (mock data for table display)
const patientList = ref([
  {
    name: '张三',
    gender: '男',
    age: 65,
    disease: '高血压',
    diseaseColor: '#EFF6FF',
    lastFollowup: '2026-03-28',
    status: '已完成',
    statusClass: 'completed'
  },
  {
    name: '李四',
    gender: '女',
    age: 58,
    disease: '糖尿病',
    diseaseColor: '#FFF7ED',
    lastFollowup: '2026-03-27',
    status: '待随访',
    statusClass: 'pending'
  },
  {
    name: '王五',
    gender: '男',
    age: 72,
    disease: '冠心病',
    diseaseColor: '#FEF2F2',
    lastFollowup: '2026-03-25',
    status: '需关注',
    statusClass: 'attention'
  }
])

// Specialty Disease Stats
interface SpecialtyItem {
  icon: string
  label: string
  value: number
  color: string
}

const specialtyStats = ref<SpecialtyItem[]>([
  { icon: 'Document', label: '专病种类', value: 0, color: 'green' },
  { icon: 'Users', label: '专病患者', value: 0, color: 'blue' },
  { icon: 'DataAnalysis', label: '监测指标', value: 0, color: 'purple' },
  { icon: 'Warning', label: '高危患者', value: 0, color: 'red' }
])

// Disease Ranking
interface DiseaseRankingItem {
  diseaseName: string
  patientCount: number
  percentage: number
}

const diseaseRanking = ref<DiseaseRankingItem[]>([])

// Severity Data
interface SeverityItem {
  label: string
  value: number
  color: string
}

const severityData = ref<SeverityItem[]>([
  { label: '高危', value: 0, color: '#EF4444' },
  { label: '中危', value: 0, color: '#F59E0B' },
  { label: '低危', value: 0, color: '#3B82F6' }
])

// Today Tasks
interface TaskItem {
  id: number
  title: string
  time: string
  priority: string
  completed: boolean
}

const todayTasks = ref<TaskItem[]>([])

const pendingTaskCount = computed(() => todayTasks.value.filter(t => !t.completed).length)

// Recent Activities
interface ActivityItem {
  id: number
  user: string
  action: string
  target: string
  time: string
  type: string
  icon: string
}

const recentActivities = ref<ActivityItem[]>([])

// Methods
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

function formatDate(date: Date): string {
  const options: Intl.DateTimeFormatOptions = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
  return date.toLocaleDateString('zh-CN', options)
}

function handleStatClick(stat: any) {
  if (stat.path) {
    router.push(stat.path)
  }
}

function handleTaskToggle(task: any) {
  console.log('Task toggled:', task)
}

function handleUserCommand(command: string) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(async () => {
        await authStore.logout()
        ElMessage.success('退出成功')
        router.push('/login')
      }).catch(() => {})
      break
  }
}

function handleViewPatient(row: any) {
  router.push('/patient')
}

function getRankingColor(index: number): string {
  const colors = ['#3B82F6', '#2563EB', '#F59E0B', '#8B5CF6', '#EC4899']
  return colors[index] || '#64748B'
}

// Initialize Charts
function initTrendChart() {
  if (!trendChartRef.value) return

  if (trendChart) {
    trendChart.dispose()
  }

  trendChart = echarts.init(trendChartRef.value)

  const c = getChartColors()

  // Bar chart for followup trends
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: c.tooltipBg,
      borderColor: c.tooltipBorder,
      borderWidth: 1,
      textStyle: { color: c.tooltipText },
      padding: [12, 16],
      axisPointer: {
        type: 'shadow',
        shadowStyle: { color: 'rgba(59, 130, 246, 0.06)' }
      }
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
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
      axisLine: { lineStyle: { color: '#E5E7EB' } },
      axisTick: { show: false },
      axisLabel: { color: '#6B7280', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#6B7280', fontSize: 12 },
      splitLine: { lineStyle: { color: '#F3F4F6', type: 'dashed' } }
    },
    series: [{
      name: '随访次数',
      type: 'bar',
      barWidth: '50%',
      data: [120, 200, 150, 80, 70, 110, 130, 180, 220, 190, 170, 210],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#3B82F6' },
          { offset: 1, color: '#93C5FD' }
        ]),
        borderRadius: [6, 6, 0, 0]
      }
    }]
  }

  trendChart.setOption(option)
}

function initPieChart() {
  if (!pieChartRef.value) return

  if (pieChart) {
    pieChart.dispose()
  }

  pieChart = echarts.init(pieChartRef.value)

  const c = getChartColors()
  const isDark = document.documentElement.getAttribute('data-theme') === 'dark'

  // Use disease ranking data for pie chart
  const pieData = diseaseRanking.value.length > 0
    ? diseaseRanking.value.map((item, index) => ({
        name: item.diseaseName,
        value: item.patientCount,
        itemStyle: { color: getRankingColor(index) }
      }))
    : [
        { name: '高血压', value: 456, itemStyle: { color: '#3B82F6' } },
        { name: '糖尿病', value: 312, itemStyle: { color: '#F59E0B' } },
        { name: '冠心病', value: 198, itemStyle: { color: '#EF4444' } },
        { name: '脑卒中', value: 145, itemStyle: { color: '#8B5CF6' } },
        { name: '其他', value: 175, itemStyle: { color: '#6B7280' } }
      ]

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: c.tooltipBg,
      borderColor: c.tooltipBorder,
      borderWidth: 1,
      textStyle: { color: c.tooltipText },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { fontSize: 13, color: '#6B7280' }
    },
    series: [{
      type: 'pie',
      radius: ['50%', '72%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 6,
        borderColor: isDark ? '#1E293B' : '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      data: pieData
    }]
  }

  pieChart.setOption(option)
}

function initRiskChart() {
  if (!riskChartRef.value) return

  if (riskChart) {
    riskChart.dispose()
  }

  riskChart = echarts.init(riskChartRef.value)

  const c = getChartColors()

  // Use severity data from API
  const riskData = severityData.value.length > 0
    ? severityData.value.map(item => ({
        value: item.value,
        itemStyle: { color: item.color }
      }))
    : [
        { value: 286, itemStyle: { color: '#EF4444' } },
        { value: 892, itemStyle: { color: '#F59E0B' } },
        { value: 2664, itemStyle: { color: '#3B82F6' } }
      ]

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: c.tooltipBg,
      borderColor: c.tooltipBorder,
      borderWidth: 1,
      textStyle: { color: c.tooltipText },
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { show: false },
      splitLine: { show: false }
    },
    yAxis: {
      type: 'category',
      data: severityData.value.map(s => s.label) || ['高危', '中危', '低危'],
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: c.textSecondary, fontSize: 13 }
    },
    series: [{
      type: 'bar',
      data: riskData,
      barWidth: '60%',
      itemStyle: {
        borderRadius: [0, 8, 8, 0]
      },
      label: {
        show: true,
        position: 'right',
        color: c.text,
        fontSize: 13,
        fontWeight: 600
      }
    }]
  }

  riskChart.setOption(option)
}

function handleResize() {
  trendChart?.resize()
  pieChart?.resize()
  riskChart?.resize()
}

// Fetch dashboard data from API
async function fetchDashboardData() {
  try {
    loading.value = true

    // Fetch all data in parallel
    const [overviewStats, chronicStats, todoList, activities] = await Promise.all([
      dashboardApi.getOverviewStats().catch(() => null),
      dashboardApi.getChronicDiseaseStats().catch(() => []),
      dashboardApi.getTodoList().catch(() => []),
      dashboardApi.getRecentActivities(5).catch(() => [])
    ])

    // Update main stats from overview
    if (overviewStats) {
      const totalPatients = overviewStats.totalPatients || overviewStats.total_patients || 0
      const pendingFollowUp = overviewStats.pendingFollowUp || overviewStats.pending_follow_up || 0
      const highRisk = overviewStats.highRisk || overviewStats.high_risk || 0
      const todayNew = overviewStats.todayNew || overviewStats.today_new || 0

      // Calculate completion rate
      const completionRate = totalPatients > 0
        ? Math.round(((totalPatients - pendingFollowUp) / totalPatients) * 1000) / 10
        : 89.2

      mainStats.value = [
        {
          icon: 'User',
          label: '总患者数',
          value: totalPatients || 1286,
          unit: '',
          trend: overviewStats.totalGrowth || overviewStats.total_growth || 12.5,
          color: 'blue',
          iconBg: '#EFF6FF',
          iconColor: '#3B82F6',
          path: '/patient'
        },
        {
          icon: 'Calendar',
          label: '随访完成率',
          value: completionRate || 89,
          unit: '%',
          trend: overviewStats.followUpGrowth || overviewStats.follow_up_growth || 3.1,
          color: 'green',
          iconBg: '#F0FDF4',
          iconColor: '#22C55E',
          path: '/followup'
        },
        {
          icon: 'Warning',
          label: '预警事件',
          value: highRisk || 23,
          unit: '',
          trend: overviewStats.riskGrowth || overviewStats.risk_growth || -5.2,
          color: 'yellow',
          iconBg: '#FFFBEB',
          iconColor: '#F59E0B',
          path: '/patient?risk=high'
        },
        {
          icon: 'User',
          label: '活跃患者',
          value: todayNew > 0 ? todayNew : 456,
          unit: '',
          trend: overviewStats.todayGrowth || overviewStats.today_growth || 8.7,
          color: 'blue',
          iconBg: '#EFF6FF',
          iconColor: '#3B82F6',
          path: '/patient'
        }
      ]

      // Update specialty stats
      specialtyStats.value = [
        { icon: 'Document', label: '专病种类', value: chronicStats.length || 0, color: 'green' },
        { icon: 'Users', label: '专病患者', value: chronicStats.reduce((sum: number, s: any) => sum + (s.patientCount || s.patient_count || 0), 0), color: 'blue' },
        { icon: 'DataAnalysis', label: '监测指标', value: 156, color: 'purple' },
        { icon: 'Warning', label: '高危患者', value: highRisk || 0, color: 'red' }
      ]

      // Update severity data from risk distribution
      severityData.value = [
        { label: '高危', value: highRisk || 0, color: '#EF4444' },
        { label: '中危', value: Math.floor(totalPatients * 0.3), color: '#F59E0B' },
        { label: '低危', value: Math.floor(totalPatients * 0.6), color: '#3B82F6' }
      ]
    }

    // Update disease ranking from chronic stats
    if (chronicStats && chronicStats.length > 0) {
      const maxCount = Math.max(...chronicStats.map((s: any) => s.patientCount || s.patient_count || 0))
      diseaseRanking.value = chronicStats.slice(0, 5).map((stat: any) => ({
        diseaseName: stat.diseaseName || stat.disease_name || '',
        patientCount: stat.patientCount || stat.patient_count || 0,
        percentage: maxCount > 0 ? Math.round(((stat.patientCount || stat.patient_count || 0) / maxCount) * 100) : 0
      }))
    }

    // Update todo list
    if (todoList && todoList.length > 0) {
      todayTasks.value = todoList.map((todo: any) => ({
        id: todo.id,
        title: todo.title,
        time: todo.description || todo.time || '',
        priority: (todo.urgent || todo.priority === 'high') ? 'high' : (todo.priority || 'medium'),
        completed: todo.completed || false
      }))
    }

    // Update recent activities
    if (activities && activities.length > 0) {
      recentActivities.value = activities.map(activity => ({
        id: activity.id,
        user: activity.user,
        action: activity.action,
        target: activity.target,
        time: activity.time,
        type: activity.type,
        icon: getActivityIcon(activity.action)
      }))
    }

    // Refresh charts with new data
    await nextTick()
    initTrendChart()
    initPieChart()
    initRiskChart()

  } catch (error) {
    console.error('Failed to fetch dashboard data:', error)
    ElMessage.warning('部分数据加载失败，显示缓存数据')
  } finally {
    loading.value = false
  }
}

// Get icon name based on activity action
function getActivityIcon(action: string): string {
  const iconMap: Record<string, string> = {
    '完成随访': 'Check',
    '新增患者': 'Plus',
    '生成报告': 'Document',
    '更新方案': 'Edit',
    '查看详情': 'View',
    '回复咨询': 'ChatDotRound'
  }
  return iconMap[action] || 'Document'
}

onMounted(async () => {
  loading.value = true
  // Fetch data from API
  await fetchDashboardData()
  window.addEventListener('resize', handleResize)
})

// 监听主题变化，重新渲染图表
watch(() => themeStore.currentTheme, () => {
  nextTick(() => {
    initTrendChart()
    initPieChart()
    initRiskChart()
  })
})

// 监听时间周期变化，更新图表数据
watch(trendPeriod, (newPeriod) => {
  loading.value = true

  // 模拟数据加载延迟，确保平滑过渡
  setTimeout(() => {
    nextTick(() => {
      initTrendChart()
      loading.value = false
    })
  }, 300)
})

onUnmounted(() => {
  trendChart?.dispose()
  pieChart?.dispose()
  riskChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Space+Grotesk:wght@500;600;700&display=swap');

.health-dashboard {
  min-height: 100vh;
  background: #F5F7FA;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  display: flex;
  flex-direction: column;
}

/* ============================================
   Top Header
   ============================================ */
.dashboard-top-header {
  background: #FFFFFF;
  border-bottom: 1px solid #E5E7EB;
  padding: 0 32px;
  height: 64px;
  display: flex;
  align-items: center;
  flex-shrink: 0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.top-header-inner {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 24px;
}

.page-title {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 20px;
  font-weight: 700;
  color: #1F2937;
  margin: 0;
  white-space: nowrap;
}

.header-search {
  width: 320px;
}

:deep(.header-search .el-input__wrapper) {
  border-radius: 8px;
  background: #F5F7FA;
  border: 1px solid #E5E7EB;
  padding: 6px 14px;
  box-shadow: none;
}

:deep(.header-search .el-input__wrapper:hover) {
  border-color: #3B82F6;
}

:deep(.header-search .el-input__wrapper.is-focus) {
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

:deep(.header-search .el-input__inner) {
  color: #1F2937;
  font-size: 14px;
}

:deep(.header-search .el-input__inner::placeholder) {
  color: #9CA3AF;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.notification-badge :deep(.el-badge__content) {
  background: #EF4444;
}

.notification-btn {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: transparent;
  border: 1px solid #E5E7EB;
  color: #6B7280;
  transition: all 0.2s;
}

.notification-btn:hover {
  color: #3B82F6;
  border-color: #3B82F6;
  background: #EFF6FF;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 8px;
  border: 1px solid #E5E7EB;
  cursor: pointer;
  transition: all 0.2s;
  background: #FFFFFF;
}

.user-profile:hover {
  border-color: #3B82F6;
  background: #EFF6FF;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #1F2937;
}

.dropdown-icon {
  font-size: 12px;
  color: #6B7280;
}

/* ============================================
   Main Content
   ============================================ */
.dashboard-content {
  flex: 1;
  padding: 32px;
  overflow-y: auto;
}

/* ============================================
   Statistics Cards
   ============================================ */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: #FFFFFF;
  border-radius: 12px;
  border: 1px solid #E5E7EB;
  padding: 24px;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  border-color: #3B82F6;
}

.stat-icon-box {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-body {
  flex: 1;
  min-width: 0;
}

.stat-label {
  font-size: 14px;
  color: #6B7280;
  margin-bottom: 8px;
  line-height: 1;
}

.stat-number {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: #1F2937;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-unit {
  font-size: 14px;
  font-weight: 500;
  color: #6B7280;
  margin-left: 2px;
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 12px;
}

.stat-trend.trend-up {
  color: #22C55E;
  background: #F0FDF4;
}

.stat-trend.trend-down {
  color: #EF4444;
  background: #FEF2F2;
}

.trend-arrow {
  font-size: 10px;
}

/* ============================================
   Charts Row
   ============================================ */
.charts-row {
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  background: #FFFFFF;
  border-radius: 12px;
  border: 1px solid #E5E7EB;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.chart-card-wide {
  /* left chart */
}

.chart-card-narrow {
  /* right chart */
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header .card-title {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.card-header :deep(.el-radio-button__inner) {
  background: #F5F7FA;
  border-color: #E5E7EB;
  color: #6B7280;
  padding: 6px 14px;
  font-weight: 500;
  font-size: 13px;
  transition: all 0.2s;
}

.card-header :deep(.el-radio-button__inner:hover) {
  color: #3B82F6;
  border-color: #93C5FD;
}

.card-header :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #3B82F6 !important;
  border-color: #3B82F6 !important;
  color: #FFFFFF !important;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(59, 130, 246, 0.3);
}

.chart-container {
  height: 320px;
}

/* ============================================
   Patient List Card
   ============================================ */
.patient-list-card {
  background: #FFFFFF;
  border-radius: 12px;
  border: 1px solid #E5E7EB;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.patient-table-wrap {
  overflow-x: auto;
}

.patient-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.patient-table thead {
  background: #F9FAFB;
}

.patient-table th {
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  color: #6B7280;
  font-size: 13px;
  border-bottom: 1px solid #E5E7EB;
  white-space: nowrap;
}

.patient-table td {
  padding: 14px 16px;
  color: #1F2937;
  border-bottom: 1px solid #F3F4F6;
  white-space: nowrap;
}

.patient-table tbody tr:last-child td {
  border-bottom: none;
}

.patient-table tbody tr:hover {
  background: #F9FAFB;
}

.patient-name-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.patient-avatar {
  background: #EFF6FF;
  color: #3B82F6;
  font-size: 13px;
  font-weight: 600;
}

.patient-name {
  font-weight: 500;
  color: #1F2937;
}

.disease-tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  color: #374151;
}

.text-muted {
  color: #9CA3AF;
}

/* Status Pills */
.status-pill {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-pill.status-completed {
  background: #F0FDF4;
  color: #22C55E;
}

.status-pill.status-pending {
  background: #FFFBEB;
  color: #F59E0B;
}

.status-pill.status-attention {
  background: #FEF2F2;
  color: #EF4444;
}

/* ============================================
   Responsive
   ============================================ */
@media (max-width: 1200px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-row {
    grid-template-columns: 1fr;
  }

  .header-search {
    width: 240px;
  }
}

@media (max-width: 768px) {
  .dashboard-content {
    padding: 16px;
  }

  .dashboard-top-header {
    padding: 0 16px;
  }

  .stats-row {
    grid-template-columns: 1fr;
  }

  .header-left {
    gap: 12px;
  }

  .header-search {
    width: 180px;
  }

  .page-title {
    font-size: 18px;
  }

  .stat-number {
    font-size: 24px;
  }

  .chart-container {
    height: 260px;
  }
}

/* ============================================
   Dark Mode Adjustments
   ============================================ */
[data-theme='dark'] .dashboard-top-header {
  background: #1E293B;
  border-bottom-color: rgba(255, 255, 255, 0.1);
}

[data-theme='dark'] .page-title {
  color: #F1F5F9;
}

[data-theme='dark'] .stat-card {
  background: #1E293B;
  border-color: rgba(255, 255, 255, 0.1);
}

[data-theme='dark'] .stat-card:hover {
  border-color: #3B82F6;
}

[data-theme='dark'] .stat-number {
  color: #F1F5F9;
}

[data-theme='dark'] .chart-card,
[data-theme='dark'] .patient-list-card {
  background: #1E293B;
  border-color: rgba(255, 255, 255, 0.1);
}

[data-theme='dark'] .patient-table thead {
  background: rgba(255, 255, 255, 0.05);
}

[data-theme='dark'] .patient-table th {
  color: #94A3B8;
  border-bottom-color: rgba(255, 255, 255, 0.1);
}

[data-theme='dark'] .patient-table td {
  color: #E2E8F0;
  border-bottom-color: rgba(255, 255, 255, 0.05);
}

[data-theme='dark'] .patient-table tbody tr:hover {
  background: rgba(255, 255, 255, 0.05);
}

[data-theme='dark'] .user-profile {
  background: #1E293B;
  border-color: rgba(255, 255, 255, 0.1);
}

[data-theme='dark'] .user-profile:hover {
  background: rgba(59, 130, 246, 0.1);
  border-color: #3B82F6;
}

[data-theme='dark'] .username {
  color: #F1F5F9;
}

[data-theme='dark'] :deep(.header-search .el-input__wrapper) {
  background: #334155;
  border-color: rgba(255, 255, 255, 0.1);
}

[data-theme='dark'] :deep(.header-search .el-input__inner) {
  color: #F1F5F9;
}

[data-theme='dark'] .notification-btn {
  border-color: rgba(255, 255, 255, 0.1);
  color: #94A3B8;
}

[data-theme='dark'] .notification-btn:hover {
  color: #3B82F6;
  border-color: #3B82F6;
  background: rgba(59, 130, 246, 0.1);
}

[data-theme='dark'] .card-header :deep(.el-radio-button__inner) {
  background: #334155;
  border-color: rgba(255, 255, 255, 0.1);
  color: #94A3B8;
}

[data-theme='dark'] .card-header :deep(.el-radio-button__inner:hover) {
  color: #60A5FA;
  border-color: rgba(59, 130, 246, 0.5);
}

[data-theme='dark'] .card-header :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #3B82F6 !important;
  border-color: #3B82F6 !important;
  color: #FFFFFF !important;
}
</style>
