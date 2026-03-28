<template>
  <view class="followup-detail-page">
    <!-- 加载状态 -->
    <view class="loading-state" v-if="loading">
      <text class="loading-spinner"></text>
      <text>加载中...</text>
    </view>

    <!-- 内容区域 -->
    <view class="detail-content" v-else-if="followupData">
      <!-- 随访信息卡片 -->
      <view class="info-card">
        <view class="card-header">
          <text class="title">{{ followupData.title }}</text>
          <view class="status" :class="followupData.status">
            {{ statusText[followupData.status] }}
          </view>
        </view>

        <view class="info-grid">
          <view class="grid-item">
            <text class="label">随访类型</text>
            <text class="value">{{ followupData.type }}</text>
          </view>
          <view class="grid-item">
            <text class="label">计划时间</text>
            <text class="value">{{ followupData.scheduledDate }}</text>
          </view>
          <view class="grid-item">
            <text class="label">随访医生</text>
            <text class="value">{{ followupData.doctor || '--' }}</text>
          </view>
          <view class="grid-item">
            <text class="label">随访方式</text>
            <text class="value">{{ followupData.method || '电话' }}</text>
          </view>
        </view>

        <view class="followup-target" v-if="followupData.target">
          <text class="section-title">随访目标</text>
          <text class="target-text">{{ followupData.target }}</text>
        </view>

        <view class="followup-notes" v-if="followupData.notes">
          <text class="section-title">备注说明</text>
          <text class="notes-text">{{ followupData.notes }}</text>
        </view>
      </view>

      <!-- 随访表单（待完成状态） -->
      <view class="form-card" v-if="followupData.status === 'pending'">
        <view class="card-header">
          <text class="title">随访记录</text>
        </view>

        <view class="form-section">
          <view class="section-title">生命体征</view>

          <!-- 血压 -->
          <view class="form-item">
            <text class="form-label">血压 (mmHg)</text>
            <view class="bp-input">
              <input
                class="input"
                type="number"
                v-model="formData.systolic"
                placeholder="收缩压"
              />
              <text class="separator">/</text>
              <input
                class="input"
                type="number"
                v-model="formData.diastolic"
                placeholder="舒张压"
              />
            </view>
          </view>

          <!-- 血糖 -->
          <view class="form-item">
            <text class="form-label">血糖 (mmol/L)</text>
            <input
              class="input"
              type="digit"
              v-model="formData.bloodSugar"
              placeholder="请输入血糖值"
            />
          </view>

          <!-- 心率 -->
          <view class="form-item">
            <text class="form-label">心率 (次/分)</text>
            <input
              class="input"
              type="number"
              v-model="formData.heartRate"
              placeholder="请输入心率"
            />
          </view>

          <!-- 体重 -->
          <view class="form-item">
            <text class="form-label">体重 (kg)</text>
            <input
              class="input"
              type="digit"
              v-model="formData.weight"
              placeholder="请输入体重"
            />
          </view>
        </view>

        <view class="form-section">
          <view class="section-title">症状评估</view>

          <view class="symptom-list">
            <view
              class="symptom-item"
              v-for="symptom in symptomList"
              :key="symptom.id"
              @click="toggleSymptom(symptom.id)"
            >
              <view class="symptom-checkbox" :class="{ checked: formData.symptoms.includes(symptom.id) }">
                <text class="checkbox-icon" v-if="formData.symptoms.includes(symptom.id)">✓</text>
              </view>
              <text class="symptom-label">{{ symptom.name }}</text>
            </view>
          </view>

          <view class="form-item">
            <text class="form-label">其他症状</text>
            <textarea
              class="textarea"
              v-model="formData.otherSymptoms"
              placeholder="请描述其他症状"
              maxlength="200"
            ></textarea>
          </view>
        </view>

        <view class="form-section">
          <view class="section-title">用药情况</view>

          <view class="form-item">
            <text class="form-label">是否按时服药</text>
            <radio-group @change="onMedicationChange">
              <label class="radio-label">
                <radio value="yes" :checked="formData.medicationCompliance === 'yes'" color="#4F95FF" />
                <text>是</text>
              </label>
              <label class="radio-label">
                <radio value="no" :checked="formData.medicationCompliance === 'no'" color="#4F95FF" />
                <text>否</text>
              </label>
              <label class="radio-label">
                <radio value="partial" :checked="formData.medicationCompliance === 'partial'" color="#4F95FF" />
                <text>偶尔漏服</text>
              </label>
            </radio-group>
          </view>

          <view class="form-item" v-if="formData.medicationCompliance !== 'yes'">
            <text class="form-label">漏服原因</text>
            <textarea
              class="textarea"
              v-model="formData.medicationNotes"
              placeholder="请说明漏服原因"
              maxlength="200"
            ></textarea>
          </view>
        </view>

        <view class="form-section">
          <view class="section-title">随访小结</view>

          <view class="form-item">
            <text class="form-label">本次随访情况</text>
            <textarea
              class="textarea"
              v-model="formData.summary"
              placeholder="请记录本次随访情况"
              maxlength="500"
            ></textarea>
          </view>

          <view class="form-item">
            <text class="form-label">下次随访计划</text>
            <picker mode="date" @change="onNextDateChange">
              <view class="picker-value">
                {{ formData.nextFollowupDate || '请选择下次随访日期' }}
              </view>
            </picker>
          </view>
        </view>

        <view class="form-actions">
          <button class="action-btn primary" @click="submitFollowup" :disabled="submitting">
            {{ submitting ? '提交中...' : '提交随访' }}
          </button>
          <button class="action-btn" @click="saveDraft" :disabled="submitting">
            保存草稿
          </button>
        </view>
      </view>

      <!-- 已完成记录 -->
      <view class="record-card" v-if="followupData.status === 'completed' && followupData.record">
        <view class="card-header">
          <text class="title">随访记录</text>
          <text class="record-time">{{ followupData.completedAt }}</text>
        </view>

        <view class="record-content">
          <view class="record-item" v-if="followupData.record.vitalSigns">
            <text class="record-label">生命体征</text>
            <view class="vital-signs">
              <text v-if="followupData.record.vitalSigns.bloodPressure">
                血压: {{ followupData.record.vitalSigns.bloodPressure }}
              </text>
              <text v-if="followupData.record.vitalSigns.bloodSugar">
                血糖: {{ followupData.record.vitalSigns.bloodSugar }}
              </text>
              <text v-if="followupData.record.vitalSigns.heartRate">
                心率: {{ followupData.record.vitalSigns.heartRate }}
              </text>
            </view>
          </view>

          <view class="record-item" v-if="followupData.record.symptoms">
            <text class="record-label">症状</text>
            <text class="record-value">{{ followupData.record.symptoms }}</text>
          </view>

          <view class="record-item" v-if="followupData.record.summary">
            <text class="record-label">随访小结</text>
            <text class="record-value">{{ followupData.record.summary }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部操作栏 -->
    <view class="bottom-actions" v-if="followupData && followupData.status === 'pending'">
      <button class="action-btn primary" @click="scrollToForm" v-if="!showForm">
        开始随访
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services'

const loading = ref(true)
const followupData = ref(null)
const submitting = ref(false)
const showForm = ref(false)

// 表单数据
const formData = ref({
  systolic: '',
  diastolic: '',
  bloodSugar: '',
  heartRate: '',
  weight: '',
  symptoms: [],
  otherSymptoms: '',
  medicationCompliance: '',
  medicationNotes: '',
  summary: '',
  nextFollowupDate: ''
})

// 症状列表
const symptomList = [
  { id: 'headache', name: '头痛' },
  { id: 'dizziness', name: '头晕' },
  { id: 'fatigue', name: '疲劳' },
  { id: 'palpitation', name: '心悸' },
  { id: 'chest_pain', name: '胸痛' },
  { id: 'breath_shortness', name: '呼吸困难' },
  { id: 'edema', name: '水肿' },
  { id: 'nausea', name: '恶心' }
]

const statusText = {
  pending: '待完成',
  completed: '已完成',
  cancelled: '已取消',
  expired: '已过期'
}

// 加载随访详情
const loadDetail = async (id) => {
  try {
    loading.value = true
    const data = await api.followup.getDetail(id)
    followupData.value = data

    // 如果有草稿数据，回填表单
    if (data.draft) {
      Object.assign(formData.value, data.draft)
    }
  } catch (error) {
    console.error('Load detail error:', error)
    uni.showToast({
      title: '加载失败',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

// 切换症状选择
const toggleSymptom = (id) => {
  const index = formData.value.symptoms.indexOf(id)
  if (index > -1) {
    formData.value.symptoms.splice(index, 1)
  } else {
    formData.value.symptoms.push(id)
  }
}

// 用药情况变更
const onMedicationChange = (e) => {
  formData.value.medicationCompliance = e.detail.value
}

// 下次随访日期变更
const onNextDateChange = (e) => {
  formData.value.nextFollowupDate = e.detail.value
}

// 滚动到表单
const scrollToForm = () => {
  showForm.value = true
  uni.pageScrollTo({
    selector: '.form-card',
    duration: 300
  })
}

// 验证表单
const validateForm = () => {
  if (!formData.value.systolic || !formData.value.diastolic) {
    uni.showToast({
      title: '请输入血压值',
      icon: 'none'
    })
    return false
  }
  if (!formData.value.summary) {
    uni.showToast({
      title: '请填写随访小结',
      icon: 'none'
    })
    return false
  }
  return true
}

// 提交随访
const submitFollowup = async () => {
  if (!validateForm()) return

  try {
    submitting.value = true

    const submitData = {
      vitalSigns: {
        bloodPressure: `${formData.value.systolic}/${formData.value.diastolic}`,
        bloodSugar: formData.value.bloodSugar,
        heartRate: formData.value.heartRate,
        weight: formData.value.weight
      },
      symptoms: [
        ...formData.value.symptoms.map(id => {
          const symptom = symptomList.find(s => s.id === id)
          return symptom?.name
        }),
        formData.value.otherSymptoms
      ].filter(Boolean).join(', '),
      medicationCompliance: formData.value.medicationCompliance,
      medicationNotes: formData.value.medicationNotes,
      summary: formData.value.summary,
      nextFollowupDate: formData.value.nextFollowupDate
    }

    await api.followup.complete(followupData.value.id, submitData)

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

// 保存草稿
const saveDraft = async () => {
  try {
    submitting.value = true
    await api.followup.saveDraft(followupData.value.id, formData.value)

    uni.showToast({
      title: '草稿已保存',
      icon: 'success'
    })
  } catch (error) {
    console.error('Save draft error:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options

  if (options.id) {
    loadDetail(options.id)
  }

  if (options.action === 'start') {
    setTimeout(() => {
      scrollToForm()
    }, 500)
  }
})
</script>

<style lang="scss" scoped>
.followup-detail-page {
  min-height: 100vh;
  background: #F8F9FA;
  padding-bottom: 120rpx;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100vh;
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

.info-card,
.form-card,
.record-card {
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 30rpx;
  margin: 30rpx;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30rpx;
    padding-bottom: 20rpx;
    border-bottom: 1rpx solid #F0F0F0;

    .title {
      font-size: 36rpx;
      font-weight: bold;
      color: #333;
    }

    .status {
      padding: 8rpx 16rpx;
      border-radius: 8rpx;
      font-size: 24rpx;

      &.pending {
        background: rgba(250, 173, 20, 0.1);
        color: #FAAD14;
      }

      &.completed {
        background: rgba(82, 196, 26, 0.1);
        color: #52C41A;
      }

      &.cancelled,
      &.expired {
        background: rgba(153, 153, 153, 0.1);
        color: #999;
      }
    }

    .record-time {
      font-size: 24rpx;
      color: #999;
    }
  }
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30rpx;

  .grid-item {
    display: flex;
    flex-direction: column;

    .label {
      font-size: 24rpx;
      color: #999;
      margin-bottom: 8rpx;
    }

    .value {
      font-size: 28rpx;
      color: #333;
    }
  }
}

.followup-target,
.followup-notes {
  margin-top: 30rpx;
  padding-top: 30rpx;
  border-top: 1rpx solid #F0F0F0;

  .section-title {
    display: block;
    font-size: 26rpx;
    color: #999;
    margin-bottom: 16rpx;
  }

  .target-text,
  .notes-text {
    font-size: 28rpx;
    color: #333;
    line-height: 1.6;
  }
}

.form-section {
  margin-bottom: 40rpx;

  .section-title {
    display: block;
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 24rpx;
    padding-left: 16rpx;
    border-left: 6rpx solid #4F95FF;
  }
}

.form-item {
  margin-bottom: 30rpx;

  .form-label {
    display: block;
    font-size: 28rpx;
    color: #666;
    margin-bottom: 16rpx;
  }

  .input {
    width: 100%;
    height: 80rpx;
    background: #F8F9FA;
    border-radius: 12rpx;
    padding: 0 24rpx;
    font-size: 28rpx;
  }

  .textarea {
    width: 100%;
    min-height: 160rpx;
    background: #F8F9FA;
    border-radius: 12rpx;
    padding: 20rpx 24rpx;
    font-size: 28rpx;
  }

  .picker-value {
    height: 80rpx;
    background: #F8F9FA;
    border-radius: 12rpx;
    padding: 0 24rpx;
    display: flex;
    align-items: center;
    font-size: 28rpx;
    color: #333;
  }
}

.bp-input {
  display: flex;
  align-items: center;
  gap: 16rpx;

  .input {
    flex: 1;
  }

  .separator {
    font-size: 32rpx;
    color: #999;
  }
}

.symptom-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;

  .symptom-item {
    display: flex;
    align-items: center;
    padding: 20rpx;
    background: #F8F9FA;
    border-radius: 12rpx;

    .symptom-checkbox {
      width: 40rpx;
      height: 40rpx;
      border: 2rpx solid #DDD;
      border-radius: 8rpx;
      margin-right: 16rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.3s;

      &.checked {
        background: #4F95FF;
        border-color: #4F95FF;

        .checkbox-icon {
          color: #FFFFFF;
          font-size: 24rpx;
        }
      }
    }

    .symptom-label {
      font-size: 26rpx;
      color: #333;
    }
  }
}

.radio-label {
  display: inline-flex;
  align-items: center;
  margin-right: 40rpx;

  radio {
    margin-right: 8rpx;
  }

  text {
    font-size: 28rpx;
    color: #333;
  }
}

.form-actions {
  display: flex;
  gap: 20rpx;
  margin-top: 40rpx;

  .action-btn {
    flex: 1;
    height: 88rpx;
    border-radius: 44rpx;
    font-size: 32rpx;
    border: none;

    &.primary {
      background: linear-gradient(135deg, #4F95FF 0%, #3B7FD5 100%);
      color: #FFFFFF;
    }

    &:not(.primary) {
      background: #F5F5F5;
      color: #333;
    }

    &::after {
      border: none;
    }
  }
}

.record-content {
  .record-item {
    margin-bottom: 24rpx;
    padding-bottom: 24rpx;
    border-bottom: 1rpx solid #F0F0F0;

    &:last-child {
      margin-bottom: 0;
      padding-bottom: 0;
      border-bottom: none;
    }

    .record-label {
      display: block;
      font-size: 24rpx;
      color: #999;
      margin-bottom: 12rpx;
    }

    .vital-signs {
      display: flex;
      flex-wrap: wrap;
      gap: 24rpx;

      text {
        font-size: 26rpx;
        color: #333;
        padding: 8rpx 16rpx;
        background: #F8F9FA;
        border-radius: 8rpx;
      }
    }

    .record-value {
      font-size: 28rpx;
      color: #333;
      line-height: 1.6;
    }
  }
}

.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  background: #FFFFFF;
  box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05);
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));

  .action-btn {
    width: 100%;
    height: 88rpx;
    background: linear-gradient(135deg, #4F95FF 0%, #3B7FD5 100%);
    color: #FFFFFF;
    border-radius: 44rpx;
    font-size: 32rpx;
    border: none;

    &::after {
      border: none;
    }
  }
}
</style>
