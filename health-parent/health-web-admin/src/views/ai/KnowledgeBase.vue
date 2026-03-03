<template>
  <main-layout>
    <h-card class="knowledge-base">
      <template #header>
        <span>健康知识库</span>
      </template>
      <template #extra>
        <el-input
          v-model="searchText"
          placeholder="搜索知识"
          :prefix-icon="Search"
          style="width: 200px"
        />
      </template>

      <div class="category-tabs">
        <el-radio-group v-model="activeCategory" @change="handleCategoryChange">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="disease">疾病知识</el-radio-button>
          <el-radio-button label="medication">用药指导</el-radio-button>
          <el-radio-button label="lifestyle">生活方式</el-radio-button>
          <el-radio-button label="examination">检查检验</el-radio-button>
        </el-radio-group>
      </div>

      <div class="knowledge-list">
        <div
          v-for="item in filteredKnowledge"
          :key="item.id"
          class="knowledge-item"
          @click="viewKnowledge(item)"
        >
          <div class="knowledge-icon" :class="`knowledge-icon--${item.category}`">
            <el-icon><component :is="getCategoryIcon(item.category)" /></el-icon>
          </div>
          <div class="knowledge-content">
            <div class="knowledge-title">{{ item.title }}</div>
            <div class="knowledge-summary">{{ item.summary }}</div>
            <div class="knowledge-meta">
              <el-tag size="small">{{ getCategoryName(item.category) }}</el-tag>
              <span class="meta-views">
                <el-icon><View /></el-icon>
                {{ item.views }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 知识详情对话框 -->
      <h-dialog v-model="showDetail" :title="currentKnowledge?.title" width="800">
        <div class="knowledge-detail">
          <div class="detail-meta">
            <el-tag>{{ getCategoryName(currentKnowledge?.category) }}</el-tag>
            <span class="detail-views">
              <el-icon><View /></el-icon>
              {{ currentKnowledge?.views }}
            </span>
          </div>
          <div class="detail-content">{{ currentKnowledge?.content }}</div>
        </div>
      </h-dialog>
    </h-card>
  </main-layout>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import MainLayout from '@/components/layout/MainLayout.vue'
import HCard from '@/components/common/HCard.vue'
import HDialog from '@/components/common/HDialog.vue'
import { Search, View, ChatDotRound, Warning, Reading, CircleCheck } from '@element-plus/icons-vue'

interface KnowledgeItem {
  id: number
  title: string
  summary: string
  content: string
  category: string
  views: number
}

const searchText = ref('')
const activeCategory = ref('')
const showDetail = ref(false)
const currentKnowledge = ref<KnowledgeItem | null>(null)

const knowledgeList = ref<KnowledgeItem[]>([
  {
    id: 1,
    title: '高血压患者日常注意事项',
    summary: '高血压患者在日常生活中需要注意的饮食、运动、用药等方面的指导。',
    content: '高血压患者日常注意事项：\n1. 饮食方面：低盐低脂，多吃蔬菜水果...',
    category: 'disease',
    views: 1234
  },
  {
    id: 2,
    title: '降压药物的服用方法',
    summary: '正确服用降压药物的方法和注意事项。',
    content: '降压药物服用方法：\n1. 按时服药，不要漏服...',
    category: 'medication',
    views: 987
  },
  {
    id: 3,
    title: '高血压患者运动指导',
    summary: '适合高血压患者的运动类型和注意事项。',
    content: '运动指导：\n1. 选择中等强度有氧运动...',
    category: 'lifestyle',
    views: 765
  },
  {
    id: 4,
    title: '血压测量正确方法',
    summary: '如何正确测量血压获得准确数据。',
    content: '血压测量方法：\n1. 静坐5分钟...',
    category: 'examination',
    views: 2341
  },
  {
    id: 5,
    title: '糖尿病患者饮食建议',
    summary: '糖尿病患者在饮食方面的建议和禁忌。',
    content: '糖尿病饮食建议：\n1. 控制总热量摄入...',
    category: 'disease',
    views: 1567
  }
])

const filteredKnowledge = computed(() => {
  let result = knowledgeList.value

  if (activeCategory.value) {
    result = result.filter((item) => item.category === activeCategory.value)
  }

  if (searchText.value) {
    const keyword = searchText.value.toLowerCase()
    result = result.filter((item) =>
      item.title.toLowerCase().includes(keyword) ||
      item.summary.toLowerCase().includes(keyword)
    )
  }

  return result
})

function handleCategoryChange() {
  // 分类变更处理
}

function viewKnowledge(item: KnowledgeItem) {
  currentKnowledge.value = item
  showDetail.value = true
}

function getCategoryIcon(category: string) {
  const iconMap: Record<string, any> = {
    disease: Warning,
    medication: ChatDotRound,
    lifestyle: Reading,
    examination: CircleCheck
  }
  return iconMap[category] || Warning
}

function getCategoryName(category: string) {
  const nameMap: Record<string, string> = {
    disease: '疾病知识',
    medication: '用药指导',
    lifestyle: '生活方式',
    examination: '检查检验'
  }
  return nameMap[category] || category
}
</script>

<style lang="scss" scoped>
.knowledge-base {
  .category-tabs {
    margin-bottom: 20px;
  }

  .knowledge-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 16px;

    .knowledge-item {
      display: flex;
      gap: 16px;
      padding: 16px;
      background-color: $bg-page;
      border-radius: $border-radius-base;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        box-shadow: $box-shadow-base;
        transform: translateY(-2px);
      }

      .knowledge-icon {
        width: 48px;
        height: 48px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: $border-radius-base;
        color: #fff;
        flex-shrink: 0;

        &--disease {
          background-color: $warning-color;
        }

        &--medication {
          background-color: $primary-color;
        }

        &--lifestyle {
          background-color: $success-color;
        }

        &--examination {
          background-color: $info-color;
        }
      }

      .knowledge-content {
        flex: 1;
        min-width: 0;

        .knowledge-title {
          font-size: 14px;
          font-weight: 500;
          color: $text-primary;
          margin-bottom: 8px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .knowledge-summary {
          font-size: 12px;
          color: $text-secondary;
          line-height: 1.5;
          margin-bottom: 12px;
          overflow: hidden;
          text-overflow: ellipsis;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
        }

        .knowledge-meta {
          display: flex;
          align-items: center;
          gap: 12px;

          .meta-views {
            display: flex;
            align-items: center;
            gap: 4px;
            font-size: 12px;
            color: $text-placeholder;
          }
        }
      }
    }
  }
}

.knowledge-detail {
  .detail-meta {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid $border-lighter;

    .detail-views {
      display: flex;
      align-items: center;
      gap: 4px;
      color: $text-secondary;
      font-size: 14px;
    }
  }

  .detail-content {
    line-height: 1.8;
    color: $text-regular;
    white-space: pre-wrap;
  }
}
</style>
