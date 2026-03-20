<template>
  <div class="lipid-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">血脂监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 血脂指标概览 -->
      <el-row :gutter="20" class="lipid-metrics">
        <el-col :span="6">
          <div class="metric-card tc">
            <div class="metric-label">总胆固醇(TC)</div>
            <div class="metric-value">{{ latestRecord?.tc || '--' }}</div>
            <div class="metric-unit">mmol/L</div>
            <div class="metric-status" :class="tcClass">{{ tcStatus }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card tg">
            <div class="metric-label">甘油三酯(TG)</div>
            <div class="metric-value">{{ latestRecord?.tg || '--' }}</div>
            <div class="metric-unit">mmol/L</div>
            <div class="metric-status" :class="tgClass">{{ tgStatus }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card ldl">
            <div class="metric-label">LDL-C</div>
            <div class="metric-value">{{ latestRecord?.ldlC || '--' }}</div>
            <div class="metric-unit">mmol/L</div>
            <div class="metric-status" :class="ldlClass">{{ ldlStatus }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card hdl">
            <div class="metric-label">HDL-C</div>
            <div class="metric-value">{{ latestRecord?.hdlC || '--' }}</div>
            <div class="metric-unit">mmol/L</div>
            <div class="metric-status" :class="hdlClass">{{ hdlStatus }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 血脂评估 -->
      <el-alert
        :title="lipidAlert.title"
        :type="lipidAlert.type"
        :description="lipidAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 血脂记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="tc" label="TC" width="80" />
        <el-table-column prop="tg" label="TG" width="80" />
        <el-table-column prop="ldlC" label="LDL-C" width="80" />
        <el-table-column prop="hdlC" label="HDL-C" width="80" />
        <el-table-column label="危险分层" width="120">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.riskLevel)">
              {{ row.riskLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ldlTarget" label="LDL目标" width="100" />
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
    <el-dialog v-model="showAddDialog" title="添加血脂检查记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总胆固醇(TC)">
              <el-input v-model="form.tc" placeholder="mmol/L" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="甘油三酯(TG)">
              <el-input v-model="form.tg" placeholder="mmol/L" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="LDL-C">
              <el-input v-model="form.ldlC" placeholder="mmol/L" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="HDL-C">
              <el-input v-model="form.hdlC" placeholder="mmol/L" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="危险分层">
          <el-select v-model="form.riskLevel" placeholder="选择危险分层">
            <el-option label="低危" value="低危" />
            <el-option label="中危" value="中危" />
            <el-option label="高危" value="高危" />
            <el-option label="极高危" value="极高危" />
          </el-select>
        </el-form-item>
        <el-form-item label="LDL目标">
          <el-input v-model="form.ldlTarget" placeholder="mmol/L" />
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

interface LipidRecord {
  id: string
  testDate: string
  tc: number
  tg: number
  ldlC: number
  hdlC: number
  riskLevel: string
  ldlTarget: string
  notes?: string
}

const records = ref<LipidRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  tc: '',
  tg: '',
  ldlC: '',
  hdlC: '',
  riskLevel: '',
  ldlTarget: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const tcStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const tc = latestRecord.value.tc
  if (tc < 5.18) return '正常'
  if (tc < 6.19) return '边缘升高'
  return '升高'
})

const tcClass = computed(() => {
  if (tcStatus.value === '正常') return 'status-normal'
  if (tcStatus.value === '边缘升高') return 'status-borderline'
  return 'status-elevated'
})

const tgStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const tg = latestRecord.value.tg
  if (tg < 1.70) return '正常'
  if (tg < 2.26) return '边缘升高'
  return '升高'
})

const tgClass = computed(() => {
  if (tgStatus.value === '正常') return 'status-normal'
  if (tgStatus.value === '边缘升高') return 'status-borderline'
  return 'status-elevated'
})

const ldlStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const ldl = latestRecord.value.ldlC
  if (ldl < 3.37) return '正常'
  if (ldl < 4.14) return '边缘升高'
  return '升高'
})

const ldlClass = computed(() => {
  if (ldlStatus.value === '正常') return 'status-normal'
  if (ldlStatus.value === '边缘升高') return 'status-borderline'
  return 'status-elevated'
})

const hdlStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const hdl = latestRecord.value.hdlC
  if (hdl >= 1.04) return '正常'
  return '降低'
})

const hdlClass = computed(() => {
  return hdlStatus.value === '正常' ? 'status-normal' : 'status-low'
})

const lipidAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加血脂检查记录' }
  }
  
  const ldl = latestRecord.value.ldlC
  const risk = latestRecord.value.riskLevel
  
  if (risk === '极高危' && ldl >= 1.8) {
    return { title: 'LDL未达标', type: 'error', description: `极高危目标<1.8，当前${ldl}` }
  }
  if (risk === '高危' && ldl >= 2.6) {
    return { title: 'LDL未达标', type: 'warning', description: `高危目标<2.6，当前${ldl}` }
  }
  return { title: 'LDL达标', type: 'success', description: `当前LDL ${ldl} mmol/L` }
})

const getRiskType = (risk: string) => {
  if (risk === '低危') return 'success'
  if (risk === '中危') return ''
  if (risk === '高危') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      tc: 5.8,
      tg: 1.9,
      ldlC: 3.5,
      hdlC: 1.2,
      riskLevel: '中危',
      ldlTarget: '<2.6',
      notes: '血脂边缘升高，建议饮食控制'
    }
  ]
}

const addRecord = async () => {
  try {
    const newRecord: LipidRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      tc: parseFloat(form.value.tc),
      tg: parseFloat(form.value.tg),
      ldlC: parseFloat(form.value.ldlC),
      hdlC: parseFloat(form.value.hdlC),
      riskLevel: form.value.riskLevel,
      ldlTarget: form.value.ldlTarget,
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

const viewDetail = (row: LipidRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: LipidRecord) => {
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
    tc: '',
    tg: '',
    ldlC: '',
    hdlC: '',
    riskLevel: '',
    ldlTarget: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.lipid-monitor {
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

.lipid-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.tc { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.tg { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.ldl { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.metric-card.hdl { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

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

.metric-status {
  font-size: 11px;
  font-weight: bold;
}

.status-normal { color: #67C23A; }
.status-borderline { color: #E6A23C; }
.status-elevated { color: #F56C6C; }
.status-low { color: #F56C6C; }
</style>
