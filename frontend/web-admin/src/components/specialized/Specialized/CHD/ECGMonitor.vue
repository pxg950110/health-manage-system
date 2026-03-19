<template>
  <div class="ecg-monitor">
    <!-- 组件标题栏 -->
    <div class="monitor-header">
      <h3>{{ title }}</h3>
      <el-button type="primary" size="small" @click="handleAddRecord">
        <el-icon><Plus /></el-icon>
        添加记录
      </el-button>
    </div>

    <!-- 心电图状态概览 -->
    <el-alert
      :type="ecgStatus.type"
      :title="ecgStatus.message"
      :closable="false"
      show-icon
      class="status-alert"
    />

    <!-- 近期心电图记录 -->
    <div class="recent-records">
      <div class="section-header">
        <h4>近期心电图记录</h4>
        <el-tag size="small" type="info">共 {{ recentRecords.length }} 条</el-tag>
      </div>
      <el-table :data="recentRecords" stripe style="width: 100%" size="small">
        <el-table-column prop="examDate" label="检查日期" width="110" />
        <el-table-column prop="examTypeName" label="检查类型" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getExamTypeColor(row.examType)">
              {{ row.examTypeName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="heartRate" label="心率" width="80">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isHeartRateAbnormal(row.heartRate) }">
              {{ row.heartRate }} bpm
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="rhythm" label="心律" width="100" />
        <el-table-column prop="abnormalities" label="异常标记" min-width="180">
          <template #default="{ row }">
            <div class="abnormality-tags">
              <el-tag
                v-for="abn in row.abnormalities"
                :key="abn.id"
                size="small"
                :type="getAbnormalitySeverity(abn.severity)"
                effect="dark"
                style="margin-right: 4px; margin-bottom: 4px;"
              >
                {{ abn.name }}
              </el-tag>
              <el-tag v-if="row.abnormalities.length === 0" size="small" type="success">
                正常
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="stSegmentDescription" label="ST段" width="100">
          <template #default="{ row }">
            <span :class="getSTSegmentClass(row.stSegment)">
              {{ row.stSegmentDescription }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button link type="primary" size="small" @click="handlePreviewImage(row)" v-if="row.imageUrl">
              <el-icon><Picture /></el-icon>
              心电图
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- ST段变化分析 -->
    <div class="st-analysis">
      <h4>ST段变化分析</h4>
      <div class="analysis-cards">
        <el-card shadow="hover" class="analysis-card">
          <div class="card-title">最新ST段状态</div>
          <div class="card-value" :class="latestStStatus.class">
            {{ latestStStatus.value }}
          </div>
          <div class="card-trend">{{ latestStStatus.trend }}</div>
        </el-card>
        <el-card shadow="hover" class="analysis-card">
          <div class="card-title">异常次数（近30天）</div>
          <div class="card-value">{{ abnormalCount }}</div>
          <div class="card-trend" :class="{ 'text-danger': abnormalCount > 0 }">
            {{ abnormalCount > 0 ? '需关注' : '正常范围' }}
          </div>
        </el-card>
        <el-card shadow="hover" class="analysis-card">
          <div class="card-title">平均心率</div>
          <div class="card-value">{{ averageHeartRate }} bpm</div>
          <div class="card-trend">{{ heartRateStatus }}</div>
        </el-card>
      </div>
    </div>

    <!-- 心电图趋势图表 -->
    <div class="chart-container">
      <h4>心电图趋势对比</h4>
      <div ref="ecgChartRef" class="echart-wrapper" style="height: 300px;"></div>
    </div>

    <!-- 动态心电图报告 -->
    <div class="holter-report" v-if="holterReport">
      <h4>动态心电图报告</h4>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="检查日期">{{ holterReport.examDate }}</el-descriptions-item>
        <el-descriptions-item label="监测时长">{{ holterReport.durationDescription }}</el-descriptions-item>
        <el-descriptions-item label="最小心率">{{ holterReport.minHeartRate }} bpm</el-descriptions-item>
        <el-descriptions-item label="最大心率">{{ holterReport.maxHeartRate }} bpm</el-descriptions-item>
        <el-descriptions-item label="平均心率">{{ holterReport.avgHeartRate }} bpm</el-descriptions-item>
        <el-descriptions-item label="室性早搏">{{ holterReport.ventricularEctopicCount }} 次</el-descriptions-item>
        <el-descriptions-item label="房性早搏">{{ holterReport.atrialEctopicCount }} 次</el-descriptions-item>
        <el-descriptions-item label="ST段改变">{{ holterReport.stSegmentChangeCount }} 次</el-descriptions-item>
        <el-descriptions-item label="结论" :span="2">
          <span :class="holterReport.isNormal ? 'text-success' : 'text-warning'">
            {{ holterReport.conclusion }}
          </span>
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 临床指南提醒 -->
    <el-card class="guideline-card">
      <template #header>
        <div class="card-header">
          <el-icon><InfoFilled /></el-icon>
          <span>临床指南提醒</span>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(guide, index) in guidelines"
          :key="index"
          :type="guide.type"
        >
          <strong>{{ guide.title }}</strong>
          <p>{{ guide.content }}</p>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 心电图详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="心电图详情"
      width="70%"
      :close-on-click-modal="false"
    >
      <div v-if="selectedRecord" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="检查日期">{{ selectedRecord.examDate }}</el-descriptions-item>
          <el-descriptions-item label="检查类型">{{ selectedRecord.examTypeName }}</el-descriptions-item>
          <el-descriptions-item label="心率">{{ selectedRecord.heartRate }} bpm</el-descriptions-item>
          <el-descriptions-item label="心律">{{ selectedRecord.rhythm }}</el-descriptions-item>
          <el-descriptions-item label="PR间期">{{ selectedRecord.prInterval }} ms</el-descriptions-item>
          <el-descriptions-item label="QRS时限">{{ selectedRecord.qrsDuration }} ms</el-descriptions-item>
          <el-descriptions-item label="QT间期">{{ selectedRecord.qtInterval }} ms</el-descriptions-item>
          <el-descriptions-item label="QTc间期">{{ selectedRecord.qtcInterval }} ms</el-descriptions-item>
          <el-descriptions-item label="ST段" :span="2">
            <span :class="getSTSegmentClass(selectedRecord.stSegment)">
              {{ selectedRecord.stSegmentDescription }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="T波" :span="2">{{ selectedRecord.tWaveDescription }}</el-descriptions-item>
          <el-descriptions-item label="诊断结论" :span="2">{{ selectedRecord.conclusion }}</el-descriptions-item>
        </el-descriptions>
        
        <!-- 异常标记 -->
        <div v-if="selectedRecord.abnormalities.length > 0" class="abnormalities-section">
          <h4>异常标记</h4>
          <div class="abnormality-cards">
            <el-card
              v-for="abn in selectedRecord.abnormalities"
              :key="abn.id"
              shadow="hover"
              class="abnormality-card"
              :class="`severity-${abn.severity}`"
            >
              <div class="abnormality-name">{{ abn.name }}</div>
              <div class="abnormality-desc">{{ abn.description }}</div>
              <div v-if="abn.clinicalSignificance" class="abnormality-significance">
                <el-icon><WarningFilled /></el-icon>
                {{ abn.clinicalSignificance }}
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 心电图图片预览弹窗 -->
    <el-dialog
      v-model="imagePreviewVisible"
      title="心电图图片"
      width="80%"
      :close-on-click-modal="true"
    >
      <div v-if="previewImage" class="image-preview">
        <img :src="previewImage.url" :alt="previewImage.description" />
        <div class="image-info">
          <p><strong>拍摄时间:</strong> {{ previewImage.capturedAt }}</p>
          <p><strong>导联数:</strong> {{ previewImage.leadsCount }}</p>
          <p><strong>纸速:</strong> {{ previewImage.paperSpeed }} mm/s</p>
          <p><strong>增益:</strong> {{ previewImage.gain }} mm/mV</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { Plus, InfoFilled, View, Picture, WarningFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'
import type {
  ECGRecord,
  ECGAbnormality,
  HolterReport,
  ECGImagePreview,
  ClinicalGuideline
} from '@/types/chd'
import { ECGExamType, STSegmentChangeType, TWaveChangeType } from '@/types/chd'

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
const title = ref('心电图监测')
const ecgChartRef = ref<HTMLElement>()
let ecgChart: echarts.ECharts | null = null

// 弹窗状态
const detailDialogVisible = ref(false)
const imagePreviewVisible = ref(false)
const selectedRecord = ref<ECGRecord | null>(null)
const previewImage = ref<ECGImagePreview | null>(null)

// 近期心电图记录（示例数据）
const recentRecords = ref<ECGRecord[]>([
  {
    id: 'ecg_001',
    patientId: 'patient_001',
    examDate: '2024-03-19',
    examType: ECGExamType.RESTING,
    examTypeName: '静息心电图',
    heartRate: 78,
    rhythm: '窦性心律',
    prInterval: 160,
    qrsDuration: 90,
    qtInterval: 380,
    qtcInterval: 420,
    stSegment: STSegmentChangeType.MILD_DEPRESSION,
    stSegmentDescription: '轻度下移',
    tWave: TWaveChangeType.NORMAL,
    tWaveDescription: '正常',
    abnormalities: [
      {
        id: 'abn_001',
        type: STSegmentChangeType.MILD_DEPRESSION,
        name: 'ST段轻度下移',
        description: 'V4-V6导联ST段下移约0.05mV',
        severity: 'mild',
        clinicalSignificance: '需结合临床症状评估，必要时行运动试验',
        detectedAt: '2024-03-19'
      }
    ],
    isNormal: false,
    imageUrl: '/ecg-images/ecg_001.png',
    institution: '心内科',
    physician: '张医生',
    conclusion: '窦性心律，ST段轻度下移',
    createdAt: '2024-03-19 10:30:00',
    updatedAt: '2024-03-19 10:30:00'
  },
  {
    id: 'ecg_002',
    patientId: 'patient_001',
    examDate: '2024-03-15',
    examType: ECGExamType.RESTING,
    examTypeName: '静息心电图',
    heartRate: 75,
    rhythm: '窦性心律',
    prInterval: 155,
    qrsDuration: 88,
    qtInterval: 375,
    qtcInterval: 415,
    stSegment: STSegmentChangeType.NORMAL,
    stSegmentDescription: '正常',
    tWave: TWaveChangeType.NORMAL,
    tWaveDescription: '正常',
    abnormalities: [],
    isNormal: true,
    imageUrl: '/ecg-images/ecg_002.png',
    institution: '心内科',
    physician: '李医生',
    conclusion: '窦性心律，心电图正常',
    createdAt: '2024-03-15 14:20:00',
    updatedAt: '2024-03-15 14:20:00'
  },
  {
    id: 'ecg_003',
    patientId: 'patient_001',
    examDate: '2024-03-01',
    examType: ECGExamType.RESTING,
    examTypeName: '静息心电图',
    heartRate: 82,
    rhythm: '窦性心律',
    prInterval: 162,
    qrsDuration: 92,
    qtInterval: 385,
    qtcInterval: 425,
    stSegment: STSegmentChangeType.NORMAL,
    stSegmentDescription: '正常',
    tWave: TWaveChangeType.FLAT,
    tWaveDescription: '低平',
    abnormalities: [
      {
        id: 'abn_002',
        type: TWaveChangeType.FLAT,
        name: 'T波低平',
        description: 'II、III、aVF导联T波低平',
        severity: 'mild',
        clinicalSignificance: '可能提示心肌缺血，建议结合其他检查',
        detectedAt: '2024-03-01'
      }
    ],
    isNormal: false,
    imageUrl: '/ecg-images/ecg_003.png',
    institution: '心内科',
    physician: '王医生',
    conclusion: '窦性心律，T波改变',
    createdAt: '2024-03-01 09:15:00',
    updatedAt: '2024-03-01 09:15:00'
  },
  {
    id: 'ecg_004',
    patientId: 'patient_001',
    examDate: '2024-02-15',
    examType: ECGExamType.HOLTER,
    examTypeName: '动态心电图',
    heartRate: 76,
    rhythm: '窦性心律',
    prInterval: 158,
    qrsDuration: 90,
    qtInterval: 378,
    qtcInterval: 418,
    stSegment: STSegmentChangeType.NORMAL,
    stSegmentDescription: '正常',
    tWave: TWaveChangeType.NORMAL,
    tWaveDescription: '正常',
    abnormalities: [
      {
        id: 'abn_003',
        type: 'ventricular_premature',
        name: '偶发室性早搏',
        description: '24小时内室性早搏128次',
        severity: 'mild',
        detectedAt: '2024-02-15'
      }
    ],
    isNormal: true,
    imageUrl: '/ecg-images/ecg_004.png',
    institution: '心内科',
    physician: '赵医生',
    conclusion: '窦性心律，偶发室性早搏',
    createdAt: '2024-02-15 16:45:00',
    updatedAt: '2024-02-15 16:45:00'
  }
])

// 动态心电图报告（示例数据）
const holterReport = ref<HolterReport | null>({
  id: 'holter_001',
  ecgRecordId: 'ecg_004',
  patientId: 'patient_001',
  examDate: '2024-02-15',
  duration: 24,
  durationDescription: '24小时',
  minHeartRate: 58,
  maxHeartRate: 145,
  avgHeartRate: 76,
  ventricularEctopicCount: 128,
  atrialEctopicCount: 45,
  stSegmentChangeCount: 0,
  conclusion: '窦性心律，偶发室性早搏，ST-T无动态改变',
  isNormal: true,
  institution: '心内科',
  physician: '赵医生',
  reportGeneratedAt: '2024-02-16 10:00:00',
  createdAt: '2024-02-16 10:00:00',
  updatedAt: '2024-02-16 10:00:00'
})

// 临床指南
const guidelines = ref<Array<ClinicalGuideline & { type: string }>>([
  {
    id: 'guide_001',
    type: 'primary',
    title: '静息心电图复查频率',
    content: '根据病情稳定程度，建议每3-6个月复查一次静息心电图',
    evidenceLevel: 'B',
    recommendationClass: 'I',
    source: '冠心病诊断和治疗指南',
    year: 2023
  },
  {
    id: 'guide_002',
    type: 'warning',
    title: '动态心电图检查',
    content: '当出现心悸、胸闷、头晕等症状时，应进行动态心电图检查',
    evidenceLevel: 'B',
    recommendationClass: 'I',
    source: '冠心病诊断和治疗指南',
    year: 2023
  },
  {
    id: 'guide_003',
    type: 'info',
    title: 'ST段变化监测',
    content: '持续关注ST段变化，如出现持续性ST段抬高或压低（>0.1mV），需及时就医',
    evidenceLevel: 'A',
    recommendationClass: 'I',
    source: '心电图规范化解读指南',
    year: 2022
  }
])

// 心电图状态
const ecgStatus = computed(() => {
  const hasAbnormalities = recentRecords.value.some(
    r => r.abnormalities.length > 0 || r.stSegment !== STSegmentChangeType.NORMAL
  )
  if (!hasAbnormalities) {
    return { type: 'success', message: '心电图基本正常，继续保持' }
  } else if (recentRecords.value[0].stSegment === STSegmentChangeType.MARKED_DEPRESSION ||
             recentRecords.value[0].stSegment === STSegmentChangeType.ELEVATION) {
    return { type: 'error', message: '发现ST段异常，请及时就医' }
  }
  return { type: 'warning', message: '心电图有轻微异常，请持续关注' }
})

// 最新ST段状态
const latestStStatus = computed(() => {
  const latest = recentRecords.value[0]
  if (latest.stSegment === STSegmentChangeType.NORMAL) {
    return { value: '正常', class: 'text-success', trend: '稳定' }
  } else if (latest.stSegment === STSegmentChangeType.MARKED_DEPRESSION ||
             latest.stSegment === STSegmentChangeType.ELEVATION) {
    return { value: latest.stSegmentDescription, class: 'text-danger', trend: '需紧急关注' }
  }
  return { value: latest.stSegmentDescription, class: 'text-warning', trend: '需关注' }
})

// 异常次数（近30天）
const abnormalCount = computed(() => {
  return recentRecords.value.filter(r =>
    r.abnormalities.length > 0 || r.stSegment !== STSegmentChangeType.NORMAL
  ).length
})

// 平均心率
const averageHeartRate = computed(() => {
  if (recentRecords.value.length === 0) return 0
  const sum = recentRecords.value.reduce((acc, r) => acc + r.heartRate, 0)
  return Math.round(sum / recentRecords.value.length)
})

// 心率状态
const heartRateStatus = computed(() => {
  const avg = averageHeartRate.value
  if (avg >= 60 && avg <= 100) {
    return '正常范围'
  } else if (avg < 60) {
    return '心率偏慢'
  } else {
    return '心率偏快'
  }
})

// 判断心率是否异常
function isHeartRateAbnormal(rate: number): boolean {
  return rate < 60 || rate > 100
}

// 获取检查类型标签颜色
function getExamTypeColor(examType: ECGExamType): string {
  const colorMap: Record<ECGExamType, string> = {
    [ECGExamType.RESTING]: 'primary',
    [ECGExamType.HOLTER]: 'success',
    [ECGExamType.EXERCISE]: 'warning',
    [ECGExamType.STRESS_TEST]: 'danger'
  }
  return colorMap[examType] || 'info'
}

// 获取异常严重程度标签
function getAbnormalitySeverity(severity: 'mild' | 'moderate' | 'severe'): string {
  const severityMap = {
    mild: 'info',
    moderate: 'warning',
    severe: 'danger'
  }
  return severityMap[severity]
}

// 获取ST段状态样式类
function getSTSegmentClass(stSegment: STSegmentChangeType): string {
  if (stSegment === STSegmentChangeType.NORMAL) return 'text-success'
  if (stSegment === STSegmentChangeType.MARKED_DEPRESSION || stSegment === STSegmentChangeType.ELEVATION) {
    return 'text-danger'
  }
  return 'text-warning'
}

// 查看详情
function handleViewDetail(record: ECGRecord) {
  console.log('[ECGMonitor] 查看心电图详情:', record)
  selectedRecord.value = record
  detailDialogVisible.value = true
}

// 预览心电图图片
function handlePreviewImage(record: ECGRecord) {
  if (!record.imageUrl) return
  
  console.log('[ECGMonitor] 预览心电图图片:', record.id)
  previewImage.value = {
    id: `img_${record.id}`,
    recordId: record.id,
    url: record.imageUrl,
    description: `${record.examDate} - ${record.examTypeName}`,
    capturedAt: record.examDate,
    format: 'png',
    leadsCount: 12,
    paperSpeed: 25,
    gain: 10
  }
  imagePreviewVisible.value = true
}

// 添加记录
function handleAddRecord() {
  console.log('[ECGMonitor] 添加心电图记录')
  ElMessage.info('打开心电图记录表单（待实现）')
  // TODO: 打开表单对话框
}

// 初始化图表
function initChart() {
  if (!ecgChartRef.value) return

  ecgChart = echarts.init(ecgChartRef.value)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['心率', 'ST段偏差']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: recentRecords.value.map(r => r.examDate)
    },
    yAxis: [
      {
        type: 'value',
        name: '心率 (bpm)',
        position: 'left',
        min: 40,
        max: 120
      },
      {
        type: 'value',
        name: 'ST段偏差 (mV)',
        position: 'right',
        min: -3,
        max: 3
      }
    ],
    series: [
      {
        name: '心率',
        type: 'line',
        data: recentRecords.value.map(r => r.heartRate),
        smooth: true,
        itemStyle: {
          color: '#409eff'
        },
        areaStyle: {
          color: 'rgba(64, 158, 255, 0.1)'
        }
      },
      {
        name: 'ST段偏差',
        type: 'line',
        yAxisIndex: 1,
        data: recentRecords.value.map(r => {
          if (r.stSegment === STSegmentChangeType.NORMAL) return 0
          if (r.stSegment === STSegmentChangeType.MILD_DEPRESSION) return -0.5
          if (r.stSegment === STSegmentChangeType.MARKED_DEPRESSION) return -1.5
          if (r.stSegment === STSegmentChangeType.ELEVATION) return 1.5
          return 0
        }),
        smooth: true,
        itemStyle: {
          color: '#f56c6c'
        },
        areaStyle: {
          color: 'rgba(245, 108, 108, 0.1)'
        }
      }
    ]
  }

  ecgChart.setOption(option)
}

// 窗口大小变化时调整图表
function handleResize() {
  ecgChart?.resize()
}

// 监听props变化
watch(() => props.diseaseCode, (newCode) => {
  if (newCode && newCode !== 'CHD') {
    console.warn('[ECGMonitor] 非冠心病疾病，组件可能不适用')
  }
}, { immediate: true })

onMounted(() => {
  // 初始化图表
  setTimeout(() => {
    initChart()
  }, 100)

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  ecgChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.ecg-monitor {
  display: flex;
  flex-direction: column;
  gap: 20px;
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

.status-alert {
  margin-bottom: 16px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;

  h4 {
    margin: 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }
}

.recent-records,
.st-analysis,
.chart-container,
.holter-report {
  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }
}

.abnormality-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.text-danger {
  color: #f56c6c;
  font-weight: 600;
}

.text-success {
  color: #67c23a;
  font-weight: 600;
}

.text-warning {
  color: #e6a23c;
  font-weight: 600;
}

.st-analysis {
  .analysis-cards {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 16px;
  }

  .analysis-card {
    text-align: center;

    .card-title {
      font-size: 13px;
      color: #909399;
      margin-bottom: 8px;
    }

    .card-value {
      font-size: 24px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }

    .card-trend {
      font-size: 12px;
      color: #909399;
    }
  }
}

.chart-container {
  .echart-wrapper {
    width: 100%;
  }
}

.holter-report {
  :deep(.el-descriptions__label) {
    font-weight: 500;
  }
}

.guideline-card {
  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 500;
  }

  :deep(.el-timeline-item__timestamp) {
    font-size: 12px;
    color: #909399;
  }

  p {
    margin: 4px 0 0 0;
    font-size: 13px;
    color: #606266;
  }
}

.detail-content {
  .abnormalities-section {
    margin-top: 20px;

    h4 {
      margin: 0 0 12px 0;
      font-size: 14px;
      font-weight: 500;
      color: #606266;
    }

    .abnormality-cards {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 12px;

      .abnormality-card {
        &.severity-mild {
          border-left: 3px solid #909399;
        }

        &.severity-moderate {
          border-left: 3px solid #e6a23c;
        }

        &.severity-severe {
          border-left: 3px solid #f56c6c;
        }

        .abnormality-name {
          font-size: 14px;
          font-weight: 500;
          color: #303133;
          margin-bottom: 8px;
        }

        .abnormality-desc {
          font-size: 13px;
          color: #606266;
          margin-bottom: 8px;
        }

        .abnormality-significance {
          display: flex;
          align-items: flex-start;
          gap: 4px;
          font-size: 12px;
          color: #e6a23c;
          margin-top: 8px;
          padding-top: 8px;
          border-top: 1px solid #ebeef5;

          .el-icon {
            margin-top: 2px;
          }
        }
      }
    }
  }
}

.image-preview {
  img {
    width: 100%;
    height: auto;
    margin-bottom: 16px;
  }

  .image-info {
    p {
      margin: 4px 0;
      font-size: 13px;
      color: #606266;

      strong {
        color: #303133;
        margin-right: 8px;
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .st-analysis {
    .analysis-cards {
      grid-template-columns: 1fr;
    }
  }

  .guideline-card {
    :deep(.el-timeline) {
      padding-left: 0;
    }
  }
}
</style>
