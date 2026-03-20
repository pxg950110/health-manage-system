<template>
  <div class="fracture-risk-assessment">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">骨折风险评估(FRAX)</span>
          <el-button type="primary" size="small" @click="showAssessDialog = true">
            <el-icon><DataAnalysis /></el-icon>
            重新评估
          </el-button>
        </div>
      </template>

      <!-- 风险评分概览 -->
      <el-row :gutter="20" class="risk-overview">
        <el-col :span="12">
          <div class="risk-card major">
            <div class="risk-label">主要骨质疏松性骨折风险</div>
            <div class="risk-value">{{ fraxScore.majorFracture }}%</div>
            <div class="risk-bar">
              <el-progress :percentage="fraxScore.majorFracture" :color="getRiskColor(fraxScore.majorFracture)" :show-text="false" />
            </div>
            <div class="risk-level" :class="getRiskLevelClass(fraxScore.majorFracture)">
              {{ getRiskLevel(fraxScore.majorFracture) }}
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="risk-card hip">
            <div class="risk-label">髋部骨折风险</div>
            <div class="risk-value">{{ fraxScore.hipFracture }}%</div>
            <div class="risk-bar">
              <el-progress :percentage="fraxScore.hipFracture * 2" :color="getRiskColor(fraxScore.hipFracture * 2)" :show-text="false" />
            </div>
            <div class="risk-level" :class="getRiskLevelClass(fraxScore.hipFracture * 2)">
              {{ getRiskLevel(fraxScore.hipFracture * 2) }}
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 风险因素列表 -->
      <div class="risk-factors">
        <h3>风险因素</h3>
        <el-row :gutter="15">
          <el-col :span="6" v-for="factor in riskFactors" :key="factor.name">
            <div class="factor-item" :class="{ active: factor.present }">
              <el-icon :size="24"><component :is="factor.icon" /></el-icon>
              <div class="factor-name">{{ factor.name }}</div>
              <el-tag size="small" :type="factor.present ? 'danger' : 'success'">
                {{ factor.present ? '有' : '无' }}
              </el-tag>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 治疗建议 -->
      <el-alert
        :title="treatmentRecommendation.title"
        :type="treatmentRecommendation.type"
        :description="treatmentRecommendation.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 评估历史 -->
      <el-table :data="assessmentHistory" style="width: 100%">
        <el-table-column prop="assessDate" label="评估日期" width="120" />
        <el-table-column prop="majorFracture" label="主要骨折风险(%)" width="140" />
        <el-table-column prop="hipFracture" label="髋部骨折风险(%)" width="140" />
        <el-table-column label="风险等级" width="120">
          <template #default="{ row }">
            <el-tag :type="getRiskTagType(row.riskLevel)">
              {{ row.riskLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="recommendation" label="建议" />
      </el-table>
    </el-card>

    <!-- 评估对话框 -->
    <el-dialog v-model="showAssessDialog" title="FRAX骨折风险评估" width="800px">
      <el-form :model="assessForm" label-width="140px">
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="年龄">
              <el-input-number v-model="assessForm.age" :min="40" :max="90" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="assessForm.gender">
                <el-radio label="male">男</el-radio>
                <el-radio label="female">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身高(cm)">
              <el-input-number v-model="assessForm.height" :min="100" :max="220" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)">
              <el-input-number v-model="assessForm.weight" :min="30" :max="150" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">临床风险因素</el-divider>
        <el-form-item label="既往骨折">
          <el-switch v-model="assessForm.previousFracture" />
        </el-form-item>
        <el-form-item label="父母髋部骨折">
          <el-switch v-model="assessForm.parentHipFracture" />
        </el-form-item>
        <el-form-item label="吸烟">
          <el-switch v-model="assessForm.smoking" />
        </el-form-item>
        <el-form-item label="糖皮质激素使用">
          <el-switch v-model="assessForm.glucocorticoids" />
        </el-form-item>
        <el-form-item label="类风湿关节炎">
          <el-switch v-model="assessForm.rheumatoidArthritis" />
        </el-form-item>
        <el-form-item label="继发性骨质疏松">
          <el-switch v-model="assessForm.secondaryOsteoporosis" />
        </el-form-item>
        <el-form-item label="每日饮酒>3杯">
          <el-switch v-model="assessForm.alcohol" />
        </el-form-item>

        <el-divider content-position="left">骨密度（可选）</el-divider>
        <el-form-item label="股骨颈T值">
          <el-input v-model="assessForm.femoralNeckTScore" placeholder="如: -2.5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAssessDialog = false">取消</el-button>
        <el-button type="primary" @click="calculateRisk">计算风险</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Calculator, Warning, User, Cigarette, FirstAidKit } from '@element-plus/icons-vue'

interface RiskFactor {
  name: string
  icon: any
  present: boolean
}

const fraxScore = ref({
  majorFracture: 15,
  hipFracture: 5
})

const showAssessDialog = ref(false)
const assessForm = ref({
  age: 65,
  gender: 'female',
  height: 160,
  weight: 60,
  previousFracture: true,
  parentHipFracture: false,
  smoking: false,
  glucocorticoids: true,
  rheumatoidArthritis: false,
  secondaryOsteoporosis: false,
  alcohol: false,
  femoralNeckTScore: ''
})

const riskFactors = ref<RiskFactor[]>([
  { name: '既往骨折', icon: Warning, present: true },
  { name: '糖皮质激素', icon: FirstAidKit, present: true },
  { name: '吸烟', icon: Goods, present: false },
  { name: '家族史', icon: User, present: false }
])

const assessmentHistory = ref([
  {
    assessDate: '2026-03-15',
    majorFracture: 15,
    hipFracture: 5,
    riskLevel: '中风险',
    recommendation: '建议骨密度检查，考虑药物治疗'
  }
])

const treatmentRecommendation = computed(() => {
  const major = fraxScore.value.majorFracture
  const hip = fraxScore.value.hipFracture
  
  if (major >= 20 || hip >= 3) {
    return {
      title: '建议抗骨质疏松治疗',
      type: 'error',
      description: '骨折风险较高，建议进行药物治疗并加强防跌倒措施'
    }
  }
  if (major >= 10 || hip >= 1) {
    return {
      title: '建议进一步评估',
      type: 'warning',
      description: '存在中度骨折风险，建议骨密度检查，考虑药物治疗'
    }
  }
  return {
    title: '风险较低',
    type: 'success',
    description: '继续保持健康生活方式，定期复查'
  }
})

const getRiskColor = (score: number) => {
  if (score < 10) return '#67C23A'
  if (score < 20) return '#E6A23C'
  return '#F56C6C'
}

const getRiskLevel = (score: number) => {
  if (score < 10) return '低风险'
  if (score < 20) return '中风险'
  return '高风险'
}

const getRiskLevelClass = (score: number) => {
  if (score < 10) return 'level-low'
  if (score < 20) return 'level-moderate'
  return 'level-high'
}

const getRiskTagType = (level: string) => {
  if (level === '低风险') return 'success'
  if (level === '中风险') return 'warning'
  return 'danger'
}

const calculateRisk = async () => {
  try {
    // 简化的FRAX计算（实际应调用FRAX API）
    let majorRisk = 10
    let hipRisk = 2
    
    if (assessForm.value.previousFracture) { majorRisk += 5; hipRisk += 1 }
    if (assessForm.value.glucocorticoids) { majorRisk += 3; hipRisk += 1 }
    if (assessForm.value.smoking) { majorRisk += 2 }
    if (assessForm.value.parentHipFracture) { hipRisk += 2 }
    
    fraxScore.value = {
      majorFracture: Math.min(majorRisk, 50),
      hipFracture: Math.min(hipRisk, 25)
    }
    
    const riskLevel = getRiskLevel(majorRisk)
    assessmentHistory.value.unshift({
      assessDate: new Date().toISOString().split('T')[0],
      majorFracture: majorRisk,
      hipFracture: hipRisk,
      riskLevel,
      recommendation: riskLevel === '高风险' ? '建议抗骨质疏松治疗' : '建议定期监测'
    })
    
    ElMessage.success('风险评估完成')
    showAssessDialog.value = false
  } catch (error) {
    ElMessage.error('计算失败')
  }
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped>
.fracture-risk-assessment {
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

.risk-overview {
  margin-bottom: 20px;
}

.risk-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 25px;
  border-radius: 8px;
  text-align: center;
}

.risk-card.hip {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.risk-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.risk-value {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 15px;
}

.risk-bar {
  margin-bottom: 10px;
}

.risk-level {
  font-size: 16px;
  font-weight: bold;
}

.level-low { color: #67C23A; }
.level-moderate { color: #E6A23C; }
.level-high { color: #F56C6C; }

.risk-factors {
  margin: 20px 0;
}

.risk-factors h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.factor-item {
  text-align: center;
  padding: 15px;
  border-radius: 8px;
  background: #f5f7fa;
  border: 2px solid transparent;
  transition: all 0.3s;
}

.factor-item.active {
  border-color: #F56C6C;
  background: #fef0f0;
}

.factor-name {
  margin: 10px 0;
  font-size: 14px;
}
</style>
