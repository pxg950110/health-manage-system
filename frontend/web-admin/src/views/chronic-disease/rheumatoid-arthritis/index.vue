<template>
  <div class="chronic-disease-page">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.rheumatoidArthritis') }}</h2>
          <p>{{ $t('chronicDisease.rheumatoidArthritisDesc') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-tabs v-model="activeTab" class="disease-tabs">
      <el-tab-pane :label="$t('chronicDisease.jointExamination')" name="joint">
        <JointExamination />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.functionalAssessment')" name="functional">
        <FunctionalAssessment />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.dmardTreatment')" name="treatment">
        <DmardTreatment />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import JointExamination from '@/views/chronic-disease/components/rheumatoid-arthritis/JointExamination.vue'
import FunctionalAssessment from '@/views/chronic-disease/components/rheumatoid-arthritis/FunctionalAssessment.vue'
import DmardTreatment from '@/views/chronic-disease/components/rheumatoid-arthritis/DmardTreatment.vue'

const router = useRouter()
const activeTab = ref('joint')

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
