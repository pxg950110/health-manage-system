<template>
  <div class="chronic-disease-page">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.copd') }}</h2>
          <p>{{ $t('chronicDisease.copdDesc') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-tabs v-model="activeTab" class="disease-tabs">
      <el-tab-pane :label="$t('chronicDisease.catScore')" name="cat">
        <CATScore />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.pulmonaryFunction')" name="pulmonary">
        <PulmonaryFunctionMonitor />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.exacerbation')" name="exacerbation">
        <ExacerbationAssessment />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.medication')" name="medication">
        <MedicationPlan />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.rehabilitation')" name="rehabilitation">
        <RespiratoryRehab />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import CATScore from '@/views/chronic-disease/components/copd/CATScore.vue'
import PulmonaryFunctionMonitor from '@/views/chronic-disease/components/copd/PulmonaryFunctionMonitor.vue'
import ExacerbationAssessment from '@/views/chronic-disease/components/copd/ExacerbationAssessment.vue'
import MedicationPlan from '@/views/chronic-disease/components/copd/MedicationPlan.vue'
import RespiratoryRehab from '@/views/chronic-disease/components/copd/RespiratoryRehab.vue'

const router = useRouter()
const activeTab = ref('cat')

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
