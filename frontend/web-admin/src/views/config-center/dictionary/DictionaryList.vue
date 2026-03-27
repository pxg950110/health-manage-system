<template>
  <div class="dictionary-list">
    <div class="page-header">
      <h2 class="page-title">{{ $t('configCenter.dictionaryList') }}</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        {{ $t('configCenter.createDictionary') }}
      </el-button>
    </div>

    <div class="content-area">
      <el-empty :description="$t('common.comingSoon')" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Plus } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

const router = useRouter()

function handleCreate() {
  // TODO: 实现创建字典功能
  console.log('Create dictionary')
}
</script>

<style scoped lang="scss">
.dictionary-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.content-area {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 40px;
  border: 1px solid var(--color-border-light);
}
</style>
