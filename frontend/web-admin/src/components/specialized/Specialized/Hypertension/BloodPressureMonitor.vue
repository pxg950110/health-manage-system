<template>
  <div class="blood-pressure-monitor">
    <!-- 页面标题 -->
    <el-card class="header-card">
      <div class="header-content">
        <div class="title-section">
          <el-icon class="icon"><Odometer /></el-icon>
          <h2>血压监测</h2>
        </div>
        <p class="description">定期监测血压，守护心血管健康</p>
      </div>
    </el-card>

    <!-- 数据录入表单 -->
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span class="header-title">录入血压数据</span>
          <el-tag type="info" size="small">手动录入</el-tag>
        </div>
      </template>
      
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        class="bp-form"
      >
        <el-row :gutter="20">
          <!-- 收缩压 -->
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="收缩压" prop="systolicPressure">
              <el-input-number
                v-model="formData.systolicPressure"
                :min="90"
                :max="200"
                :step="1"
                placeholder="90-200"
                style="width: 100%"
              />
              <span class="unit">mmHg</span>
            </el-form-item>
          </el-col>

          <!-- 舒张压 -->
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="舒张压" prop="diastolicPressure">
              <el-input-number
                v-model="formData.diastolicPressure"
                :min="60"
                :max="130"
                :step="1"
                placeholder="60-130"
                style="width: 100%"
              />
              <span class="unit">mmHg</span>
            </el-form-item>
          </el-col>

          <!-- 心率 -->
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="心率" prop="heartRate">
              <el-input-number
                v-model="formData.heartRate"
                :min="40"
                :max="150"
                :step="1"
                placeholder="40-150"
                style="width: 100%"
              />
              <span class="unit">次/分</span>
            </el-form-item>
          </el-col>

          <!-- 测量时间 -->
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="测量时间" prop="measurementTime">
              <el-date-picker
                v-model="formData.measurementTime"
                type="datetime"
                placeholder="选择日期时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>

          <!-- 测量位置 -->
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="测量位置" prop="measurementPosition">
              <el-select
                v-model="formData.measurementPosition"
                placeholder="请选择"
                style="width: 100%"
              >
                <el-option
                  v-for="item in positionOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <!-- 测量状态 -->
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="测量状态" prop="measurementState">
              <el-select
                v-model="formData.measurementState"
                placeholder="请选择"
                style="width: 100%"
              >
                <el-option
                  v-for="item in stateOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <!-- 测量手臂 -->
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="测量手臂" prop="measurementArm">
              <el-radio-group v-model="formData.measurementArm">
                <el-radio label="left">左臂</el-radio>
                <el-radio label="right">右臂</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>

          <!-- 备注 -->
          <el-col :xs="24" :sm="24" :md="16">
            <el-form-item label="备注" prop="notes">
              <el-input
                v-model="formData.notes"
                type="textarea"
                :rows="2"
                placeholder="记录特殊情况（如：服药后、运动后等）"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 提交按钮 -->
        <el-form-item class="submit-btn">
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            <el-icon><CircleCheck /></el-icon>
            保存记录
          </el-button>
          <el-button @click="resetForm">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计信息 -->
    <el-card class="stats-card" v-if="stats">
      <template #header>
        <div class="card-header">
          <span class="header-title">数据统计</span>
          <el-tag type="success" size="small">最近30天</el-tag>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6">
          <div class="stat-item">
            <div class="stat-label">平均收缩压</div>
            <div class="stat-value">{{ stats.avgSystolic || '--' }}</div>
            <div class="stat-unit">mmHg</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="stat-item">
            <div class="stat-label">平均舒张压</div>
            <div class="stat-value">{{ stats.avgDiastolic || '--' }}</div>
            <div class="stat-unit">mmHg</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="stat-item">
            <div class="stat-label">平均心率</div>
            <div class="stat-value">{{ stats.avgHeartRate || '--' }}</div>
            <div class="stat-unit">次/分</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="stat-item">
            <div class="stat-label">记录总数</div>
            <div class="stat-value">{{ stats.totalRecords || 0 }}</div>
            <div class="stat-unit">条</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="stat-item">
            <div class="stat-label">异常记录</div>
            <div class="stat-value abnormal">{{ stats.abnormalCount || 0 }}</div>
            <div class="stat-unit">条</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="stat-item">
            <div class="stat-label">异常率</div>
            <div class="stat-value">{{ stats.abnormalRate || 0 }}%</div>
            <div class="stat-unit"></div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="stat-item">
            <div class="stat-label">最高收缩压</div>
            <div class="stat-value warning">{{ stats.maxSystolic || '--' }}</div>
            <div class="stat-unit">mmHg</div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="stat-item">
            <div class="stat-label">最低收缩压</div>
            <div class="stat-value">{{ stats.minSystolic || '--' }}</div>
            <div class="stat-unit">mmHg</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 历史记录列表 -->
    <el-card class="records-card">
      <template #header>
        <div class="card-header">
          <span class="header-title">历史记录</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索记录"
              style="width: 200px; margin-right: 10px;"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button @click="loadRecords" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="filteredRecords"
        style="width: 100%"
        v-loading="loading"
        stripe
        :default-sort="{ prop: 'measurementTime', order: 'descending' }"
      >
        <el-table-column
          prop="measurementTime"
          label="测量时间"
          width="180"
          sortable
        >
          <template #default="{ row }">
            {{ formatDate(row.measurementTime) }}
          </template>
        </el-table-column>

        <el-table-column label="血压值" width="150">
          <template #default="{ row }">
            <div class="bp-value">
              <span :class="getBPClass(row)">
                {{ row.systolicPressure }}/{{ row.diastolicPressure }}
              </span>
              <el-tag
                v-if="row.isAbnormal"
                type="danger"
                size="small"
                style="margin-left: 5px;"
              >
                异常
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column
          prop="heartRate"
          label="心率"
          width="100"
        >
          <template #default="{ row }">
            {{ row.heartRate ? `${row.heartRate} 次/分` : '--' }}
          </template>
        </el-table-column>

        <el-table-column
          prop="measurementPosition"
          label="测量位置"
          width="120"
        >
          <template #default="{ row }">
            {{ getPositionLabel(row.measurementPosition) }}
          </template>
        </el-table-column>

        <el-table-column
          prop="measurementState"
          label="测量状态"
          width="120"
        >
          <template #default="{ row }">
            {{ getStateLabel(row.measurementState) }}
          </template>
        </el-table-column>

        <el-table-column
          prop="bpLevel"
          label="血压等级"
          width="150"
        >
          <template #default="{ row }">
            <el-tag
              :color="getBPLevelColor(row.bpLevel)"
              style="color: white;"
            >
              {{ getBPLevelLabel(row.bpLevel) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          prop="notes"
          label="备注"
          min-width="150"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            {{ row.notes || '--' }}
          </template>
        </el-table-column>

        <el-table-column
          label="操作"
          width="120"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              type="danger"
              link
              @click="handleDelete(row)"
            >
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalRecords"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Odometer,
  CircleCheck,
  RefreshLeft,
  Search,
  Refresh,
  Delete
} from '@element-plus/icons-vue'
import type {
  BloodPressureRecord,
  BloodPressureFormData,
  BloodPressureStats,
  BloodPressureLevel
} from '@/types/hypertension'
import {
  MeasurementPosition,
  MeasurementState,
  MEASUREMENT_POSITION_OPTIONS,
  MEASUREMENT_STATE_OPTIONS,
  DEFAULT_BP_VALIDATION_RULES,
  BP_LEVEL_CONFIG
} from '@/types/hypertension'

// Props
interface Props {
  patientId?: number
}

const props = withDefaults(defineProps<Props>(), {
  patientId: undefined
})

// 响应式数据
const formRef = ref<FormInstance>()
const submitting = ref(false)
const loading = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const totalRecords = ref(0)

// 表单数据
const formData = reactive<BloodPressureFormData>({
  systolicPressure: null,
  diastolicPressure: null,
  heartRate: null,
  measurementTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
  measurementPosition: MeasurementPosition.HOME,
  measurementArm: 'left',
  measurementState: MeasurementState.RESTING,
  notes: ''
})

// 历史记录
const records = ref<BloodPressureRecord[]>([])

// 统计数据
const stats = ref<BloodPressureStats | null>(null)

// 选项数据
const positionOptions = MEASUREMENT_POSITION_OPTIONS
const stateOptions = MEASUREMENT_STATE_OPTIONS

// 表单验证规则
const formRules: FormRules = {
  systolicPressure: [
    { required: true, message: '请输入收缩压', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value < 90 || value > 200) {
          callback(new Error(DEFAULT_BP_VALIDATION_RULES.systolicRange.message))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  diastolicPressure: [
    { required: true, message: '请输入舒张压', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value < 60 || value > 130) {
          callback(new Error(DEFAULT_BP_VALIDATION_RULES.diastolicRange.message))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  heartRate: [
    {
      validator: (rule, value, callback) => {
        if (value && (value < 40 || value > 150)) {
          callback(new Error(DEFAULT_BP_VALIDATION_RULES.heartRateRange!.message))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  measurementTime: [
    { required: true, message: '请选择测量时间', trigger: 'change' }
  ]
}

// 计算属性：过滤后的记录
const filteredRecords = computed(() => {
  if (!searchKeyword.value) return records.value
  
  const keyword = searchKeyword.value.toLowerCase()
  return records.value.filter(record => {
    return (
      record.notes?.toLowerCase().includes(keyword) ||
      formatDate(record.measurementTime).includes(keyword) ||
      getPositionLabel(record.measurementPosition).includes(keyword) ||
      getStateLabel(record.measurementState).includes(keyword)
    )
  })
})

// 工具函数：判断血压等级
const getBPLevel = (systolic: number, diastolic: number): BloodPressureLevel => {
  if (systolic < 120 && diastolic < 80) {
    return BloodPressureLevel.NORMAL
  } else if (systolic < 140 && diastolic < 90) {
    return BloodPressureLevel.HIGH_NORMAL
  } else if (systolic < 160 || diastolic < 100) {
    return BloodPressureLevel.GRADE_1
  } else if (systolic < 180 || diastolic < 110) {
    return BloodPressureLevel.GRADE_2
  } else {
    return BloodPressureLevel.GRADE_3
  }
}

// 工具函数：判断是否异常
const isAbnormal = (systolic: number, diastolic: number): boolean => {
  return systolic >= 140 || diastolic >= 90 || systolic < 90 || diastolic < 60
}

// 工具函数：格式化日期
const formatDate = (dateStr: string): string => {
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 工具函数：获取位置标签
const getPositionLabel = (position?: MeasurementPosition): string => {
  if (!position) return '--'
  const option = positionOptions.find(opt => opt.value === position)
  return option?.label || '--'
}

// 工具函数：获取状态标签
const getStateLabel = (state?: MeasurementState): string => {
  if (!state) return '--'
  const option = stateOptions.find(opt => opt.value === state)
  return option?.label || '--'
}

// 工具函数：获取血压等级标签
const getBPLevelLabel = (level?: BloodPressureLevel): string => {
  if (!level) return '--'
  return BP_LEVEL_CONFIG[level]?.label || '--'
}

// 工具函数：获取血压等级颜色
const getBPLevelColor = (level?: BloodPressureLevel): string => {
  if (!level) return '#909399'
  return BP_LEVEL_CONFIG[level]?.color || '#909399'
}

// 工具函数：获取血压值样式类
const getBPClass = (record: BloodPressureRecord): string => {
  if (record.isAbnormal) return 'bp-abnormal'
  if (record.bpLevel === BloodPressureLevel.HIGH_NORMAL) return 'bp-warning'
  return 'bp-normal'
}

// 保存到localStorage
const saveToStorage = (record: BloodPressureRecord): void => {
  try {
    const storageKey = `bp_records_${props.patientId || 'default'}`
    const stored = localStorage.getItem(storageKey)
    const records: BloodPressureRecord[] = stored ? JSON.parse(stored) : []
    records.unshift(record)
    localStorage.setItem(storageKey, JSON.stringify(records))
  } catch (error) {
    console.error('保存记录失败:', error)
    throw error
  }
}

// 从localStorage加载记录
const loadFromStorage = (): BloodPressureRecord[] => {
  try {
    const storageKey = `bp_records_${props.patientId || 'default'}`
    const stored = localStorage.getItem(storageKey)
    return stored ? JSON.parse(stored) : []
  } catch (error) {
    console.error('加载记录失败:', error)
    return []
  }
}

// 从localStorage删除记录
const deleteFromStorage = (recordId: string): void => {
  try {
    const storageKey = `bp_records_${props.patientId || 'default'}`
    const stored = localStorage.getItem(storageKey)
    const records: BloodPressureRecord[] = stored ? JSON.parse(stored) : []
    const index = records.findIndex(r => r.id === recordId)
    if (index !== -1) {
      records.splice(index, 1)
      localStorage.setItem(storageKey, JSON.stringify(records))
    }
  } catch (error) {
    console.error('删除记录失败:', error)
    throw error
  }
}

// 计算统计数据
const calculateStats = (records: BloodPressureRecord[]): BloodPressureStats => {
  if (records.length === 0) {
    return {
      avgSystolic: 0,
      avgDiastolic: 0,
      avgHeartRate: 0,
      maxSystolic: 0,
      minSystolic: 0,
      maxDiastolic: 0,
      minDiastolic: 0,
      totalRecords: 0,
      abnormalCount: 0,
      normalCount: 0,
      abnormalRate: 0
    }
  }

  const systolicValues = records.map(r => r.systolicPressure)
  const diastolicValues = records.map(r => r.diastolicPressure)
  const heartRateValues = records.map(r => r.heartRate).filter(Boolean) as number[]
  const abnormalRecords = records.filter(r => r.isAbnormal)

  return {
    avgSystolic: Math.round(systolicValues.reduce((a, b) => a + b, 0) / records.length),
    avgDiastolic: Math.round(diastolicValues.reduce((a, b) => a + b, 0) / records.length),
    avgHeartRate: heartRateValues.length > 0 
      ? Math.round(heartRateValues.reduce((a, b) => a + b, 0) / heartRateValues.length)
      : 0,
    maxSystolic: Math.max(...systolicValues),
    minSystolic: Math.min(...systolicValues),
    maxDiastolic: Math.max(...diastolicValues),
    minDiastolic: Math.min(...diastolicValues),
    totalRecords: records.length,
    abnormalCount: abnormalRecords.length,
    normalCount: records.length - abnormalRecords.length,
    abnormalRate: Math.round((abnormalRecords.length / records.length) * 100)
  }
}

// 加载记录
const loadRecords = async (): Promise<void> => {
  loading.value = true
  try {
    // 模拟API延迟
    await new Promise(resolve => setTimeout(resolve, 300))
    
    const allRecords = loadFromStorage()
    records.value = allRecords
    totalRecords.value = allRecords.length
    
    // 计算统计数据
    stats.value = calculateStats(allRecords)
    
    ElMessage.success('数据加载成功')
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error('加载记录失败:', error)
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async (): Promise<void> => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 构建记录对象
        const record: BloodPressureRecord = {
          id: `bp_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`,
          patientId: props.patientId,
          systolicPressure: formData.systolicPressure!,
          diastolicPressure: formData.diastolicPressure!,
          heartRate: formData.heartRate || undefined,
          measurementTime: formData.measurementTime,
          measurementPosition: formData.measurementPosition,
          measurementArm: formData.measurementArm,
          measurementState: formData.measurementState,
          notes: formData.notes,
          isAbnormal: isAbnormal(formData.systolicPressure!, formData.diastolicPressure!),
          bpLevel: getBPLevel(formData.systolicPressure!, formData.diastolicPressure!),
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString()
        }
        
        // 保存到localStorage
        saveToStorage(record)
        
        // 重新加载记录
        await loadRecords()
        
        // 重置表单
        resetForm()
        
        ElMessage.success('记录保存成功')
      } catch (error) {
        ElMessage.error('保存记录失败')
        console.error('保存记录失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

// 重置表单
const resetForm = (): void => {
  if (!formRef.value) return
  
  formData.systolicPressure = null
  formData.diastolicPressure = null
  formData.heartRate = null
  formData.measurementTime = new Date().toISOString().slice(0, 19).replace('T', ' ')
  formData.measurementPosition = MeasurementPosition.HOME
  formData.measurementArm = 'left'
  formData.measurementState = MeasurementState.RESTING
  formData.notes = ''
  
  formRef.value.clearValidate()
}

// 删除记录
const handleDelete = async (record: BloodPressureRecord): Promise<void> => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条记录吗？删除后无法恢复。',
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    deleteFromStorage(record.id)
    await loadRecords()
    ElMessage.success('记录已删除')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除记录失败')
      console.error('删除记录失败:', error)
    }
  }
}

// 分页处理
const handleSizeChange = (size: number): void => {
  pageSize.value = size
  loadRecords()
}

const handleCurrentChange = (page: number): void => {
  currentPage.value = page
  loadRecords()
}

// 组件挂载时加载数据
onMounted(() => {
  loadRecords()
})
</script>

<style scoped lang="scss">
.blood-pressure-monitor {
  padding: 20px;

  .header-card {
    margin-bottom: 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .header-content {
      color: white;
      
      .title-section {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        
        .icon {
          font-size: 32px;
          margin-right: 12px;
        }
        
        h2 {
          margin: 0;
          font-size: 24px;
          font-weight: 600;
        }
      }
      
      .description {
        margin: 0;
        font-size: 14px;
        opacity: 0.9;
      }
    }
  }

  .form-card,
  .stats-card,
  .records-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .header-title {
        font-size: 16px;
        font-weight: 600;
      }
      
      .header-actions {
        display: flex;
        align-items: center;
      }
    }
  }

  .bp-form {
    .unit {
      margin-left: 10px;
      color: #909399;
      font-size: 14px;
    }
    
    .submit-btn {
      margin-top: 20px;
      text-align: center;
    }
  }

  .stats-card {
    .stat-item {
      text-align: center;
      padding: 15px 10px;
      background: #f5f7fa;
      border-radius: 8px;
      margin-bottom: 10px;
      
      .stat-label {
        font-size: 13px;
        color: #909399;
        margin-bottom: 8px;
      }
      
      .stat-value {
        font-size: 24px;
        font-weight: 600;
        color: #303133;
        
        &.abnormal {
          color: #F56C6C;
        }
        
        &.warning {
          color: #E6A23C;
        }
      }
      
      .stat-unit {
        font-size: 12px;
        color: #909399;
        margin-top: 5px;
      }
    }
  }

  .records-card {
    .bp-value {
      display: flex;
      align-items: center;
      
      .bp-normal {
        color: #67C23A;
        font-weight: 600;
      }
      
      .bp-warning {
        color: #E6A23C;
        font-weight: 600;
      }
      
      .bp-abnormal {
        color: #F56C6C;
        font-weight: 600;
      }
    }
    
    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}

// 响应式适配
@media (max-width: 768px) {
  .blood-pressure-monitor {
    padding: 10px;
    
    .header-card {
      .header-content {
        .title-section {
          h2 {
            font-size: 20px;
          }
          
          .icon {
            font-size: 24px;
          }
        }
      }
    }
    
    .stats-card {
      .stat-item {
        .stat-value {
          font-size: 20px;
        }
      }
    }
  }
}
</style>
