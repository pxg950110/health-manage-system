<template>
  <div class="chronic-disease-page">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.thyroid') }}</h2>
          <p>{{ $t('chronicDisease.thyroidDesc') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-tabs v-model="activeTab" class="disease-tabs">
      <el-tab-pane :label="$t('chronicDisease.thyroidFunction')" name="function">
        <ThyroidFunctionMonitor />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.thyroidNodule')" name="nodule">
        <ThyroidNoduleManagement />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.thyroidMedication')" name="medication">
        <ThyroidMedication />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import ThyroidFunctionMonitor from '@/views/chronic-disease/components/thyroid/ThyroidFunctionMonitor.vue'
import ThyroidNoduleManagement from '@/views/chronic-disease/components/thyroid/ThyroidNoduleManagement.vue'
import ThyroidMedication from '@/views/chronic-disease/components/thyroid/ThyroidMedication.vue'

const router = useRouter()
const activeTab = ref('function')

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
