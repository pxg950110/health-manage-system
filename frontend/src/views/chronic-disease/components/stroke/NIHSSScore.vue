<template>
  <div class="nihss-score">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">NIHSS评分</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加评分
          </el-button>
        </div>
      </template>

      <!-- NIHSS评分概览 -->
      <el-row :gutter="20" class="nihss-metrics">
        <el-col :span="8">
          <div class="metric-card total">
            <div class="metric-label">总分</div>
            <div class="metric-value">{{ latestRecord?.totalScore || '--' }}</div>
            <div class="metric-unit">分</div>
            <div class="metric-status" :class="severityClass">{{ severityText }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card severity">
            <div class="metric-label">严重程度</div>
            <div class="metric-value">{{ severityLevel }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ severityDesc }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card date">
            <div class="metric-label">最近评估</div>
            <div class="metric-value">{{ latestRecord?.testDate || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">评估医生: {{ latestRecord?.doctor || '--' }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 评分提示 -->
      <el-alert
        :title="severityAlert.title"
        :type="severityAlert.type"
        :description="severityAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- NIHSS评分表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="评估日期" width="120" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)">
              {{ row.severity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="doctor" label="评估医生" width="120" />
        <el-table-column prop="notes" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加评分对话框 -->
    <el-dialog v-model="showAddDialog" title="添加NIHSS评分" width="800px">
      <el-form :model="form" label-width="150px">
        <el-form-item label="评估日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        
        <el-divider content-position="left">NIHSS评分项目（每项0-4分）</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="意识水平">
              <el-input-number v-model="form.consciousness" :min="0" :max="4" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="凝视">
              <el-input-number v-model="form.gaze" :min="0" :max="4" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="视野">
              <el-input-number v-model="form.visual" :min="0" :max="4" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面瘫">
              <el-input-number v-model="form.facialPalsy" :min="0" :max="4" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="左上肢运动">
              <el-input-number v-model="form.leftArm" :min="0" :max="4" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="右上肢运动">
              <el-input-number v-model="form.rightArm" :min="0" :max="4" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="左下肢运动">
              <el-input-number v-model="form.leftLeg" :min="0" :max="4" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="右下肢运动">
              <el-input-number v-model="form.rightLeg" :min="0" :max="4" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="肢体共济">
              <el-input-number v-model="form.limbAtaxia" :min="0" :max="4" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="感觉">
              <el-input-number v-model="form.sensory" :min="0" :max="4" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="语言">
              <el-input-number v-model="form.language" :min="0" :max="4" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="构音障碍">
              <el-input-number v-model="form.dysarthria" :min="0" :max="4" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="忽视">
          <el-input-number v-model="form.neglect" :min="0" :max="4" />
        </el-form-item>
        
        <el-form-item label="总分">
          <div style="font-size: 24px; font-weight: bold; color: #409EFF;">{{ calculatedTotal }}</div>
        </el-form-item>
        
        <el-form-item label="评估医生">
          <el-input v-model="form.doctor" placeholder="输入医生姓名" />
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

interface NIHSSRecord {
  id: string
  testDate: string
  totalScore: number
  severity: string
  doctor: string
  notes?: string
  consciousness: number
  gaze: number
  visual: number
  facialPalsy: number
  leftArm: number
  rightArm: number
  leftLeg: number
  rightLeg: number
  limbAtaxia: number
  sensory: number
  language: number
  dysarthria: number
  neglect: number
}

const records = ref<NIHSSRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  doctor: '',
  notes: '',
  consciousness: 0,
  gaze: 0,
  visual: 0,
  facialPalsy: 0,
  leftArm: 0,
  rightArm: 0,
  leftLeg: 0,
  rightLeg: 0,
  limbAtaxia: 0,
  sensory: 0,
  language: 0,
  dysarthria: 0,
  neglect: 0
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const calculatedTotal = computed(() => {
  return form.value.consciousness + form.value.gaze + form.value.visual +
         form.value.facialPalsy + form.value.leftArm + form.value.rightArm +
         form.value.leftLeg + form.value.rightLeg + form.value.limbAtaxia +
         form.value.sensory + form.value.language + form.value.dysarthria + form.value.neglect
})

const severityText = computed(() => {
  if (!latestRecord.value) return '--'
  const score = latestRecord.value.totalScore
  if (score <= 4) return '轻度'
  if (score <= 15) return '中度'
  if (score <= 20) return '中重度'
  return '重度'
})

const severityClass = computed(() => {
  if (severityText.value === '轻度') return 'status-mild'
  if (severityText.value === '中度') return 'status-moderate'
  if (severityText.value === '中重度') return 'status-severe'
  return 'status-critical'
})

const severityLevel = computed(() => {
  return severityText.value
})

const severityDesc = computed(() => {
  if (severityText.value === '轻度') return '0-4分：轻度卒中'
  if (severityText.value === '中度') return '5-15分：中度卒中'
  if (severityText.value === '中重度') return '16-20分：中重度卒中'
  return '21-42分：重度卒中'
})

const severityAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加NIHSS评分记录' }
  }
  
  const score = latestRecord.value.totalScore
  
  if (score <= 4) {
    return { title: '轻度卒中', type: 'success', description: '建议门诊治疗，定期随访' }
  }
  if (score <= 15) {
    return { title: '中度卒中', type: 'warning', description: '建议住院治疗，密切观察' }
  }
  if (score <= 20) {
    return { title: '中重度卒中', type: 'error', description: '建议ICU监护，积极治疗' }
  }
  return { title: '重度卒中', type: 'error', description: '建议ICU监护，紧急治疗' }
})

const getSeverityType = (severity: string) => {
  if (severity === '轻度') return 'success'
  if (severity === '中度') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      totalScore: 8,
      severity: '中度',
      doctor: '王医生',
      notes: '患者神志清楚，右侧肢体偏瘫',
      consciousness: 0,
      gaze: 1,
      visual: 0,
      facialPalsy: 2,
      leftArm: 0,
      rightArm: 3,
      leftLeg: 0,
      rightLeg: 2,
      limbAtaxia: 0,
      sensory: 0,
      language: 0,
      dysarthria: 0,
      neglect: 0
    }
  ]
}

const addRecord = async () => {
  try {
    const totalScore = calculatedTotal.value
    
    let severity = '重度'
    if (totalScore <= 4) severity = '轻度'
    else if (totalScore <= 15) severity = '中度'
    else if (totalScore <= 20) severity = '中重度'

    const newRecord: NIHSSRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      totalScore,
      severity,
      doctor: form.value.doctor,
      notes: form.value.notes,
      consciousness: form.value.consciousness,
      gaze: form.value.gaze,
      visual: form.value.visual,
      facialPalsy: form.value.facialPalsy,
      leftArm: form.value.leftArm,
      rightArm: form.value.rightArm,
      leftLeg: form.value.leftLeg,
      rightLeg: form.value.rightLeg,
      limbAtaxia: form.value.limbAtaxia,
      sensory: form.value.sensory,
      language: form.value.language,
      dysarthria: form.value.dysarthria,
      neglect: form.value.neglect
    }
    
    records.value.unshift(newRecord)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const viewDetail = (row: NIHSSRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: NIHSSRecord) => {
  try {
    await ElMessageBox.confirm('确定删除此记录？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    records.value = records.value.filter(r => r.id !== row.id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const resetForm = () => {
  form.value = {
    testDate: '',
    doctor: '',
    notes: '',
    consciousness: 0,
    gaze: 0,
    visual: 0,
    facialPalsy: 0,
    leftArm: 0,
    rightArm: 0,
    leftLeg: 0,
    rightLeg: 0,
    limbAtaxia: 0,
    sensory: 0,
    language: 0,
    dysarthria: 0,
    neglect: 0
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.nihss-score {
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

.nihss-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.total { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.severity { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.date { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.metric-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.metric-unit {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.metric-status,
.metric-desc {
  font-size: 12px;
  font-weight: bold;
}

.status-mild { color: #67C23A; }
.status-moderate { color: #E6A23C; }
.status-severe { color: #F56C6C; }
.status-critical { color: #F56C6C; font-weight: bold; }
</style>
