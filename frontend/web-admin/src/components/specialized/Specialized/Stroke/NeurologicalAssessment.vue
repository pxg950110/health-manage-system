<template>
  <div class="neurological-assessment">
    <div class="assessment-header">
      <h3>{{ title }}</h3>
      <div class="header-actions">
        <el-button type="primary" size="small" @click="handleAddAssessment">
          <el-icon><Plus /></el-icon>
          新建评估
        </el-button>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 当前状态概览 -->
    <el-alert
      :type="currentStatus.type"
      :title="currentStatus.title"
      :description="currentStatus.description"
      :closable="false"
      show-icon
      class="status-alert"
    />

    <!-- NIHSS评分面板 -->
    <el-card class="assessment-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><DataAnalysis /></el-icon>
            NIHSS评分
          </span>
          <el-tag :type="getNihssLevel(currentNihssScore).type" size="small">
            {{ getNihssLevel(currentNihssScore).label }} ({{ currentNihssScore }}分)
          </el-tag>
        </div>
      </template>
      
      <div class="nihss-details">
        <el-row :gutter="16">
          <el-col :span="12">
            <div class="score-item" v-for="item in nihssItems.slice(0, 6)" :key="item.code">
              <div class="score-label">{{ item.name }}</div>
              <div class="score-value">
                <el-rate
                  v-model="item.score"
                  :max="item.maxScore"
                  :allow-half="false"
                  :icons="[StarFilled, StarFilled, StarFilled]"
                  :void-icon="Star"
                  disabled
                />
                <span class="score-number">{{ item.score }}/{{ item.maxScore }}</span>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="score-item" v-for="item in nihssItems.slice(6)" :key="item.code">
              <div class="score-label">{{ item.name }}</div>
              <div class="score-value">
                <el-rate
                  v-model="item.score"
                  :max="item.maxScore"
                  :allow-half="false"
                  :icons="[StarFilled, StarFilled, StarFilled]"
                  :void-icon="Star"
                  disabled
                />
                <span class="score-number">{{ item.score }}/{{ item.maxScore }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- NIHSS趋势图 -->
      <div class="chart-container" ref="nihssChartRef"></div>
    </el-card>

    <!-- 功能评估 -->
    <el-card class="assessment-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><TrendCharts /></el-icon>
            功能评估
          </span>
        </div>
      </template>

      <el-row :gutter="16">
        <!-- mRS评分 -->
        <el-col :span="8">
          <div class="function-box">
            <div class="function-title">mRS评分（功能结局）</div>
            <div class="function-score" :class="getMrsLevel(mrsScore).class">
              {{ mrsScore }}
            </div>
            <div class="function-desc">{{ getMrsLevel(mrsScore).desc }}</div>
            <el-slider
              v-model="mrsScore"
              :min="0"
              :max="6"
              :step="1"
              :marks="mrsMarks"
              @change="handleMrsChange"
            />
          </div>
        </el-col>

        <!-- Barthel指数 -->
        <el-col :span="8">
          <div class="function-box">
            <div class="function-title">Barthel指数（日常生活能力）</div>
            <div class="function-score" :class="getBiLevel(biScore).class">
              {{ biScore }}
            </div>
            <div class="function-desc">{{ getBiLevel(biScore).desc }}</div>
            <el-progress
              :percentage="(biScore / 100) * 100"
              :color="getBiLevel(biScore).color"
              :stroke-width="12"
            />
          </div>
        </el-col>

        <!-- 意识状态 -->
        <el-col :span="8">
          <div class="function-box">
            <div class="function-title">GCS评分（意识状态）</div>
            <div class="function-score" :class="getGcsLevel(gcsScore).class">
              {{ gcsScore }}
            </div>
            <div class="function-desc">{{ getGcsLevel(gcsScore).desc }}</div>
            <div class="gcs-breakdown">
              <span>E: {{ gcsBreakdown.eye }}</span>
              <span>V: {{ gcsBreakdown.verbal }}</span>
              <span>M: {{ gcsBreakdown.motor }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 认知功能评估 -->
    <el-card class="assessment-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Cpu /></el-icon>
            认知功能评估（MoCA）
          </span>
          <el-tag :type="getMocaLevel(mocaScore).type" size="small">
            {{ getMocaLevel(mocaScore).label }}
          </el-tag>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col :span="16">
          <div class="moca-items">
            <div class="moca-item" v-for="item in mocaItems" :key="item.code">
              <span class="moca-label">{{ item.name }}</span>
              <el-progress
                :percentage="(item.score / item.maxScore) * 100"
                :color="item.score >= item.maxScore * 0.6 ? '#67c23a' : '#f56c6c'"
                :stroke-width="8"
                :show-text="false"
              />
              <span class="moca-score">{{ item.score }}/{{ item.maxScore }}</span>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="moca-summary">
            <div class="summary-score">
              <span class="score-value">{{ mocaScore }}</span>
              <span class="score-unit">/ 30</span>
            </div>
            <div class="summary-note">
              <el-icon><InfoFilled /></el-icon>
              <span>≥26分为正常（受教育年限≤12年加1分）</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 评估历史记录 -->
    <el-card class="assessment-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Clock /></el-icon>
            评估历史
          </span>
        </div>
      </template>

      <el-table :data="assessmentHistory" stripe style="width: 100%" size="small">
        <el-table-column prop="assessmentDate" label="评估日期" width="120" />
        <el-table-column prop="assessorName" label="评估人" width="100" />
        <el-table-column prop="nihssScore" label="NIHSS" width="80">
          <template #default="{ row }">
            <el-tag :type="getNihssLevel(row.nihssScore).type" size="small">
              {{ row.nihssScore }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="mrsScore" label="mRS" width="70">
          <template #default="{ row }">
            <el-tag :type="getMrsLevel(row.mrsScore).type" size="small">
              {{ row.mrsScore }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="biScore" label="BI" width="70">
          <template #default="{ row }">
            <el-tag :type="getBiLevel(row.biScore).type" size="small">
              {{ row.biScore }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gcsScore" label="GCS" width="70" />
        <el-table-column prop="mocaScore" label="MoCA" width="70" />
        <el-table-column prop="conclusion" label="评估结论" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新建评估对话框 -->
    <el-dialog
      v-model="showAssessmentDialog"
      title="新建神经功能评估"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form :model="assessmentForm" label-width="120px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="评估日期" required>
              <el-date-picker
                v-model="assessmentForm.assessmentDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评估人">
              <el-input v-model="assessmentForm.assessorName" placeholder="评估人姓名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">NIHSS评分</el-divider>
        
        <el-row :gutter="16">
          <el-col :span="12" v-for="item in assessmentForm.nihssItems" :key="item.code">
            <el-form-item :label="item.name">
              <el-input-number
                v-model="item.score"
                :min="0"
                :max="item.maxScore"
                :step="1"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">功能评估</el-divider>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="mRS评分">
              <el-input-number v-model="assessmentForm.mrsScore" :min="0" :max="6" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="Barthel指数">
              <el-input-number v-model="assessmentForm.biScore" :min="0" :max="100" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="GCS评分">
              <el-input-number v-model="assessmentForm.gcsScore" :min="3" :max="15" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">认知功能评估</el-divider>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="MoCA总分">
              <el-input-number v-model="assessmentForm.mocaScore" :min="0" :max="30" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="评估结论">
          <el-input
            v-model="assessmentForm.conclusion"
            type="textarea"
            :rows="3"
            placeholder="请输入评估结论"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showAssessmentDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAssessment" :loading="submitting">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { Plus, Refresh, DataAnalysis, TrendCharts, Cpu, Clock, InfoFilled, StarFilled, Star } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { strokeApi } from '@/api/stroke'
import type { ECharts } from 'echarts'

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
const title = ref('神经功能评估')
const showAssessmentDialog = ref(false)
const submitting = ref(false)
const nihssChartRef = ref<HTMLElement>()
let nihssChart: ECharts | null = null

// NIHSS评分项目
interface NihssItem {
  code: string
  name: string
  score: number
  maxScore: number
}

const nihssItems = ref<NihssItem[]>([
  { code: '1a', name: '意识水平', score: 0, maxScore: 3 },
  { code: '1b', name: '水平提问', score: 0, maxScore: 2 },
  { code: '1c', name: '水平指令', score: 0, maxScore: 2 },
  { code: '2', name: '凝视', score: 0, maxScore: 2 },
  { code: '3', name: '视野', score: 0, maxScore: 3 },
  { code: '4', name: '面瘫', score: 0, maxScore: 3 },
  { code: '5a', name: '左上肢运动', score: 0, maxScore: 4 },
  { code: '5b', name: '右上肢运动', score: 0, maxScore: 4 },
  { code: '6a', name: '左下肢运动', score: 0, maxScore: 4 },
  { code: '6b', name: '右下肢运动', score: 0, maxScore: 4 },
  { code: '7', name: '肢体共济失调', score: 0, maxScore: 2 },
  { code: '8', name: '感觉', score: 0, maxScore: 2 },
  { code: '9', name: '语言', score: 0, maxScore: 3 },
  { code: '10', name: '构音障碍', score: 0, maxScore: 2 },
  { code: '11', name: '忽视', score: 0, maxScore: 2 }
])

// 当前NIHSS总分
const currentNihssScore = computed(() => {
  return nihssItems.value.reduce((sum, item) => sum + item.score, 0)
})

// mRS评分
const mrsScore = ref(2)
const mrsMarks = {
  0: '0',
  1: '1',
  2: '2',
  3: '3',
  4: '4',
  5: '5',
  6: '6'
}

// Barthel指数
const biScore = ref(75)

// GCS评分
const gcsScore = ref(15)
const gcsBreakdown = ref({
  eye: 4,
  verbal: 5,
  motor: 6
})

// MoCA评分项目
interface MocaItem {
  code: string
  name: string
  score: number
  maxScore: number
}

const mocaItems = ref<MocaItem[]>([
  { code: 'visuospatial', name: '视空间与执行功能', score: 4, maxScore: 5 },
  { code: 'naming', name: '命名', score: 3, maxScore: 3 },
  { code: 'attention', name: '注意', score: 5, maxScore: 6 },
  { code: 'language', name: '语言', score: 2, maxScore: 3 },
  { code: 'abstraction', name: '抽象', score: 1, maxScore: 2 },
  { code: 'delayed_recall', name: '延迟回忆', score: 3, maxScore: 5 },
  { code: 'orientation', name: '定向力', score: 6, maxScore: 6 }
])

const mocaScore = computed(() => {
  return mocaItems.value.reduce((sum, item) => sum + item.score, 0)
})

// 评估历史记录
const assessmentHistory = ref([
  {
    id: 1,
    assessmentDate: '2024-03-19',
    assessorName: '王医生',
    nihssScore: 8,
    mrsScore: 2,
    biScore: 75,
    gcsScore: 15,
    mocaScore: 24,
    conclusion: '中度神经功能缺损，日常生活需要部分帮助'
  },
  {
    id: 2,
    assessmentDate: '2024-03-12',
    assessorName: '王医生',
    nihssScore: 12,
    mrsScore: 3,
    biScore: 60,
    gcsScore: 14,
    mocaScore: 20,
    conclusion: '中重度神经功能缺损，康复训练中'
  },
  {
    id: 3,
    assessmentDate: '2024-03-05',
    assessorName: '李医生',
    nihssScore: 16,
    mrsScore: 4,
    biScore: 40,
    gcsScore: 13,
    mocaScore: 16,
    conclusion: '重度神经功能缺损，急性期治疗'
  }
])

// 评估表单
const assessmentForm = ref({
  assessmentDate: new Date(),
  assessorName: '',
  nihssItems: nihssItems.value.map(item => ({ ...item })),
  mrsScore: 0,
  biScore: 0,
  gcsScore: 15,
  mocaScore: 0,
  conclusion: ''
})

// 当前状态
const currentStatus = computed(() => {
  const nihss = currentNihssScore.value
  if (nihss <= 4) {
    return {
      type: 'success' as const,
      title: '神经功能状态良好',
      description: `当前NIHSS评分 ${nihss} 分，轻度神经功能缺损，继续康复训练`
    }
  } else if (nihss <= 15) {
    return {
      type: 'warning' as const,
      title: '神经功能状态一般',
      description: `当前NIHSS评分 ${nihss} 分，中度神经功能缺损，建议加强康复`
    }
  } else {
    return {
      type: 'error' as const,
      title: '神经功能状态较差',
      description: `当前NIHSS评分 ${nihss} 分，重度神经功能缺损，需密切监护`
    }
  }
})

// NIHSS等级判断
function getNihssLevel(score: number) {
  if (score <= 4) return { type: 'success' as const, label: '轻度' }
  if (score <= 15) return { type: 'warning' as const, label: '中度' }
  if (score <= 20) return { type: 'danger' as const, label: '中重度' }
  return { type: 'danger' as const, label: '重度' }
}

// mRS等级判断
function getMrsLevel(score: number) {
  if (score === 0) return { type: 'success' as const, class: 'level-success', desc: '完全无症状' }
  if (score === 1) return { type: 'success' as const, class: 'level-success', desc: '尽管有症状，但无明显功能障碍' }
  if (score === 2) return { type: 'warning' as const, class: 'level-warning', desc: '轻度残疾，不需帮助可自理' }
  if (score === 3) return { type: 'warning' as const, class: 'level-warning', desc: '中度残疾，需部分帮助' }
  if (score === 4) return { type: 'danger' as const, class: 'level-danger', desc: '重度残疾，不能独立行走' }
  if (score === 5) return { type: 'danger' as const, class: 'level-danger', desc: '严重残疾，卧床不起' }
  return { type: 'info' as const, class: 'level-info', desc: '死亡' }
}

// Barthel指数等级判断
function getBiLevel(score: number) {
  if (score >= 95) return { type: 'success' as const, class: 'level-success', desc: '独立', color: '#67c23a' }
  if (score >= 60) return { type: 'warning' as const, class: 'level-warning', desc: '轻度依赖', color: '#e6a23c' }
  if (score >= 40) return { type: 'warning' as const, class: 'level-warning', desc: '中度依赖', color: '#f56c6c' }
  return { type: 'danger' as const, class: 'level-danger', desc: '重度依赖', color: '#f56c6c' }
}

// GCS等级判断
function getGcsLevel(score: number) {
  if (score >= 13) return { type: 'success' as const, class: 'level-success', desc: '意识清楚' }
  if (score >= 9) return { type: 'warning' as const, class: 'level-warning', desc: '中度意识障碍' }
  return { type: 'danger' as const, class: 'level-danger', desc: '重度意识障碍' }
}

// MoCA等级判断
function getMocaLevel(score: number) {
  if (score >= 26) return { type: 'success' as const, label: '认知正常' }
  if (score >= 18) return { type: 'warning' as const, label: '轻度认知障碍' }
  return { type: 'danger' as const, label: '认知障碍' }
}

// mRS变化处理
function handleMrsChange(value: number) {
  console.log('[NeurologicalAssessment] mRS changed:', value)
}

// 初始化NIHSS趋势图
function initNihssChart() {
  if (!nihssChartRef.value) return
  
  nihssChart = echarts.init(nihssChartRef.value)
  
  const option = {
    title: {
      text: 'NIHSS评分趋势',
      textStyle: {
        fontSize: 14,
        fontWeight: 500
      }
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: ['03-05', '03-08', '03-12', '03-15', '03-19']
    },
    yAxis: {
      type: 'value',
      name: '分数',
      min: 0,
      max: 42
    },
    series: [
      {
        name: 'NIHSS评分',
        type: 'line',
        data: [16, 14, 12, 10, 8],
        smooth: true,
        lineStyle: {
          color: '#409eff',
          width: 2
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        markLine: {
          data: [
            { yAxis: 4, name: '轻度', lineStyle: { color: '#67c23a' } },
            { yAxis: 15, name: '中度', lineStyle: { color: '#e6a23c' } },
            { yAxis: 20, name: '中重度', lineStyle: { color: '#f56c6c' } }
          ],
          label: {
            show: true,
            position: 'end'
          }
        }
      }
    ]
  }
  
  nihssChart.setOption(option)
}

// 添加评估
function handleAddAssessment() {
  // 重置表单
  assessmentForm.value = {
    assessmentDate: new Date(),
    assessorName: '',
    nihssItems: nihssItems.value.map(item => ({ ...item, score: 0 })),
    mrsScore: 0,
    biScore: 0,
    gcsScore: 15,
    mocaScore: 0,
    conclusion: ''
  }
  showAssessmentDialog.value = true
}

// 刷新数据
async function handleRefresh() {
  console.log('[NeurologicalAssessment] 刷新数据')
  if (props.recordId) {
    try {
      const data = await strokeApi.getNeurologicalAssessment(props.recordId)
      // 更新组件数据
      if (data) {
        nihssItems.value = data.nihssItems || nihssItems.value
        mrsScore.value = data.mrsScore || 0
        biScore.value = data.biScore || 0
        gcsScore.value = data.gcsScore || 15
        gcsBreakdown.value = data.gcsBreakdown || gcsBreakdown.value
        mocaItems.value = data.mocaItems || mocaItems.value
      }
      ElMessage.success('数据已刷新')
    } catch (error) {
      console.error('[NeurologicalAssessment] 刷新失败:', error)
      ElMessage.error('刷新失败')
    }
  } else {
    ElMessage.info('使用模拟数据')
  }
}

// 提交评估
async function handleSubmitAssessment() {
  if (!assessmentForm.value.assessmentDate) {
    ElMessage.warning('请选择评估日期')
    return
  }

  submitting.value = true
  try {
    const nihssTotal = assessmentForm.value.nihssItems.reduce((sum, item) => sum + item.score, 0)
    const payload = {
      recordId: props.recordId,
      assessmentDate: assessmentForm.value.assessmentDate,
      assessorName: assessmentForm.value.assessorName,
      nihssItems: assessmentForm.value.nihssItems,
      nihssScore: nihssTotal,
      mrsScore: assessmentForm.value.mrsScore,
      biScore: assessmentForm.value.biScore,
      gcsScore: assessmentForm.value.gcsScore,
      mocaScore: assessmentForm.value.mocaScore,
      conclusion: assessmentForm.value.conclusion
    }

    if (props.recordId) {
      await strokeApi.createNeurologicalAssessment(props.recordId, payload)
    }

    ElMessage.success('评估记录已保存')
    showAssessmentDialog.value = false
    
    // 刷新数据
    handleRefresh()
  } catch (error) {
    console.error('[NeurologicalAssessment] 提交失败:', error)
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

// 查看详情
function handleViewDetail(row: any) {
  console.log('[NeurologicalAssessment] 查看详情:', row)
  ElMessage.info('打开评估详情（待实现）')
}

// 监听props变化
watch(() => props.recordId, (newId) => {
  if (newId) {
    handleRefresh()
  }
}, { immediate: true })

// 组件挂载
onMounted(() => {
  nextTick(() => {
    initNihssChart()
  })
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    nihssChart?.resize()
  })
})
</script>

<style scoped lang="scss">
.neurological-assessment {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.assessment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  h3 {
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

.status-alert {
  margin-bottom: 0;
}

.assessment-card {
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

.nihss-details {
  .score-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 0;
    border-bottom: 1px solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }

    .score-label {
      font-size: 13px;
      color: #606266;
    }

    .score-value {
      display: flex;
      align-items: center;
      gap: 8px;

      .score-number {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

.chart-container {
  height: 250px;
  margin-top: 16px;
}

.function-box {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  text-align: center;

  .function-title {
    font-size: 13px;
    color: #606266;
    margin-bottom: 12px;
  }

  .function-score {
    font-size: 36px;
    font-weight: 600;
    margin-bottom: 8px;

    &.level-success {
      color: #67c23a;
    }

    &.level-warning {
      color: #e6a23c;
    }

    &.level-danger {
      color: #f56c6c;
    }
  }

  .function-desc {
    font-size: 12px;
    color: #909399;
    margin-bottom: 12px;
  }

  .gcs-breakdown {
    display: flex;
    justify-content: center;
    gap: 16px;
    font-size: 12px;
    color: #909399;
  }
}

.moca-items {
  .moca-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 8px 0;

    .moca-label {
      width: 120px;
      font-size: 13px;
      color: #606266;
    }

    .el-progress {
      flex: 1;
    }

    .moca-score {
      width: 50px;
      text-align: right;
      font-size: 12px;
      color: #909399;
    }
  }
}

.moca-summary {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;

  .summary-score {
    margin-bottom: 16px;

    .score-value {
      font-size: 48px;
      font-weight: 600;
      color: #409eff;
    }

    .score-unit {
      font-size: 16px;
      color: #909399;
    }
  }

  .summary-note {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: #909399;
  }
}
</style>
