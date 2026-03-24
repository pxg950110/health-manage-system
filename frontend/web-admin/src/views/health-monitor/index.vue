<template>
  <div class="vital-sign-monitor">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>健康数据监测</h2>
        <el-tag v-if="patientInfo" type="info">{{ patientInfo.name }} - {{ patientInfo.patientNo }}</el-tag>
      </div>
      <div class="header-right">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          @change="handleDateRangeChange"
        />
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          录入数据
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card blood-pressure">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><DataLine /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                {{ latestRecord?.bloodPressureSystolic || '--' }}/{{ latestRecord?.bloodPressureDiastolic || '--' }}
                <span class="unit">mmHg</span>
              </div>
              <div class="stat-label">血压</div>
            </div>
            <el-tag v-if="latestRecord?.bloodPressureLevel" :type="getLevelType(latestRecord.bloodPressureLevel)" size="small">
              {{ getLevelLabel(latestRecord.bloodPressureLevel) }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card blood-glucose">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><SemiSelect /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                {{ latestRecord?.bloodGlucose || '--' }}
                <span class="unit">mmol/L</span>
              </div>
              <div class="stat-label">血糖</div>
            </div>
            <el-tag v-if="latestRecord?.bloodGlucoseType" size="small">
              {{ getGlucoseTypeLabel(latestRecord.bloodGlucoseType) }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card heart-rate">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><Promotion /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                {{ latestRecord?.heartRate || '--' }}
                <span class="unit">次/分</span>
              </div>
              <div class="stat-label">心率</div>
            </div>
            <el-tag v-if="latestRecord?.heartRhythm" size="small">
              {{ latestRecord.heartRhythm === 'regular' ? '规律' : '不规律' }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card weight">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                {{ latestRecord?.weight || '--' }}
                <span class="unit">kg</span>
              </div>
              <div class="stat-label">体重</div>
            </div>
            <el-tag v-if="latestRecord?.bmi" size="small">
              BMI: {{ latestRecord.bmi }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="charts-row">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>血压趋势</span>
              <el-radio-group v-model="bpChartDays" size="small" @change="loadBloodPressureTrend">
                <el-radio-button :value="7">7天</el-radio-button>
                <el-radio-button :value="30">30天</el-radio-button>
                <el-radio-button :value="90">90天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="bpChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>血糖趋势</span>
              <el-radio-group v-model="glucoseChartDays" size="small" @change="loadBloodGlucoseTrend">
                <el-radio-button :value="7">7天</el-radio-button>
                <el-radio-button :value="30">30天</el-radio-button>
                <el-radio-button :value="90">90天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="glucoseChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据列表 -->
    <el-card shadow="never" class="data-table-card">
      <template #header>
        <div class="card-header">
          <span>记录列表</span>
          <el-button type="primary" link @click="exportData">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="recordDate" label="记录时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.recordDate) }}
          </template>
        </el-table-column>
        <el-table-column label="血压(mmHg)" width="120">
          <template #default="{ row }">
            <template v-if="row.bloodPressureSystolic">
              <span :class="getLevelClass(row.bloodPressureLevel)">
                {{ row.bloodPressureSystolic }}/{{ row.bloodPressureDiastolic }}
              </span>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="血糖(mmol/L)" width="120">
          <template #default="{ row }">
            <template v-if="row.bloodGlucose">
              <span :class="getLevelClass(row.bloodGlucoseLevel)">
                {{ row.bloodGlucose }}
              </span>
              <el-tag size="small" type="info">{{ getGlucoseTypeLabel(row.bloodGlucoseType) }}</el-tag>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="心率(次/分)" width="100">
          <template #default="{ row }">
            <template v-if="row.heartRate">
              <span :class="getLevelClass(row.heartRateLevel)">{{ row.heartRate }}</span>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="血氧(%)" width="80">
          <template #default="{ row }">
            {{ row.spo2 || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="体温(℃)" width="80">
          <template #default="{ row }">
            {{ row.temperature || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="体重(kg)" width="80">
          <template #default="{ row }">
            {{ row.weight || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <!-- 录入对话框 -->
    <FormDialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑记录' : '录入数据'"
      width="800px"
      :confirm-loading="submitting"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="记录时间" prop="recordDate">
              <el-date-picker
                v-model="formData.recordDate"
                type="datetime"
                placeholder="选择日期时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="记录来源">
              <el-select v-model="formData.recordSource" style="width: 100%">
                <el-option label="手动录入" value="manual" />
                <el-option label="设备采集" value="device" />
                <el-option label="数据导入" value="import" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">血压</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="收缩压">
              <el-input-number v-model="formData.bloodPressureSystolic" :min="60" :max="250" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="舒张压">
              <el-input-number v-model="formData.bloodPressureDiastolic" :min="40" :max="150" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="测量体位">
              <el-select v-model="formData.bloodPressurePosition" placeholder="请选择" style="width: 100%">
                <el-option v-for="item in positionOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">血糖</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="血糖值">
              <el-input-number v-model="formData.bloodGlucose" :min="1" :max="35" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="血糖类型">
              <el-select v-model="formData.bloodGlucoseType" placeholder="请选择" style="width: 100%">
                <el-option v-for="item in glucoseTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">其他体征</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="心率">
              <el-input-number v-model="formData.heartRate" :min="30" :max="200" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="血氧">
              <el-input-number v-model="formData.spo2" :min="70" :max="100" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="体温">
              <el-input-number v-model="formData.temperature" :min="35" :max="42" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="体重(kg)">
              <el-input-number v-model="formData.weight" :min="20" :max="300" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="身高(cm)">
              <el-input-number v-model="formData.height" :min="50" :max="250" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="疼痛评分">
              <el-input-number v-model="formData.painScore" :min="0" :max="10" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input v-model="formData.notes" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Download, DataLine, SemiSelect, Promotion, User } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import FormDialog from '@/components/common/FormDialog.vue'
import {
  vitalSignApi,
  glucoseTypeOptions,
  positionOptions,
  getLevelType,
  getLevelLabel,
  type VitalSignRecord,
  type VitalSignFormData,
  type VitalSignTrendPoint
} from '@/api/vitalSign'

const route = useRoute()
const patientId = Number(route.query.patientId || route.params.patientId)

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<VitalSignRecord[]>([])
const latestRecord = ref<VitalSignRecord | null>(null)
const patientInfo = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 日期范围
const dateRange = ref<[string, string] | null>(null)

// 图表
const bpChartRef = ref<HTMLElement>()
const glucoseChartRef = ref<HTMLElement>()
const bpChartDays = ref(30)
const glucoseChartDays = ref(30)

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | null>(null)

const formRef = ref()
const formData = ref<VitalSignFormData>({
  recordDate: new Date().toISOString().slice(0, 19).replace('T', ' '),
  recordSource: 'manual'
})

const formRules = {
  recordDate: [{ required: true, message: '请选择记录时间', trigger: 'change' }]
}

// 加载数据
async function loadData() {
  if (!patientId) return
  loading.value = true
  try {
    const response = await vitalSignApi.getByPatientId(patientId, currentPage.value - 1, pageSize.value)
    tableData.value = response.records || []
    total.value = response.total || 0
  } catch (error) {
    console.error('Failed to load data:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 加载最新记录
async function loadLatest() {
  if (!patientId) return
  try {
    const response = await vitalSignApi.getLatest(patientId)
    latestRecord.value = response.data
  } catch (error) {
    console.error('Failed to load latest:', error)
  }
}

// 加载血压趋势
async function loadBloodPressureTrend() {
  if (!patientId) return
  try {
    const response = await vitalSignApi.getBloodPressureTrend(patientId, bpChartDays.value)
    renderBPChart(response.data || [])
  } catch (error) {
    console.error('Failed to load BP trend:', error)
  }
}

// 加载血糖趋势
async function loadBloodGlucoseTrend() {
  if (!patientId) return
  try {
    const response = await vitalSignApi.getBloodGlucoseTrend(patientId, glucoseChartDays.value)
    renderGlucoseChart(response.data || [])
  } catch (error) {
    console.error('Failed to load glucose trend:', error)
  }
}

// 渲染血压图表
function renderBPChart(data: VitalSignTrendPoint[]) {
  if (!bpChartRef.value) return
  const chart = echarts.init(bpChartRef.value)

  const dates = data.map(d => d.date)
  const systolic = data.map(d => d.systolic)
  const diastolic = data.map(d => d.diastolic)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收缩压', '舒张压'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', name: 'mmHg' },
    series: [
      {
        name: '收缩压',
        type: 'line',
        data: systolic,
        markLine: {
          data: [{ yAxis: 140, name: '上限', lineStyle: { color: '#E6A23C' } }]
        }
      },
      {
        name: '舒张压',
        type: 'line',
        data: diastolic,
        markLine: {
          data: [{ yAxis: 90, name: '上限', lineStyle: { color: '#E6A23C' } }]
        }
      }
    ]
  }

  chart.setOption(option)
}

// 渲染血糖图表
function renderGlucoseChart(data: VitalSignTrendPoint[]) {
  if (!glucoseChartRef.value) return
  const chart = echarts.init(glucoseChartRef.value)

  const dates = data.map(d => d.date)
  const values = data.map(d => d.value)

  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', name: 'mmol/L' },
    series: [
      {
        name: '血糖',
        type: 'line',
        data: values,
        markLine: {
          data: [
            { yAxis: 6.1, name: '空腹上限', lineStyle: { color: '#E6A23C' } },
            { yAxis: 7.8, name: '餐后上限', lineStyle: { color: '#F56C6C' } }
          ]
        }
      }
    ]
  }

  chart.setOption(option)
}

// 操作
function handleAdd() {
  isEdit.value = false
  currentId.value = null
  formData.value = {
    recordDate: new Date().toISOString().slice(0, 19).replace('T', ' '),
    recordSource: 'manual'
  }
  dialogVisible.value = true
}

function handleEdit(row: VitalSignRecord) {
  isEdit.value = true
  currentId.value = row.id
  formData.value = {
    recordDate: row.recordDate,
    recordSource: row.recordSource,
    bloodPressureSystolic: row.bloodPressureSystolic,
    bloodPressureDiastolic: row.bloodPressureDiastolic,
    bloodPressurePosition: row.bloodPressurePosition,
    bloodGlucose: row.bloodGlucose,
    bloodGlucoseType: row.bloodGlucoseType,
    heartRate: row.heartRate,
    heartRhythm: row.heartRhythm,
    spo2: row.spo2,
    temperature: row.temperature,
    respiratoryRate: row.respiratoryRate,
    weight: row.weight,
    height: row.height,
    waistCircumference: row.waistCircumference,
    hipCircumference: row.hipCircumference,
    painScore: row.painScore,
    consciousnessLevel: row.consciousnessLevel,
    notes: row.notes
  }
  dialogVisible.value = true
}

function handleView(row: VitalSignRecord) {
  // TODO: 实现详情查看
  console.log('View record:', row)
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true

    if (isEdit.value && currentId.value) {
      await vitalSignApi.update(currentId.value, formData.value)
      ElMessage.success('更新成功')
    } else {
      await vitalSignApi.create(patientId, formData.value)
      ElMessage.success('录入成功')
    }

    dialogVisible.value = false
    loadData()
    loadLatest()
    loadBloodPressureTrend()
    loadBloodGlucoseTrend()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}

function handleDateRangeChange() {
  // TODO: 按日期范围筛选
  loadData()
}

function exportData() {
  // TODO: 实现数据导出
  ElMessage.info('数据导出功能开发中')
}

// 工具函数
function formatDate(date: string) {
  if (!date) return '-'
  return date.replace('T', ' ').slice(0, 16)
}

function getGlucoseTypeLabel(type: string) {
  const option = glucoseTypeOptions.find(o => o.value === type)
  return option?.label || type
}

function getLevelClass(level: string) {
  if (level === 'critical') return 'level-critical'
  if (level === 'warning') return 'level-warning'
  return ''
}

onMounted(async () => {
  await loadData()
  await loadLatest()
  await nextTick()
  loadBloodPressureTrend()
  loadBloodGlucoseTrend()
})
</script>

<style scoped lang="scss">
.vital-sign-monitor {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    .header-left {
      display: flex;
      align-items: center;
      gap: 12px;

      h2 {
        margin: 0;
        font-size: 20px;
      }
    }

    .header-right {
      display: flex;
      gap: 12px;
    }
  }

  .stat-cards {
    margin-bottom: 16px;

    .stat-card {
      border-radius: 12px;

      .stat-content {
        display: flex;
        align-items: center;
        gap: 16px;

        .stat-icon {
          width: 56px;
          height: 56px;
          display: flex;
          align-items: center;
          justify-content: center;
          background: rgba(255, 255, 255, 0.2);
          border-radius: 12px;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 24px;
            font-weight: 700;

            .unit {
              font-size: 12px;
              font-weight: normal;
              opacity: 0.8;
              margin-left: 4px;
            }
          }

          .stat-label {
            font-size: 14px;
            opacity: 0.9;
            margin-top: 4px;
          }
        }
      }

      &.blood-pressure :deep(.el-card__body) {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
        color: #fff;
      }

      &.blood-glucose :deep(.el-card__body) {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
        color: #fff;
      }

      &.heart-rate :deep(.el-card__body) {
        background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
        color: #fff;
      }

      &.weight :deep(.el-card__body) {
        background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
        color: #333;
      }
    }
  }

  .charts-row {
    margin-bottom: 16px;

    .chart-card {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .chart-container {
        height: 300px;
      }
    }
  }

  .data-table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .level-critical {
    color: #f56c6c;
    font-weight: bold;
  }

  .level-warning {
    color: #e6a23c;
    font-weight: bold;
  }
}
</style>
