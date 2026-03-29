<template>
  <view class="record-bp-page">
    <view class="record-card">
      <view class="card-header">
        <text class="title">记录血压</text>
        <text class="date">{{ currentDate }}</text>
      </view>

      <!-- 血压输入 -->
      <view class="bp-input-section">
        <view class="input-display">
          <view class="bp-value">
            <input
              class="value-input"
              type="number"
              v-model="systolic"
              placeholder="120"
              maxlength="3"
            />
            <text class="unit">mmHg</text>
          </view>
          <text class="separator">/</text>
          <view class="bp-value diastolic">
            <input
              class="value-input"
              type="number"
              v-model="diastolic"
              placeholder="80"
              maxlength="3"
            />
            <text class="unit">mmHg</text>
          </view>
        </view>
        <view class="bp-labels">
          <text class="label"><text class="label-icon">🩸</text> 收缩压 (高压)</text>
          <text class="label"><text class="label-icon">❤️</text> 舒张压 (低压)</text>
        </view>
      </view>

      <!-- 血压状态 -->
      <view class="bp-status" :class="bpStatus.level" v-if="systolic && diastolic">
        <text class="status-icon">{{ bpStatus.icon }}</text>
        <view class="status-info">
          <text class="status-title">{{ bpStatus.title }}</text>
          <text class="status-desc">{{ bpStatus.desc }}</text>
        </view>
      </view>

      <!-- 其他信息 -->
      <view class="extra-info">
        <view class="info-item">
          <text class="info-label">测量时间</text>
          <picker mode="time" :value="measureTime" @change="onTimeChange">
            <view class="picker-value">
              {{ measureTime }}
            </view>
          </picker>
        </view>

        <view class="info-item">
          <text class="info-label">测量部位</text>
          <picker :range="bodyParts" :value="bodyPartIndex" @change="onBodyPartChange">
            <view class="picker-value">
              {{ bodyParts[bodyPartIndex] }}
            </view>
          </picker>
        </view>

        <view class="info-item">
          <text class="info-label">体位</text>
          <picker :range="positions" :value="positionIndex" @change="onPositionChange">
            <view class="picker-value">
              {{ positions[positionIndex] }}
            </view>
          </picker>
        </view>

        <view class="info-item full">
          <text class="info-label">备注</text>
          <textarea
            class="textarea-input"
            v-model="notes"
            placeholder="可输入症状、用药情况等备注信息"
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
        <view
          class="history-item"
          :class="'status-' + item.status"
          v-for="item in historyList"
          :key="item.id"
        >
          <view class="history-value">
            <text class="bp-icon">🩸</text> {{ item.systolic }}/{{ item.diastolic }}
          </view>
          <view class="history-info">
            <text class="history-time">
              <text class="heart-icon">❤️</text> {{ item.pulse || '--' }} bpm
            </text>
            <text class="history-date">{{ item.measureTime }} {{ item.measureDate }}</text>
          </view>
          <view class="history-status" :class="item.status">
            {{ item.statusText }}
          </view>
        </view>
      </view>
    </view>

    <!-- 血压趋势图 -->
    <view class="trend-section">
      <view class="section-header">
        <text class="title">血压趋势</text>
        <text class="period">最近7天</text>
      </view>
      <health-chart
        type="line"
        :chart-data="bpTrendData"
        :height="250"
        canvas-id="bpTrendChart"
      />
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'
import HealthChart from '@/components/health-chart.vue'

const systolic = ref('')
const diastolic = ref('')
const measureTime = ref(`${String(new Date().getHours()).padStart(2, '0')}:${String(new Date().getMinutes()).padStart(2, '0')}`)
const bodyParts = ['左臂', '右臂']
const bodyPartIndex = ref(0)
const positions = ['坐位', '卧位', '站位']
const positionIndex = ref(0)
const notes = ref('')
const saving = ref(false)
const historyList = ref([])

// 血压趋势图数据 - 7天
const bpTrendData = {
  categories: ['3/23', '3/24', '3/25', '3/26', '3/27', '3/28', '3/29'],
  series: [
    { name: '收缩压', data: [138, 132, 140, 135, 128, 130, 136] },
    { name: '舒张压', data: [86, 84, 90, 88, 82, 85, 86] }
  ]
}

const currentDate = computed(() => {
  const date = new Date()
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
})

// 血压状态判断
const bpStatus = computed(() => {
  const sys = Number(systolic.value) || 0
  const dia = Number(diastolic.value) || 0

  if (!sys || !dia) {
    return { level: '', icon: '', title: '', desc: '' }
  }

  if (sys >= 180 || dia >= 110) {
    return {
      level: 'danger',
      icon: '⚠️',
      title: '高血压危象',
      desc: '血压极高，请立即就医！'
    }
  }

  if (sys >= 140 || dia >= 90) {
    return {
      level: 'warning',
      icon: '⚠️',
      title: '血压偏高',
      desc: '建议咨询医生，注意监测'
    }
  }

  if (sys < 90 || dia < 60) {
    return {
      level: 'warning',
      icon: '⚠️',
      title: '血压偏低',
      desc: '请注意休息，适当补充水分'
    }
  }

  return {
    level: 'normal',
    icon: '✓',
    title: '血压正常',
    desc: '保持良好的生活习惯'
  }
})

// 时间变更
const onTimeChange = (e) => {
  measureTime.value = e.detail.value
}

const onBodyPartChange = (e) => {
  bodyPartIndex.value = e.detail.value
}

const onPositionChange = (e) => {
  positionIndex.value = e.detail.value
}

// 加载历史记录
const loadHistory = async () => {
  try {
    const data = await api.patient.getBloodPressureRecords({ limit: 5 })
    if (data?.length) {
      historyList.value = data.map(item => ({
        ...item,
        status: getBpStatus(item.systolic, item.diastolic),
        statusText: getBpStatusText(item.systolic, item.diastolic)
      }))
    }
  } catch (error) {
    console.error('Load history error:', error)
  }
}

const getBpStatus = (sys, dia) => {
  if (sys >= 140 || dia >= 90 || sys < 90 || dia < 60) return 'warning'
  return 'normal'
}

const getBpStatusText = (sys, dia) => {
  if (sys >= 140 || dia >= 90) return '偏高'
  if (sys < 90 || dia < 60) return '偏低'
  return '正常'
}

// 保存记录
const saveRecord = async () => {
  if (!systolic.value || !diastolic.value) {
    uni.showToast({
      title: '请输入血压值',
      icon: 'none'
    })
    return
  }

  const sys = Number(systolic.value)
  const dia = Number(diastolic.value)

  if (sys < 50 || sys > 300 || dia < 30 || dia > 200) {
    uni.showToast({
      title: '请输入正确的血压值',
      icon: 'none'
    })
    return
  }

  try {
    saving.value = true

    const recordData = {
      systolic: sys,
      diastolic: dia,
      measureDate: currentDate.value,
      measureTime: measureTime.value,
      bodyPart: bodyParts[bodyPartIndex.value],
      position: positions[positionIndex.value],
      notes: notes.value
    }

    await api.patient.recordBloodPressure(recordData)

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
.record-bp-page {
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

  .bp-input-section {
    margin-bottom: 40rpx;

    .input-display {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 24rpx;
      margin-bottom: 24rpx;

      .bp-value {
        display: flex;
        flex-direction: column;
        align-items: center;
        width: 240rpx;

        .value-input {
          width: 100%;
          text-align: center;
          font-size: 80rpx;
          font-weight: bold;
          color: #333;
          line-height: 1;
        }

        .unit {
          font-size: 24rpx;
          color: #999;
          margin-top: 8rpx;
        }

        &.diastolic {
          .value-input {
            color: #4F95FF;
          }
        }
      }

      .separator {
        font-size: 80rpx;
        color: #DDD;
        font-weight: 300;
      }
    }

    .bp-labels {
      display: flex;
      justify-content: center;
      gap: 100rpx;

      .label {
        font-size: 24rpx;
        color: #999;

        .label-icon {
          margin-right: 4rpx;
        }
      }
    }

    .heart-icon {
      display: inline-block;
      animation: pulse 1.5s ease-in-out infinite;
    }

    @keyframes pulse {
      0%, 100% {
        transform: scale(1);
      }
      50% {
        transform: scale(1.1);
      }
    }
  }

  .bp-status {
    display: flex;
    align-items: center;
    padding: 24rpx;
    border-radius: 16rpx;
    margin-bottom: 40rpx;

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

  .extra-info {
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
    margin-top: 40rpx;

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
        background: #4F95FF;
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
      border-bottom: 1rpx solid #F0F0F0;
      border-left: 4rpx solid transparent;
      padding-left: 16rpx;

      &:last-child {
        border-bottom: none;
      }

      &.status-normal {
        border-left-color: #52C41A;
      }

      &.status-warning {
        border-left-color: #FAAD14;
      }

      .history-value {
        width: 160rpx;
        font-size: 36rpx;
        font-weight: bold;
        color: #333;
      }

      .history-info {
        flex: 1;
        display: flex;
        flex-direction: column;

        .history-time {
          font-size: 26rpx;
          color: #666;
          margin-bottom: 4rpx;
        }

        .history-date {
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
      }
    }
  }
}

.trend-section {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 30rpx;
  margin-top: 30rpx;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;

    .title {
      font-size: 28rpx;
      color: #999;
    }

    .period {
      font-size: 24rpx;
      color: #4F95FF;
    }
  }
}
</style>
