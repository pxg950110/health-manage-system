<template>
  <div class="alert-detail-page">
    <!-- 页面头部 -->
    <div class="page-top-bar">
      <el-button @click="goBack" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
      <div class="page-top-info">
        <span class="severity-badge" :class="getSeverityClass(alert?.severity)">
          {{ getSeverityLabel(alert?.severity) }}
        </span>
        <span class="alert-id">预警 #{{ alertId }}</span>
      </div>
    </div>

    <el-row :gutter="20" class="detail-content" v-loading="loading">
      <el-col :span="16">
        <!-- 预警基本信息 -->
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">预警信息</h3>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="预警ID">{{ alert?.id }}</el-descriptions-item>
            <el-descriptions-item label="预警类型">
              <span class="type-tag">{{ getTypeLabel(alert?.alertType) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="严重程度">
              <span class="severity-badge small" :class="getSeverityClass(alert?.severity)">
                {{ getSeverityLabel(alert?.severity) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="当前状态">
              <span class="status-badge" :class="getStatusClass(alert?.status)">
                {{ getStatusLabel(alert?.status) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="检测值">
              <span class="alert-value">{{ alert?.value }} {{ alert?.unit }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="阈值范围">
              {{ alert?.threshold || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="负责人">
              {{ alert?.assignedToName || '未分配' }}
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">
              {{ formatDateTime(alert?.createdAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="预警描述" :span="2">
              {{ alert?.description }}
            </el-descriptions-item>
          </el-descriptions>

          <div class="alert-actions">
            <el-button type="primary" @click="showHandleDialog" :disabled="alert?.status === 'RESOLVED'" class="btn-primary">
              处理预警
            </el-button>
            <el-button @click="assignToMe" v-if="!alert?.assignedTo" class="btn-secondary">
              分配给我
            </el-button>
            <el-button @click="toggleStatus" class="btn-secondary">
              {{ alert?.status === 'RESOLVED' ? '重新打开' : '标记解决' }}
            </el-button>
          </div>
        </div>

        <!-- 患者信息 -->
        <div class="card" v-if="patientInfo">
          <div class="card-header">
            <h3 class="card-title">患者信息</h3>
            <el-button link type="primary" @click="viewPatientDetail">查看详情</el-button>
          </div>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="患者ID">{{ patientInfo.id }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ patientInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ patientInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="性别">{{ patientInfo.gender }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ patientInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="慢性病">
              <span v-for="disease in patientInfo.chronicDiseases" :key="disease" class="disease-tag">
                {{ disease }}
              </span>
              <span v-if="!patientInfo.chronicDiseases?.length" class="text-muted">无</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 健康趋势 -->
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">健康趋势</h3>
          </div>
          <div ref="trendChartRef" class="trend-chart"></div>
        </div>

        <!-- 处理记录 -->
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">处理记录</h3>
          </div>
          <div class="timeline-section">
            <div v-for="handling in handlings" :key="handling.id" class="timeline-item">
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <div class="timeline-header">
                  <span class="handler-name">{{ handling.handlerName }}</span>
                  <span class="status-badge small" :class="getStatusClass(handling.status)">
                    {{ getStatusLabel(handling.status) }}
                  </span>
                  <span class="timeline-time">{{ formatDateTime(handling.createdAt) }}</span>
                </div>
                <div class="timeline-body">
                  <p><strong>处理方式:</strong> {{ getHandlingTypeLabel(handling.handlingType) }}</p>
                  <p><strong>处理结果:</strong> {{ getResultLabel(handling.result) }}</p>
                  <p><strong>说明:</strong> {{ handling.notes }}</p>
                  <p v-if="handling.followUpDate">
                    <strong>下次跟进:</strong> {{ formatDateTime(handling.followUpDate) }}
                  </p>
                </div>
              </div>
            </div>
            <div v-if="!handlings?.length" class="empty-timeline">
              <span class="text-muted">暂无处理记录</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="8">
        <!-- 风险评分 -->
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">风险评估</h3>
          </div>
          <RiskScore :patient-id="alert?.patientId" />
        </div>

        <!-- 相关预警 -->
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">相关预警</h3>
          </div>
          <div class="related-alerts">
            <div
              v-for="relatedAlert in relatedAlerts"
              :key="relatedAlert.id"
              class="related-alert-item"
              @click="goToAlert(relatedAlert.id)"
            >
              <span class="severity-badge small" :class="getSeverityClass(relatedAlert.severity)">
                {{ getSeverityLabel(relatedAlert.severity) }}
              </span>
              <span class="related-alert-title">{{ relatedAlert.title }}</span>
              <span class="related-alert-time">{{ formatRelativeTime(relatedAlert.createdAt) }}</span>
            </div>
            <div v-if="!relatedAlerts?.length" class="empty-related">
              <span class="text-muted">暂无相关预警</span>
            </div>
          </div>
        </div>

        <!-- 快速操作 -->
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">快速操作</h3>
          </div>
          <div class="quick-actions">
            <el-button type="primary" @click="quickCall" :disabled="!patientInfo?.phone" class="action-btn">
              <el-icon><Phone /></el-icon>
              电话联系
            </el-button>
            <el-button @click="quickMessage" class="action-btn secondary">
              <el-icon><ChatDotRound /></el-icon>
              发送消息
            </el-button>
            <el-button @click="scheduleFollowUp" class="action-btn secondary">
              <el-icon><Calendar /></el-icon>
              预约随访
            </el-button>
            <el-button @click="createHealthRecord" class="action-btn secondary">
              <el-icon><Document /></el-icon>
              新增记录
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 预警处理对话框 -->
    <AlertHandleForm
      v-model="handleDialogVisible"
      :alert-id="alertId"
      :patient-info="patientInfo"
      @submit="handleHandlingSubmit"
      @submit-and-next="handleHandlingSubmitAndNext"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Phone, ChatDotRound, Calendar, Document } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { AlertHandleForm, RiskScore } from '@/components/alert'
import { alertServiceApi, type Alert, type AlertHandling, AlertSeverity, AlertStatus, AlertType } from '@/api/alertService'

const route = useRoute()
const router = useRouter()
const alertId = computed(() => route.params.id as string)

const loading = ref(false)
const alert = ref<Alert | null>(null)
const handlings = ref<AlertHandling[]>([])
const patientInfo = ref<any>(null)
const relatedAlerts = ref<Alert[]>([])
const handleDialogVisible = ref(false)
const trendChartRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null

// 加载预警详情
async function loadAlertDetail() {
  loading.value = true
  try {
    alert.value = await alertServiceApi.getAlert(Number(alertId.value))
    // 模拟加载患者信息
    patientInfo.value = {
      id: alert.value.patientId,
      name: '张三',
      age: 65,
      gender: '男',
      phone: '138****1234',
      chronicDiseases: ['高血压', '糖尿病']
    }
    // 模拟加载相关预警
    relatedAlerts.value = []
    // 加载处理记录
    handlings.value = await alertServiceApi.getHandlings(Number(alertId.value))
    initTrendChart()
  } catch (error) {
    console.error('Failed to load alert detail:', error)
    ElMessage.error('加载预警详情失败')
  } finally {
    loading.value = false
  }
}

// 初始化趋势图表
function initTrendChart() {
  if (!trendChartRef.value) return

  trendChart = echarts.init(trendChartRef.value)

  const option = {
    title: {
      text: '近期趋势',
      left: 'center',
      textStyle: { fontSize: 14, color: '#1F2937' }
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '检测值',
        type: 'line',
        data: [120, 132, 101, 134, 90, 230, 210],
        smooth: true,
        itemStyle: { color: '#3B82F6' },
        lineStyle: { width: 2 },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(59, 130, 246, 0.25)' },
              { offset: 1, color: 'rgba(59, 130, 246, 0.02)' }
            ]
          }
        }
      },
      {
        name: '正常范围上限',
        type: 'line',
        data: [140, 140, 140, 140, 140, 140, 140],
        lineStyle: { type: 'dashed', color: '#EF4444', width: 1.5 },
        itemStyle: { color: '#EF4444' }
      }
    ]
  }

  trendChart.setOption(option)
}

function goBack() {
  router.back()
}

function viewPatientDetail() {
  router.push(`/patient/${patientInfo.value?.id}`)
}

function goToAlert(id: number) {
  router.push(`/alert/${id}`)
  loadAlertDetail()
}

function showHandleDialog() {
  handleDialogVisible.value = true
}

async function handleHandlingSubmit() {
  ElMessage.success('处理记录已添加')
  loadAlertDetail()
}

async function handleHandlingSubmitAndNext() {
  ElMessage.success('处理记录已添加')
  // 跳转到下一个待处理的预警
}

async function assignToMe() {
  try {
    await alertServiceApi.updateAlert(Number(alertId.value), { assignedTo: 1 })
    ElMessage.success('已分配给我')
    loadAlertDetail()
  } catch (error) {
    ElMessage.error('分配失败')
  }
}

async function toggleStatus() {
  const newStatus = alert.value?.status === 'RESOLVED' ? 'PENDING' : 'RESOLVED'
  try {
    await alertServiceApi.updateAlert(Number(alertId.value), { status: newStatus as any })
    ElMessage.success(newStatus === 'RESOLVED' ? '已标记为解决' : '已重新打开')
    loadAlertDetail()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

function quickCall() {
  ElMessage.info(`正在呼叫 ${patientInfo.value?.phone}...`)
}

function quickMessage() {
  ElMessage.info('跳转到发送消息页面')
}

function scheduleFollowUp() {
  ElMessage.info('跳转到预约随访页面')
}

function createHealthRecord() {
  ElMessage.info('跳转到新增健康记录页面')
}

// 辅助函数
function getSeverityClass(severity?: string) {
  const map: Record<string, string> = {
    LOW: 'low',
    MEDIUM: 'medium',
    HIGH: 'high',
    CRITICAL: 'critical'
  }
  return map[severity || ''] || 'low'
}

function getSeverityLabel(severity?: string) {
  const map: Record<string, string> = {
    LOW: '低危',
    MEDIUM: '中危',
    HIGH: '高危',
    CRITICAL: '紧急'
  }
  return map[severity || ''] || severity
}

function getStatusClass(status?: string) {
  const map: Record<string, string> = {
    PENDING: 'pending',
    PROCESSING: 'processing',
    RESOLVED: 'resolved',
    IGNORED: 'ignored',
    REFERRED: 'referred'
  }
  return map[status || ''] || 'pending'
}

function getStatusLabel(status?: string) {
  const map: Record<string, string> = {
    PENDING: '待处理',
    PROCESSING: '处理中',
    RESOLVED: '已解决',
    IGNORED: '已忽略',
    REFERRED: '已转诊'
  }
  return map[status || ''] || status
}

function getTypeLabel(type?: string) {
  const map: Record<string, string> = {
    BLOOD_PRESSURE: '血压',
    BLOOD_GLUCOSE: '血糖',
    HEART_RATE: '心率',
    MEDICATION: '用药',
    WEIGHT: '体重',
    SYMPTOM: '症状',
    CUSTOM: '自定义'
  }
  return map[type || ''] || type
}

function getHandlingTypeLabel(type?: string) {
  const map: Record<string, string> = {
    PHONE: '电话联系',
    SMS: '短信通知',
    PUSH: 'APP推送',
    VISIT: '线下随访',
    REFERRAL: '转诊处理',
    OTHER: '其他'
  }
  return map[type || ''] || type
}

function getResultLabel(result?: string) {
  const map: Record<string, string> = {
    STABLE: '病情稳定',
    OBSERVE: '需观察',
    MEDICAL: '需就医',
    EMERGENCY: '紧急送医',
    FALSE_ALARM: '误报'
  }
  return map[result || ''] || result
}

function formatDateTime(dateStr?: string) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

function formatRelativeTime(dateStr: string) {
  const now = Date.now()
  const date = new Date(dateStr).getTime()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  return `${days}天前`
}

onMounted(() => {
  loadAlertDetail()
  window.addEventListener('resize', () => {
    trendChart?.resize()
  })
})

onUnmounted(() => {
  trendChart?.dispose()
})
</script>

<style scoped>
.alert-detail-page {
  padding: 24px;
  background: #F5F7FA;
  min-height: calc(100vh - 120px);
}

/* 顶部导航栏 */
.page-top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  border-radius: 8px;
  color: #6B7280;
  border: 1px solid #E5E7EB;
}

.back-btn:hover {
  color: #3B82F6;
  border-color: #3B82F6;
}

.page-top-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.alert-id {
  font-size: 14px;
  color: #9CA3AF;
}

/* 卡片 */
.card {
  background: #FFFFFF;
  border: none;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #F3F4F6;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

/* 预警级别标签 */
.severity-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
}

.severity-badge.small {
  padding: 4px 10px;
  font-size: 12px;
  border-radius: 6px;
}

.severity-badge.critical {
  background: #FEF2F2;
  color: #EF4444;
}

.severity-badge.high {
  background: #FEF2F2;
  color: #EF4444;
}

.severity-badge.medium {
  background: #FFFBEB;
  color: #F59E0B;
}

.severity-badge.low {
  background: #F0FDF4;
  color: #22C55E;
}

/* 状态标签 */
.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.small {
  font-size: 11px;
  padding: 3px 8px;
}

.status-badge.pending {
  background: #FFFBEB;
  color: #F59E0B;
}

.status-badge.processing {
  background: #EFF6FF;
  color: #3B82F6;
}

.status-badge.resolved {
  background: #F0FDF4;
  color: #22C55E;
}

.status-badge.ignored {
  background: #F3F4F6;
  color: #9CA3AF;
}

.status-badge.referred {
  background: #FFFBEB;
  color: #F59E0B;
}

/* 类型标签 */
.type-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  background: #EFF6FF;
  color: #3B82F6;
}

/* 疾病标签 */
.disease-tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  background: #EFF6FF;
  color: #3B82F6;
  margin-right: 6px;
}

/* 预警值 */
.alert-value {
  font-size: 18px;
  font-weight: 600;
  color: #EF4444;
}

.text-muted {
  color: #9CA3AF;
}

/* 操作按钮 */
.alert-actions {
  margin-top: 24px;
  display: flex;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid #F3F4F6;
}

.btn-primary {
  background: #3B82F6;
  border-color: #3B82F6;
  border-radius: 8px;
}

.btn-primary:hover {
  background: #2563EB;
  border-color: #2563EB;
}

.btn-secondary {
  border-radius: 8px;
}

.btn-secondary:hover {
  color: #3B82F6;
  border-color: #3B82F6;
}

/* 趋势图表 */
.trend-chart {
  height: 250px;
}

/* 时间轴 */
.timeline-section {
  position: relative;
  padding-left: 24px;
}

.timeline-item {
  position: relative;
  padding-bottom: 24px;
  padding-left: 20px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -24px;
  top: 6px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #3B82F6;
  border: 2px solid #FFFFFF;
  box-shadow: 0 0 0 2px #E5E7EB;
}

.timeline-content {
  background: #F9FAFB;
  border: none;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.timeline-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.handler-name {
  font-weight: 600;
  color: #1F2937;
}

.timeline-time {
  margin-left: auto;
  font-size: 12px;
  color: #9CA3AF;
}

.timeline-body p {
  margin: 6px 0;
  color: #6B7280;
  font-size: 13px;
}

.timeline-body strong {
  color: #1F2937;
}

.empty-timeline {
  padding: 24px;
  text-align: center;
}

/* 相关预警 */
.related-alerts {
  max-height: 300px;
  overflow-y: auto;
}

.related-alert-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.related-alert-item:hover {
  background: #F9FAFB;
}

.related-alert-title {
  flex: 1;
  font-size: 14px;
  color: #1F2937;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-alert-time {
  font-size: 12px;
  color: #9CA3AF;
  flex-shrink: 0;
}

.empty-related {
  padding: 24px;
  text-align: center;
}

/* 快速操作 */
.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.action-btn {
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.action-btn.secondary {
  color: #1F2937;
  border-color: #E5E7EB;
}

.action-btn.secondary:hover {
  color: #3B82F6;
  border-color: #3B82F6;
  background: #EFF6FF;
}

/* Element Plus Descriptions 覆盖 */
:deep(.el-descriptions__label) {
  color: #6B7280 !important;
  font-weight: 500;
}

:deep(.el-descriptions__content) {
  color: #1F2937 !important;
}
</style>
