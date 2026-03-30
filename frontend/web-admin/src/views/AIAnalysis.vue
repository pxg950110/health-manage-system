<template>
  <div class="ai-analysis-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-icon">
        <el-icon :size="28"><MagicStick /></el-icon>
      </div>
      <div class="header-content">
        <h1 class="page-title">{{ $t('ai.aiAnalysis') }}</h1>
        <p class="page-subtitle">{{ $t('ai.disclaimer') }}</p>
      </div>
    </div>

    <div class="main-content">
      <!-- 左侧输入面板 -->
      <div class="card input-section">
        <div class="section-header">
          <div class="section-icon blue">
            <el-icon><Edit /></el-icon>
          </div>
          <h2 class="section-title">{{ $t('ai.input') }}</h2>
        </div>

        <div class="input-container">
          <textarea
            v-model="form.conversation"
            :placeholder="$t('ai.inputPlaceholder')"
            rows="6"
            class="health-input"
          ></textarea>

          <div class="input-actions">
            <button
              class="analyze-btn"
              :class="{ analyzing: isAnalyzing }"
              :disabled="!form.conversation || isAnalyzing"
              @click="startAnalysis"
            >
              <el-icon class="btn-icon" :class="{ rotating: isAnalyzing }">
                <component :is="isAnalyzing ? 'Loading' : 'MagicStick'" />
              </el-icon>
              <span>{{ isAnalyzing ? $t('ai.analyzing') : $t('ai.startAnalysis') }}</span>
            </button>
          </div>
        </div>

        <div class="quick-prompts">
          <span class="prompts-label">{{ $t('ai.quickPrompts') }}:</span>
          <button
            v-for="prompt in quickPrompts"
            :key="prompt.id"
            class="prompt-chip"
            @click="form.conversation = prompt.text"
          >
            {{ prompt.label }}
          </button>
        </div>
      </div>

      <!-- 右侧结果面板 -->
      <div class="card results-section">
        <div class="section-header">
          <div class="section-icon green">
            <el-icon><DataAnalysis /></el-icon>
          </div>
          <h2 class="section-title">{{ $t('ai.analysisResult') }}</h2>
          <div class="confidence-badge" v-if="currentResult">
            <span class="confidence-value">{{ Math.round((currentResult.confidence_score || 0.85) * 100) }}%</span>
            <span class="confidence-label">{{ $t('ai.confidence') }}</span>
          </div>
        </div>

        <div class="results-container" v-if="currentResult">
          <!-- 风险评估卡片 -->
          <div class="result-card risk-card" :class="riskLevel">
            <div class="risk-header">
              <div class="risk-icon">
                <el-icon><component :is="riskIcon" /></el-icon>
              </div>
              <div class="risk-info">
                <span class="risk-label">{{ $t('ai.riskAssessment') }}</span>
                <span class="risk-value">{{ riskLevelText }}</span>
              </div>
            </div>
            <div class="risk-meter">
              <div class="meter-track">
                <div class="meter-fill" :style="{ width: riskPercentage + '%' }"></div>
              </div>
              <div class="meter-labels">
                <span>{{ $t('questionnaire.low') }}</span>
                <span>{{ $t('questionnaire.medium') }}</span>
                <span>{{ $t('questionnaire.high') }}</span>
              </div>
            </div>
          </div>

          <!-- 可能的病症 -->
          <div class="result-section" v-if="currentResult.result?.possible_conditions?.length">
            <h3 class="result-title">
              <el-icon><Warning /></el-icon>
              {{ $t('ai.possibleConditions') }}
            </h3>
            <div class="condition-tags">
              <span
                v-for="(condition, index) in currentResult.result.possible_conditions"
                :key="index"
                class="condition-tag"
              >
                {{ condition }}
              </span>
            </div>
          </div>

          <!-- 健康建议 -->
          <div class="result-section" v-if="recommendations.length">
            <h3 class="result-title">
              <el-icon><DocumentChecked /></el-icon>
              {{ $t('ai.recommendations') || '健康建议' }}
            </h3>
            <div class="recommendations-list">
              <div
                v-for="(rec, index) in recommendations"
                :key="index"
                class="recommendation-item"
              >
                <div class="rec-number">{{ index + 1 }}</div>
                <div class="rec-content">{{ rec }}</div>
              </div>
            </div>
          </div>

          <!-- 建议检查 -->
          <div class="result-section" v-if="currentResult.result?.tests?.length">
            <h3 class="result-title">
              <el-icon><FirstAidKit /></el-icon>
              {{ $t('ai.tests') }}
            </h3>
            <div class="tests-grid">
              <div
                v-for="(test, index) in currentResult.result.tests"
                :key="index"
                class="test-item"
              >
                <el-icon><Check /></el-icon>
                <span>{{ test }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div class="empty-state" v-else>
          <div class="empty-illustration">
            <svg viewBox="0 0 200 200" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="100" cy="100" r="80" stroke="#E5E7EB" stroke-width="2" stroke-dasharray="8 4"/>
              <circle cx="100" cy="100" r="60" stroke="#E5E7EB" stroke-width="1.5" opacity="0.5"/>
              <circle cx="100" cy="100" r="40" stroke="#E5E7EB" stroke-width="1" opacity="0.3"/>
              <circle cx="100" cy="100" r="8" fill="#3B82F6" opacity="0.5"/>
              <path d="M60 140 L100 100 L140 60" stroke="#3B82F6" stroke-width="2" stroke-linecap="round" opacity="0.5"/>
            </svg>
          </div>
          <h3>{{ $t('ai.noAnalysis') }}</h3>
          <p>{{ $t('ai.startAnalysisHint') || '输入您的健康描述开始AI分析' }}</p>
        </div>
      </div>
    </div>

    <!-- 分析历史 -->
    <div class="card history-section">
      <div class="section-header">
        <div class="section-icon purple">
          <el-icon><Clock /></el-icon>
        </div>
        <h2 class="section-title">{{ $t('ai.analysisHistory') }}</h2>
      </div>

      <div class="history-grid">
        <div
          v-for="analysis in analyses"
          :key="analysis.id"
          class="history-card"
          :class="{ active: currentResult?.id === analysis.id }"
          @click="selectAnalysis(analysis)"
        >
          <div class="history-icon">
            <el-icon><DataAnalysis /></el-icon>
          </div>
          <div class="history-info">
            <span class="history-type">{{ analysis.analysis_type }}</span>
            <span class="history-date">{{ formatDate(analysis.created_at) }}</span>
          </div>
          <div class="history-score">
            <span class="score-value">{{ Math.round((analysis.confidence_score || 0.85) * 100) }}%</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { aiApi, type AIAnalysis } from '@/api/health'

const { t } = useI18n()

const analyses = ref<AIAnalysis[]>([])
const currentResult = ref<AIAnalysis | null>(null)
const isAnalyzing = ref(false)

const form = ref({
  conversation: ''
})

const quickPrompts = [
  { id: 1, label: t('ai.promptHeadache') || '头痛症状', text: '最近经常头痛，特别是在下午，伴有轻微的恶心感' },
  { id: 2, label: t('ai.promptFatigue') || '疲劳乏力', text: '最近感觉很容易疲劳，睡眠质量不好，白天精神不佳' },
  { id: 3, label: t('ai.promptDigestive') || '消化问题', text: '饭后经常胃胀，有时会有反酸的情况' }
]

const riskLevel = computed(() => {
  if (!currentResult.value?.result?.risk_level) return 'low'
  const level = currentResult.value.result.risk_level.toLowerCase()
  return ['high', 'medium', 'low'].includes(level) ? level : 'low'
})

const riskLevelText = computed(() => {
  const levels: Record<string, string> = {
    low: t('questionnaire.low'),
    medium: t('questionnaire.medium'),
    high: t('questionnaire.high')
  }
  return levels[riskLevel.value] || t('questionnaire.low')
})

const riskIcon = computed(() => {
  const icons: Record<string, string> = {
    low: 'CircleCheck',
    medium: 'Warning',
    high: 'CircleClose'
  }
  return icons[riskLevel.value] || 'CircleCheck'
})

const riskPercentage = computed(() => {
  const percentages: Record<string, number> = {
    low: 25,
    medium: 55,
    high: 85
  }
  return percentages[riskLevel.value] || 25
})

const recommendations = computed(() => {
  return currentResult.value?.recommendations?.recommendations ||
         currentResult.value?.result?.recommendations || []
})

function formatDate(dateStr: string) {
  const date = new Date(dateStr)
  return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

async function loadAnalyses() {
  try {
    const response = await aiApi.getMyAnalyses()
    analyses.value = response.data || []
    if (analyses.value.length > 0 && !currentResult.value) {
      currentResult.value = analyses.value[0]
    }
  } catch (error) {
    console.error('Failed to load analyses:', error)
  }
}

function selectAnalysis(analysis: AIAnalysis) {
  currentResult.value = analysis
}

async function startAnalysis() {
  if (!form.value.conversation.trim()) {
    ElMessage.warning(t('ai.inputRequired') || '请输入健康描述')
    return
  }

  isAnalyzing.value = true
  try {
    const response = await aiApi.collectData(form.value.conversation)
    ElMessage.success(t('ai.analysisCompleted') || '分析完成')
    form.value.conversation = ''
    await loadAnalyses()
    if (analyses.value.length > 0) {
      currentResult.value = analyses.value[0]
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || t('ai.analysisFailed'))
  } finally {
    isAnalyzing.value = false
  }
}

onMounted(() => {
  loadAnalyses()
})
</script>

<style scoped>
.ai-analysis-page {
  padding: 24px;
  background: #F5F7FA;
  min-height: calc(100vh - 120px);
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.header-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #FFFFFF;
  flex-shrink: 0;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1F2937;
  margin: 0;
}

.page-subtitle {
  font-size: 14px;
  color: #6B7280;
  margin: 4px 0 0;
}

/* 主内容区 */
.main-content {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 24px;
  margin-bottom: 24px;
}

/* 卡片 */
.card {
  background: #FFFFFF;
  border: none;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

/* 区段头部 */
.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.section-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #FFFFFF;
}

.section-icon.blue {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
}

.section-icon.green {
  background: linear-gradient(135deg, #22C55E 0%, #16A34A 100%);
}

.section-icon.purple {
  background: linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

/* 输入区 */
.input-container {
  margin-bottom: 16px;
}

.health-input {
  width: 100%;
  padding: 16px;
  font-size: 14px;
  border: 1px solid #E5E7EB;
  border-radius: 12px;
  resize: none;
  transition: all 0.3s;
  background: #F9FAFB;
  color: #1F2937;
  line-height: 1.6;
  font-family: inherit;
  box-sizing: border-box;
}

.health-input:focus {
  outline: none;
  border-color: #3B82F6;
  background: #FFFFFF;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.health-input::placeholder {
  color: #9CA3AF;
}

/* 分析按钮 */
.input-actions {
  margin-top: 16px;
}

.analyze-btn {
  width: 100%;
  padding: 14px 24px;
  font-size: 15px;
  font-weight: 600;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.3s;
}

.analyze-btn:hover:not(:disabled) {
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.35);
  transform: translateY(-1px);
}

.analyze-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.analyze-btn.analyzing {
  background: linear-gradient(135deg, #2563EB 0%, #1D4ED8 100%);
}

.btn-icon.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 快捷提示 */
.quick-prompts {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.prompts-label {
  font-size: 13px;
  color: #6B7280;
}

.prompt-chip {
  padding: 6px 14px;
  font-size: 13px;
  border: 1px solid #E5E7EB;
  border-radius: 20px;
  background: #F9FAFB;
  color: #6B7280;
  cursor: pointer;
  transition: all 0.2s;
}

.prompt-chip:hover {
  border-color: #3B82F6;
  color: #3B82F6;
  background: #EFF6FF;
}

/* 置信度徽章 */
.confidence-badge {
  margin-left: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 6px 14px;
  background: #EFF6FF;
  border-radius: 8px;
}

.confidence-value {
  font-size: 18px;
  font-weight: 700;
  color: #3B82F6;
}

.confidence-label {
  font-size: 11px;
  color: #6B7280;
}

/* 结果容器 */
.results-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 风险卡片 */
.result-card {
  border-radius: 10px;
  padding: 20px;
  border: none;
  background: #F9FAFB;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.risk-card.low {
  border-left: 4px solid #22C55E;
}

.risk-card.medium {
  border-left: 4px solid #F59E0B;
}

.risk-card.high {
  border-left: 4px solid #EF4444;
}

.risk-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 16px;
}

.risk-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.risk-card.low .risk-icon {
  background: rgba(34, 197, 94, 0.15);
  color: #22C55E;
}

.risk-card.medium .risk-icon {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.risk-card.high .risk-icon {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.risk-info {
  display: flex;
  flex-direction: column;
}

.risk-label {
  font-size: 13px;
  color: #6B7280;
}

.risk-value {
  font-size: 20px;
  font-weight: 700;
  color: #1F2937;
}

.risk-meter {
  margin-top: 4px;
}

.meter-track {
  height: 8px;
  background: #E5E7EB;
  border-radius: 4px;
  overflow: hidden;
}

.meter-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.risk-card.low .meter-fill {
  background: linear-gradient(90deg, #22C55E, #16A34A);
}

.risk-card.medium .meter-fill {
  background: linear-gradient(90deg, #F59E0B, #D97706);
}

.risk-card.high .meter-fill {
  background: linear-gradient(90deg, #EF4444, #DC2626);
}

.meter-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  font-size: 11px;
  color: #9CA3AF;
}

/* 结果区段 */
.result-section {
  padding: 16px;
  background: #FFFFFF;
  border-radius: 10px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.result-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #1F2937;
  margin: 0 0 14px;
}

.result-title .el-icon {
  color: #3B82F6;
}

/* 病症标签 */
.condition-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.condition-tag {
  padding: 8px 14px;
  background: #EFF6FF;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: #1F2937;
}

/* 建议列表 */
.recommendations-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.recommendation-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px;
  background: #F9FAFB;
  border-radius: 8px;
}

.rec-number {
  width: 26px;
  height: 26px;
  border-radius: 6px;
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.rec-content {
  font-size: 14px;
  color: #374151;
  line-height: 1.6;
}

/* 建议检查 */
.tests-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.test-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: #F9FAFB;
  border-radius: 8px;
  font-size: 13px;
  color: #1F2937;
}

.test-item .el-icon {
  color: #3B82F6;
  font-size: 16px;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 20px;
  text-align: center;
}

.empty-illustration {
  width: 140px;
  height: 140px;
  margin-bottom: 20px;
}

.empty-illustration svg {
  width: 100%;
  height: 100%;
}

.empty-state h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0 0 8px;
}

.empty-state p {
  font-size: 14px;
  color: #6B7280;
  margin: 0;
}

/* 历史区段 */
.history-section {
  margin-top: 0;
}

.history-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 12px;
}

.history-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: #F9FAFB;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  border: 2px solid transparent;
}

.history-card:hover {
  background: #EFF6FF;
}

.history-card.active {
  border-color: #3B82F6;
  background: #EFF6FF;
}

.history-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: rgba(139, 92, 246, 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #8B5CF6;
  flex-shrink: 0;
}

.history-info {
  flex: 1;
  min-width: 0;
}

.history-type {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #1F2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.history-date {
  display: block;
  font-size: 12px;
  color: #6B7280;
  margin-top: 2px;
}

.history-score {
  padding: 4px 10px;
  background: #EFF6FF;
  border-radius: 6px;
  flex-shrink: 0;
}

.score-value {
  font-size: 14px;
  font-weight: 600;
  color: #3B82F6;
}

/* 响应式 */
@media (max-width: 1024px) {
  .main-content {
    grid-template-columns: 1fr;
  }

  .tests-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .page-header {
    flex-direction: column;
    text-align: center;
  }

  .header-icon {
    width: 48px;
    height: 48px;
  }

  .page-title {
    font-size: 20px;
  }

  .quick-prompts {
    justify-content: center;
  }
}
</style>
