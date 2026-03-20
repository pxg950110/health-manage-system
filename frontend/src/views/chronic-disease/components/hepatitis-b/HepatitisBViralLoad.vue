<template>
  <div class="hepatitis-b-viral-load">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">HBV DNA病毒载量监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 病毒载量指标 -->
      <el-row :gutter="20" class="viral-metrics">
        <el-col :span="8">
          <div class="metric-card primary">
            <div class="metric-label">当前病毒载量</div>
            <div class="metric-value">{{ latestRecord?.viralLoad || '--' }}</div>
            <div class="metric-unit">IU/mL</div>
            <div class="metric-status" :class="viralStatusClass">{{ viralStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card">
            <div class="metric-label">HBsAg</div>
            <div class="metric-value">{{ latestRecord?.hbsag || '--' }}</div>
            <div class="metric-unit">COI</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card">
            <div class="metric-label">HBeAg</div>
            <div class="metric-value">{{ latestRecord?.hbeag || '--' }}</div>
            <div class="metric-unit">COI</div>
          </div>
        </el-col>
      </el-row>

      <!-- 治疗阶段指示器 -->
      <el-alert
        :title="treatmentPhase.title"
        :type="treatmentPhase.type"
        :description="treatmentPhase.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 病毒载量记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检测日期" width="120" />
        <el-table-column prop="viralLoad" label="HBV DNA(IU/mL)" width="150" />
        <el-table-column prop="hbsag" label="HBsAg(COI)" width="120" />
        <el-table-column prop="hbeag" label="HBeAg(COI)" width="120" />
        <el-table-column prop="alt" label="ALT(U/L)" width="100" />
        <el-table-column prop="treatment" label="治疗药物" width="150" />
        <el-table-column label="病毒学应答" width="120">
          <template #default="{ row }">
            <el-tag :type="row.response === '完全应答' ? 'success' : 'warning'">
              {{ row.response }}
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
    <el-dialog v-model="showAddDialog" title="添加HBV DNA检测记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检测日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="HBV DNA">
          <el-input v-model="form.viralLoad" placeholder="单位: IU/mL">
            <template #append>
              <el-select v-model="form.viralLoadUnit" style="width: 100px">
                <el-option label="IU/mL" value="IU/mL" />
                <el-option label="copies/mL" value="copies/mL" />
              </el-select>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="HBsAg">
          <el-input v-model="form.hbsag" placeholder="单位: COI" />
        </el-form-item>
        <el-form-item label="HBeAg">
          <el-input v-model="form.hbeag" placeholder="单位: COI" />
        </el-form-item>
        <el-form-item label="ALT">
          <el-input v-model="form.alt" placeholder="单位: U/L" />
        </el-form-item>
        <el-form-item label="治疗药物">
          <el-select v-model="form.treatment" placeholder="选择药物">
            <el-option label="恩替卡韦" value="Entecavir" />
            <el-option label="替诺福韦酯" value="TDF" />
            <el-option label="丙酚替诺福韦" value="TAF" />
            <el-option label="聚乙二醇干扰素" value="Peg-IFN" />
            <el-option label="未治疗" value="None" />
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

interface ViralRecord {
  id: string
  testDate: string
  viralLoad: string
  hbsag: number
  hbeag: number
  alt: number
  treatment: string
  response: string
  notes?: string
}

const records = ref<ViralRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  viralLoad: '',
  viralLoadUnit: 'IU/mL',
  hbsag: '',
  hbeag: '',
  alt: '',
  treatment: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const viralStatus = computed(() => {
  if (!latestRecord.value) return '未知'
  const load = latestRecord.value.viralLoad
  if (load === '<20' || load === '未检测到') return '检测不到'
  if (load.includes('10^2') || load.includes('10^3')) return '低水平'
  return '可检测'
})

const viralStatusClass = computed(() => {
  if (viralStatus.value === '检测不到') return 'status-success'
  if (viralStatus.value === '低水平') return 'status-warning'
  return 'status-danger'
})

const treatmentPhase = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加检测记录' }
  }
  if (viralStatus.value === '检测不到') {
    return {
      title: '完全病毒学应答',
      type: 'success',
      description: 'HBV DNA低于检测下限，治疗有效，继续维持治疗'
    }
  }
  return {
    title: '治疗监测中',
    type: 'warning',
    description: '定期监测病毒载量变化，评估治疗效果'
  }
})

const loadRecords = async () => {
  // TODO: 从API加载数据
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      viralLoad: '<20',
      hbsag: 1250,
      hbeag: 0.8,
      alt: 35,
      treatment: 'TDF',
      response: '完全应答',
      notes: '治疗3年，持续病毒学抑制'
    }
  ]
}

const addRecord = async () => {
  try {
    const viralLoadValue = form.value.viralLoad
    let response = '部分应答'
    if (viralLoadValue === '<20' || viralLoadValue === '未检测到') {
      response = '完全应答'
    }

    const newRecord: ViralRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      viralLoad: form.value.viralLoad,
      hbsag: Number(form.value.hbsag),
      hbeag: Number(form.value.hbeag),
      alt: Number(form.value.alt),
      treatment: form.value.treatment,
      response,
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

const viewDetail = (row: ViralRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: ViralRecord) => {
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
    viralLoad: '',
    viralLoadUnit: 'IU/mL',
    hbsag: '',
    hbeag: '',
    alt: '',
    treatment: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.hepatitis-b-viral-load {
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

.viral-metrics {
  margin-bottom: 20px;
}

.metric-card {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  padding: 25px;
  border-radius: 8px;
  text-align: center;
  position: relative;
}

.metric-card.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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

.metric-status {
  margin-top: 10px;
  padding: 5px 15px;
  border-radius: 15px;
  font-size: 12px;
  font-weight: bold;
}

.status-success { background: rgba(103, 194, 58, 0.3); }
.status-warning { background: rgba(230, 162, 60, 0.3); }
.status-danger { background: rgba(245, 108, 108, 0.3); }
</style>
