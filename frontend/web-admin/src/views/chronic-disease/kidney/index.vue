<template>
  <div class="chronic-disease-page">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.kidney') }}</h2>
          <p>{{ $t('chronicDisease.kidneyDesc') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-tabs v-model="activeTab" class="disease-tabs">
      <el-tab-pane :label="$t('chronicDisease.renalFunction')" name="renal">
        <RenalFunctionMonitor />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.egfrTrend')" name="egfr">
        <EgfrTrendChart />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.dialysisPlan')" name="dialysis">
        <DialysisPlanManager />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import RenalFunctionMonitor from '@/views/chronic-disease/components/kidney/RenalFunctionMonitor.vue'
import EgfrTrendChart from '@/views/chronic-disease/components/kidney/EgfrTrendChart.vue'
import DialysisPlanManager from '@/views/chronic-disease/components/kidney/DialysisPlanManager.vue'

const router = useRouter()
const activeTab = ref('renal')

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
