<template>
  <div class="symptom-monitoring">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">慢性支气管炎症状监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 症状概览 -->
      <el-row :gutter="20" class="symptom-overview">
        <el-col :span="6">
          <div class="overview-card cough">
            <div class="overview-label">咳嗽</div>
            <div class="overview-value">{{ latestRecord?.coughLevel || '--' }}</div>
            <div class="overview-desc">{{ getCoughDesc(latestRecord?.coughLevel) }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card sputum">
            <div class="overview-label">咳痰量</div>
            <div class="overview-value">{{ latestRecord?.sputumVolume || '--' }}</div>
            <div class="overview-desc">ml/日</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card dyspnea">
            <div class="overview-label">呼吸困难</div>
            <div class="overview-value">{{ latestRecord?.dyspneaGrade || '--' }}</div>
            <div class="overview-desc">mMRC分级</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="overview-card status">
            <div class="overview-label">疾病状态</div>
            <div class="overview-value">{{ diseaseStatus }}</div>
            <div class="overview-desc">{{ statusDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 症状日记 -->
      <div class="symptom-diary">
        <h3>症状日记</h3>
        <el-table :data="records" style="width: 100%">
          <el-table-column prop="recordDate" label="日期" width="120" />
          <el-table-column prop="coughLevel" label="咳嗽(0-10)" width="100" />
          <el-table-column prop="sputumVolume" label="咳痰量(ml)" width="100" />
          <el-table-column prop="sputumColor" label="痰液颜色" width="100">
            <template #default="{ row }">
              <el-tag :type="getSputumColorType(row.sputumColor)">
                {{ row.sputumColor }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="dyspneaGrade" label="mMRC分级" width="100" />
          <el-table-column label="急性加重" width="100">
            <template #default="{ row }">
              <el-tag :type="row.exacerbation ? 'danger' : 'success'">
                {{ row.exacerbation ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="notes" label="备注" />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" @click="viewDetail(row)">查看</el-button>
              <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 急性加重预警 -->
      <el-alert
        v-if="showExacerbationWarning"
        title="急性加重风险预警"
        type="warning"
        description="近3天症状加重，咳痰量增加或痰液变脓，建议尽快就医评估"
        show-icon
        :closable="false"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加症状记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="记录日期">
          <el-date-picker v-model="form.recordDate" type="date" placeholder="选择日期" />
        </el-form-item>
        
        <el-form-item label="咳嗽程度(0-10)">
          <el-slider v-model="form.coughLevel" :max="10" show-input />
        </el-form-item>
        
        <el-form-item label="咳痰量">
          <el-input v-model="form.sputumVolume" placeholder="ml/日">
            <template #append>ml</template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="痰液颜色">
          <el-select v-model="form.sputumColor" placeholder="选择颜色">
            <el-option label="白色/透明" value="白色/透明" />
            <el-option label="黄色" value="黄色" />
            <el-option label="绿色" value="绿色" />
            <el-option label="脓性" value="脓性" />
            <el-option label="带血" value="带血" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="呼吸困难(mMRC)">
          <el-radio-group v-model="form.dyspneaGrade">
            <el-radio :label="0">0级 - 仅剧烈活动时</el-radio>
            <el-radio :label="1">1级 - 平地快走/上坡</el-radio>
            <el-radio :label="2">2级 - 平地行走</el-radio>
            <el-radio :label="3">3级 - 停歇休息</el-radio>
            <el-radio :label="4">4级 - 日常活动受限</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="其他症状">
          <el-checkbox-group v-model="form.otherSymptoms">
            <el-checkbox label="发热">发热</el-checkbox>
            <el-checkbox label="胸闷">胸闷</el-checkbox>
            <el-checkbox label="喘息">喘息</el-checkbox>
            <el-checkbox label="乏力">乏力</el-checkbox>
          </el-checkbox-group>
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

interface SymptomRecord {
  id: string
  recordDate: string
  coughLevel: number
  sputumVolume: number
  sputumColor: string
  dyspneaGrade: number
  exacerbation: boolean
  otherSymptoms: string[]
  notes?: string
}

const records = ref<SymptomRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  recordDate: '',
  coughLevel: 5,
  sputumVolume: '',
  sputumColor: '',
  dyspneaGrade: 0,
  otherSymptoms: [] as string[],
  notes: ''
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const diseaseStatus = computed(() => {
  if (!latestRecord.value) return '--'
  const cough = latestRecord.value.coughLevel
  const dyspnea = latestRecord.value.dyspneaGrade
  
  if (cough <= 3 && dyspnea <= 1) return '稳定期'
  if (cough <= 6 && dyspnea <= 2) return '轻度症状'
  return '症状明显'
})

const statusDesc = computed(() => {
  if (diseaseStatus.value === '稳定期') return '病情稳定'
  if (diseaseStatus.value === '轻度症状') return '注意观察'
  return '建议就医'
})

const showExacerbationWarning = computed(() => {
  if (records.value.length < 3) return false
  const recent3 = records.value.slice(0, 3)
  return recent3.some(r => r.exacerbation)
})

const getCoughDesc = (level?: number) => {
  if (!level) return '--'
  if (level <= 3) return '轻度'
  if (level <= 6) return '中度'
  return '重度'
}

const getSputumColorType = (color: string) => {
  if (color === '白色/透明') return 'success'
  if (color === '黄色' || color === '绿色') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      recordDate: '2026-03-15',
      coughLevel: 4,
      sputumVolume: 30,
      sputumColor: '白色/透明',
      dyspneaGrade: 1,
      exacerbation: false,
      otherSymptoms: [],
      notes: '症状稳定'
    }
  ]
}

const addRecord = async () => {
  try {
    const coughLevel = form.value.coughLevel
    const sputumVolume = parseFloat(form.value.sputumVolume)
    const dyspneaGrade = form.value.dyspneaGrade
    
    // 判断是否急性加重
    const exacerbation = coughLevel > 7 || sputumVolume > 50 || 
                         form.value.sputumColor === '脓性' || dyspneaGrade >= 3

    const newRecord: SymptomRecord = {
      id: Date.now().toString(),
      recordDate: form.value.recordDate,
      coughLevel,
      sputumVolume,
      sputumColor: form.value.sputumColor,
      dyspneaGrade,
      exacerbation,
      otherSymptoms: form.value.otherSymptoms,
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

const viewDetail = (row: SymptomRecord) => {
  ElMessage.info(`查看记录: ${row.recordDate}`)
}

const deleteRecord = async (row: SymptomRecord) => {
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
    recordDate: '',
    coughLevel: 5,
    sputumVolume: '',
    sputumColor: '',
    dyspneaGrade: 0,
    otherSymptoms: [],
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.symptom-monitoring {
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

.symptom-overview {
  margin-bottom: 20px;
}

.overview-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.overview-card.cough { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.overview-card.sputum { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.overview-card.dyspnea { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.overview-card.status { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

.overview-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.overview-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.overview-desc {
  font-size: 12px;
  opacity: 0.8;
}

.symptom-diary {
  margin-top: 20px;
}

.symptom-diary h3 {
  margin-bottom: 15px;
  color: #409EFF;
}
</style>
