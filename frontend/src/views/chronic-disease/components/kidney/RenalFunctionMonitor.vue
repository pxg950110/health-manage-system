<template>
  <div class="renal-function-monitor">
    <el-card class="monitor-card">
      <template #header>
        <div class="card-header">
          <span class="title">肾功能监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 肾功能指标概览 -->
      <el-row :gutter="20" class="metrics-overview">
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">血肌酐</div>
            <div class="metric-value">{{ latestRecord?.creatinine || '--' }}</div>
            <div class="metric-unit">μmol/L</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">尿素氮</div>
            <div class="metric-value">{{ latestRecord?.bun || '--' }}</div>
            <div class="metric-unit">mmol/L</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">eGFR</div>
            <div class="metric-value">{{ latestRecord?.egfr || '--' }}</div>
            <div class="metric-unit">ml/min/1.73m²</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card">
            <div class="metric-label">尿酸</div>
            <div class="metric-value">{{ latestRecord?.uricAcid || '--' }}</div>
            <div class="metric-unit">μmol/L</div>
          </div>
        </el-col>
      </el-row>

      <!-- 肾功能记录列表 -->
      <el-table :data="records" style="width: 100%; margin-top: 20px">
        <el-table-column prop="testDate" label="检测日期" width="120" />
        <el-table-column prop="creatinine" label="血肌酐(μmol/L)" width="130" />
        <el-table-column prop="bun" label="尿素氮(mmol/L)" width="130" />
        <el-table-column prop="egfr" label="eGFR(ml/min)" width="130" />
        <el-table-column prop="uricAcid" label="尿酸(μmol/L)" width="130" />
        <el-table-column prop="ckdStage" label="CKD分期" width="100" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加肾功能记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检测日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="血肌酐">
          <el-input v-model="form.creatinine" placeholder="单位: μmol/L" />
        </el-form-item>
        <el-form-item label="尿素氮">
          <el-input v-model="form.bun" placeholder="单位: mmol/L" />
        </el-form-item>
        <el-form-item label="eGFR">
          <el-input v-model="form.egfr" placeholder="单位: ml/min/1.73m²" />
        </el-form-item>
        <el-form-item label="尿酸">
          <el-input v-model="form.uricAcid" placeholder="单位: μmol/L" />
        </el-form-item>
        <el-form-item label="CKD分期">
          <el-select v-model="form.ckdStage" placeholder="选择分期">
            <el-option label="G1 (正常或增高)" value="G1" />
            <el-option label="G2 (轻度下降)" value="G2" />
            <el-option label="G3a (轻至中度下降)" value="G3a" />
            <el-option label="G3b (中至重度下降)" value="G3b" />
            <el-option label="G4 (重度下降)" value="G4" />
            <el-option label="G5 (肾衰竭)" value="G5" />
          </el-select>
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

interface RenalRecord {
  id: string
  testDate: string
  creatinine: number
  bun: number
  egfr: number
  uricAcid: number
  ckdStage: string
  notes?: string
}

const records = ref<RenalRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  creatinine: '',
  bun: '',
  egfr: '',
  uricAcid: '',
  ckdStage: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const loadRecords = async () => {
  // TODO: 从API加载数据
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      creatinine: 95,
      bun: 6.5,
      egfr: 75,
      uricAcid: 380,
      ckdStage: 'G2',
      notes: '定期检查'
    }
  ]
}

const addRecord = async () => {
  try {
    // TODO: 调用API添加记录
    const newRecord: RenalRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      creatinine: Number(form.value.creatinine),
      bun: Number(form.value.bun),
      egfr: Number(form.value.egfr),
      uricAcid: Number(form.value.uricAcid),
      ckdStage: form.value.ckdStage,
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

const viewDetail = (row: RenalRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: RenalRecord) => {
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
    creatinine: '',
    bun: '',
    egfr: '',
    uricAcid: '',
    ckdStage: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.renal-function-monitor {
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

.metrics-overview {
  margin-bottom: 20px;
}

.metric-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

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
}
</style>
