<template>
  <div class="ctpa-record">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">CTPA影像记录</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- CTPA结果概览 -->
      <el-row :gutter="20" class="ctpa-metrics">
        <el-col :span="8">
          <div class="metric-card result">
            <div class="metric-label">CTPA结果</div>
            <div class="metric-value">{{ latestRecord?.ctpaResult || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-status" :class="resultClass">{{ resultStatus }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card location">
            <div class="metric-label">栓塞部位</div>
            <div class="metric-value">{{ embolismLocation }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ embolismDesc }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card severity">
            <div class="metric-label">栓塞严重度</div>
            <div class="metric-value">{{ latestRecord?.severity || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ severityDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- CTPA评估提示 -->
      <el-alert
        :title="ctpaAlert.title"
        :type="ctpaAlert.type"
        :description="ctpaAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- CTPA记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column label="CTPA结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.ctpaResult === '阳性' ? 'danger' : 'success'">
              {{ row.ctpaResult }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="embolismLocation" label="栓塞部位" width="150" />
        <el-table-column prop="severity" label="严重度" width="100" />
        <el-table-column prop="rvDysfunction" label="右心功能不全" width="110" />
        <el-table-column prop="troponin" label="肌钙蛋白" width="100" />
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
    <el-dialog v-model="showAddDialog" title="添加CTPA影像记录" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="CTPA结果">
          <el-radio-group v-model="form.ctpaResult">
            <el-radio label="阳性">阳性（发现栓塞）</el-radio>
            <el-radio label="阴性">阴性（未见栓塞）</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-divider content-position="left">栓塞详情（阳性时填写）</el-divider>
        <el-form-item label="栓塞部位">
          <el-select v-model="form.embolismLocation" placeholder="选择部位" multiple>
            <el-option label="主肺动脉" value="主肺动脉" />
            <el-option label="左右肺动脉干" value="左右肺动脉干" />
            <el-option label="叶动脉" value="叶动脉" />
            <el-option label="段动脉" value="段动脉" />
            <el-option label="亚段动脉" value="亚段动脉" />
          </el-select>
        </el-form-item>
        <el-form-item label="栓塞严重度">
          <el-select v-model="form.severity" placeholder="选择严重度">
            <el-option label="低危" value="低危" />
            <el-option label="中低危" value="中低危" />
            <el-option label="中高危" value="中高危" />
            <el-option label="高危" value="高危" />
          </el-select>
        </el-form-item>
        <el-form-item label="右心功能不全">
          <el-radio-group v-model="form.rvDysfunction">
            <el-radio label="有">有</el-radio>
            <el-radio label="无">无</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="肌钙蛋白">
          <el-input v-model="form.troponin" placeholder="ng/mL" />
        </el-form-item>
        <el-form-item label="影像报告">
          <el-input v-model="form.report" type="textarea" :rows="3" placeholder="粘贴影像报告内容" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" />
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

interface CTPARecord {
  id: string
  testDate: string
  ctpaResult: string
  embolismLocation: string[]
  severity: string
  rvDysfunction: string
  troponin: string
  report?: string
  notes?: string
}

const records = ref<CTPARecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  ctpaResult: '阴性',
  embolismLocation: [] as string[],
  severity: '',
  rvDysfunction: '无',
  troponin: '',
  report: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const resultStatus = computed(() => {
  if (!latestRecord.value) return '--'
  return latestRecord.value.ctpaResult === '阳性' ? '发现栓塞' : '未见栓塞'
})

const resultClass = computed(() => {
  return resultStatus.value === '发现栓塞' ? 'status-abnormal' : 'status-normal'
})

const embolismLocation = computed(() => {
  if (!latestRecord.value || latestRecord.value.ctpaResult === '阴性') return '--'
  const locations = latestRecord.value.embolismLocation
  if (locations.length === 0) return '--'
  if (locations.length <= 2) return locations.join('、')
  return `${locations[0]}等${locations.length}处`
})

const embolismDesc = computed(() => {
  if (embolismLocation.value === '--') return '无栓塞'
  return '需关注'
})

const severityDesc = computed(() => {
  if (!latestRecord.value || latestRecord.value.ctpaResult === '阴性') return '无栓塞'
  const severity = latestRecord.value.severity
  if (severity === '高危') return '需紧急处理'
  if (severity === '中高危') return '需密切监测'
  if (severity === '中低危') return '需规范治疗'
  return '可门诊治疗'
})

const ctpaAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加CTPA影像记录' }
  }
  
  const result = latestRecord.value.ctpaResult
  const severity = latestRecord.value.severity
  
  if (result === '阴性') {
    return { title: 'CTPA阴性', type: 'success', description: '未见肺动脉栓塞' }
  }
  if (severity === '高危') {
    return { title: '高危肺栓塞', type: 'error', description: '建议立即溶栓或取栓治疗' }
  }
  if (severity === '中高危') {
    return { title: '中高危肺栓塞', type: 'error', description: '建议住院治疗，密切监测' }
  }
  if (severity === '中低危') {
    return { title: '中低危肺栓塞', type: 'warning', description: '建议抗凝治疗，定期随访' }
  }
  return { title: '低危肺栓塞', type: 'warning', description: '可考虑门诊抗凝治疗' }
})

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      ctpaResult: '阳性',
      embolismLocation: ['左右肺动脉干', '叶动脉'],
      severity: '中低危',
      rvDysfunction: '无',
      troponin: '0.02',
      report: '左右肺动脉干及叶动脉可见充盈缺损，考虑肺动脉栓塞',
      notes: '患者呼吸困难，D-二聚体升高'
    }
  ]
}

const addRecord = async () => {
  try {
    const newRecord: CTPARecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      ctpaResult: form.value.ctpaResult,
      embolismLocation: form.value.embolismLocation,
      severity: form.value.severity,
      rvDysfunction: form.value.rvDysfunction,
      troponin: form.value.troponin,
      report: form.value.report,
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

const viewDetail = (row: CTPARecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: CTPARecord) => {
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
    ctpaResult: '阴性',
    embolismLocation: [],
    severity: '',
    rvDysfunction: '无',
    troponin: '',
    report: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.ctpa-record {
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

.ctpa-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.result { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.location { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.severity { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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
.status-abnormal { color: #F56C6C; }
</style>
