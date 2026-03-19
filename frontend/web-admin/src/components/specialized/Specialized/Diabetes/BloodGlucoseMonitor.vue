<template>
  <div class="blood-glucose-monitor">
    <!-- 头部 -->
    <div class="monitor-header">
      <h3>{{ title }}</h3>
      <el-space>
        <el-button type="primary" size="small" @click="handleAddRecord">
          <el-icon><Plus /></el-icon>
          添加记录
        </el-button>
        <el-button type="success" size="small" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </el-space>
    </div>

    <!-- 血糖控制状态概览 -->
    <el-row :gutter="16" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">平均血糖</div>
              <div class="stat-value">{{ averageBloodSugar }} <span class="unit">mmol/L</span></div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">达标率</div>
              <div class="stat-value">{{ targetRate }}<span class="unit">%</span></div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">低血糖次数</div>
              <div class="stat-value">{{ hypoglycemiaCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">最新HbA1c</div>
              <div class="stat-value">{{ latestHbA1c }} <span class="unit">%</span></div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 血糖趋势图 -->
    <el-card class="chart-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>血糖趋势（最近7天）</span>
          <el-radio-group v-model="trendPeriod" size="small">
            <el-radio-button label="7">7天</el-radio-button>
            <el-radio-button label="30">30天</el-radio-button>
            <el-radio-button label="90">90天</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <div ref="trendChartRef" class="chart-container" style="height: 300px"></div>
    </el-card>

    <!-- HbA1c趋势图 -->
    <el-card class="chart-card" shadow="never">
      <template #header>
        <span>HbA1c 趋势</span>
      </template>
      <div ref="hbA1cChartRef" class="chart-container" style="height: 250px"></div>
    </el-card>

    <!-- 血糖记录列表 -->
    <el-card class="records-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>血糖记录</span>
          <el-space>
            <el-select v-model="periodFilter" placeholder="时段筛选" clearable size="small" style="width: 120px">
              <el-option label="全部" value="" />
              <el-option label="空腹" value="空腹" />
              <el-option label="早餐后" value="早餐后" />
              <el-option label="午餐前" value="午餐前" />
              <el-option label="午餐后" value="午餐后" />
              <el-option label="晚餐前" value="晚餐前" />
              <el-option label="晚餐后" value="晚餐后" />
              <el-option label="睡前" value="睡前" />
              <el-option label="夜间" value="夜间" />
            </el-select>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              size="small"
              style="width: 240px"
            />
          </el-space>
        </div>
      </template>
      <el-table :data="filteredRecords" stripe style="width: 100%" size="small">
        <el-table-column prop="measureDate" label="测量日期" width="110" />
        <el-table-column prop="measureTime" label="测量时间" width="90" />
        <el-table-column prop="period" label="时段" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="getPeriodTagType(row.period)">
              {{ row.period }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="value" label="血糖值" width="100">
          <template #default="{ row }">
            <span :class="getBloodSugarClass(row.value, row.period)">
              {{ row.value }} mmol/L
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="isHypoglycemia" label="低血糖" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isHypoglycemia" type="danger" size="small">是</el-tag>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="medication" label="用药情况" show-overflow-tooltip />
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 16px; justify-content: flex-end"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 血糖达标率统计 -->
    <el-card class="target-rate-card" shadow="never">
      <template #header>
        <span>血糖达标率分析</span>
      </template>
      <el-row :gutter="16">
        <el-col :span="12">
          <div ref="targetRateChartRef" class="chart-container" style="height: 280px"></div>
        </el-col>
        <el-col :span="12">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="空腹血糖目标">4.4 - 7.0 mmol/L</el-descriptions-item>
            <el-descriptions-item label="餐后2h血糖目标">< 10.0 mmol/L</el-descriptions-item>
            <el-descriptions-item label="HbA1c目标">< 7.0%</el-descriptions-item>
            <el-descriptions-item label="最近7天空腹达标率">{{ fastingTargetRate7Days }}%</el-descriptions-item>
            <el-descriptions-item label="最近7天餐后达标率">{{ postprandialTargetRate7Days }}%</el-descriptions-item>
            <el-descriptions-item label="最近30天总体达标率">{{ overallTargetRate30Days }}%</el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>
    </el-card>

    <!-- 低血糖事件记录 -->
    <el-card class="hypoglycemia-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>低血糖事件记录</span>
          <el-button type="danger" size="small" @click="handleAddHypoglycemia">
            <el-icon><Plus /></el-icon>
            记录事件
          </el-button>
        </div>
      </template>
      <el-table :data="hypoglycemiaEvents" stripe style="width: 100%" size="small">
        <el-table-column prop="eventDate" label="发生日期" width="110" />
        <el-table-column prop="eventTime" label="发生时间" width="90" />
        <el-table-column prop="bloodSugar" label="血糖值" width="100">
          <template #default="{ row }">
            <span class="text-danger">{{ row.bloodSugar }} mmol/L</span>
          </template>
        </el-table-column>
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityTagType(row.severity)" size="small">
              {{ row.severity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="symptoms" label="症状" show-overflow-tooltip />
        <el-table-column prop="treatment" label="处理措施" show-overflow-tooltip />
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
      </el-table>
    </el-card>

    <!-- 添加/编辑血糖记录对话框 -->
    <el-dialog
      v-model="recordDialogVisible"
      :title="editingRecord ? '编辑血糖记录' : '添加血糖记录'"
      width="600px"
      @close="resetRecordForm"
    >
      <el-form :model="recordForm" :rules="recordRules" ref="recordFormRef" label-width="100px">
        <el-form-item label="测量日期" prop="measureDate">
          <el-date-picker
            v-model="recordForm.measureDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="测量时间" prop="measureTime">
          <el-time-picker
            v-model="recordForm.measureTime"
            placeholder="选择时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="时段" prop="period">
          <el-select v-model="recordForm.period" placeholder="选择时段" style="width: 100%">
            <el-option label="空腹" value="空腹" />
            <el-option label="早餐后" value="早餐后" />
            <el-option label="午餐前" value="午餐前" />
            <el-option label="午餐后" value="午餐后" />
            <el-option label="晚餐前" value="晚餐前" />
            <el-option label="晚餐后" value="晚餐后" />
            <el-option label="睡前" value="睡前" />
            <el-option label="夜间" value="夜间" />
          </el-select>
        </el-form-item>
        <el-form-item label="血糖值" prop="value">
          <el-input-number v-model="recordForm.value" :min="0" :max="30" :precision="1" :step="0.1" style="width: 100%" />
          <span style="margin-left: 8px">mmol/L</span>
        </el-form-item>
        <el-form-item label="用药情况" prop="medication">
          <el-input v-model="recordForm.medication" placeholder="例如：二甲双胍 500mg" />
        </el-form-item>
        <el-form-item label="备注" prop="notes">
          <el-input v-model="recordForm.notes" type="textarea" :rows="3" placeholder="其他信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="recordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRecord">保存</el-button>
      </template>
    </el-dialog>

    <!-- 添加低血糖事件对话框 -->
    <el-dialog
      v-model="hypoglycemiaDialogVisible"
      title="记录低血糖事件"
      width="600px"
      @close="resetHypoglycemiaForm"
    >
      <el-form :model="hypoglycemiaForm" :rules="hypoglycemiaRules" ref="hypoglycemiaFormRef" label-width="100px">
        <el-form-item label="发生日期" prop="eventDate">
          <el-date-picker
            v-model="hypoglycemiaForm.eventDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="发生时间" prop="eventTime">
          <el-time-picker
            v-model="hypoglycemiaForm.eventTime"
            placeholder="选择时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="血糖值" prop="bloodSugar">
          <el-input-number v-model="hypoglycemiaForm.bloodSugar" :min="0" :max="10" :precision="1" :step="0.1" style="width: 100%" />
          <span style="margin-left: 8px">mmol/L</span>
        </el-form-item>
        <el-form-item label="严重程度" prop="severity">
          <el-select v-model="hypoglycemiaForm.severity" placeholder="选择严重程度" style="width: 100%">
            <el-option label="轻度" value="轻度" />
            <el-option label="中度" value="中度" />
            <el-option label="重度" value="重度" />
          </el-select>
        </el-form-item>
        <el-form-item label="症状" prop="symptoms">
          <el-input v-model="hypoglycemiaForm.symptoms" type="textarea" :rows="3" placeholder="例如：心慌、出汗、手抖" />
        </el-form-item>
        <el-form-item label="处理措施" prop="treatment">
          <el-input v-model="hypoglycemiaForm.treatment" type="textarea" :rows="3" placeholder="例如：口服葡萄糖15g" />
        </el-form-item>
        <el-form-item label="备注" prop="notes">
          <el-input v-model="hypoglycemiaForm.notes" type="textarea" :rows="2" placeholder="其他信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="hypoglycemiaDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveHypoglycemia">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { Plus, Download, TrendCharts, Check, Warning, DataAnalysis } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { diabetesApi } from '@/api/diabetes'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
  patientId?: number
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null,
  patientId: 0
})

// 组件状态
const title = ref('血糖监测')
const trendPeriod = ref('7')
const periodFilter = ref('')
const dateRange = ref<[Date, Date] | null>(null)

// 图表引用
const trendChartRef = ref<HTMLElement>()
const hbA1cChartRef = ref<HTMLElement>()
const targetRateChartRef = ref<HTMLElement>()

// 图表实例
let trendChart: echarts.ECharts | null = null
let hbA1cChart: echarts.ECharts | null = null
let targetRateChart: echarts.ECharts | null = null

// 血糖记录数据
const records = ref<BloodSugarRecord[]>([])
const hypoglycemiaEvents = ref<HypoglycemiaEvent[]>([])
const hbA1cRecords = ref<HbA1cRecord[]>([])

// 分页
const pagination = ref({
  page: 1,
  size: 20,
  total: 0
})

// 对话框状态
const recordDialogVisible = ref(false)
const hypoglycemiaDialogVisible = ref(false)
const editingRecord = ref<BloodSugarRecord | null>(null)

// 表单
const recordFormRef = ref()
const recordForm = ref<BloodSugarRecord>({
  measureDate: '',
  measureTime: '',
  period: '',
  value: 0,
  medication: '',
  notes: '',
  isHypoglycemia: false
})

const hypoglycemiaFormRef = ref()
const hypoglycemiaForm = ref<HypoglycemiaEvent>({
  eventDate: '',
  eventTime: '',
  bloodSugar: 0,
  severity: '',
  symptoms: '',
  treatment: '',
  notes: ''
})

// 表单验证规则
const recordRules = {
  measureDate: [{ required: true, message: '请选择测量日期', trigger: 'change' }],
  measureTime: [{ required: true, message: '请选择测量时间', trigger: 'change' }],
  period: [{ required: true, message: '请选择时段', trigger: 'change' }],
  value: [
    { required: true, message: '请输入血糖值', trigger: 'blur' },
    { type: 'number', min: 0, max: 30, message: '血糖值应在0-30之间', trigger: 'blur' }
  ]
}

const hypoglycemiaRules = {
  eventDate: [{ required: true, message: '请选择发生日期', trigger: 'change' }],
  eventTime: [{ required: true, message: '请选择发生时间', trigger: 'change' }],
  bloodSugar: [
    { required: true, message: '请输入血糖值', trigger: 'blur' },
    { type: 'number', min: 0, max: 10, message: '低血糖血糖值应小于10 mmol/L', trigger: 'blur' }
  ],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }],
  symptoms: [{ required: true, message: '请描述症状', trigger: 'blur' }],
  treatment: [{ required: true, message: '请描述处理措施', trigger: 'blur' }]
}

// 类型定义
interface BloodSugarRecord {
  id?: number
  patientId?: number
  measureDate: string
  measureTime: string
  period: string
  value: number
  medication?: string
  notes?: string
  isHypoglycemia: boolean
}

interface HypoglycemiaEvent {
  id?: number
  patientId?: number
  eventDate: string
  eventTime: string
  bloodSugar: number
  severity: string
  symptoms: string
  treatment: string
  notes?: string
}

interface HbA1cRecord {
  id?: number
  patientId?: number
  testDate: string
  value: number
  notes?: string
}

// 计算属性
const filteredRecords = computed(() => {
  let result = [...records.value]

  if (periodFilter.value) {
    result = result.filter(r => r.period === periodFilter.value)
  }

  if (dateRange.value) {
    const [start, end] = dateRange.value
    const startDate = new Date(start).getTime()
    const endDate = new Date(end).getTime()

    result = result.filter(r => {
      const recordDate = new Date(r.measureDate).getTime()
      return recordDate >= startDate && recordDate <= endDate
    })
  }

  return result
})

const averageBloodSugar = computed(() => {
  if (records.value.length === 0) return '-'
  const sum = records.value.reduce((acc, r) => acc + r.value, 0)
  return (sum / records.value.length).toFixed(1)
})

const targetRate = computed(() => {
  if (records.value.length === 0) return '0'
  const targetRecords = records.value.filter(r => {
    if (r.period === '空腹') {
      return r.value >= 4.4 && r.value <= 7.0
    } else if (r.period.includes('后')) {
      return r.value < 10.0
    }
    return true
  })
  return ((targetRecords.length / records.value.length) * 100).toFixed(0)
})

const hypoglycemiaCount = computed(() => hypoglycemiaEvents.value.length)

const latestHbA1c = computed(() => {
  if (hbA1cRecords.value.length === 0) return '-'
  return hbA1cRecords.value[0].value.toFixed(1)
})

const fastingTargetRate7Days = computed(() => calculateTargetRate(['空腹'], 7))
const postprandialTargetRate7Days = computed(() => calculateTargetRate(['早餐后', '午餐后', '晚餐后'], 7))
const overallTargetRate30Days = computed(() => calculateTargetRate([], 30))

// 计算达标率
function calculateTargetRate(periods: string[], days: number): number {
  const now = new Date()
  const cutoffDate = new Date(now.getTime() - days * 24 * 60 * 60 * 1000)

  let filtered = records.value.filter(r => new Date(r.measureDate) >= cutoffDate)

  if (periods.length > 0) {
    filtered = filtered.filter(r => periods.includes(r.period))
  }

  if (filtered.length === 0) return 0

  const targetCount = filtered.filter(r => {
    if (r.period === '空腹') {
      return r.value >= 4.4 && r.value <= 7.0
    } else if (r.period.includes('后')) {
      return r.value < 10.0
    }
    return true
  }).length

  return Math.round((targetCount / filtered.length) * 100)
}

// 获取时段标签类型
function getPeriodTagType(period: string): string {
  const map: Record<string, string> = {
    '空腹': 'danger',
    '早餐后': 'warning',
    '午餐前': 'info',
    '午餐后': 'warning',
    '晚餐前': 'info',
    '晚餐后': 'warning',
    '睡前': 'success',
    '夜间': 'info'
  }
  return map[period] || 'info'
}

// 获取血糖值样式类
function getBloodSugarClass(value: number, period: string): string {
  if (period === '空腹') {
    if (value < 4.4 || value > 7.0) return 'text-danger'
    if (value >= 6.1 && value <= 7.0) return 'text-warning'
  } else if (period.includes('后')) {
    if (value >= 10.0) return 'text-danger'
    if (value >= 7.8 && value < 10.0) return 'text-warning'
  }

  if (value < 3.9) return 'text-danger'

  return 'text-success'
}

// 获取严重程度标签类型
function getSeverityTagType(severity: string): string {
  const map: Record<string, string> = {
    '轻度': 'warning',
    '中度': 'danger',
    '重度': 'danger'
  }
  return map[severity] || 'info'
}

// 加载数据
async function loadData() {
  try {
    if (!props.patientId) {
      console.warn('[BloodGlucoseMonitor] 缺少患者ID，使用测试数据')
      loadTestData()
      return
    }

    const [bloodSugarRes, hypoglycemiaRes, hbA1cRes] = await Promise.all([
      diabetesApi.getBloodSugarRecords(props.patientId),
      diabetesApi.getHypoglycemiaEvents(props.patientId),
      diabetesApi.getHbA1cRecords(props.patientId)
    ])

    if (bloodSugarRes.data) {
      records.value = bloodSugarRes.data.records || []
      pagination.value.total = bloodSugarRes.data.total || 0
    }

    if (hypoglycemiaRes.data) {
      hypoglycemiaEvents.value = hypoglycemiaRes.data || []
    }

    if (hbA1cRes.data) {
      hbA1cRecords.value = hbA1cRes.data || []
    }

    await nextTick()
    initCharts()
  } catch (error) {
    console.error('[BloodGlucoseMonitor] 加载数据失败:', error)
    ElMessage.error('加载数据失败，使用测试数据')
    loadTestData()
  }
}

// 加载测试数据
function loadTestData() {
  const now = new Date()

  records.value = Array.from({ length: 20 }, (_, i) => {
    const date = new Date(now.getTime() - i * 24 * 60 * 60 * 1000)
    const periods = ['空腹', '早餐后', '午餐后', '晚餐后', '睡前']
    const period = periods[i % periods.length]

    return {
      id: i + 1,
      patientId: props.patientId,
      measureDate: date.toISOString().split('T')[0],
      measureTime: '08:00',
      period,
      value: parseFloat((5.5 + Math.random() * 4).toFixed(1)),
      medication: i % 3 === 0 ? '二甲双胍 500mg' : '',
      notes: '',
      isHypoglycemia: false
    }
  })

  hypoglycemiaEvents.value = [
    {
      id: 1,
      patientId: props.patientId,
      eventDate: '2024-03-15',
      eventTime: '03:30',
      bloodSugar: 3.2,
      severity: '中度',
      symptoms: '夜间出汗、心慌、饥饿感',
      treatment: '口服葡萄糖15g，15分钟后缓解',
      notes: '可能与晚餐运动量过大有关'
    }
  ]

  hbA1cRecords.value = [
    {
      id: 1,
      patientId: props.patientId,
      testDate: '2024-03-01',
      value: 6.8,
      notes: '控制良好'
    },
    {
      id: 2,
      patientId: props.patientId,
      testDate: '2023-12-15',
      value: 7.2,
      notes: ''
    },
    {
      id: 3,
      patientId: props.patientId,
      testDate: '2023-09-20',
      value: 7.5,
      notes: ''
    }
  ]

  pagination.value.total = records.value.length

  nextTick(() => {
    initCharts()
  })
}

// 初始化图表
function initCharts() {
  initTrendChart()
  initHbA1cChart()
  initTargetRateChart()
}

// 初始化血糖趋势图
function initTrendChart() {
  if (!trendChartRef.value) return

  if (trendChart) {
    trendChart.dispose()
  }

  trendChart = echarts.init(trendChartRef.value)

  const periods = ['空腹', '早餐后', '午餐后', '晚餐后', '睡前']
  const days = parseInt(trendPeriod.value)
  const now = new Date()
  const dates = Array.from({ length: days }, (_, i) => {
    const date = new Date(now.getTime() - (days - 1 - i) * 24 * 60 * 60 * 1000)
    return `${date.getMonth() + 1}/${date.getDate()}`
  })

  const series = periods.map(period => {
    const data = dates.map(() => parseFloat((5.0 + Math.random() * 5).toFixed(1)))
    return {
      name: period,
      type: 'line',
      smooth: true,
      data
    }
  })

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: periods,
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: {
      type: 'value',
      name: 'mmol/L',
      axisLine: { show: true },
      splitLine: { show: true }
    },
    series,
    markLine: {
      data: [
        { yAxis: 7.0, name: '空腹上限', lineStyle: { type: 'dashed', color: '#67C23A' } },
        { yAxis: 10.0, name: '餐后上限', lineStyle: { type: 'dashed', color: '#E6A23C' } }
      ]
    }
  }

  trendChart.setOption(option)
}

// 初始化HbA1c趋势图
function initHbA1cChart() {
  if (!hbA1cChartRef.value) return

  if (hbA1cChart) {
    hbA1cChart.dispose()
  }

  hbA1cChart = echarts.init(hbA1cChartRef.value)

  const data = hbA1cRecords.value.map(r => r.value)
  const dates = hbA1cRecords.value.map(r => r.testDate)

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        const param = params[0]
        return `日期: ${param.name}<br/>HbA1c: ${param.value}%`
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
      data: dates
    },
    yAxis: {
      type: 'value',
      name: '%',
      axisLine: { show: true },
      splitLine: { show: true }
    },
    series: [{
      name: 'HbA1c',
      type: 'line',
      smooth: true,
      data,
      itemStyle: { color: '#409EFF' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
        ])
      }
    }],
    markLine: {
      data: [
        { yAxis: 7.0, name: '目标上限', lineStyle: { type: 'dashed', color: '#67C23A' } }
      ]
    }
  }

  hbA1cChart.setOption(option)
}

// 初始化达标率图表
function initTargetRateChart() {
  if (!targetRateChartRef.value) return

  if (targetRateChart) {
    targetRateChart.dispose()
  }

  targetRateChart = echarts.init(targetRateChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c}% ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        name: '达标率',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c}%'
        },
        data: [
          { value: parseFloat(targetRate.value), name: '达标', itemStyle: { color: '#67C23A' } },
          { value: 100 - parseFloat(targetRate.value), name: '未达标', itemStyle: { color: '#F56C6C' } }
        ]
      }
    ]
  }

  targetRateChart.setOption(option)
}

// 事件处理
function handleAddRecord() {
  editingRecord.value = null
  recordForm.value = {
    measureDate: new Date().toISOString().split('T')[0],
    measureTime: new Date().toTimeString().substring(0, 5),
    period: '',
    value: 0,
    medication: '',
    notes: '',
    isHypoglycemia: false
  }
  recordDialogVisible.value = true
}

function handleEdit(record: BloodSugarRecord) {
  editingRecord.value = record
  recordForm.value = { ...record }
  recordDialogVisible.value = true
}

function handleDelete(record: BloodSugarRecord) {
  ElMessageBox.confirm('确定要删除这条血糖记录吗？', '确认删除', {
    type: 'warning'
  }).then(async () => {
    try {
      if (props.patientId && record.id) {
        await diabetesApi.deleteBloodSugarRecord(props.patientId, record.id)
      }
      records.value = records.value.filter(r => r.id !== record.id)
      ElMessage.success('删除成功')
      initCharts()
    } catch (error) {
      console.error('[BloodGlucoseMonitor] 删除失败:', error)
      ElMessage.error('删除失败')
    }
  })
}

async function handleSaveRecord() {
  try {
    await recordFormRef.value.validate()

    recordForm.value.isHypoglycemia = recordForm.value.value < 3.9

    if (editingRecord.value && editingRecord.value.id) {
      if (props.patientId) {
        await diabetesApi.updateBloodSugarRecord(props.patientId, editingRecord.value.id, recordForm.value)
      }
      const index = records.value.findIndex(r => r.id === editingRecord.value!.id)
      if (index !== -1) {
        records.value[index] = { ...records.value[index], ...recordForm.value }
      }
    } else {
      if (props.patientId) {
        const res = await diabetesApi.createBloodSugarRecord(props.patientId, recordForm.value)
        if (res.data) {
          recordForm.value.id = res.data.id
        }
      }
      records.value.unshift({
        ...recordForm.value,
        id: records.value.length + 1,
        patientId: props.patientId
      })
    }

    recordDialogVisible.value = false
    ElMessage.success('保存成功')
    initCharts()
  } catch (error) {
    console.error('[BloodGlucoseMonitor] 保存失败:', error)
    ElMessage.error('保存失败')
  }
}

function resetRecordForm() {
  recordFormRef.value?.resetFields()
}

function handleAddHypoglycemia() {
  hypoglycemiaForm.value = {
    eventDate: new Date().toISOString().split('T')[0],
    eventTime: new Date().toTimeString().substring(0, 5),
    bloodSugar: 0,
    severity: '',
    symptoms: '',
    treatment: '',
    notes: ''
  }
  hypoglycemiaDialogVisible.value = true
}

async function handleSaveHypoglycemia() {
  try {
    await hypoglycemiaFormRef.value.validate()

    if (props.patientId) {
      await diabetesApi.createHypoglycemiaEvent(props.patientId, hypoglycemiaForm.value)
    }

    hypoglycemiaEvents.value.unshift({
      ...hypoglycemiaForm.value,
      id: hypoglycemiaEvents.value.length + 1,
      patientId: props.patientId
    })

    hypoglycemiaDialogVisible.value = false
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('[BloodGlucoseMonitor] 保存低血糖事件失败:', error)
    ElMessage.error('保存失败')
  }
}

function resetHypoglycemiaForm() {
  hypoglycemiaFormRef.value?.resetFields()
}

function handleExport() {
  ElMessage.info('导出功能开发中...')
}

function handleSizeChange(size: number) {
  pagination.value.size = size
}

function handlePageChange(page: number) {
  pagination.value.page = page
}

// 监听变化
watch(trendPeriod, () => {
  initTrendChart()
})

watch(() => props.patientId, (newId) => {
  if (newId) {
    loadData()
  }
}, { immediate: true })

// 生命周期
onMounted(() => {
  if (!props.patientId) {
    loadTestData()
  }
})
</script>

<style scoped lang="scss">
.blood-glucose-monitor {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.monitor-header {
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

.overview-cards {
  margin-bottom: 0;
}

.stat-card {
  .stat-content {
    display: flex;
    align-items: center;
    gap: 16px;

    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-size: 24px;
    }

    .stat-info {
      flex: 1;

      .stat-label {
        font-size: 13px;
        color: #909399;
        margin-bottom: 4px;
      }

      .stat-value {
        font-size: 24px;
        font-weight: 600;
        color: #303133;

        .unit {
          font-size: 14px;
          font-weight: normal;
          margin-left: 4px;
          color: #909399;
        }
      }
    }
  }
}

.chart-card,
.records-card,
.target-rate-card,
.hypoglycemia-card {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;

    span {
      font-weight: 500;
    }
  }

  :deep(.el-card__header) {
    padding: 12px 16px;
    background: #f5f7fa;
  }
}

.chart-container {
  width: 100%;
}

.text-success {
  color: #67C23A;
}

.text-warning {
  color: #E6A23C;
}

.text-danger {
  color: #F56C6C;
  font-weight: 600;
}
</style>
