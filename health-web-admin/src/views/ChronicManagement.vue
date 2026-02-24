<template>
  <div class="chronic-management">
    <div class="page-header">
      <div class="header-content">
        <h1>{{ $t('management.chronicManagement') }}</h1>
        <p class="subtitle">{{ $t('management.chronicManagementDesc') }}</p>
      </div>
    </div>

    <div class="content-placeholder">
      <el-empty :description="$t('common.noData')">
        <template #image>
          <el-icon :size="80" color="#00d4aa"><FirstAidKit /></el-icon>
        </template>
      </el-empty>
    </div>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.chronic-management {
  padding: 0;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 700;
  color: #1a1f36;
  margin: 0;
}

.subtitle {
  font-size: 14px;
  color: #6b7280;
  margin: 4px 0 0;
}

.content-placeholder {
  background: #fff;
  border-radius: 16px;
  padding: 60px;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}
</style>
