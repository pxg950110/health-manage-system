<template>
  <div class="lipid-lowering-plan">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">降脂方案</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑方案
          </el-button>
        </div>
      </template>

      <!-- 降脂方案概览 -->
      <el-row :gutter="20" class="plan-metrics">
        <el-col :span="8">
          <div class="metric-card statin">
            <div class="metric-label">他汀类药物</div>
            <div class="metric-value">{{ lipidPlan.statin ? '已启用' : '未启用' }}</div>
            <div class="metric-desc">{{ lipidPlan.statinDrug || '--' }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card combination">
            <div class="metric-label">联合用药</div>
            <div class="metric-value">{{ lipidPlan.combinationTherapy ? '已启用' : '未启用' }}</div>
            <div class="metric-desc">{{ lipidPlan.combinationDrug || '--' }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card target">
            <div class="metric-label">LDL-C达标</div>
            <div class="metric-value">{{ ldlAchieved ? '达标' : '未达标' }}</div>
            <div class="metric-desc">目标: {{ lipidPlan.ldlTarget }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 药物治疗方案 -->
      <el-divider content-position="left">药物治疗方案</el-divider>
      <el-table :data="medicationPlan" style="width: 100%">
        <el-table-column prop="drug" label="药物" width="180" />
        <el-table-column prop="dosage" label="剂量" width="120" />
        <el-table-column prop="frequency" label="用法" width="120" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column label="依从性" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.compliance" :status="row.compliance >= 80 ? 'success' : 'warning'" />
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" />
      </el-table>

      <!-- 剂量调整记录 -->
      <el-divider content-position="left">剂量调整记录</el-divider>
      <el-timeline>
        <el-timeline-item
          v-for="adjustment in doseAdjustments"
          :key="adjustment.id"
          :timestamp="adjustment.date"
          :type="adjustment.type"
        >
          <div>{{ adjustment.content }}</div>
          <div style="color: #999; font-size: 12px;">{{ adjustment.reason }}</div>
        </el-timeline-item>
      </el-timeline>

      <!-- 不良反应监测 -->
      <el-divider content-position="left">不良反应监测</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover" class="monitor-card">
            <template #header>
              <span>肝功能监测</span>
              <el-tag :type="liverFunctionStatus" size="small" style="float: right">
                {{ liverFunctionText }}
              </el-tag>
            </template>
            <div class="monitor-content">
              <p>ALT: {{ lipidPlan.alt || '--' }} U/L</p>
              <p>AST: {{ lipidPlan.ast || '--' }} U/L</p>
              <p class="monitor-tip">建议：开始他汀治疗后4-8周复查肝功能</p>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover" class="monitor-card">
            <template #header>
              <span>肌酸激酶监测</span>
              <el-tag :type="ckStatus" size="small" style="float: right">
                {{ ckText }}
              </el-tag>
            </template>
            <div class="monitor-content">
              <p>CK: {{ lipidPlan.ck || '--' }} U/L</p>
              <p class="monitor-tip">建议：如出现肌肉疼痛、无力，立即检测CK</p>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 提示 -->
      <el-alert
        :title="planAlert.title"
        :type="planAlert.type"
        :description="planAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />
    </el-card>

    <!-- 编辑方案对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑降脂方案" width="700px">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="他汀治疗">
          <el-switch v-model="editForm.statin" />
        </el-form-item>
        <el-form-item v-if="editForm.statin" label="他汀药物">
          <el-select v-model="editForm.statinDrug" placeholder="选择药物">
            <el-option label="阿托伐他汀 20mg" value="阿托伐他汀 20mg" />
            <el-option label="阿托伐他汀 40mg" value="阿托伐他汀 40mg" />
            <el-option label="瑞舒伐他汀 10mg" value="瑞舒伐他汀 10mg" />
            <el-option label="瑞舒伐他汀 20mg" value="瑞舒伐他汀 20mg" />
          </el-select>
        </el-form-item>
        <el-form-item label="联合用药">
          <el-switch v-model="editForm.combinationTherapy" />
        </el-form-item>
        <el-form-item v-if="editForm.combinationTherapy" label="联合药物">
          <el-select v-model="editForm.combinationDrug" placeholder="选择药物">
            <el-option label="依折麦布 10mg" value="依折麦布 10mg" />
            <el-option label="非诺贝特 200mg" value="非诺贝特 200mg" />
            <el-option label="PCSK9抑制剂" value="PCSK9抑制剂" />
          </el-select>
        </el-form-item>
        <el-form-item label="LDL-C目标">
          <el-input v-model="editForm.ldlTarget" placeholder="如：<1.8" />
        </el-form-item>
        <el-form-item label="当前LDL-C">
          <el-input v-model="editForm.currentLDL" placeholder="mmol/L" />
        </el-form-item>
        <el-divider content-position="left">监测指标</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ALT">
              <el-input v-model="editForm.alt" placeholder="U/L" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="AST">
              <el-input v-model="editForm.ast" placeholder="U/L" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="CK">
          <el-input v-model="editForm.ck" placeholder="U/L" />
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

interface MedicationPlan {
  drug: string
  dosage: string
  frequency: string
  startDate: string
  compliance: number
  notes: string
}

interface DoseAdjustment {
  id: string
  date: string
  content: string
  reason: string
  type: 'primary' | 'success' | 'warning' | 'danger'
}

interface LipidPlan {
  statin: boolean
  statinDrug: string
  combinationTherapy: boolean
  combinationDrug: string
  ldlTarget: string
  currentLDL: number
  alt: number
  ast: number
  ck: number
}

const showEditDialog = ref(false)
const lipidPlan = ref<LipidPlan>({
  statin: true,
  statinDrug: '阿托伐他汀 20mg',
  combinationTherapy: false,
  combinationDrug: '',
  ldlTarget: '<1.8',
  currentLDL: 2.1,
  alt: 35,
  ast: 32,
  ck: 120
})

const medicationPlan = ref<MedicationPlan[]>([
  {
    drug: '阿托伐他汀',
    dosage: '20mg',
    frequency: '每晚一次',
    startDate: '2026-03-01',
    compliance: 95,
    notes: '晚餐后服用'
  }
])

const doseAdjustments = ref<DoseAdjustment[]>([
  {
    id: '1',
    date: '2026-03-01',
    content: '开始阿托伐他汀 20mg qn',
    reason: 'LDL-C 3.5 mmol/L，中危患者',
    type: 'primary'
  }
])

const editForm = ref({
  statin: true,
  statinDrug: '',
  combinationTherapy: false,
  combinationDrug: '',
  ldlTarget: '',
  currentLDL: '',
  alt: '',
  ast: '',
  ck: ''
})

const ldlAchieved = computed(() => {
  const current = lipidPlan.value.currentLDL
  const target = parseFloat(lipidPlan.value.ldlTarget.replace('<', ''))
  return current < target
})

const liverFunctionStatus = computed(() => {
  const alt = lipidPlan.value.alt
  if (alt < 40) return 'success'
  if (alt < 80) return 'warning'
  return 'danger'
})

const liverFunctionText = computed(() => {
  const alt = lipidPlan.value.alt
  if (alt < 40) return '正常'
  if (alt < 80) return '轻度升高'
  return '异常'
})

const ckStatus = computed(() => {
  const ck = lipidPlan.value.ck
  if (ck < 200) return 'success'
  if (ck < 1000) return 'warning'
  return 'danger'
})

const ckText = computed(() => {
  const ck = lipidPlan.value.ck
  if (ck < 200) return '正常'
  if (ck < 1000) return '轻度升高'
  return '异常升高'
})

const planAlert = computed(() => {
  if (ldlAchieved.value) {
    return { title: 'LDL-C已达标', type: 'success', description: `当前LDL-C ${lipidPlan.value.currentLDL} mmol/L，继续维持治疗` }
  }
  if (lipidPlan.value.combinationTherapy) {
    return { title: '强化降脂中', type: 'warning', description: `LDL-C ${lipidPlan.value.currentLDL} mmol/L，已联合用药` }
  }
  return { title: 'LDL-C未达标', type: 'warning', description: `建议增加他汀剂量或联合用药` }
})

const savePlan = async () => {
  try {
    lipidPlan.value.statin = editForm.value.statin
    lipidPlan.value.statinDrug = editForm.value.statinDrug
    lipidPlan.value.combinationTherapy = editForm.value.combinationTherapy
    lipidPlan.value.combinationDrug = editForm.value.combinationDrug
    lipidPlan.value.ldlTarget = editForm.value.ldlTarget
    lipidPlan.value.currentLDL = parseFloat(editForm.value.currentLDL) || lipidPlan.value.currentLDL
    lipidPlan.value.alt = parseFloat(editForm.value.alt) || lipidPlan.value.alt
    lipidPlan.value.ast = parseFloat(editForm.value.ast) || lipidPlan.value.ast
    lipidPlan.value.ck = parseFloat(editForm.value.ck) || lipidPlan.value.ck
    
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  editForm.value.statin = lipidPlan.value.statin
  editForm.value.statinDrug = lipidPlan.value.statinDrug
  editForm.value.combinationTherapy = lipidPlan.value.combinationTherapy
  editForm.value.combinationDrug = lipidPlan.value.combinationDrug
  editForm.value.ldlTarget = lipidPlan.value.ldlTarget
  editForm.value.currentLDL = lipidPlan.value.currentLDL.toString()
  editForm.value.alt = lipidPlan.value.alt.toString()
  editForm.value.ast = lipidPlan.value.ast.toString()
  editForm.value.ck = lipidPlan.value.ck.toString()
})
</script>

<style scoped>
.lipid-lowering-plan {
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

.plan-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.statin { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.combination { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.target { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.metric-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.metric-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.metric-desc {
  font-size: 11px;
  opacity: 0.9;
}

.monitor-card {
  margin-bottom: 20px;
}

.monitor-content {
  padding: 10px 0;
  line-height: 1.8;
}

.monitor-tip {
  color: #999;
  font-size: 12px;
  margin-top: 10px;
}
</style>
