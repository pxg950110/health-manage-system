<template>
  <div class="h-table-wrapper">
    <div v-if="showToolbar" class="h-table-toolbar">
      <div class="toolbar-left">
        <slot name="toolbar-left" />
      </div>
      <div class="toolbar-right">
        <slot name="toolbar-right" />
        <el-button v-if="showRefresh" :icon="Refresh" circle @click="handleRefresh" />
        <el-dropdown v-if="showColumnSetting" trigger="click">
          <el-button :icon="Setting" circle />
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-for="col in columns" :key="col.prop">
                <el-checkbox v-model="col.visible" @change="handleColumnChange">
                  {{ col.label }}
                </el-checkbox>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <el-table
      ref="tableRef"
      v-loading="loading"
      :data="data"
      :border="border"
      :stripe="stripe"
      :height="height"
      :max-height="maxHeight"
      :row-key="rowKey"
      :default-sort="defaultSort"
      @selection-change="handleSelectionChange"
      @sort-change="handleSortChange"
    >
      <el-table-column v-if="showSelection" type="selection" width="55" />
      <el-table-column v-if="showIndex" type="index" label="序号" width="60" />
      <template v-for="col in visibleColumns" :key="col.prop">
        <el-table-column
          :prop="col.prop"
          :label="col.label"
          :width="col.width"
          :min-width="col.minWidth"
          :fixed="col.fixed"
          :sortable="col.sortable"
          :align="col.align || 'center'"
        >
          <template #default="{ row, column, $index }">
            <slot v-if="col.slot" :name="col.slot" :row="row" :column="column" :index="$index" />
            <span v-else>{{ row[col.prop] }}</span>
          </template>
        </el-table-column>
      </template>
      <el-table-column v-if="showAction" label="操作" :width="actionWidth" fixed="right">
        <template #default="{ row, $index }">
          <slot name="action" :row="row" :index="$index" />
        </template>
      </el-table-column>
    </el-table>

    <div v-if="showPagination" class="h-table-pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="pageSizes"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Refresh, Setting } from '@element-plus/icons-vue'
import type { TableColumnCtx } from 'element-plus'

interface Column {
  prop: string
  label: string
  width?: number
  minWidth?: number
  fixed?: 'left' | 'right' | true
  sortable?: boolean | 'custom'
  align?: 'left' | 'center' | 'right'
  slot?: string
  visible?: boolean
}

interface Props {
  data: any[]
  columns: Column[]
  loading?: boolean
  border?: boolean
  stripe?: boolean
  height?: string | number
  maxHeight?: string | number
  rowKey?: string
  defaultSort?: { prop: string; order: string }
  showToolbar?: boolean
  showSelection?: boolean
  showIndex?: boolean
  showAction?: boolean
  showRefresh?: boolean
  showColumnSetting?: boolean
  showPagination?: boolean
  actionWidth?: number
  total?: number
  pageSizes?: number[]
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  border: true,
  stripe: true,
  showToolbar: true,
  showSelection: false,
  showIndex: false,
  showAction: false,
  showRefresh: true,
  showColumnSetting: true,
  showPagination: true,
  actionWidth: 200,
  total: 0,
  pageSizes: () => [10, 20, 50, 100]
})

const emit = defineEmits<{
  refresh: []
  selectionChange: [selection: any[]]
  sortChange: [sort: { column: any; prop: string; order: string }]
  sizeChange: [size: number]
  currentChange: [page: number]
}>()

const tableRef = ref()
const currentPage = ref(1)
const pageSize = ref(10)

const visibleColumns = computed(() => props.columns.filter((c) => c.visible !== false))

function handleRefresh() {
  emit('refresh')
}

function handleSelectionChange(selection: any[]) {
  emit('selectionChange', selection)
}

function handleSortChange(sort: { column: any; prop: string; order: string }) {
  emit('sortChange', sort)
}

function handleSizeChange(size: number) {
  pageSize.value = size
  emit('sizeChange', size)
}

function handleCurrentChange(page: number) {
  currentPage.value = page
  emit('currentChange', page)
}

function handleColumnChange() {
  // 列配置变更
}

function clearSelection() {
  tableRef.value?.clearSelection()
}

defineExpose({
  clearSelection
})
</script>

<style lang="scss" scoped>
.h-table-wrapper {
  background-color: #fff;
  border-radius: $border-radius-base;
  padding: 20px;

  .h-table-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    .toolbar-left {
      display: flex;
      gap: 12px;
    }

    .toolbar-right {
      display: flex;
      gap: 8px;
    }
  }

  .h-table-pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 16px;
  }
}
</style>
