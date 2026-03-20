<template>
  <div class="dialysis-plan-manager">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">透析方案管理</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加方案
          </el-button>
        </div>
      </template>

      <!-- 当前透析方案 -->
      <div class="current-plan">
        <h3>当前透析方案</h3>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="透析类型">{{ currentPlan?.dialysisType || '--' }}</el-descriptions-item>
          <el-descriptions-item label="透析频率">{{ currentPlan?.frequency || '--' }}</el-descriptions-item>
          <el-descriptions-item label="每次时长">{{ currentPlan?.duration || '--' }}小时</el-descriptions-item>
          <el-descriptions-item label="血管通路">{{ currentPlan?.accessType || '--' }}</el-descriptions-item>
          <el-descriptions-item label="透析器">{{ currentPlan?.dialyzer || '--' }}</el-descriptions-item>
          <el-descriptions-item label="抗凝方式">{{ currentPlan?.anticoagulation || '--' }}</el-descriptions-item>
          <el-descriptions-item label="目标干体重">{{ currentPlan?.targetWeight || '--' }}kg</el-descriptions-item>
          <el-descriptions-item label="开始日期">{{ currentPlan?.startDate || '--' }}</el-descriptions-item>
          <el-descriptions-item label="主治医生">{{ currentPlan?.doctor || '--' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 透析记录列表 -->
      <el-table :data="dialysisRecords" style="width: 100%; margin-top: 20px">
        <el-table-column prop="date" label="透析日期" width="120" />
        <el-table-column prop="dialysisType" label="透析类型" width="120" />
        <el-table-column prop="duration" label="时长(小时)" width="100" />
        <el-table-column prop="preWeight" label="透前体重(kg)" width="120" />
        <el-table-column prop="postWeight" label="透后体重(kg)" width="120" />
        <el-table-column prop="ultrafiltration" label="超滤量(L)" width="100" />
        <el-table-column prop="ktv" label="Kt/V" width="80" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="primary" @click="editRecord(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加方案对话框 -->
    <el-dialog v-model="showAddDialog" title="添加透析方案" width="700px">
      <el-form :model="planForm" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="透析类型">
              <el-select v-model="planForm.dialysisType" placeholder="选择类型">
                <el-option label="血液透析(HD)" value="HD" />
                <el-option label="腹膜透析(PD)" value="PD" />
                <el-option label="血液滤过(HF)" value="HF" />
                <el-option label="血液透析滤过(HDF)" value="HDF" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="透析频率">
              <el-select v-model="planForm.frequency" placeholder="选择频率">
                <el-option label="每周2次" value="2/week" />
                <el-option label="每周3次" value="3/week" />
                <el-option label="每两周5次" value="5/2weeks" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="每次时长">
              <el-input v-model="planForm.duration" placeholder="单位: 小时" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="血管通路">
              <el-select v-model="planForm.accessType" placeholder="选择通路">
                <el-option label="自体动静脉内瘘" value="AVF" />
                <el-option label="人工血管内瘘" value="AVG" />
                <el-option label="中心静脉导管" value="CVC" />
                <el-option label="腹膜透析导管" value="PD Catheter" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="透析器">
              <el-input v-model="planForm.dialyzer" placeholder="透析器型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="抗凝方式">
              <el-select v-model="planForm.anticoagulation" placeholder="选择方式">
                <el-option label="普通肝素" value="Heparin" />
                <el-option label="低分子肝素" value="LMWH" />
                <el-option label="无抗凝" value="No anticoagulation" />
                <el-option label="枸橼酸钠" value="Citrate" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="目标干体重">
              <el-input v-model="planForm.targetWeight" placeholder="单位: kg" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开始日期">
              <el-date-picker v-model="planForm.startDate" type="date" placeholder="选择日期" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="主治医生">
          <el-input v-model="planForm.doctor" placeholder="主治医生姓名" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="planForm.notes" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="savePlan">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

interface DialysisPlan {
  id: string
  dialysisType: string
  frequency: string
  duration: number
  accessType: string
  dialyzer: string
  anticoagulation: string
  targetWeight: number
  startDate: string
  doctor: string
  notes?: string
}

interface DialysisRecord {
  id: string
  date: string
  dialysisType: string
  duration: number
  preWeight: number
  postWeight: number
  ultrafiltration: number
  ktv: number
}

const currentPlan = ref<DialysisPlan | null>(null)
const dialysisRecords = ref<DialysisRecord[]>([])
const showAddDialog = ref(false)
const planForm = ref({
  dialysisType: '',
  frequency: '',
  duration: '',
  accessType: '',
  dialyzer: '',
  anticoagulation: '',
  targetWeight: '',
  startDate: '',
  doctor: '',
  notes: ''
})

const loadData = async () => {
  // TODO: 从API加载数据
  currentPlan.value = {
    id: '1',
    dialysisType: 'HD',
    frequency: '3/week',
    duration: 4,
    accessType: 'AVF',
    dialyzer: 'F7',
    anticoagulation: 'LMWH',
    targetWeight: 65,
    startDate: '2026-01-15',
    doctor: '王医生',
    notes: '规律透析'
  }

  dialysisRecords.value = [
    {
      id: '1',
      date: '2026-03-18',
      dialysisType: 'HD',
      duration: 4,
      preWeight: 68.5,
      postWeight: 65.2,
      ultrafiltration: 3.3,
      ktv: 1.4
    }
  ]
}

const savePlan = async () => {
  try {
    // TODO: 调用API保存方案
    ElMessage.success('方案保存成功')
    showAddDialog.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const viewDetail = (row: DialysisRecord) => {
  ElMessage.info(`查看详情: ${row.date}`)
}

const editRecord = (row: DialysisRecord) => {
  ElMessage.info(`编辑记录: ${row.date}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dialysis-plan-manager {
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

.current-plan {
  margin-bottom: 20px;
}

.current-plan h3 {
  margin-bottom: 15px;
  color: #409EFF;
}
</style>
