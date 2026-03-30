<template>
  <div class="ai-analysis-page">
    <div class="page-background">
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
      <div class="grid-pattern"></div>
    </div>

    <div class="page-header">
      <div class="header-icon">
        <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
          <circle cx="24" cy="24" r="20" stroke="url(#gradient1)" stroke-width="2"/>
          <circle cx="24" cy="24" r="12" stroke="url(#gradient1)" stroke-width="1.5" opacity="0.6"/>
          <circle cx="24" cy="24" r="4" fill="url(#gradient1)"/>
          <path d="M24 4v8M24 36v8M4 24h8M36 24h8" stroke="url(#gradient1)" stroke-width="1.5" stroke-linecap="round"/>
          <defs>
            <linearGradient id="gradient1" x1="0" y1="0" x2="48" y2="48">
              <stop offset="0%" stop-color="#3B82F6"/>
              <stop offset="100%" stop-color="#0ea5e9"/>
            </linearGradient>
          </defs>
        </svg>
      </div>
      <div class="header-content">
        <h1 class="page-title">{{ $t('ai.aiAnalysis') }}</h1>
        <p class="page-subtitle">{{ $t('ai.disclaimer') }}</p>
      </div>
    </div>

    <div class="main-content">
      <div class="input-section">
        <div class="section-header">
          <div class="section-icon">
            <el-icon><Edit /></el-icon>
          </div>
          <h2>{{ $t('ai.input') }}</h2>
        </div>
        
        <div class="input-container">
          <div class="input-wrapper">
            <textarea
              v-model="form.conversation"
              :placeholder="$t('ai.inputPlaceholder')"
              rows="6"
              class="health-input"
            ></textarea>
            <div class="input-decoration">
              <div class="corner top-left"></div>
              <div class="corner top-right"></div>
              <div class="corner bottom-left"></div>
              <div class="corner bottom-right"></div>
            </div>
          </div>
          
          <div class="input-actions">
            <button 
              class="analyze-btn" 
              :class="{ analyzing: isAnalyzing }"
              :disabled="!form.conversation || isAnalyzing"
              @click="startAnalysis"
            >
              <span class="btn-content">
                <el-icon class="btn-icon" :class="{ rotating: isAnalyzing }">
                  <component :is="isAnalyzing ? 'Loading' : 'MagicStick'" />
                </el-icon>
                <span>{{ isAnalyzing ? $t('ai.analyzing') : $t('ai.startAnalysis') }}</span>
              </span>
              <div class="btn-glow"></div>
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

      <div class="results-section">
        <div class="section-header">
          <div class="section-icon results">
            <el-icon><DataAnalysis /></el-icon>
          </div>
          <h2>{{ $t('ai.analysisResult') }}</h2>
          <div class="confidence-badge" v-if="currentResult">
            <span class="confidence-value">{{ Math.round((currentResult.confidence_score || 0.85) * 100) }}%</span>
            <span class="confidence-label">{{ $t('ai.confidence') }}</span>
          </div>
        </div>

        <div class="results-container" v-if="currentResult">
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
                :style="{ animationDelay: index * 0.1 + 's' }"
              >
                {{ condition }}
              </span>
            </div>
          </div>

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
                :style="{ animationDelay: index * 0.15 + 's' }"
              >
                <div class="rec-number">{{ index + 1 }}</div>
                <div class="rec-content">{{ rec }}</div>
              </div>
            </div>
          </div>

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

        <div class="empty-state" v-else>
          <div class="empty-illustration">
            <svg viewBox="0 0 200 200" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="100" cy="100" r="80" stroke="#e5e7eb" stroke-width="2" stroke-dasharray="8 4"/>
              <circle cx="100" cy="100" r="60" stroke="#e5e7eb" stroke-width="1.5" opacity="0.5"/>
              <circle cx="100" cy="100" r="40" stroke="#e5e7eb" stroke-width="1" opacity="0.3"/>
              <circle cx="100" cy="100" r="8" fill="#3B82F6" opacity="0.5"/>
              <path d="M60 140 L100 100 L140 60" stroke="#3B82F6" stroke-width="2" stroke-linecap="round" opacity="0.5"/>
            </svg>
          </div>
          <h3>{{ $t('ai.noAnalysis') }}</h3>
          <p>{{ $t('ai.startAnalysisHint') || '输入您的健康描述开始AI分析' }}</p>
        </div>
      </div>
    </div>

    <div class="history-section">
      <div class="section-header">
        <div class="section-icon history">
          <el-icon><Clock /></el-icon>
        </div>
        <h2>{{ $t('ai.analysisHistory') }}</h2>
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

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap');

.ai-analysis-page {
  position: relative;
  min-height: calc(100vh - 120px);
  padding: 0;
  font-family: 'Space Grotesk', sans-serif;
  overflow: hidden;
}

.page-background {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.gradient-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
}

.orb-1 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, #3B82F6 0%, transparent 70%);
  top: -200px;
  right: -100px;
  animation: float 20s ease-in-out infinite;
}

.orb-2 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, #0ea5e9 0%, transparent 70%);
  bottom: -150px;
  left: -100px;
  animation: float 25s ease-in-out infinite reverse;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, -30px) scale(1.1); }
  66% { transform: translate(-20px, 20px) scale(0.9); }
}

.grid-pattern {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(59, 130, 246, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(59, 130, 246, 0.03) 1px, transparent 1px);
  background-size: 50px 50px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 32px;
  position: relative;
  z-index: 1;
}

.header-icon {
  width: 64px;
  height: 64px;
  flex-shrink: 0;
}

.header-icon svg {
  width: 100%;
  height: 100%;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  letter-spacing: -0.5px;
}

.page-subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 4px 0 0;
  max-width: 600px;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 24px;
  position: relative;
  z-index: 1;
}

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
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
}

.section-icon.results {
  background: linear-gradient(135deg, #0ea5e9 0%, #0284c7 100%);
}

.section-icon.history {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.section-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.input-section {
  background: var(--color-bg-elevated);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 24px;
  border: 1px solid rgba(59, 130, 246, 0.1);
}

.input-container {
  position: relative;
}

.input-wrapper {
  position: relative;
}

.health-input {
  width: 100%;
  padding: 20px;
  font-size: 15px;
  font-family: 'Space Grotesk', sans-serif;
  border: 2px solid var(--color-border-light);
  border-radius: 16px;
  resize: none;
  transition: all 0.3s;
  background: var(--color-bg-page);
  color: var(--color-text-primary);
  line-height: 1.6;
}

.health-input:focus {
  outline: none;
  border-color: #3B82F6;
  background: var(--color-bg-elevated);
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
}

.health-input::placeholder {
  color: #9ca3af;
}

.input-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border: 2px solid transparent;
}

.corner.top-left {
  top: -2px;
  left: -2px;
  border-top-color: #3B82F6;
  border-left-color: #3B82F6;
  border-radius: 16px 0 0 0;
}

.corner.top-right {
  top: -2px;
  right: -2px;
  border-top-color: #3B82F6;
  border-right-color: #3B82F6;
  border-radius: 0 16px 0 0;
}

.corner.bottom-left {
  bottom: -2px;
  left: -2px;
  border-bottom-color: #0ea5e9;
  border-left-color: #0ea5e9;
  border-radius: 0 0 0 16px;
}

.corner.bottom-right {
  bottom: -2px;
  right: -2px;
  border-bottom-color: #0ea5e9;
  border-right-color: #0ea5e9;
  border-radius: 0 0 16px 0;
}

.input-actions {
  margin-top: 20px;
}

.analyze-btn {
  width: 100%;
  padding: 16px 24px;
  font-size: 16px;
  font-weight: 600;
  font-family: 'Space Grotesk', sans-serif;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
  transition: all 0.3s;
}

.analyze-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.4);
}

.analyze-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.analyze-btn.analyzing {
  background: linear-gradient(135deg, #0ea5e9 0%, #0284c7 100%);
}

.btn-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  position: relative;
  z-index: 1;
}

.btn-icon {
  font-size: 20px;
}

.btn-icon.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.btn-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transform: translateX(-100%);
}

.analyze-btn:hover .btn-glow {
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  100% { transform: translateX(100%); }
}

.quick-prompts {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 16px;
  flex-wrap: wrap;
}

.prompts-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.prompt-chip {
  padding: 8px 14px;
  font-size: 13px;
  font-family: 'Space Grotesk', sans-serif;
  border: 1px solid var(--color-border-light);
  border-radius: 20px;
  background: var(--color-bg-elevated);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.prompt-chip:hover {
  border-color: #3B82F6;
  color: #3B82F6;
  background: rgba(59, 130, 246, 0.05);
}

.results-section {
  background: var(--color-bg-elevated);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 24px;
  border: 1px solid rgba(14, 165, 233, 0.1);
}

.confidence-badge {
  margin-left: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 16px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(14, 165, 233, 0.1) 100%);
  border-radius: 10px;
}

.confidence-value {
  font-size: 20px;
  font-weight: 700;
  color: #3B82F6;
}

.confidence-label {
  font-size: 11px;
  color: var(--color-text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.results-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.result-card {
  border-radius: 16px;
  padding: 20px;
  border: 1px solid var(--color-border-light);
}

.risk-card {
  background: var(--color-bg-page);
}

.risk-card.low {
  border-left: 4px solid #3B82F6;
}

.risk-card.medium {
  border-left: 4px solid #f59e0b;
}

.risk-card.high {
  border-left: 4px solid #ef4444;
}

.risk-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.risk-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.risk-card.low .risk-icon {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.risk-card.medium .risk-icon {
  background: rgba(245, 158, 11, 0.15);
  color: #f59e0b;
}

.risk-card.high .risk-icon {
  background: rgba(239, 68, 68, 0.15);
  color: #ef4444;
}

.risk-info {
  display: flex;
  flex-direction: column;
}

.risk-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.risk-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.risk-meter {
  margin-top: 8px;
}

.meter-track {
  height: 8px;
  background: var(--color-border-light);
  border-radius: 4px;
  overflow: hidden;
}

.meter-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.risk-card.low .meter-fill {
  background: linear-gradient(90deg, #3B82F6, #2563EB);
}

.risk-card.medium .meter-fill {
  background: linear-gradient(90deg, #f59e0b, #d97706);
}

.risk-card.high .meter-fill {
  background: linear-gradient(90deg, #ef4444, #dc2626);
}

.meter-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.result-section {
  padding: 20px;
  background: var(--color-bg-elevated);
  border-radius: 16px;
  border: 1px solid var(--color-border-light);
}

.result-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 16px;
}

.result-title .el-icon {
  color: #0ea5e9;
}

.condition-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.condition-tag {
  padding: 10px 16px;
  background: linear-gradient(135deg, rgba(14, 165, 233, 0.1) 0%, rgba(59, 130, 246, 0.1) 100%);
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  animation: fadeInUp 0.5s ease forwards;
  opacity: 0;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.recommendations-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recommendation-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px;
  background: var(--color-bg-page);
  border-radius: 12px;
  animation: fadeInUp 0.5s ease forwards;
  opacity: 0;
}

.rec-number {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.rec-content {
  font-size: 14px;
  color: #374151;
  line-height: 1.6;
}

.tests-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.test-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: var(--color-bg-page);
  border-radius: 10px;
  font-size: 14px;
  color: var(--color-text-primary);
}

.test-item .el-icon {
  color: #3B82F6;
  font-size: 18px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-illustration {
  width: 160px;
  height: 160px;
  margin-bottom: 24px;
}

.empty-illustration svg {
  width: 100%;
  height: 100%;
}

.empty-state h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px;
}

.empty-state p {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
}

.history-section {
  margin-top: 24px;
  background: var(--color-bg-elevated);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 24px;
  border: 1px solid rgba(139, 92, 246, 0.1);
  position: relative;
  z-index: 1;
}

.history-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.history-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  background: var(--color-bg-page);
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.2s;
  border: 2px solid transparent;
}

.history-card:hover {
  background: var(--color-bg-subtle);
}

.history-card.active {
  border-color: #3B82F6;
  background: rgba(59, 130, 246, 0.05);
}

.history-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.15) 0%, rgba(124, 58, 237, 0.15) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #8b5cf6;
}

.history-info {
  flex: 1;
  min-width: 0;
}

.history-type {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.history-date {
  display: block;
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.history-score {
  padding: 6px 12px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(14, 165, 233, 0.1) 100%);
  border-radius: 8px;
}

.score-value {
  font-size: 14px;
  font-weight: 600;
  color: #3B82F6;
}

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
    width: 56px;
    height: 56px;
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .quick-prompts {
    justify-content: center;
  }
}
</style>
