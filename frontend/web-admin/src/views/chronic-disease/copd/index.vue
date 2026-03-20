<template>
  <div class="copd-page">
    <!-- 患者信息头部 -->
    <div class="patient-header" :style="{ '--disease-color': 'var(--disease-copd)', '--disease-gradient': 'var(--disease-copd-gradient)' }">
      <div class="header-top">
        <el-button text @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回列表
        </el-button>
      </div>

      <div class="header-main">
        <div class="disease-info">
          <div class="disease-icon">
            <el-icon :size="32"><CircleCheck /></el-icon>
          </div>
          <div class="disease-text">
            <h1>{{ $t('chronicDisease.copd') }}</h1>
            <p>{{ $t('chronicDisease.copdDesc') }}</p>
          </div>
        </div>

        <div v-if="currentPatient" class="patient-info">
          <el-avatar :size="48" class="patient-avatar">
            {{ currentPatient.name.charAt(0) }}
          </el-avatar>
          <div class="patient-details">
            <div class="patient-name">{{ currentPatient.name }}</div>
            <div class="patient-meta">
              <span>{{ currentPatient.gender === 'male' ? '男' : '女' }}</span>
              <span class="separator">|</span>
              <span>{{ currentPatient.age }}岁</span>
              <span class="separator">|</span>
              <span>病历号: {{ currentPatient.medicalRecordNo }}</span>
            </div>
            <div v-if="currentPatient.tags?.length" class="patient-tags">
              <el-tag
                v-for="tag in currentPatient.tags"
                :key="tag"
                size="small"
                effect="plain"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </div>

        <div v-else class="no-patient-hint">
          <el-alert
            type="warning"
            :closable="false"
            show-icon
          >
            <template #title>
              <span>请先选择患者</span>
              <el-button type="primary" size="small" text @click="goToPatientSelect">
                选择患者
              </el-button>
            </template>
          </el-alert>
        </div>
      </div>
    </div>

    <!-- 功能模块导航 -->
    <div class="module-nav">
      <div class="nav-tabs">
        <div
          v-for="module in modules"
          :key="module.key"
          class="nav-tab"
          :class="{ active: activeTab === module.key }"
          @click="activeTab = module.key"
        >
          <el-icon><component :is="module.icon" /></el-icon>
          <span>{{ $t(module.title) }}</span>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="module-content">
      <Transition name="fade" mode="out-in">
        <KeepAlive>
          <component :is="currentComponent" :key="activeTab" />
        </KeepAlive>
      </Transition>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, shallowRef, markRaw } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowLeft,
  CircleCheck,
  DataAnalysis,
  Warning,
  FirstAidKit,
  Stopwatch
} from '@element-plus/icons-vue'
import { usePatientContext } from '@/composables/usePatientContext'
import CATScore from '@/views/chronic-disease/components/copd/CATScore.vue'
import PulmonaryFunctionMonitor from '@/views/chronic-disease/components/copd/PulmonaryFunctionMonitor.vue'
import ExacerbationAssessment from '@/views/chronic-disease/components/copd/ExacerbationAssessment.vue'
import MedicationPlan from '@/views/chronic-disease/components/copd/MedicationPlan.vue'
import RespiratoryRehab from '@/views/chronic-disease/components/copd/RespiratoryRehab.vue'

const router = useRouter()
const { currentPatient, hasPatient } = usePatientContext()

const activeTab = ref('cat')

interface Module {
  key: string
  title: string
  icon: any
  component: any
}

const modules: Module[] = [
  {
    key: 'cat',
    title: 'chronicDisease.catScore',
    icon: markRaw(DataAnalysis),
    component: markRaw(CATScore)
  },
  {
    key: 'pulmonary',
    title: 'chronicDisease.pulmonaryFunction',
    icon: markRaw(CircleCheck),
    component: markRaw(PulmonaryFunctionMonitor)
  },
  {
    key: 'exacerbation',
    title: 'chronicDisease.exacerbation',
    icon: markRaw(Warning),
    component: markRaw(ExacerbationAssessment)
  },
  {
    key: 'medication',
    title: 'chronicDisease.medication',
    icon: markRaw(FirstAidKit),
    component: markRaw(MedicationPlan)
  },
  {
    key: 'rehabilitation',
    title: 'chronicDisease.rehabilitation',
    icon: markRaw(Stopwatch),
    component: markRaw(RespiratoryRehab)
  }
]

const currentComponent = computed(() => {
  const module = modules.find(m => m.key === activeTab.value)
  return module?.component || CATScore
})

const goBack = () => {
  router.push('/chronic-disease')
}

const goToPatientSelect = () => {
  router.push('/chronic-disease')
}
</script>

<style scoped lang="scss">
.copd-page {
  --disease-color: var(--disease-copd);
  --disease-gradient: var(--disease-copd-gradient);
}

.patient-header {
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  padding: 20px 24px;
  margin-bottom: 20px;
}

.header-top {
  margin-bottom: 16px;
}

.back-btn {
  color: var(--color-text-secondary);
  padding: 0;

  &:hover {
    color: var(--disease-color);
  }
}

.header-main {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;

  @media (max-width: 992px) {
    flex-direction: column;
  }
}

.disease-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.disease-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-lg);
  background: var(--disease-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.disease-text {
  h1 {
    margin: 0 0 6px 0;
    font-size: 22px;
    font-weight: 600;
    color: var(--color-text-primary);
  }

  p {
    margin: 0;
    font-size: 14px;
    color: var(--color-text-secondary);
  }
}

.patient-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-md);
}

.patient-avatar {
  background: var(--disease-gradient);
  color: white;
  font-weight: 600;
}

.patient-details {
  flex: 1;
}

.patient-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.patient-meta {
  font-size: 13px;
  color: var(--color-text-secondary);

  .separator {
    margin: 0 8px;
    color: var(--color-border-medium);
  }
}

.patient-tags {
  margin-top: 8px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;

  .el-tag {
    margin: 0;
  }
}

.no-patient-hint {
  flex: 1;
  max-width: 400px;

  .el-alert {
    padding: 12px 16px;
  }
}

.module-nav {
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  padding: 8px;
  margin-bottom: 20px;
}

.nav-tabs {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 2px;
}

.nav-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  transition: all var(--transition-fast);
  white-space: nowrap;

  &:hover {
    background: var(--color-bg-secondary);
    color: var(--disease-color);
  }

  &.active {
    background: var(--disease-color);
    color: white;
    box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
  }

  .el-icon {
    font-size: 18px;
  }
}

.module-content {
  min-height: 400px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
