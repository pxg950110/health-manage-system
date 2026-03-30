<template>
  <div class="data-table-wrapper">
    <el-table
      :data="data"
      :loading="loading"
      :stripe="stripe"
      :border="border"
      :height="height"
      :max-height="maxHeight"
      v-bind="$attrs"
    >
      <slot></slot>
      <template #empty>
        <el-empty :description="emptyText" />
      </template>
    </el-table>
    <div v-if="showPagination && total > 0" class="table-pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="pageSizes"
        :total="total"
        :layout="paginationLayout"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const props = withDefaults(defineProps<{
  data: any[]
  loading?: boolean
  stripe?: boolean
  border?: boolean
  height?: string | number
  maxHeight?: string | number
  emptyText?: string
  showPagination?: boolean
  total?: number
  page?: number
  limit?: number
  pageSizes?: number[]
  paginationLayout?: string
}>(), {
  loading: false,
  stripe: true,
  border: false,
  emptyText: '暂无数据',
  showPagination: true,
  total: 0,
  page: 1,
  limit: 10,
  pageSizes: () => [10, 20, 50, 100],
  paginationLayout: 'total, sizes, prev, pager, next, jumper'
})

const emit = defineEmits<{
  (e: 'update:page', value: number): void
  (e: 'update:limit', value: number): void
  (e: 'pagination', page: number, limit: number): void
}>()

const currentPage = computed({
  get: () => props.page,
  set: (val) => emit('update:page', val)
})

const pageSize = computed({
  get: () => props.limit,
  set: (val) => emit('update:limit', val)
})

const handleSizeChange = (size: number) => {
  emit('pagination', currentPage.value, size)
}

const handleCurrentChange = (page: number) => {
  emit('pagination', page, pageSize.value)
}
</script>

<style scoped>
.data-table-wrapper {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
  overflow: hidden;
}

.data-table-wrapper :deep(.el-table) {
  font-size: 14px;
}

.data-table-wrapper :deep(.el-table th) {
  background-color: #F9FAFB;
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.data-table-wrapper :deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: #F9FAFB;
}

.data-table-wrapper :deep(.el-table--enable-row-hover .el-table__body tr:hover > td) {
  background-color: #EFF6FF;
}

.data-table-wrapper :deep(.el-table td) {
  color: var(--color-text-secondary);
}

.table-pagination {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0;
}
</style>
