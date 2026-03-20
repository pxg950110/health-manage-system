<template>
  <div class="joint-examination">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">关节检查记录</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 关节受累概览 -->
      <el-row :gutter="20" class="joint-overview">
        <el-col :span="6">
          <div class="overview-card">
            <div class="overview-label">受累关节数</div>
            <div class="overview-value">{{ affectedJoints }}</div>
            <div class="overview-desc">个关节</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card">
            <div class="overview-label">DAS28评分</div>
            <div class="overview-value">{{ latestDAS28 || '--' }}</div>
            <div class="overview-desc" :class="das28Class">{{ das28Status }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card">
            <div class="overview-label">压痛关节数</div>
            <div class="overview-value">{{ tenderJoints }}</div>
            <div class="overview-desc">TJC28</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card">
            <div class="overview-label">肿胀关节数</div>
            <div class="overview-value">{{ swollenJoints }}</div>
            <div class="overview-desc">SJC28</div>
          </div>
        </el-col>
      </el-row>

      <!-- 关节分布图（28关节） -->
      <div class="joint-diagram">
        <h3>28关节评估</h3>
        <el-row :gutter="20">
          <el-col :span="6" v-for="joint in jointList" :key="joint.name">
            <div class="joint-item" :class="joint.status">
              <div class="joint-name">{{ joint.name }}</div>
              <div class="joint-status">
                <el-tag size="small" :type="joint.status === 'normal' ? 'success' : 'danger'">
                  {{ joint.statusText }}
                </el-tag>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 检查记录表 -->
      <el-table :data="records" style="width: 100%; margin-top: 20px">
        <el-table-column prop="examDate" label="检查日期" width="120" />
        <el-table-column prop="tenderCount" label="压痛关节数" width="120" />
        <el-table-column prop="swollenCount" label="肿胀关节数" width="120" />
        <el-table-column prop="das28" label="DAS28" width="100" />
        <el-table-column prop="esr" label="ESR(mm/h)" width="110" />
        <el-table-column prop="crp" label="CRP(mg/L)" width="110" />
        <el-table-column label="疾病活动度" width="120">
          <template #default="{ row }">
            <el-tag :type="getActivityType(row.activity)">
              {{ row.activity }}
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
    <el-dialog v-model="showAddDialog" title="添加关节检查记录" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="检查日期">
          <el-date-picker v-model="form.examDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="压痛关节数(28)">
          <el-input-number v-model="form.tenderCount" :min="0" :max="28" />
        </el-form-item>
        <el-form-item label="肿胀关节数(28)">
          <el-input-number v-model="form.swollenCount" :min="0" :max="28" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ESR">
              <el-input v-model="form.esr" placeholder="血沉 (mm/h)" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="CRP">
              <el-input v-model="form.crp" placeholder="C反应蛋白 (mg/L)" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="患者评分(VAS)">
          <el-slider v-model="form.vas" :max="100" show-input />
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

interface JointRecord {
  id: string
  examDate: string
  tenderCount: number
  swollenCount: number
  das28: number
  esr: number
  crp: number
  activity: string
  vas: number
  notes?: string
}

interface Joint {
  name: string
  status: 'normal' | 'tender' | 'swollen' | 'both'
  statusText: string
}

const records = ref<JointRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  examDate: '',
  tenderCount: 0,
  swollenCount: 0,
  esr: '',
  crp: '',
  vas: 0,
  notes: ''
})

// 28关节列表
const jointList = ref<Joint[]>([
  { name: '左肩', status: 'normal', statusText: '正常' },
  { name: '右肩', status: 'tender', statusText: '压痛' },
  { name: '左肘', status: 'swollen', statusText: '肿胀' },
  { name: '右肘', status: 'normal', statusText: '正常' },
  { name: '左腕', status: 'both', statusText: '压痛+肿胀' },
  { name: '右腕', status: 'tender', statusText: '压痛' },
  { name: '左手MCP1', status: 'normal', statusText: '正常' },
  { name: '右手MCP1', status: 'swollen', statusText: '肿胀' }
])

const affectedJoints = computed(() => {
  return jointList.value.filter(j => j.status !== 'normal').length
})

const tenderJoints = computed(() => {
  return jointList.value.filter(j => j.status === 'tender' || j.status === 'both').length
})

const swollenJoints = computed(() => {
  return jointList.value.filter(j => j.status === 'swollen' || j.status === 'both').length
})

const latestDAS28 = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0].das28.toFixed(2)
})

const das28Status = computed(() => {
  if (!latestDAS28.value) return '待评估'
  const score = parseFloat(latestDAS28.value)
  if (score < 2.6) return '缓解'
  if (score < 3.2) return '低活动度'
  if (score <= 5.1) return '中活动度'
  return '高活动度'
})

const das28Class = computed(() => {
  if (das28Status.value === '缓解') return 'status-remission'
  if (das28Status.value === '低活动度') return 'status-low'
  if (das28Status.value === '中活动度') return 'status-moderate'
  return 'status-high'
})

const getActivityType = (activity: string) => {
  if (activity === '缓解') return 'success'
  if (activity === '低活动度') return ''
  if (activity === '中活动度') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      examDate: '2026-03-15',
      tenderCount: 6,
      swollenCount: 4,
      das28: 3.8,
      esr: 28,
      crp: 12,
      activity: '中活动度',
      vas: 40,
      notes: '规律治疗中'
    }
  ]
}

const addRecord = async () => {
  try {
    const esr = Number(form.value.esr)
    const tender = form.value.tenderCount
    const swollen = form.value.swollenCount
    const vas = form.value.vas
    
    // 简化的DAS28计算
    const das28 = 0.56 * Math.sqrt(tender) + 0.28 * Math.sqrt(swollen) + 0.7 * Math.log(esr + 1) + 0.014 * vas
    
    let activity = '高活动度'
    if (das28 < 2.6) activity = '缓解'
    else if (das28 < 3.2) activity = '低活动度'
    else if (das28 <= 5.1) activity = '中活动度'

    const newRecord: JointRecord = {
      id: Date.now().toString(),
      examDate: form.value.examDate,
      tenderCount: tender,
      swollenCount: swollen,
      das28,
      esr,
      crp: Number(form.value.crp),
      activity,
      vas,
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

const viewDetail = (row: JointRecord) => {
  ElMessage.info(`查看记录: ${row.examDate}`)
}

const deleteRecord = async (row: JointRecord) => {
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
    examDate: '',
    tenderCount: 0,
    swollenCount: 0,
    esr: '',
    crp: '',
    vas: 0,
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.joint-examination {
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

.joint-overview {
  margin-bottom: 20px;
}

.overview-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.overview-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.overview-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 5px;
}

.overview-desc {
  font-size: 12px;
  opacity: 0.8;
}

.status-remission { color: #67C23A; font-weight: bold; }
.status-low { color: #409EFF; font-weight: bold; }
.status-moderate { color: #E6A23C; font-weight: bold; }
.status-high { color: #F56C6C; font-weight: bold; }

.joint-diagram {
  margin: 20px 0;
}

.joint-diagram h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.joint-item {
  padding: 10px;
  margin-bottom: 10px;
  border-radius: 4px;
  background: #f5f7fa;
  border-left: 4px solid #67C23A;
}

.joint-item.tender { border-left-color: #E6A23C; }
.joint-item.swollen { border-left-color: #F56C6C; }
.joint-item.both { border-left-color: #909399; }

.joint-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.joint-status {
  font-size: 12px;
}
</style>
