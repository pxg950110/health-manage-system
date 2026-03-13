<template>
  <view class="questionnaire-fill-page">
    <!-- 加载状态 -->
    <view class="loading-state" v-if="loading">
      <text class="loading-spinner"></text>
      <text>加载中...</text>
    </view>

    <!-- 问卷内容 -->
    <view class="questionnaire-content" v-else-if="questionnaire">
      <!-- 问卷头部 -->
      <view class="questionnaire-header">
        <text class="title">{{ questionnaire.title }}</text>
        <text class="description">{{ questionnaire.description }}</text>
        <view class="progress">
          <view class="progress-bar">
            <view class="progress-fill" :style="{ width: progress + '%' }"></view>
          </view>
          <text class="progress-text">{{ currentIndex + 1 }}/{{ questions.length }}</text>
        </view>
      </view>

      <!-- 问题区域 -->
      <swiper class="question-swiper" :current="currentIndex" @change="onSwiperChange">
        <swiper-item v-for="(question, index) in questions" :key="question.id">
          <view class="question-item">
            <view class="question-header">
              <text class="question-number">第 {{ index + 1 }} 题</text>
              <text class="required-mark" v-if="question.required">*</text>
            </view>

            <text class="question-text">{{ question.questionText }}</text>
            <text class="question-desc" v-if="question.description">{{ question.description }}</text>

            <!-- 单选题 -->
            <view class="option-list" v-if="question.type === 'single'">
              <view
                class="option-item"
                v-for="option in question.options"
                :key="option.value"
                :class="{ selected: answers[question.id] === option.value }"
                @click="selectOption(question.id, option.value)"
              >
                <view class="option-radio">
                  <view class="radio-dot" v-if="answers[question.id] === option.value"></view>
                </view>
                <text class="option-label">{{ option.label }}</text>
              </view>
            </view>

            <!-- 多选题 -->
            <view class="option-list" v-if="question.type === 'multiple'">
              <view
                class="option-item"
                v-for="option in question.options"
                :key="option.value"
                :class="{ selected: isMultipleSelected(question.id, option.value) }"
                @click="toggleMultipleOption(question.id, option.value)"
              >
                <view class="option-checkbox">
                  <text class="check-icon" v-if="isMultipleSelected(question.id, option.value)">✓</text>
                </view>
                <text class="option-label">{{ option.label }}</text>
              </view>
            </view>

            <!-- 填空题 -->
            <view class="input-wrapper" v-if="question.type === 'text'">
              <textarea
                class="text-input"
                v-model="answers[question.id]"
                :placeholder="question.placeholder || '请输入您的回答'"
                :maxlength="question.maxLength || 500"
              ></textarea>
              <text class="char-count">{{ (answers[question.id] || '').length }}/{{ question.maxLength || 500 }}</text>
            </view>

            <!-- 数字题 -->
            <view class="input-wrapper" v-if="question.type === 'number'">
              <input
                class="number-input"
                type="digit"
                v-model="answers[question.id]"
                :placeholder="question.placeholder || '请输入数字'"
              />
              <text class="unit" v-if="question.unit">{{ question.unit }}</text>
            </view>

            <!-- 日期题 -->
            <view class="date-picker-wrapper" v-if="question.type === 'date'">
              <picker mode="date" @change="onDateChange(question.id, $event)">
                <view class="date-picker">
                  <text class="date-value" :class="{ placeholder: !answers[question.id] }">
                    {{ answers[question.id] || '请选择日期' }}
                  </text>
                  <text class="picker-arrow">›</text>
                </view>
              </picker>
            </view>

            <!-- 评分题 -->
            <view class="rating-wrapper" v-if="question.type === 'rating'">
              <view class="rating-scale">
                <text
                  class="rating-star"
                  v-for="star in (question.maxStars || 5)"
                  :key="star"
                  :class="{ active: (answers[question.id] || 0) >= star }"
                  @click="setRating(question.id, star)"
                >
                  ★
                </text>
              </view>
              <text class="rating-label">{{ getRatingLabel(question, star) }}</text>
            </view>
          </view>
        </swiper-item>
      </swiper>

      <!-- 底部操作栏 -->
      <view class="bottom-actions">
        <button
          class="action-btn prev"
          @click="prevQuestion"
          :disabled="currentIndex === 0"
        >
          上一题
        </button>
        <button
          class="action-btn next"
          @click="nextQuestion"
          v-if="currentIndex < questions.length - 1"
        >
          下一题
        </button>
        <button
          class="action-btn submit"
          @click="submitQuestionnaire"
          v-else
          :disabled="submitting"
        >
          {{ submitting ? '提交中...' : '提交问卷' }}
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'

const loading = ref(true)
const submitting = ref(false)
const questionnaire = ref(null)
const questions = ref([])
const currentIndex = ref(0)
const answers = ref({})

// 进度
const progress = computed(() => {
  if (questions.value.length === 0) return 0
  return ((currentIndex.value + 1) / questions.value.length) * 100
})

// 加载问卷详情
const loadQuestionnaire = async (id) => {
  try {
    loading.value = true

    // 获取问卷模板
    const template = await api.questionnaire.getTemplate(id)
    questionnaire.value = template

    // 获取问题列表
    const questionsData = await api.questionnaire.getQuestions(id)
    questions.value = questionsData || []

    // 初始化答案
    questions.value.forEach(q => {
      if (q.type === 'multiple') {
        answers.value[q.id] = []
      } else {
        answers.value[q.id] = q.defaultValue || ''
      }
    })
  } catch (error) {
    console.error('Load questionnaire error:', error)
    uni.showToast({
      title: '加载失败',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

// Swiper 变更
const onSwiperChange = (e) => {
  currentIndex.value = e.detail.current
}

// 单选选项
const selectOption = (questionId, value) => {
  answers.value[questionId] = value
}

// 多选选项
const toggleMultipleOption = (questionId, value) => {
  const selected = answers.value[questionId] || []
  const index = selected.indexOf(value)

  if (index > -1) {
    selected.splice(index, 1)
  } else {
    selected.push(value)
  }

  answers.value[questionId] = [...selected]
}

const isMultipleSelected = (questionId, value) => {
  const selected = answers.value[questionId] || []
  return selected.includes(value)
}

// 日期选择
const onDateChange = (questionId, e) => {
  answers.value[questionId] = e.detail.value
}

// 评分
const setRating = (questionId, value) => {
  answers.value[questionId] = value
}

const getRatingLabel = (question, rating) => {
  const labels = question.ratingLabels || ['', '非常不满意', '不满意', '一般', '满意', '非常满意']
  return labels[rating] || ''
}

// 上一题
const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
  }
}

// 下一题
const nextQuestion = () => {
  // 验证当前问题
  if (!validateCurrentQuestion()) return

  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
  }
}

// 验证当前问题
const validateCurrentQuestion = () => {
  const question = questions.value[currentIndex.value]
  const answer = answers.value[question.id]

  if (question.required) {
    if (question.type === 'multiple' && (!answer || answer.length === 0)) {
      uni.showToast({
        title: '请至少选择一项',
        icon: 'none'
      })
      return false
    }
    if (question.type !== 'multiple' && !answer) {
      uni.showToast({
        title: '请完成本题',
        icon: 'none'
      })
      return false
    }
  }

  return true
}

// 提交问卷
const submitQuestionnaire = async () => {
  if (!validateCurrentQuestion()) return

  // 验证所有必填题
  for (const question of questions.value) {
    if (question.required) {
      const answer = answers.value[question.id]
      if (question.type === 'multiple' && (!answer || answer.length === 0)) {
        currentIndex.value = questions.value.indexOf(question)
        uni.showToast({
          title: `请完成第${currentIndex.value + 1}题`,
          icon: 'none'
        })
        return
      }
      if (question.type !== 'multiple' && !answer) {
        currentIndex.value = questions.value.indexOf(question)
        uni.showToast({
          title: `请完成第${currentIndex.value + 1}题`,
          icon: 'none'
        })
        return
      }
    }
  }

  try {
    submitting.value = true

    const submitData = {
      templateId: questionnaire.value.id,
      answers: answers.value,
      completedAt: new Date().toISOString()
    }

    await api.questionnaire.submitQuestionnaire(submitData)

    // 显示成功弹窗
    // successPopup.value.open()
    uni.showToast({
      title: '提交成功',
      icon: 'success'
    })

    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (error) {
    console.error('Submit error:', error)
  } finally {
    submitting.value = false
  }
}

// 返回
const goBack = () => {
  uni.navigateBack()
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options

  if (options.id) {
    loadQuestionnaire(options.id)
  }
})
</script>

<style lang="scss" scoped>
.questionnaire-fill-page {
  min-height: 100vh;
  background: #F8F9FA;
  display: flex;
  flex-direction: column;
}

.loading-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;

  .loading-spinner {
    width: 60rpx;
    height: 60rpx;
    border: 4rpx solid #F3F3F3;
    border-top: 4rpx solid #4F95FF;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin-bottom: 20rpx;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.questionnaire-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.questionnaire-header {
  background: #FFFFFF;
  padding: 40rpx 30rpx 30rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

  .title {
    display: block;
    font-size: 36rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 16rpx;
  }

  .description {
    display: block;
    font-size: 26rpx;
    color: #999;
    margin-bottom: 30rpx;
  }

  .progress {
    display: flex;
    align-items: center;
    gap: 20rpx;

    .progress-bar {
      flex: 1;
      height: 8rpx;
      background: #E8E8E8;
      border-radius: 4rpx;
      overflow: hidden;

      .progress-fill {
        height: 100%;
        background: #4F95FF;
        transition: width 0.3s;
      }
    }

    .progress-text {
      font-size: 24rpx;
      color: #999;
      white-space: nowrap;
    }
  }
}

.question-swiper {
  flex: 1;
}

.question-item {
  height: 100%;
  padding: 30rpx;
  overflow-y: auto;

  .question-header {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;

    .question-number {
      font-size: 26rpx;
      color: #4F95FF;
      margin-right: 16rpx;
    }

    .required-mark {
      color: #FF4D4F;
      font-size: 28rpx;
    }
  }

  .question-text {
    display: block;
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    line-height: 1.5;
    margin-bottom: 16rpx;
  }

  .question-desc {
    display: block;
    font-size: 26rpx;
    color: #999;
    margin-bottom: 30rpx;
  }

  .option-list {
    .option-item {
      display: flex;
      align-items: center;
      background: #FFFFFF;
      border-radius: 16rpx;
      padding: 24rpx;
      margin-bottom: 16rpx;
      border: 2rpx solid transparent;
      transition: all 0.3s;

      &.selected {
        border-color: #4F95FF;
        background: rgba(79, 149, 255, 0.05);
      }

      .option-radio {
        width: 36rpx;
        height: 36rpx;
        border: 3rpx solid #DDD;
        border-radius: 50%;
        margin-right: 20rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.3s;

        .radio-dot {
          width: 20rpx;
          height: 20rpx;
          background: #4F95FF;
          border-radius: 50%;
        }
      }

      .option-checkbox {
        width: 36rpx;
        height: 36rpx;
        border: 3rpx solid #DDD;
        border-radius: 8rpx;
        margin-right: 20rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.3s;

        .check-icon {
          color: #4F95FF;
          font-size: 24rpx;
        }
      }

      &.selected {
        .option-radio,
        .option-checkbox {
          border-color: #4F95FF;
        }
      }

      .option-label {
        font-size: 28rpx;
        color: #333;
      }
    }
  }

  .input-wrapper {
    background: #FFFFFF;
    border-radius: 16rpx;
    padding: 24rpx;
    position: relative;

    .text-input {
      width: 100%;
      min-height: 200rpx;
      font-size: 28rpx;
      line-height: 1.6;
    }

    .number-input {
      width: 100%;
      height: 80rpx;
      font-size: 28rpx;
    }

    .char-count {
      position: absolute;
      bottom: 20rpx;
      right: 24rpx;
      font-size: 24rpx;
      color: #CCC;
    }

    .unit {
      position: absolute;
      right: 24rpx;
      top: 50%;
      transform: translateY(-50%);
      font-size: 26rpx;
      color: #999;
    }
  }

  .date-picker-wrapper {
    background: #FFFFFF;
    border-radius: 16rpx;
    overflow: hidden;

    .date-picker {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 24rpx;

      .date-value {
        font-size: 28rpx;
        color: #333;

        &.placeholder {
          color: #CCC;
        }
      }

      .picker-arrow {
        font-size: 40rpx;
        color: #CCC;
      }
    }
  }

  .rating-wrapper {
    text-align: center;
    padding: 40rpx 0;

    .rating-scale {
      display: flex;
      justify-content: center;
      gap: 16rpx;
      margin-bottom: 30rpx;

      .rating-star {
        font-size: 80rpx;
        color: #DDD;
        transition: color 0.3s;

        &.active {
          color: #FFB800;
        }
      }
    }

    .rating-label {
      font-size: 26rpx;
      color: #666;
    }
  }
}

.bottom-actions {
  display: flex;
  gap: 20rpx;
  padding: 20rpx 30rpx;
  background: #FFFFFF;
  box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05);
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));

  .action-btn {
    flex: 1;
    height: 88rpx;
    border-radius: 44rpx;
    font-size: 32rpx;
    border: none;

    &.prev {
      background: #F5F5F5;
      color: #666;
    }

    &.next,
    &.submit {
      background: #4F95FF;
      color: #FFFFFF;
    }

    &[disabled] {
      opacity: 0.5;
    }

    &::after {
      border: none;
    }
  }
}
</style>
