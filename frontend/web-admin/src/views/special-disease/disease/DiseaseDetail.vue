<template>
  <div class="disease-detail-page">
    <!-- 页面头部 -->
    <div class="detail-header" :style="{ borderLeftColor: diseaseConfig?.color || '#3B82F6' }">
      <div class="header-left">
        <el-button text @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <span class="disease-emoji">{{ diseaseConfig?.emoji }}</span>
        <h2 class="disease-name">{{ diseaseConfig?.name || diseaseCode }}</h2>
      </div>
      <div class="header-right">
        <el-button @click="goToConfig">
          <el-icon><Setting /></el-icon>
          配置
        </el-button>
      </div>
    </div>

    <!-- 配置不存在提示 -->
    <el-empty v-if="!diseaseConfig" description="未找到该病种配置">
      <el-button type="primary" @click="goBack">返回列表</el-button>
    </el-empty>

    <!-- Tab 区域 -->
    <el-tabs
      v-else
      v-model="activeTab"
      type="border-card"
      class="detail-tabs"
    >
      <el-tab-pane label="概览" name="overview" :lazy="true">
        <DiseaseOverview :disease-code="diseaseCode" :disease-config="diseaseConfig" />
      </el-tab-pane>

      <el-tab-pane label="患者列表" name="patients" :lazy="true">
        <PatientList :disease-code="diseaseCode" :disease-config="diseaseConfig" />
      </el-tab-pane>

      <el-tab-pane label="指标监测" name="indicators" :lazy="true">
        <IndicatorMonitor :disease-code="diseaseCode" :disease-config="diseaseConfig" />
      </el-tab-pane>

      <el-tab-pane label="评估管理" name="assessment" :lazy="true">
        <AssessmentManager :disease-code="diseaseCode" :disease-config="diseaseConfig" />
      </el-tab-pane>

      <el-tab-pane label="随访" name="followup" :lazy="true">
        <FollowUpPlan :disease-code="diseaseCode" :disease-config="diseaseConfig" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Setting } from '@element-plus/icons-vue'
import { getDiseaseConfig, type DiseaseConfig } from '../composables/diseaseConfigs'
import DiseaseOverview from './components/DiseaseOverview.vue'
import PatientList from './components/PatientList.vue'
import IndicatorMonitor from './components/IndicatorMonitor.vue'
import AssessmentManager from './components/AssessmentManager.vue'
import FollowUpPlan from './components/FollowUpPlan.vue'

const route = useRoute()
const router = useRouter()

const activeTab = ref('overview')

const diseaseCode = computed(() => (route.params.code as string) || '')
const diseaseConfig = computed<DiseaseConfig | undefined>(() => getDiseaseConfig(diseaseCode.value))

function goBack() {
  router.push('/special-disease')
}

function goToConfig() {
  router.push('/special-disease/types')
}

// 支持通过 query.tab 切换到指定 tab
onMounted(() => {
  const tab = route.query.tab as string
  if (tab && ['overview', 'patients', 'indicators', 'assessment', 'followup'].includes(tab)) {
    activeTab.value = tab
  }
})
</script>

<style scoped lang="scss">
.disease-detail-page {
  padding: 0;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  margin-bottom: 16px;
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
  border-left: 4px solid #3B82F6;

  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .disease-emoji {
    font-size: 28px;
  }

  .disease-name {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
    color: var(--color-text-primary);
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 10px;
  }
}

.detail-tabs {
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);

  :deep(.el-tabs__content) {
    padding: 20px;
  }
}
</style>
