<template>
  <div class="functional-assessment">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">功能评估(HAQ-DI)</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加评估
          </el-button>
        </div>
      </template>

      <!-- 功能状态概览 -->
      <el-row :gutter="20" class="assessment-overview">
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">当前HAQ-DI评分</div>
            <div class="overview-value">{{ latestHAQ || '--' }}</div>
            <div class="overview-desc" :class="haqClass">{{ haqStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">功能状态</div>
            <div class="overview-value">{{ functionalStatus }}</div>
            <div class="overview-desc">{{ functionalDesc }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">生活质量影响</div>
            <div class="overview-value">{{ qualityImpact }}</div>
            <div class="overview-desc">{{ qualityDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- HAQ-DI评分趋势图 -->
      <div class="haq-trend">
        <h3>HAQ-DI评分趋势</h3>
        <div ref="chartRef" class="chart-container"></div>
      </div>

      <!-- 评估记录表 -->
      <el-table :data="records" style="width: 100%; margin-top: 20px">
        <el-table-column prop="assessDate" label="评估日期" width="120" />
        <el-table-column prop="totalScore" label="HAQ-DI总分" width="120" />
        <el-table-column label="穿衣" width="80">
          <template #default="{ row }">{{ row.dressing }}</template>
        </el-table-column>
        <el-table-column label="起床" width="80">
          <template #default="{ row }">{{ row.arising }}</template>
        </el-table-column>
        <el-table-column label="进食" width="80">
          <template #default="{ row }">{{ row.eating }}</template>
        </el-table-column>
        <el-table-column label="行走" width="80">
          <template #default="{ row }">{{ row.walking }}</template>
        </el-table-column>
        <el-table-column label="卫生" width="80">
          <template #default="{ row }">{{ row.hygiene }}</template>
        </el-table-column>
        <el-table-column label="握力" width="80">
          <template #default="{ row }">{{ row.reach }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加评估对话框 -->
    <el-dialog v-model="showAddDialog" title="HAQ-DI功能评估" width="800px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="评估日期">
          <el-date-picker v-model="form.assessDate" type="date" placeholder="选择日期" />
        </el-form-item>
        
        <el-divider content-position="left">请评估以下活动的困难程度 (0=无困难, 1=有些困难, 2=很困难, 3=无法完成)</el-divider>
        
        <el-form-item label="穿衣">
          <el-radio-group v-model="form.dressing">
            <el-radio :label="0">0</el-radio>
            <el-radio :label="1">1</el-radio>
            <el-radio :label="2">2</el-radio>
            <el-radio :label="3">3</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="起床">
          <el-radio-group v-model="form.arising">
            <el-radio :label="0">0</el-radio>
            <el-radio :label="1">1</el-radio>
            <el-radio :label="2">2</el-radio>
            <el-radio :label="3">3</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="进食">
          <el-radio-group v-model="form.eating">
            <el-radio :label="0">0</el-radio>
            <el-radio :label="1">1</el-radio>
            <el-radio :label="2">2</el-radio>
            <el-radio :label="3">3</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="行走">
          <el-radio-group v-model="form.walking">
            <el-radio :label="0">0</el-radio>
            <el-radio :label="1">1</el-radio>
            <el-radio :label="2">2</el-radio>
            <el-radio :label="3">3</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="卫生">
          <el-radio-group v-model="form.hygiene">
            <el-radio :label="0">0</el-radio>
            <el-radio :label="1">1</el-radio>
            <el-radio :label="2">2</el-radio>
            <el-radio :label="3">3</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="握力">
          <el-radio-group v-model="form.reach">
            <el-radio :label="0">0</el-radio>
            <el-radio :label="1">1</el-radio>
            <el-radio :label="2">2</el-radio>
            <el-radio :label="3">3</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addRecord">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

interface HAQRecord {
  id: string
  assessDate: string
  totalScore: number
  dressing: number
  arising: number
  eating: number
  walking: number
  hygiene: number
  reach: number
  notes?: string
}

const records = ref<HAQRecord[]>([])
const showAddDialog = ref(false)
const chartRef = ref<HTMLElement>()
let chartInstance: echarts.ECharts | null = null

const form = ref({
  assessDate: '',
  dressing: 0,
  arising: 0,
  eating: 0,
  walking: 0,
  hygiene: 0,
  reach: 0,
  notes: ''
})

const latestHAQ = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0].totalScore.toFixed(2)
})

const haqStatus = computed(() => {
  if (!latestHAQ.value) return '待评估'
  const score = parseFloat(latestHAQ.value)
  if (score < 0.5) return '轻度功能障碍'
  if (score < 1.5) return '中度功能障碍'
  return '重度功能障碍'
})

const haqClass = computed(() => {
  if (haqStatus.value === '轻度功能障碍') return 'status-mild'
  if (haqStatus.value === '中度功能障碍') return 'status-moderate'
  return 'status-severe'
})

const functionalStatus = computed(() => {
  if (!latestHAQ.value) return '--'
  const score = parseFloat(latestHAQ.value)
  if (score < 0.5) return '基本正常'
  if (score < 1.5) return '部分受限'
  return '明显受限'
})

const functionalDesc = computed(() => {
  if (!latestHAQ.value) return '待评估'
  return '日常生活能力评估'
})

const qualityImpact = computed(() => {
  if (!latestHAQ.value) return '--'
  const score = parseFloat(latestHAQ.value)
  if (score < 0.5) return '轻微'
  if (score < 1.5) return '中等'
  return '严重'
})

const qualityDesc = computed(() => {
  if (!latestHAQ.value) return '待评估'
  return '对生活质量的影响'
})

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      assessDate: '2026-03-15',
      totalScore: 0.8,
      dressing: 1,
      arising: 1,
      eating: 0,
      walking: 1,
      hygiene: 1,
      reach: 1,
      notes: '日常活动部分受限'
    }
  ]
  renderChart()
}

const renderChart = () => {
  if (!chartRef.value) return

  if (chartInstance) {
    chartInstance.dispose()
  }

  chartInstance = echarts.init(chartRef.value)

  const mockData = [
    { date: '2025-09', value: 1.5 },
    { date: '2025-12', value: 1.2 },
    { date: '2026-01', value: 1.0 },
    { date: '2026-02', value: 0.9 },
    { date: '2026-03', value: 0.8 }
  ]

  const option = {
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
      data: mockData.map(d => d.date),
      boundaryGap: false
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 3
    },
    series: [
      {
        name: 'HAQ-DI',
        type: 'line',
        data: mockData.map(d => d.value),
        smooth: true,
        lineStyle: { width: 3, color: '#667eea' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
            ]
          }
        }
      }
    ]
  }

  chartInstance.setOption(option)
}

const handleResize = () => {
  chartInstance?.resize()
}

const addRecord = async () => {
  try {
    const scores = [
      form.value.dressing,
      form.value.arising,
      form.value.eating,
      form.value.walking,
      form.value.hygiene,
      form.value.reach
    ]
    const totalScore = Math.max(...scores)

    const newRecord: HAQRecord = {
      id: Date.now().toString(),
      assessDate: form.value.assessDate,
      totalScore,
      dressing: form.value.dressing,
      arising: form.value.arising,
      eating: form.value.eating,
      walking: form.value.walking,
      hygiene: form.value.hygiene,
      reach: form.value.reach,
      notes: form.value.notes
    }
    records.value.unshift(newRecord)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
    renderChart()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const viewDetail = (row: HAQRecord) => {
  ElMessage.info(`查看记录: ${row.assessDate}`)
}

const deleteRecord = async (row: HAQRecord) => {
  try {
    await ElMessageBox.confirm('确定删除此记录？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    records.value = records.value.filter(r => r.id !== row.id)
    ElMessage.success('删除成功')
    renderChart()
  } catch {
    // 用户取消
  }
}

const resetForm = () => {
  form.value = {
    assessDate: '',
    dressing: 0,
    arising: 0,
    eating: 0,
    walking: 0,
    hygiene: 0,
    reach: 0,
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.functional-assessment {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: bold;
}

.assessment-overview {
  margin-bottom: 20px;
}

.overview-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.overview-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.overview-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.overview-desc {
  font-size: 12px;
  opacity: 0.8;
}

.status-mild { color: #67C23A; font-weight: bold; }
.status-moderate { color: #E6A23C; font-weight: bold; }
.status-severe { color: #F56C6C; font-weight: bold; }

.haq-trend {
  margin: 20px 0;
}

.haq-trend h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.chart-container {
  width: 100%;
  height: 300px;
}
</style>
