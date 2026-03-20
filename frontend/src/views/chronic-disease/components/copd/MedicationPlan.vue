<template>
  <div class="medication-plan">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">药物治疗方案</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑方案
          </el-button>
        </div>
      </template>

      <!-- 用药概览 -->
      <el-row :gutter="20" class="medication-metrics">
        <el-col :span="8">
          <div class="metric-card bronchodilator">
            <div class="metric-label">支气管扩张剂</div>
            <div class="metric-value">{{ medicationPlan.bronchodilatorCount }}</div>
            <div class="metric-unit">种</div>
            <div class="metric-desc">{{ medicationPlan.bronchodilatorType }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card device">
            <div class="metric-label">吸入装置</div>
            <div class="metric-value">{{ medicationPlan.inhalerDevice || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ deviceUsage }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card compliance">
            <div class="metric-label">药物依从性</div>
            <div class="metric-value">{{ medicationPlan.compliance }}%</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ complianceLevel }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 用药方案 -->
      <el-divider content-position="left">用药方案</el-divider>
      <el-table :data="medications" style="width: 100%">
        <el-table-column prop="name" label="药物名称" width="200" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getMedType(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dosage" label="剂量" width="100" />
        <el-table-column prop="frequency" label="用法" width="120" />
        <el-table-column prop="device" label="装置" width="120" />
        <el-table-column label="依从性" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.compliance" :status="row.compliance >= 80 ? 'success' : 'warning'" />
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" />
      </el-table>

      <!-- 吸入装置使用指导 -->
      <el-divider content-position="left">吸入装置使用指导</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover" class="device-card">
            <template #header>
              <span>定量吸入器(MDI)</span>
            </template>
            <ol class="instruction-list">
              <li>摇匀吸入器</li>
              <li>呼气至功能残气位</li>
              <li>口含喷嘴，按下同时深吸气</li>
              <li>屏气10秒</li>
              <li>缓慢呼气</li>
              <li>使用后漱口</li>
            </ol>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover" class="device-card">
            <template #header>
              <span>干粉吸入器(DPI)</span>
            </template>
            <ol class="instruction-list">
              <li>打开吸入器，装药</li>
              <li>呼气至功能残气位（不要对着吸嘴）</li>
              <li>口含喷嘴，快速深吸气</li>
              <li>屏气10秒</li>
              <li>缓慢呼气</li>
              <li>使用后漱口</li>
            </ol>
          </el-card>
        </el-col>
      </el-row>

      <!-- 不良反应监测 -->
      <el-divider content-position="left">不良反应监测</el-divider>
      <el-row :gutter="20">
        <el-col :span="8" v-for="reaction in adverseReactions" :key="reaction.type">
          <div class="reaction-item" :class="{ active: reaction.hasReaction }">
            <div class="reaction-type">{{ reaction.type }}</div>
            <div class="reaction-status">
              <el-tag :type="reaction.hasReaction ? 'danger' : 'success'">
                {{ reaction.hasReaction ? '有' : '无' }}
              </el-tag>
            </div>
            <div class="reaction-desc">{{ reaction.description }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 编辑方案对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑药物治疗方案" width="800px">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="支气管扩张剂">
          <el-checkbox-group v-model="editForm.bronchodilators">
            <el-checkbox label="SABA">短效β2激动剂(SABA)</el-checkbox>
            <el-checkbox label="SAMA">短效抗胆碱能(SAMA)</el-checkbox>
            <el-checkbox label="LABA">长效β2激动剂(LABA)</el-checkbox>
            <el-checkbox label="LAMA">长效抗胆碱能(LAMA)</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="吸入装置">
          <el-select v-model="editForm.inhalerDevice" placeholder="选择装置">
            <el-option label="定量吸入器(MDI)" value="MDI" />
            <el-option label="干粉吸入器(DPI)" value="DPI" />
            <el-option label="软雾吸入器(SMI)" value="SMI" />
            <el-option label="雾化器" value="Nebulizer" />
          </el-select>
        </el-form-item>
        <el-form-item label="装置使用掌握">
          <el-radio-group v-model="editForm.deviceMastery">
            <el-radio label="excellent">熟练</el-radio>
            <el-radio label="good">基本掌握</el-radio>
            <el-radio label="poor">需指导</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="药物依从性">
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
import { Edit } from '@element-plus/icons-vue'

interface Medication {
  name: string
  type: string
  dosage: string
  frequency: string
  device: string
  compliance: number
  notes: string
}

interface AdverseReaction {
  type: string
  hasReaction: boolean
  description: string
}

const showEditDialog = ref(false)
const medicationPlan = ref({
  bronchodilatorCount: 2,
  bronchodilatorType: 'LABA+LAMA',
  inhalerDevice: 'DPI',
  compliance: 85
})

const medications = ref<Medication[]>([
  { name: '噻托溴铵', type: 'LAMA', dosage: '18μg', frequency: '每日1次', device: 'DPI', compliance: 90, notes: '早晨使用' },
  { name: '福莫特罗/布地奈德', type: 'LABA+ICS', dosage: '4.5/160μg', frequency: '每日2次', device: 'DPI', compliance: 85, notes: '早晚各一次' }
])

const adverseReactions = ref<AdverseReaction[]>([
  { type: '心悸', hasReaction: false, description: 'β2激动剂常见' },
  { type: '口干', hasReaction: true, description: '抗胆碱能常见' },
  { type: '口腔念珠菌', hasReaction: false, description: 'ICS常见，需漱口' }
])

const editForm = ref({
  bronchodilators: ['LABA', 'LAMA'],
  inhalerDevice: 'DPI',
  deviceMastery: 'good',
  compliance: 85
})

const deviceUsage = computed(() => {
  const mastery = editForm.value.deviceMastery
  if (mastery === 'excellent') return '熟练掌握'
  if (mastery === 'good') return '基本掌握'
  return '需指导'
})

const complianceLevel = computed(() => {
  const c = medicationPlan.value.compliance
  if (c >= 90) return '优'
  if (c >= 70) return '良'
  if (c >= 50) return '中'
  return '差'
})

const getMedType = (type: string) => {
  if (type.includes('LAMA') || type.includes('LABA')) return 'primary'
  if (type.includes('ICS')) return 'success'
  return ''
}

const savePlan = async () => {
  try {
    medicationPlan.value.bronchodilatorCount = editForm.value.bronchodilators.length
    medicationPlan.value.inhalerDevice = editForm.value.inhalerDevice
    medicationPlan.value.compliance = editForm.value.compliance
    
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  // 初始化
})
</script>

<style scoped>
.medication-plan {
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

.medication-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.bronchodilator { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.device { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.compliance { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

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

.device-card {
  margin-bottom: 20px;
}

.instruction-list {
  margin: 0;
  padding-left: 20px;
  line-height: 1.8;
  color: #666;
}

.reaction-item {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  text-align: center;
  margin-bottom: 15px;
}

.reaction-item.active {
  background: #fef0f0;
  border: 1px solid #fbc4c4;
}

.reaction-type {
  font-weight: bold;
  margin-bottom: 10px;
}

.reaction-status {
  margin-bottom: 10px;
}

.reaction-desc {
  font-size: 12px;
  color: #999;
}
</style>
