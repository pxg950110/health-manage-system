<template>
  <div class="cardiovascular-risk">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">心血管风险评估</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            重新评估
          </el-button>
        </div>
      </template>

      <!-- 风险评估概览 -->
      <el-row :gutter="20" class="risk-metrics">
        <el-col :span="8">
          <div class="metric-card ascvd" :class="riskClass">
            <div class="metric-label">ASCVD风险</div>
            <div class="metric-value">{{ riskAssessment.ascvdRisk }}%</div>
            <div class="metric-unit">10年风险</div>
            <div class="metric-level">{{ riskLevel }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card factors">
            <div class="metric-label">危险因素</div>
            <div class="metric-value">{{ riskFactorCount }}</div>
            <div class="metric-unit">个</div>
            <div class="metric-desc">{{ factorLevel }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card strategy">
            <div class="metric-label">干预策略</div>
            <div class="metric-value">{{ interventionStrategy }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ strategyDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 危险因素分析 -->
      <el-divider content-position="left">危险因素分析</el-divider>
      <el-row :gutter="20">
        <el-col :span="8" v-for="factor in riskFactors" :key="factor.name">
          <div class="factor-item" :class="{ active: factor.present }">
            <div class="factor-name">{{ factor.name }}</div>
            <div class="factor-status">
              <el-tag :type="factor.present ? 'danger' : 'success'">
                {{ factor.present ? '有' : '无' }}
              </el-tag>
            </div>
            <div class="factor-value">{{ factor.value || '--' }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 干预建议 -->
      <el-divider content-position="left">干预建议</el-divider>
      <el-timeline>
        <el-timeline-item
          v-for="item in interventions"
          :key="item.id"
          :type="item.type"
        >
          <div class="intervention-title">{{ item.title }}</div>
          <div class="intervention-content">{{ item.content }}</div>
        </el-timeline-item>
      </el-timeline>

      <!-- 随访计划 -->
      <el-divider content-position="left">随访计划</el-divider>
      <el-table :data="followupPlan" style="width: 100%">
        <el-table-column prop="date" label="随访日期" width="120" />
        <el-table-column prop="content" label="随访内容" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.completed ? 'success' : 'warning'">
              {{ row.completed ? '已完成' : '待执行' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <!-- 提示 -->
      <el-alert
        :title="riskAlert.title"
        :type="riskAlert.type"
        :description="riskAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />
    </el-card>

    <!-- 编辑评估对话框 -->
    <el-dialog v-model="showEditDialog" title="重新评估心血管风险" width="800px">
      <el-form :model="editForm" label-width="150px">
        <el-form-item label="年龄">
          <el-input-number v-model="editForm.age" :min="18" :max="100" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editForm.gender">
            <el-radio label="male">男</el-radio>
            <el-radio label="female">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="收缩压">
          <el-input v-model="editForm.sbp" placeholder="mmHg" />
        </el-form-item>
        <el-form-item label="是否吸烟">
          <el-radio-group v-model="editForm.smoking">
            <el-radio :label="true">是</el-radio>
            <el-radio :label="false">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否糖尿病">
          <el-radio-group v-model="editForm.diabetes">
            <el-radio :label="true">是</el-radio>
            <el-radio :label="false">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="总胆固醇">
          <el-input v-model="editForm.tc" placeholder="mmol/L" />
        </el-form-item>
        <el-form-item label="HDL-C">
          <el-input v-model="editForm.hdlC" placeholder="mmol/L" />
        </el-form-item>
        <el-form-item label="LDL-C">
          <el-input v-model="editForm.ldlC" placeholder="mmol/L" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAssessment">评估</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'

interface RiskFactor {
  name: string
  present: boolean
  value?: string
}

interface Intervention {
  id: string
  title: string
  content: string
  type: 'primary' | 'success' | 'warning' | 'danger'
}

const showEditDialog = ref(false)
const riskAssessment = ref({
  ascvdRisk: 8.5,
  age: 65,
  gender: 'male',
  sbp: 145,
  smoking: false,
  diabetes: true,
  tc: 5.8,
  hdlC: 1.2,
  ldlC: 3.5
})

const riskFactors = ref<RiskFactor[]>([
  { name: '高血压', present: true, value: '145/90 mmHg' },
  { name: '糖尿病', present: true, value: 'HbA1c 7.2%' },
  { name: '血脂异常', present: true, value: 'LDL-C 3.5' },
  { name: '吸烟', present: false },
  { name: '肥胖', present: false },
  { name: '早发心血管病家族史', present: false }
])

const interventions = ref<Intervention[]>([
  { id: '1', title: '生活方式干预', content: '低盐低脂饮食、规律运动、控制体重', type: 'primary' },
  { id: '2', title: '血压管理', content: '目标<130/80 mmHg，建议ACEI/ARB治疗', type: 'warning' },
  { id: '3', title: '血糖管理', content: '目标HbA1c<7.0%，继续当前降糖方案', type: 'warning' },
  { id: '4', title: '血脂管理', content: 'LDL-C目标<1.8 mmol/L，建议他汀治疗', type: 'danger' }
])

const followupPlan = ref([
  { date: '2026-04-15', content: '3个月后复查血脂、肝功能', completed: false },
  { date: '2026-06-15', content: '6个月后评估心血管风险', completed: false },
  { date: '2027-03-15', content: '1年后全面评估', completed: false }
])

const editForm = ref({
  age: 65,
  gender: 'male',
  sbp: '',
  smoking: false,
  diabetes: false,
  tc: '',
  hdlC: '',
  ldlC: ''
})

const riskFactorCount = computed(() => riskFactors.value.filter(f => f.present).length)

const factorLevel = computed(() => {
  const count = riskFactorCount.value
  if (count <= 1) return '低危'
  if (count <= 2) return '中危'
  if (count <= 3) return '高危'
  return '极高危'
})

const riskLevel = computed(() => {
  const risk = riskAssessment.value.ascvdRisk
  if (risk < 5) return '低危'
  if (risk < 10) return '中危'
  if (risk < 20) return '高危'
  return '极高危'
})

const riskClass = computed(() => {
  const risk = riskAssessment.value.ascvdRisk
  if (risk < 5) return 'level-low'
  if (risk < 10) return 'level-medium'
  if (risk < 20) return 'level-high'
  return 'level-very-high'
})

const interventionStrategy = computed(() => {
  const risk = riskAssessment.value.ascvdRisk
  if (risk < 5) return '生活方式干预'
  if (risk < 10) return '生活方式+药物治疗'
  if (risk < 20) return '强化药物治疗'
  return '多因素综合干预'
})

const strategyDesc = computed(() => {
  const risk = riskAssessment.value.ascvdRisk
  if (risk < 5) return '定期监测，生活方式改善'
  if (risk < 10) return '考虑他汀治疗'
  if (risk < 20) return '他汀+危险因素控制'
  return '他汀+联合用药+危险因素控制'
})

const riskAlert = computed(() => {
  const risk = riskAssessment.value.ascvdRisk
  if (risk < 5) {
    return { title: '低危人群', type: 'success', description: '10年ASCVD风险<5%，建议定期监测' }
  }
  if (risk < 10) {
    return { title: '中危人群', type: 'warning', description: '10年ASCVD风险5-9%，建议生活方式干预+考虑药物治疗' }
  }
  if (risk < 20) {
    return { title: '高危人群', type: 'error', description: '10年ASCVD风险10-19%，建议强化药物治疗' }
  }
  return { title: '极高危人群', type: 'error', description: '10年ASCVD风险≥20%，建议多因素综合干预' }
})

const saveAssessment = async () => {
  try {
    riskAssessment.value.age = editForm.value.age
    riskAssessment.value.gender = editForm.value.gender
    riskAssessment.value.sbp = parseInt(editForm.value.sbp) || riskAssessment.value.sbp
    riskAssessment.value.smoking = editForm.value.smoking
    riskAssessment.value.diabetes = editForm.value.diabetes
    riskAssessment.value.tc = parseFloat(editForm.value.tc) || riskAssessment.value.tc
    riskAssessment.value.hdlC = parseFloat(editForm.value.hdlC) || riskAssessment.value.hdlC
    riskAssessment.value.ldlC = parseFloat(editForm.value.ldlC) || riskAssessment.value.ldlC
    
    // 简化的风险计算（实际应使用专业公式）
    let risk = 3
    if (editForm.value.age > 60) risk += 2
    if (editForm.value.sbp && parseInt(editForm.value.sbp) > 140) risk += 1.5
    if (editForm.value.smoking) risk += 1.5
    if (editForm.value.diabetes) risk += 2
    
    riskAssessment.value.ascvdRisk = Math.min(risk, 30)
    
    ElMessage.success('评估成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('评估失败')
  }
}

onMounted(() => {
  editForm.value.age = riskAssessment.value.age
  editForm.value.gender = riskAssessment.value.gender
  editForm.value.sbp = riskAssessment.value.sbp.toString()
  editForm.value.smoking = riskAssessment.value.smoking
  editForm.value.diabetes = riskAssessment.value.diabetes
  editForm.value.tc = riskAssessment.value.tc.toString()
  editForm.value.hdlC = riskAssessment.value.hdlC.toString()
  editForm.value.ldlC = riskAssessment.value.ldlC.toString()
})
</script>

<style scoped>
.cardiovascular-risk {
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

.risk-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.ascvd { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.factors { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.strategy { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.metric-card.level-low { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }
.metric-card.level-medium { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.metric-card.level-high { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.level-very-high { background: linear-gradient(135deg, #ff0844 0%, #ffb199 100%); }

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

.metric-level,
.metric-desc {
  font-size: 12px;
  font-weight: bold;
}

.factor-item {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  text-align: center;
  margin-bottom: 15px;
}

.factor-item.active {
  background: #fef0f0;
  border: 1px solid #fbc4c4;
}

.factor-name {
  font-weight: bold;
  margin-bottom: 10px;
}

.factor-status {
  margin-bottom: 10px;
}

.factor-value {
  font-size: 12px;
  color: #999;
}

.intervention-title {
  font-weight: bold;
  margin-bottom: 5px;
}

.intervention-content {
  color: #666;
  font-size: 14px;
}
</style>
