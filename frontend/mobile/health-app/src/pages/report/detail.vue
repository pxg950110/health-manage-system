<template>
  <view class="report-detail">
    <view class="report-header">
      <view class="report-type-badge">
        <text class="type-emoji">{{ typeEmoji }}</text>
        <text class="type-name">{{ report.reportType || '检查报告' }}</text>
      </view>
      <text class="report-date">{{ report.reportDate }}</text>
    </view>

    <view class="report-card">
      <view class="card-title">
        <text>报告信息</text>
      </view>
      <view class="info-row">
        <text class="label">报告名称</text>
        <text class="value">{{ report.title }}</text>
      </view>
      <view class="info-row">
        <text class="label">检查医院</text>
        <text class="value">{{ report.hospital || '暂无' }}</text>
      </view>
      <view class="info-row">
        <text class="label">检查科室</text>
        <text class="value">{{ report.department || '暂无' }}</text>
      </view>
      <view class="info-row">
        <text class="label">报告状态</text>
        <text class="value" :class="statusClass">{{ statusText }}</text>
      </view>
    </view>

    <view class="report-card" v-if="report.items && report.items.length > 0">
      <view class="card-title">
        <text>检查项目</text>
      </view>
      <view class="item-row" v-for="(item, index) in report.items" :key="index">
        <view class="item-header">
          <text class="item-name">{{ item.name }}</text>
          <text class="item-value" :class="{ abnormal: item.isAbnormal }">
            {{ item.value }} {{ item.unit }}
          </text>
        </view>
        <view class="item-range" v-if="item.referenceRange">
          <text class="range-text">参考范围: {{ item.referenceRange }}</text>
          <text class="abnormal-tag" v-if="item.isAbnormal">异常</text>
        </view>
      </view>
    </view>

    <view class="report-card" v-if="report.summary">
      <view class="card-title">
        <text>报告摘要</text>
      </view>
      <text class="summary-text">{{ report.summary }}</text>
    </view>

    <view class="report-card" v-if="report.suggestion">
      <view class="card-title">
        <text>医生建议</text>
      </view>
      <text class="suggestion-text">{{ report.suggestion }}</text>
    </view>

    <view class="bottom-actions">
      <button class="btn-share" @click="shareReport">分享报告</button>
      <button class="btn-download" @click="downloadReport">下载报告</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'

const report = ref({})
const reportId = ref('')

const typeEmoji = computed(() => {
  const typeMap = {
    'lab': '🔬',
    'exam': '🏥',
    'pathology': '📋',
    'imaging': '📷'
  }
  return typeMap[report.value.reportTypeCode] || '📋'
})

const statusClass = computed(() => {
  if (report.value.hasAbnormal) return 'text-danger'
  return 'text-success'
})

const statusText = computed(() => {
  if (report.value.hasAbnormal) return '有异常项'
  return '全部正常'
})

const loadReport = async () => {
  try {
    const res = await api.cdr.getReportDetail(reportId.value)
    report.value = res || {}
  } catch (error) {
    console.warn('API failed, using mock data:', error)
    report.value = {
      id: reportId.value,
      title: '血常规检查',
      reportType: '检验报告',
      reportTypeCode: 'lab',
      reportDate: '2026-03-25',
      hospital: '市第一人民医院',
      department: '检验科',
      hasAbnormal: true,
      summary: '白细胞计数偏高，建议复查。其余指标正常。',
      suggestion: '建议一周后复查血常规，注意休息，多饮水。',
      items: [
        { name: '白细胞计数', value: '11.5', unit: '×10⁹/L', referenceRange: '3.5-9.5', isAbnormal: true },
        { name: '红细胞计数', value: '4.8', unit: '×10¹²/L', referenceRange: '4.3-5.8', isAbnormal: false },
        { name: '血红蛋白', value: '145', unit: 'g/L', referenceRange: '130-175', isAbnormal: false },
        { name: '血小板计数', value: '220', unit: '×10⁹/L', referenceRange: '125-350', isAbnormal: false },
        { name: '中性粒细胞', value: '6.2', unit: '×10⁹/L', referenceRange: '1.8-6.3', isAbnormal: false }
      ]
    }
  }
}

const shareReport = () => {
  uni.showToast({ title: '分享功能开发中', icon: 'none' })
}

const downloadReport = () => {
  uni.showToast({ title: '下载功能开发中', icon: 'none' })
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  reportId.value = currentPage?.options?.id || currentPage?.$page?.options?.id || '1'
  loadReport()
})
</script>

<style lang="scss" scoped>
.report-detail {
  min-height: 100vh;
  background: #F8F9FA;
  padding-bottom: 140rpx;
}

.report-header {
  background: linear-gradient(135deg, #4F95FF, #6BA8FF);
  padding: 40rpx 30rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;

  .report-type-badge {
    display: flex;
    align-items: center;
    background: rgba(255, 255, 255, 0.2);
    padding: 12rpx 24rpx;
    border-radius: 30rpx;

    .type-emoji {
      font-size: 32rpx;
      margin-right: 12rpx;
    }

    .type-name {
      color: #FFFFFF;
      font-size: 28rpx;
      font-weight: 500;
    }
  }

  .report-date {
    color: rgba(255, 255, 255, 0.8);
    font-size: 26rpx;
  }
}

.report-card {
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 30rpx;
  margin: 20rpx 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);

  .card-title {
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 24rpx;
    padding-left: 16rpx;
    border-left: 6rpx solid #4F95FF;
  }
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #F5F5F5;

  &:last-child { border-bottom: none; }

  .label { color: #999; font-size: 28rpx; }
  .value { color: #333; font-size: 28rpx; font-weight: 500; }
}

.item-row {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #F5F5F5;

  &:last-child { border-bottom: none; }

  .item-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 8rpx;

    .item-name { color: #333; font-size: 28rpx; }
    .item-value { color: #333; font-size: 28rpx; font-weight: bold; }
    .item-value.abnormal { color: #FF4D4F; }
  }

  .item-range {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .range-text { color: #999; font-size: 24rpx; }

    .abnormal-tag {
      background: rgba(255, 77, 79, 0.1);
      color: #FF4D4F;
      font-size: 22rpx;
      padding: 4rpx 12rpx;
      border-radius: 6rpx;
    }
  }
}

.summary-text, .suggestion-text {
  color: #666;
  font-size: 28rpx;
  line-height: 1.8;
}

.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: #FFFFFF;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.06);
  gap: 20rpx;

  button {
    flex: 1;
    height: 80rpx;
    border-radius: 40rpx;
    font-size: 30rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;

    &::after { border: none; }
  }

  .btn-share {
    background: #F5F5F5;
    color: #333;
  }

  .btn-download {
    background: linear-gradient(135deg, #4F95FF, #6BA8FF);
    color: #FFFFFF;
  }
}
</style>
