<template>
  <div class="ddimer-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">D-二聚体监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- D-二聚体指标概览 -->
      <el-row :gutter="20" class="ddimer-metrics">
        <el-col :span="8">
          <div class="metric-card ddimer">
            <div class="metric-label">D-二聚体</div>
            <div class="metric-value">{{ latestRecord?.ddimer || '--' }}</div>
            <div class="metric-unit">mg/L FEU</div>
            <div class="metric-status" :class="ddimerClass">{{ ddimerStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card wells">
            <div class="metric-label">Wells评分</div>
            <div class="metric-value">{{ latestRecord?.wellsScore || '--' }}</div>
            <div class="metric-unit">分</div>
            <div class="metric-status" :class="wellsClass">{{ wellsRisk }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card probability">
            <div class="metric-label">PE可能性</div>
            <div class="metric-value">{{ peProbability }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ peDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- PE风险评估 -->
      <el-alert
        :title="peAlert.title"
        :type="peAlert.type"
        :description="peAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- D-二聚体记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="ddimer" label="D-二聚体(mg/L)" width="130" />
        <el-table-column prop="wellsScore" label="Wells评分" width="100" />
        <el-table-column label="PE风险" width="120">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.peRisk)">
              {{ row.peRisk }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="symptoms" label="症状" width="150" />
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
    <el-dialog v-model="showAddDialog" title="添加D-二聚体检测记录" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="D-二聚体">
          <el-input v-model="form.ddimer" placeholder="mg/L FEU" />
        </el-form-item>
        
        <el-divider content-position="left">Wells评分项目</el-divider>
        <el-form-item label="">
          <el-checkbox-group v-model="form.wellsItems">
            <el-checkbox label="cancer">恶性肿瘤(+1)</el-checkbox>
            <el-checkbox label="paralysis">瘫痪或近期下肢石膏固定(+1)</el-checkbox>
            <el-checkbox label="bedridden">卧床>3天或4周内大手术(+1)</el-checkbox>
            <el-checkbox label="tenderness">深静脉触痛(+1)</el-checkbox>
            <el-checkbox label="swelling">整个下肢肿胀(+1)</el-checkbox>
            <el-checkbox label="calf">小腿周径>3cm(+1)</el-checkbox>
            <el-checkbox label="edema">凹陷性水肿(+1)</el-checkbox>
            <el-checkbox label="veins">浅静脉侧支循环(+1)</el-checkbox>
            <el-checkbox label="alternative">其他诊断可能性大(-2)</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="Wells评分">
          <el-input-number v-model="form.wellsScore" :min="-2" :max="12" />
        </el-form-item>
        
        <el-form-item label="症状">
          <el-input v-model="form.symptoms" placeholder="如: 呼吸困难、胸痛" />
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

interface DDimerRecord {
  id: string
  testDate: string
  ddimer: number
  wellsScore: number
  wellsItems: string[]
  peRisk: string
  symptoms: string
  notes?: string
}

const records = ref<DDimerRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  ddimer: '',
  wellsScore: 0,
  wellsItems: [] as string[],
  symptoms: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const ddimerStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const ddimer = latestRecord.value.ddimer
  if (ddimer < 0.5) return '正常'
  if (ddimer <= 1.0) return '轻度升高'
  return '明显升高'
})

const ddimerClass = computed(() => {
  if (ddimerStatus.value === '正常') return 'status-normal'
  if (ddimerStatus.value === '轻度升高') return 'status-mild'
  return 'status-elevated'
})

const wellsRisk = computed(() => {
  if (!latestRecord.value) return '--'
  const score = latestRecord.value.wellsScore
  if (score < 2) return '低风险'
  if (score <= 6) return '中风险'
  return '高风险'
})

const wellsClass = computed(() => {
  if (wellsRisk.value === '低风险') return 'status-normal'
  if (wellsRisk.value === '中风险') return 'status-moderate'
  return 'status-high'
})

const peProbability = computed(() => {
  if (!latestRecord.value) return '--'
  const score = latestRecord.value.wellsScore
  if (score < 2) return '低'
  if (score <= 6) return '中'
  return '高'
})

const peDesc = computed(() => {
  if (peProbability.value === '低') return 'PE可能性<10%'
  if (peProbability.value === '中') return 'PE可能性30-50%'
  return 'PE可能性>65%'
})

const peAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加D-二聚体检测记录' }
  }
  
  const ddimer = latestRecord.value.ddimer
  const wellsScore = latestRecord.value.wellsScore
  
  if (ddimer < 0.5 && wellsScore < 2) {
    return { title: 'PE低风险', type: 'success', description: 'D-二聚体正常+Wells低分，可排除PE' }
  }
  if (ddimer >= 0.5 && wellsScore >= 7) {
    return { title: 'PE高风险', type: 'error', description: 'D-二聚体升高+Wells高分，建议CTPA检查' }
  }
  if (ddimer >= 0.5 || wellsScore >= 2) {
    return { title: 'PE中风险', type: 'warning', description: '建议结合临床评估，考虑CTPA检查' }
  }
  return { title: 'PE低风险', type: 'success', description: 'PE可能性低' }
})

const getRiskType = (risk: string) => {
  if (risk === '低风险') return 'success'
  if (risk === '中风险') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      ddimer: 0.8,
      wellsScore: 4,
      wellsItems: ['tenderness', 'swelling', 'calf', 'edema'],
      peRisk: '中风险',
      symptoms: '右下肢肿胀、呼吸困难',
      notes: 'D-二聚体升高，Wells评分4分，建议CTPA'
    }
  ]
}

const addRecord = async () => {
  try {
    const ddimer = parseFloat(form.value.ddimer)
    const wellsScore = form.value.wellsScore
    
    let peRisk = '高风险'
    if (wellsScore < 2) peRisk = '低风险'
    else if (wellsScore <= 6) peRisk = '中风险'

    const newRecord: DDimerRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      ddimer,
      wellsScore,
      wellsItems: form.value.wellsItems,
      peRisk,
      symptoms: form.value.symptoms,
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

const viewDetail = (row: DDimerRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: DDimerRecord) => {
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
    ddimer: '',
    wellsScore: 0,
    wellsItems: [],
    symptoms: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.ddimer-monitor {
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

.ddimer-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.ddimer { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.wells { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.probability { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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
.status-moderate { color: #E6A23C; }
.status-elevated { color: #F56C6C; }
.status-high { color: #F56C6C; }
</style>
