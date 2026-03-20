<template>
  <div class="liver-function-test">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">肝功能检测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 肝功能指标概览 -->
      <el-row :gutter="15" class="liver-metrics">
        <el-col :span="6">
          <div class="metric-card alt">
            <div class="metric-label">ALT</div>
            <div class="metric-value">{{ latestRecord?.alt || '--' }}</div>
            <div class="metric-unit">U/L</div>
            <div class="metric-range">正常: 0-40</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card ast">
            <div class="metric-label">AST</div>
            <div class="metric-value">{{ latestRecord?.ast || '--' }}</div>
            <div class="metric-unit">U/L</div>
            <div class="metric-range">正常: 0-40</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card tbil">
            <div class="metric-label">总胆红素</div>
            <div class="metric-value">{{ latestRecord?.tbil || '--' }}</div>
            <div class="metric-unit">μmol/L</div>
            <div class="metric-range">正常: 3-21</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card alb">
            <div class="metric-label">白蛋白</div>
            <div class="metric-value">{{ latestRecord?.alb || '--' }}</div>
            <div class="metric-unit">g/L</div>
            <div class="metric-range">正常: 35-55</div>
          </div>
        </el-col>
      </el-row>

      <!-- 肝功能分级 -->
      <el-alert
        :title="`Child-Pugh分级: ${childPughGrade}`"
        :type="childPughType"
        :description="childPughDesc"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 肝功能记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检测日期" width="120" />
        <el-table-column prop="alt" label="ALT(U/L)" width="100" />
        <el-table-column prop="ast" label="AST(U/L)" width="100" />
        <el-table-column prop="tbil" label="TBil(μmol/L)" width="120" />
        <el-table-column prop="alb" label="Alb(g/L)" width="100" />
        <el-table-column prop="plt" label="PLT(×10^9/L)" width="120" />
        <el-table-column prop="inr" label="INR" width="80" />
        <el-table-column label="肝功能状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === '正常' ? 'success' : 'warning'">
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
    <el-dialog v-model="showAddDialog" title="添加肝功能检测记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="检测日期">
              <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ALT">
              <el-input v-model="form.alt" placeholder="谷丙转氨酶 (U/L)" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="AST">
              <el-input v-model="form.ast" placeholder="谷草转氨酶 (U/L)" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总胆红素">
              <el-input v-model="form.tbil" placeholder="μmol/L" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="白蛋白">
              <el-input v-model="form.alb" placeholder="g/L" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="血小板">
              <el-input v-model="form.plt" placeholder="×10^9/L" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="INR">
              <el-input v-model="form.inr" placeholder="凝血酶原时间比值" />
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

interface LiverRecord {
  id: string
  testDate: string
  alt: number
  ast: number
  tbil: number
  alb: number
  plt: number
  inr: number
  status: string
  notes?: string
}

const records = ref<LiverRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  alt: '',
  ast: '',
  tbil: '',
  alb: '',
  plt: '',
  inr: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const childPughGrade = computed(() => {
  if (!latestRecord.value) return '待评估'
  // 简化的Child-Pugh评估
  const alt = latestRecord.value.alt
  const tbil = latestRecord.value.tbil
  const alb = latestRecord.value.alb
  
  if (alt <= 40 && tbil <= 21 && alb >= 35) return 'A级'
  if (alt <= 80 && tbil <= 34 && alb >= 28) return 'B级'
  return 'C级'
})

const childPughType = computed(() => {
  if (childPughGrade.value === 'A级') return 'success'
  if (childPughGrade.value === 'B级') return 'warning'
  return 'danger'
})

const childPughDesc = computed(() => {
  if (childPughGrade.value === 'A级') return '肝功能代偿良好，预后较好'
  if (childPughGrade.value === 'B级') return '肝功能中度损害，需密切监测'
  return '肝功能失代偿，预后较差'
})

const loadRecords = async () => {
  // TODO: 从API加载数据
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      alt: 35,
      ast: 32,
      tbil: 15,
      alb: 42,
      plt: 180,
      inr: 1.0,
      status: '正常',
      notes: '肝功能正常'
    }
  ]
}

const addRecord = async () => {
  try {
    const alt = Number(form.value.alt)
    const tbil = Number(form.value.tbil)
    const alb = Number(form.value.alb)
    
    let status = '异常'
    if (alt <= 40 && tbil <= 21 && alb >= 35) {
      status = '正常'
    }

    const newRecord: LiverRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      alt,
      ast: Number(form.value.ast),
      tbil,
      alb,
      plt: Number(form.value.plt),
      inr: Number(form.value.inr),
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

const viewDetail = (row: LiverRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: LiverRecord) => {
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
    alt: '',
    ast: '',
    tbil: '',
    alb: '',
    plt: '',
    inr: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.liver-function-test {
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

.liver-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.alt { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.ast { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.tbil { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.metric-card.alb { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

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
</style>
