<template>
  <div class="questionnaire-fill-page" v-loading="loading">
    <PageActions class="page-actions-top">
      <el-button @click="handleCancel">
        <el-icon><Close /></el-icon>
        {{ $t('common.cancel') }}
      </el-button>
    </PageActions>
    <template v-if="questionnaire">
      <!-- 进度条 -->
      <el-card shadow="never" class="progress-card">
        <div class="progress-header">
          <span>{{ $t('questionnaire.progress') }}</span>
          <span class="progress-text">{{ answeredCount }} / {{ totalQuestions }}</span>
        </div>
        <el-progress :percentage="progressPercent" :stroke-width="10" />
      </el-card>

      <!-- 问卷内容 -->
      <el-card shadow="never" class="question-card">
        <div class="question-description" v-if="questionnaire.description">
          {{ questionnaire.description }}
        </div>

        <div class="questions-container">
          <div
            v-for="(question, index) in questionnaire.questions"
            :key="question.id"
            class="question-item"
            :class="{ 'is-current': currentIndex === index }"
          >
            <div class="question-header">
              <span class="question-number">{{ index + 1 }}</span>
              <span class="question-type">
                <el-tag size="small" :type="getQuestionTypeTag(question.type)">
                  {{ getQuestionTypeLabel(question.type) }}
                </el-tag>
              </span>
              <span v-if="question.required" class="required-mark">*</span>
            </div>
            
            <div class="question-content">
              {{ question.content }}
              <span v-if="question.helpText" class="help-text">{{ question.helpText }}</span>
            </div>

            <div class="question-answer">
              <!-- 单选题 -->
              <template v-if="question.type === 'single'">
                <el-radio-group v-model="answers[question.id]" @change="handleAnswer">
                  <el-radio
                    v-for="opt in question.options"
                    :key="opt.id"
                    :value="opt.content"
                    class="option-item"
                  >
                    {{ opt.content }}
                  </el-radio>
                </el-radio-group>
              </template>

              <!-- 多选题 -->
              <template v-else-if="question.type === 'multiple'">
                <el-checkbox-group v-model="answers[question.id]" @change="handleAnswer">
                  <el-checkbox
                    v-for="opt in question.options"
                    :key="opt.id"
                    :value="opt.content"
                    class="option-item"
                  >
                    {{ opt.content }}
                  </el-checkbox>
                </el-checkbox-group>
              </template>

              <!-- 填空题 -->
              <template v-else-if="question.type === 'text'">
                <el-input
                  v-model="answers[question.id]"
                  type="textarea"
                  :rows="3"
                  :placeholder="$t('common.pleaseInput')"
                  :maxlength="question.validation?.maxLength"
                  :show-word-limit="!!question.validation?.maxLength"
                  @change="handleAnswer"
                />
              </template>

              <!-- 数字题 -->
              <template v-else-if="question.type === 'number'">
                <el-input-number
                  v-model="answers[question.id]"
                  :min="question.validation?.min"
                  :max="question.validation?.max"
                  style="width: 200px"
                  @change="handleAnswer"
                />
              </template>

              <!-- 日期题 -->
              <template v-else-if="question.type === 'date'">
                <el-date-picker
                  v-model="answers[question.id]"
                  type="date"
                  :placeholder="$t('common.pleaseSelect')"
                  value-format="YYYY-MM-DD"
                  @change="handleAnswer"
                />
              </template>

              <!-- 量表题 -->
              <template v-else-if="question.type === 'scale'">
                <div class="scale-container">
                  <el-slider
                    v-model="answers[question.id]"
                    :min="0"
                    :max="10"
                    :step="1"
                    show-stops
                    show-input
                    @change="handleAnswer"
                  />
                  <div class="scale-labels">
                    <span>0 - {{ $t('questionnaire.scaleLow') }}</span>
                    <span>10 - {{ $t('questionnaire.scaleHigh') }}</span>
                  </div>
                </div>
              </template>
            </div>
          </div>
        </div>

        <!-- 底部操作栏 -->
        <div class="footer-actions">
          <el-button @click="handlePrevious" :disabled="currentIndex === 0">
            <el-icon><ArrowLeft /></el-icon>
            {{ $t('questionnaire.previousQuestion') }}
          </el-button>
          <div class="center-actions">
            <el-button @click="handleSaveDraft" :loading="saving">
              <el-icon><Document /></el-icon>
              {{ $t('questionnaire.saveDraft') }}
            </el-button>
          </div>
          <el-button
            v-if="currentIndex < totalQuestions - 1"
            type="primary"
            @click="handleNext"
          >
            {{ $t('questionnaire.nextQuestion') }}
            <el-icon><ArrowRight /></el-icon>
          </el-button>
          <el-button
            v-else
            type="success"
            @click="handleSubmit"
            :loading="submitting"
          >
            <el-icon><Check /></el-icon>
            {{ $t('questionnaire.submitQuestionnaire') }}
          </el-button>
        </div>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Close, ArrowLeft, ArrowRight, Check, Document } from '@element-plus/icons-vue'
import { questionnaireApi, type Questionnaire, type Answer } from '@/api/questionnaire'
import PageActions from '@/components/common/PageActions.vue'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

// 状态
const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const questionnaire = ref<Questionnaire | null>(null)
const fillId = ref<number | null>(null)
const currentIndex = ref(0)
const answers = reactive<Record<number, any>>({})

// 获取问卷ID
const questionnaireId = Number(route.params.id)

// 计算属性
const totalQuestions = computed(() => questionnaire.value?.questions?.length || 0)

const answeredCount = computed(() => {
  let count = 0
  questionnaire.value?.questions?.forEach(q => {
    const answer = answers[q.id]
    if (answer !== undefined && answer !== null && answer !== '') {
      if (Array.isArray(answer)) {
        if (answer.length > 0) count++
      } else {
        count++
      }
    }
  })
  return count
})

const progressPercent = computed(() => {
  if (totalQuestions.value === 0) return 0
  return Math.round((answeredCount.value / totalQuestions.value) * 100)
})

// 辅助函数
function getQuestionTypeTag(type: string) {
  const map: Record<string, string> = {
    single: 'primary',
    multiple: 'success',
    text: 'warning',
    number: 'info',
    date: '',
    scale: 'danger'
  }
  return map[type] || ''
}

function getQuestionTypeLabel(type: string) {
  const map: Record<string, string> = {
    single: t('questionnaire.singleChoice'),
    multiple: t('questionnaire.multipleChoice'),
    text: t('questionnaire.textInput'),
    number: t('questionnaire.numberInput'),
    date: t('questionnaire.dateInput'),
    scale: t('questionnaire.scaleInput')
  }
  return map[type] || type
}

// 加载问卷
async function loadQuestionnaire() {
  loading.value = true
  try {
    // 先开始填写
    const startResponse = await questionnaireApi.startFill(questionnaireId)
    fillId.value = startResponse.data.id
    
    // 获取问卷详情
    const response = await questionnaireApi.getQuestionnaire(questionnaireId)
    questionnaire.value = response.data
    
    // 初始化答案
    if (startResponse.data.answers) {
      startResponse.data.answers.forEach((a: Answer) => {
        answers[a.questionId] = a.value
      })
    }
  } catch (error) {
    console.error('Failed to load questionnaire:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 处理答案变化
function handleAnswer() {
  // 可以在这里实现自动保存草稿
}

// 上一题
function handlePrevious() {
  if (currentIndex.value > 0) {
    currentIndex.value--
    scrollToQuestion(currentIndex.value)
  }
}

// 下一题
function handleNext() {
  if (currentIndex.value < totalQuestions.value - 1) {
    currentIndex.value++
    scrollToQuestion(currentIndex.value)
  }
}

// 滚动到指定问题
function scrollToQuestion(index: number) {
  const questionItems = document.querySelectorAll('.question-item')
  if (questionItems[index]) {
    questionItems[index].scrollIntoView({ behavior: 'smooth', block: 'center' })
  }
}

// 保存草稿
async function handleSaveDraft() {
  saving.value = true
  try {
    const answerList = buildAnswerList()
    await questionnaireApi.saveDraft(fillId.value!, answerList)
    ElMessage.success(t('questionnaire.draftSaved'))
  } catch (error) {
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    saving.value = false
  }
}

// 提交问卷
async function handleSubmit() {
  // 检查必答题
  const requiredQuestions = questionnaire.value?.questions?.filter(q => q.required) || []
  for (const q of requiredQuestions) {
    const answer = answers[q.id]
    if (answer === undefined || answer === null || answer === '' ||
        (Array.isArray(answer) && answer.length === 0)) {
      ElMessage.warning(t('questionnaire.requiredWarning', { index: q.order || q.id }))
      return
    }
  }

  try {
    await ElMessageBox.confirm(t('questionnaire.submitConfirm'), t('common.tip'), {
      type: 'info'
    })
    
    submitting.value = true
    const answerList = buildAnswerList()
    await questionnaireApi.submitFill(fillId.value!, answerList)
    ElMessage.success(t('questionnaire.submitSuccess'))
    
    // 跳转到结果页
    router.push(`/questionnaire/result/${fillId.value}`)
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(t('messages.operationFailed'))
    }
  } finally {
    submitting.value = false
  }
}

// 构建答案列表
function buildAnswerList(): Answer[] {
  const list: Answer[] = []
  questionnaire.value?.questions?.forEach(q => {
    const answer = answers[q.id]
    if (answer !== undefined && answer !== null && answer !== '') {
      list.push({
        questionId: q.id,
        questionContent: q.content,
        questionType: q.type,
        value: answer
      })
    }
  })
  return list
}

// 取消
async function handleCancel() {
  try {
    await ElMessageBox.confirm(t('questionnaire.cancelConfirm'), t('common.tip'), {
      type: 'warning'
    })
    router.back()
  } catch (error) {
    // 取消
  }
}

onMounted(() => {
  loadQuestionnaire()
})
</script>

<style scoped lang="scss">
.questionnaire-fill-page {
  padding: 0;
  max-width: 900px;
  margin: 0 auto;
}

.progress-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.progress-text {
  font-weight: 600;
  color: #409eff;
}

.question-card {
  border-radius: 12px;
}

.question-description {
  padding: 16px;
  background: var(--color-bg-page);
  border-radius: 8px;
  margin-bottom: 24px;
  color: var(--color-text-secondary);
  line-height: 1.6;
}

.questions-container {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.question-item {
  padding: 24px;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: 12px;
  transition: all 0.3s;
}

.question-item.is-current {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.question-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.question-number {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}

.required-mark {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.question-content {
  font-size: 16px;
  font-weight: 500;
  color: var(--color-text-primary);
  line-height: 1.6;
  margin-bottom: 20px;
}

.question-content .help-text {
  display: block;
  font-size: 13px;
  font-weight: 400;
  color: var(--color-text-tertiary);
  margin-top: 8px;
}

.question-answer {
  padding-left: 44px;
}

.option-item {
  display: block;
  margin-bottom: 12px;
  padding: 12px 16px;
  background: var(--color-bg-page);
  border-radius: 8px;
  transition: all 0.2s;
}

.option-item:hover {
  background: #ecf5ff;
}

.scale-container {
  padding: 8px 0;
}

.scale-labels {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-top: 8px;
}

.footer-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--color-border-light);
}

.center-actions {
  display: flex;
  gap: 12px;
}

.page-actions-top {
  margin-bottom: 16px;
}
</style>
