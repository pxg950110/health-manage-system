<template>
  <div class="chronic-disease-page">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.corPulmonale') }}</h2>
          <p>{{ $t('chronicDisease.corPulmonaleDesc') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-tabs v-model="activeTab" class="disease-tabs">
      <el-tab-pane :label="$t('chronicDisease.pulmonaryArteryPressure')" name="pressure">
        <PulmonaryArteryPressure />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.echocardiography')" name="echo">
        <Echocardiography />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.bnpMonitor')" name="bnp">
        <BNPMonitor />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import PulmonaryArteryPressure from '@/views/chronic-disease/components/cor-pulmonale/PulmonaryArteryPressure.vue'
import Echocardiography from '@/views/chronic-disease/components/cor-pulmonale/Echocardiography.vue'
import BNPMonitor from '@/views/chronic-disease/components/cor-pulmonale/BNPMonitor.vue'

const router = useRouter()
const activeTab = ref('pressure')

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
