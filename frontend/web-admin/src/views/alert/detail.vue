<template>
  <div class="alert-detail-page">
    <el-page-header @back="goBack" :title="alert?.title || '预警详情'">
      <template #content>
        <div class="page-header-content">
          <el-tag :type="getSeverityType(alert?.severity)" size="large">
            {{ getSeverityLabel(alert?.severity) }}
          </el-tag>
          <span class="alert-id">#{{ alertId }}</span>
        </div>
      </template>
    </el-page-header>

    <el-row :gutter="20" class="detail-content" v-loading="loading">
      <el-col :span="16">
        <!-- 预警基本信息 -->
        <el-card class="detail-card">
          <template #header>
            <span>预警信息</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="预警ID">{{ alert?.id }}</el-descriptions-item>
            <el-descriptions-item label="预警类型">
              <el-tag>{{ getTypeLabel(alert?.alertType) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="严重程度">
              <el-tag :type="getSeverityType(alert?.severity)">
                {{ getSeverityLabel(alert?.severity) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="当前状态">
              <el-tag :type="getStatusType(alert?.status)">
                {{ getStatusLabel(alert?.status) }}
              </el-tag>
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
            <el-button type="primary" @click="showHandleDialog" :disabled="alert?.status === 'RESOLVED'">
              处理预警
            </el-button>
            <el-button @click="assignToMe" v-if="!alert?.assignedTo">
              分配给我
            </el-button>
            <el-button @click="toggleStatus">
              {{ alert?.status === 'RESOLVED' ? '重新打开' : '标记解决' }}
            </el-button>
          </div>
        </el-card>

        <!-- 患者信息 -->
        <el-card class="detail-card" v-if="patientInfo">
          <template #header>
            <div class="card-header">
              <span>患者信息</span>
              <el-button type="text" @click="viewPatientDetail">查看详情</el-button>
            </div>
          </template>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="患者ID">{{ patientInfo.id }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ patientInfo.name }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ patientInfo.age }}岁</el-descriptions-item>
            <el-descriptions-item label="性别">{{ patientInfo.gender }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ patientInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="慢性病">
              <el-tag v-for="disease in patientInfo.chronicDiseases" :key="disease" size="small" class="mr-1">
                {{ disease }}
              </el-tag>
              <span v-if="!patientInfo.chronicDiseases?.length">无</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 健康趋势 -->
        <el-card class="detail-card">
          <template #header>
            <span>健康趋势</span>
          </template>
          <div ref="trendChartRef" class="trend-chart"></div>
        </el-card>

        <!-- 处理记录 -->
        <el-card class="detail-card">
          <template #header>
            <span>处理记录</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="handling in handlings"
              :key="handling.id"
              :timestamp="formatDateTime(handling.createdAt)"
              placement="top"
            >
              <el-card>
                <div class="handling-header">
                  <span class="handler-name">{{ handling.handlerName }}</span>
                  <el-tag :type="getStatusType(handling.status)" size="small">
                    {{ getStatusLabel(handling.status) }}
                  </el-tag>
                </div>
                <div class="handling-content">
                  <p><strong>处理方式:</strong> {{ getHandlingTypeLabel(handling.handlingType) }}</p>
                  <p><strong>处理结果:</strong> {{ getResultLabel(handling.result) }}</p>
                  <p><strong>说明:</strong> {{ handling.notes }}</p>
                  <p v-if="handling.followUpDate">
                    <strong>下次跟进:</strong> {{ formatDateTime(handling.followUpDate) }}
                  </p>
                </div>
              </el-card>
            </el-timeline-item>
            <el-timeline-item v-if="!handlings?.length" timestamp="无记录" placement="top">
              <span class="text-gray">暂无处理记录</span>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <el-col :span="8">
        <!-- 风险评分 -->
        <el-card class="detail-card">
          <template #header>
            <span>风险评估</span>
          </template>
          <RiskScore :patient-id="alert?.patientId" />
        </el-card>

        <!-- 相关预警 -->
        <el-card class="detail-card">
          <template #header>
            <span>相关预警</span>
          </template>
          <div class="related-alerts">
            <div
              v-for="relatedAlert in relatedAlerts"
              :key="relatedAlert.id"
              class="related-alert-item"
              @click="goToAlert(relatedAlert.id)"
            >
              <el-tag :type="getSeverityType(relatedAlert.severity)" size="small">
                {{ getSeverityLabel(relatedAlert.severity) }}
              </el-tag>
              <span class="related-alert-title">{{ relatedAlert.title }}</span>
              <span class="related-alert-time">{{ formatRelativeTime(relatedAlert.createdAt) }}</span>
            </div>
            <el-empty v-if="!relatedAlerts?.length" description="暂无相关预警" :image-size="80" />
          </div>
        </el-card>

        <!-- 快速操作 -->
        <el-card class="detail-card">
          <template #header>
            <span>快速操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" icon="Phone" @click="quickCall" :disabled="!patientInfo?.phone">
              电话联系
            </el-button>
            <el-button icon="Message" @click="quickMessage">
              发送消息
            </el-button>
            <el-button icon="Calendar" @click="scheduleFollowUp">
              预约随访
            </el-button>
            <el-button icon="Document" @click="createHealthRecord">
              新增记录
            </el-button>
          </div>
        </el-card>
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
      textStyle: { fontSize: 14 }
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
        itemStyle: { color: '#409eff' }
      },
      {
        name: '正常范围上限',
        type: 'line',
        data: [140, 140, 140, 140, 140, 140, 140],
        lineStyle: { type: 'dashed', color: '#3B82F6' },
        itemStyle: { color: '#3B82F6' }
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
    await alertServiceApi.updateAlert(Number(alertId.value), { assignedTo: 1 }) // 假设当前用户ID为1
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
function getSeverityType(severity?: string) {
  const map: Record<string, string> = {
    LOW: 'success',
    MEDIUM: 'warning',
    HIGH: 'danger',
    CRITICAL: 'danger'
  }
  return map[severity || ''] || 'info'
}

function getSeverityLabel(severity?: string) {
  const map: Record<string, string> = {
    LOW: '低',
    MEDIUM: '中',
    HIGH: '高',
    CRITICAL: '紧急'
  }
  return map[severity || ''] || severity
}

function getStatusType(status?: string) {
  const map: Record<string, string> = {
    PENDING: 'warning',
    PROCESSING: 'primary',
    RESOLVED: 'success',
    IGNORED: 'info',
    REFERRED: 'warning'
  }
  return map[status || ''] || 'info'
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

<style scoped lang="scss">
.alert-detail-page {
  padding: 20px;
}

.page-header-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.alert-id {
  color: var(--color-text-tertiary);
  font-size: 14px;
}

.detail-content {
  margin-top: 20px;
}

.detail-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.alert-value {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.alert-actions {
  margin-top: 20px;
  display: flex;
  gap: 12px;
}

.trend-chart {
  height: 250px;
}

.handling-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.handler-name {
  font-weight: 500;
}

.handling-content p {
  margin: 8px 0;
  color: var(--color-text-secondary);
}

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
  background: var(--color-bg-page);
}

.related-alert-title {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-alert-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.quick-actions .el-button {
  width: 100%;
}

.mr-1 {
  margin-right: 4px;
}

.text-gray {
  color: var(--color-text-tertiary);
}
</style>
