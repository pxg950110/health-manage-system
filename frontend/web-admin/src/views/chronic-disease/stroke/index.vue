<template>
  <div class="chronic-disease-page">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.stroke') }}</h2>
          <p>{{ $t('chronicDisease.strokeDesc') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-tabs v-model="activeTab" class="disease-tabs">
      <el-tab-pane :label="$t('chronicDisease.nihssScore')" name="nihss">
        <NIHSSScore />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.thrombolysis')" name="thrombolysis">
        <ThrombolysisRecord />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.rehabilitation')" name="rehabilitation">
        <RehabilitationAssessment />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.complication')" name="complication">
        <ComplicationMonitor />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.secondaryPrevention')" name="prevention">
        <SecondaryPrevention />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import NIHSSScore from '@/views/chronic-disease/components/stroke/NIHSSScore.vue'
import ThrombolysisRecord from '@/views/chronic-disease/components/stroke/ThrombolysisRecord.vue'
import RehabilitationAssessment from '@/views/chronic-disease/components/stroke/RehabilitationAssessment.vue'
import ComplicationMonitor from '@/views/chronic-disease/components/stroke/ComplicationMonitor.vue'
import SecondaryPrevention from '@/views/chronic-disease/components/stroke/SecondaryPrevention.vue'

const router = useRouter()
const activeTab = ref('nihss')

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
