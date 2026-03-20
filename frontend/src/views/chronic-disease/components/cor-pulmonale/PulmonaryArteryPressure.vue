<template>
  <div class="pulmonary-artery-pressure">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">肺动脉压监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 肺动脉压指标 -->
      <el-row :gutter="20" class="pressure-metrics">
        <el-col :span="8">
          <div class="metric-card systolic">
            <div class="metric-label">肺动脉收缩压</div>
            <div class="metric-value">{{ latestRecord?.systolicPAP || '--' }}</div>
            <div class="metric-unit">mmHg</div>
            <div class="metric-status" :class="systolicClass">{{ systolicStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card mean">
            <div class="metric-label">平均肺动脉压</div>
            <div class="metric-value">{{ latestRecord?.meanPAP || '--' }}</div>
            <div class="metric-unit">mmHg</div>
            <div class="metric-status" :class="meanClass">{{ meanStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card grade">
            <div class="metric-label">肺高压分级</div>
            <div class="metric-value">{{ phGrade }}</div>
            <div class="metric-unit">级</div>
            <div class="metric-desc">{{ phDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 肺高压诊断提示 -->
      <el-alert
        :title="diagnosisAlert.title"
        :type="diagnosisAlert.type"
        :description="diagnosisAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 超声心动图参数 -->
      <div class="echo-parameters">
        <h3>超声心动图参数</h3>
        <el-row :gutter="15">
          <el-col :span="6">
            <div class="param-item">
              <div class="param-label">右室直径</div>
              <div class="param-value">{{ latestRecord?.rvDiameter || '--' }}</div>
              <div class="param-unit">mm</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="param-item">
              <div class="param-label">右房面积</div>
              <div class="param-value">{{ latestRecord?.raArea || '--' }}</div>
              <div class="param-unit">cm²</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="param-item">
              <div class="param-label">TAPSE</div>
              <div class="param-value">{{ latestRecord?.tapse || '--' }}</div>
              <div class="param-unit">mm</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="param-item">
              <div class="param-label">三尖瓣反流</div>
              <div class="param-value">{{ latestRecord?.trGrade || '--' }}</div>
              <div class="param-unit">级</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 检查记录表 -->
      <el-table :data="records" style="width: 100%; margin-top: 20px">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="systolicPAP" label="PASP(mmHg)" width="120" />
        <el-table-column prop="meanPAP" label="mPAP(mmHg)" width="120" />
        <el-table-column prop="rvDiameter" label="RV直径(mm)" width="110" />
        <el-table-column prop="tapse" label="TAPSE(mm)" width="100" />
        <el-table-column prop="trGrade" label="TR分级" width="100" />
        <el-table-column label="肺高压分级" width="120">
          <template #default="{ row }">
            <el-tag :type="getPHType(row.phGrade)">
              {{ row.phGrade }}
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
    <el-dialog v-model="showAddDialog" title="添加肺动脉压检查记录" width="700px">
      <el-form :model="form" label-width="140px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        
        <el-divider content-position="left">肺动脉压力</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="肺动脉收缩压">
              <el-input v-model="form.systolicPAP" placeholder="mmHg" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="平均肺动脉压">
              <el-input v-model="form.meanPAP" placeholder="mmHg" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">超声心动图参数</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="右室直径">
              <el-input v-model="form.rvDiameter" placeholder="mm" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="右房面积">
              <el-input v-model="form.raArea" placeholder="cm²" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="TAPSE">
              <el-input v-model="form.tapse" placeholder="mm" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="三尖瓣反流">
              <el-select v-model="form.trGrade" placeholder="选择分级">
                <el-option label="无" value="无" />
                <el-option label="轻度" value="轻度" />
                <el-option label="中度" value="中度" />
                <el-option label="重度" value="重度" />
              </el-select>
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

interface PressureRecord {
  id: string
  testDate: string
  systolicPAP: number
  meanPAP: number
  rvDiameter: number
  raArea: number
  tapse: number
  trGrade: string
  phGrade: string
  notes?: string
}

const records = ref<PressureRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  systolicPAP: '',
  meanPAP: '',
  rvDiameter: '',
  raArea: '',
  tapse: '',
  trGrade: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const systolicStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const pap = latestRecord.value.systolicPAP
  if (pap < 36) return '正常'
  if (pap <= 50) return '轻度升高'
  return '明显升高'
})

const systolicClass = computed(() => {
  if (systolicStatus.value === '正常') return 'status-normal'
  if (systolicStatus.value === '轻度升高') return 'status-mild'
  return 'status-severe'
})

const meanStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const pap = latestRecord.value.meanPAP
  if (pap < 20) return '正常'
  if (pap <= 25) return '临界'
  return '升高'
})

const meanClass = computed(() => {
  if (meanStatus.value === '正常') return 'status-normal'
  if (meanStatus.value === '临界') return 'status-borderline'
  return 'status-elevated'
})

const phGrade = computed(() => {
  if (!latestRecord.value) return '--'
  const pap = latestRecord.value.meanPAP
  if (pap < 20) return '无'
  if (pap <= 35) return '轻'
  if (pap <= 45) return '中'
  return '重'
})

const phDesc = computed(() => {
  if (phGrade.value === '无') return '肺动脉压正常'
  if (phGrade.value === '轻') return '轻度肺高压'
  if (phGrade.value === '中') return '中度肺高压'
  return '重度肺高压'
})

const diagnosisAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加肺动脉压检查记录' }
  }
  
  const meanPAP = latestRecord.value.meanPAP
  
  if (meanPAP < 20) {
    return { title: '肺动脉压正常', type: 'success', description: '无需特殊处理' }
  }
  if (meanPAP <= 25) {
    return { title: '临界肺高压', type: 'info', description: '建议定期随访' }
  }
  if (meanPAP <= 35) {
    return { title: '轻度肺高压', type: 'warning', description: '建议病因治疗，定期复查' }
  }
  if (meanPAP <= 45) {
    return { title: '中度肺高压', type: 'warning', description: '建议专科就诊，评估治疗' }
  }
  return { title: '重度肺高压', type: 'error', description: '建议尽快专科就诊，积极治疗' }
})

const getPHType = (grade: string) => {
  if (grade === '无') return 'success'
  if (grade === '轻') return ''
  if (grade === '中') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      systolicPAP: 42,
      meanPAP: 28,
      rvDiameter: 35,
      raArea: 18,
      tapse: 18,
      trGrade: '中度',
      phGrade: '轻',
      notes: '轻度肺动脉高压，右心功能尚可'
    }
  ]
}

const addRecord = async () => {
  try {
    const meanPAP = parseFloat(form.value.meanPAP)
    
    let phGrade = '重'
    if (meanPAP < 20) phGrade = '无'
    else if (meanPAP <= 35) phGrade = '轻'
    else if (meanPAP <= 45) phGrade = '中'

    const newRecord: PressureRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      systolicPAP: parseFloat(form.value.systolicPAP),
      meanPAP,
      rvDiameter: parseFloat(form.value.rvDiameter),
      raArea: parseFloat(form.value.raArea),
      tapse: parseFloat(form.value.tapse),
      trGrade: form.value.trGrade,
      phGrade,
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

const viewDetail = (row: PressureRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: PressureRecord) => {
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
    systolicPAP: '',
    meanPAP: '',
    rvDiameter: '',
    raArea: '',
    tapse: '',
    trGrade: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.pulmonary-artery-pressure {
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

.pressure-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.systolic { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.mean { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.grade { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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
.status-severe { color: #F56C6C; }
.status-borderline { color: #909399; }
.status-elevated { color: #F56C6C; }

.echo-parameters {
  margin: 20px 0;
}

.echo-parameters h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.param-item {
  text-align: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.param-label {
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.param-value {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.param-unit {
  font-size: 11px;
  color: #909399;
}
</style>
