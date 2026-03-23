<template>
  <div class="respiratory-rehab">
    <!-- 标题栏 -->
    <div class="rehab-header">
      <h3>
        <el-icon><Sunny /></el-icon>
        呼吸康复方案
      </h3>
      <div class="header-actions">
        <el-button type="primary" size="small" @click="handleCreatePlan">
          <el-icon><Plus /></el-icon>
          制定康复计划
        </el-button>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 康复进度概览 -->
    <el-row :gutter="16" class="overview-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">康复阶段</div>
          <div class="stat-value stage-value">{{ currentStage }}</div>
          <div class="stat-desc">{{ currentStageDesc }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">本周完成度</div>
          <div class="stat-value progress-value">{{ weeklyProgress }}%</div>
          <el-progress :percentage="weeklyProgress" :stroke-width="6" :show-text="false" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">运动耐力提升</div>
          <div class="stat-value improve-value">+{{ enduranceImprovement }}%</div>
          <div class="stat-desc">6分钟步行距离</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">症状改善</div>
          <div class="stat-value" :class="symptomImproveClass">{{ symptomImprovement }}</div>
          <div class="stat-desc">mMRC评分变化</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 康复计划 -->
    <el-card class="plan-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Calendar /></el-icon>
            本周康复计划
          </span>
          <el-tag :type="planStatusType" size="small">{{ planStatusText }}</el-tag>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="6" v-for="item in weeklyPlan" :key="item.id">
          <div class="plan-item" :class="{ 'is-completed': item.completed }">
            <div class="plan-icon">
              <el-icon :size="24"><component :is="item.icon" /></el-icon>
            </div>
            <div class="plan-content">
              <div class="plan-name">{{ item.name }}</div>
              <div class="plan-frequency">{{ item.frequency }}</div>
              <el-progress
                :percentage="item.progress"
                :stroke-width="4"
                :show-text="false"
              />
            </div>
            <div class="plan-status">
              <el-tag :type="item.completed ? 'success' : 'info'" size="small">
                {{ item.completed ? '已完成' : '进行中' }}
              </el-tag>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 呼吸训练 -->
    <el-card class="breathing-training-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><SetUp /></el-icon>
            呼吸训练
          </span>
          <el-button type="primary" link size="small" @click="handleStartTraining">
            开始训练
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTrainingTab">
        <el-tab-pane label="缩唇呼吸" name="pursedLip">
          <div class="training-content">
            <div class="training-intro">
              <h4>缩唇呼吸训练</h4>
              <p>通过缩唇呼吸延长呼气时间，防止气道过早塌陷，改善通气功能</p>
            </div>
            <el-row :gutter="16">
              <el-col :span="8">
                <div class="training-step">
                  <div class="step-number">1</div>
                  <div class="step-content">
                    <div class="step-title">吸气</div>
                    <div class="step-desc">经鼻吸气2秒，腹部隆起</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="training-step">
                  <div class="step-number">2</div>
                  <div class="step-content">
                    <div class="step-title">缩唇</div>
                    <div class="step-desc">嘴唇缩成吹口哨状</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="training-step">
                  <div class="step-number">3</div>
                  <div class="step-content">
                    <div class="step-title">呼气</div>
                    <div class="step-desc">缓慢呼气4-6秒，腹部内收</div>
                  </div>
                </div>
              </el-col>
            </el-row>
            <div class="training-stats">
              <span>建议训练：每次10-15分钟，每日2-3次</span>
              <span>本周完成：{{ pursedLipCount }}次</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="腹式呼吸" name="diaphragmatic">
          <div class="training-content">
            <div class="training-intro">
              <h4>腹式呼吸训练</h4>
              <p>强化膈肌功能，提高呼吸效率，减少呼吸功耗</p>
            </div>
            <el-row :gutter="16">
              <el-col :span="12">
                <div class="training-step">
                  <div class="step-number">1</div>
                  <div class="step-content">
                    <div class="step-title">准备姿势</div>
                    <div class="step-desc">仰卧位或坐位，一手放胸前，一手放腹部</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="training-step">
                  <div class="step-number">2</div>
                  <div class="step-content">
                    <div class="step-title">吸气</div>
                    <div class="step-desc">经鼻缓慢吸气，感受腹部隆起，胸部不动</div>
                  </div>
                </div>
              </el-col>
            </el-row>
            <div class="training-stats">
              <span>建议训练：每次10-20分钟，每日2次</span>
              <span>本周完成：{{ diaphragmaticCount }}次</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="呼吸肌训练" name="muscle">
          <div class="training-content">
            <div class="training-intro">
              <h4>呼吸肌力量训练</h4>
              <p>使用呼吸训练器进行吸气肌和呼气肌力量训练</p>
            </div>
            <el-table :data="muscleTrainingRecords" stripe size="small">
              <el-table-column prop="date" label="日期" width="100" />
              <el-table-column prop="inspiratoryPressure" label="吸气压力(cmH2O)" width="140" />
              <el-table-column prop="expiratoryPressure" label="呼气压力(cmH2O)" width="140" />
              <el-table-column prop="duration" label="训练时长(分钟)" width="120" />
              <el-table-column prop="note" label="备注" />
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 运动训练 -->
    <el-card class="exercise-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Position /></el-icon>
            运动训练
          </span>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="12">
          <div class="exercise-section">
            <div class="section-title">有氧运动</div>
            <div class="exercise-item" v-for="item in aerobicExercises" :key="item.id">
              <div class="exercise-info">
                <span class="exercise-name">{{ item.name }}</span>
                <span class="exercise-intensity">{{ item.intensity }}</span>
              </div>
              <div class="exercise-details">
                <span>目标：{{ item.target }}</span>
                <span>频率：{{ item.frequency }}</span>
              </div>
              <el-progress :percentage="item.progress" :stroke-width="6" />
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="exercise-section">
            <div class="section-title">力量训练</div>
            <div class="exercise-item" v-for="item in strengthExercises" :key="item.id">
              <div class="exercise-info">
                <span class="exercise-name">{{ item.name }}</span>
                <span class="exercise-intensity">{{ item.intensity }}</span>
              </div>
              <div class="exercise-details">
                <span>组数：{{ item.sets }}</span>
                <span>频率：{{ item.frequency }}</span>
              </div>
              <el-progress :percentage="item.progress" :stroke-width="6" />
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 效果评估 -->
    <el-card class="assessment-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><DataAnalysis /></el-icon>
            康复效果评估
          </span>
          <el-button type="primary" size="small" @click="handleAddAssessment">
            添加评估
          </el-button>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="12">
          <div class="assessment-chart" ref="chartRef"></div>
        </el-col>
        <el-col :span="12">
          <el-table :data="assessmentRecords" stripe size="small" max-height="250">
            <el-table-column prop="date" label="评估日期" width="100" />
            <el-table-column prop="sixMinWalk" label="6分钟步行(m)" width="110" />
            <el-table-column prop="mmrc" label="mMRC" width="70" />
            <el-table-column prop="cat" label="CAT" width="70" />
            <el-table-column prop="sgRq" label="SGRQ" width="70" />
          </el-table>
        </el-col>
      </el-row>
    </el-card>

    <!-- 康复记录 -->
    <el-card class="records-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Document /></el-icon>
            康复记录
          </span>
        </div>
      </template>

      <el-table :data="rehabRecords" stripe style="width: 100%" size="small">
        <el-table-column prop="date" label="日期" width="100" />
        <el-table-column prop="type" label="训练类型" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="80" />
        <el-table-column prop="intensity" label="强度" width="80">
          <template #default="{ row }">
            <el-rate v-model="row.intensity" :max="3" disabled size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="symptomBefore" label="训练前症状" width="100" />
        <el-table-column prop="symptomAfter" label="训练后症状" width="100" />
        <el-table-column prop="therapist" label="指导人员" width="100" />
        <el-table-column prop="note" label="备注" show-overflow-tooltip />
      </el-table>
    </el-card>

    <!-- 制定康复计划对话框 -->
    <el-dialog
      v-model="showPlanDialog"
      title="制定呼吸康复计划"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :model="planForm" :rules="formRules" ref="formRef" label-width="120px">
        <el-form-item label="康复周期" prop="duration">
          <el-select v-model="planForm.duration" style="width: 100%">
            <el-option label="4周" value="4weeks" />
            <el-option label="8周" value="8weeks" />
            <el-option label="12周" value="12weeks" />
          </el-select>
        </el-form-item>

        <el-divider content-position="left">呼吸训练</el-divider>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="缩唇呼吸">
              <el-input-number v-model="planForm.pursedLipTimes" :min="1" :max="5" />
              <span style="margin-left: 8px">次/天</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="腹式呼吸">
              <el-input-number v-model="planForm.diaphragmaticTimes" :min="1" :max="5" />
              <span style="margin-left: 8px">次/天</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">运动训练</el-divider>

        <el-form-item label="有氧运动类型" prop="aerobicType">
          <el-checkbox-group v-model="planForm.aerobicTypes">
            <el-checkbox label="步行" />
            <el-checkbox label="踏车" />
            <el-checkbox label="平板运动" />
            <el-checkbox label="游泳" />
          </el-checkbox-group>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="运动频率">
              <el-input-number v-model="planForm.exerciseFrequency" :min="1" :max="7" />
              <span style="margin-left: 8px">天/周</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="每次时长">
              <el-input-number v-model="planForm.exerciseDuration" :min="10" :max="60" :step="5" />
              <span style="margin-left: 8px">分钟</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="目标设定">
          <el-input
            v-model="planForm.goals"
            type="textarea"
            :rows="2"
            placeholder="设定康复目标，如：6分钟步行距离提高50米"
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
import { ref, computed, onMounted, nextTick } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import {
  Plus, Refresh, Calendar, DataAnalysis, Document, SetUp, Position, Sunny
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { copdApi } from '@/api/copd'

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
const loading = ref(false)
const submitting = ref(false)
const showPlanDialog = ref(false)
const activeTrainingTab = ref('pursedLip')
const formRef = ref<FormInstance>()
const chartRef = ref<HTMLElement>()
let chartInstance: echarts.ECharts | null = null

// 概览数据
const currentStage = ref('强化期')
const currentStageDesc = ref('运动耐力提升中')
const weeklyProgress = ref(75)
const enduranceImprovement = ref(15)
const symptomImprovement = ref('-1级')

const symptomImproveClass = computed(() => 'improve-good')
const planStatusType = computed(() => weeklyProgress.value >= 80 ? 'success' : 'warning')
const planStatusText = computed(() => weeklyProgress.value >= 80 ? '进度良好' : '继续加油')

// 本周康复计划
const weeklyPlan = ref([
  { id: 1, name: '呼吸训练', frequency: '每日2次', progress: 80, completed: false, icon: 'WindPower' },
  { id: 2, name: '有氧运动', frequency: '每周5次', progress: 60, completed: false, icon: 'Bicycle' },
  { id: 3, name: '力量训练', frequency: '每周3次', progress: 100, completed: true, icon: 'Trophy' },
  { id: 4, name: '健康教育', frequency: '每周1次', progress: 100, completed: true, icon: 'Reading' }
])

// 呼吸训练统计
const pursedLipCount = ref(8)
const diaphragmaticCount = ref(6)

const muscleTrainingRecords = ref([
  { date: '2024-03-19', inspiratoryPressure: 35, expiratoryPressure: 40, duration: 15, note: '吸气肌力量提升' },
  { date: '2024-03-16', inspiratoryPressure: 32, expiratoryPressure: 38, duration: 15, note: '稳定训练' },
  { date: '2024-03-13', inspiratoryPressure: 30, expiratoryPressure: 36, duration: 12, note: '开始训练' }
])

// 运动训练
const aerobicExercises = ref([
  { id: 1, name: '步行训练', intensity: '中等强度', target: '30分钟/次', frequency: '5次/周', progress: 80 },
  { id: 2, name: '踏车训练', intensity: '低强度', target: '20分钟/次', frequency: '3次/周', progress: 60 }
])

const strengthExercises = ref([
  { id: 1, name: '上肢训练', intensity: '弹力带', sets: '3组×10次', frequency: '3次/周', progress: 100 },
  { id: 2, name: '下肢训练', intensity: '自重', sets: '3组×12次', frequency: '3次/周', progress: 70 }
])

// 效果评估
const assessmentRecords = ref([
  { date: '2024-03-19', sixMinWalk: 420, mmrc: 2, cat: 15, sgRq: 35 },
  { date: '2024-03-05', sixMinWalk: 380, mmrc: 2, cat: 18, sgRq: 40 },
  { date: '2024-02-19', sixMinWalk: 350, mmrc: 3, cat: 22, sgRq: 48 }
])

// 康复记录
const rehabRecords = ref([
  { date: '2024-03-19', type: '呼吸训练', duration: '20分钟', intensity: 2, symptomBefore: '轻度气促', symptomAfter: '症状改善', therapist: '李康复师', note: '完成缩唇呼吸和腹式呼吸' },
  { date: '2024-03-18', type: '有氧运动', duration: '30分钟', intensity: 2, symptomBefore: '无明显症状', symptomAfter: '轻度疲劳', therapist: '自练', note: '步行训练3000步' },
  { date: '2024-03-17', type: '力量训练', duration: '25分钟', intensity: 2, symptomBefore: '无明显症状', symptomAfter: '肌肉酸痛', therapist: '王康复师', note: '上肢弹力带训练' }
])

// 表单数据
const planForm = ref({
  duration: '8weeks',
  pursedLipTimes: 2,
  diaphragmaticTimes: 2,
  aerobicTypes: ['步行', '踏车'],
  exerciseFrequency: 5,
  exerciseDuration: 30,
  goals: ''
})

const formRules: FormRules = {
  duration: [{ required: true, message: '请选择康复周期', trigger: 'change' }]
}

// 初始化图表
function initChart() {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)

  const option: echarts.EChartsOption = {
    title: {
      text: '6分钟步行距离趋势',
      textStyle: { fontSize: 14, fontWeight: 500 }
    },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: assessmentRecords.value.map(r => r.date).reverse()
    },
    yAxis: {
      type: 'value',
      name: '距离(m)',
      min: 300,
      max: 500
    },
    series: [{
      name: '6分钟步行距离',
      type: 'line',
      data: assessmentRecords.value.map(r => r.sixMinWalk).reverse(),
      smooth: true,
      lineStyle: { color: '#409eff', width: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      },
      markLine: {
        data: [{ yAxis: 350, name: '基线', lineStyle: { color: '#e6a23c', type: 'dashed' } }]
      }
    }]
  }

  chartInstance.setOption(option)
}

// 事件处理
function handleCreatePlan() {
  planForm.value = {
    duration: '8weeks',
    pursedLipTimes: 2,
    diaphragmaticTimes: 2,
    aerobicTypes: ['步行', '踏车'],
    exerciseFrequency: 5,
    exerciseDuration: 30,
    goals: ''
  }
  showPlanDialog.value = true
}

async function handleRefresh() {
  loading.value = true
  try {
    if (props.recordId) {
      const data = await copdApi.getRespiratoryRehab(props.recordId)
      if (data) {
        // 更新数据
      }
    }
    ElMessage.success('数据已刷新')
  } catch (error) {
    console.error('刷新失败:', error)
    ElMessage.error('刷新失败')
  } finally {
    loading.value = false
  }
}

async function handleSubmitPlan() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      if (props.recordId) {
        await copdApi.createRespiratoryRehabPlan(props.recordId, planForm.value)
      }
      ElMessage.success('康复计划已创建')
      showPlanDialog.value = false
      handleRefresh()
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    } finally {
      submitting.value = false
    }
  })
}

function handleStartTraining() {
  ElMessage.info('开始呼吸训练（待实现）')
}

function handleAddAssessment() {
  ElMessage.info('添加康复评估（待实现）')
}

// 生命周期
onMounted(() => {
  nextTick(() => {
    initChart()
  })

  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
})
</script>

<style scoped lang="scss">
.respiratory-rehab {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rehab-header {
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

.overview-cards {
  .stat-card {
    text-align: center;

    :deep(.el-card__body) {
      padding: 16px;
    }

    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }

    .stat-value {
      font-size: 24px;
      font-weight: 600;
      color: #303133;

      &.stage-value { color: #409eff; }
      &.progress-value { color: #67c23a; }
      &.improve-value { color: #67c23a; }
    }

    .stat-desc {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.plan-card, .breathing-training-card, .exercise-card, .assessment-card, .records-card {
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

.plan-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;

  &.is-completed {
    background: #f0f9eb;
  }

  .plan-icon {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #409eff;
    color: white;
    border-radius: 50%;
  }

  .plan-content {
    flex: 1;

    .plan-name {
      font-size: 14px;
      font-weight: 500;
      margin-bottom: 4px;
    }

    .plan-frequency {
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }
  }
}

.training-content {
  .training-intro {
    margin-bottom: 16px;

    h4 {
      margin: 0 0 8px;
      font-size: 14px;
    }

    p {
      margin: 0;
      font-size: 13px;
      color: #606266;
    }
  }
}

.training-step {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;

  .step-number {
    width: 28px;
    height: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #409eff;
    color: white;
    border-radius: 50%;
    font-size: 14px;
    font-weight: 500;
    flex-shrink: 0;
  }

  .step-content {
    .step-title {
      font-weight: 500;
      margin-bottom: 4px;
    }

    .step-desc {
      font-size: 12px;
      color: #909399;
    }
  }
}

.training-stats {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  font-size: 13px;
  color: #606266;
}

.exercise-section {
  .section-title {
    font-size: 14px;
    font-weight: 500;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid #ebeef5;
  }

  .exercise-item {
    padding: 12px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 8px;

    .exercise-info {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;

      .exercise-name {
        font-weight: 500;
      }

      .exercise-intensity {
        font-size: 12px;
        color: #909399;
      }
    }

    .exercise-details {
      display: flex;
      gap: 16px;
      font-size: 12px;
      color: #606266;
      margin-bottom: 8px;
    }
  }
}

.assessment-chart {
  height: 250px;
}
</style>
