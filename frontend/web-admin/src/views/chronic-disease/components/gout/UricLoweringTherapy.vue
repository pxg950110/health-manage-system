<template>
  <div class="uric-lowering-therapy">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">降尿酸治疗</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑方案
          </el-button>
        </div>
      </template>

      <!-- 治疗方案概览 -->
      <el-row :gutter="20" class="therapy-metrics">
        <el-col :span="8">
          <div class="metric-card drug">
            <div class="metric-label">降尿酸药物</div>
            <div class="metric-value">{{ therapyPlan.currentDrug || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ therapyPlan.dosage || '--' }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card target">
            <div class="metric-label">目标尿酸</div>
            <div class="metric-value">{{ therapyPlan.targetUric }}</div>
            <div class="metric-unit">μmol/L</div>
            <div class="metric-desc">{{ targetDesc }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card duration">
            <div class="metric-label">治疗时长</div>
            <div class="metric-value">{{ therapyPlan.treatmentDuration }}</div>
            <div class="metric-unit">月</div>
            <div class="metric-desc">{{ durationLevel }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 治疗效果评估 -->
      <el-alert
        :title="therapyAlert.title"
        :type="therapyAlert.type"
        :description="therapyAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 用药方案 -->
      <el-divider content-position="left">用药方案</el-divider>
      <el-table :data="medicationHistory" style="width: 100%">
        <el-table-column prop="drug" label="药物" width="150" />
        <el-table-column prop="dosage" label="剂量" width="120" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column label="尿酸变化" width="150">
          <template #default="{ row }">
            <span :class="row.uricChange < 0 ? 'text-success' : 'text-danger'">
              {{ row.uricChange > 0 ? '+' : '' }}{{ row.uricChange }} μmol/L
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="adverseReaction" label="不良反应" />
        <el-table-column prop="notes" label="备注" />
      </el-table>

      <!-- 药物选择指导 -->
      <el-divider content-position="left">药物选择指导</el-divider>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card shadow="hover" class="drug-card">
            <template #header>
              <span>别嘌醇</span>
              <el-tag type="primary" size="small" style="float: right">一线</el-tag>
            </template>
            <div class="drug-info">
              <p><strong>适应症：</strong>尿酸生成过多</p>
              <p><strong>起始剂量：</strong>100mg qd</p>
              <p><strong>注意事项：</strong>需检测HLA-B*5801</p>
              <p><strong>不良反应：</strong>皮疹、肝损</p>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="drug-card">
            <template #header>
              <span>非布司他</span>
              <el-tag type="success" size="small" style="float: right">一线</el-tag>
            </template>
            <div class="drug-info">
              <p><strong>适应症：</strong>尿酸生成过多</p>
              <p><strong>起始剂量：</strong>40mg qd</p>
              <p><strong>注意事项：</strong>肝肾功能不全需调整</p>
              <p><strong>不良反应：</strong>肝损、心血管风险</p>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="drug-card">
            <template #header>
              <span>苯溴马隆</span>
              <el-tag type="warning" size="small" style="float: right">一线</el-tag>
            </template>
            <div class="drug-info">
              <p><strong>适应症：</strong>尿酸排泄减少</p>
              <p><strong>起始剂量：</strong>50mg qd</p>
              <p><strong>注意事项：</strong>需大量饮水、碱化尿液</p>
              <p><strong>不良反应：</strong>肝损、肾结石</p>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 治疗监测 -->
      <el-divider content-position="left">治疗监测</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="monitor-item">
            <el-icon><DocumentChecked /></el-icon>
            <div class="monitor-content">
              <div class="monitor-title">疗效监测</div>
              <ul>
                <li>开始治疗后2-4周复查尿酸</li>
                <li>达标后每3-6个月复查</li>
                <li>每年评估肾功能</li>
              </ul>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="monitor-item">
            <el-icon><Warning /></el-icon>
            <div class="monitor-content">
              <div class="monitor-title">安全性监测</div>
              <ul>
                <li>别嘌醇：用药前检测HLA-B*5801</li>
                <li>定期检测肝肾功能</li>
                <li>注意皮疹等过敏反应</li>
              </ul>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 编辑方案对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑降尿酸治疗方案" width="700px">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="当前用药">
          <el-select v-model="editForm.currentDrug" placeholder="选择药物">
            <el-option label="别嘌醇" value="别嘌醇" />
            <el-option label="非布司他" value="非布司他" />
            <el-option label="苯溴马隆" value="苯溴马隆" />
            <el-option label="联合用药" value="联合用药" />
          </el-select>
        </el-form-item>
        <el-form-item label="剂量">
          <el-input v-model="editForm.dosage" placeholder="如：40mg qd" />
        </el-form-item>
        <el-form-item label="目标尿酸">
          <el-radio-group v-model="editForm.targetUric">
            <el-radio :label="360">无痛风石：&lt;360</el-radio>
            <el-radio :label="300">有痛风石：&lt;300</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="治疗时长">
          <el-input-number v-model="editForm.treatmentDuration" :min="0" :max="120" />
        </el-form-item>
        <el-form-item label="是否达标">
          <el-radio-group v-model="editForm.achieved">
            <el-radio :label="true">是</el-radio>
            <el-radio :label="false">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.notes" type="textarea" :rows="3" />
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
import { Edit, DocumentChecked, Warning } from '@element-plus/icons-vue'

interface MedicationHistory {
  drug: string
  dosage: string
  startDate: string
  endDate: string
  uricChange: number
  adverseReaction: string
  notes: string
}

const showEditDialog = ref(false)
const therapyPlan = ref({
  currentDrug: '非布司他',
  dosage: '40mg qd',
  targetUric: 360,
  treatmentDuration: 6,
  achieved: false
})

const medicationHistory = ref<MedicationHistory[]>([
  {
    drug: '别嘌醇',
    dosage: '100mg qd',
    startDate: '2025-09-01',
    endDate: '2025-12-01',
    uricChange: -80,
    adverseReaction: '轻度皮疹',
    notes: '因皮疹换药'
  },
  {
    drug: '非布司他',
    dosage: '40mg qd',
    startDate: '2025-12-01',
    endDate: '至今',
    uricChange: -120,
    adverseReaction: '无',
    notes: '耐受良好，继续使用'
  }
])

const editForm = ref({
  currentDrug: '',
  dosage: '',
  targetUric: 360,
  treatmentDuration: 0,
  achieved: false,
  notes: ''
})

const targetDesc = computed(() => {
  return therapyPlan.value.targetUric === 360 ? '无痛风石' : '有痛风石'
})

const durationLevel = computed(() => {
  const months = therapyPlan.value.treatmentDuration
  if (months < 3) return '短期'
  if (months < 12) return '中期'
  return '长期'
})

const therapyAlert = computed(() => {
  if (therapyPlan.value.achieved) {
    return { title: '尿酸达标', type: 'success', description: '继续维持当前治疗，定期监测' }
  }
  if (therapyPlan.value.treatmentDuration < 3) {
    return { title: '治疗初期', type: 'info', description: '建议2-4周后复查尿酸，评估疗效' }
  }
  return { title: '尿酸未达标', type: 'warning', description: '建议调整剂量或联合用药' }
})

const savePlan = async () => {
  try {
    therapyPlan.value.currentDrug = editForm.value.currentDrug
    therapyPlan.value.dosage = editForm.value.dosage
    therapyPlan.value.targetUric = editForm.value.targetUric
    therapyPlan.value.treatmentDuration = editForm.value.treatmentDuration
    therapyPlan.value.achieved = editForm.value.achieved
    
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  editForm.value.currentDrug = therapyPlan.value.currentDrug
  editForm.value.dosage = therapyPlan.value.dosage
  editForm.value.targetUric = therapyPlan.value.targetUric
  editForm.value.treatmentDuration = therapyPlan.value.treatmentDuration
  editForm.value.achieved = therapyPlan.value.achieved
})
</script>

<style scoped>
.uric-lowering-therapy {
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

.therapy-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.drug { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.target { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }
.metric-card.duration { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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

.metric-unit {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.metric-desc {
  font-size: 11px;
  opacity: 0.9;
}

.drug-card {
  margin-bottom: 20px;
}

.drug-info {
  line-height: 1.8;
  color: #666;
}

.drug-info p {
  margin: 8px 0;
}

.monitor-item {
  display: flex;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.monitor-item .el-icon {
  font-size: 40px;
  color: #409EFF;
  margin-right: 20px;
}

.monitor-title {
  font-weight: bold;
  margin-bottom: 10px;
}

.monitor-content ul {
  margin: 0;
  padding-left: 20px;
  color: #666;
  line-height: 1.8;
}

.text-success {
  color: #67C23A;
  font-weight: bold;
}

.text-danger {
  color: #F56C6C;
  font-weight: bold;
}
</style>
