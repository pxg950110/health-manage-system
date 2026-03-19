<template>
  <div class="pci-records">
    <div class="records-header">
      <h3>{{ title }}</h3>
      <el-button type="primary" size="small" @click="handleAddPCI">
        <el-icon><Plus /></el-icon>
        添加手术记录
      </el-button>
    </div>

    <!-- PCI手术概览 -->
    <el-alert
      :type="daptStatus.type"
      :title="daptStatus.message"
      :closable="false"
      show-icon
      class="status-alert"
    />

    <!-- PCI手术列表 -->
    <div class="pci-list">
      <h4>PCI手术记录</h4>
      <el-collapse v-model="activeCollapse">
        <el-collapse-item
          v-for="(record, index) in pciRecords"
          :key="record.id"
          :name="index"
        >
          <template #title>
            <div class="collapse-title">
              <span class="procedure-date">{{ record.procedureDate }}</span>
              <span class="procedure-type">{{ record.procedureType }}</span>
              <el-tag :type="getProcedureStatusType(record.status)" size="small">
                {{ record.status }}
              </el-tag>
            </div>
          </template>

          <div class="procedure-detail">
            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="手术日期">{{ record.procedureDate }}</el-descriptions-item>
              <el-descriptions-item label="手术医院">{{ record.hospital }}</el-descriptions-item>
              <el-descriptions-item label="手术类型">{{ record.procedureType }}</el-descriptions-item>
              <el-descriptions-item label="手术医生">{{ record.doctor }}</el-descriptions-item>
              <el-descriptions-item label="麻醉方式">{{ record.anesthesia }}</el-descriptions-item>
              <el-descriptions-item label="手术时长">{{ record.duration }}</el-descriptions-item>
              <el-descriptions-item label="穿刺部位" :span="2">{{ record.punctureSite }}</el-descriptions-item>
            </el-descriptions>

            <!-- 支架信息 -->
            <div class="stent-info" v-if="record.stents.length > 0">
              <h5>支架信息</h5>
              <el-table :data="record.stents" size="small" style="width: 100%">
                <el-table-column prop="vessel" label="血管" width="120" />
                <el-table-column prop="segment" label="节段" width="100" />
                <el-table-column prop="diameter" label="直径" width="100" />
                <el-table-column prop="length" label="长度" width="100" />
                <el-table-column prop="type" label="支架类型" width="150">
                  <template #default="{ row }">
                    <el-tag size="small" :type="row.type.includes('药物') ? 'primary' : 'info'">
                      {{ row.type }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="serialNumber" label="序列号" />
              </el-table>
            </div>

            <!-- 双联抗血小板治疗信息 -->
            <div class="dapt-info">
              <h5>双联抗血小板治疗 (DAPT)</h5>
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="阿司匹林">{{ record.dapt.aspirin }}</el-descriptions-item>
                <el-descriptions-item label="P2Y12抑制剂">{{ record.dapt.p2y12Inhibitor }}</el-descriptions-item>
                <el-descriptions-item label="计划疗程">
                  {{ record.dapt.plannedDuration }}个月
                  <el-tag v-if="record.dapt.isRecommended" type="success" size="small" style="margin-left: 8px;">
                    符合指南
                  </el-tag>
                  <el-tag v-else type="warning" size="small" style="margin-left: 8px;">
                    短于建议
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="起始日期">{{ record.dapt.startDate }}</el-descriptions-item>
                <el-descriptions-item label="预计结束日期">{{ record.dapt.endDate }}</el-descriptions-item>
                <el-descriptions-item label="服药状态">
                  <el-tag :type="getDaptStatusType(record.dapt.compliance)" size="small">
                    {{ record.dapt.compliance }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="停药原因" v-if="record.dapt.stopReason" :span="2">
                  {{ record.dapt.stopReason }}
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <!-- 并发症记录 -->
            <div class="complications" v-if="record.complications.length > 0">
              <h5>并发症</h5>
              <el-tag
                v-for="comp in record.complications"
                :key="comp"
                type="danger"
                size="small"
                style="margin-right: 8px; margin-bottom: 8px;"
              >
                {{ comp }}
              </el-tag>
              <el-tag v-if="record.complications.length === 0" type="success" size="small">
                无并发症
              </el-tag>
            </div>

            <!-- 备注 -->
            <div class="notes" v-if="record.notes">
              <h5>备注</h5>
              <p>{{ record.notes }}</p>
            </div>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>

    <!-- DAPT治疗时间轴 -->
    <div class="dapt-timeline">
      <h4>DAPT治疗时间轴</h4>
      <div class="timeline-container">
        <div
          v-for="(item, index) in daptTimeline"
          :key="index"
          :class="['timeline-item', item.status]"
        >
          <div class="timeline-date">{{ item.date }}</div>
          <div class="timeline-content">
            <div class="timeline-title">{{ item.title }}</div>
            <div class="timeline-desc">{{ item.description }}</div>
          </div>
          <div v-if="index < daptTimeline.length - 1" class="timeline-line"></div>
        </div>
      </div>
    </div>

    <!-- 术后随访提醒 -->
    <div class="follow-up">
      <h4>术后随访计划</h4>
      <el-table :data="followUpSchedule" stripe style="width: 100%" size="small">
        <el-table-column prop="type" label="随访类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getFollowUpType(row.type)" size="small">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="scheduledDate" label="计划日期" width="110" />
        <el-table-column prop="items" label="检查项目" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getFollowUpStatusType(row.status)" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '待完成'"
              link
              type="primary"
              size="small"
              @click="handleCompleteFollowUp(row)"
            >
              完成
            </el-button>
            <el-button
              v-else
              link
              type="info"
              size="small"
              @click="handleViewFollowUp(row)"
            >
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 复查计划图表 -->
    <div class="review-chart">
      <h4>复查计划总览</h4>
      <div ref="reviewChartRef" class="chart-wrapper" style="height: 280px;"></div>
    </div>

    <!-- 临床指南 -->
    <el-card class="guideline-card">
      <template #header>
        <div class="card-header">
          <el-icon><Document /></el-icon>
          <span>DAPT治疗临床指南</span>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(guide, index) in daptGuidelines"
          :key="index"
          :type="guide.type"
          :timestamp="guide.title"
        >
          <p>{{ guide.content }}</p>
          <p v-if="guide.evidence" class="evidence">
            <strong>证据级别：</strong>{{ guide.evidence }}
          </p>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { Plus, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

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
const title = ref('冠脉介入记录')
const activeCollapse = ref<number[]>([0])
const reviewChartRef = ref<HTMLElement>()
let reviewChart: echarts.ECharts | null = null

// 支架信息接口
interface Stent {
  vessel: string
  segment: string
  diameter: string
  length: string
  type: string
  serialNumber: string
}

// DAPT信息接口
interface DAPT {
  aspirin: string
  p2y12Inhibitor: string
  plannedDuration: number
  startDate: string
  endDate: string
  compliance: string
  isRecommended: boolean
  stopReason?: string
}

// PCI手术记录接口
interface PCIRecord {
  id: string
  procedureDate: string
  hospital: string
  procedureType: string
  doctor: string
  anesthesia: string
  duration: string
  punctureSite: string
  stents: Stent[]
  dapt: DAPT
  complications: string[]
  status: string
  notes: string
}

// PCI手术记录
const pciRecords = ref<PCIRecord[]>([
  {
    id: 'PCI-2024-001',
    procedureDate: '2024-02-15',
    hospital: '北京阜外医院',
    procedureType: 'PCI支架植入术',
    doctor: '张医生',
    anesthesia: '局麻',
    duration: '45分钟',
    punctureSite: '右侧桡动脉',
    stents: [
      {
        vessel: 'LAD',
        segment: '近段',
        diameter: '3.0mm',
        length: '18mm',
        type: '药物洗脱支架',
        serialNumber: 'DES-2024-02845'
      },
      {
        vessel: 'LCX',
        segment: '中段',
        diameter: '2.75mm',
        length: '15mm',
        type: '药物洗脱支架',
        serialNumber: 'DES-2024-02846'
      }
    ],
    dapt: {
      aspirin: '阿司匹林 100mg qd',
      p2y12Inhibitor: '替格瑞洛 90mg bid',
      plannedDuration: 12,
      startDate: '2024-02-15',
      endDate: '2025-02-15',
      compliance: '规律服药',
      isRecommended: true
    },
    complications: [],
    status: '已出院',
    notes: '手术过程顺利，无并发症。术后建议双联抗血小板治疗至少12个月。'
  }
])

// DAPT时间轴
interface TimelineItem {
  date: string
  title: string
  description: string
  status: string
}

const daptTimeline = ref<TimelineItem[]>([
  {
    date: '2024-02-15',
    title: 'PCI手术',
    description: '植入2枚药物洗脱支架',
    status: 'completed'
  },
  {
    date: '2024-02-15',
    title: 'DAPT启动',
    description: '开始阿司匹林+替格瑞洛双抗治疗',
    status: 'completed'
  },
  {
    date: '2024-03-15',
    title: '术后1个月随访',
    description: '评估伤口愈合、药物耐受性',
    status: 'completed'
  },
  {
    date: '2024-05-15',
    title: '术后3个月随访',
    description: '评估心功能、复查心电图',
    status: 'pending'
  },
  {
    date: '2024-08-15',
    title: '术后6个月随访',
    description: '评估血管通畅、调整治疗方案',
    status: 'pending'
  },
  {
    date: '2025-02-15',
    title: 'DAPT疗程结束',
    description: '评估是否继续单抗治疗',
    status: 'pending'
  }
])

// 随访计划
interface FollowUpSchedule {
  type: string
  scheduledDate: string
  items: string
  status: string
  notes: string
}

const followUpSchedule = ref<FollowUpSchedule[]>([
  {
    type: '门诊随访',
    scheduledDate: '2024-05-15',
    items: '体格检查、心电图、超声心动图',
    status: '待完成',
    notes: '评估术后恢复情况'
  },
  {
    type: '门诊随访',
    scheduledDate: '2024-08-15',
    items: '体格检查、心电图、超声心动图、冠状动脉造影(必要时)',
    status: '待完成',
    notes: '评估支架通畅情况'
  },
  {
    type: '门诊随访',
    scheduledDate: '2025-02-15',
    items: '体格检查、心电图、评估DAPT停药指征',
    status: '待完成',
    notes: '决定是否继续单抗治疗'
  }
])

// DAPT指南
const daptGuidelines = ref([
  {
    type: 'primary',
    title: '药物支架DAPT疗程',
    content: '对于植入药物洗脱支架的患者，建议双联抗血小板治疗至少12个月（阿司匹林+P2Y12抑制剂）',
    evidence: 'IA级证据'
  },
  {
    type: 'warning',
    title: '出血风险高危患者',
    content: '对于出血风险高的患者，可根据临床情况缩短DAPT疗程至3-6个月',
    evidence: 'IIa级证据'
  },
  {
    type: 'success',
    title: '长期单抗治疗',
    content: 'DAPT疗程结束后，建议长期单抗治疗（阿司匹林或P2Y12抑制剂）以降低复发风险',
    evidence: 'IA级证据'
  },
  {
    type: 'info',
    title: 'P2Y12抑制剂选择',
    content: '替格瑞洛和氯吡格雷均可使用，替格瑞洛在预防缺血事件方面更具优势',
    evidence: 'I级证据'
  }
])

// DAPT状态
const daptStatus = computed(() => {
  if (pciRecords.value.length === 0) {
    return { type: 'info', message: '暂无PCI手术记录' }
  }

  const latestPCI = pciRecords.value[0]
  const today = new Date()
  const endDate = new Date(latestPCI.dapt.endDate)

  if (latestPCI.dapt.compliance !== '规律服药') {
    return { type: 'warning', message: 'DAPT治疗不规范，请按时服药' }
  }

  if (today > endDate) {
    return { type: 'warning', message: 'DAPT疗程已结束，建议咨询医生调整治疗方案' }
  }

  const daysRemaining = Math.ceil((endDate.getTime() - today.getTime()) / (1000 * 60 * 60 * 24))
  if (daysRemaining <= 30) {
    return { type: 'info', message: `DAPT疗程即将结束（${daysRemaining}天），请准备随访` }
  }

  return { type: 'success', message: `DAPT治疗中，预计${daysRemaining}天后结束` }
})

// 获取手术状态类型
function getProcedureStatusType(status: string): string {
  const map: Record<string, string> = {
    '已完成': 'success',
    '已出院': 'success',
    '进行中': 'primary',
    '计划中': 'info'
  }
  return map[status] || 'info'
}

// 获取DAPT状态类型
function getDaptStatusType(compliance: string): string {
  const map: Record<string, string> = {
    '规律服药': 'success',
    '偶尔漏服': 'warning',
    '自行停药': 'danger'
  }
  return map[compliance] || 'info'
}

// 获取随访类型
function getFollowUpType(type: string): string {
  const map: Record<string, string> = {
    '门诊随访': 'primary',
    '电话随访': 'info',
    '线上随访': 'success'
  }
  return map[type] || 'info'
}

// 获取随访状态类型
function getFollowUpStatusType(status: string): string {
  const map: Record<string, string> = {
    '已完成': 'success',
    '待完成': 'warning',
    '已逾期': 'danger'
  }
  return map[status] || 'info'
}

// 添加PCI手术记录
function handleAddPCI() {
  console.log('[PCIRecords] 添加PCI手术记录')
  ElMessage.info('打开PCI手术记录表单（待实现）')
  // TODO: 打开表单对话框
}

// 完成随访
function handleCompleteFollowUp(row: FollowUpSchedule) {
  console.log('[PCIRecords] 完成随访:', row)
  ElMessage.success('随访已标记为完成')
  row.status = '已完成'
}

// 查看随访详情
function handleViewFollowUp(row: FollowUpSchedule) {
  console.log('[PCIRecords] 查看随访详情:', row)
  ElMessage.info('随访详情（待实现）')
}

// 初始化复查计划图表
function initReviewChart() {
  if (!reviewChartRef.value) return

  reviewChart = echarts.init(reviewChartRef.value)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['门诊随访', '影像检查', '实验室检查']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['术后1月', '术后3月', '术后6月', '术后12月', '术后24月']
    },
    yAxis: {
      type: 'value',
      name: '检查项目数'
    },
    series: [
      {
        name: '门诊随访',
        type: 'bar',
        stack: 'total',
        data: [1, 1, 1, 1, 1]
      },
      {
        name: '影像检查',
        type: 'bar',
        stack: 'total',
        data: [1, 1, 1, 1, 0]
      },
      {
        name: '实验室检查',
        type: 'bar',
        stack: 'total',
        data: [1, 1, 1, 1, 1]
      }
    ]
  }

  reviewChart.setOption(option)
}

// 窗口大小变化时调整图表
function handleResize() {
  reviewChart?.resize()
}

// 监听props变化
watch(() => props.diseaseCode, (newCode) => {
  if (newCode && newCode !== 'CHD') {
    console.warn('[PCIRecords] 非冠心病疾病，组件可能不适用')
  }
}, { immediate: true })

onMounted(() => {
  // 初始化图表
  setTimeout(() => {
    initReviewChart()
  }, 100)

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  reviewChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.pci-records {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.records-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.records-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.status-alert {
  margin-bottom: 16px;
}

.pci-list,
.dapt-timeline,
.follow-up,
.review-chart {
  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }
}

.collapse-title {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;

  .procedure-date {
    font-weight: 500;
    color: #303133;
  }

  .procedure-type {
    color: #606266;
  }
}

.procedure-detail {
  padding: 16px;

  h5 {
    margin: 16px 0 12px 0;
    font-size: 13px;
    font-weight: 500;
    color: #303133;
  }

  .stent-info,
  .dapt-info,
  .complications,
  .notes {
    margin-top: 16px;
  }

  .notes p {
    margin: 0;
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
  }

  :deep(.el-descriptions__label) {
    font-weight: 500;
  }
}

.dapt-timeline {
  .timeline-container {
    position: relative;
    padding-left: 20px;
  }

  .timeline-item {
    position: relative;
    padding-left: 20px;
    padding-bottom: 24px;

    &:last-child {
      padding-bottom: 0;
    }

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 0;
      width: 12px;
      height: 12px;
      border-radius: 50%;
      background: #dcdfe6;
    }

    &.completed::before {
      background: #67c23a;
    }

    &.pending::before {
      background: #909399;
    }

    .timeline-line {
      position: absolute;
      left: 5px;
      top: 12px;
      width: 2px;
      height: calc(100% + 12px);
      background: #dcdfe6;
    }
  }

  .timeline-date {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
  }

  .timeline-title {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
    margin-bottom: 4px;
  }

  .timeline-desc {
    font-size: 13px;
    color: #606266;
  }
}

.chart-wrapper {
  width: 100%;
}

.guideline-card {
  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 500;
  }

  :deep(.el-timeline-item__timestamp) {
    font-size: 13px;
    font-weight: 500;
  }

  p {
    margin: 4px 0 0 0;
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
  }

  .evidence {
    font-size: 12px;
    color: #909399;
  }
}
</style>
