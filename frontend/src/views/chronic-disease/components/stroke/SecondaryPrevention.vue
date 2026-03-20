<template>
  <div class="secondary-prevention">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">二级预防方案</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑方案
          </el-button>
        </div>
      </template>

      <!-- 预防方案概览 -->
      <el-row :gutter="20" class="prevention-metrics">
        <el-col :span="6">
          <div class="metric-card antiplatelet">
            <div class="metric-label">抗血小板</div>
            <div class="metric-value">{{ preventionPlan.antiplatelet ? '已启用' : '未启用' }}</div>
            <div class="metric-desc">{{ preventionPlan.antiplateletDrug || '--' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card anticoagulant">
            <div class="metric-label">抗凝治疗</div>
            <div class="metric-value">{{ preventionPlan.anticoagulant ? '已启用' : '未启用' }}</div>
            <div class="metric-desc">{{ preventionPlan.anticoagulantDrug || '--' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card statin">
            <div class="metric-label">他汀治疗</div>
            <div class="metric-value">{{ preventionPlan.statin ? '已启用' : '未启用' }}</div>
            <div class="metric-desc">{{ preventionPlan.statinDrug || '--' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card compliance">
            <div class="metric-label">依从性</div>
            <div class="metric-value">{{ preventionPlan.compliance }}%</div>
            <div class="metric-desc">{{ complianceLevel }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 危险因素控制 -->
      <el-divider content-position="left">危险因素控制</el-divider>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card shadow="hover" class="factor-card">
            <template #header>
              <span>血压控制</span>
              <el-tag :type="bpControlStatus" size="small" style="float: right">
                {{ bpControlText }}
              </el-tag>
            </template>
            <div class="factor-content">
              <div class="factor-value">{{ preventionPlan.bpTarget || '--' }}</div>
              <div class="factor-unit">目标 mmHg</div>
              <div class="factor-current">当前: {{ preventionPlan.currentBP || '--' }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="factor-card">
            <template #header>
              <span>血糖控制</span>
              <el-tag :type="glucoseControlStatus" size="small" style="float: right">
                {{ glucoseControlText }}
              </el-tag>
            </template>
            <div class="factor-content">
              <div class="factor-value">{{ preventionPlan.glucoseTarget || '--' }}</div>
              <div class="factor-unit">目标 mmol/L</div>
              <div class="factor-current">当前: {{ preventionPlan.currentGlucose || '--' }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="factor-card">
            <template #header>
              <span>LDL-C控制</span>
              <el-tag :type="ldlControlStatus" size="small" style="float: right">
                {{ ldlControlText }}
              </el-tag>
            </template>
            <div class="factor-content">
              <div class="factor-value">{{ preventionPlan.ldlTarget || '--' }}</div>
              <div class="factor-unit">目标 mmol/L</div>
              <div class="factor-current">当前: {{ preventionPlan.currentLDL || '--' }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 生活方式干预 -->
      <el-divider content-position="left">生活方式干预</el-divider>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="lifestyle-item" :class="{ active: preventionPlan.smokingCessation }">
            <el-icon><NoSmoking /></el-icon>
            <div>戒烟</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="lifestyle-item" :class="{ active: preventionPlan.alcoholLimit }">
            <el-icon><Coffee /></el-icon>
            <div>限酒</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="lifestyle-item" :class="{ active: preventionPlan.exercise }">
            <el-icon><Bicycle /></el-icon>
            <div>规律运动</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="lifestyle-item" :class="{ active: preventionPlan.diet }">
            <el-icon><Food /></el-icon>
            <div>健康饮食</div>
          </div>
        </el-col>
      </el-row>

      <!-- 随访计划 -->
      <el-divider content-position="left">随访计划</el-divider>
      <el-timeline>
        <el-timeline-item
          v-for="followup in followupPlan"
          :key="followup.id"
          :timestamp="followup.date"
          :type="followup.completed ? 'success' : 'primary'"
        >
          {{ followup.content }}
          <el-tag v-if="followup.completed" type="success" size="small" style="margin-left: 10px">已完成</el-tag>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 编辑方案对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑二级预防方案" width="800px">
      <el-form :model="editForm" label-width="120px">
        <el-divider content-position="left">药物治疗</el-divider>
        <el-form-item label="抗血小板治疗">
          <el-switch v-model="editForm.antiplatelet" />
        </el-form-item>
        <el-form-item v-if="editForm.antiplatelet" label="抗血小板药物">
          <el-select v-model="editForm.antiplateletDrug" placeholder="选择药物">
            <el-option label="阿司匹林 100mg" value="阿司匹林 100mg" />
            <el-option label="氯吡格雷 75mg" value="氯吡格雷 75mg" />
            <el-option label="阿司匹林+氯吡格雷" value="阿司匹林+氯吡格雷" />
          </el-select>
        </el-form-item>
        <el-form-item label="抗凝治疗">
          <el-switch v-model="editForm.anticoagulant" />
        </el-form-item>
        <el-form-item v-if="editForm.anticoagulant" label="抗凝药物">
          <el-select v-model="editForm.anticoagulantDrug" placeholder="选择药物">
            <el-option label="华法林" value="华法林" />
            <el-option label="利伐沙班" value="利伐沙班" />
            <el-option label="达比加群" value="达比加群" />
          </el-select>
        </el-form-item>
        <el-form-item label="他汀治疗">
          <el-switch v-model="editForm.statin" />
        </el-form-item>
        <el-form-item v-if="editForm.statin" label="他汀药物">
          <el-select v-model="editForm.statinDrug" placeholder="选择药物">
            <el-option label="阿托伐他汀 20mg" value="阿托伐他汀 20mg" />
            <el-option label="瑞舒伐他汀 10mg" value="瑞舒伐他汀 10mg" />
            <el-option label="辛伐他汀 20mg" value="辛伐他汀 20mg" />
          </el-select>
        </el-form-item>
        
        <el-divider content-position="left">危险因素目标</el-divider>
        <el-form-item label="血压目标">
          <el-input v-model="editForm.bpTarget" placeholder="如：130/80" />
        </el-form-item>
        <el-form-item label="血糖目标">
          <el-input v-model="editForm.glucoseTarget" placeholder="如：7.0" />
        </el-form-item>
        <el-form-item label="LDL-C目标">
          <el-input v-model="editForm.ldlTarget" placeholder="如：<1.8" />
        </el-form-item>
        
        <el-divider content-position="left">生活方式</el-divider>
        <el-form-item label="生活方式干预">
          <el-checkbox-group v-model="editForm.lifestyle">
            <el-checkbox label="smoking">戒烟</el-checkbox>
            <el-checkbox label="alcohol">限酒</el-checkbox>
            <el-checkbox label="exercise">规律运动</el-checkbox>
            <el-checkbox label="diet">健康饮食</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="依从性评估">
          <el-slider v-model="editForm.compliance" :marks="{ 0: '差', 50: '中', 100: '优' }" />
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
import { Edit, NoSmoking, Coffee, Bicycle, Food } from '@element-plus/icons-vue'

interface PreventionPlan {
  antiplatelet: boolean
  antiplateletDrug: string
  anticoagulant: boolean
  anticoagulantDrug: string
  statin: boolean
  statinDrug: string
  compliance: number
  bpTarget: string
  currentBP: string
  glucoseTarget: string
  currentGlucose: string
  ldlTarget: string
  currentLDL: string
  smokingCessation: boolean
  alcoholLimit: boolean
  exercise: boolean
  diet: boolean
}

interface FollowupPlan {
  id: string
  date: string
  content: string
  completed: boolean
}

const showEditDialog = ref(false)
const preventionPlan = ref<PreventionPlan>({
  antiplatelet: true,
  antiplateletDrug: '阿司匹林 100mg',
  anticoagulant: false,
  anticoagulantDrug: '',
  statin: true,
  statinDrug: '阿托伐他汀 20mg',
  compliance: 85,
  bpTarget: '130/80',
  currentBP: '128/78',
  glucoseTarget: '7.0',
  currentGlucose: '6.8',
  ldlTarget: '<1.8',
  currentLDL: '1.6',
  smokingCessation: true,
  alcoholLimit: true,
  exercise: true,
  diet: true
})

const followupPlan = ref<FollowupPlan[]>([
  { id: '1', date: '2026-03-15', content: '出院后1个月复查', completed: true },
  { id: '2', date: '2026-04-15', content: '出院后3个月复查，评估药物疗效', completed: false },
  { id: '3', date: '2026-07-15', content: '出院后6个月复查，调整治疗方案', completed: false }
])

const editForm = ref({
  antiplatelet: true,
  antiplateletDrug: '',
  anticoagulant: false,
  anticoagulantDrug: '',
  statin: true,
  statinDrug: '',
  bpTarget: '',
  glucoseTarget: '',
  ldlTarget: '',
  lifestyle: [] as string[],
  compliance: 85
})

const complianceLevel = computed(() => {
  const c = preventionPlan.value.compliance
  if (c >= 90) return '优'
  if (c >= 70) return '良'
  if (c >= 50) return '中'
  return '差'
})

const bpControlStatus = computed(() => {
  return preventionPlan.value.currentBP ? 'success' : 'info'
})

const bpControlText = computed(() => {
  return preventionPlan.value.currentBP ? '达标' : '待评估'
})

const glucoseControlStatus = computed(() => {
  return preventionPlan.value.currentGlucose ? 'success' : 'info'
})

const glucoseControlText = computed(() => {
  return preventionPlan.value.currentGlucose ? '达标' : '待评估'
})

const ldlControlStatus = computed(() => {
  return preventionPlan.value.currentLDL ? 'success' : 'info'
})

const ldlControlText = computed(() => {
  return preventionPlan.value.currentLDL ? '达标' : '待评估'
})

const savePlan = async () => {
  try {
    preventionPlan.value.antiplatelet = editForm.value.antiplatelet
    preventionPlan.value.antiplateletDrug = editForm.value.antiplateletDrug
    preventionPlan.value.anticoagulant = editForm.value.anticoagulant
    preventionPlan.value.anticoagulantDrug = editForm.value.anticoagulantDrug
    preventionPlan.value.statin = editForm.value.statin
    preventionPlan.value.statinDrug = editForm.value.statinDrug
    preventionPlan.value.bpTarget = editForm.value.bpTarget
    preventionPlan.value.glucoseTarget = editForm.value.glucoseTarget
    preventionPlan.value.ldlTarget = editForm.value.ldlTarget
    preventionPlan.value.compliance = editForm.value.compliance
    preventionPlan.value.smokingCessation = editForm.value.lifestyle.includes('smoking')
    preventionPlan.value.alcoholLimit = editForm.value.lifestyle.includes('alcohol')
    preventionPlan.value.exercise = editForm.value.lifestyle.includes('exercise')
    preventionPlan.value.diet = editForm.value.lifestyle.includes('diet')
    
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  // 初始化编辑表单
  editForm.value.antiplatelet = preventionPlan.value.antiplatelet
  editForm.value.antiplateletDrug = preventionPlan.value.antiplateletDrug
  editForm.value.anticoagulant = preventionPlan.value.anticoagulant
  editForm.value.anticoagulantDrug = preventionPlan.value.anticoagulantDrug
  editForm.value.statin = preventionPlan.value.statin
  editForm.value.statinDrug = preventionPlan.value.statinDrug
  editForm.value.bpTarget = preventionPlan.value.bpTarget
  editForm.value.glucoseTarget = preventionPlan.value.glucoseTarget
  editForm.value.ldlTarget = preventionPlan.value.ldlTarget
  editForm.value.compliance = preventionPlan.value.compliance
  
  const lifestyle: string[] = []
  if (preventionPlan.value.smokingCessation) lifestyle.push('smoking')
  if (preventionPlan.value.alcoholLimit) lifestyle.push('alcohol')
  if (preventionPlan.value.exercise) lifestyle.push('exercise')
  if (preventionPlan.value.diet) lifestyle.push('diet')
  editForm.value.lifestyle = lifestyle
})
</script>

<style scoped>
.secondary-prevention {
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

.prevention-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.antiplatelet { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.anticoagulant { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.statin { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.metric-card.compliance { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

.metric-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.metric-value {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 5px;
}

.metric-desc {
  font-size: 11px;
  opacity: 0.9;
}

.factor-card {
  margin-bottom: 20px;
}

.factor-content {
  text-align: center;
  padding: 10px 0;
}

.factor-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.factor-unit {
  font-size: 12px;
  color: #999;
  margin-bottom: 10px;
}

.factor-current {
  font-size: 14px;
  color: #666;
}

.lifestyle-item {
  padding: 20px;
  text-align: center;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.3s;
  cursor: pointer;
}

.lifestyle-item:hover {
  border-color: #409EFF;
}

.lifestyle-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: #667eea;
}

.lifestyle-item .el-icon {
  font-size: 32px;
  margin-bottom: 10px;
}
</style>
