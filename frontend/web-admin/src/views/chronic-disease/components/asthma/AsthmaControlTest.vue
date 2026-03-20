<template>
  <div class="asthma-control-test">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">哮喘控制测试(ACT)</span>
          <el-button type="primary" size="small" @click="showTestDialog = true">
            <el-icon><Edit /></el-icon>
            开始评估
          </el-button>
        </div>
      </template>

      <!-- ACT评分概览 -->
      <el-row :gutter="20" class="act-overview">
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">最新ACT评分</div>
            <div class="overview-value">{{ latestACT || '--' }}</div>
            <div class="overview-desc" :class="actClass">{{ actLevel }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">控制状态</div>
            <div class="overview-value">{{ controlStatus }}</div>
            <div class="overview-desc">过去4周</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">治疗调整</div>
            <div class="overview-value">{{ treatmentAdjustment }}</div>
            <div class="overview-desc">--</div>
          </div>
        </el-col>
      </el-row>

      <!-- 控制评估 -->
      <el-alert
        :title="controlAlert.title"
        :type="controlAlert.type"
        :description="controlAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 评估历史 -->
      <div class="assessment-history">
        <h3>评估历史</h3>
        <el-table :data="assessmentRecords" style="width: 100%">
          <el-table-column prop="testDate" label="评估日期" width="120" />
          <el-table-column prop="totalScore" label="ACT总分" width="100" />
          <el-table-column label="控制水平" width="120">
            <template #default="{ row }">
              <el-tag :type="getControlType(row.controlLevel)">
                {{ row.controlLevel }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="q1" label="活动受限" width="100" />
          <el-table-column prop="q2" label="日间症状" width="100" />
          <el-table-column prop="q3" label="夜间症状" width="100" />
          <el-table-column prop="q4" label="急救药物" width="100" />
          <el-table-column prop="q5" label="自我评价" width="100" />
          <el-table-column prop="recommendation" label="建议" />
        </el-table>
      </div>
    </el-card>

    <!-- ACT评估对话框 -->
    <el-dialog v-model="showTestDialog" title="哮喘控制测试(ACT)" width="700px">
      <el-form :model="testForm" label-width="240px">
        <el-divider content-position="left">过去4周的情况评估</el-divider>
        
        <el-form-item label="1. 活动受限">
          <el-radio-group v-model="testForm.q1">
            <el-radio :label="1">1分 - 所有时间</el-radio>
            <el-radio :label="2">2分 - 大多数时间</el-radio>
            <el-radio :label="3">3分 - 有些时间</el-radio>
            <el-radio :label="4">4分 - 很少时间</el-radio>
            <el-radio :label="5">5分 - 没有</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="2. 日间哮喘症状">
          <el-radio-group v-model="testForm.q2">
            <el-radio :label="1">1分 - 每天不止1次</el-radio>
            <el-radio :label="2">2分 - 每天1次</el-radio>
            <el-radio :label="3">3分 - 3-6天/周</el-radio>
            <el-radio :label="4">4分 - 1-2天/周</el-radio>
            <el-radio :label="5">5分 - 没有</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="3. 夜间憋醒">
          <el-radio-group v-model="testForm.q3">
            <el-radio :label="1">1分 - 每周4晚或更多</el-radio>
            <el-radio :label="2">2分 - 每周2-3晚</el-radio>
            <el-radio :label="3">3分 - 每周1次</el-radio>
            <el-radio :label="4">4分 - 1-2次</el-radio>
            <el-radio :label="5">5分 - 没有</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="4. 使用急救药物">
          <el-radio-group v-model="testForm.q4">
            <el-radio :label="1">1分 - 每天>3次</el-radio>
            <el-radio :label="2">2分 - 每天1-2次</el-radio>
            <el-radio :label="3">3分 - 2-3天/周</el-radio>
            <el-radio :label="4">4分 - 1次/周或更少</el-radio>
            <el-radio :label="5">5分 - 没有</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="5. 自我评价哮喘控制">
          <el-radio-group v-model="testForm.q5">
            <el-radio :label="1">1分 - 没有控制</el-radio>
            <el-radio :label="2">2分 - 控制很差</el-radio>
            <el-radio :label="3">3分 - 有所控制</el-radio>
            <el-radio :label="4">4分 - 控制很好</el-radio>
            <el-radio :label="5">5分 - 完全控制</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input v-model="testForm.notes" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showTestDialog = false">取消</el-button>
        <el-button type="primary" @click="submitTest">提交评估</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'

interface AssessmentRecord {
  id: string
  testDate: string
  totalScore: number
  controlLevel: string
  q1: number
  q2: number
  q3: number
  q4: number
  q5: number
  recommendation: string
}

const assessmentRecords = ref<AssessmentRecord[]>([])
const showTestDialog = ref(false)
const testForm = ref({
  q1: 0,
  q2: 0,
  q3: 0,
  q4: 0,
  q5: 0,
  notes: ''
})

const latestACT = computed(() => {
  if (assessmentRecords.value.length === 0) return null
  return assessmentRecords.value[0].totalScore
})

const actLevel = computed(() => {
  if (!latestACT.value) return '--'
  const score = latestACT.value
  if (score >= 25) return '完全控制'
  if (score >= 20) return '部分控制'
  return '未控制'
})

const actClass = computed(() => {
  if (actLevel.value === '完全控制') return 'status-controlled'
  if (actLevel.value === '部分控制') return 'status-partial'
  return 'status-uncontrolled'
})

const controlStatus = computed(() => {
  if (!latestACT.value) return '--'
  return actLevel.value
})

const treatmentAdjustment = computed(() => {
  if (!latestACT.value) return '--'
  const score = latestACT.value
  if (score >= 25) return '维持治疗'
  if (score >= 20) return '考虑升级'
  return '升级治疗'
})

const controlAlert = computed(() => {
  if (!latestACT.value) {
    return { title: '待评估', type: 'info', description: '请完成哮喘控制测试' }
  }
  const score = latestACT.value
  if (score >= 25) {
    return { title: '哮喘完全控制', type: 'success', description: '维持当前治疗方案，定期复查' }
  }
  if (score >= 20) {
    return { title: '哮喘部分控制', type: 'warning', description: '评估治疗依从性，考虑升级治疗' }
  }
  return { title: '哮喘未控制', type: 'error', description: '建议升级治疗，尽快就医评估' }
})

const getControlType = (level: string) => {
  if (level === '完全控制') return 'success'
  if (level === '部分控制') return 'warning'
  return 'danger'
}

const loadData = async () => {
  assessmentRecords.value = [
    {
      id: '1',
      testDate: '2026-03-15',
      totalScore: 22,
      controlLevel: '部分控制',
      q1: 4,
      q2: 4,
      q3: 5,
      q4: 4,
      q5: 5,
      recommendation: '评估治疗依从性，考虑增加控制药物剂量'
    }
  ]
}

const submitTest = async () => {
  try {
    const total = testForm.value.q1 + testForm.value.q2 + testForm.value.q3 + 
                  testForm.value.q4 + testForm.value.q5
    
    let controlLevel = '未控制'
    let recommendation = '建议升级治疗，尽快就医评估'
    if (total >= 25) {
      controlLevel = '完全控制'
      recommendation = '维持当前治疗方案，3个月后复查'
    } else if (total >= 20) {
      controlLevel = '部分控制'
      recommendation = '评估治疗依从性，考虑增加控制药物剂量'
    }

    const newRecord: AssessmentRecord = {
      id: Date.now().toString(),
      testDate: new Date().toISOString().split('T')[0],
      totalScore: total,
      controlLevel,
      q1: testForm.value.q1,
      q2: testForm.value.q2,
      q3: testForm.value.q3,
      q4: testForm.value.q4,
      q5: testForm.value.q5,
      recommendation
    }
    
    assessmentRecords.value.unshift(newRecord)
    ElMessage.success('评估完成')
    showTestDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

const resetForm = () => {
  testForm.value = {
    q1: 0,
    q2: 0,
    q3: 0,
    q4: 0,
    q5: 0,
    notes: ''
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.asthma-control-test {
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

.act-overview {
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
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.overview-desc {
  font-size: 12px;
  opacity: 0.8;
}

.status-controlled { color: #67C23A; font-weight: bold; }
.status-partial { color: #E6A23C; font-weight: bold; }
.status-uncontrolled { color: #F56C6C; font-weight: bold; }

.assessment-history {
  margin-top: 20px;
}

.assessment-history h3 {
  margin-bottom: 15px;
  color: #409EFF;
}
</style>
