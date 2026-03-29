<template>
  <view class="detail-page">
    <!-- 自定义导航栏 -->
    <view class="nav-bar">
      <view class="nav-bar__content">
        <view class="nav-bar__left" @click="goBack">
          <text class="nav-bar__back">&#xe60a;</text>
        </view>
        <view class="nav-bar__title">{{ diseaseName }}</view>
        <view class="nav-bar__right"></view>
      </view>
    </view>

    <scroll-view class="detail-content" scroll-y>
      <!-- 专病概览卡片 -->
      <view class="overview-card" :style="{ borderLeftColor: diseaseInfo.color }">
        <view class="overview-header">
          <view class="overview-icon" :style="{ background: diseaseInfo.color }">
            <text class="icon-emoji">{{ diseaseInfo.abbr }}</text>
          </view>
          <view class="overview-info">
            <view class="overview-name-row">
              <view class="overview-name">{{ diseaseName }}</view>
              <view class="attention-badge" v-if="diseaseInfo.attention">需关注</view>
            </view>
            <view class="overview-stage">
              <text class="stage-label">管理阶段</text>
              <text class="stage-value">{{ diseaseInfo.stage }}</text>
            </view>
          </view>
        </view>
        <view class="overview-desc">{{ diseaseInfo.brief }}</view>
      </view>

      <!-- 功能入口网格 -->
      <view class="function-grid">
        <view class="section-title">功能入口</view>
        <view class="grid-wrap">
          <view
            class="grid-item"
            v-for="(func, index) in functionList"
            :key="func.name"
            @click="goToFunction(func)"
            :class="{ 'grid-item-wide': index >= 4 }"
          >
            <view class="func-icon" :style="{ background: func.bgColor }">
              <text class="func-icon-text">{{ func.icon }}</text>
            </view>
            <text class="func-name">{{ func.name }}</text>
          </view>
        </view>
      </view>

      <!-- 疾病简介 -->
      <view class="disease-intro-card">
        <view class="section-title">疾病简介</view>
        <text class="intro-text">{{ diseaseInfo.intro }}</text>
      </view>

      <!-- 最近记录 -->
      <view class="recent-records-card">
        <view class="section-header">
          <text class="section-title">最近记录</text>
          <text class="view-more" @click="viewAllRecords">查看全部</text>
        </view>
        <view
          class="record-item"
          v-for="record in recentRecords"
          :key="record.id"
        >
          <view class="record-left">
            <view class="record-type">{{ record.type }}</view>
            <view class="record-summary">{{ record.summary }}</view>
          </view>
          <view class="record-right">
            <text class="record-status" :class="record.statusClass">{{ record.status }}</text>
            <text class="record-date">{{ record.date }}</text>
          </view>
        </view>
        <view class="no-records" v-if="recentRecords.length === 0">
          <text class="no-records-text">暂无记录</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services'

const diseaseName = ref('')
const diseaseId = ref('')
const loading = ref(false)

// 专病信息映射 (Mock fallback)
const mockDiseaseMap = {
  '脑卒中': { abbr: '🧠', color: '#EF4444', stage: '稳定期', brief: '定期监测血压、血脂，坚持康复训练，预防复发。', intro: '脑卒中（中风）是由于脑部血管突然破裂或血管阻塞导致脑组织损伤的急性脑血管疾病。包括缺血性和出血性两大类。主要危险因素包括高血压、心脏病、糖尿病、高脂血症、吸烟等。预防的关键在于控制危险因素，保持健康的生活方式。', attention: true },
  '慢阻肺': { abbr: '🫁', color: '#8B5CF6', stage: '急性加重期', brief: '避免烟雾刺激，规律使用吸入药物，注意呼吸康复训练。', intro: '慢性阻塞性肺疾病（COPD）是一种常见的、可以预防和治疗的疾病，其特征是持续存在的气流受限。主要症状包括慢性咳嗽、咳痰、气短或呼吸困难。吸烟是最主要的危险因素，职业粉尘和化学物质、空气污染也是重要诱因。', attention: true },
  '高脂血症': { abbr: '💉', color: '#F59E0B', stage: '治疗期', brief: '坚持低脂饮食，规律运动，定期复查血脂水平。', intro: '高脂血症是指血液中胆固醇、甘油三酯等脂质成分异常升高的疾病。长期高血脂可导致动脉粥样硬化，增加心脑血管疾病的风险。主要包括高胆固醇血症、高甘油三酯血症和混合型高脂血症。', attention: false },
  '痛风': { abbr: '💊', color: '#EC4899', stage: '间歇期', brief: '控制嘌呤摄入，多饮水，避免饮酒和高嘌呤食物。', intro: '痛风是由于体内尿酸水平过高，导致尿酸结晶在关节内沉积而引起的炎症性疾病。典型表现为关节红肿热痛，常首发于大脚趾。与高嘌呤饮食、饮酒、肥胖等因素密切相关。', attention: false },
  '哮喘': { abbr: '🌬️', color: '#14B8A6', stage: '控制期', brief: '避免过敏原接触，规范使用控制性药物，随身携带急救药物。', intro: '支气管哮喘是一种以慢性气道炎症和气道高反应性为特征的异质性疾病。主要表现为反复发作的喘息、气短、胸闷和咳嗽，常在夜间和清晨加重。通过规范的长期治疗，大多数患者可以获得良好的控制。', attention: false },
  '慢性肾病': { abbr: '🫘', color: '#06B6D4', stage: 'CKD 3期', brief: '控制血压和蛋白尿，低盐低蛋白饮食，避免肾毒性药物。', intro: '慢性肾脏病（CKD）是指各种原因引起的肾脏结构和功能障碍超过3个月。主要表现为肾小球滤过率下降，可伴有蛋白尿、血尿等。早期发现和干预对延缓疾病进展至关重要。', attention: true },
  '糖尿病': { abbr: '🍬', color: '#4F95FF', stage: '管理期', brief: '控制血糖，合理饮食，规律运动，定期监测糖化血红蛋白。', intro: '糖尿病是一组以高血糖为特征的代谢性疾病。长期高血糖可导致眼、肾、心脏、血管、神经等组织的慢性损害。主要包括1型糖尿病、2型糖尿病和妊娠期糖尿病，其中2型最为常见。', attention: false },
  '高血压': { abbr: '🫀', color: '#F97316', stage: '管理期', brief: '坚持低盐饮食，规律服用降压药，每日监测血压。', intro: '高血压是以体循环动脉血压持续升高为主要特征的临床综合征。长期高血压可损害心、脑、肾等重要脏器。是最常见的心血管疾病，也是脑卒中、心肌梗死等疾病的主要危险因素。', attention: true }
}

const diseaseInfo = ref({
  abbr: '',
  color: '#4F95FF',
  stage: '',
  brief: '',
  intro: '',
  attention: false
})

// 功能入口
const functionList = ref([
  { name: '风险评估', icon: '📊', path: '/pages/special-disease/assessment', bgColor: 'rgba(239, 68, 68, 0.1)' },
  { name: '指标监测', icon: '📈', path: '/pages/special-disease/indicator', bgColor: 'rgba(79, 149, 255, 0.1)' },
  { name: '健康教育', icon: '📚', path: '/pages/special-disease/education', bgColor: 'rgba(20, 184, 166, 0.1)' },
  { name: '用药方案', icon: '💊', path: '', bgColor: 'rgba(139, 92, 246, 0.1)' },
  { name: '随访计划', icon: '📅', path: '', bgColor: 'rgba(249, 115, 22, 0.1)' }
])

// 最近记录
const recentRecords = ref([
  { id: 1, type: '血压', summary: '138/86 mmHg', status: '偏高', statusClass: 'high', date: '03-28 08:30' },
  { id: 2, type: '血糖', summary: '6.8 mmol/L', status: '偏高', statusClass: 'high', date: '03-27 07:00' },
  { id: 3, type: '血压', summary: '132/82 mmHg', status: '正常', statusClass: 'normal', date: '03-26 08:15' }
])

// Load disease detail from API
const loadDiseaseDetail = async () => {
  if (!diseaseId.value) {
    // Use mock data when no disease ID
    const info = mockDiseaseMap[diseaseName.value]
    if (info) {
      diseaseInfo.value = info
    }
    return
  }

  try {
    loading.value = true
    const res = await api.specialDisease.getDetail(diseaseId.value)
    if (res?.data) {
      // Map API response to component data
      diseaseInfo.value = {
        abbr: res.data.abbr || diseaseInfo.value.abbr,
        color: res.data.color || diseaseInfo.value.color,
        stage: res.data.stage || diseaseInfo.value.stage,
        brief: res.data.brief || diseaseInfo.value.brief,
        intro: res.data.intro || diseaseInfo.value.intro,
        attention: res.data.attention ?? diseaseInfo.value.attention
      }
    } else {
      // Fallback to mock data
      console.warn('API returned empty data, using mock data')
      const info = mockDiseaseMap[diseaseName.value]
      if (info) {
        diseaseInfo.value = info
      }
    }
  } catch (error) {
    console.warn('API failed, using mock data:', error)
    const info = mockDiseaseMap[diseaseName.value]
    if (info) {
      diseaseInfo.value = info
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || currentPage.$route?.query || {}
  diseaseName.value = decodeURIComponent(options.name || '专病详情')
  diseaseId.value = options.id || ''

  // Initialize with mock data first
  const info = mockDiseaseMap[diseaseName.value]
  if (info) {
    diseaseInfo.value = info
  }

  // Then try to load from API
  loadDiseaseDetail()
})

const goBack = () => {
  uni.navigateBack()
}

const goToFunction = (func) => {
  if (!func.path) {
    uni.showToast({ title: '功能开发中', icon: 'none' })
    return
  }
  uni.navigateTo({
    url: `${func.path}?id=${diseaseId.value}&name=${encodeURIComponent(diseaseName.value)}`
  })
}

const viewAllRecords = () => {
  uni.showToast({ title: '查看全部记录', icon: 'none' })
}
</script>

<style lang="scss" scoped>
$primary: #4F95FF;
$bg-color: #F8FAFC;
$text-primary: #18181B;
$text-secondary: #71717A;

.detail-page {
  min-height: 100vh;
  background: $bg-color;
}

.nav-bar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #FFFFFF;

  .nav-bar__content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 88rpx;
    padding: 0 30rpx;
    padding-top: var(--status-bar-height, 44rpx);
  }

  .nav-bar__left {
    width: 80rpx;
    display: flex;
    align-items: center;
  }

  .nav-bar__back {
    font-size: 36rpx;
    color: $text-primary;
  }

  .nav-bar__title {
    flex: 1;
    text-align: center;
    font-size: 34rpx;
    font-weight: 600;
    color: $text-primary;
  }

  .nav-bar__right {
    width: 80rpx;
  }
}

.detail-content {
  height: calc(100vh - 132rpx);
  padding: 24rpx 30rpx;
}

.overview-card {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 36rpx;
  margin-bottom: 24rpx;
  border-left: 8rpx solid transparent;

  .overview-header {
    display: flex;
    align-items: center;
    margin-bottom: 24rpx;
  }

  .overview-icon {
    width: 100rpx;
    height: 100rpx;
    border-radius: 24rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 28rpx;

    .icon-emoji {
      font-size: 48rpx;
    }
  }

  .overview-info {
    flex: 1;
  }

  .overview-name-row {
    display: flex;
    align-items: center;
    gap: 16rpx;
    margin-bottom: 12rpx;
  }

  .overview-name {
    font-size: 36rpx;
    font-weight: 600;
    color: $text-primary;
  }

  .attention-badge {
    background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
    color: #FFFFFF;
    font-size: 22rpx;
    font-weight: 500;
    padding: 4rpx 16rpx;
    border-radius: 12rpx;
  }

  .overview-stage {
    display: flex;
    align-items: center;

    .stage-label {
      font-size: 24rpx;
      color: $text-secondary;
      margin-right: 12rpx;
    }

    .stage-value {
      font-size: 24rpx;
      color: $primary;
      background: rgba(79, 149, 255, 0.1);
      padding: 4rpx 16rpx;
      border-radius: 20rpx;
    }
  }

  .overview-desc {
    font-size: 28rpx;
    color: $text-secondary;
    line-height: 1.6;
  }
}

.function-grid,
.disease-intro-card,
.recent-records-card {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 36rpx;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 28rpx;
}

.grid-wrap {
  display: flex;
  flex-wrap: wrap;
}

.grid-item {
  width: calc((100% - 32rpx) / 3);
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32rpx;

  &.grid-item-wide {
    width: calc((100% - 16rpx) / 2);
  }

  .func-icon {
    width: 96rpx;
    height: 96rpx;
    border-radius: 24rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 16rpx;

    .func-icon-text {
      font-size: 36rpx;
    }
  }

  .func-name {
    font-size: 26rpx;
    color: $text-primary;
  }
}

.intro-text {
  font-size: 28rpx;
  color: $text-secondary;
  line-height: 1.8;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28rpx;

  .section-title {
    margin-bottom: 0;
  }

  .view-more {
    font-size: 26rpx;
    color: $primary;
  }
}

.record-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #F1F5F9;

  &:last-child {
    border-bottom: none;
  }

  .record-left {
    flex: 1;
  }

  .record-type {
    font-size: 28rpx;
    font-weight: 500;
    color: $text-primary;
    margin-bottom: 8rpx;
  }

  .record-summary {
    font-size: 24rpx;
    color: $text-secondary;
  }

  .record-right {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 8rpx;
  }

  .record-status {
    font-size: 22rpx;
    padding: 4rpx 16rpx;
    border-radius: 16rpx;

    &.normal {
      background: rgba(34, 197, 94, 0.1);
      color: #22C55E;
    }

    &.high {
      background: rgba(239, 68, 68, 0.1);
      color: #EF4444;
    }

    &.low {
      background: rgba(245, 158, 11, 0.1);
      color: #F59E0B;
    }
  }

  .record-date {
    font-size: 22rpx;
    color: $text-secondary;
  }
}

.no-records {
  padding: 60rpx 0;
  text-align: center;

  .no-records-text {
    font-size: 28rpx;
    color: $text-secondary;
  }
}
</style>
