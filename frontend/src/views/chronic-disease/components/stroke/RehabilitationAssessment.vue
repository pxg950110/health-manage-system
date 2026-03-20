<template>
  <div class="rehabilitation-assessment">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">康复评估</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加评估
          </el-button>
        </div>
      </template>

      <!-- 康复评估概览 -->
      <el-row :gutter="20" class="rehab-metrics">
        <el-col :span="8">
          <div class="metric-card rankin">
            <div class="metric-label">改良Rankin量表</div>
            <div class="metric-value">{{ latestRecord?.mRS || '--' }}</div>
            <div class="metric-unit">级</div>
            <div class="metric-desc">{{ mRSDesc }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card barthel">
            <div class="metric-label">Barthel指数</div>
            <div class="metric-value">{{ latestRecord?.barthelIndex || '--' }}</div>
            <div class="metric-unit">分</div>
            <div class="metric-desc">{{ barthelLevel }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card fugl">
            <div class="metric-label">Fugl-Meyer评分</div>
            <div class="metric-value">{{ latestRecord?.fuglMeyer || '--' }}</div>
            <div class="metric-unit">分</div>
            <div class="metric-desc">{{ fuglLevel }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 康复提示 -->
      <el-alert
        :title="rehabAlert.title"
        :type="rehabAlert.type"
        :description="rehabAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 评估记录表 -->
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="testDate" label="评估日期" width="120" />
        <el-table-column prop="mRS" label="mRS" width="80" />
        <el-table-column prop="barthelIndex" label="Barthel" width="80" />
        <el-table-column prop="fuglMeyer" label="Fugl-Meyer" width="100" />
        <el-table-column label="生活能力" width="100">
          <template #default="{ row }">
            <el-tag :type="getBarthelType(row.adlLevel)">
              {{ row.adlLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="therapist" label="治疗师" width="100" />
        <el-table-column prop="notes" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加评估对话框 -->
    <el-dialog v-model="showAddDialog" title="添加康复评估" width="800px">
      <el-form :model="form" label-width="150px">
        <el-form-item label="评估日期">
          <el-date-picker v-model="form.testDate" type="date" placeholder="选择日期" />
        </el-form-item>
        
        <el-divider content-position="left">改良Rankin量表(mRS)</el-divider>
        <el-form-item label="mRS评分">
          <el-radio-group v-model="form.mRS">
            <el-radio :label="0">0级-完全无症状</el-radio>
            <el-radio :label="1">1级-尽管有症状，但无明显功能障碍</el-radio>
            <el-radio :label="2">2级-轻度残疾</el-radio>
            <el-radio :label="3">3级-中度残疾</el-radio>
            <el-radio :label="4">4级-重度残疾</el-radio>
            <el-radio :label="5">5级-严重残疾</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-divider content-position="left">Barthel指数</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="进食">
              <el-input-number v-model="form.eating" :min="0" :max="10" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="洗澡">
              <el-input-number v-model="form.bathing" :min="0" :max="5" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="修饰">
              <el-input-number v-model="form.grooming" :min="0" :max="5" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="穿衣">
              <el-input-number v-model="form.dressing" :min="0" :max="10" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="大便控制">
              <el-input-number v-model="form.bowelControl" :min="0" :max="10" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="小便控制">
              <el-input-number v-model="form.bladderControl" :min="0" :max="10" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="如厕">
              <el-input-number v-model="form.toiletUse" :min="0" :max="10" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="床椅转移">
              <el-input-number v-model="form.transfer" :min="0" :max="15" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="平地行走">
              <el-input-number v-model="form.mobility" :min="0" :max="15" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上下楼梯">
              <el-input-number v-model="form.stairs" :min="0" :max="10" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Barthel总分">
          <div style="font-size: 24px; font-weight: bold; color: #409EFF;">{{ calculatedBarthel }}</div>
        </el-form-item>
        
        <el-divider content-position="left">Fugl-Meyer评估</el-divider>
        <el-form-item label="Fugl-Meyer评分">
          <el-input v-model="form.fuglMeyer" placeholder="0-226分" />
        </el-form-item>
        
        <el-form-item label="治疗师">
          <el-input v-model="form.therapist" placeholder="输入治疗师姓名" />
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

interface RehabRecord {
  id: string
  testDate: string
  mRS: number
  barthelIndex: number
  fuglMeyer: number
  adlLevel: string
  therapist: string
  notes?: string
  eating: number
  bathing: number
  grooming: number
  dressing: number
  bowelControl: number
  bladderControl: number
  toiletUse: number
  transfer: number
  mobility: number
  stairs: number
}

const records = ref<RehabRecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  testDate: '',
  therapist: '',
  notes: '',
  mRS: 0,
  fuglMeyer: '',
  eating: 10,
  bathing: 5,
  grooming: 5,
  dressing: 10,
  bowelControl: 10,
  bladderControl: 10,
  toiletUse: 10,
  transfer: 15,
  mobility: 15,
  stairs: 10
})

const latestRecord = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0]
})

const calculatedBarthel = computed(() => {
  return form.value.eating + form.value.bathing + form.value.grooming +
         form.value.dressing + form.value.bowelControl + form.value.bladderControl +
         form.value.toiletUse + form.value.transfer + form.value.mobility + form.value.stairs
})

const mRSDesc = computed(() => {
  if (!latestRecord.value) return '--'
  const score = latestRecord.value.mRS
  if (score === 0) return '完全无症状'
  if (score === 1) return '轻度症状，无明显功能障碍'
  if (score === 2) return '轻度残疾'
  if (score === 3) return '中度残疾，需部分帮助'
  if (score === 4) return '重度残疾，不能独立行走'
  return '严重残疾，卧床不起'
})

const barthelLevel = computed(() => {
  if (!latestRecord.value) return '--'
  const score = latestRecord.value.barthelIndex
  if (score >= 95) return '完全独立'
  if (score >= 60) return '轻度依赖'
  if (score >= 41) return '中度依赖'
  if (score >= 20) return '重度依赖'
  return '完全依赖'
})

const fuglLevel = computed(() => {
  if (!latestRecord.value) return '--'
  const score = latestRecord.value.fuglMeyer
  if (score >= 190) return '运动功能恢复良好'
  if (score >= 150) return '运动功能明显改善'
  if (score >= 100) return '运动功能中等改善'
  return '运动功能恢复较差'
})

const rehabAlert = computed(() => {
  if (!latestRecord.value) {
    return { title: '待评估', type: 'info', description: '请添加康复评估记录' }
  }
  
  const barthel = latestRecord.value.barthelIndex
  
  if (barthel >= 95) {
    return { title: '康复良好', type: 'success', description: '日常生活能力完全独立' }
  }
  if (barthel >= 60) {
    return { title: '康复进展良好', type: 'success', description: '轻度依赖，建议继续康复训练' }
  }
  if (barthel >= 41) {
    return { title: '需加强康复', type: 'warning', description: '中度依赖，建议增加康复频次' }
  }
  return { title: '强化康复', type: 'error', description: '重度依赖，建议多学科康复' }
})

const getBarthelType = (level: string) => {
  if (level === '完全独立') return 'success'
  if (level === '轻度依赖') return ''
  if (level === '中度依赖') return 'warning'
  return 'danger'
}

const loadRecords = async () => {
  records.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      mRS: 2,
      barthelIndex: 75,
      fuglMeyer: 156,
      adlLevel: '轻度依赖',
      therapist: '李治疗师',
      notes: '右侧肢体功能恢复良好',
      eating: 10,
      bathing: 5,
      grooming: 5,
      dressing: 8,
      bowelControl: 10,
      bladderControl: 10,
      toiletUse: 8,
      transfer: 10,
      mobility: 10,
      stairs: 5
    }
  ]
}

const addRecord = async () => {
  try {
    const barthelIndex = calculatedBarthel.value
    
    let adlLevel = '完全依赖'
    if (barthelIndex >= 95) adlLevel = '完全独立'
    else if (barthelIndex >= 60) adlLevel = '轻度依赖'
    else if (barthelIndex >= 41) adlLevel = '中度依赖'
    else if (barthelIndex >= 20) adlLevel = '重度依赖'

    const newRecord: RehabRecord = {
      id: Date.now().toString(),
      testDate: form.value.testDate,
      mRS: form.value.mRS,
      barthelIndex,
      fuglMeyer: parseInt(form.value.fuglMeyer),
      adlLevel,
      therapist: form.value.therapist,
      notes: form.value.notes,
      eating: form.value.eating,
      bathing: form.value.bathing,
      grooming: form.value.grooming,
      dressing: form.value.dressing,
      bowelControl: form.value.bowelControl,
      bladderControl: form.value.bladderControl,
      toiletUse: form.value.toiletUse,
      transfer: form.value.transfer,
      mobility: form.value.mobility,
      stairs: form.value.stairs
    }
    
    records.value.unshift(newRecord)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const viewDetail = (row: RehabRecord) => {
  ElMessage.info(`查看记录: ${row.testDate}`)
}

const deleteRecord = async (row: RehabRecord) => {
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
    therapist: '',
    notes: '',
    mRS: 0,
    fuglMeyer: '',
    eating: 10,
    bathing: 5,
    grooming: 5,
    dressing: 10,
    bowelControl: 10,
    bladderControl: 10,
    toiletUse: 10,
    transfer: 15,
    mobility: 15,
    stairs: 10
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.rehabilitation-assessment {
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

.rehab-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.rankin { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.barthel { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.fugl { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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
