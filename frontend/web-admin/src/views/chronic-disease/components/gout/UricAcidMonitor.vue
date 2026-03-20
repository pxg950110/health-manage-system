<template>
  <div class="uric-acid-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">尿酸监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 尿酸指标概览 -->
      <el-row :gutter="20" class="uric-metrics">
        <el-col :span="12">
          <div class="metric-card current">
            <div class="metric-label">当前尿酸</div>
            <div class="metric-value">{{ latestRecord?.uricAcid || '--' }}</div>
            <div class="metric-unit">μmol/L</div>
            <div class="metric-status" :class="uricClass">{{ uricStatus }}</div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="metric-card target">
            <div class="metric-label">目标尿酸</div>
            <div class="metric-value">{{ targetUric }}</div>
            <div class="metric-unit">μmol/L</div>
            <div class="metric-desc">{{ targetDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 达标评估 -->
      <el-alert
        :title="uricAlert.title"
        :type="uricAlert.type"
        :description="uricAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 尿酸趋势 -->
      <el-divider content-position="left">尿酸趋势</el-divider>
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="uricAcid" label="尿酸(μmol/L)" width="120">
          <template #default="{ row }">
            <el-tag :type="getUricType(row.uricAcid)">
              {{ row.uricAcid }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.uricAcid < 360 ? 'success' : 'danger'">
              {{ row.uricAcid < 360 ? '达标' : '未达标' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="medication" label="用药情况" width="150" />
        <el-table-column prop="diet" label="饮食控制" width="100" />
        <el-table-column prop="notes" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 监测建议 -->
      <el-divider content-position="left">监测建议</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="suggestion-item">
            <el-icon><Calendar /></el-icon>
            <div class="suggestion-content">
              <div class="suggestion-title">监测频率</div>
              <p>降尿酸治疗初期：每2-4周监测一次</p>
              <p>达标后：每3-6个月监测一次</p>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="suggestion-item">
            <el-icon><Warning /></el-icon>
            <div class="suggestion-content">
              <div class="suggestion-title">注意事项</div>
              <p>急性发作期不急于降尿酸</p>
              <p>多饮水，限制高嘌呤食物</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加尿酸检查记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="尿酸值">
          <el-input v-model="form.uricAcid" placeholder="μmol/L" />
        </el-form-item>
        <el-form-item label="用药情况">
          <el-select v-model="form.medication" placeholder="选择用药">
            <el-option label="未用药" value="未用药" />
            <el-option label="别嘌醇" value="别嘌醇" />
            <el-option label="非布司他" value="非布司他" />
            <el-option label="苯溴马隆" value="苯溴马隆" />
          </el-select>
        </el-form-item>
        <el-form-item label="饮食控制">
          <el-radio-group v-model="form.diet">
            <el-radio label="严格">严格</el-radio>
            <el-radio label="一般">一般</el-radio>
            <el-radio label="较差">较差</el-radio>
          </el-radio-group>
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
import { Plus, Calendar, Warning } from '@element-plus/icons-vue'

interface UricRecord {
  id: string
  testDate: string
  uricAcid: number
  medication: string
  diet: string
  notes?: string
}

const showAddDialog = ref(false)
const records = ref<UricRecord[]>([
  {
    id: '1',
    testDate: '2026-03-15',
    uricAcid: 520,
    medication: '非布司他',
    diet: '一般',
    notes: '较上次升高，需加强饮食控制'
  }
])

const targetUric = ref(360)

const form = ref({
  testDate: '',
  uricAcid: '',
  medication: '未用药',
  diet: '一般',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const uricStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const uric = latestRecord.value.uricAcid
  if (uric < 360) return '达标'
  if (uric < 420) return '轻度升高'
  if (uric < 480) return '中度升高'
  return '重度升高'
})

const uricClass = computed(() => {
  if (uricStatus.value === '达标') return 'status-normal'
  if (uricStatus.value === '轻度升高') return 'status-mild'
  if (uricStatus.value === '中度升高') return 'status-moderate'
  return 'status-severe'
})

const targetDesc = computed(() => {
  return '无痛风石者<360，有痛风石者<300'
})

const uricAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加尿酸检查记录' }
  }
  
  const uric = latestRecord.value.uricAcid
  
  if (uric < 360) {
    return { title: '尿酸达标', type: 'success', description: `当前尿酸${uric}μmol/L，继续维持治疗` }
  }
  if (uric < 420) {
    return { title: '轻度升高', type: 'warning', description: `当前尿酸${uric}μmol/L，建议加强饮食控制` }
  }
  return { title: '尿酸升高', type: 'error', description: `当前尿酸${uric}μmol/L，建议药物治疗` }
})

const getUricType = (uric: number) => {
  if (uric < 360) return 'success'
  if (uric < 420) return 'warning'
  return 'danger'
}

const viewDetail = (row: UricRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: UricRecord) => {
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

const addRecord = async () => {
  try {
    const newRecord: UricRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      uricAcid: parseFloat(form.value.uricAcid),
      medication: form.value.medication,
      diet: form.value.diet,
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

const resetForm = () => {
  form.value = {
    testDate: '',
    uricAcid: '',
    medication: '未用药',
    diet: '一般',
    notes: ''
  }
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped>
.uric-acid-monitor {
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

.uric-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 30px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.current { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.target { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

.metric-label {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 15px;
}

.metric-value {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
}

.metric-unit {
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 10px;
}

.metric-status,
.metric-desc {
  font-size: 14px;
  font-weight: bold;
}

.status-normal { color: #67C23A; }
.status-mild { color: #E6A23C; }
.status-moderate { color: #F56C6C; }
.status-severe { color: #F56C6C; font-weight: bold; }

.suggestion-item {
  display: flex;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.suggestion-item .el-icon {
  font-size: 40px;
  color: #409EFF;
  margin-right: 20px;
}

.suggestion-title {
  font-weight: bold;
  margin-bottom: 10px;
}

.suggestion-content p {
  margin: 5px 0;
  color: #666;
  font-size: 14px;
}
</style>
