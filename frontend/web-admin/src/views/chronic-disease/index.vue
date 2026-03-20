<template>
  <div class="chronic-disease-index">
    <!-- 患者选择器 -->
    <div class="patient-selector-wrapper">
      <PatientSelector />
    </div>

    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h2>{{ $t('chronicDisease.title') }}</h2>
        <p>{{ $t('chronicDisease.subtitle') }}</p>
      </div>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索疾病..."
          :prefix-icon="Search"
          clearable
          class="search-input"
        />
      </div>
    </div>

    <!-- 疾病分类标签 -->
    <div class="category-tabs">
      <el-radio-group v-model="activeCategory" size="default">
        <el-radio-button label="all">全部</el-radio-button>
        <el-radio-button label="respiratory">呼吸系统</el-radio-button>
        <el-radio-button label="cardiovascular">心脑血管</el-radio-button>
        <el-radio-button label="metabolic">代谢系统</el-radio-button>
        <el-radio-button label="skeletal">骨骼系统</el-radio-button>
        <el-radio-button label="digestive">消化系统</el-radio-button>
        <el-radio-button label="endocrine">内分泌</el-radio-button>
        <el-radio-button label="urinary">泌尿系统</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 疾病卡片网格 -->
    <div class="disease-grid">
      <div
        v-for="disease in filteredDiseases"
        :key="disease.path"
        class="disease-card"
        :style="{ '--disease-color': `var(--${disease.colorVar})`, '--disease-color-light': `var(--${disease.colorVar}-light)` }"
        @click="navigateTo(disease.path)"
      >
        <div class="card-icon" :style="{ background: `var(--${disease.gradientVar})` }">
          <el-icon :size="28">
            <component :is="disease.icon" />
          </el-icon>
        </div>
        <div class="card-content">
          <h3 class="card-title">{{ $t(disease.title) }}</h3>
          <p class="card-desc">{{ $t(disease.description) }}</p>
          <div class="card-meta">
            <span class="category-tag">{{ getCategoryName(disease.category) }}</span>
          </div>
        </div>
        <div class="card-arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="filteredDiseases.length === 0" description="未找到匹配的疾病" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  Headset, CircleCheck, Cpu, Warning, WindPower, Operation,
  Service, Promotion, Trophy, Pointer, Connection, Filter, ArrowRight, Search
} from '@element-plus/icons-vue'
import PatientSelector from '@/components/PatientSelector.vue'

const router = useRouter()
const searchKeyword = ref('')
const activeCategory = ref('all')

interface Disease {
  path: string
  title: string
  description: string
  icon: any
  category: string
  colorVar: string
  gradientVar: string
}

const diseases: Disease[] = [
  // 呼吸系统
  {
    path: 'copd',
    title: 'chronicDisease.copd',
    description: 'chronicDisease.copdDesc',
    icon: CircleCheck,
    category: 'respiratory',
    colorVar: 'disease-copd',
    gradientVar: 'disease-copd-gradient'
  },
  {
    path: 'asthma',
    title: 'chronicDisease.asthma',
    description: 'chronicDisease.asthmaDesc',
    icon: WindPower,
    category: 'respiratory',
    colorVar: 'disease-asthma',
    gradientVar: 'disease-asthma-gradient'
  },
  {
    path: 'chronic-bronchitis',
    title: 'chronicDisease.chronicBronchitis',
    description: 'chronicDisease.chronicBronchitisDesc',
    icon: Operation,
    category: 'respiratory',
    colorVar: 'disease-chronic-bronchitis',
    gradientVar: 'disease-chronic-bronchitis-gradient'
  },
  // 心脑血管
  {
    path: 'stroke',
    title: 'chronicDisease.stroke',
    description: 'chronicDisease.strokeDesc',
    icon: Headset,
    category: 'cardiovascular',
    colorVar: 'disease-stroke',
    gradientVar: 'disease-stroke-gradient'
  },
  {
    path: 'cor-pulmonale',
    title: 'chronicDisease.corPulmonale',
    description: 'chronicDisease.corPulmonaleDesc',
    icon: Service,
    category: 'cardiovascular',
    colorVar: 'disease-cor-pulmonale',
    gradientVar: 'disease-cor-pulmonale-gradient'
  },
  {
    path: 'pulmonary-embolism',
    title: 'chronicDisease.pulmonaryEmbolism',
    description: 'chronicDisease.pulmonaryEmbolismDesc',
    icon: Promotion,
    category: 'cardiovascular',
    colorVar: 'disease-pulmonary-embolism',
    gradientVar: 'disease-pulmonary-embolism-gradient'
  },
  // 代谢系统
  {
    path: 'hyperlipidemia',
    title: 'chronicDisease.hyperlipidemia',
    description: 'chronicDisease.hyperlipidemiaDesc',
    icon: Cpu,
    category: 'metabolic',
    colorVar: 'disease-hyperlipidemia',
    gradientVar: 'disease-hyperlipidemia-gradient'
  },
  {
    path: 'gout',
    title: 'chronicDisease.gout',
    description: 'chronicDisease.goutDesc',
    icon: Warning,
    category: 'metabolic',
    colorVar: 'disease-gout',
    gradientVar: 'disease-gout-gradient'
  },
  // 骨骼系统
  {
    path: 'osteoporosis',
    title: 'chronicDisease.osteoporosis',
    description: 'chronicDisease.osteoporosisDesc',
    icon: Trophy,
    category: 'skeletal',
    colorVar: 'disease-osteoporosis',
    gradientVar: 'disease-osteoporosis-gradient'
  },
  {
    path: 'rheumatoid-arthritis',
    title: 'chronicDisease.rheumatoidArthritis',
    description: 'chronicDisease.rheumatoidArthritisDesc',
    icon: Pointer,
    category: 'skeletal',
    colorVar: 'disease-rheumatoid-arthritis',
    gradientVar: 'disease-rheumatoid-arthritis-gradient'
  },
  // 消化系统
  {
    path: 'hepatitis-b',
    title: 'chronicDisease.hepatitisB',
    description: 'chronicDisease.hepatitisBDesc',
    icon: Operation,
    category: 'digestive',
    colorVar: 'disease-hepatitis-b',
    gradientVar: 'disease-hepatitis-b-gradient'
  },
  // 内分泌系统
  {
    path: 'thyroid',
    title: 'chronicDisease.thyroid',
    description: 'chronicDisease.thyroidDesc',
    icon: Connection,
    category: 'endocrine',
    colorVar: 'disease-thyroid',
    gradientVar: 'disease-thyroid-gradient'
  },
  // 泌尿系统
  {
    path: 'kidney',
    title: 'chronicDisease.kidney',
    description: 'chronicDisease.kidneyDesc',
    icon: Filter,
    category: 'urinary',
    colorVar: 'disease-kidney',
    gradientVar: 'disease-kidney-gradient'
  }
]

const categoryNames: Record<string, string> = {
  respiratory: '呼吸系统',
  cardiovascular: '心脑血管',
  metabolic: '代谢系统',
  skeletal: '骨骼系统',
  digestive: '消化系统',
  endocrine: '内分泌',
  urinary: '泌尿系统'
}

const getCategoryName = (category: string) => categoryNames[category] || category

const filteredDiseases = computed(() => {
  let result = diseases

  // 按分类过滤
  if (activeCategory.value !== 'all') {
    result = result.filter(d => d.category === activeCategory.value)
  }

  // 按搜索关键词过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(d =>
      d.title.toLowerCase().includes(keyword) ||
      d.description.toLowerCase().includes(keyword)
    )
  }

  return result
})

const navigateTo = (path: string) => {
  router.push(`/chronic-disease/${path}`)
}
</script>

<style scoped lang="scss">
.chronic-disease-index {
  padding: 0;
}

.patient-selector-wrapper {
  margin-bottom: 20px;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 20px;
  gap: 20px;

  @media (max-width: 768px) {
    flex-direction: column;
    align-items: stretch;
  }
}

.header-content {
  h2 {
    margin: 0 0 8px 0;
    font-size: 24px;
    font-weight: 600;
    color: var(--color-text-primary);
  }

  p {
    margin: 0;
    font-size: 14px;
    color: var(--color-text-secondary);
  }
}

.header-actions {
  .search-input {
    width: 280px;

    @media (max-width: 768px) {
      width: 100%;
    }
  }
}

.category-tabs {
  margin-bottom: 24px;
  overflow-x: auto;
  padding-bottom: 4px;

  :deep(.el-radio-group) {
    display: flex;
    flex-wrap: nowrap;
    gap: 8px;
  }

  :deep(.el-radio-button__inner) {
    padding: 8px 16px;
    border-radius: var(--radius-md) !important;
    border: 1px solid var(--color-border-light) !important;
  }

  :deep(.el-radio-button:first-child .el-radio-button__inner) {
    border-radius: var(--radius-md) !important;
  }

  :deep(.el-radio-button:last-child .el-radio-button__inner) {
    border-radius: var(--radius-md) !important;
  }

  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: var(--color-primary) !important;
    border-color: var(--color-primary) !important;
    box-shadow: none !important;
  }
}

.disease-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.disease-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-base);

  &:hover {
    border-color: var(--disease-color);
    transform: translateY(-2px);
    box-shadow: var(--shadow-md);

    .card-arrow {
      opacity: 1;
      transform: translateX(4px);
      color: var(--disease-color);
    }
  }

  &:active {
    transform: translateY(0);
  }
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.card-content {
  flex: 1;
  min-width: 0;
}

.card-title {
  margin: 0 0 6px 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.card-desc {
  margin: 0 0 8px 0;
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-tag {
  font-size: 12px;
  color: var(--disease-color);
  background: color-mix(in srgb, var(--disease-color) 10%, transparent);
  padding: 2px 8px;
  border-radius: 4px;
}

.card-arrow {
  flex-shrink: 0;
  opacity: 0;
  color: var(--color-text-tertiary);
  transition: all var(--transition-fast);
}
</style>
