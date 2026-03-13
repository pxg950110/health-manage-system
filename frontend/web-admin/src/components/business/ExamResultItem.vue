<template>
  <div class="exam-result-item" :class="{ 'is-abnormal': result.isAbnormal }">
    <div class="result-header">
      <span class="result-name">{{ result.labItemName || result.examItemName }}</span>
      <el-tag :type="result.isAbnormal ? 'danger' : 'success'" size="small">
        {{ result.isAbnormal ? '异常' : '正常' }}
      </el-tag>
    </div>
    <div class="result-value">
      <span class="value" :class="{ 'abnormal-value': result.isAbnormal }">
        {{ result.result }}
      </span>
      <span v-if="result.resultUnit" class="unit">{{ result.resultUnit }}</span>
    </div>
    <div v-if="showRefRange" class="result-ref">
      <span v-if="result.refRangeLow && result.refRangeHigh">
        参考范围: {{ result.refRangeLow }} - {{ result.refRangeHigh }}
      </span>
      <span v-else-if="result.refRange">
        参考范围: {{ result.refRange }}
      </span>
    </div>
    <div v-if="result.description" class="result-desc">
      {{ result.description }}
    </div>
  </div>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  result: {
    labItemName?: string
    examItemName?: string
    result: string
    resultUnit?: string
    isAbnormal: boolean
    refRangeLow?: number
    refRangeHigh?: number
    refRange?: string
    description?: string
  }
  showRefRange?: boolean
}>(), {
  showRefRange: true
})
</script>

<style scoped>
.exam-result-item {
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 3px solid #67c23a;
}

.exam-result-item.is-abnormal {
  background: #fef0f0;
  border-left-color: #f56c6c;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.result-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.result-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.value.abnormal-value {
  color: #f56c6c;
}

.unit {
  font-size: 14px;
  font-weight: normal;
  color: #909399;
  margin-left: 4px;
}

.result-ref {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.result-desc {
  font-size: 12px;
  color: #606266;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed #ebeef5;
}
</style>
