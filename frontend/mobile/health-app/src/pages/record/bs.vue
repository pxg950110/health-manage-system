<template>
  <view class="record-bs-page">
    <view class="record-card">
      <view class="card-header">
        <text class="title">记录血糖</text>
        <text class="date">{{ currentDate }}</text>
      </view>

      <!-- 血糖输入 -->
      <view class="bs-input-section">
        <view class="input-wrapper">
          <text class="input-icon">🩸</text>
          <input
            class="bs-input"
            type="digit"
            v-model="bloodSugar"
            placeholder="请输入血糖值"
            maxlength="5"
          />
          <text class="unit">mmol/L</text>
        </view>

        <!-- 测量时段选择 -->
        <view class="time-type-selector">
          <view
            class="type-item"
            :class="{ active: timeType === item.value }"
            v-for="item in timeTypes"
            :key="item.value"
            @click="selectTimeType(item.value)"
          >
            <text class="type-icon">{{ item.icon }}</text>
            <text class="type-label">{{ item.label }}</text>
          </view>
        </view>
      </view>

      <!-- 血糖状态 -->
      <view class="bs-status" :class="bsStatus.level" v-if="bloodSugar">
        <text class="status-icon">{{ bsStatus.icon }}</text>
        <view class="status-info">
          <text class="status-title">{{ bsStatus.title }}</text>
          <text class="status-desc">{{ bsStatus.desc }}</text>
        </view>
      </view>

      <!-- 参考范围 -->
      <view class="reference-range">
        <text class="range-title">参考范围 (mmol/L)</text>
        <view class="range-list">
          <view class="range-item">
            <text class="range-label">空腹</text>
            <text class="range-value">3.9 - 6.1</text>
          </view>
          <view class="range-item">
            <text class="range-label">餐后2小时</text>
            <text class="range-value">&lt; 7.8</text>
          </view>
        </view>
      </view>

      <!-- 其他信息 -->
      <view class="extra-info">
        <view class="info-item">
          <text class="info-label">测量时间</text>
          <picker mode="time" :value="measureTime" @change="onTimeChange">
            <view class="picker-value">{{ measureTime }}</view>
          </picker>
        </view>

        <view class="info-item full">
          <text class="info-label">备注</text>
          <textarea
            class="textarea-input"
            v-model="notes"
            placeholder="可输入症状、用药情况、饮食情况等备注信息"
            maxlength="200"
          ></textarea>
        </view>
      </view>

      <!-- 操作按钮 -->
      <view class="actions">
        <button class="btn-cancel" @click="goBack">取消</button>
        <button class="btn-save" @click="saveRecord" :disabled="saving">
          {{ saving ? '保存中...' : '保存记录' }}
        </button>
      </view>
    </view>

    <!-- 历史记录 -->
    <view class="history-section">
      <view class="section-header">
        <text class="title">最近记录</text>
      </view>

      <view class="history-list">
        <view class="history-item" :class="'status-' + item.status" v-for="item in historyList" :key="item.id">
          <view class="history-value">
            <text class="value">🩸 {{ item.value }}</text>
            <text class="unit">mmol/L</text>
          </view>
          <view class="history-info">
            <text class="history-type">{{ item.timeType }}</text>
            <text class="history-time">{{ item.measureTime }} {{ item.measureDate }}</text>
          </view>
          <view class="history-status" :class="item.status">
            {{ item.statusText }}
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'

const bloodSugar = ref('')
const timeType = ref('fasting')
const measureTime = ref(`${String(new Date().getHours()).padStart(2, '0')}:${String(new Date().getMinutes()).padStart(2, '0')}`)
const notes = ref('')
const saving = ref(false)
const historyList = ref([])

const timeTypes = [
  { label: '空腹', value: 'fasting', icon: '🌅' },
  { label: '早餐后', value: 'after_breakfast', icon: '🍳' },
  { label: '午餐前', value: 'before_lunch', icon: '🕛' },
  { label: '午餐后', value: 'after_lunch', icon: '🍽️' },
  { label: '晚餐前', value: 'before_dinner', icon: '🕕' },
  { label: '晚餐后', value: 'after_dinner', icon: '🌙' },
  { label: '睡前', value: 'before_bed', icon: '🛏️' }
]

const currentDate = computed(() => {
  const date = new Date()
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
})

// 血糖状态判断
const bsStatus = computed(() => {
  const value = Number(bloodSugar.value) || 0

  if (!value) {
    return { level: '', icon: '', title: '', desc: '' }
  }

  const isFasting = timeType.value === 'fasting'

  if (value < 3.9) {
    return {
      level: 'danger',
      icon: '⚠️',
      title: '低血糖',
      desc: '血糖偏低，请及时补充糖分！'
    }
  }

  if (isFasting) {
    if (value >= 7.0) {
      return {
        level: 'warning',
        icon: '⚠️',
        title: '血糖偏高',
        desc: '空腹血糖偏高，建议咨询医生'
      }
    }
  } else {
    if (value >= 11.1) {
      return {
        level: 'warning',
        icon: '⚠️',
        title: '血糖偏高',
        desc: '餐后血糖偏高，建议咨询医生'
      }
    }
  }

  return {
    level: 'normal',
    icon: '✓',
    title: '血糖正常',
    desc: '继续保持良好的饮食习惯'
  }
})

const selectTimeType = (value) => {
  timeType.value = value
}

const onTimeChange = (e) => {
  measureTime.value = e.detail.value
}

const loadHistory = async () => {
  try {
    const data = await api.patient.getBloodSugarRecords({ limit: 5 })
    if (data?.length) {
      const typeLabels = {
        fasting: '空腹',
        after_breakfast: '早餐后',
        before_lunch: '午餐前',
        after_lunch: '午餐后',
        before_dinner: '晚餐前',
        after_dinner: '晚餐后',
        before_bed: '睡前'
      }

      historyList.value = data.map(item => ({
        ...item,
        timeType: typeLabels[item.timeType] || '其他',
        status: getBsStatus(item.value, item.timeType),
        statusText: getBsStatusText(item.value, item.timeType)
      }))
    }
  } catch (error) {
    console.error('Load history error:', error)
  }
}

const getBsStatus = (value, type) => {
  if (value < 3.9) return 'danger'
  if (type === 'fasting' && value >= 7.0) return 'warning'
  if (type !== 'fasting' && value >= 11.1) return 'warning'
  return 'normal'
}

const getBsStatusText = (value, type) => {
  if (value < 3.9) return '偏低'
  if (type === 'fasting' && value >= 7.0) return '偏高'
  if (type !== 'fasting' && value >= 11.1) return '偏高'
  return '正常'
}

const saveRecord = async () => {
  if (!bloodSugar.value) {
    uni.showToast({
      title: '请输入血糖值',
      icon: 'none'
    })
    return
  }

  const value = Number(bloodSugar.value)

  if (value < 0.5 || value > 30) {
    uni.showToast({
      title: '请输入正确的血糖值',
      icon: 'none'
    })
    return
  }

  try {
    saving.value = true

    const recordData = {
      value: value,
      measureDate: currentDate.value,
      measureTime: measureTime.value,
      timeType: timeType.value,
      notes: notes.value
    }

    await api.patient.recordBloodSugar(recordData)

    uni.showToast({
      title: '保存成功',
      icon: 'success'
    })

    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (error) {
    console.error('Save record error:', error)
  } finally {
    saving.value = false
  }
}

const goBack = () => {
  uni.navigateBack()
}

onMounted(() => {
  loadHistory()
})
</script>

<style lang="scss" scoped>
.record-bs-page {
  min-height: 100vh;
  background: #F8F9FA;
  padding: 30rpx;
}

.record-card {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 40rpx;
  margin-bottom: 30rpx;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 40rpx;

    .title {
      font-size: 36rpx;
      font-weight: bold;
      color: #333;
    }

    .date {
      font-size: 26rpx;
      color: #999;
    }
  }

  .bs-input-section {
    margin-bottom: 30rpx;

    .input-wrapper {
      display: flex;
      align-items: center;
      justify-content: center;
      background: #F8F9FA;
      border-radius: 20rpx;
      padding: 30rpx;
      margin-bottom: 30rpx;

      .input-icon {
        font-size: 48rpx;
        margin-right: 16rpx;
      }

      .bs-input {
        flex: 1;
        text-align: center;
        font-size: 72rpx;
        font-weight: bold;
        color: #52C41A;
      }

      .unit {
        font-size: 28rpx;
        color: #999;
        margin-left: 16rpx;
      }
    }

    .time-type-selector {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16rpx;

      .type-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 20rpx 12rpx;
        background: #F8F9FA;
        border-radius: 12rpx;
        border: 2rpx solid transparent;
        transition: all 0.3s;

        &.active {
          background: linear-gradient(135deg, rgba(82, 196, 26, 0.15) 0%, rgba(82, 196, 26, 0.05) 100%);
          border-color: #52C41A;
          box-shadow: 0 2rpx 8rpx rgba(82, 196, 26, 0.2);
        }

        .type-icon {
          font-size: 32rpx;
          margin-bottom: 8rpx;
        }

        .type-label {
          font-size: 22rpx;
          color: #666;
        }
      }
    }
  }

  .bs-status {
    display: flex;
    align-items: center;
    padding: 24rpx;
    border-radius: 16rpx;
    margin-bottom: 30rpx;

    &.normal {
      background: linear-gradient(135deg, rgba(82, 196, 26, 0.15) 0%, rgba(82, 196, 26, 0.05) 100%);
      border-left: 4rpx solid #52C41A;
    }

    &.warning {
      background: linear-gradient(135deg, rgba(250, 173, 20, 0.15) 0%, rgba(250, 173, 20, 0.05) 100%);
      border-left: 4rpx solid #FAAD14;
    }

    &.danger {
      background: linear-gradient(135deg, rgba(255, 77, 79, 0.15) 0%, rgba(255, 77, 79, 0.05) 100%);
      border-left: 4rpx solid #FF4D4F;
    }

    .status-icon {
      font-size: 48rpx;
      margin-right: 20rpx;
    }

    .status-info {
      flex: 1;
      display: flex;
      flex-direction: column;

      .status-title {
        font-size: 28rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 8rpx;
      }

      .status-desc {
        font-size: 24rpx;
        color: #666;
      }
    }
  }

  .reference-range {
    background: #F8F9FA;
    border-radius: 12rpx;
    padding: 20rpx;
    margin-bottom: 30rpx;

    .range-title {
      display: block;
      font-size: 24rpx;
      color: #999;
      margin-bottom: 16rpx;
    }

    .range-list {
      display: flex;
      justify-content: space-around;

      .range-item {
        display: flex;
        flex-direction: column;
        align-items: center;

        .range-label {
          font-size: 24rpx;
          color: #666;
          margin-bottom: 8rpx;
        }

        .range-value {
          font-size: 26rpx;
          color: #52C41A;
          font-weight: bold;
        }
      }
    }
  }

  .extra-info {
    margin-bottom: 30rpx;

    .info-item {
      display: flex;
      align-items: center;
      padding: 24rpx 0;
      border-bottom: 1rpx solid #F0F0F0;

      &.full {
        flex-direction: column;
        align-items: stretch;
      }

      &:last-child {
        border-bottom: none;
      }

      .info-label {
        width: 160rpx;
        font-size: 28rpx;
        color: #666;
      }

      .picker-value {
        flex: 1;
        text-align: right;
        font-size: 28rpx;
        color: #333;
      }

      .textarea-input {
        flex: 1;
        min-height: 120rpx;
        background: #F8F9FA;
        border-radius: 12rpx;
        padding: 16rpx;
        font-size: 28rpx;
        margin-top: 16rpx;
      }
    }
  }

  .actions {
    display: flex;
    gap: 20rpx;

    button {
      flex: 1;
      height: 88rpx;
      border-radius: 44rpx;
      font-size: 32rpx;
      border: none;

      &.btn-cancel {
        background: #F5F5F5;
        color: #666;
      }

      &.btn-save {
        background: #52C41A;
        color: #FFFFFF;
      }

      &[disabled] {
        opacity: 0.7;
      }

      &::after {
        border: none;
      }
    }
  }
}

.history-section {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 30rpx;

  .section-header {
    margin-bottom: 20rpx;

    .title {
      font-size: 28rpx;
      color: #999;
    }
  }

  .history-list {
    .history-item {
      display: flex;
      align-items: center;
      padding: 24rpx 0;
      padding-left: 16rpx;
      border-bottom: 1rpx solid #F0F0F0;
      border-left: 4rpx solid transparent;

      &:last-child {
        border-bottom: none;
      }

      &.status-normal {
        border-left-color: #52C41A;
      }

      &.status-warning {
        border-left-color: #FAAD14;
      }

      &.status-danger {
        border-left-color: #FF4D4F;
      }

      .history-value {
        width: 160rpx;

        .value {
          font-size: 36rpx;
          font-weight: bold;
          color: #52C41A;
        }

        .unit {
          font-size: 22rpx;
          color: #999;
          margin-left: 4rpx;
        }
      }

      .history-info {
        flex: 1;
        display: flex;
        flex-direction: column;

        .history-type {
          font-size: 24rpx;
          color: #4F95FF;
          margin-bottom: 4rpx;
        }

        .history-time {
          font-size: 24rpx;
          color: #999;
        }
      }

      .history-status {
        padding: 6rpx 12rpx;
        border-radius: 8rpx;
        font-size: 24rpx;

        &.normal {
          background: rgba(82, 196, 26, 0.1);
          color: #52C41A;
        }

        &.warning {
          background: rgba(250, 173, 20, 0.1);
          color: #FAAD14;
        }

        &.danger {
          background: rgba(255, 77, 79, 0.1);
          color: #FF4D4F;
        }
      }
    }
  }
}
</style>
