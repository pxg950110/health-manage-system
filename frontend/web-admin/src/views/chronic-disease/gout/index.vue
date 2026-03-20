<template>
  <div class="chronic-disease-page">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ $t('chronicDisease.gout') }}</h2>
          <p>{{ $t('chronicDisease.goutDesc') }}</p>
        </div>
      </template>
    </el-page-header>

    <el-tabs v-model="activeTab" class="disease-tabs">
      <el-tab-pane :label="$t('chronicDisease.uricAcidMonitor')" name="uric">
        <UricAcidMonitor />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.acuteAttack')" name="acute">
        <AcuteAttack />
      </el-tab-pane>
      <el-tab-pane :label="$t('chronicDisease.uricLowering')" name="therapy">
        <UricLoweringTherapy />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import UricAcidMonitor from '@/views/chronic-disease/components/gout/UricAcidMonitor.vue'
import AcuteAttack from '@/views/chronic-disease/components/gout/AcuteAttack.vue'
import UricLoweringTherapy from '@/views/chronic-disease/components/gout/UricLoweringTherapy.vue'

const router = useRouter()
const activeTab = ref('uric')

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
