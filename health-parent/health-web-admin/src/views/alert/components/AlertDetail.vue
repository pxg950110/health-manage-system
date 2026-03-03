<template>
  <h-dialog v-model="visible" title="预警详情" width="800" @close="handleClose">
    <el-descriptions v-if="alertData" :column="2" border>
      <el-descriptions-item label="预警ID">{{ alertData.alertId }}</el-descriptions-item>
      <el-descriptions-item label="患者姓名">{{ alertData.patientName }}</el-descriptions-item>
      <el-descriptions-item label="预警类型">{{ alertData.alertType }}</el-descriptions-item>
      <el-descriptions-item label="预警级别">
        <el-tag :type="getLevelType(alertData.level)">
          {{ getLevelText(alertData.level) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="预警值">{{ alertData.alertValue }}</el-descriptions-item>
      <el-descriptions-item label="参考范围">{{ alertData.referenceRange }}</el-descriptions-item>
      <el-descriptions-item label="预警时间">{{ alertData.createdAt }}</el-descriptions-item>
      <el-descriptions-item label="预警状态">
        <el-tag :type="getStatusType(alertData.status)">
          {{ getStatusText(alertData.status) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="预警描述" :span="2">
        {{ alertData.description }}
      </el-descriptions-item>
      <el-descriptions-item label="处理建议" :span="2">
        {{ alertData.suggestion }}
      </el-descriptions-item>
    </el-descriptions>

    <!-- 趋势图 -->
    <div v-if="trendData.length" class="trend-chart">
      <div class="chart-title">健康指标趋势</div>
      <v-chart :option="chartOption" style="height: 250px" />
    </div>

    <!-- 处理记录 -->
    <div class="handle-records">
      <div class="records-title">处理记录</div>
      <el-timeline>
        <el-timeline-item
          v-for="record in handleRecords"
          :key="record.id"
          :timestamp="record.createdAt"
        >
          <div class="record-content">
            <span class="record-user">{{ record.handlerName }}</span>
            <span class="record-action">{{ record.action }}</span>
            <span class="record-remark" v-if="record.remark">：{{ record.remark }}</span>
          </div>
        </el-timeline-item>
      </el-timeline>
    </div>

    <template #footer>
      <el-button @click="handleClose">关闭</el-button>
      <el-button type="primary" @click="handleProcess" v-if="alertData?.status === 'pending'">
        立即处理
      </el-button>
    </template>
  </h-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import HDialog from '@/components/common/HDialog.vue'
import { getAlertDetail, getAlertTrend, getHandleRecords } from '@/api/alert'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { GridComponent, TooltipComponent, TitleComponent } from 'echarts/components'
import { LineChart } from 'echarts/charts'
import { CanvasRenderer } from 'echarts/renderers'

use([GridComponent, TooltipComponent, TitleComponent, LineChart, CanvasRenderer])

interface Props {
  modelValue: boolean
  alertId: string
}

const props = defineProps<Props>()
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  refresh: []
  process: [alertId: string]
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const alertData = ref<any>(null)
const trendData = ref<any[]>([])
const handleRecords = ref<any[]>([])

const chartOption = computed(() => ({
  tooltip: {
    trigger: 'axis'
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: trendData.value.map((d) => d.date)
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '检测值',
      type: 'line',
      data: trendData.value.map((d) => d.value),
      smooth: true,
      itemStyle: {
        color: '#409eff'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ]
        }
      }
    },
    {
      name: '参考上限',
      type: 'line',
      data: trendData.value.map(() => alertData.value?.maxValue || 0),
      itemStyle: { color: '#f56c6c' },
      lineStyle: { type: 'dashed' }
    },
    {
      name: '参考下限',
      type: 'line',
      data: trendData.value.map(() => alertData.value?.minValue || 0),
      itemStyle: { color: '#67c23a' },
      lineStyle: { type: 'dashed' }
    }
  ]
}))

async function fetchData() {
  if (!props.alertId) return

  try {
    // 获取预警详情
    const detailRes = await getAlertDetail(props.alertId)
    alertData.value = detailRes.data

    // 获取趋势数据
    const trendRes = await getAlertTrend(props.alertId)
    trendData.value = trendRes.data || []

    // 获取处理记录
    const recordsRes = await getHandleRecords(props.alertId)
    handleRecords.value = recordsRes.data || []
  } catch (error) {
    console.error('获取预警详情失败', error)
  }
}

function handleClose() {
  visible.value = false
}

function handleProcess() {
  emit('process', props.alertId)
  handleClose()
}

function getLevelType(level: string) {
  const typeMap: Record<string, string> = {
    critical: 'danger',
    high: 'warning',
    medium: '',
    low: 'info'
  }
  return typeMap[level] || ''
}

function getLevelText(level: string) {
  const textMap: Record<string, string> = {
    critical: '严重',
    high: '高',
    medium: '中',
    low: '低'
  }
  return textMap[level] || level
}

function getStatusType(status: string) {
  const typeMap: Record<string, string> = {
    pending: 'warning',
    processing: 'primary',
    completed: 'success',
    ignored: 'info'
  }
  return typeMap[status] || ''
}

function getStatusText(status: string) {
  const textMap: Record<string, string> = {
    pending: '待处理',
    processing: '处理中',
    completed: '已完成',
    ignored: '已忽略'
  }
  return textMap[status] || status
}

watch(() => props.modelValue, (val) => {
  if (val) {
    fetchData()
  }
})

watch(() => props.alertId, () => {
  if (props.modelValue) {
    fetchData()
  }
})
</script>

<style lang="scss" scoped>
.trend-chart,
.handle-records {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid $border-lighter;
}

.chart-title,
.records-title {
  font-size: 16px;
  font-weight: 500;
  color: $text-primary;
  margin-bottom: 16px;
}

.record-content {
  font-size: 14px;

  .record-user {
    font-weight: 500;
    color: $text-primary;
  }

  .record-action {
    color: $primary-color;
  }

  .record-remark {
    color: $text-secondary;
  }
}
</style>
