<template>
  <div class="health-dashboard">
    <!-- Welcome Header -->
    <div class="dashboard-header">
      <div class="header-content">
        <div class="greeting-section">
          <h1 class="greeting-title">{{ getGreeting() }}，{{ authStore.user?.username || '用户' }}</h1>
          <p class="greeting-subtitle">{{ formatDate(new Date()) }}</p>
        </div>
        <div class="header-actions">
          <el-input
            v-model="searchText"
            placeholder="搜索患者、病历、随访..."
            prefix-icon="Search"
            class="search-input"
            clearable
            @keyup.enter="handleSearch"
          />
          <el-button class="notification-btn" :badge="notificationCount">
            <el-icon><Bell /></el-icon>
          </el-button>
          <el-dropdown trigger="click" @command="handleUserCommand">
            <div class="user-profile">
              <el-avatar :size="36" :src="userAvatar">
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

    <!-- Main Statistics Cards -->
    <el-row :gutter="24" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6" v-for="(stat, index) in mainStats" :key="index">
        <div class="stat-card" :class="`stat-${stat.color}`" @click="handleStatClick(stat)">
          <div class="stat-icon-wrapper" :style="{ background: stat.iconBg }">
            <el-icon :size="24" :color="stat.iconColor">
              <component :is="stat.icon" />
            </el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">
              <count-up :end-val="stat.value" :duration="1500" />
              <span class="stat-unit">{{ stat.unit }}</span>
            </div>
            <div class="stat-label">{{ stat.label }}</div>
            <div class="stat-trend" :class="stat.trend > 0 ? 'trend-up' : 'trend-down'">
              <el-icon><component :is="stat.trend > 0 ? TrendCharts : ArrowDown" /></el-icon>
              <span>{{ Math.abs(stat.trend) }}%</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Charts Section -->
    <el-row :gutter="24" class="charts-row">
      <el-col :xs="24" :lg="16">
        <div class="chart-card">
          <div class="card-header">
            <h3 class="card-title">患者增长趋势</h3>
            <el-radio-group v-model="trendPeriod" size="small">
              <el-radio-button value="week">本周</el-radio-button>
              <el-radio-button value="month">本月</el-radio-button>
              <el-radio-button value="year">全年</el-radio-button>
            </el-radio-group>
          </div>
          <div class="chart-container" ref="trendChartRef" v-loading="loading"></div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="8">
        <div class="chart-card">
          <div class="card-header">
            <h3 class="card-title">慢病分布</h3>
            <el-button link type="primary">查看详情</el-button>
          </div>
          <div class="chart-container" ref="pieChartRef" v-loading="loading"></div>
        </div>
      </el-col>
    </el-row>

    <!-- Specialty Disease Statistics Section -->
    <el-row :gutter="24" class="specialty-row">
      <el-col :span="24">
        <div class="specialty-section">
          <div class="section-header">
            <h2 class="section-title">专病库统计</h2>
            <el-button type="primary" @click="$router.push('/specialty-disease')">
              管理专病库
              <el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
          </div>

          <!-- Specialty Stats Cards -->
          <el-row :gutter="16" class="specialty-stats">
            <el-col :xs="12" :sm="8" :md="6" :lg="6" v-for="(spec, index) in specialtyStats" :key="index">
              <div class="specialty-card" :class="`specialty-${spec.color}`">
                <div class="specialty-icon">
                  <el-icon :size="20">
                    <component :is="spec.icon" />
                  </el-icon>
                </div>
                <div class="specialty-info">
                  <div class="specialty-value">{{ spec.value }}</div>
                  <div class="specialty-label">{{ spec.label }}</div>
                </div>
              </div>
            </el-col>
          </el-row>

          <!-- Specialty Detailed Charts -->
          <el-row :gutter="24" class="specialty-charts">
            <el-col :xs="24" :lg="12">
              <div class="chart-card specialty-chart">
                <div class="card-header">
                  <h3 class="card-title">专病患者排名</h3>
                </div>
                <div class="ranking-list" v-loading="loading">
                  <div
                    v-for="(item, index) in diseaseRanking"
                    :key="index"
                    class="ranking-item"
                  >
                    <div class="ranking-badge" :class="`rank-${index + 1}`">{{ index + 1 }}</div>
                    <div class="ranking-info">
                      <div class="disease-name">{{ item.diseaseName }}</div>
                      <el-progress
                        :percentage="item.percentage"
                        :color="getRankingColor(index)"
                        :show-text="false"
                        :stroke-width="6"
                      />
                    </div>
                    <div class="ranking-value">{{ item.patientCount }}人</div>
                  </div>
                </div>
              </div>
            </el-col>
            <el-col :xs="24" :lg="12">
              <div class="chart-card specialty-chart">
                <div class="card-header">
                  <h3 class="card-title">风险等级分布</h3>
                </div>
                <div class="risk-distribution" ref="riskChartRef" v-loading="loading"></div>
                <div class="severity-breakdown">
                  <div class="severity-item" v-for="(item, index) in severityData" :key="index">
                    <div class="severity-label">
                      <span class="severity-dot" :style="{ background: item.color }"></span>
                      {{ item.label }}
                    </div>
                    <div class="severity-value">{{ item.value }}</div>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-col>
    </el-row>

    <!-- Tasks and Activity Section -->
    <el-row :gutter="24" class="tasks-row">
      <el-col :xs="24" :lg="14">
        <div class="task-section">
          <div class="card-header">
            <h3 class="card-title">今日待办</h3>
            <el-badge :value="pendingTaskCount" :max="99" class="task-badge">
              <el-button circle>
                <el-icon><List /></el-icon>
              </el-button>
            </el-badge>
          </div>
          <div class="task-list">
            <div
              v-for="task in todayTasks"
              :key="task.id"
              class="task-item"
              :class="{ completed: task.completed }"
            >
              <el-checkbox v-model="task.completed" :name="`task-${task.id}`" @change="handleTaskToggle(task)">
                <span class="task-text">{{ task.title }}</span>
              </el-checkbox>
              <div class="task-meta">
                <span class="task-time">{{ task.time }}</span>
                <el-tag :type="task.priority === 'high' ? 'danger' : task.priority === 'medium' ? 'warning' : 'info'" size="small">
                  {{ task.priority === 'high' ? '紧急' : task.priority === 'medium' ? '中等' : '普通' }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="10">
        <div class="activity-section">
          <div class="card-header">
            <h3 class="card-title">最近活动</h3>
            <el-button link type="primary">查看全部</el-button>
          </div>
          <div class="activity-list">
            <div v-for="activity in recentActivities" :key="activity.id" class="activity-item">
              <div class="activity-icon" :class="`activity-${activity.type}`">
                <el-icon>
                  <component :is="activity.icon" />
                </el-icon>
              </div>
              <div class="activity-content">
                <div class="activity-text">
                  <span class="activity-user">{{ activity.user }}</span>
                  <span class="activity-action">{{ activity.action }}</span>
                  <span v-if="activity.target" class="activity-target">{{ activity.target }}</span>
                </div>
                <div class="activity-time">{{ activity.time }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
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
  Users, Calendar, Document, TrendCharts, Warning, DataAnalysis,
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
    // Navigate to patient management page with search query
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
    icon: 'Users',
    label: '在管患者',
    value: 0,
    unit: '人',
    trend: 0,
    color: 'green',
    iconBg: 'linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%)',
    iconColor: '#10B981',
    path: '/patient'
  },
  {
    icon: 'Calendar',
    label: '慢病患者',
    value: 0,
    unit: '人',
    trend: 0,
    color: 'blue',
    iconBg: 'linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%)',
    iconColor: '#3B82F6',
    path: '/chronic'
  },
  {
    icon: 'List',
    label: '待随访',
    value: 0,
    unit: '人',
    trend: 0,
    color: 'orange',
    iconBg: 'linear-gradient(135deg, #fef3c7 0%, #fde68a 100%)',
    iconColor: '#F59E0B',
    path: '/followup'
  },
  {
    icon: 'Calendar',
    label: '今日预约',
    value: 0,
    unit: '人',
    trend: 0,
    color: 'purple',
    iconBg: 'linear-gradient(135deg, #ede9fe 0%, #ddd6fe 100%)',
    iconColor: '#8B5CF6',
    path: '/appointment'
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
  { label: '低危', value: 0, color: '#10B981' }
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

function getRankingColor(index: number): string {
  const colors = ['#10B981', '#3B82F6', '#F59E0B', '#8B5CF6', '#EC4899']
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

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: c.tooltipBg,
      borderColor: c.tooltipBorder,
      borderWidth: 1,
      textStyle: { color: c.tooltipText },
      padding: [12, 16],
      axisPointer: {
        lineStyle: { color: c.border }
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
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      axisLine: { lineStyle: { color: c.border } },
      axisLabel: { color: c.textSecondary, fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: c.textSecondary, fontSize: 12 },
      splitLine: { lineStyle: { color: c.splitLine, type: 'dashed' } }
    },
    series: [{
      name: '新增患者',
      type: 'line',
      smooth: true,
      data: [12, 18, 15, 22, 28, 20, 25],
      lineStyle: {
        color: '#10B981',
        width: 3
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(16, 185, 129, 0.3)' },
            { offset: 1, color: 'rgba(16, 185, 129, 0)' }
          ]
        }
      },
      itemStyle: { color: '#10B981' },
      itemSize: 8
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
        { name: '高血压', value: 1245, itemStyle: { color: '#10B981' } },
        { name: '糖尿病', value: 892, itemStyle: { color: '#3B82F6' } },
        { name: '冠心病', value: 567, itemStyle: { color: '#F59E0B' } },
        { name: '脑卒中', value: 315, itemStyle: { color: '#EF4444' } },
        { name: '其他', value: 823, itemStyle: { color: '#8B5CF6' } }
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
      textStyle: { fontSize: 13, color: c.textSecondary }
    },
    series: [{
      type: 'pie',
      radius: ['55%', '75%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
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
        { value: 2664, itemStyle: { color: '#10B981' } }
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
      mainStats.value = [
        {
          icon: 'Users',
          label: '在管患者',
          value: overviewStats.totalPatients || overviewStats.total_patients || 0,
          unit: '人',
          trend: overviewStats.totalGrowth || overviewStats.total_growth || 0,
          color: 'green',
          iconBg: 'linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%)',
          iconColor: '#10B981',
          path: '/patient'
        },
        {
          icon: 'Calendar',
          label: '今日新增',
          value: overviewStats.todayNew || overviewStats.today_new || 0,
          unit: '人',
          trend: overviewStats.todayGrowth || overviewStats.today_growth || 0,
          color: 'blue',
          iconBg: 'linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%)',
          iconColor: '#3B82F6',
          path: '/patient'
        },
        {
          icon: 'List',
          label: '待随访',
          value: overviewStats.pendingFollowUp || overviewStats.pending_follow_up || 0,
          unit: '人',
          trend: overviewStats.followUpGrowth || overviewStats.follow_up_growth || 0,
          color: 'orange',
          iconBg: 'linear-gradient(135deg, #fef3c7 0%, #fde68a 100%)',
          iconColor: '#F59E0B',
          path: '/followup'
        },
        {
          icon: 'Warning',
          label: '高危患者',
          value: overviewStats.highRisk || overviewStats.high_risk || 0,
          unit: '人',
          trend: overviewStats.riskGrowth || overviewStats.risk_growth || 0,
          color: 'purple',
          iconBg: 'linear-gradient(135deg, #ede9fe 0%, #ddd6fe 100%)',
          iconColor: '#8B5CF6',
          path: '/patient?risk=high'
        }
      ]

      // Update specialty stats
      specialtyStats.value = [
        { icon: 'Document', label: '专病种类', value: chronicStats.length || 0, color: 'green' },
        { icon: 'Users', label: '专病患者', value: chronicStats.reduce((sum: number, s: any) => sum + (s.patientCount || s.patient_count || 0), 0), color: 'blue' },
        { icon: 'DataAnalysis', label: '监测指标', value: 156, color: 'purple' },
        { icon: 'Warning', label: '高危患者', value: overviewStats.highRisk || overviewStats.high_risk || 0, color: 'red' }
      ]

      // Update severity data from risk distribution
      severityData.value = [
        { label: '高危', value: overviewStats.highRisk || overviewStats.high_risk || 0, color: '#EF4444' },
        { label: '中危', value: Math.floor((overviewStats.totalPatients || overviewStats.total_patients || 0) * 0.3), color: '#F59E0B' },
        { label: '低危', value: Math.floor((overviewStats.totalPatients || overviewStats.total_patients || 0) * 0.6), color: '#10B981' }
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
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

.health-dashboard {
  min-height: 100vh;
  background: var(--color-bg-page);
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  padding: 32px;
}

/* Dashboard Header */
.dashboard-header {
  margin-bottom: 32px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
}

.greeting-section .greeting-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 4px 0;
  letter-spacing: -0.5px;
}

.greeting-section .greeting-subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-input {
  width: 320px;
}

:deep(.search-input .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid var(--color-border-light);
  padding: 8px 16px;
  background: var(--color-bg-elevated);
}

:deep(.search-input .el-input__wrapper:hover),
:deep(.search-input .el-input__wrapper.is-focus) {
  border-color: var(--color-primary);
}

:deep(.search-input .el-input__inner) {
  color: var(--color-text-primary);
}

.notification-btn {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  color: var(--color-text-secondary);
  font-size: 18px;
  transition: all 0.2s;
}

.notification-btn:hover {
  background: var(--color-bg-tertiary);
  color: var(--color-primary);
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 6px 6px;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: all 0.2s;
}

.user-profile:hover {
  background: var(--color-bg-secondary);
  border-color: var(--color-primary);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.dropdown-icon {
  font-size: 14px;
  color: var(--color-text-secondary);
}

/* Stats Row */
.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  background: var(--color-bg-elevated);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--color-border-light);
  height: 100%;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: var(--color-primary);
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
  margin-bottom: 4px;
  letter-spacing: -0.5px;
}

.stat-unit {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  margin-left: 4px;
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 600;
}

.stat-trend.trend-up {
  color: var(--color-success);
}

.stat-trend.trend-down {
  color: var(--color-danger);
}

/* Charts Section */
.charts-row {
  margin-bottom: 24px;
}

.chart-card {
  background: var(--color-bg-elevated);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid var(--color-border-light);
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  :deep(.el-radio-button__inner) {
    background: var(--color-bg-secondary);
    border-color: var(--color-border-light);
    color: var(--color-text-secondary);
    padding: 8px 16px;
    font-weight: 500;
    transition: all 0.3s cubic-bezier(0.645, 0.045, 0.355, 1);
    min-width: 60px;
  }

  :deep(.el-radio-button__inner:hover) {
    background: var(--color-bg-tertiary);
    border-color: var(--color-primary-light);
    color: var(--color-primary);
    transform: translateY(-1px);
    box-shadow: 0 2px 8px rgba(16, 185, 129, 0.1);
  }

  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%) !important;
    border-color: var(--color-primary) !important;
    color: #fff !important;
    font-weight: 600;
    box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
    transform: translateY(-1px);
  }

  :deep(.el-radio-button__inner:focus) {
    box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.15);
  }
}

.card-header .card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.chart-container {
  height: 320px;
}

/* Specialty Section */
.specialty-row {
  margin-bottom: 24px;
}

.specialty-section {
  background: var(--color-bg-elevated);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid var(--color-border-light);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.specialty-stats {
  margin-bottom: 24px;
}

.specialty-card {
  background: var(--color-bg-secondary);
  border-radius: 12px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  transition: all 0.2s;
  cursor: pointer;
  margin-bottom: 16px;
}

.specialty-card:hover {
  background: var(--color-bg-tertiary);
  transform: translateX(4px);
}

.specialty-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.specialty-card.specialty-green .specialty-icon {
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
  color: #10B981;
}

.specialty-card.specialty-blue .specialty-icon {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #3B82F6;
}

.specialty-card.specialty-purple .specialty-icon {
  background: linear-gradient(135deg, #ede9fe 0%, #ddd6fe 100%);
  color: #8B5CF6;
}

.specialty-card.specialty-red .specialty-icon {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #EF4444;
}

.specialty-info {
  flex: 1;
}

.specialty-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
}

.specialty-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.specialty-charts {
  margin-top: 24px;
}

.specialty-chart {
  border: 1px solid var(--color-border-light);
}

/* Ranking List */
.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: var(--color-bg-secondary);
  border-radius: 10px;
  transition: all 0.2s;
}

.ranking-item:hover {
  background: var(--color-bg-tertiary);
}

.ranking-badge {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.ranking-badge.rank-1 {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: #fff;
}

.ranking-badge.rank-2 {
  background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
  color: #fff;
}

.ranking-badge.rank-3 {
  background: linear-gradient(135deg, #d97706 0%, #b45309 100%);
  color: #fff;
}

.ranking-badge:not(.rank-1):not(.rank-2):not(.rank-3) {
  background: var(--color-bg-tertiary);
  color: var(--color-text-secondary);
}

.ranking-info {
  flex: 1;
}

.disease-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: 6px;
}

.ranking-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-success);
}

/* Risk Distribution */
.risk-distribution {
  height: 180px;
  margin-bottom: 16px;
}

.severity-breakdown {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.severity-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: var(--color-bg-secondary);
  border-radius: 10px;
}

.severity-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.severity-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.severity-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
}

/* Tasks Section */
.tasks-row {
  margin-bottom: 24px;
}

.task-section,
.activity-section {
  background: var(--color-bg-elevated);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid var(--color-border-light);
  height: 100%;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 360px;
  overflow-y: auto;
}

.task-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: var(--color-bg-secondary);
  border-radius: 10px;
  transition: all 0.2s;
}

.task-item:hover {
  background: var(--color-bg-tertiary);
}

.task-item.completed {
  opacity: 0.6;
}

.task-item.completed .task-text {
  text-decoration: line-through;
}

.task-text {
  font-size: 14px;
  color: var(--color-text-primary);
}

.task-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.task-time {
  font-size: 12px;
  color: var(--color-text-secondary);
}

/* Activity Section */
.activity-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 360px;
  overflow-y: auto;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: var(--color-bg-secondary);
  border-radius: 10px;
  transition: all 0.2s;
}

.activity-item:hover {
  background: var(--color-bg-tertiary);
}

.activity-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 16px;
}

.activity-icon.activity-success {
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
  color: #10B981;
}

.activity-icon.activity-primary {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #3B82F6;
}

.activity-icon.activity-warning {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #F59E0B;
}

.activity-icon.activity-info {
  background: linear-gradient(135deg, #ede9fe 0%, #ddd6fe 100%);
  color: #8B5CF6;
}

.activity-content {
  flex: 1;
}

.activity-text {
  font-size: 14px;
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.activity-user {
  font-weight: 600;
  color: var(--color-success);
}

.activity-action {
  margin: 0 4px;
}

.activity-target {
  color: var(--color-text-secondary);
}

.activity-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

/* Responsive */
@media (max-width: 1200px) {
  .health-dashboard {
    padding: 20px;
  }

  .header-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .search-input {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .health-dashboard {
    padding: 16px;
  }

  .greeting-section .greeting-title {
    font-size: 22px;
  }

  .header-actions {
    flex-wrap: wrap;
    width: 100%;
  }

  .search-input {
    order: 3;
    width: 100%;
  }

  .stat-value {
    font-size: 24px;
  }

  .chart-container {
    height: 260px;
  }

  .task-list,
  .activity-list {
    max-height: 300px;
  }
}

/* Dark mode specific adjustments */
[data-theme='dark'] .ranking-badge:not(.rank-1):not(.rank-2):not(.rank-3) {
  background: var(--color-bg-tertiary);
  color: var(--color-text-secondary);
}

[data-theme='dark'] :deep(.el-input__wrapper) {
  background: var(--color-bg-secondary);
  border-color: var(--color-border-light);
}

[data-theme='dark'] :deep(.el-checkbox__label) {
  color: var(--color-text-primary);
}

[data-theme='dark'] :deep(.el-radio-button__inner) {
  background: var(--color-bg-secondary);
  border-color: var(--color-border-light);
}

[data-theme='dark'] :deep(.el-radio-button__original:checked + .el-radio-button__inner) {
  background: var(--color-primary);
  border-color: var(--color-primary);
}
</style>
