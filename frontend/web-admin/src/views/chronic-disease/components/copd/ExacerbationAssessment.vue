<template>
  <div class="exacerbation-assessment">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">急性加重评估</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 急性加重概览 -->
      <el-row :gutter="20" class="exacerbation-metrics">
        <el-col :span="8">
          <div class="metric-card frequency">
            <div class="metric-label">年加重次数</div>
            <div class="metric-value">{{ yearlyExacerbations }}</div>
            <div class="metric-unit">次/年</div>
            <div class="metric-desc">{{ frequencyLevel }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card severity">
            <div class="metric-label">最近加重严重度</div>
            <div class="metric-value">{{ latestRecord?.severity || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ severityDesc }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card risk">
            <div class="metric-label">住院风险</div>
            <div class="metric-value">{{ hospitalizationRisk }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ riskDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 急性加重提示 -->
      <el-alert
        :title="exacerbationAlert.title"
        :type="exacerbationAlert.type"
        :description="exacerbationAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 急性加重记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="exacerbationDate" label="加重日期" width="120" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)">
              {{ row.severity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hospitalization" label="住院" width="80">
          <template #default="{ row }">
            <el-tag :type="row.hospitalization ? 'danger' : 'success'">
              {{ row.hospitalization ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="triggers" label="诱因" width="150" />
        <el-table-column prop="treatment" label="治疗" width="120" />
        <el-table-column prop="duration" label="持续时间(天)" width="100" />
        <el-table-column prop="notes" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加急性加重记录" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="加重日期">
          <el-date-picker v-model="form.exacerbationDate" type="date" placeholder="选择日期" />
        </el-form-item>
        
        <el-divider content-position="left">严重程度评估</el-divider>
        <el-form-item label="严重程度">
          <el-radio-group v-model="form.severity">
            <el-radio label="轻度">轻度（仅增加用药）</el-radio>
            <el-radio label="中度">中度（需全身激素/抗生素）</el-radio>
            <el-radio label="重度">重度（需住院）</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-divider content-position="left">诱因分析</el-divider>
        <el-form-item label="诱因">
          <el-checkbox-group v-model="form.triggers">
            <el-checkbox label="呼吸道感染">呼吸道感染</el-checkbox>
            <el-checkbox label="细菌感染">细菌感染</el-checkbox>
            <el-checkbox label="环境因素">环境因素</el-checkbox>
            <el-checkbox label="冷空气">冷空气</el-checkbox>
            <el-checkbox label="过敏原">过敏原</el-checkbox>
            <el-checkbox label="中断治疗">中断治疗</el-checkbox>
            <el-checkbox label="其他">其他</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-divider content-position="left">治疗情况</el-divider>
        <el-form-item label="是否住院">
          <el-radio-group v-model="form.hospitalization">
            <el-radio :label="true">是</el-radio>
            <el-radio :label="false">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="治疗方式">
          <el-select v-model="form.treatment" placeholder="选择治疗方式">
            <el-option label="增加支气管扩张剂" value="增加支气管扩张剂" />
            <el-option label="全身激素" value="全身激素" />
            <el-option label="抗生素" value="抗生素" />
            <el-option label="氧疗" value="氧疗" />
            <el-option label="无创通气" value="无创通气" />
            <el-option label="有创通气" value="有创通气" />
          </el-select>
        </el-form-item>
        <el-form-item label="持续时间">
          <el-input v-model="form.duration" placeholder="天数" />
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

interface ExacerbationRecord {
  id: string
  exacerbationDate: string
  severity: string
  hospitalization: boolean
  triggers: string[]
  treatment: string
  duration: number
  notes?: string
}

const records = ref<ExacerbationRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  exacerbationDate: '',
  severity: '轻度',
  hospitalization: false,
  triggers: [] as string[],
  treatment: '',
  duration: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const yearlyExacerbations = computed(() => {
  const currentYear = new Date().getFullYear()
  return records.value.filter(r => 
    new Date(r.exacerbationDate).getFullYear() === currentYear
  ).length
})

const frequencyLevel = computed(() => {
  const count = yearlyExacerbations.value
  if (count === 0) return '无急性加重'
  if (count <= 1) return '低风险'
  if (count <= 2) return '中风险'
  return '高风险'
})

const severityDesc = computed(() => {
  if (!latestRecord.value) return '--'
  const severity = latestRecord.value.severity
  if (severity === '轻度') return '门诊治疗即可'
  if (severity === '中度') return '需全身激素/抗生素'
  return '需住院治疗'
})

const hospitalizationRisk = computed(() => {
  const count = yearlyExacerbations.value
  const hasSevere = records.value.some(r => r.severity === '重度')
  
  if (count >= 3 || hasSevere) return '高风险'
  if (count >= 2) return '中风险'
  return '低风险'
})

const riskDesc = computed(() => {
  if (hospitalizationRisk.value === '高风险') return '年加重≥3次或有重度加重'
  if (hospitalizationRisk.value === '中风险') return '年加重2次'
  return '年加重0-1次'
})

const exacerbationAlert = computed(() => {
  const count = yearlyExacerbations.value
  
  if (count === 0) {
    return { title: '无急性加重', type: 'success', description: '病情稳定，继续维持治疗' }
  }
  if (count <= 1) {
    return { title: '低风险', type: 'success', description: '继续规范治疗，定期随访' }
  }
  if (count <= 2) {
    return { title: '中风险', type: 'warning', description: '建议优化治疗方案，避免诱因' }
  }
  return { title: '高风险', type: 'error', description: '建议强化治疗，考虑联合用药' }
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
      exacerbationDate: '2026-02-15',
      severity: '中度',
      hospitalization: false,
      triggers: ['呼吸道感染', '细菌感染'],
      treatment: '全身激素',
      duration: 7,
      notes: '受凉后出现咳嗽加重、痰量增多'
    }
  ]
}

const addRecord = async () => {
  try {
    const newRecord: ExacerbationRecord = {
      id: Date.now().toString(),
      exacerbationDate: form.value.exacerbationDate,
      severity: form.value.severity,
      hospitalization: form.value.hospitalization,
      triggers: form.value.triggers,
      treatment: form.value.treatment,
      duration: parseInt(form.value.duration),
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

const viewDetail = (row: ExacerbationRecord) => {
  ElMessage.info(`查看记录: ${row.exacerbationDate}`)
}

const deleteRecord = async (row: ExacerbationRecord) => {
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
    exacerbationDate: '',
    severity: '轻度',
    hospitalization: false,
    triggers: [],
    treatment: '',
    duration: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.exacerbation-assessment {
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

.exacerbation-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.frequency { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.severity { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.risk { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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

.metric-desc {
  font-size: 11px;
  opacity: 0.9;
}
</style>
