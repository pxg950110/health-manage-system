<template>
  <view class="record-weight-page">
    <view class="record-card">
      <view class="card-header">
        <text class="title">记录体重</text>
        <text class="date">{{ currentDate }}</text>
      </view>

      <!-- 体重输入 -->
      <view class="weight-input-section">
        <view class="input-wrapper">
          <text class="input-icon">⚖️</text>
          <input
            class="weight-input"
            type="digit"
            v-model="weight"
            placeholder="请输入体重"
            maxlength="5"
          />
          <text class="unit">kg</text>
        </view>

        <!-- BMI 计算 -->
        <view class="bmi-display" v-if="weight && userHeight">
          <text class="bmi-label">BMI: </text>
          <text class="bmi-value" :class="bmiStatus.level">{{ bmiValue }}</text>
          <text class="bmi-status">({{ bmiStatus.text }})</text>
        </view>

        <!-- BMI 可视化刻度条 -->
        <view class="bmi-scale" v-if="weight && userHeight">
          <view class="scale-bar">
            <view class="scale-section underweight" style="flex: 1"></view>
            <view class="scale-section normal" style="flex: 1.6"></view>
            <view class="scale-section overweight" style="flex: 1.1"></view>
            <view class="scale-section obese" style="flex: 1.3"></view>
            <view class="scale-marker" :style="{ left: bmiMarkerPosition }">
              <view class="marker-dot"></view>
            </view>
          </view>
          <view class="scale-labels">
            <text class="scale-label">偏瘦</text>
            <text class="scale-label">正常</text>
            <text class="scale-label">超重</text>
            <text class="scale-label">肥胖</text>
          </view>
        </view>
      </view>

      <!-- 健康建议 -->
      <view class="health-tip" :class="bmiStatus.level" v-if="weight && userHeight">
        <text class="tip-icon">💡</text>
        <text class="tip-text">{{ bmiStatus.tip }}</text>
      </view>

      <!-- 其他信息 -->
      <view class="extra-info">
        <view class="info-item">
          <text class="info-label">测量时间</text>
          <picker mode="time" :value="measureTime" @change="onTimeChange">
            <view class="picker-value">{{ measureTime }}</view>
          </picker>
        </view>

        <view class="info-item">
          <text class="info-label">身体状态</text>
          <picker :range="bodyStates" :value="bodyStateIndex" @change="onBodyStateChange">
            <view class="picker-value">{{ bodyStates[bodyStateIndex] }}</view>
          </picker>
        </view>

        <view class="info-item full">
          <text class="info-label">备注</text>
          <textarea
            class="textarea-input"
            v-model="notes"
            placeholder="可输入运动、饮食等情况"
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

    <!-- 趋势图 -->
    <view class="trend-section">
      <view class="section-header">
        <text class="title">体重趋势</text>
        <text class="period">最近7天</text>
      </view>
      <view class="trend-chart">
        <view class="chart-placeholder">
          <text class="chart-icon">📈</text>
          <text class="chart-text">体重趋势图</text>
          <text class="chart-desc">最近7天记录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'

const weight = ref('')
const userHeight = ref(170) // 用户身高（cm）
const measureTime = ref(`${String(new Date().getHours()).padStart(2, '0')}:${String(new Date().getMinutes()).padStart(2, '0')}`)
const bodyStates = ['正常', '运动后', '饭后', '起床后']
const bodyStateIndex = ref(0)
const notes = ref('')
const saving = ref(false)

// 图表数据
const chartData = ref({ categories: [], series: [{ data: [] }] })
const chartOpts = {
  color: ['#4F95FF'],
  padding: [10, 10, 0, 10],
  enableScroll: false,
  xAxis: { disableGrid: true },
  yAxis: { gridType: 'dash', dashLength: 2 }
}

const currentDate = computed(() => {
  const date = new Date()
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
})

// BMI 计算
const bmiValue = computed(() => {
  if (!weight.value || !userHeight.value) return '--'
  const w = Number(weight.value)
  const h = userHeight.value / 100
  const bmi = w / (h * h)
  return bmi.toFixed(1)
})

// BMI 状态
const bmiStatus = computed(() => {
  const bmi = Number(bmiValue.value)

  if (bmi < 18.5) {
    return {
      level: 'warning',
      text: '偏瘦',
      tip: '您的体重偏轻，建议适当增加营养摄入，配合适量运动增肌。'
    }
  }

  if (bmi < 24) {
    return {
      level: 'normal',
      text: '正常',
      tip: '您的体重在正常范围，继续保持良好的生活方式！'
    }
  }

  if (bmi < 28) {
    return {
      level: 'warning',
      text: '超重',
      tip: '您的体重略微超标，建议控制饮食，增加运动量。'
    }
  }

  return {
    level: 'danger',
    text: '肥胖',
    tip: '您的体重超标较多，建议咨询医生或营养师制定减重计划。'
  }
})

// BMI 刻度标记位置
const bmiMarkerPosition = computed(() => {
  const bmi = Number(bmiValue.value)
  if (!bmi) return '50%'

  // BMI 范围: 15(偏瘦下限) - 35(肥胖上限)
  const minBMI = 15
  const maxBMI = 35
  const clampedBMI = Math.max(minBMI, Math.min(maxBMI, bmi))
  const percentage = ((clampedBMI - minBMI) / (maxBMI - minBMI)) * 100

  return `${percentage}%`
})

const onTimeChange = (e) => {
  measureTime.value = e.detail.value
}

const onBodyStateChange = (e) => {
  bodyStateIndex.value = e.detail.value
}

const loadTrendData = async () => {
  try {
    const data = await api.patient.getWeightRecords({ limit: 7 })
    if (data?.length) {
      chartData.value = {
        categories: data.map(d => d.date.slice(5)).reverse(),
        series: [{
          data: data.map(d => d.value).reverse()
        }]
      }
    }
  } catch (error) {
    console.error('Load trend error:', error)
  }
}

const saveRecord = async () => {
  if (!weight.value) {
    uni.showToast({
      title: '请输入体重',
      icon: 'none'
    })
    return
  }

  const w = Number(weight.value)

  if (w < 20 || w > 200) {
    uni.showToast({
      title: '请输入正确的体重',
      icon: 'none'
    })
    return
  }

  try {
    saving.value = true

    const recordData = {
      value: w,
      measureDate: currentDate.value,
      measureTime: measureTime.value,
      bodyState: bodyStates[bodyStateIndex.value],
      notes: notes.value
    }

    await api.patient.recordWeight(recordData)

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
  // 获取用户身高
  api.patient.getProfile().then(info => {
    if (info?.height) {
      userHeight.value = info.height
    }
  })

  loadTrendData()
})
</script>

<style lang="scss" scoped>
.record-weight-page {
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

  .weight-input-section {
    margin-bottom: 30rpx;

    .input-wrapper {
      display: flex;
      align-items: center;
      justify-content: center;
      background: #F8F9FA;
      border-radius: 20rpx;
      padding: 30rpx;
      margin-bottom: 20rpx;

      .input-icon {
        font-size: 48rpx;
        margin-right: 16rpx;
      }

      .weight-input {
        flex: 1;
        text-align: center;
        font-size: 72rpx;
        font-weight: bold;
        color: #4F95FF;
      }

      .unit {
        font-size: 28rpx;
        color: #999;
        margin-left: 16rpx;
      }
    }

    .bmi-display {
      text-align: center;
      padding: 20rpx;

      .bmi-label {
        font-size: 28rpx;
        color: #666;
      }

      .bmi-value {
        font-size: 36rpx;
        font-weight: bold;
        margin: 0 8rpx;

        &.normal {
          color: #52C41A;
        }

        &.warning {
          color: #FAAD14;
        }

        &.danger {
          color: #FF4D4F;
        }
      }

      .bmi-status {
        font-size: 26rpx;
        color: #999;
      }
    }

    .bmi-scale {
      margin-top: 30rpx;
      padding: 0 20rpx;

      .scale-bar {
        position: relative;
        display: flex;
        height: 16rpx;
        border-radius: 8rpx;
        overflow: hidden;
        margin-bottom: 16rpx;

        .scale-section {
          height: 100%;

          &.underweight {
            background: #4F95FF;
          }

          &.normal {
            background: #52C41A;
          }

          &.overweight {
            background: #FAAD14;
          }

          &.obese {
            background: #FF4D4F;
          }
        }

        .scale-marker {
          position: absolute;
          top: -8rpx;
          transform: translateX(-50%);
          z-index: 2;

          .marker-dot {
            width: 8rpx;
            height: 32rpx;
            background: #333;
            border-radius: 4rpx;
            box-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.2);
          }
        }
      }

      .scale-labels {
        display: flex;
        justify-content: space-between;
        padding: 0 4rpx;

        .scale-label {
          font-size: 22rpx;
          color: #999;
        }
      }
    }
  }

  .health-tip {
    display: flex;
    align-items: center;
    padding: 20rpx;
    border-radius: 12rpx;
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

    .tip-icon {
      font-size: 32rpx;
      margin-right: 12rpx;
    }

    .tip-text {
      flex: 1;
      font-size: 24rpx;
      color: #666;
      line-height: 1.5;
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

.trend-section {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 30rpx;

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

  .trend-chart {
    height: 300rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #F8F9FA;
    border-radius: 16rpx;

    .chart-placeholder {
      display: flex;
      flex-direction: column;
      align-items: center;

      .chart-icon {
        font-size: 64rpx;
        margin-bottom: 16rpx;
      }

      .chart-text {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 8rpx;
      }

      .chart-desc {
        font-size: 24rpx;
        color: #999;
      }
    }
  }
}
</style>
