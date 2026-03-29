<template>
  <view class="education-page">
    <!-- 自定义导航栏 -->
    <view class="nav-bar">
      <view class="nav-bar__content">
        <view class="nav-bar__left" @click="goBack">
          <text class="nav-bar__back">&#xe60a;</text>
        </view>
        <view class="nav-bar__title">健康教育</view>
        <view class="nav-bar__right"></view>
      </view>
    </view>

    <scroll-view class="education-content" scroll-y>
      <!-- 分类筛选 Tab -->
      <view class="category-tabs">
        <view
          class="tab-item"
          :class="{ active: activeCategory === index }"
          v-for="(cat, index) in categories"
          :key="index"
          @click="switchCategory(index)"
        >
          {{ cat }}
        </view>
      </view>

      <!-- 文章列表 -->
      <view class="article-list" v-if="filteredList.length > 0">
        <view
          class="article-card"
          v-for="article in filteredList"
          :key="article.id"
          @click="goToArticle(article)"
        >
          <view class="article-thumb" :style="{ background: article.thumbColor }">
            <text class="thumb-icon">{{ article.thumbIcon }}</text>
          </view>
          <view class="article-body">
            <text class="article-title">{{ article.title }}</text>
            <text class="article-summary">{{ article.summary }}</text>
            <view class="article-meta">
              <text class="article-tag">{{ article.tag }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="filteredList.length === 0">
        <text class="empty-icon">&#x1F4DA;</text>
        <text class="empty-text">暂无相关文章</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'

const diseaseName = ref('')
const diseaseId = ref('')
const categories = ['全部', '饮食管理', '运动指导', '用药知识']
const activeCategory = ref(0)

// Mock education articles
const mockArticleList = ref([
  {
    id: 1,
    title: '高血压患者饮食指南：低盐饮食的正确方法',
    summary: '了解如何通过科学的饮食管理有效控制血压，包括每日钠盐摄入量建议、推荐食材和烹饪技巧。',
    tag: '饮食管理',
    date: '2026-03-28',
    thumbColor: 'linear-gradient(135deg, #FEF3C7 0%, #FDE68A 100%)',
    thumbIcon: '🍎'
  },
  {
    id: 2,
    title: '糖尿病患者运动处方：安全运动指南',
    summary: '合理的运动方案对血糖控制至关重要。本文介绍适合糖尿病患者的运动类型、强度和注意事项。',
    tag: '运动指导',
    date: '2026-03-26',
    thumbColor: 'linear-gradient(135deg, #D1FAE5 0%, #A7F3D0 100%)',
    thumbIcon: '🚴'
  },
  {
    id: 3,
    title: '降压药物使用常见误区解析',
    summary: '许多患者在服用降压药物时存在误区，如随意停药、自行调整剂量等。了解正确的用药方法非常重要。',
    tag: '用药知识',
    date: '2026-03-24',
    thumbColor: 'linear-gradient(135deg, #EDE9FE 0%, #DDD6FE 100%)',
    thumbIcon: '💊'
  },
  {
    id: 4,
    title: '冠心病患者的日常饮食注意事项',
    summary: '冠心病患者需要注意低脂低胆固醇饮食，增加膳食纤维摄入，保持合理的膳食结构。',
    tag: '饮食管理',
    date: '2026-03-22',
    thumbColor: 'linear-gradient(135deg, #DBEAFE 0%, #BFDBFE 100%)',
    thumbIcon: '🥗'
  },
  {
    id: 5,
    title: '老年慢性病患者安全运动建议',
    summary: '老年慢病患者在运动时需要特别注意安全和适度，选择合适的运动方式和时间，循序渐进。',
    tag: '运动指导',
    date: '2026-03-20',
    thumbColor: 'linear-gradient(135deg, #CFFAFE 0%, #A5F3FC 100%)',
    thumbIcon: '🏃'
  },
  {
    id: 6,
    title: '胰岛素注射技巧与注意事项',
    summary: '正确的胰岛素注射技术对血糖控制至关重要。本文详细介绍注射部位选择、注射方法和常见问题。',
    tag: '用药知识',
    date: '2026-03-18',
    thumbColor: 'linear-gradient(135deg, #FCE7F3 0%, #FBCFE8 100%)',
    thumbIcon: '💉'
  },
  {
    id: 7,
    title: '高血脂患者的饮食调理方案',
    summary: '高血脂患者应减少饱和脂肪和反式脂肪的摄入，增加不饱和脂肪酸的比例，多食蔬果和全谷物。',
    tag: '饮食管理',
    date: '2026-03-16',
    thumbColor: 'linear-gradient(135deg, #FEE2E2 0%, #FECACA 100%)',
    thumbIcon: '🥑'
  },
  {
    id: 8,
    title: '呼吸康复训练：慢阻肺患者居家锻炼',
    summary: '呼吸康复训练能有效改善慢阻肺患者的呼吸功能和生活质量，包括腹式呼吸和缩唇呼吸等技巧。',
    tag: '运动指导',
    date: '2026-03-14',
    thumbColor: 'linear-gradient(135deg, #E0E7FF 0%, #C7D2FE 100%)',
    thumbIcon: '💨'
  }
]);

// Education articles list
const articleList = ref([])

// Load education articles from API
const loadEducationArticles = async () => {
  try {
    const res = await api.specialDisease.getEducationList(diseaseId.value, { limit: 20 })
    if (res?.list && res.list.length > 0) {
      articleList.value = res.list
    } else {
      console.warn('API returned empty data, using mock data')
      articleList.value = mockArticleList
    }
  } catch (error) {
    console.warn('API failed, using mock data:', error)
    articleList.value = mockArticleList
  }
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || currentPage.$route?.query || {}
  diseaseName.value = decodeURIComponent(options.name || '专病管理')
  diseaseId.value = options.id || ''

  loadEducationArticles()
})

const filteredList = computed(() => {
  if (activeCategory.value === 0) return articleList.value
  const catName = categories[activeCategory.value]
  return articleList.value.filter(item => item.tag === catName)
})

const switchCategory = (index) => {
  activeCategory.value = index
}

const goBack = () => {
  uni.navigateBack()
}

const goToArticle = (article) => {
  uni.showToast({ title: '文章详情开发中', icon: 'none' })
}
</script>

<style lang="scss" scoped>
$primary: #4F95FF;
$bg-color: #F8FAFC;
$text-primary: #18181B;
$text-secondary: #71717A;

.education-page {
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

.education-content {
  height: calc(100vh - 132rpx);
}

.category-tabs {
  display: flex;
  background: #FFFFFF;
  padding: 20rpx 30rpx;
  gap: 16rpx;

  .tab-item {
    padding: 16rpx 32rpx;
    font-size: 28rpx;
    color: $text-secondary;
    background: $bg-color;
    border-radius: 32rpx;
    transition: all 0.3s;

    &.active {
      background: $primary;
      color: #FFFFFF;
      font-weight: 600;
    }
  }
}

.article-list {
  padding: 24rpx 30rpx;
}

.article-card {
  display: flex;
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;

  .article-thumb {
    width: 160rpx;
    height: 160rpx;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    margin-right: 20rpx;

    .thumb-icon {
      font-size: 64rpx;
    }
  }

  .article-body {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    min-width: 0;
  }

  .article-title {
    font-size: 28rpx;
    font-weight: 600;
    color: $text-primary;
    line-height: 1.4;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
    text-overflow: ellipsis;
    margin-bottom: 8rpx;
  }

  .article-summary {
    font-size: 22rpx;
    color: $text-secondary;
    line-height: 1.5;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
    text-overflow: ellipsis;
    margin-bottom: 12rpx;
  }

  .article-meta {
    .article-tag {
      font-size: 22rpx;
      color: $primary;
      background: rgba(79, 149, 255, 0.1);
      padding: 4rpx 16rpx;
      border-radius: 12rpx;
      display: inline-block;
    }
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
