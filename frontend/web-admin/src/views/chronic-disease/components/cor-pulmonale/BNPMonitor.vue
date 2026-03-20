<template>
  <div class="bnp-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">BNP/NT-proBNP监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- BNP指标概览 -->
      <el-row :gutter="20" class="bnp-metrics">
        <el-col :span="8">
          <div class="metric-card bnp">
            <div class="metric-label">BNP</div>
            <div class="metric-value">{{ latestRecord?.bnp || '--' }}</div>
            <div class="metric-unit">pg/mL</div>
            <div class="metric-status" :class="bnpClass">{{ bnpStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card ntprobnp">
            <div class="metric-label">NT-proBNP</div>
            <div class="metric-value">{{ latestRecord?.ntProBnp || '--' }}</div>
            <div class="metric-unit">pg/mL</div>
            <div class="metric-status" :class="ntprobnpClass">{{ ntprobnpStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card function">
            <div class="metric-label">心功能分级</div>
            <div class="metric-value">{{ cardiacFunction }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ cardiacDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 心衰评估 -->
      <el-alert
        :title="heartFailureAlert.title"
        :type="heartFailureAlert.type"
        :description="heartFailureAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- BNP记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="bnp" label="BNP(pg/mL)" width="120" />
        <el-table-column prop="ntProBnp" label="NT-proBNP(pg/mL)" width="140" />
        <el-table-column label="心功能评估" width="120">
          <template #default="{ row }">
            <el-tag :type="getFunctionType(row.cardiacFunction)">
              {{ row.cardiacFunction }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creatinine" label="肌酐(μmol/L)" width="120" />
        <el-table-column prop="egfr" label="eGFR" width="100" />
        <el-table-column prop="notes" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加BNP/NT-proBNP检测记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="BNP">
              <el-input v-model="form.bnp" placeholder="pg/mL" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="NT-proBNP">
              <el-input v-model="form.ntProBnp" placeholder="pg/mL" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="肌酐">
              <el-input v-model="form.creatinine" placeholder="μmol/L" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="eGFR">
              <el-input v-model="form.egfr" placeholder="ml/min/1.73m²" />
            </el-form-item>
          </el-col>
        </el-row>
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

interface BNPRecord {
  id: string
  testDate: string
  bnp: number
  ntProBnp: number
  cardiacFunction: string
  creatinine: number
  egfr: number
  notes?: string
}

const records = ref<BNPRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  bnp: '',
  ntProBnp: '',
  creatinine: '',
  egfr: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const bnpStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const bnp = latestRecord.value.bnp
  if (bnp < 100) return '正常'
  if (bnp <= 400) return '轻度升高'
  return '明显升高'
})

const bnpClass = computed(() => {
  if (bnpStatus.value === '正常') return 'status-normal'
  if (bnpStatus.value === '轻度升高') return 'status-mild'
  return 'status-elevated'
})

const ntprobnpStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const ntprobnp = latestRecord.value.ntProBnp
  if (ntprobnp < 300) return '正常'
  if (ntprobnp <= 900) return '轻度升高'
  return '明显升高'
})

const ntprobnpClass = computed(() => {
  if (ntprobnpStatus.value === '正常') return 'status-normal'
  if (ntprobnpStatus.value === '轻度升高') return 'status-mild'
  return 'status-elevated'
})

const cardiacFunction = computed(() => {
  if (!latestRecord.value) return '--'
  const ntprobnp = latestRecord.value.ntProBnp
  if (ntprobnp < 300) return '正常'
  if (ntprobnp <= 900) return 'II级'
  if (ntprobnp <= 1800) return 'III级'
  return 'IV级'
})

const cardiacDesc = computed(() => {
  if (cardiacFunction.value === '正常') return '心功能正常'
  if (cardiacFunction.value === 'II级') return '轻度心衰'
  if (cardiacFunction.value === 'III级') return '中度心衰'
  return '重度心衰'
})

const heartFailureAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加BNP/NT-proBNP检测记录' }
  }
  
  const ntprobnp = latestRecord.value.ntProBnp
  
  if (ntprobnp < 300) {
    return { title: '心功能正常', type: 'success', description: 'BNP/NT-proBNP正常，无心衰' }
  }
  if (ntprobnp <= 900) {
    return { title: '轻度心衰', type: 'warning', description: '建议心衰规范化治疗' }
  }
  if (ntprobnp <= 1800) {
    return { title: '中度心衰', type: 'warning', description: '建议积极治疗，评估治疗效果' }
  }
  return { title: '重度心衰', type: 'error', description: '建议积极治疗，密切监测' }
})

const getFunctionType = (func: string) => {
  if (func === '正常') return 'success'
  if (func === 'II级') return ''
  if (func === 'III级') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      bnp: 180,
      ntProBnp: 650,
      cardiacFunction: 'II级',
      creatinine: 95,
      egfr: 72,
      notes: '轻度心衰，肾功能正常'
    }
  ]
}

const addRecord = async () => {
  try {
    const ntprobnp = parseFloat(form.value.ntProBnp)
    
    let cardiacFunction = 'IV级'
    if (ntprobnp < 300) cardiacFunction = '正常'
    else if (ntprobnp <= 900) cardiacFunction = 'II级'
    else if (ntprobnp <= 1800) cardiacFunction = 'III级'

    const newRecord: BNPRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      bnp: parseFloat(form.value.bnp),
      ntProBnp: ntprobnp,
      cardiacFunction,
      creatinine: parseFloat(form.value.creatinine),
      egfr: parseFloat(form.value.egfr),
      notes: form.value.notes
    }
    
    records.value.unshift(newRecord)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const viewDetail = (row: BNPRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: BNPRecord) => {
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
    bnp: '',
    ntProBnp: '',
    creatinine: '',
    egfr: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.bnp-monitor {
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

.bnp-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.bnp { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.ntprobnp { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.function { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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

.status-normal { color: #67C23A; }
.status-mild { color: #E6A23C; }
.status-elevated { color: #F56C6C; }
</style>
