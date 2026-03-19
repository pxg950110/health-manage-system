<template>
  <div class="cardiovascular-risk">
    <!-- 页面标题 -->
    <el-card class="header-card">
      <div class="header-content">
        <div class="title-section">
          <el-icon class="icon"><DataAnalysis /></el-icon>
          <h2>心血管风险评估</h2>
        </div>
        <p class="description">基于中国心血管病预防指南的风险评估模型</p>
      </div>
    </el-card>

    <!-- 步骤条 -->
    <el-card class="steps-card">
      <el-steps :active="currentStep" align-center finish-status="success">
        <el-step title="基本信息" description="年龄、性别等" />
        <el-step title="生活方式" description="吸烟、疾病史" />
        <el-step title="生理指标" description="血压、血脂等" />
        <el-step title="评估结果" description="风险分析" />
      </el-steps>
    </el-card>

    <!-- 步骤内容 -->
    <div class="step-content">
      <!-- 步骤1：基本信息 -->
      <el-card v-show="currentStep === 0" class="form-card">
        <template #header>
          <div class="card-header">
            <span class="header-title">基本信息</span>
            <el-tag type="info" size="small">步骤 1/4</el-tag>
          </div>
        </template>

        <el-form
          ref="step1FormRef"
          :model="formData"
          :rules="step1Rules"
          label-width="120px"
          class="risk-form"
        >
          <el-row :gutter="20">
            <!-- 年龄 -->
            <el-col :xs="24" :sm="12">
              <el-form-item label="年龄" prop="age">
                <el-input-number
                  v-model="formData.age"
                  :min="20"
                  :max="100"
                  :step="1"
                  placeholder="20-100"
                  style="width: 100%"
                />
                <span class="unit">岁</span>
              </el-form-item>
            </el-col>

            <!-- 性别 -->
            <el-col :xs="24" :sm="12">
              <el-form-item label="性别" prop="gender">
                <el-radio-group v-model="formData.gender">
                  <el-radio value="male">男</el-radio>
                  <el-radio value="female">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>

        <div class="step-actions">
          <el-button type="primary" @click="nextStep(1)">
            下一步
            <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
      </el-card>

      <!-- 步骤2：生活方式 -->
      <el-card v-show="currentStep === 1" class="form-card">
        <template #header>
          <div class="card-header">
            <span class="header-title">生活方式与疾病史</span>
            <el-tag type="info" size="small">步骤 2/4</el-tag>
          </div>
        </template>

        <el-form
          ref="step2FormRef"
          :model="formData"
          :rules="step2Rules"
          label-width="120px"
          class="risk-form"
        >
          <el-row :gutter="20">
            <!-- 吸烟 -->
            <el-col :xs="24" :sm="12">
              <el-form-item label="是否吸烟" prop="smoking">
                <el-radio-group v-model="formData.smoking">
                  <el-radio :value="true">是</el-radio>
                  <el-radio :value="false">否</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>

            <!-- 糖尿病 -->
            <el-col :xs="24" :sm="12">
              <el-form-item label="是否患糖尿病" prop="diabetes">
                <el-radio-group v-model="formData.diabetes">
                  <el-radio :value="true">是</el-radio>
                  <el-radio :value="false">否</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>

            <!-- 已患CVD -->
            <el-col :xs="24" :sm="12">
              <el-form-item label="已患心血管疾病" prop="hasCVD">
                <el-radio-group v-model="formData.hasCVD">
                  <el-radio :value="true">是</el-radio>
                  <el-radio :value="false">否</el-radio>
                </el-radio-group>
                <el-tooltip content="如冠心病、脑卒中、外周动脉疾病等" placement="top">
                  <el-icon class="info-icon"><InfoFilled /></el-icon>
                </el-tooltip>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>

        <div class="step-actions">
          <el-button @click="prevStep(0)">
            <el-icon class="el-icon--left"><ArrowLeft /></el-icon>
            上一步
          </el-button>
          <el-button type="primary" @click="nextStep(2)">
            下一步
            <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
      </el-card>

      <!-- 步骤3：生理指标 -->
      <el-card v-show="currentStep === 2" class="form-card">
        <template #header>
          <div class="card-header">
            <span class="header-title">生理指标</span>
            <el-tag type="info" size="small">步骤 3/4</el-tag>
          </div>
        </template>

        <el-form
          ref="step3FormRef"
          :model="formData"
          :rules="step3Rules"
          label-width="120px"
          class="risk-form"
        >
          <el-row :gutter="20">
            <!-- 收缩压 -->
            <el-col :xs="24" :sm="12">
              <el-form-item label="收缩压" prop="systolicPressure">
                <el-input-number
                  v-model="formData.systolicPressure"
                  :min="90"
                  :max="250"
                  :step="1"
                  placeholder="90-250"
                  style="width: 100%"
                />
                <span class="unit">mmHg</span>
              </el-form-item>
            </el-col>

            <!-- 总胆固醇 -->
            <el-col :xs="24" :sm="12">
              <el-form-item label="总胆固醇" prop="totalCholesterol">
                <el-input-number
                  v-model="formData.totalCholesterol"
                  :min="2.0"
                  :max="15.0"
                  :step="0.1"
                  :precision="1"
                  placeholder="2.0-15.0"
                  style="width: 100%"
                />
                <span class="unit">mmol/L</span>
              </el-form-item>
            </el-col>

            <!-- HDL胆固醇 -->
            <el-col :xs="24" :sm="12">
              <el-form-item label="HDL胆固醇" prop="hdlCholesterol">
                <el-input-number
                  v-model="formData.hdlCholesterol"
                  :min="0.5"
                  :max="3.0"
                  :step="0.1"
                  :precision="1"
                  placeholder="0.5-3.0"
                  style="width: 100%"
                />
                <span class="unit">mmol/L</span>
                <el-tooltip content="高密度脂蛋白胆固醇，'好'胆固醇" placement="top">
                  <el-icon class="info-icon"><InfoFilled /></el-icon>
                </el-tooltip>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>

        <div class="step-actions">
          <el-button @click="prevStep(1)">
            <el-icon class="el-icon--left"><ArrowLeft /></el-icon>
            上一步
          </el-button>
          <el-button type="primary" @click="performAssessment" :loading="assessing">
            开始评估
            <el-icon class="el-icon--right"><DataAnalysis /></el-icon>
          </el-button>
        </div>
      </el-card>

      <!-- 步骤4：评估结果 -->
      <div v-show="currentStep === 3" class="result-container">
        <!-- 风险概览卡片 -->
        <el-card class="risk-overview-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">风险概览</span>
              <el-button 
                type="primary" 
                size="small" 
                @click="resetAssessment"
                :icon="RefreshRight"
              >
                重新评估
              </el-button>
            </div>
          </template>

          <el-row :gutter="20">
            <!-- 风险仪表盘 -->
            <el-col :xs="24" :md="12">
              <div class="risk-dashboard">
                <div class="dashboard-title">10年心血管风险</div>
                <div class="risk-gauge">
                  <el-progress
                    type="dashboard"
                    :percentage="assessment!.tenYearRisk"
                    :color="getRiskColor(assessment!.riskLevel)"
                    :width="180"
                  >
                    <template #default>
                      <div class="gauge-content">
                        <div class="risk-value">{{ assessment!.tenYearRisk }}%</div>
                        <div class="risk-level">{{ getRiskLevelLabel(assessment!.riskLevel) }}</div>
                      </div>
                    </template>
                  </el-progress>
                </div>
                <div class="risk-score">
                  <span class="label">风险评分：</span>
                  <span class="value">{{ assessment!.riskScore }}</span>
                </div>
              </div>
            </el-col>

            <!-- 风险描述 -->
            <el-col :xs="24" :md="12">
              <div class="risk-description">
                <el-alert
                  :title="getRiskLevelLabel(assessment!.riskLevel)"
                  :type="getAlertType(assessment!.riskLevel)"
                  :closable="false"
                  show-icon
                >
                  <template #default>
                    <p>{{ getRiskLevelDescription(assessment!.riskLevel) }}</p>
                  </template>
                </el-alert>

                <div class="risk-legend">
                  <div class="legend-title">风险分层标准：</div>
                  <div class="legend-items">
                    <div class="legend-item">
                      <span class="color-dot low"></span>
                      <span>低危：<5%</span>
                    </div>
                    <div class="legend-item">
                      <span class="color-dot moderate"></span>
                      <span>中危：5-9%</span>
                    </div>
                    <div class="legend-item">
                      <span class="color-dot high"></span>
                      <span>高危：10-19%</span>
                    </div>
                    <div class="legend-item">
                      <span class="color-dot very-high"></span>
                      <span>很高危：≥20%</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <!-- 风险因素分析 -->
        <el-card class="factors-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">风险因素分析</span>
            </div>
          </template>

          <el-row :gutter="20">
            <!-- 雷达图 -->
            <el-col :xs="24" :md="12">
              <div class="radar-chart" ref="radarChartRef"></div>
            </el-col>

            <!-- 因素列表 -->
            <el-col :xs="24" :md="12">
              <div class="factors-list">
                <div
                  v-for="factor in assessment!.riskFactors"
                  :key="factor.factor"
                  class="factor-item"
                  :class="{ abnormal: factor.isAbnormal }"
                >
                  <div class="factor-header">
                    <span class="factor-name">{{ factor.factor }}</span>
                    <el-tag
                      :type="getSeverityType(factor.severity)"
                      size="small"
                    >
                      {{ factor.value }}
                    </el-tag>
                  </div>
                  <div class="factor-detail">
                    <span class="normal-range">正常范围：{{ factor.normalRange }}</span>
                    <span class="factor-score" v-if="factor.score > 0">
                      +{{ factor.score }}分
                    </span>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>

        <!-- 干预建议 -->
        <el-card class="recommendations-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">个性化干预建议</span>
              <el-tag type="info" size="small">
                共{{ assessment!.recommendations.length }}条建议
              </el-tag>
            </div>
          </template>

          <div class="recommendations-list">
            <div
              v-for="(rec, index) in assessment!.recommendations"
              :key="index"
              class="recommendation-item"
            >
              <div class="recommendation-header">
                <div class="category-badge" :class="rec.category">
                  <el-icon>
                    <component :is="getCategoryIcon(rec.category)" />
                  </el-icon>
                  <span>{{ getCategoryLabel(rec.category) }}</span>
                </div>
                <el-tag
                  :type="getPriorityType(rec.priority)"
                  size="small"
                >
                  {{ getPriorityLabel(rec.priority) }}
                </el-tag>
              </div>
              <div class="recommendation-content">
                <h4>{{ rec.title }}</h4>
                <p>{{ rec.content }}</p>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  DataAnalysis,
  ArrowRight,
  ArrowLeft,
  InfoFilled,
  RefreshRight,
  TrendCharts,
  DocumentChecked,
  Timer,
  User
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  assessCardiovascularRisk,
  getRiskLevelDescription,
  RiskLevel,
  RiskLevelLabels,
  RiskLevelColors,
  type RiskFactors,
  type RiskAssessment
} from '@/utils/risk-calculator'

// 表单数据
const formData = reactive<RiskFactors>({
  age: 45,
  gender: 'male',
  smoking: false,
  diabetes: false,
  totalCholesterol: 5.0,
  hdlCholesterol: 1.2,
  systolicPressure: 120,
  hasCVD: false
})

// 当前步骤
const currentStep = ref(0)

// 评估结果
const assessment = ref<RiskAssessment | null>(null)

// 加载状态
const assessing = ref(false)

// 表单引用
const step1FormRef = ref()
const step2FormRef = ref()
const step3FormRef = ref()

// 雷达图引用
const radarChartRef = ref<HTMLElement>()
let radarChart: echarts.ECharts | null = null

// 步骤1验证规则
const step1Rules = {
  age: [
    { required: true, message: '请输入年龄', trigger: 'blur' },
    { type: 'number', min: 20, max: 100, message: '年龄应在20-100岁之间', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ]
}

// 步骤2验证规则
const step2Rules = {
  smoking: [
    { required: true, message: '请选择是否吸烟', trigger: 'change' }
  ],
  diabetes: [
    { required: true, message: '请选择是否患糖尿病', trigger: 'change' }
  ],
  hasCVD: [
    { required: true, message: '请选择是否已患心血管疾病', trigger: 'change' }
  ]
}

// 步骤3验证规则
const step3Rules = {
  systolicPressure: [
    { required: true, message: '请输入收缩压', trigger: 'blur' },
    { type: 'number', min: 90, max: 250, message: '收缩压应在90-250mmHg之间', trigger: 'blur' }
  ],
  totalCholesterol: [
    { required: true, message: '请输入总胆固醇', trigger: 'blur' },
    { type: 'number', min: 2.0, max: 15.0, message: '总胆固醇应在2.0-15.0mmol/L之间', trigger: 'blur' }
  ],
  hdlCholesterol: [
    { required: true, message: '请输入HDL胆固醇', trigger: 'blur' },
    { type: 'number', min: 0.5, max: 3.0, message: 'HDL胆固醇应在0.5-3.0mmol/L之间', trigger: 'blur' }
  ]
}

// 下一步
async function nextStep(step: number) {
  let formRef = null
  if (currentStep.value === 0) formRef = step1FormRef.value
  if (currentStep.value === 1) formRef = step2FormRef.value
  if (currentStep.value === 2) formRef = step3FormRef.value

  if (formRef) {
    try {
      await formRef.validate()
      currentStep.value = step
    } catch (error) {
      ElMessage.warning('请完善必填信息')
    }
  }
}

// 上一步
function prevStep(step: number) {
  currentStep.value = step
}

// 执行评估
async function performAssessment() {
  try {
    await step3FormRef.value.validate()
    assessing.value = true

    // 模拟评估过程
    await new Promise(resolve => setTimeout(resolve, 1000))

    // 执行风险评估
    assessment.value = assessCardiovascularRisk(formData)
    currentStep.value = 3

    // 渲染雷达图
    await nextTick()
    renderRadarChart()

    ElMessage.success('评估完成')
  } catch (error) {
    ElMessage.warning('请完善必填信息')
  } finally {
    assessing.value = false
  }
}

// 重置评估
function resetAssessment() {
  currentStep.value = 0
  assessment.value = null
  formData.age = 45
  formData.gender = 'male'
  formData.smoking = false
  formData.diabetes = false
  formData.totalCholesterol = 5.0
  formData.hdlCholesterol = 1.2
  formData.systolicPressure = 120
  formData.hasCVD = false
}

// 获取风险等级标签
function getRiskLevelLabel(level: RiskLevel): string {
  return RiskLevelLabels[level]
}

// 获取风险颜色
function getRiskColor(level: RiskLevel): string {
  return RiskLevelColors[level]
}

// 获取警告类型
function getAlertType(level: RiskLevel): 'success' | 'warning' | 'danger' | 'info' {
  const types = {
    [RiskLevel.LOW]: 'success',
    [RiskLevel.MODERATE]: 'warning',
    [RiskLevel.HIGH]: 'warning',
    [RiskLevel.VERY_HIGH]: 'danger'
  }
  return types[level]
}

// 获取严重程度类型
function getSeverityType(severity: string): 'success' | 'warning' | 'danger' | 'info' {
  const types = {
    normal: 'success',
    mild: 'info',
    moderate: 'warning',
    severe: 'danger'
  }
  return types[severity as keyof typeof types] || 'info'
}

// 获取类别图标
function getCategoryIcon(category: string) {
  const icons = {
    lifestyle: TrendCharts,
    medication: DocumentChecked,
    monitoring: Timer,
    specialist: User
  }
  return icons[category as keyof typeof icons] || DocumentChecked
}

// 获取类别标签
function getCategoryLabel(category: string): string {
  const labels = {
    lifestyle: '生活方式',
    medication: '药物治疗',
    monitoring: '监测随访',
    specialist: '专科就诊'
  }
  return labels[category as keyof typeof labels] || category
}

// 获取优先级类型
function getPriorityType(priority: string): 'danger' | 'warning' | 'info' {
  const types = {
    high: 'danger',
    medium: 'warning',
    low: 'info'
  }
  return types[priority as keyof typeof types] || 'info'
}

// 获取优先级标签
function getPriorityLabel(priority: string): string {
  const labels = {
    high: '高优先级',
    medium: '中优先级',
    low: '低优先级'
  }
  return labels[priority as keyof typeof labels] || priority
}

// 渲染雷达图
function renderRadarChart() {
  if (!radarChartRef.value || !assessment.value) return

  if (radarChart) {
    radarChart.dispose()
  }

  radarChart = echarts.init(radarChartRef.value)

  const indicators = assessment.value.riskFactors.map(factor => ({
    name: factor.factor,
    max: 5
  }))

  const values = assessment.value.riskFactors.map(factor => factor.score)

  const option = {
    title: {
      text: '风险因素雷达图',
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    tooltip: {
      trigger: 'item'
    },
    radar: {
      indicator: indicators,
      shape: 'polygon',
      splitNumber: 5,
      axisName: {
        color: '#666',
        fontSize: 12
      },
      splitLine: {
        lineStyle: {
          color: '#ddd'
        }
      },
      splitArea: {
        show: true,
        areaStyle: {
          color: ['rgba(64, 158, 255, 0.1)', 'rgba(64, 158, 255, 0.05)']
        }
      },
      axisLine: {
        lineStyle: {
          color: '#999'
        }
      }
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: values,
            name: '风险评分',
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: {
              width: 2,
              color: '#409eff'
            },
            areaStyle: {
              color: 'rgba(64, 158, 255, 0.3)'
            },
            itemStyle: {
              color: '#409eff'
            }
          }
        ]
      }
    ]
  }

  radarChart.setOption(option)

  // 响应窗口大小变化
  window.addEventListener('resize', () => {
    radarChart?.resize()
  })
}

onMounted(() => {
  // 初始化
})
</script>

<style scoped lang="scss">
.cardiovascular-risk {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;

  .header-card {
    margin-bottom: 20px;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

    .header-content {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px 0;

      .title-section {
        display: flex;
        align-items: center;
        gap: 12px;

        .icon {
          font-size: 36px;
          color: #409eff;
        }

        h2 {
          margin: 0;
          font-size: 28px;
          color: #303133;
        }
      }

      .description {
        margin: 12px 0 0;
        font-size: 14px;
        color: #909399;
      }
    }
  }

  .steps-card {
    margin-bottom: 20px;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    padding: 30px 20px;
  }

  .step-content {
    .form-card {
      margin-bottom: 20px;
      border-radius: 12px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .header-title {
          font-size: 18px;
          font-weight: bold;
          color: #303133;
        }
      }

      .risk-form {
        padding: 20px 0;

        :deep(.el-form-item) {
          margin-bottom: 24px;

          .el-form-item__label {
            font-weight: 500;
            color: #606266;
          }
        }

        .unit {
          margin-left: 10px;
          color: #909399;
          font-size: 14px;
        }

        .info-icon {
          margin-left: 8px;
          color: #909399;
          cursor: help;
          font-size: 16px;

          &:hover {
            color: #409eff;
          }
        }
      }

      .step-actions {
        display: flex;
        justify-content: center;
        gap: 20px;
        padding-top: 20px;
        border-top: 1px solid #ebeef5;
      }
    }
  }

  .result-container {
    .risk-overview-card,
    .factors-card,
    .recommendations-card {
      margin-bottom: 20px;
      border-radius: 12px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .header-title {
          font-size: 18px;
          font-weight: bold;
          color: #303133;
        }
      }
    }

    .risk-dashboard {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 30px 20px;

      .dashboard-title {
        font-size: 16px;
        color: #606266;
        margin-bottom: 20px;
      }

      .risk-gauge {
        .gauge-content {
          text-align: center;

          .risk-value {
            font-size: 32px;
            font-weight: bold;
            color: #303133;
          }

          .risk-level {
            font-size: 14px;
            color: #909399;
            margin-top: 8px;
          }
        }
      }

      .risk-score {
        margin-top: 20px;
        font-size: 14px;
        color: #606266;

        .label {
          color: #909399;
        }

        .value {
          font-size: 18px;
          font-weight: bold;
          color: #409eff;
          margin-left: 8px;
        }
      }
    }

    .risk-description {
      padding: 20px 0;

      .el-alert {
        margin-bottom: 20px;

        p {
          margin: 10px 0 0;
          line-height: 1.6;
        }
      }

      .risk-legend {
        background: #f5f7fa;
        padding: 16px;
        border-radius: 8px;

        .legend-title {
          font-size: 14px;
          font-weight: bold;
          color: #606266;
          margin-bottom: 12px;
        }

        .legend-items {
          display: flex;
          flex-wrap: wrap;
          gap: 12px;

          .legend-item {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 13px;
            color: #606266;

            .color-dot {
              width: 12px;
              height: 12px;
              border-radius: 50%;

              &.low {
                background: #52c41a;
              }

              &.moderate {
                background: #faad14;
              }

              &.high {
                background: #ff7a45;
              }

              &.very-high {
                background: #f5222d;
              }
            }
          }
        }
      }
    }

    .factors-card {
      .radar-chart {
        width: 100%;
        height: 400px;
        padding: 20px;
      }

      .factors-list {
        max-height: 440px;
        overflow-y: auto;
        padding-right: 10px;

        .factor-item {
          padding: 16px;
          margin-bottom: 12px;
          background: #f5f7fa;
          border-radius: 8px;
          border-left: 3px solid #67c23a;
          transition: all 0.3s;

          &.abnormal {
            background: #fef0f0;
            border-left-color: #f56c6c;
          }

          .factor-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 8px;

            .factor-name {
              font-size: 15px;
              font-weight: bold;
              color: #303133;
            }
          }

          .factor-detail {
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 13px;

            .normal-range {
              color: #909399;
            }

            .factor-score {
              color: #f56c6c;
              font-weight: bold;
            }
          }
        }
      }
    }

    .recommendations-card {
      .recommendations-list {
        display: grid;
        gap: 16px;

        .recommendation-item {
          padding: 20px;
          background: #f5f7fa;
          border-radius: 12px;
          transition: all 0.3s;

          &:hover {
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            transform: translateY(-2px);
          }

          .recommendation-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 12px;

            .category-badge {
              display: flex;
              align-items: center;
              gap: 8px;
              padding: 6px 12px;
              border-radius: 20px;
              font-size: 13px;
              font-weight: 500;

              &.lifestyle {
                background: #e1f3d8;
                color: #67c23a;
              }

              &.medication {
                background: #e6f7ff;
                color: #1890ff;
              }

              &.monitoring {
                background: #fff7e6;
                color: #fa8c16;
              }

              &.specialist {
                background: #f9f0ff;
                color: #722ed1;
              }

              .el-icon {
                font-size: 16px;
              }
            }
          }

          .recommendation-content {
            h4 {
              margin: 0 0 8px;
              font-size: 16px;
              color: #303133;
            }

            p {
              margin: 0;
              font-size: 14px;
              color: #606266;
              line-height: 1.6;
            }
          }
        }
      }
    }
  }

  // 响应式设计
  @media (max-width: 768px) {
    padding: 10px;

    .header-card {
      .header-content {
        .title-section {
          h2 {
            font-size: 24px;
          }
        }
      }
    }

    .step-content {
      .form-card {
        .risk-form {
          :deep(.el-form-item__label) {
            float: none;
            text-align: left;
            padding-bottom: 8px;
          }

          :deep(.el-form-item__content) {
            margin-left: 0 !important;
          }
        }

        .step-actions {
          flex-direction: column;

          .el-button {
            width: 100%;
          }
        }
      }
    }

    .result-container {
      .risk-overview-card {
        .risk-dashboard {
          .risk-gauge {
            :deep(.el-progress) {
              .el-progress-circle {
                width: 150px !important;
                height: 150px !important;
              }
            }

            .gauge-content {
              .risk-value {
                font-size: 28px;
              }
            }
          }
        }
      }

      .recommendations-card {
        .recommendations-list {
          .recommendation-item {
            .recommendation-header {
              flex-direction: column;
              align-items: flex-start;
              gap: 10px;
            }
          }
        }
      }
    }
  }
}
</style>
