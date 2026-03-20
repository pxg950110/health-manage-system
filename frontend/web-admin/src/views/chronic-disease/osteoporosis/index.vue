<template>
  <div class="chronic-disease-page">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.osteoporosis') }}</h2>
          <p>{{ $t('chronicDisease.osteoporosisDesc') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-tabs v-model="activeTab" class="disease-tabs">
      <el-tab-pane :label="$t('chronicDisease.boneDensity')" name="density">
        <BoneDensityMonitor />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.fractureRisk')" name="fracture">
        <FractureRiskAssessment />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.antiOsteoporosis')" name="treatment">
        <AntiOsteoporosisTreatment />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import BoneDensityMonitor from '@/views/chronic-disease/components/osteoporosis/BoneDensityMonitor.vue'
import FractureRiskAssessment from '@/views/chronic-disease/components/osteoporosis/FractureRiskAssessment.vue'
import AntiOsteoporosisTreatment from '@/views/chronic-disease/components/osteoporosis/AntiOsteoporosisTreatment.vue'

const router = useRouter()
const activeTab = ref('density')

function goBack() {
  router.push('/chronic-disease')
}
</script>

<style scoped lang="scss">
.chronic-disease-page {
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

.disease-tabs {
  margin-top: 20px;

  :deep(.el-tabs__content) {
    padding: 20px 0;
  }
}
</style>
