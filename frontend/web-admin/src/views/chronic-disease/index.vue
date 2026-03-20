<template>
  <div class="chronic-disease-index">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.title') }}</h2>
          <p>{{ $t('chronicDisease.subtitle') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-row :gutter="20" class="disease-grid">
      <el-col
        v-for="disease in diseases"
        :key="disease.path"
        :xs="24"
        :sm="12"
        :md="8"
        :lg="6"
      >
        <div
          class="disease-card"
          :style="{ '--disease-color': disease.color }"
          @click="navigateTo(disease.path)"
        >
          <div class="disease-icon">
            <el-icon :size="32">
              <component :is="disease.icon" />
            </el-icon>
          </div>
          <div class="disease-info">
            <h3>{{ $t(disease.title) }}</h3>
            <p>{{ $t(disease.description) }}</p>
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import {
  Headset, CircleCheck, Cpu, Warning, WindPower, Operation,
  Service, Promotion, Trophy, Pointer, Connection, Filter, ArrowRight
} from '@element-plus/icons-vue'

const router = useRouter()

const diseases = [
  {
    path: 'stroke',
    title: 'chronicDisease.stroke',
    description: 'chronicDisease.strokeDesc',
    icon: Headset,
    color: '#667eea'
  },
  {
    path: 'copd',
    title: 'chronicDisease.copd',
    description: 'chronicDisease.copdDesc',
    icon: CircleCheck,
    color: '#f093fb'
  },
  {
    path: 'hyperlipidemia',
    title: 'chronicDisease.hyperlipidemia',
    description: 'chronicDisease.hyperlipidemiaDesc',
    icon: Cpu,
    color: '#f5576c'
  },
  {
    path: 'gout',
    title: 'chronicDisease.gout',
    description: 'chronicDisease.goutDesc',
    icon: Warning,
    color: '#fa709a'
  },
  {
    path: 'asthma',
    title: 'chronicDisease.asthma',
    description: 'chronicDisease.asthmaDesc',
    icon: WindPower,
    color: '#4facfe'
  },
  {
    path: 'chronic-bronchitis',
    title: 'chronicDisease.chronicBronchitis',
    description: 'chronicDisease.chronicBronchitisDesc',
    icon: Operation,
    color: '#00f2fe'
  },
  {
    path: 'cor-pulmonale',
    title: 'chronicDisease.corPulmonale',
    description: 'chronicDisease.corPulmonaleDesc',
    icon: Service,
    color: '#43e97b'
  },
  {
    path: 'pulmonary-embolism',
    title: 'chronicDisease.pulmonaryEmbolism',
    description: 'chronicDisease.pulmonaryEmbolismDesc',
    icon: Promotion,
    color: '#fa709a'
  },
  {
    path: 'hepatitis-b',
    title: 'chronicDisease.hepatitisB',
    description: 'chronicDisease.hepatitisBDesc',
    icon: Operation,
    color: '#667eea'
  },
  {
    path: 'osteoporosis',
    title: 'chronicDisease.osteoporosis',
    description: 'chronicDisease.osteoporosisDesc',
    icon: Trophy,
    color: '#764ba2'
  },
  {
    path: 'rheumatoid-arthritis',
    title: 'chronicDisease.rheumatoidArthritis',
    description: 'chronicDisease.rheumatoidArthritisDesc',
    icon: Pointer,
    color: '#f093fb'
  },
  {
    path: 'thyroid',
    title: 'chronicDisease.thyroid',
    description: 'chronicDisease.thyroidDesc',
    icon: Connection,
    color: '#4facfe'
  },
  {
    path: 'kidney',
    title: 'chronicDisease.kidney',
    description: 'chronicDisease.kidneyDesc',
    icon: Filter,
    color: '#f5576c'
  }
]

function navigateTo(path: string) {
  router.push(`/chronic-disease/${path}`)
}

function goBack() {
  router.push('/')
}
</script>

<style scoped lang="scss">
.chronic-disease-index {
  padding: 20px;
}

.header-content {
  h2 {
    margin: 0 0 8px 0;
    font-size: 24px;
    color: var(--el-text-color-primary);
  }

  p {
    margin: 0;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }
}

.disease-grid {
  margin-top: 24px;
}

.disease-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  margin-bottom: 20px;
  background: var(--el-bg-color);
  border: 2px solid transparent;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    border-color: var(--disease-color);
    transform: translateY(-4px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);

    .arrow-icon {
      opacity: 1;
      transform: translateX(4px);
    }
  }
}

.disease-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--disease-color) 0%, color-mix(in srgb, var(--disease-color) 70%, white) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.disease-info {
  flex: 1;

  h3 {
    margin: 0 0 8px 0;
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  p {
    margin: 0;
    font-size: 13px;
    color: var(--el-text-color-secondary);
    line-height: 1.5;
  }
}

.arrow-icon {
  opacity: 0;
  color: var(--disease-color);
  transition: all 0.3s ease;
}
</style>
