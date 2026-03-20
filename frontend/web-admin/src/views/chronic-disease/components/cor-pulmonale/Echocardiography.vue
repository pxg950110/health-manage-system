<template>
  <div class="echocardiography">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">心脏彩超监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 心脏结构指标 -->
      <el-row :gutter="20" class="cardiac-metrics">
        <el-col :span="6">
          <div class="metric-card lv">
            <div class="metric-label">左室射血分数</div>
            <div class="metric-value">{{ latestRecord?.lvef || '--' }}</div>
            <div class="metric-unit">%</div>
            <div class="metric-status" :class="lvefClass">{{ lvefStatus }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card rv">
            <div class="metric-label">右室内径</div>
            <div class="metric-value">{{ latestRecord?.rvid || '--' }}</div>
            <div class="metric-unit">mm</div>
            <div class="metric-status" :class="rvidClass">{{ rvidStatus }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card ra">
            <div class="metric-label">右房内径</div>
            <div class="metric-value">{{ latestRecord?.raid || '--' }}</div>
            <div class="metric-unit">mm</div>
            <div class="metric-status" :class="raidClass">{{ raidStatus }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card function">
            <div class="metric-label">右心功能</div>
            <div class="metric-value">{{ rvFunction }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ rvFunctionDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 右心评估 -->
      <el-alert
        :title="rvAlert.title"
        :type="rvAlert.type"
        :description="rvAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 详细参数 -->
      <div class="detailed-parameters">
        <h3>详细参数</h3>
        <el-row :gutter="15">
          <el-col :span="6">
            <div class="param-card">
              <div class="param-label">左室舒张末径(LVEDD)</div>
              <div class="param-value">{{ latestRecord?.lvedd || '--' }} mm</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="param-card">
              <div class="param-label">室间隔厚度(IVS)</div>
              <div class="param-value">{{ latestRecord?.ivs || '--' }} mm</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="param-card">
              <div class="param-label">TAPSE</div>
              <div class="param-value">{{ latestRecord?.tapse || '--' }} mm</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="param-card">
              <div class="param-label">三尖瓣反流速度</div>
              <div class="param-value">{{ latestRecord?.trVelocity || '--' }} m/s</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 检查记录表 -->
      <el-table :data="records" style="width: 100%; margin-top: 20px">
        <el-table-column prop="testDate" label="检查日期" width="120" />
        <el-table-column prop="lvef" label="LVEF(%)" width="100" />
        <el-table-column prop="rvid" label="RVID(mm)" width="100" />
        <el-table-column prop="raid" label="RAID(mm)" width="100" />
        <el-table-column prop="tapse" label="TAPSE(mm)" width="100" />
        <el-table-column prop="trGrade" label="三尖瓣反流" width="100" />
        <el-table-column label="右心功能" width="120">
          <template #default="{ row }">
            <el-tag :type="getRVType(row.rvFunction)">
              {{ row.rvFunction }}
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
    <el-dialog v-model="showAddDialog" title="添加心脏彩超记录" width="800px">
      <el-form :model="form" label-width="150px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>

        <el-divider content-position="left">左心参数</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="左室射血分数">
              <el-input v-model="form.lvef" placeholder="%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="左室舒张末径">
              <el-input v-model="form.lvedd" placeholder="mm" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">右心参数</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="右室内径">
              <el-input v-model="form.rvid" placeholder="mm" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="右房内径">
              <el-input v-model="form.raid" placeholder="mm" />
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
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="室间隔厚度">
              <el-input v-model="form.ivs" placeholder="mm" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="三尖瓣反流速度">
              <el-input v-model="form.trVelocity" placeholder="m/s" />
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

interface EchoRecord {
  id: string
  testDate: string
  lvef: number
  lvedd: number
  rvid: number
  raid: number
  tapse: number
  trGrade: string
  trVelocity: number
  ivs: number
  rvFunction: string
  notes?: string
}

const records = ref<EchoRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  lvef: '',
  lvedd: '',
  rvid: '',
  raid: '',
  tapse: '',
  trGrade: '',
  trVelocity: '',
  ivs: '',
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const lvefStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const lvef = latestRecord.value.lvef
  if (lvef >= 50) return '正常'
  if (lvef >= 40) return '轻度降低'
  return '降低'
})

const lvefClass = computed(() => {
  if (lvefStatus.value === '正常') return 'status-normal'
  if (lvefStatus.value === '轻度降低') return 'status-mild'
  return 'status-abnormal'
})

const rvidStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const rvid = latestRecord.value.rvid
  if (rvid <= 25) return '正常'
  if (rvid <= 30) return '轻度增大'
  return '增大'
})

const rvidClass = computed(() => {
  if (rvidStatus.value === '正常') return 'status-normal'
  if (rvidStatus.value === '轻度增大') return 'status-mild'
  return 'status-enlarged'
})

const raidStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const raid = latestRecord.value.raid
  if (raid <= 40) return '正常'
  return '增大'
})

const raidClass = computed(() => {
  return raidStatus.value === '正常' ? 'status-normal' : 'status-enlarged'
})

const rvFunction = computed(() => {
  if (!latestRecord.value) return '--'
  const tapse = latestRecord.value.tapse
  if (tapse >= 17) return '正常'
  if (tapse >= 14) return '轻度降低'
  return '降低'
})

const rvFunctionDesc = computed(() => {
  if (rvFunction.value === '正常') return 'TAPSE正常'
  return 'TAPSE降低'
})

const rvAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加心脏彩超记录' }
  }

  const rvid = latestRecord.value.rvid
  const tapse = latestRecord.value.tapse
  const trGrade = latestRecord.value.trGrade

  if (rvid > 30 && tapse < 14) {
    return { title: '右心功能明显受损', type: 'error', description: '右室扩大+TAPSE降低，建议积极治疗' }
  }
  if (rvid > 25 || tapse < 17) {
    return { title: '右心功能轻度受损', type: 'warning', description: '建议定期随访，评估治疗效果' }
  }
  return { title: '右心功能正常', type: 'success', description: '继续治疗，定期复查' }
})

const getRVType = (func: string) => {
  if (func === '正常') return 'success'
  if (func === '轻度降低') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      lvef: 58,
      lvedd: 48,
      rvid: 28,
      raid: 38,
      tapse: 16,
      trGrade: '轻度',
      trVelocity: 2.8,
      ivs: 10,
      rvFunction: '轻度降低',
      notes: '右室轻度增大，左心功能正常'
    }
  ]
}

const addRecord = async () => {
  try {
    const tapse = parseFloat(form.value.tapse)

    let rvFunction = '降低'
    if (tapse >= 17) rvFunction = '正常'
    else if (tapse >= 14) rvFunction = '轻度降低'

    const newRecord: EchoRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      lvef: parseFloat(form.value.lvef),
      lvedd: parseFloat(form.value.lvedd),
      rvid: parseFloat(form.value.rvid),
      raid: parseFloat(form.value.raid),
      tapse,
      trGrade: form.value.trGrade,
      trVelocity: parseFloat(form.value.trVelocity),
      ivs: parseFloat(form.value.ivs),
      rvFunction,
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

const viewDetail = (row: EchoRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: EchoRecord) => {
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
    lvef: '',
    lvedd: '',
    rvid: '',
    raid: '',
    tapse: '',
    trGrade: '',
    trVelocity: '',
    ivs: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.echocardiography {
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

.cardiac-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.lv { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.rv { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.ra { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.metric-card.function { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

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
.status-abnormal { color: #F56C6C; }
.status-enlarged { color: #F56C6C; }

.detailed-parameters {
  margin: 20px 0;
}

.detailed-parameters h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.param-card {
  text-align: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.param-label {
  font-size: 12px;
  color: #606266;
  margin-bottom: 8px;
}

.param-value {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}
</style>
