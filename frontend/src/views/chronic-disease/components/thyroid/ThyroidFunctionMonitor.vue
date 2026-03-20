<template>
  <div class="thyroid-function-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">甲状腺功能监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 甲状腺功能指标 -->
      <el-row :gutter="20" class="thyroid-metrics">
        <el-col :span="6">
          <div class="metric-card tsh">
            <div class="metric-label">TSH</div>
            <div class="metric-value">{{ latestRecord?.tsh || '--' }}</div>
            <div class="metric-unit">mIU/L</div>
            <div class="metric-range">正常: 0.27-4.2</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card ft4">
            <div class="metric-label">FT4</div>
            <div class="metric-value">{{ latestRecord?.ft4 || '--' }}</div>
            <div class="metric-unit">pmol/L</div>
            <div class="metric-range">正常: 12-22</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card ft3">
            <div class="metric-label">FT3</div>
            <div class="metric-value">{{ latestRecord?.ft3 || '--' }}</div>
            <div class="metric-unit">pmol/L</div>
            <div class="metric-range">正常: 3.1-6.8</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card status">
            <div class="metric-label">功能状态</div>
            <div class="metric-value">{{ thyroidStatus }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-status" :class="statusClass">{{ statusDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 诊断提示 -->
      <el-alert
        :title="diagnosisAlert.title"
        :type="diagnosisAlert.type"
        :description="diagnosisAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 检查记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="tsh" label="TSH(mIU/L)" width="120" />
        <el-table-column prop="ft4" label="FT4(pmol/L)" width="120" />
        <el-table-column prop="ft3" label="FT3(pmol/L)" width="120" />
        <el-table-column prop="antiTPO" label="Anti-TPO(U/mL)" width="130" />
        <el-table-column prop="antiTG" label="Anti-TG(U/mL)" width="130" />
        <el-table-column label="功能状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加甲状腺功能检查记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="TSH">
              <el-input v-model="form.tsh" placeholder="mIU/L" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="FT4">
              <el-input v-model="form.ft4" placeholder="pmol/L" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="FT3">
              <el-input v-model="form.ft3" placeholder="pmol/L" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="TT4">
              <el-input v-model="form.tt4" placeholder="nmol/L" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">抗体检测（可选）</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Anti-TPO">
              <el-input v-model="form.antiTPO" placeholder="U/mL" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Anti-TG">
              <el-input v-model="form.antiTG" placeholder="U/mL" />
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

interface ThyroidRecord {
  id: string
  testDate: string
  tsh: number
  ft4: number
  ft3: number
  tt4: number
  antiTPO: number
  antiTG: number
  status: string
  notes?: string
}

const records = ref<ThyroidRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  tsh: '',
  ft4: '',
  ft3: '',
  tt4: '',
  antiTPO: '',
  antiTG: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const thyroidStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const tsh = latestRecord.value.tsh
  const ft4 = latestRecord.value.ft4
  
  if (tsh > 4.2 && ft4 < 12) return '甲减'
  if (tsh < 0.27 && ft4 > 22) return '甲亢'
  if (tsh > 4.2) return '亚临床甲减'
  if (tsh < 0.27) return '亚临床甲亢'
  return '正常'
})

const statusClass = computed(() => {
  if (thyroidStatus.value === '正常') return 'status-normal'
  if (thyroidStatus.value === '甲减' || thyroidStatus.value === '甲亢') return 'status-abnormal'
  return 'status-subclinical'
})

const statusDesc = computed(() => {
  if (thyroidStatus.value === '正常') return '功能正常'
  if (thyroidStatus.value === '甲减') return '需替代治疗'
  if (thyroidStatus.value === '甲亢') return '需抗甲治疗'
  return '需定期监测'
})

const diagnosisAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加甲状腺功能检查记录' }
  }
  
  const status = thyroidStatus.value
  if (status === '正常') {
    return { title: '甲状腺功能正常', type: 'success', description: '定期复查即可' }
  }
  if (status === '甲减') {
    return { title: '甲状腺功能减退', type: 'warning', description: '建议左甲状腺素钠替代治疗' }
  }
  if (status === '甲亢') {
    return { title: '甲状腺功能亢进', type: 'error', description: '建议抗甲状腺药物治疗' }
  }
  return { title: '亚临床甲状腺功能异常', type: 'warning', description: '建议定期监测，必要时治疗' }
})

const getStatusType = (status: string) => {
  if (status === '正常') return 'success'
  if (status === '甲减' || status === '甲亢') return 'danger'
  return 'warning'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      tsh: 2.5,
      ft4: 16,
      ft3: 5.2,
      tt4: 110,
      antiTPO: 15,
      antiTG: 20,
      status: '正常',
      notes: '规律服药中'
    }
  ]
}

const addRecord = async () => {
  try {
    const tsh = parseFloat(form.value.tsh)
    const ft4 = parseFloat(form.value.ft4)
    
    let status = '正常'
    if (tsh > 4.2 && ft4 < 12) status = '甲减'
    else if (tsh < 0.27 && ft4 > 22) status = '甲亢'
    else if (tsh > 4.2) status = '亚临床甲减'
    else if (tsh < 0.27) status = '亚临床甲亢'

    const newRecord: ThyroidRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      tsh,
      ft4,
      ft3: parseFloat(form.value.ft3),
      tt4: parseFloat(form.value.tt4),
      antiTPO: parseFloat(form.value.antiTPO),
      antiTG: parseFloat(form.value.antiTG),
      status,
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

const viewDetail = (row: ThyroidRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: ThyroidRecord) => {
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
    tsh: '',
    ft4: '',
    ft3: '',
    tt4: '',
    antiTPO: '',
    antiTG: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.thyroid-function-monitor {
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

.thyroid-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.tsh { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.ft4 { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.ft3 { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.metric-card.status { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

.metric-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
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

.metric-range {
  font-size: 11px;
  opacity: 0.7;
}

.metric-status {
  font-size: 12px;
  font-weight: bold;
  margin-top: 5px;
}

.status-normal { color: #67C23A; }
.status-abnormal { color: #F56C6C; }
.status-subclinical { color: #E6A23C; }
</style>
