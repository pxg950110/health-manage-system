<template>
  <view class="special-disease-page">
    <!-- 自定义导航栏 -->
    <view class="nav-bar">
      <view class="nav-bar__content">
        <view class="nav-bar__left" @click="goBack">
          <text class="nav-bar__back">&#xe60a;</text>
        </view>
        <view class="nav-bar__title">专病管理</view>
        <view class="nav-bar__right"></view>
      </view>
    </view>

    <!-- 搜索框 -->
    <view class="search-bar">
      <view class="search-input-wrap">
        <text class="search-icon">&#x1F50D;</text>
        <input
          class="search-input"
          type="text"
          placeholder="搜索专病名称"
          placeholder-class="search-placeholder"
          v-model="keyword"
          @input="onSearch"
        />
        <text
          class="search-clear"
          v-if="keyword"
          @click="clearSearch"
        >&#x2715;</text>
      </view>
    </view>

    <!-- 专病卡片网格 -->
    <scroll-view class="disease-grid-wrap" scroll-y>
      <view class="disease-grid">
        <view
          class="disease-card"
          v-for="item in filteredList"
          :key="item.id"
          @click="goToDetail(item)"
        >
          <view class="disease-icon" :style="{ background: item.color }">
            <text class="icon-emoji">{{ item.abbr }}</text>
          </view>
          <view class="disease-info">
            <view class="disease-name">{{ item.name }}</view>
            <view class="disease-stage" :style="{ color: extractColor(item.color) }">{{ item.stage }}</view>
          </view>
          <view class="disease-count">{{ item.patientCount }}人已纳入</view>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="filteredList.length === 0">
        <text class="empty-icon">&#x1F50E;</text>
        <text class="empty-text">未找到匹配的专病</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'

const keyword = ref('')
const loading = ref(false)

// Extract color from gradient string
const extractColor = (gradient) => {
  const colors = {
    'linear-gradient(135deg, #EF4444 0%, #DC2626 100%)': '#EF4444',
    'linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%)': '#8B5CF6',
    'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)': '#F59E0B',
    'linear-gradient(135deg, #EC4899 0%, #DB2777 100%)': '#EC4899',
    'linear-gradient(135deg, #14B8A6 0%, #0D9488 100%)': '#14B8A6',
    'linear-gradient(135deg, #06B6D4 0%, #0891B2 100%)': '#06B6D4',
    'linear-gradient(135deg, #4F95FF 0%, #3B82F6 100%)': '#4F95FF',
    'linear-gradient(135deg, #F97316 0%, #EA580C 100%)': '#F97316'
  }
  return colors[gradient] || '#4F95FF'
}

// 预设专病数据 (Mock fallback)
const mockDiseaseList = [
  { id: 1, name: '脑卒中', abbr: '🧠', color: 'linear-gradient(135deg, #EF4444 0%, #DC2626 100%)', patientCount: 128, stage: 'II期' },
  { id: 2, name: '慢阻肺', abbr: '🫁', color: 'linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%)', patientCount: 96, stage: '稳定型' },
  { id: 3, name: '高脂血症', abbr: '💉', color: 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)', patientCount: 215, stage: 'II型' },
  { id: 4, name: '痛风', abbr: '💊', color: 'linear-gradient(135deg, #EC4899 0%, #DB2777 100%)', patientCount: 73, stage: '间歇期' },
  { id: 5, name: '哮喘', abbr: '🌬️', color: 'linear-gradient(135deg, #14B8A6 0%, #0D9488 100%)', patientCount: 64, stage: '控制期' },
  { id: 6, name: '慢性肾病', abbr: '🫘', color: 'linear-gradient(135deg, #06B6D4 0%, #0891B2 100%)', patientCount: 142, stage: 'CKD 3期' },
  { id: 7, name: '糖尿病', abbr: '🍬', color: 'linear-gradient(135deg, #4F95FF 0%, #3B82F6 100%)', patientCount: 326, stage: '2型' },
  { id: 8, name: '高血压', abbr: '🫀', color: 'linear-gradient(135deg, #F97316 0%, #EA580C 100%)', patientCount: 418, stage: 'II级' }
]

// 专病列表
const diseaseList = ref([])

// 加载专病列表
const loadDiseaseList = async () => {
  try {
    loading.value = true
    const res = await api.specialDisease.getList()
    if (res?.list && res.list.length > 0) {
      diseaseList.value = res.list
    } else {
      // Use mock data when API returns empty or fails
      console.warn('API returned empty data, using mock data')
      diseaseList.value = mockDiseaseList
    }
  } catch (error) {
    console.warn('API failed, using mock data:', error)
    diseaseList.value = mockDiseaseList
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDiseaseList()
})

const filteredList = computed(() => {
  if (!keyword.value.trim()) return diseaseList.value
  return diseaseList.value.filter(item =>
    item.name.includes(keyword.value.trim())
  )
})

const onSearch = () => {}

const clearSearch = () => {
  keyword.value = ''
}

const goBack = () => {
  uni.navigateBack()
}

const goToDetail = (item) => {
  uni.navigateTo({
    url: `/pages/special-disease/detail?id=${item.id}&name=${encodeURIComponent(item.name)}`
  })
}
</script>

<style lang="scss" scoped>
$primary: #4F95FF;
$bg-color: #F8FAFC;
$text-primary: #18181B;
$text-secondary: #71717A;

.special-disease-page {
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

.search-bar {
  padding: 20rpx 30rpx;
  background: #FFFFFF;

  .search-input-wrap {
    display: flex;
    align-items: center;
    background: $bg-color;
    border-radius: 40rpx;
    padding: 0 30rpx;
    height: 76rpx;
  }

  .search-icon {
    font-size: 28rpx;
    margin-right: 16rpx;
  }

  .search-input {
    flex: 1;
    height: 76rpx;
    font-size: 28rpx;
    color: $text-primary;
  }

  .search-placeholder {
    color: $text-secondary;
    font-size: 28rpx;
  }

  .search-clear {
    font-size: 28rpx;
    color: $text-secondary;
    padding: 10rpx;
  }
}

.disease-grid-wrap {
  height: calc(100vh - 280rpx);
  padding: 20rpx 30rpx;
}

.disease-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 24rpx;
}

.disease-card {
  width: calc((100% - 24rpx) / 2);
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 28rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

  .disease-icon {
    width: 100rpx;
    height: 100rpx;
    border-radius: 24rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 16rpx;

    .icon-emoji {
      font-size: 48rpx;
    }
  }

  .disease-info {
    text-align: center;
    margin-bottom: 12rpx;
  }

  .disease-name {
    font-size: 30rpx;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 6rpx;
  }

  .disease-stage {
    font-size: 22rpx;
    font-weight: 500;
    padding: 4rpx 16rpx;
    border-radius: 12rpx;
    background: #F8FAFC;
    display: inline-block;
  }

  .disease-count {
    font-size: 22rpx;
    color: $text-secondary;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;

  .empty-icon {
    font-size: 100rpx;
    margin-bottom: 24rpx;
    opacity: 0.4;
  }

  .empty-text {
    font-size: 28rpx;
    color: $text-secondary;
  }
}
</style>
