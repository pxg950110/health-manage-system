<template>
  <div class="antiviral-treatment-plan">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">抗病毒治疗方案</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑方案
          </el-button>
        </div>
      </template>

      <!-- 当前治疗方案 -->
      <div class="current-treatment">
        <h3>当前治疗方案</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="治疗药物">{{ currentPlan?.drug || '--' }}</el-descriptions-item>
          <el-descriptions-item label="药物剂量">{{ currentPlan?.dosage || '--' }}</el-descriptions-item>
          <el-descriptions-item label="服药频率">{{ currentPlan?.frequency || '--' }}</el-descriptions-item>
          <el-descriptions-item label="开始日期">{{ currentPlan?.startDate || '--' }}</el-descriptions-item>
          <el-descriptions-item label="治疗阶段">{{ currentPlan?.phase || '--' }}</el-descriptions-item>
          <el-descriptions-item label="治疗目标">{{ currentPlan?.goal || '--' }}</el-descriptions-item>
          <el-descriptions-item label="是否联合用药">{{ currentPlan?.combination ? '是' : '否' }}</el-descriptions-item>
          <el-descriptions-item label="耐药监测">{{ currentPlan?.resistanceMonitoring || '--' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 治疗时间线 -->
      <div class="treatment-timeline">
        <h3>治疗时间线</h3>
        <el-timeline>
          <el-timeline-item
            v-for="event in treatmentHistory"
            :key="event.id"
            :timestamp="event.date"
            :type="event.type"
            placement="top"
          >
            <el-card>
              <h4>{{ event.title }}</h4>
              <p>{{ event.description }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>

      <!-- 治疗评估 -->
      <el-alert
        :title="treatmentEvaluation.title"
        :type="treatmentEvaluation.type"
        :description="treatmentEvaluation.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />
    </el-card>

    <!-- 编辑方案对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑抗病毒治疗方案" width="700px">
      <el-form :model="planForm" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="治疗药物">
              <el-select v-model="planForm.drug" placeholder="选择药物">
                <el-option label="恩替卡韦(ETV)" value="Entecavir" />
                <el-option label="替诺福韦酯(TDF)" value="TDF" />
                <el-option label="丙酚替诺福韦(TAF)" value="TAF" />
                <el-option label="聚乙二醇干扰素α" value="Peg-IFN-α" />
                <el-option label="替比夫定(LdT)" value="Telbivudine" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="药物剂量">
              <el-input v-model="planForm.dosage" placeholder="如: 0.5mg/日" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="服药频率">
              <el-select v-model="planForm.frequency" placeholder="选择频率">
                <el-option label="每日一次" value="QD" />
                <el-option label="每周一次" value="QW" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开始日期">
              <el-date-picker v-model="planForm.startDate" type="date" placeholder="选择日期" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="治疗阶段">
              <el-select v-model="planForm.phase" placeholder="选择阶段">
                <el-option label="诱导期" value="诱导期" />
                <el-option label="维持期" value="维持期" />
                <el-option label="巩固期" value="巩固期" />
                <el-option label="停药观察期" value="停药观察期" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="治疗目标">
              <el-select v-model="planForm.goal" placeholder="选择目标">
                <el-option label="HBV DNA检测不到" value="病毒学应答" />
                <el-option label="HBeAg血清学转换" value="血清学转换" />
                <el-option label="HBsAg清除" value="临床治愈" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="是否联合用药">
          <el-switch v-model="planForm.combination" />
        </el-form-item>
        <el-form-item label="耐药监测">
          <el-select v-model="planForm.resistanceMonitoring" placeholder="选择监测频率">
            <el-option label="每3个月" value="每3个月" />
            <el-option label="每6个月" value="每6个月" />
            <el-option label="每年" value="每年" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="planForm.notes" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="savePlan">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'

interface TreatmentPlan {
  id: string
  drug: string
  dosage: string
  frequency: string
  startDate: string
  phase: string
  goal: string
  combination: boolean
  resistanceMonitoring: string
  notes?: string
}

interface TreatmentEvent {
  id: string
  date: string
  title: string
  description: string
  type: 'primary' | 'success' | 'warning' | 'danger' | 'info'
}

const currentPlan = ref<TreatmentPlan | null>(null)
const treatmentHistory = ref<TreatmentEvent[]>([])
const showEditDialog = ref(false)
const planForm = ref({
  drug: '',
  dosage: '',
  frequency: '',
  startDate: '',
  phase: '',
  goal: '',
  combination: false,
  resistanceMonitoring: '',
  notes: ''
})

const treatmentEvaluation = computed(() => {
  if (!currentPlan.value) {
    return { title: '待评估', type: 'info', description: '请先设置治疗方案' }
  }
  
  // 简化评估逻辑
  return {
    title: '治疗有效',
    type: 'success',
    description: 'HBV DNA持续检测不到，建议继续维持治疗，定期监测'
  }
})

const loadData = async () => {
  // TODO: 从API加载数据
  currentPlan.value = {
    id: '1',
    drug: 'TDF',
    dosage: '300mg',
    frequency: 'QD',
    startDate: '2023-03-15',
    phase: '维持期',
    goal: '病毒学应答',
    combination: false,
    resistanceMonitoring: '每6个月',
    notes: '规律服药，依从性好'
  }

  treatmentHistory.value = [
    {
      id: '1',
      date: '2023-03-15',
      title: '开始抗病毒治疗',
      description: '起始药物：替诺福韦酯(TDF) 300mg QD',
      type: 'primary'
    },
    {
      id: '2',
      date: '2023-06-15',
      title: '首次评估',
      description: 'HBV DNA: <20 IU/mL，达到完全病毒学应答',
      type: 'success'
    },
    {
      id: '3',
      date: '2024-03-15',
      title: '1年评估',
      description: '持续病毒学应答，肝功能正常',
      type: 'success'
    }
  ]
}

const savePlan = async () => {
  try {
    // TODO: 调用API保存方案
    currentPlan.value = {
      id: Date.now().toString(),
      drug: planForm.value.drug,
      dosage: planForm.value.dosage,
      frequency: planForm.value.frequency,
      startDate: planForm.value.startDate,
      phase: planForm.value.phase,
      goal: planForm.value.goal,
      combination: planForm.value.combination,
      resistanceMonitoring: planForm.value.resistanceMonitoring,
      notes: planForm.value.notes
    }
    ElMessage.success('方案保存成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.antiviral-treatment-plan {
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

.current-treatment {
  margin-bottom: 30px;
}

.current-treatment h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.treatment-timeline {
  margin-top: 30px;
}

.treatment-timeline h3 {
  margin-bottom: 20px;
  color: #409EFF;
}

.treatment-timeline h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.treatment-timeline p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}
</style>
