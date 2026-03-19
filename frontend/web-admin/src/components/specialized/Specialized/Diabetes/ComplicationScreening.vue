<template>
  <div class="complication-screening">
    <!-- 头部 -->
    <div class="screening-header">
      <h3>{{ title }}</h3>
      <el-button type="primary" size="small" @click="handleAddScreening">
        <el-icon><Plus /></el-icon>
        添加筛查记录
      </el-button>
    </div>

    <!-- 筛查概览 -->
    <el-row :gutter="16" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon><View /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">视网膜病变</div>
              <div class="stat-value" :class="getScreeningStatusClass(retinalScreening.status)">
                {{ retinalScreening.statusText }}
              </div>
              <div class="stat-date">{{ retinalScreening.lastDate || '未筛查' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon><Operation /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">肾病</div>
              <div class="stat-value" :class="getScreeningStatusClass(nephropathyScreening.status)">
                {{ nephropathyScreening.statusText }}
              </div>
              <div class="stat-date">{{ nephropathyScreening.lastDate || '未筛查' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon><Connection /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">神经病变</div>
              <div class="stat-value" :class="getScreeningStatusClass(neuropathyScreening.status)">
                {{ neuropathyScreening.statusText }}
              </div>
              <div class="stat-date">{{ neuropathyScreening.lastDate || '未筛查' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">糖尿病足</div>
              <div class="stat-value" :class="getScreeningStatusClass(footScreening.status)">
                {{ footScreening.statusText }}
              </div>
              <div class="stat-date">{{ footScreening.lastDate || '未筛查' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待筛查提醒 -->
    <el-card v-if="dueScreenings.length > 0" class="alert-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span><el-icon><Bell /></el-icon> 待筛查提醒</span>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="item in dueScreenings"
          :key="item.type"
          :timestamp="item.dueDate"
          :type="item.overdue ? 'danger' : 'warning'"
          placement="top"
        >
          <div class="screening-reminder">
            <el-tag :type="item.overdue ? 'danger' : 'warning'" size="small">{{ item.type }}</el-tag>
            <span class="reminder-text">{{ item.message }}</span>
            <el-button type="primary" link size="small" @click="handleStartScreening(item.type)">
              立即筛查
            </el-button>
          </div>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 筛查记录列表 -->
    <el-card class="records-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>筛查记录</span>
          <el-space>
            <el-select v-model="screeningTypeFilter" placeholder="筛查类型" clearable size="small" style="width: 150px">
              <el-option label="全部" value="" />
              <el-option label="视网膜病变" value="retinal" />
              <el-option label="肾病" value="nephropathy" />
              <el-option label="神经病变" value="neuropathy" />
              <el-option label="糖尿病足" value="foot" />
              <el-option label="心血管" value="cardiovascular" />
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
      <el-table :data="filteredScreenings" stripe style="width: 100%" size="small">
        <el-table-column prop="screeningDate" label="筛查日期" width="110" />
        <el-table-column prop="screeningType" label="筛查类型" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="getScreeningTypeTagType(row.screeningType)">
              {{ getScreeningTypeName(row.screeningType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="筛查结果" width="100">
          <template #default="{ row }">
            <el-tag :type="getResultTagType(row.result)" size="small">
              {{ row.result }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="findings" label="发现" show-overflow-tooltip min-width="200" />
        <el-table-column prop="indicators" label="指标" min-width="250">
          <template #default="{ row }">
            <div v-if="row.indicators">
              <div v-for="(value, key) in row.indicators" :key="key" class="indicator-item">
                <span class="indicator-key">{{ key }}:</span>
                <span :class="getIndicatorValueClass(key, value)">{{ value }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="nextScreeningDate" label="下次筛查" width="110" />
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">详情</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 筛查计划 -->
    <el-card class="plan-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>筛查计划</span>
          <el-button type="primary" link size="small" @click="handleEditPlan">编辑计划</el-button>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="视网膜病变筛查">
          每年一次眼底检查
        </el-descriptions-item>
        <el-descriptions-item label="肾病筛查">
          每6-12个月检测尿微量白蛋白、血肌酐
        </el-descriptions-item>
        <el-descriptions-item label="神经病变筛查">
          每年神经功能评估
        </el-descriptions-item>
        <el-descriptions-item label="糖尿病足筛查">
          每年足部检查
        </el-descriptions-item>
        <el-descriptions-item label="心血管筛查">
          每年心血管风险评估
        </el-descriptions-item>
        <el-descriptions-item label="其他检查">
          根据患者具体情况安排
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 添加/编辑筛查对话框 -->
    <el-dialog
      v-model="screeningDialogVisible"
      :title="editingScreening ? '编辑筛查记录' : '添加筛查记录'"
      width="800px"
      @close="resetScreeningForm"
    >
      <el-form :model="screeningForm" :rules="screeningRules" ref="screeningFormRef" label-width="110px">
        <el-form-item label="筛查类型" prop="screeningType">
          <el-select v-model="screeningForm.screeningType" placeholder="选择筛查类型" style="width: 100%" @change="handleScreeningTypeChange">
            <el-option label="视网膜病变" value="retinal" />
            <el-option label="肾病" value="nephropathy" />
            <el-option label="神经病变" value="neuropathy" />
            <el-option label="糖尿病足" value="foot" />
            <el-option label="心血管" value="cardiovascular" />
          </el-select>
        </el-form-item>
        <el-form-item label="筛查日期" prop="screeningDate">
          <el-date-picker
            v-model="screeningForm.screeningDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="筛查结果" prop="result">
          <el-select v-model="screeningForm.result" placeholder="选择结果" style="width: 100%">
            <el-option label="正常" value="正常" />
            <el-option label="异常" value="异常" />
            <el-option label="可疑" value="可疑" />
            <el-option label="未完成" value="未完成" />
          </el-select>
        </el-form-item>

        <!-- 动态指标字段 -->
        <div v-if="screeningForm.screeningType === 'nephropathy'" class="indicators-section">
          <el-form-item label="尿微量白蛋白" prop="indicators.microalbumin">
            <el-input-number v-model="screeningForm.indicators.microalbumin" :min="0" :precision="2" style="width: 200px" />
            <span style="margin-left: 8px">mg/L (正常: <30 mg/L)</span>
          </el-form-item>
          <el-form-item label="血肌酐" prop="indicators.creatinine">
            <el-input-number v-model="screeningForm.indicators.creatinine" :min="0" :precision="0" style="width: 200px" />
            <span style="margin-left: 8px">μmol/L (正常: 53-115)</span>
          </el-form-item>
          <el-form-item label="eGFR" prop="indicators.egfr">
            <el-input-number v-model="screeningForm.indicators.egfr" :min="0" :max="200" :precision="0" style="width: 200px" />
            <span style="margin-left: 8px">ml/min/1.73m² (正常: ≥90)</span>
          </el-form-item>
        </div>

        <div v-if="screeningForm.screeningType === 'cardiovascular'" class="indicators-section">
          <el-form-item label="血压" prop="indicators.bloodPressure">
            <el-input v-model="screeningForm.indicators.bloodPressure" placeholder="例如：130/80 mmHg" style="width: 200px" />
          </el-form-item>
          <el-form-item label="总胆固醇" prop="indicators.totalCholesterol">
            <el-input-number v-model="screeningForm.indicators.totalCholesterol" :min="0" :precision="2" style="width: 200px" />
            <span style="margin-left: 8px">mmol/L</span>
          </el-form-item>
          <el-form-item label="LDL-C" prop="indicators.ldl">
            <el-input-number v-model="screeningForm.indicators.ldl" :min="0" :precision="2" style="width: 200px" />
            <span style="margin-left: 8px">mmol/L</span>
          </el-form-item>
          <el-form-item label="心电图" prop="indicators.ecg">
            <el-select v-model="screeningForm.indicators.ecg" placeholder="选择结果" style="width: 200px">
              <el-option label="正常" value="正常" />
              <el-option label="异常" value="异常" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="发现" prop="findings">
          <el-input v-model="screeningForm.findings" type="textarea" :rows="3" placeholder="描述筛查发现的问题" />
        </el-form-item>
        <el-form-item label="建议" prop="recommendations">
          <el-input v-model="screeningForm.recommendations" type="textarea" :rows="2" placeholder="治疗或随访建议" />
        </el-form-item>
        <el-form-item label="下次筛查日期" prop="nextScreeningDate">
          <el-date-picker
            v-model="screeningForm.nextScreeningDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注" prop="notes">
          <el-input v-model="screeningForm.notes" type="textarea" :rows="2" placeholder="其他信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="screeningDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveScreening">保存</el-button>
      </template>
    </el-dialog>

    <!-- 筛查详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="筛查详情"
      width="700px"
    >
      <div v-if="selectedScreening" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="筛查日期">{{ selectedScreening.screeningDate }}</el-descriptions-item>
          <el-descriptions-item label="筛查类型">
            <el-tag :type="getScreeningTypeTagType(selectedScreening.screeningType)" size="small">
              {{ getScreeningTypeName(selectedScreening.screeningType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="筛查结果">
            <el-tag :type="getResultTagType(selectedScreening.result)" size="small">
              {{ selectedScreening.result }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="下次筛查">{{ selectedScreening.nextScreeningDate || '未设置' }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="selectedScreening.indicators" class="indicators-detail">
          <h4>检查指标</h4>
          <el-descriptions :column="1" border>
            <el-descriptions-item
              v-for="(value, key) in selectedScreening.indicators"
              :key="key"
              :label="key"
            >
              <span :class="getIndicatorValueClass(key, value)">{{ value }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="findings-detail">
          <h4>发现</h4>
          <p>{{ selectedScreening.findings || '无异常发现' }}</p>
        </div>

        <div class="recommendations-detail">
          <h4>建议</h4>
          <p>{{ selectedScreening.recommendations || '暂无建议' }}</p>
        </div>

        <div v-if="selectedScreening.notes" class="notes-detail">
          <h4>备注</h4>
          <p>{{ selectedScreening.notes }}</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { Plus, View, Operation, Connection, Warning, Bell } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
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
const title = ref('糖尿病并发症筛查')
const screeningTypeFilter = ref('')
const dateRange = ref<[Date, Date] | null>(null)

// 对话框状态
const screeningDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const editingScreening = ref<ScreeningRecord | null>(null)
const selectedScreening = ref<ScreeningRecord | null>(null)

// 筛查记录
const screenings = ref<ScreeningRecord[]>([])

// 筛查状态概览
const retinalScreening = ref<ScreeningStatus>({ status: 'none', statusText: '未筛查', lastDate: '' })
const nephropathyScreening = ref<ScreeningStatus>({ status: 'none', statusText: '未筛查', lastDate: '' })
const neuropathyScreening = ref<ScreeningStatus>({ status: 'none', statusText: '未筛查', lastDate: '' })
const footScreening = ref<ScreeningStatus>({ status: 'none', statusText: '未筛查', lastDate: '' })

// 表单
const screeningFormRef = ref()
const screeningForm = ref<ScreeningRecord>({
  screeningType: '',
  screeningDate: '',
  result: '',
  findings: '',
  indicators: {},
  recommendations: '',
  nextScreeningDate: '',
  notes: ''
})

// 表单验证规则
const screeningRules = {
  screeningType: [{ required: true, message: '请选择筛查类型', trigger: 'change' }],
  screeningDate: [{ required: true, message: '请选择筛查日期', trigger: 'change' }],
  result: [{ required: true, message: '请选择筛查结果', trigger: 'change' }]
}

// 类型定义
interface ScreeningRecord {
  id?: number
  patientId?: number
  screeningType: string
  screeningDate: string
  result: string
  findings?: string
  indicators?: Record<string, any>
  recommendations?: string
  nextScreeningDate?: string
  notes?: string
}

interface ScreeningStatus {
  status: 'normal' | 'abnormal' | 'none' | 'overdue'
  statusText: string
  lastDate: string
}

interface DueScreening {
  type: string
  dueDate: string
  overdue: boolean
  message: string
}

// 计算属性
const filteredScreenings = computed(() => {
  let result = [...screenings.value]

  if (screeningTypeFilter.value) {
    result = result.filter(s => s.screeningType === screeningTypeFilter.value)
  }

  if (dateRange.value) {
    const [start, end] = dateRange.value
    const startDate = new Date(start).getTime()
    const endDate = new Date(end).getTime()

    result = result.filter(s => {
      const screeningDate = new Date(s.screeningDate).getTime()
      return screeningDate >= startDate && screeningDate <= endDate
    })
  }

  return result
})

const dueScreenings = computed<DueScreening[]>(() => {
  const due: DueScreening[] = []
  const now = new Date()

  const checkDue = (
    screeningType: string,
    typeName: string,
    screening: ScreeningStatus,
    intervalMonths: number
  ) => {
    if (screening.lastDate) {
      const lastDate = new Date(screening.lastDate)
      const dueDate = new Date(lastDate.getTime() + intervalMonths * 30 * 24 * 60 * 60 * 1000)
      const isOverdue = dueDate < now

      due.push({
        type: typeName,
        dueDate: dueDate.toISOString().split('T')[0],
        overdue: isOverdue,
        message: isOverdue
          ? `上次${typeName}筛查已超过${intervalMonths}个月，建议尽快复查`
          : `下次${typeName}筛查时间：${dueDate.toISOString().split('T')[0]}`
      })
    } else {
      due.push({
        type: typeName,
        dueDate: now.toISOString().split('T')[0],
        overdue: true,
        message: `尚未进行${typeName}筛查，建议尽快安排`
      })
    }
  }

  checkDue('retinal', '视网膜病变', retinalScreening.value, 12)
  checkDue('nephropathy', '肾病', nephropathyScreening.value, 9)
  checkDue('neuropathy', '神经病变', neuropathyScreening.value, 12)
  checkDue('foot', '糖尿病足', footScreening.value, 12)

  return due
})

// 获取筛查类型名称
function getScreeningTypeName(type: string): string {
  const names: Record<string, string> = {
    'retinal': '视网膜病变',
    'nephropathy': '肾病',
    'neuropathy': '神经病变',
    'foot': '糖尿病足',
    'cardiovascular': '心血管'
  }
  return names[type] || type
}

// 获取筛查类型标签类型
function getScreeningTypeTagType(type: string): string {
  const map: Record<string, string> = {
    'retinal': 'danger',
    'nephropathy': 'success',
    'neuropathy': 'warning',
    'foot': 'info',
    'cardiovascular': 'primary'
  }
  return map[type] || ''
}

// 获取结果标签类型
function getResultTagType(result: string): string {
  const map: Record<string, string> = {
    '正常': 'success',
    '异常': 'danger',
    '可疑': 'warning',
    '未完成': 'info'
  }
  return map[result] || ''
}

// 获取筛查状态样式类
function getScreeningStatusClass(status: string): string {
  const map: Record<string, string> = {
    'normal': 'status-normal',
    'abnormal': 'status-abnormal',
    'none': 'status-none',
    'overdue': 'status-overdue'
  }
  return map[status] || ''
}

// 获取指标值样式类
function getIndicatorValueClass(key: string, value: any): string {
  if (key === '尿微量白蛋白' || key === 'microalbumin') {
    if (value >= 30) return 'text-danger'
    if (value >= 20) return 'text-warning'
  }
  if (key === '血肌酐' || key === 'creatinine') {
    if (value > 115) return 'text-danger'
    if (value > 100) return 'text-warning'
  }
  if (key === 'eGFR') {
    if (value < 60) return 'text-danger'
    if (value < 90) return 'text-warning'
  }
  if (key === '总胆固醇' || key === 'totalCholesterol') {
    if (value > 6.2) return 'text-danger'
    if (value > 5.2) return 'text-warning'
  }
  if (key === 'LDL-C' || key === 'ldl') {
    if (value > 4.1) return 'text-danger'
    if (value > 3.4) return 'text-warning'
  }
  return 'text-success'
}

// 加载数据
async function loadData() {
  try {
    if (!props.patientId) {
      console.warn('[ComplicationScreening] 缺少患者ID，使用测试数据')
      loadTestData()
      return
    }

    const res = await diabetesApi.getComplicationScreenings(props.patientId)

    if (res.data) {
      screenings.value = res.data || []
      updateScreeningStatus()
    }
  } catch (error) {
    console.error('[ComplicationScreening] 加载数据失败:', error)
    ElMessage.error('加载数据失败，使用测试数据')
    loadTestData()
  }
}

// 加载测试数据
function loadTestData() {
  const now = new Date()

  screenings.value = [
    {
      id: 1,
      patientId: props.patientId,
      screeningType: 'retinal',
      screeningDate: new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      result: '正常',
      findings: '眼底无明显异常，未见微血管瘤、出血、渗出等病变',
      indicators: {
        'DR分期': '无明显糖尿病视网膜病变',
        '黄斑水肿': '无'
      },
      recommendations: '建议每年复查眼底',
      nextScreeningDate: new Date(now.getTime() + 335 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      notes: ''
    },
    {
      id: 2,
      patientId: props.patientId,
      screeningType: 'nephropathy',
      screeningDate: new Date(now.getTime() - 60 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      result: '异常',
      findings: '尿微量白蛋白轻度升高',
      indicators: {
        '尿微量白蛋白': 45,
        '血肌酐': 98,
        'eGFR': 85
      },
      recommendations: '控制血糖血压，3个月后复查',
      nextScreeningDate: new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      notes: '患者血压控制良好'
    },
    {
      id: 3,
      patientId: props.patientId,
      screeningType: 'neuropathy',
      screeningDate: new Date(now.getTime() - 90 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      result: '正常',
      findings: '神经功能评估正常',
      indicators: {
        '振动感觉阈值': '正常',
        '温度觉': '正常',
        '踝反射': '正常'
      },
      recommendations: '建议每年复查',
      nextScreeningDate: new Date(now.getTime() + 275 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      notes: ''
    },
    {
      id: 4,
      patientId: props.patientId,
      screeningType: 'foot',
      screeningDate: new Date(now.getTime() - 120 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      result: '正常',
      findings: '足部检查无异常',
      indicators: {
        '足背动脉': '可触及',
        '皮肤完整性': '良好',
        '感觉': '正常'
      },
      recommendations: '注意足部护理，每天检查',
      nextScreeningDate: new Date(now.getTime() + 245 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      notes: ''
    },
    {
      id: 5,
      patientId: props.patientId,
      screeningType: 'cardiovascular',
      screeningDate: new Date(now.getTime() - 150 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      result: '可疑',
      findings: '血压偏高，血脂轻度异常',
      indicators: {
        '血压': '138/88 mmHg',
        '总胆固醇': 5.6,
        'LDL-C': 3.5,
        '心电图': '正常'
      },
      recommendations: '控制饮食，适当运动，3个月后复查',
      nextScreeningDate: new Date(now.getTime() + 215 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      notes: ''
    }
  ]

  updateScreeningStatus()
}

// 更新筛查状态
function updateScreeningStatus() {
  const updateStatus = (type: string, ref: any) => {
    const typeScreenings = screenings.value.filter(s => s.screeningType === type)
    if (typeScreenings.length === 0) {
      ref.value = { status: 'none', statusText: '未筛查', lastDate: '' }
      return
    }

    const latest = typeScreenings.sort((a, b) =>
      new Date(b.screeningDate).getTime() - new Date(a.screeningDate).getTime()
    )[0]

    if (latest.result === '正常') {
      ref.value = { status: 'normal', statusText: '正常', lastDate: latest.screeningDate }
    } else if (latest.result === '异常') {
      ref.value = { status: 'abnormal', statusText: '异常', lastDate: latest.screeningDate }
    } else if (latest.result === '可疑') {
      ref.value = { status: 'abnormal', statusText: '可疑', lastDate: latest.screeningDate }
    } else {
      ref.value = { status: 'none', statusText: '未完成', lastDate: latest.screeningDate }
    }
  }

  updateStatus('retinal', retinalScreening)
  updateStatus('nephropathy', nephropathyScreening)
  updateStatus('neuropathy', neuropathyScreening)
  updateStatus('foot', footScreening)
}

// 事件处理
function handleAddScreening() {
  editingScreening.value = null
  screeningForm.value = {
    screeningType: '',
    screeningDate: new Date().toISOString().split('T')[0],
    result: '',
    findings: '',
    indicators: {},
    recommendations: '',
    nextScreeningDate: '',
    notes: ''
  }
  screeningDialogVisible.value = true
}

function handleEdit(record: ScreeningRecord) {
  editingScreening.value = record
  screeningForm.value = { ...record }
  screeningDialogVisible.value = true
}

function handleDelete(record: ScreeningRecord) {
  ElMessageBox.confirm('确定要删除这条筛查记录吗？', '确认删除', {
    type: 'warning'
  }).then(async () => {
    try {
      if (props.patientId && record.id) {
        await diabetesApi.deleteComplicationScreening(props.patientId, record.id)
      }
      screenings.value = screenings.value.filter(s => s.id !== record.id)
      updateScreeningStatus()
      ElMessage.success('删除成功')
    } catch (error) {
      console.error('[ComplicationScreening] 删除失败:', error)
      ElMessage.error('删除失败')
    }
  })
}

function handleViewDetail(record: ScreeningRecord) {
  selectedScreening.value = record
  detailDialogVisible.value = true
}

async function handleSaveScreening() {
  try {
    await screeningFormRef.value.validate()

    if (editingScreening.value && editingScreening.value.id) {
      if (props.patientId) {
        await diabetesApi.updateComplicationScreening(props.patientId, editingScreening.value.id, screeningForm.value)
      }
      const index = screenings.value.findIndex(s => s.id === editingScreening.value!.id)
      if (index !== -1) {
        screenings.value[index] = { ...screenings.value[index], ...screeningForm.value }
      }
    } else {
      if (props.patientId) {
        const res = await diabetesApi.createComplicationScreening(props.patientId, screeningForm.value)
        if (res.data) {
          screeningForm.value.id = res.data.id
        }
      }
      screenings.value.unshift({
        ...screeningForm.value,
        id: screenings.value.length + 1,
        patientId: props.patientId
      })
    }

    screeningDialogVisible.value = false
    ElMessage.success('保存成功')
    updateScreeningStatus()
  } catch (error) {
    console.error('[ComplicationScreening] 保存失败:', error)
    ElMessage.error('保存失败')
  }
}

function resetScreeningForm() {
  screeningFormRef.value?.resetFields()
}

function handleScreeningTypeChange(type: string) {
  // 重置指标
  screeningForm.value.indicators = {}

  // 根据类型设置默认的下次筛查日期
  const now = new Date()
  let nextDate = new Date(now.getTime())

  if (type === 'retinal') {
    nextDate.setMonth(nextDate.getMonth() + 12)
  } else if (type === 'nephropathy') {
    nextDate.setMonth(nextDate.getMonth() + 6)
  } else if (type === 'neuropathy') {
    nextDate.setMonth(nextDate.getMonth() + 12)
  } else if (type === 'foot') {
    nextDate.setMonth(nextDate.getMonth() + 12)
  } else if (type === 'cardiovascular') {
    nextDate.setMonth(nextDate.getMonth() + 12)
  }

  screeningForm.value.nextScreeningDate = nextDate.toISOString().split('T')[0]
}

function handleStartScreening(type: string) {
  handleAddScreening()
  screeningForm.value.screeningType = type
  handleScreeningTypeChange(type)
}

function handleEditPlan() {
  ElMessage.info('编辑筛查计划功能开发中...')
}

// 监听变化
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
.complication-screening {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.screening-header {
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
    gap: 12px;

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
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 4px;

        &.status-normal {
          color: #67C23A;
        }

        &.status-abnormal {
          color: #F56C6C;
        }

        &.status-none {
          color: #909399;
        }

        &.status-overdue {
          color: #E6A23C;
        }
      }

      .stat-date {
        font-size: 12px;
        color: #C0C4CC;
      }
    }
  }
}

.alert-card,
.records-card,
.plan-card {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;

    span {
      font-weight: 500;
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  :deep(.el-card__header) {
    padding: 12px 16px;
    background: #fef0f0;
  }
}

.alert-card {
  :deep(.el-card__header) {
    background: #fdf6ec;
  }
}

.screening-reminder {
  display: flex;
  align-items: center;
  gap: 12px;

  .reminder-text {
    flex: 1;
    font-size: 14px;
    color: #606266;
  }
}

.indicator-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  margin-bottom: 4px;

  .indicator-key {
    color: #909399;
    font-weight: 500;
  }
}

.indicators-section {
  background: #f5f7fa;
  padding: 12px 16px;
  border-radius: 4px;
  margin: 8px 0;
}

.detail-content {
  h4 {
    margin: 16px 0 12px 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }

  p {
    margin: 0;
    color: #606266;
    line-height: 1.6;
  }
}

.indicators-detail,
.findings-detail,
.recommendations-detail,
.notes-detail {
  margin-top: 16px;
}

.text-success {
  color: #67C23A;
}

.text-warning {
  color: #E6A23C;
}

.text-danger {
  color: #F56C6C;
}
</style>
