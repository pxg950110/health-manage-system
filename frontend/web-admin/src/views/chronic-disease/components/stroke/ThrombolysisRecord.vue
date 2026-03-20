<template>
  <div class="thrombolysis-record">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">溶栓治疗记录</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 溶栓治疗概览 -->
      <el-row :gutter="20" class="thrombolysis-metrics">
        <el-col :span="8">
          <div class="metric-card time">
            <div class="metric-label">发病至溶栓时间</div>
            <div class="metric-value">{{ latestRecord?.onsetToNeedle || '--' }}</div>
            <div class="metric-unit">分钟</div>
            <div class="metric-status" :class="timeClass">{{ timeStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card drug">
            <div class="metric-label">溶栓药物</div>
            <div class="metric-value">{{ latestRecord?.drugType || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">剂量: {{ latestRecord?.dosage || '--' }} mg</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card outcome">
            <div class="metric-label">治疗结果</div>
            <div class="metric-value">{{ latestRecord?.outcome || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">出血转化: {{ latestRecord?.hemorrhage || '--' }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 溶栓提示 -->
      <el-alert
        :title="thrombolysisAlert.title"
        :type="thrombolysisAlert.type"
        :description="thrombolysisAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 溶栓记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="treatmentDate" label="治疗日期" width="120" />
        <el-table-column prop="onsetTime" label="发病时间" width="100" />
        <el-table-column prop="needleTime" label="溶栓时间" width="100" />
        <el-table-column prop="onsetToNeedle" label="ONT(分)" width="100" />
        <el-table-column prop="drugType" label="药物" width="100" />
        <el-table-column prop="dosage" label="剂量(mg)" width="100" />
        <el-table-column prop="outcome" label="结果" width="100" />
        <el-table-column prop="hemorrhage" label="出血转化" width="100" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加溶栓治疗记录" width="700px">
      <el-form :model="form" label-width="140px">
        <el-form-item label="治疗日期">
          <el-date-picker v-model="form.treatmentDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发病时间">
              <el-time-picker v-model="form.onsetTime" placeholder="选择时间" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="溶栓时间">
              <el-time-picker v-model="form.needleTime" placeholder="选择时间" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">溶栓药物</el-divider>
        <el-form-item label="药物类型">
          <el-radio-group v-model="form.drugType">
            <el-radio label="rt-PA">rt-PA（阿替普酶）</el-radio>
            <el-radio label="UK">UK（尿激酶）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="剂量">
          <el-input v-model="form.dosage" placeholder="mg" />
        </el-form-item>

        <el-divider content-position="left">治疗结果</el-divider>
        <el-form-item label="治疗结果">
          <el-select v-model="form.outcome" placeholder="选择结果">
            <el-option label="显效" value="显效" />
            <el-option label="有效" value="有效" />
            <el-option label="无效" value="无效" />
            <el-option label="恶化" value="恶化" />
          </el-select>
        </el-form-item>
        <el-form-item label="出血转化">
          <el-radio-group v-model="form.hemorrhage">
            <el-radio label="无">无</el-radio>
            <el-radio label="有">有</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="NIHSS评分变化">
          <el-input v-model="form.nihssChange" placeholder="治疗前-治疗后" />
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

interface ThrombolysisRecord {
  id: string
  treatmentDate: string
  onsetTime: string
  needleTime: string
  onsetToNeedle: number
  drugType: string
  dosage: number
  outcome: string
  hemorrhage: string
  nihssChange?: string
  notes?: string
}

const records = ref<ThrombolysisRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  treatmentDate: '',
  onsetTime: '',
  needleTime: '',
  drugType: 'rt-PA',
  dosage: '',
  outcome: '',
  hemorrhage: '无',
  nihssChange: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const timeStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const time = latestRecord.value.onsetToNeedle
  if (time <= 270) return '黄金时间窗'
  if (time <= 360) return '标准时间窗'
  return '超时间窗'
})

const timeClass = computed(() => {
  if (timeStatus.value === '黄金时间窗') return 'status-excellent'
  if (timeStatus.value === '标准时间窗') return 'status-good'
  return 'status-warning'
})

const thrombolysisAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加溶栓治疗记录' }
  }

  const time = latestRecord.value.onsetToNeedle

  if (time <= 270) {
    return { title: '黄金时间窗内溶栓', type: 'success', description: '4.5小时内溶栓，疗效最佳' }
  }
  if (time <= 360) {
    return { title: '标准时间窗内溶栓', type: 'warning', description: '6小时内溶栓，需密切观察' }
  }
  return { title: '超时间窗溶栓', type: 'error', description: '超过6小时，出血风险增加' }
})

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      treatmentDate: '2026-03-15',
      onsetTime: '08:30',
      needleTime: '11:45',
      onsetToNeedle: 195,
      drugType: 'rt-PA',
      dosage: 50,
      outcome: '显效',
      hemorrhage: '无',
      nihssChange: '8→3',
      notes: '发病3.25小时开始溶栓，过程顺利'
    }
  ]
}

const addRecord = async () => {
  try {
    const newRecord: ThrombolysisRecord = {
      id: Date.now().toString(),
      treatmentDate: form.value.treatmentDate,
      onsetTime: form.value.onsetTime,
      needleTime: form.value.needleTime,
      onsetToNeedle: 195, // 需要计算
      drugType: form.value.drugType,
      dosage: parseFloat(form.value.dosage),
      outcome: form.value.outcome,
      hemorrhage: form.value.hemorrhage,
      nihssChange: form.value.nihssChange,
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

const viewDetail = (row: ThrombolysisRecord) => {
  ElMessage.info(`查看记录: ${row.treatmentDate}`)
}

const deleteRecord = async (row: ThrombolysisRecord) => {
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
    treatmentDate: '',
    onsetTime: '',
    needleTime: '',
    drugType: 'rt-PA',
    dosage: '',
    outcome: '',
    hemorrhage: '无',
    nihssChange: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.thrombolysis-record {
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

.thrombolysis-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.time { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.drug { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.outcome { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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

.status-excellent { color: #67C23A; }
.status-good { color: #409EFF; }
.status-warning { color: #F56C6C; }
</style>