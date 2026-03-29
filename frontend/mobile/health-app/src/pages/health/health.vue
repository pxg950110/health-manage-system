<template>
  <view class="health-page">
    <!-- 标签页切换 -->
    <view class="tabs">
      <view
        class="tab-item"
        :class="{ active: activeTab === index }"
        v-for="(tab, index) in tabs"
        :key="index"
        @click="switchTab(index)"
      >
        {{ tab }}
      </view>
      <view class="tab-indicator" :style="{ left: indicatorLeft }"></view>
    </view>

    <!-- 内容区域 -->
    <swiper class="health-swiper" :current="activeTab" @change="onSwiperChange">
      <!-- 健康记录 -->
      <swiper-item>
        <scroll-view class="tab-content" scroll-y>
          <!-- 健康指标卡片 -->
          <view class="indicators-card">
            <!-- 血压卡片 -->
            <view class="indicator-item">
              <view class="indicator-header">
                <text class="label">血压</text>
                <text class="value">{{ latestBP || '--/--' }}</text>
              </view>
              <view class="indicator-chart">
                <view class="date-range-selector">
                  <view
                    class="range-item"
                    :class="{ active: bpDateRange === item.value }"
                    v-for="item in dateRangeOptions"
                    :key="item.value"
                    @click="bpDateRange = item.value; updateBPChartData()"
                  >
                    {{ item.label }}
                  </view>
                </view>
                <HealthChart
                  type="line"
                  :chart-data="bpChartData"
                  :chart-opts="bpChartOpts"
                  :height="300"
                  :loading="chartLoading"
                  canvas-id="bpChart"
                />
              </view>
            </view>

            <!-- 血糖卡片 -->
            <view class="indicator-item">
              <view class="indicator-header">
                <text class="label">血糖</text>
                <text class="value">{{ latestBS || '--' }} mmol/L</text>
              </view>
              <view class="indicator-chart">
                <view class="date-range-selector">
                  <view
                    class="range-item"
                    :class="{ active: bsDateRange === item.value }"
                    v-for="item in dateRangeOptions"
                    :key="item.value"
                    @click="bsDateRange = item.value; updateBSChartData()"
                  >
                    {{ item.label }}
                  </view>
                </view>
                <HealthChart
                  type="line"
                  :chart-data="bsChartData"
                  :chart-opts="bsChartOpts"
                  :height="300"
                  :loading="chartLoading"
                  canvas-id="bsChart"
                />
              </view>
            </view>

            <!-- 体重卡片 -->
            <view class="indicator-item">
              <view class="indicator-header">
                <text class="label">体重</text>
                <text class="value">{{ latestWeight || '--' }} kg</text>
              </view>
              <view class="indicator-chart">
                <view class="date-range-selector">
                  <view
                    class="range-item"
                    :class="{ active: weightDateRange === item.value }"
                    v-for="item in dateRangeOptions"
                    :key="item.value"
                    @click="weightDateRange = item.value; updateWeightChartData()"
                  >
                    {{ item.label }}
                  </view>
                </view>
                <HealthChart
                  type="line"
                  :chart-data="weightChartData"
                  :chart-opts="weightChartOpts"
                  :height="300"
                  :loading="chartLoading"
                  canvas-id="weightChart"
                />
              </view>
            </view>
          </view>

          <!-- 记录列表 -->
          <view class="records-section">
            <view class="section-header">
              <text class="title">最近记录</text>
              <text class="add-btn" @click="showRecordMenu">+ 记录</text>
            </view>
            <view class="records-list">
              <view
                class="record-item"
                v-for="item in recentRecords"
                :key="item.id"
                @click="viewRecordDetail(item)"
              >
                <view class="record-icon" :class="item.type">
                  <text class="icon" :class="'icon-' + item.type"></text>
                </view>
                <view class="record-content">
                  <view class="record-title">{{ item.title }}</view>
                  <view class="record-value">{{ item.value }}</view>
                </view>
                <view class="record-time">{{ item.time }}</view>
              </view>
            </view>
          </view>
        </scroll-view>
      </swiper-item>

      <!-- 检查报告 -->
      <swiper-item>
        <scroll-view class="tab-content" scroll-y>
          <!-- 报告类型筛选 -->
          <view class="report-filter">
            <view
              class="filter-item"
              :class="{ active: reportFilter === item.value }"
              v-for="item in reportTypes"
              :key="item.value"
              @click="filterReport(item.value)"
            >
              {{ item.label }}
            </view>
          </view>

          <!-- 报告列表 -->
          <view class="report-list">
            <view
              class="report-item"
              v-for="item in reportList"
              :key="item.id"
              @click="viewReport(item)"
            >
              <view class="report-icon" :class="item.type">
                <text class="icon" :class="'icon-' + item.type"></text>
              </view>
              <view class="report-content">
                <view class="report-title">{{ item.title }}</view>
                <view class="report-dept">{{ item.department }}</view>
                <view class="report-time">{{ item.reportDate }}</view>
              </view>
              <view class="report-status" :class="item.status">
                {{ item.statusText }}
              </view>
            </view>
          </view>
        </scroll-view>
      </swiper-item>

      <!-- 诊断记录 -->
      <swiper-item>
        <scroll-view class="tab-content" scroll-y>
          <view class="diagnosis-timeline">
            <view
              class="diagnosis-item"
              v-for="item in diagnosisList"
              :key="item.id"
            >
              <view class="diagnosis-dot"></view>
              <view class="diagnosis-content">
                <view class="diagnosis-date">{{ item.visitDate }}</view>
                <view class="diagnosis-name">{{ item.diagnosis }}</view>
                <view class="diagnosis-dept">就诊科室: {{ item.department }}</view>
                <view class="diagnosis-doctor">接诊医生: {{ item.doctor }}</view>
              </view>
            </view>
          </view>
        </scroll-view>
      </swiper-item>
    </swiper>

    <!-- 记录菜单弹窗 -->
    <uni-popup ref="recordMenu" type="bottom">
      <view class="record-menu">
        <view class="menu-title">选择记录类型</view>
        <view class="menu-list">
          <view class="menu-item" @click="goToRecord('bp')">
            <text class="icon icon-bp"></text>
            <text>血压</text>
          </view>
          <view class="menu-item" @click="goToRecord('bs')">
            <text class="icon icon-bs"></text>
            <text>血糖</text>
          </view>
          <view class="menu-item" @click="goToRecord('weight')">
            <text class="icon icon-weight"></text>
            <text>体重</text>
          </view>
          <view class="menu-item" @click="goToRecord('hr')">
            <text class="icon icon-hr"></text>
            <text>心率</text>
          </view>
        </view>
        <view class="menu-cancel" @click="closeRecordMenu">取消</view>
      </view>
    </uni-popup>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'
import HealthChart from '@/components/health-chart.vue'

// 标签页
const tabs = ['健康记录', '检查报告', '诊断记录']
const activeTab = ref(0)
const indicatorLeft = ref('0%')

// 健康数据
const latestBP = ref('')
const latestBS = ref('')
const latestWeight = ref('')
const recentRecords = ref([])

// 图表加载状态
const chartLoading = ref(false)

// 日期范围选择器
const dateRangeOptions = [
  { label: '7天', value: 7 },
  { label: '30天', value: 30 },
  { label: '90天', value: 90 }
]
const bpDateRange = ref(7)
const bsDateRange = ref(7)
const weightDateRange = ref(7)

// 图表数据
const bpChartData = ref({ categories: [], series: [] })
const bsChartData = ref({ categories: [], series: [] })
const weightChartData = ref({ categories: [], series: [] })

// 图表配置
const bpChartOpts = {
  color: ['#FF6B6B', '#4F95FF'],
  padding: [15, 15, 0, 15],
  enableScroll: false,
  legend: { show: true, position: 'top', lineHeight: 20, fontSize: 11 },
  xAxis: { disableGrid: true, fontSize: 10, fontColor: '#999' },
  yAxis: { gridType: 'dash', dashLength: 2, fontSize: 10, fontColor: '#999' },
  dataLabel: false,
  dataPointShape: true,
  dataPointShapeType: 'solid'
}

const bsChartOpts = {
  color: ['#52C41A'],
  padding: [15, 15, 0, 15],
  enableScroll: false,
  legend: { show: false },
  xAxis: { disableGrid: true, fontSize: 10, fontColor: '#999' },
  yAxis: { gridType: 'dash', dashLength: 2, fontSize: 10, fontColor: '#999' },
  dataLabel: false,
  dataPointShape: true,
  dataPointShapeType: 'solid'
}

const weightChartOpts = {
  color: ['#4F95FF'],
  padding: [15, 15, 0, 15],
  enableScroll: false,
  legend: { show: false },
  xAxis: { disableGrid: true, fontSize: 10, fontColor: '#999' },
  yAxis: { gridType: 'dash', dashLength: 2, fontSize: 10, fontColor: '#999' },
  dataLabel: false,
  dataPointShape: true,
  dataPointShapeType: 'solid'
}

const bpChartOpts = {
  color: ['#FF4D4F'],
  padding: [10, 10, 0, 10],
  enableScroll: false,
  legend: {},
  xAxis: { disableGrid: true },
  yAxis: { gridType: 'dash', dashLength: 2 }
}

const bsChartOpts = {
  color: ['#52C41A'],
  padding: [10, 10, 0, 10],
  enableScroll: false,
  xAxis: { disableGrid: true }
}

const weightChartOpts = {
  color: ['#4F95FF'],
  padding: [10, 10, 0, 10],
  enableScroll: false,
  xAxis: { disableGrid: true }
}

// 报告相关
const reportFilter = ref('all')
const reportTypes = [
  { label: '全部', value: 'all' },
  { label: '检验', value: 'lab' },
  { label: '检查', value: 'exam' }
]
const reportList = ref([])

// 诊断记录
const diagnosisList = ref([])

// 弹窗引用
const recordMenu = ref(null)

// 切换标签
const switchTab = (index) => {
  activeTab.value = index
}

const onSwiperChange = (e) => {
  activeTab.value = e.detail.current
  updateIndicator()
}

const updateIndicator = () => {
  indicatorLeft.value = `${activeTab.value * 33.33}%`
}

// 生成模拟趋势数据
const generateMockTrendData = (days, type) => {
  const categories = []
  const today = new Date()

  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    categories.push(`${date.getMonth() + 1}/${date.getDate()}`)
  }

  let series = []

  if (type === 'bp') {
    // 血压双线图
    const systolicData = []
    const diastolicData = []
    let sysBase = 120
    let diaBase = 80

    for (let i = 0; i < days; i++) {
      sysBase += Math.floor(Math.random() * 10) - 5
      diaBase += Math.floor(Math.random() * 6) - 3
      systolicData.push(Math.max(100, Math.min(160, sysBase)))
      diastolicData.push(Math.max(60, Math.min(100, diaBase)))
    }

    series = [
      { name: '收缩压', data: systolicData },
      { name: '舒张压', data: diastolicData }
    ]
  } else if (type === 'bs') {
    // 血糖单线图
    const data = []
    let base = 6.5

    for (let i = 0; i < days; i++) {
      base += (Math.random() - 0.5) * 2
      data.push(Number(Math.max(4, Math.min(12, base)).toFixed(1)))
    }

    series = [{ name: '血糖', data }]
  } else if (type === 'weight') {
    // 体重单线图
    const data = []
    let base = 68

    for (let i = 0; i < days; i++) {
      base += (Math.random() - 0.5) * 1
      data.push(Number(Math.max(60, Math.min(80, base)).toFixed(1)))
    }

    series = [{ name: '体重', data }]
  }

  return { categories, series }
}

// 更新图表数据（切换日期范围）
const updateBPChartData = () => {
  const mockData = generateMockTrendData(bpDateRange.value, 'bp')
  bpChartData.value = mockData
}

const updateBSChartData = () => {
  const mockData = generateMockTrendData(bsDateRange.value, 'bs')
  bsChartData.value = mockData
}

const updateWeightChartData = () => {
  const mockData = generateMockTrendData(weightDateRange.value, 'weight')
  weightChartData.value = mockData
}

// 加载健康记录数据
const loadHealthRecords = async () => {
  try {
    chartLoading.value = true

    // 使用模拟数据生成图表
    updateBPChartData()
    updateBSChartData()
    updateWeightChartData()

    // 尝试从API获取最新值
    const [bpData, bsData, weightData] = await Promise.all([
      api.patient.getBloodPressureRecords({ limit: 1 }).catch(() => null),
      api.patient.getBloodSugarRecords({ limit: 1 }).catch(() => null),
      api.patient.getWeightRecords({ limit: 1 }).catch(() => null)
    ])

    if (bpData?.length) {
      latestBP.value = `${bpData[0].systolic}/${bpData[0].diastolic}`
    }
    if (bsData?.length) {
      latestBS.value = bsData[0].value
    }
    if (weightData?.length) {
      latestWeight.value = weightData[0].value
    }

    // 合并最近记录
    recentRecords.value = [
      ...(bpData?.slice(0, 3).map(d => ({
        id: d.id,
        type: 'bp',
        title: '血压测量',
        value: `${d.systolic}/${d.diastolic} mmHg`,
        time: d.date
      })) || []),
      ...(bsData?.slice(0, 3).map(d => ({
        id: d.id,
        type: 'bs',
        title: '血糖测量',
        value: `${d.value} mmol/L`,
        time: d.date
      })) || []),
      ...(weightData?.slice(0, 3).map(d => ({
        id: d.id,
        type: 'weight',
        title: '体重测量',
        value: `${d.value} kg`,
        time: d.date
      })) || [])
    ].sort((a, b) => new Date(b.time) - new Date(a.time)).slice(0, 10)
  } catch (error) {
    console.error('Load health records error:', error)
  } finally {
    chartLoading.value = false
  }
}

// 加载报告数据
const loadReports = async () => {
  try {
    const [labReports, examReports] = await Promise.all([
      api.cdr.getLabReports({ limit: 20 }),
      api.cdr.getExamReports({ limit: 20 })
    ])

    const reports = []
    if (labReports?.list) {
      reports.push(...labReports.list.map(r => ({
        id: r.id,
        type: 'lab',
        title: r.reportName || '检验报告',
        department: r.deptName,
        reportDate: r.reportDate,
        status: r.status,
        statusText: r.status === 'completed' ? '已完成' : '进行中'
      })))
    }
    if (examReports?.list) {
      reports.push(...examReports.list.map(r => ({
        id: r.id,
        type: 'exam',
        title: r.examName || '检查报告',
        department: r.deptName,
        reportDate: r.reportDate,
        status: r.status,
        statusText: r.status === 'completed' ? '已完成' : '进行中'
      })))
    }

    reportList.value = reports.sort((a, b) => new Date(b.reportDate) - new Date(a.reportDate))
  } catch (error) {
    console.error('Load reports error:', error)
  }
}

// 加载诊断记录
const loadDiagnosis = async () => {
  try {
    const data = await api.cdr.getDiagnoses({ limit: 50 })
    if (data?.list) {
      diagnosisList.value = data.list.map(d => ({
        id: d.id,
        visitDate: d.visitDate,
        diagnosis: d.diagnosis,
        department: d.deptName,
        doctor: d.doctor
      }))
    }
  } catch (error) {
    console.error('Load diagnosis error:', error)
  }
}

// 筛选报告
const filterReport = (type) => {
  reportFilter.value = type
  // 重新加载数据
  loadReports()
}

// 查看报告详情
const viewReport = (item) => {
  uni.navigateTo({
    url: `/pages/report/detail?id=${item.id}&type=${item.type}`
  })
}

// 查看记录详情
const viewRecordDetail = (item) => {
  uni.navigateTo({
    url: `/pages/record/detail?id=${item.id}&type=${item.type}`
  })
}

// 记录菜单
const showRecordMenu = () => {
  recordMenu.value?.open()
}

const closeRecordMenu = () => {
  recordMenu.value?.close()
}

const goToRecord = (type) => {
  closeRecordMenu()
  uni.navigateTo({
    url: `/pages/record/${type}`
  })
}

onMounted(() => {
  loadHealthRecords()
  loadReports()
  loadDiagnosis()
})
</script>

<style lang="scss" scoped>
.health-page {
  min-height: 100vh;
  background: #F8FAFC;
}

.tabs {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  background: #FFFFFF;
  padding-bottom: 20rpx;

  .tab-item {
    flex: 1;
    text-align: center;
    padding: 30rpx 0;
    font-size: 30rpx;
    color: #666;
    position: relative;
    transition: all 0.3s;

    &.active {
      color: #4F95FF;
      font-weight: bold;
    }
  }

  .tab-indicator {
    position: absolute;
    bottom: 0;
    width: 60rpx;
    height: 6rpx;
    background: #4F95FF;
    border-radius: 3rpx;
    transition: left 0.3s;
  }
}

.health-swiper {
  height: calc(100vh - 100rpx);
}

.tab-content {
  height: 100%;
  padding: 30rpx;
}

.indicators-card {
  .indicator-item {
    background: linear-gradient(135deg, #FFFFFF 0%, #F8FAFC 100%);
    border-radius: 24rpx;
    padding: 30rpx;
    margin-bottom: 30rpx;
    box-shadow: 0 4rpx 12rpx rgba(79, 149, 255, 0.08);

    .indicator-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 30rpx;

      .label {
        font-size: 28rpx;
        color: #666;
        display: flex;
        align-items: center;
        gap: 8rpx;

        &::before {
          content: '❤️';
          font-size: 24rpx;
        }
      }

      .value {
        font-size: 40rpx;
        font-weight: bold;
        color: #333;
      }
    }

    .indicator-chart {
      background: #F8FAFC;
      border-radius: 16rpx;
      overflow: hidden;

      .date-range-selector {
        display: flex;
        padding: 12rpx;
        gap: 8rpx;
        background: #FFFFFF;
        border-radius: 12rpx;
        margin-bottom: 12rpx;

        .range-item {
          flex: 1;
          text-align: center;
          padding: 8rpx 0;
          font-size: 24rpx;
          color: #666;
          border-radius: 8rpx;
          transition: all 0.3s;

          &.active {
            background: #4F95FF;
            color: #FFFFFF;
            font-weight: 500;
          }
        }
      }
    }
  }
}

.records-section {
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;

    .title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
    }

    .add-btn {
      width: 80rpx;
      height: 56rpx;
      background: #4F95FF;
      color: #FFFFFF;
      border-radius: 28rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 26rpx;
    }
  }

  .records-list {
    .record-item {
      display: flex;
      align-items: center;
      background: #FFFFFF;
      border-radius: 16rpx;
      padding: 24rpx;
      margin-bottom: 16rpx;

      .record-icon {
        width: 64rpx;
        height: 64rpx;
        border-radius: 12rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 20rpx;

        &.bp {
          background: rgba(255, 77, 79, 0.1);
        }

        &.bs {
          background: rgba(82, 196, 26, 0.1);
        }

        &.weight {
          background: rgba(79, 149, 255, 0.1);
        }

        .icon {
          width: 32rpx;
          height: 32rpx;
        }
      }

      .record-content {
        flex: 1;

        .record-title {
          font-size: 28rpx;
          color: #333;
          margin-bottom: 8rpx;
        }

        .record-value {
          font-size: 32rpx;
          font-weight: bold;
          color: #4F95FF;
        }
      }

      .record-time {
        font-size: 24rpx;
        color: #999;
      }
    }
  }
}

.report-filter {
  display: flex;
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 8rpx;
  margin-bottom: 30rpx;

  .filter-item {
    flex: 1;
    text-align: center;
    padding: 16rpx 0;
    font-size: 28rpx;
    color: #666;
    border-radius: 12rpx;
    transition: all 0.3s;

    &.active {
      background: #4F95FF;
      color: #FFFFFF;
    }
  }
}

.report-list {
  .report-item {
    display: flex;
    align-items: center;
    background: #FFFFFF;
    border-radius: 16rpx;
    padding: 24rpx;
    margin-bottom: 16rpx;

    .report-icon {
      width: 64rpx;
      height: 64rpx;
      border-radius: 12rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20rpx;

      &.lab {
        background: rgba(79, 149, 255, 0.1);
      }

      &.exam {
        background: rgba(82, 196, 26, 0.1);
      }

      .icon {
        width: 32rpx;
        height: 32rpx;
      }
    }

    .report-content {
      flex: 1;

      .report-title {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 8rpx;
      }

      .report-dept {
        font-size: 24rpx;
        color: #999;
        margin-bottom: 4rpx;
      }

      .report-time {
        font-size: 24rpx;
        color: #CCC;
      }
    }

    .report-status {
      padding: 8rpx 16rpx;
      border-radius: 8rpx;
      font-size: 24rpx;

      &.completed {
        background: rgba(82, 196, 26, 0.1);
        color: #52C41A;
      }

      &.pending {
        background: rgba(250, 173, 20, 0.1);
        color: #FAAD14;
      }
    }
  }
}

.diagnosis-timeline {
  padding: 20rpx 0;

  .diagnosis-item {
    display: flex;
    padding-left: 50rpx;
    position: relative;
    padding-bottom: 50rpx;

    &::before {
      content: '';
      position: absolute;
      left: 15rpx;
      top: 30rpx;
      bottom: -10rpx;
      width: 2rpx;
      background: #E8E8E8;
    }

    &:last-child {
      padding-bottom: 0;

      &::before {
        display: none;
      }
    }

    .diagnosis-dot {
      position: absolute;
      left: 0;
      top: 10rpx;
      width: 32rpx;
      height: 32rpx;
      background: #4F95FF;
      border-radius: 50%;
      border: 6rpx solid #FFFFFF;
      box-shadow: 0 0 0 2rpx #4F95FF;
    }

    .diagnosis-content {
      background: #FFFFFF;
      border-radius: 16rpx;
      padding: 24rpx;
      flex: 1;

      .diagnosis-date {
        font-size: 24rpx;
        color: #999;
        margin-bottom: 16rpx;
      }

      .diagnosis-name {
        font-size: 30rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 12rpx;
      }

      .diagnosis-dept,
      .diagnosis-doctor {
        font-size: 26rpx;
        color: #666;
        margin-bottom: 8rpx;
      }
    }
  }
}

.record-menu {
  background: #F8FAFC;
  border-radius: 32rpx 32rpx 0 0;
  padding: 30rpx;

  .menu-title {
    text-align: center;
    font-size: 28rpx;
    color: #333;
    margin-bottom: 30rpx;
  }

  .menu-list {
    display: flex;
    flex-wrap: wrap;
    margin-bottom: 30rpx;

    .menu-item {
      width: 25%;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 30rpx 0;

      .icon {
        width: 64rpx;
        height: 64rpx;
        margin-bottom: 16rpx;
      }

      text {
        font-size: 24rpx;
        color: #666;
      }
    }
  }

  .menu-cancel {
    height: 88rpx;
    background: #FFFFFF;
    border-radius: 44rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 30rpx;
    color: #333;
  }
}

.icon {
  &.icon-bp {
    background: url('/static/icons/bp.png') center/cover no-repeat;
  }

  &.icon-bs {
    background: url('/static/icons/bs.png') center/cover no-repeat;
  }

  &.icon-weight {
    background: url('/static/icons/weight.png') center/cover no-repeat;
  }

  &.icon-hr {
    background: url('/static/icons/heart-rate.png') center/cover no-repeat;
  }

  &.icon-lab {
    background: url('/static/icons/lab.png') center/cover no-repeat;
  }

  &.icon-exam {
    background: url('/static/icons/exam.png') center/cover no-repeat;
  }
}
</style>
