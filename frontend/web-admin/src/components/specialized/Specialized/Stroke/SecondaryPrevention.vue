<template>
  <div class="secondary-prevention">
    <!-- 标题栏 -->
    <div class="prevention-header">
      <h3>
        <el-icon><Document /></el-icon>
        二级预防方案
      </h3>
      <div class="header-actions">
        <el-button type="primary" size="small" @click="handleUpdatePlan">
          <el-icon><Edit /></el-icon>
          更新方案
        </el-button>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 风险评估概览 -->
    <el-alert
      :type="riskAlertType"
      :title="riskAlertTitle"
      :description="riskAlertDesc"
      show-icon
      :closable="false"
      class="risk-alert"
    />

    <!-- 预防目标 -->
    <el-card class="goals-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Aim /></el-icon>
            预防目标
          </span>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="8" v-for="goal in preventionGoals" :key="goal.id">
          <div class="goal-item">
            <div class="goal-icon" :class="goal.status">
              <el-icon><component :is="goal.icon" /></el-icon>
            </div>
            <div class="goal-content">
              <div class="goal-name">{{ goal.name }}</div>
              <div class="goal-target">目标: {{ goal.target }}</div>
              <el-progress
                :percentage="goal.progress"
                :status="goal.progress >= 100 ? 'success' : ''"
                :stroke-width="8"
              />
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 抗血小板/抗凝治疗 -->
    <el-card class="treatment-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><SetUp /></el-icon>
            抗血小板/抗凝治疗
          </span>
          <el-tag :type="antithromboticStatus === 'active' ? 'success' : 'warning'" size="small">
            {{ antithromboticStatus === 'active' ? '治疗中' : '待调整' }}
          </el-tag>
        </div>
      </template>

      <el-row :gutter="24">
        <el-col :span="12">
          <div class="treatment-info">
            <div class="info-row">
              <span class="info-label">治疗方案:</span>
              <span class="info-value">{{ antithromboticPlan }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">药物名称:</span>
              <span class="info-value">{{ antithromboticDrug }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">剂量:</span>
              <span class="info-value">{{ antithromboticDose }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">服药频次:</span>
              <span class="info-value">{{ antithromboticFrequency }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">开始日期:</span>
              <span class="info-value">{{ antithromboticStartDate }}</span>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="treatment-monitor">
            <div class="monitor-title">监测指标</div>
            <el-table :data="monitorIndicators" size="small" stripe>
              <el-table-column prop="name" label="指标" width="100" />
              <el-table-column prop="value" label="当前值" width="80" />
              <el-table-column prop="target" label="目标值" width="80" />
              <el-table-column label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.isNormal ? 'success' : 'danger'" size="small">
                    {{ row.isNormal ? '正常' : '异常' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>

      <!-- 房颤患者特殊提示 -->
      <el-alert
        v-if="hasAtrialFibrillation"
        type="warning"
        title="房颤患者注意事项"
        description="患者合并房颤，建议使用抗凝治疗（华法林或新型口服抗凝药），INR目标2.0-3.0"
        show-icon
        :closable="false"
        style="margin-top: 16px"
      />
    </el-card>

    <!-- 危险因素控制 -->
    <el-card class="risk-factors-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Warning /></el-icon>
            危险因素控制
          </span>
        </div>
      </template>

      <el-table :data="riskFactors" stripe style="width: 100%">
        <el-table-column prop="factor" label="危险因素" width="120" />
        <el-table-column prop="currentValue" label="当前值" width="100" />
        <el-table-column prop="targetValue" label="目标值" width="100" />
        <el-table-column prop="measure" label="干预措施" show-overflow-tooltip />
        <el-table-column label="控制状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getControlStatusType(row.status)" size="small">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="进度" width="150">
          <template #default="{ row }">
            <el-progress
              :percentage="row.progress"
              :status="row.progress >= 100 ? 'success' : ''"
              :stroke-width="6"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 生活方式干预 -->
    <el-card class="lifestyle-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><User /></el-icon>
            生活方式干预
          </span>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="6" v-for="item in lifestyleItems" :key="item.id">
          <div class="lifestyle-item" :class="{ 'is-good': item.status === 'good' }">
            <div class="lifestyle-icon">
              <el-icon :size="24"><component :is="item.icon" /></el-icon>
            </div>
            <div class="lifestyle-name">{{ item.name }}</div>
            <div class="lifestyle-status">
              <el-tag :type="item.status === 'good' ? 'success' : 'warning'" size="small">
                {{ item.statusText }}
              </el-tag>
            </div>
            <div class="lifestyle-advice">{{ item.advice }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 随访计划 -->
    <el-card class="followup-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Calendar /></el-icon>
            随访计划
          </span>
          <el-button type="primary" link size="small" @click="handleViewAllFollowups">
            查看全部
          </el-button>
        </div>
      </template>

      <el-timeline>
        <el-timeline-item
          v-for="followup in followupPlan"
          :key="followup.id"
          :type="followup.status === 'completed' ? 'success' : followup.status === 'upcoming' ? 'primary' : 'info'"
          :timestamp="followup.date"
          placement="top"
        >
          <div class="followup-item">
            <span class="followup-type">{{ followup.type }}</span>
            <span class="followup-content">{{ followup.content }}</span>
            <el-tag :type="getFollowupStatusType(followup.status)" size="small">
              {{ followup.statusText }}
            </el-tag>
          </div>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 更新方案对话框 -->
    <el-dialog
      v-model="showPlanDialog"
      title="更新二级预防方案"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :model="planForm" label-width="120px">
        <el-divider content-position="left">抗血小板/抗凝治疗</el-divider>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="治疗方案">
              <el-select v-model="planForm.treatmentPlan" style="width: 100%">
                <el-option label="单抗（阿司匹林）" value="single_antiplatelet" />
                <el-option label="双抗（阿司匹林+氯吡格雷）" value="dual_antiplatelet" />
                <el-option label="抗凝（华法林）" value="warfarin" />
                <el-option label="抗凝（新型口服抗凝药）" value="noac" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="药物名称">
              <el-input v-model="planForm.drugName" placeholder="药物名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="剂量">
              <el-input v-model="planForm.dose" placeholder="如: 100mg" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服药频次">
              <el-select v-model="planForm.frequency" style="width: 100%">
                <el-option label="每日一次" value="qd" />
                <el-option label="每日两次" value="bid" />
                <el-option label="每周一次" value="qw" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">危险因素控制目标</el-divider>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="血压目标">
              <el-input v-model="planForm.bpTarget" placeholder="如: <140/90" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="LDL-C目标">
              <el-input v-model="planForm.ldlTarget" placeholder="如: <1.8" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="HbA1c目标">
              <el-input v-model="planForm.hba1cTarget" placeholder="如: <7.0%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="同型半胱氨酸">
              <el-input v-model="planForm.hcyTarget" placeholder="如: <15" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input
            v-model="planForm.notes"
            type="textarea"
            :rows="3"
            placeholder="其他需要记录的内容"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showPlanDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPlan" :loading="submitting">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Edit, Refresh, Aim, Warning, User, Calendar, Document, SetUp
} from '@element-plus/icons-vue'
import { strokeApi } from '@/api/stroke'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
  recordId?: number
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null,
  recordId: 0
})

// 组件状态
const submitting = ref(false)
const showPlanDialog = ref(false)
const hasAtrialFibrillation = ref(true) // 是否合并房颤

// 风险评估
const riskAlertType = computed(() => 'warning')
const riskAlertTitle = computed(() => '脑卒中复发风险: 中等')
const riskAlertDesc = computed(() => '建议严格控制血压、血脂、血糖，规范抗血小板/抗凝治疗，定期随访')

// 抗血小板/抗凝治疗
const antithromboticStatus = ref('active')
const antithromboticPlan = ref('双抗治疗')
const antithromboticDrug = ref('阿司匹林 + 氯吡格雷')
const antithromboticDose = ref('100mg + 75mg')
const antithromboticFrequency = ref('每日一次')
const antithromboticStartDate = ref('2024-03-05')

const monitorIndicators = ref([
  { name: '血小板', value: '180', target: '100-300', isNormal: true },
  { name: 'INR', value: '1.0', target: '2.0-3.0', isNormal: false },
  { name: '凝血功能', value: '正常', target: '正常', isNormal: true },
  { name: '肝功能', value: '正常', target: '正常', isNormal: true }
])

// 预防目标
const preventionGoals = ref([
  { id: 1, name: '血压控制', target: '<140/90mmHg', progress: 85, status: 'good', icon: 'Odometer' },
  { id: 2, name: '血脂控制', target: 'LDL-C<1.8mmol/L', progress: 70, status: 'warning', icon: 'TrendCharts' },
  { id: 3, name: '血糖控制', target: 'HbA1c<7%', progress: 90, status: 'good', icon: 'DataLine' }
])

// 危险因素
const riskFactors = ref([
  {
    factor: '高血压',
    currentValue: '138/88',
    targetValue: '<140/90',
    measure: 'ACEI+CCB联合降压，低盐饮食',
    status: 'controlled',
    statusText: '达标',
    progress: 95
  },
  {
    factor: '高脂血症',
    currentValue: '2.1',
    targetValue: '<1.8',
    measure: '他汀类药物强化降脂',
    status: 'improving',
    statusText: '改善中',
    progress: 75
  },
  {
    factor: '糖尿病',
    currentValue: '6.8%',
    targetValue: '<7%',
    measure: '二甲双胍+饮食控制',
    status: 'controlled',
    statusText: '达标',
    progress: 100
  },
  {
    factor: '高同型半胱氨酸',
    currentValue: '18',
    targetValue: '<15',
    measure: '叶酸+维生素B12补充',
    status: 'improving',
    statusText: '改善中',
    progress: 60
  },
  {
    factor: '吸烟',
    currentValue: '已戒烟3月',
    targetValue: '完全戒烟',
    measure: '戒烟干预+心理支持',
    status: 'controlled',
    statusText: '达标',
    progress: 100
  }
])

// 生活方式
const lifestyleItems = ref([
  { id: 1, name: '戒烟', status: 'good', statusText: '已戒烟', advice: '继续保持', icon: 'NoSmoking' },
  { id: 2, name: '限酒', status: 'good', statusText: '达标', advice: '少量饮酒或不饮酒', icon: 'Goblet' },
  { id: 3, name: '运动', status: 'warning', statusText: '需加强', advice: '每周150分钟中等强度', icon: 'Bicycle' },
  { id: 4, name: '饮食', status: 'good', statusText: '达标', advice: '低盐低脂地中海饮食', icon: 'Food' }
])

// 随访计划
const followupPlan = ref([
  { id: 1, date: '2024-04-05', type: '门诊复查', content: '血常规、凝血功能、肝肾功能', status: 'upcoming', statusText: '待完成' },
  { id: 2, date: '2024-03-19', type: '电话随访', content: '用药依从性、不良反应评估', status: 'completed', statusText: '已完成' },
  { id: 3, date: '2024-03-05', type: '出院随访', content: '康复情况、二级预防执行', status: 'completed', statusText: '已完成' }
])

// 表单数据
const planForm = ref({
  treatmentPlan: 'dual_antiplatelet',
  drugName: '',
  dose: '',
  frequency: 'qd',
  bpTarget: '<140/90',
  ldlTarget: '<1.8',
  hba1cTarget: '<7%',
  hcyTarget: '<15',
  notes: ''
})

// 辅助函数
function getControlStatusType(status: string) {
  const map: Record<string, string> = {
    controlled: 'success',
    improving: 'warning',
    uncontrolled: 'danger'
  }
  return map[status] || 'info'
}

function getFollowupStatusType(status: string) {
  const map: Record<string, string> = {
    completed: 'success',
    upcoming: 'primary',
    overdue: 'danger'
  }
  return map[status] || 'info'
}

// 事件处理
function handleUpdatePlan() {
  showPlanDialog.value = true
}

async function handleRefresh() {
  try {
    if (props.recordId) {
      const data = await strokeApi.getSecondaryPrevention(props.recordId)
      if (data) {
        // 更新数据
      }
    }
    ElMessage.success('数据已刷新')
  } catch (error) {
    console.error('刷新失败:', error)
    ElMessage.error('刷新失败')
  }
}

async function handleSubmitPlan() {
  submitting.value = true
  try {
    if (props.recordId) {
      await strokeApi.updateSecondaryPrevention(props.recordId, planForm.value)
    }
    ElMessage.success('预防方案已更新')
    showPlanDialog.value = false
    handleRefresh()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

function handleViewAllFollowups() {
  ElMessage.info('查看全部随访记录（待实现）')
}

// 生命周期
onMounted(() => {
  // 初始化数据
})
</script>

<style scoped lang="scss">
.secondary-prevention {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.prevention-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  h3 {
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 0;
    font-size: 16px;
    font-weight: 500;
    color: #303133;
  }
}

.header-actions {
  display: flex;
  gap: 8px;
}

.risk-alert {
  margin-bottom: 0;
}

.goals-card, .treatment-card, .risk-factors-card, .lifestyle-card, .followup-card {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .card-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 500;
  }
}

.goal-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;

  .goal-icon {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: #e6a23c;
    color: white;

    &.good {
      background: #67c23a;
    }
  }

  .goal-content {
    flex: 1;

    .goal-name {
      font-size: 14px;
      font-weight: 500;
      margin-bottom: 4px;
    }

    .goal-target {
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }
  }
}

.treatment-info {
  .info-row {
    display: flex;
    padding: 8px 0;
    border-bottom: 1px solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }

    .info-label {
      width: 80px;
      color: #909399;
      font-size: 13px;
    }

    .info-value {
      flex: 1;
      font-size: 13px;
    }
  }
}

.treatment-monitor {
  .monitor-title {
    font-size: 13px;
    font-weight: 500;
    margin-bottom: 12px;
  }
}

.lifestyle-item {
  text-align: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;

  &.is-good {
    background: #f0f9eb;
  }

  .lifestyle-icon {
    margin-bottom: 8px;
    color: #409eff;
  }

  .lifestyle-name {
    font-size: 14px;
    font-weight: 500;
    margin-bottom: 8px;
  }

  .lifestyle-status {
    margin-bottom: 8px;
  }

  .lifestyle-advice {
    font-size: 12px;
    color: #909399;
  }
}

.followup-item {
  display: flex;
  align-items: center;
  gap: 12px;

  .followup-type {
    font-weight: 500;
    min-width: 80px;
  }

  .followup-content {
    flex: 1;
    color: #606266;
    font-size: 13px;
  }
}
</style>
