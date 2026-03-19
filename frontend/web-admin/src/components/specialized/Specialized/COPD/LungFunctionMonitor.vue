<template>
  <div class="lung-function-monitor">
    <!-- 标题栏 -->
    <div class="monitor-header">
      <h3>
        <el-icon><DataAnalysis /></el-icon>
        肺功能监测
      </h3>
      <el-button type="primary" size="small" @click="handleAddRecord">
        <el-icon><Plus /></el-icon>
        添加检查记录
      </el-button>
    </div>

    <!-- GOLD分级概览 -->
    <el-row :gutter="16" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">当前GOLD分级</div>
          <div class="stat-value" :class="goldStageClass">
            {{ currentGoldStage }}
          </div>
          <div class="stat-desc">{{ goldStageDesc }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">FEV1占预计值</div>
          <div class="stat-value">{{ latestFev1Percent }}%</div>
          <div class="stat-desc">最近检查</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">CAT评分</div>
          <div class="stat-value" :class="catScoreClass">{{ latestCatScore }}</div>
          <div class="stat-desc">{{ catScoreDesc }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">急性加重风险</div>
          <div class="stat-value" :class="exacerbationRiskClass">
            {{ exacerbationRiskText }}
          </div>
          <div class="stat-desc">{{ exacerbationRiskDesc }}</div>
        </el-card>
      </el-card>
      </el-col>
    </el-row>

    <!-- 添加/编辑记录对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑肺功能记录' : '添加肺功能记录'"
      width="700px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="检查日期" prop="testDate">
              <el-date-picker
                v-model="formData.testDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">肺功能指标</el-divider>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="FEV1实测值" prop="fev1">
              <el-input-number
                v-model="formData.fev1"
                :precision="2"
                :min="0"
                :max="10"
                placeholder="L"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="FEV1预计值" prop="fev1Predicted">
              <el-input-number
                v-model="formData.fev1Predicted"
                :precision="2"
                :min="0"
                :max="10"
                placeholder="L"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="FEV1%预计">
              <el-input-number
                :model-value="calculatedFev1Percent"
                :precision="1"
                :disabled="true"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="FVC实测值" prop="fvc">
              <el-input-number
                v-model="formData.fvc"
                :precision="2"
                :min="0"
                :max="10"
                placeholder="L"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="FVC预计值" prop="fvcPredicted">
              <el-input-number
                v-model="formData.fvcPredicted"
                :precision="2"
                :min="0"
                :max="10"
                placeholder="L"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="FEV1/FVC">
              <el-input-number
                :model-value="calculatedFev1FvcRatio"
                :precision="1"
                :disabled="true"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">症状评估</el-divider>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="mMRC评分">
              <el-slider
                v-model="formData.mmrcScore"
                :min="0"
                :max="4"
                :marks="mmrcMarks"
                show-stops
              />
              <div class="score-desc">{{ mmrcDesc }}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="CAT评分">
              <el-slider
                v-model="formData.catScore"
                :min="0"
                :max="40"
                :marks="catMarks"
                show-stops
              />
              <div class="score-desc">{{ catDesc }}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input
            v-model="formData.notes"
            type="textarea"
            :rows="2"
            placeholder="其他备注信息"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRecord" :loading="saving">
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 肺功能趋势图 -->
    <el-card shadow="never" class="chart-card">
      <template #header>
        <div class="card-header">
          <span>肺功能趋势</span>
          <el-radio-group v-model="chartRange" size="small">
            <el-radio-button label="3">近3个月</el-radio-button>
            <el-radio-button label="6">近6个月</el-radio-button>
            <el-radio-button label="12">近1年</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <div ref="chartRef" class="chart-container"></div>
    </el-card>

    <!-- 历史记录表格 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <span>检查记录历史</span>
      </template>
      <el-table
        :data="lungFunctionRecords"
        stripe
        style="width: 100%"
        size="small"
        v-loading="loading"
      >
        <el-table-column prop="testDate" label="检查日期" width="110" />
        <el-table-column label="FEV1" width="150">
          <template #default="{ row }">
            {{ row.fev1 }}L / {{ row.fev1Percent }}%
          </template>
        </el-table-column>
        <el-table-column label="FVC" width="150">
          <template #default="{ row }">
            {{ row.fvc }}L / {{ row.fvcPercent }}%
          </template>
        </el-table-column>
        <el-table-column prop="fev1FvcRatio" label="FEV1/FVC" width="100">
          <template #default="{ row }">
            {{ row.fev1FvcRatio }}%
          </template>
        </el-table-column>
        <el-table-column prop="goldStage" label="GOLD分级" width="100">
          <template #default="{ row }">
            <el-tag :type="getGoldStageType(row.goldStage)" size="small">
              {{ formatGoldStage(row.goldStage) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="mmrcScore" label="mMRC" width="80" />
        <el-table-column prop="catScore" label="CAT" width="80">
          <template #default="{ row }">
            <span :class="getCatScoreClass(row.catScore)">{{ row.catScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEditRecord(row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDeleteRecord(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, DataAnalysis } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { copdApi, type LungFunctionRecord } from '@/api/copd'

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
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const chartRange = ref('6')
const formRef = ref<FormInstance>()
const chartRef = ref<HTMLElement>()
let chartInstance: echarts.ECharts | null = null

// 表单数据
const formData = ref({
  testDate: '',
  fev1: 0,
  fev1Predicted: 0,
  fvc: 0,
  fvcPredicted: 0,
  mmrcScore: 0,
  catScore: 0,
  notes: ''
})

// 表单验证规则
const formRules: FormRules = {
  testDate: [{ required: true, message: '请选择检查日期', trigger: 'change' }],
  fev1: [{ required: true, message: '请输入FEV1实测值', trigger: 'blur' }],
  fev1Predicted: [{ required: true, message: '请输入FEV1预计值', trigger: 'blur' }],
  fvc: [{ required: true, message: '请输入FVC实测值', trigger: 'blur' }],
  fvcPredicted: [{ required: true, message: '请输入FVC预计值', trigger: 'blur' }]
}

// 肺功能记录数据
const lungFunctionRecords = ref<LungFunctionRecord[]>([])

// 计算属性
const calculatedFev1Percent = computed(() => {
  if (formData.value.fev1Predicted > 0) {
    return parseFloat(((formData.value.fev1 / formData.value.fev1Predicted) * 100).toFixed(1))
  }
  return 0
})

const calculatedFev1FvcRatio = computed(() => {
  if (formData.value.fvc > 0) {
    return parseFloat(((formData.value.fev1 / formData.value.fvc) * 100).toFixed(1))
  }
  return 0
})

const currentGoldStage = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    const latest = lungFunctionRecords.value[0]
    return formatGoldStage(latest.goldStage)
  }
  return '--'
})

const goldStageClass = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    return getGoldStageClass(lungFunctionRecords.value[0].goldStage)
  }
  return ''
})

const goldStageDesc = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    return getGoldStageDescription(lungFunctionRecords.value[0].goldStage)
  }
  return '暂无数据'
})

const latestFev1Percent = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    return lungFunctionRecords.value[0].fev1Percent
  }
  return '--'
})

const latestCatScore = computed(() => {
  if (lungFunctionRecords.value.length > 0 && lungFunctionRecords.value[0].catScore !== undefined) {
    return lungFunctionRecords.value[0].catScore
  }
  return '--'
})

const catScoreClass = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    const score = lungFunctionRecords.value[0].catScore || 0
    return getCatScoreClass(score)
  }
  return ''
})

const catScoreDesc = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    const score = lungFunctionRecords.value[0].catScore || 0
    return getCatScoreDescription(score)
  }
  return '暂无数据'
})

const exacerbationRiskText = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    return lungFunctionRecords.value[0].exacerbationRisk === 'HIGH' ? '高风险' : '低风险'
  }
  return '--'
})

const exacerbationRiskClass = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    return lungFunctionRecords.value[0].exacerbationRisk === 'HIGH' ? 'risk-high' : 'risk-low'
  }
  return ''
})

const exacerbationRiskDesc = computed(() => {
  if (lungFunctionRecords.value.length > 0) {
    return lungFunctionRecords.value[0].exacerbationRisk === 'HIGH' 
      ? '过去1年≥2次急性加重' 
      : '过去1年<2次急性加重'
  }
  return '暂无数据'
})

// mMRC评分说明
const mmrcMarks = {
  0: '0',
  1: '1',
  2: '2',
  3: '3',
  4: '4'
}

const mmrcDesc = computed(() => {
  const descriptions = [
    '只有在剧烈运动时才会气促',
    '在平地快走或爬小坡时气促',
    '由于气促，比同龄人走得慢',
    '走100米后需要停下来喘气',
    '穿脱衣服时都感到气促'
  ]
  return descriptions[formData.value.mmrcScore] || ''
})

// CAT评分说明
const catMarks = {
  0: '0',
  10: '10',
  20: '20',
  30: '30',
  40: '40'
}

const catDesc = computed(() => {
  return getCatScoreDescription(formData.value.catScore)
})

// 辅助函数
function formatGoldStage(stage: string): string {
  const map: Record<string, string> = {
    'GOLD_I': 'GOLD I',
    'GOLD_II': 'GOLD II',
    'GOLD_III': 'GOLD III',
    'GOLD_IV': 'GOLD IV'
  }
  return map[stage] || stage
}

function getGoldStageType(stage: string): string {
  const map: Record<string, string> = {
    'GOLD_I': 'success',
    'GOLD_II': 'warning',
    'GOLD_III': 'danger',
    'GOLD_IV': 'danger'
  }
  return map[stage] || 'info'
}

function getGoldStageClass(stage: string): string {
  const map: Record<string, string> = {
    'GOLD_I': 'stage-i',
    'GOLD_II': 'stage-ii',
    'GOLD_III': 'stage-iii',
    'GOLD_IV': 'stage-iv'
  }
  return map[stage] || ''
}

function getGoldStageDescription(stage: string): string {
  const map: Record<string, string> = {
    'GOLD_I': '轻度（FEV1≥80%）',
    'GOLD_II': '中度（50%≤FEV1<80%）',
    'GOLD_III': '重度（30%≤FEV1<50%）',
    'GOLD_IV': '极重度（FEV1<30%）'
  }
  return map[stage] || '暂无数据'
}

function getCatScoreClass(score: number): string {
  if (score < 10) return 'cat-low'
  if (score < 20) return 'cat-medium'
  if (score < 30) return 'cat-high'
  return 'cat-very-high'
}

function getCatScoreDescription(score: number): string {
  if (score < 10) return '影响很小'
  if (score < 20) return '中等影响'
  if (score < 30) return '严重影响'
  return '非常严重影响'
}

// 事件处理
function handleAddRecord() {
  isEditing.value = false
  editingId.value = null
  formData.value = {
    testDate: new Date().toISOString().split('T')[0],
    fev1: 0,
    fev1Predicted: 0,
    fvc: 0,
    fvcPredicted: 0,
    mmrcScore: 0,
    catScore: 0,
    notes: ''
  }
  dialogVisible.value = true
}

function handleEditRecord(row: LungFunctionRecord) {
  isEditing.value = true
  editingId.value = row.id || null
  formData.value = {
    testDate: row.testDate,
    fev1: row.fev1,
    fev1Predicted: row.fev1Predicted,
    fvc: row.fvc,
    fvcPredicted: row.fvcPredicted,
    mmrcScore: row.mmrcScore || 0,
    catScore: row.catScore || 0,
    notes: row.notes || ''
  }
  dialogVisible.value = true
}

async function handleSaveRecord() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    saving.value = true
    try {
      const patientId = props.patientData?.id || 0
      const recordData: Omit<LungFunctionRecord, 'id' | 'patientId'> = {
        testDate: formData.value.testDate,
        fev1: formData.value.fev1,
        fev1Predicted: formData.value.fev1Predicted,
        fev1Percent: calculatedFev1Percent.value,
        fvc: formData.value.fvc,
        fvcPredicted: formData.value.fvcPredicted,
        fvcPercent: formData.value.fvcPredicted > 0 
          ? parseFloat(((formData.value.fvc / formData.value.fvcPredicted) * 100).toFixed(1))
          : 0,
        fev1FvcRatio: calculatedFev1FvcRatio.value,
        goldStage: copdApi.calculateGoldStage(calculatedFev1Percent.value),
        mmrcScore: formData.value.mmrcScore,
        catScore: formData.value.catScore,
        exacerbationRisk: 'LOW',
        notes: formData.value.notes
      }
      
      if (isEditing.value && editingId.value) {
        await copdApi.updateLungFunctionRecord(patientId, editingId.value, recordData)
        ElMessage.success('记录更新成功')
      } else {
        await copdApi.addLungFunctionRecord(patientId, recordData)
        ElMessage.success('记录添加成功')
      }
      
      dialogVisible.value = false
      loadLungFunctionRecords()
    } catch (error) {
      console.error('保存记录失败:', error)
      ElMessage.error('保存记录失败')
    } finally {
      saving.value = false
    }
  })
}

async function handleDeleteRecord(row: LungFunctionRecord) {
  try {
    await ElMessageBox.confirm('确定要删除该记录吗？', '确认删除', {
      type: 'warning'
    })
    
    const patientId = props.patientData?.id || 0
    await copdApi.deleteLungFunctionRecord(patientId, row.id!)
    ElMessage.success('记录删除成功')
    loadLungFunctionRecords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除记录失败:', error)
      ElMessage.error('删除记录失败')
    }
  }
}

// 数据加载
async function loadLungFunctionRecords() {
  if (!props.patientData?.id) {
    // 使用测试数据
    loadTestData()
    return
  }
  
  loading.value = true
  try {
    const response = await copdApi.getLungFunctionRecords(props.patientData.id)
    lungFunctionRecords.value = response.data || []
    updateChart()
  } catch (error) {
    console.error('加载肺功能记录失败:', error)
    // 加载测试数据
    loadTestData()
  } finally {
    loading.value = false
  }
}

function loadTestData() {
  lungFunctionRecords.value = [
    {
      id: 1,
      patientId: 1,
      testDate: '2024-03-15',
      fev1: 1.85,
      fev1Predicted: 3.2,
      fev1Percent: 57.8,
      fvc: 3.2,
      fvcPredicted: 4.0,
      fvcPercent: 80.0,
      fev1FvcRatio: 57.8,
      goldStage: 'GOLD_II',
      mmrcScore: 2,
      catScore: 15,
      exacerbationRisk: 'LOW',
      notes: '病情稳定'
    },
    {
      id: 2,
      patientId: 1,
      testDate: '2024-02-20',
      fev1: 1.75,
      fev1Predicted: 3.2,
      fev1Percent: 54.7,
      fvc: 3.1,
      fvcPredicted: 4.0,
      fvcPercent: 77.5,
      fev1FvcRatio: 56.5,
      goldStage: 'GOLD_II',
      mmrcScore: 2,
      catScore: 18,
      exacerbationRisk: 'LOW',
      notes: '症状较前改善'
    },
    {
      id: 3,
      patientId: 1,
      testDate: '2024-01-18',
      fev1: 1.68,
      fev1Predicted: 3.2,
      fev1Percent: 52.5,
      fvc: 3.0,
      fvcPredicted: 4.0,
      fvcPercent: 75.0,
      fev1FvcRatio: 56.0,
      goldStage: 'GOLD_II',
      mmrcScore: 3,
      catScore: 22,
      exacerbationRisk: 'HIGH',
      notes: '急性加重后复查'
    },
    {
      id: 4,
      patientId: 1,
      testDate: '2023-12-10',
      fev1: 1.92,
      fev1Predicted: 3.2,
      fev1Percent: 60.0,
      fvc: 3.3,
      fvcPredicted: 4.0,
      fvcPercent: 82.5,
      fev1FvcRatio: 58.2,
      goldStage: 'GOLD_II',
      mmrcScore: 1,
      catScore: 12,
      exacerbationRisk: 'LOW',
      notes: '规律用药，控制良好'
    }
  ]
  updateChart()
}

// 图表初始化
function initChart() {
  if (!chartRef.value) return
  
  chartInstance = echarts.init(chartRef.value)
  updateChart()
  
  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
}

function updateChart() {
  if (!chartInstance || lungFunctionRecords.value.length === 0) return
  
  const sortedRecords = [...lungFunctionRecords.value].sort(
    (a, b) => new Date(a.testDate).getTime() - new Date(b.testDate).getTime()
  )
  
  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['FEV1%预计值', 'FVC%预计值', 'FEV1/FVC', 'CAT评分'],
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '60',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: sortedRecords.map(r => r.testDate),
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '%',
        min: 0,
        max: 100,
        position: 'left'
      },
      {
        type: 'value',
        name: 'CAT评分',
        min: 0,
        max: 40,
        position: 'right'
      }
    ],
    series: [
      {
        name: 'FEV1%预计值',
        type: 'line',
        data: sortedRecords.map(r => r.fev1Percent),
        smooth: true,
        itemStyle: { color: '#409EFF' },
        markLine: {
          data: [
            { yAxis: 80, name: 'GOLD I界值', lineStyle: { color: '#67C23A' } },
            { yAxis: 50, name: 'GOLD II界值', lineStyle: { color: '#E6A23C' } },
            { yAxis: 30, name: 'GOLD III界值', lineStyle: { color: '#F56C6C' } }
          ],
          silent: true
        }
      },
      {
        name: 'FVC%预计值',
        type: 'line',
        data: sortedRecords.map(r => r.fvcPercent),
        smooth: true,
        itemStyle: { color: '#67C23A' }
      },
      {
        name: 'FEV1/FVC',
        type: 'line',
        data: sortedRecords.map(r => r.fev1FvcRatio),
        smooth: true,
        itemStyle: { color: '#E6A23C' }
      },
      {
        name: 'CAT评分',
        type: 'bar',
        yAxisIndex: 1,
        data: sortedRecords.map(r => r.catScore),
        itemStyle: { color: '#909399', opacity: 0.6 }
      }
    ]
  }
  
  chartInstance.setOption(option)
}

// 生命周期
onMounted(() => {
  loadLungFunctionRecords()
  nextTick(() => {
    initChart()
  })
})

// 监听
watch(chartRange, () => {
  loadLungFunctionRecords()
})

watch(() => props.patientData, () => {
  loadLungFunctionRecords()
}, { deep: true })
</script>

<style scoped lang="scss">
.lung-function-monitor {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.monitor-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  h3 {
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 0;
    font-size: 16px;
    font-weight: 500;
    color: #303133;
  }
}

.overview-cards {
  .stat-card {
    text-align: center;

    :deep(.el-card__body) {
      padding: 16px;
    }

    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }

    .stat-value {
      font-size: 24px;
      font-weight: 600;
      color: #303133;

      &.stage-i { color: #67C23A; }
      &.stage-ii { color: #E6A23C; }
      &.stage-iii { color: #F56C6C; }
      &.stage-iv { color: #F56C6C; }

      &.cat-low { color: #67C23A; }
      &.cat-medium { color: #E6A23C; }
      &.cat-high { color: #F56C6C; }
      &.cat-very-high { color: #F56C6C; }

      &.risk-low { color: #67C23A; }
      &.risk-high { color: #F56C6C; }
    }

    .stat-desc {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.score-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.chart-card {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .chart-container {
    height: 300px;
    width: 100%;
  }
}

.table-card {
  .cat-low { color: #67C23A; }
  .cat-medium { color: #E6A23C; }
  .cat-high { color: #F56C6C; }
  .cat-very-high { color: #F56C6C; font-weight: 600; }
}
</style>
