<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { metadataApi } from '@/api/metadata'

export interface DatabaseTable {
  tableName: string
  tableComment: string
  columnCount: number
  columns?: DatabaseColumn[]
}

export interface DatabaseColumn {
  columnName: string
  dataType: string
  columnType: string
  isNullable: string
  columnKey: string
  columnDefault: string | null
  extra: string
  columnComment: string
}

const props = defineProps<{
  modelValue: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  imported: [table: DatabaseTable]
}>()

const { t } = useI18n()

const loading = ref(false)
const importing = ref(false)
const searchQuery = ref('')
const selectedTables = ref<string[]>([])

const availableTables = ref<DatabaseTable[]>([])
const filteredTables = computed(() => {
  if (!searchQuery.value) return availableTables.value
  const query = searchQuery.value.toLowerCase()
  return availableTables.value.filter(table =>
    table.tableName.toLowerCase().includes(query) ||
    (table.tableComment && table.tableComment.toLowerCase().includes(query))
  )
})

const allSelected = computed({
  get: () => selectedTables.value.length === filteredTables.value.length && filteredTables.value.length > 0,
  set: (value: boolean) => {
    if (value) {
      selectedTables.value = filteredTables.value.map(t => t.tableName)
    } else {
      selectedTables.value = []
    }
  }
})

const someSelected = computed(() => {
  const count = selectedTables.value.length
  return count > 0 && count < filteredTables.value.length
})

// Load available database tables
const loadDatabaseTables = async () => {
  loading.value = true
  try {
    const data = await metadataApi.getDatabaseTables()
    availableTables.value = data
  } catch (error) {
    console.error('Failed to load database tables:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// Get column details for a table
const getTableColumns = async (tableName: string) => {
  try {
    const data = await metadataApi.getTableColumns(tableName)
    return data
  } catch (error) {
    console.error('Failed to load table columns:', error)
    return []
  }
}

// Preview table columns
const previewingTable = ref<string | null>(null)
const tableColumns = ref<DatabaseColumn[]>([])

const handlePreview = async (tableName: string) => {
  if (previewingTable.value === tableName) {
    previewingTable.value = null
    tableColumns.value = []
    return
  }

  previewingTable.value = tableName
  tableColumns.value = await getTableColumns(tableName)
}

// Import selected tables
const handleImport = async () => {
  if (selectedTables.value.length === 0) {
    ElMessage.warning(t('tableStructure.selectTableToImport'))
    return
  }

  importing.value = true
  try {
    // Import each selected table
    for (const tableName of selectedTables.value) {
      const table = availableTables.value.find(t => t.tableName === tableName)
      if (table) {
        await metadataApi.importDatabaseTable(tableName)
        emit('imported', table)
      }
    }

    ElMessage.success(t('messages.importSuccess', { count: selectedTables.value.length }))
    handleClose()
  } catch (error) {
    console.error('Failed to import tables:', error)
    ElMessage.error(t('messages.importFailed'))
  } finally {
    importing.value = false
  }
}

// Close dialog
const handleClose = () => {
  emit('update:modelValue', false)
  selectedTables.value = []
  searchQuery.value = ''
  previewingTable.value = null
  tableColumns.value = []
}

// Get data type display
const getDataTypeDisplay = (column: DatabaseColumn) => {
  let type = column.dataType.toUpperCase()
  if (column.columnType && column.columnType.includes('(')) {
    const match = column.columnType.match(/\(([^)]+)\)/)
    if (match) {
      type += `(${match[1]})`
    }
  }
  return type
}

// Get primary key icon
const isPrimaryKey = (column: DatabaseColumn) => {
  return column.columnKey === 'PRI'
}

onMounted(() => {
  if (props.modelValue) {
    loadDatabaseTables()
  }
})

// Watch for dialog opening
watch(() => props.modelValue, (isOpen) => {
  if (isOpen && availableTables.value.length === 0) {
    loadDatabaseTables()
  }
})
</script>

<template>
  <el-dialog
    :model-value="modelValue"
    :title="t('tableStructure.importDatabaseTable')"
    width="900px"
    @close="handleClose"
    :close-on-click-modal="false"
  >
    <div class="table-import-dialog">
      <!-- Search -->
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          :placeholder="t('tableStructure.searchTablePlaceholder')"
          clearable
          :prefix-icon="Search"
        >
        </el-input>
      </div>

      <!-- Table List -->
      <div class="table-list" v-loading="loading">
        <div class="list-header">
          <el-checkbox
            v-model="allSelected"
            :indeterminate="someSelected"
          >
            {{ t('common.selectAll') }}
          </el-checkbox>
          <span class="selected-count">
            {{ selectedTables.length }} / {{ filteredTables.length }} {{ t('tableStructure.selected') }}
          </span>
        </div>

        <el-scrollbar max-height="400px">
          <div
            v-for="table in filteredTables"
            :key="table.tableName"
            class="table-item"
            :class="{ selected: selectedTables.includes(table.tableName) }"
          >
            <div class="table-main">
              <el-checkbox
                :model-value="selectedTables.includes(table.tableName)"
                @change="checked => {
                  if (checked) {
                    selectedTables.push(table.tableName)
                  } else {
                    selectedTables = selectedTables.filter(t => t !== table.tableName)
                  }
                }"
              >
                <span class="table-name">{{ table.tableName }}</span>
              </el-checkbox>
              <span class="table-comment">{{ table.tableComment || '-' }}</span>
              <span class="column-count">{{ table.columnCount }} {{ t('tableStructure.columns') }}</span>
              <el-button
                link
                type="primary"
                :icon="View"
                @click="handlePreview(table.tableName)"
              >
                {{ previewingTable === table.tableName ? t('common.collapse') : t('common.view') }}
              </el-button>
            </div>

            <!-- Column Preview -->
            <div v-if="previewingTable === table.tableName" class="column-preview">
              <el-table
                :data="tableColumns"
                size="small"
                max-height="200px"
              >
                <el-table-column prop="columnName" :label="t('tableStructure.columnName')" width="150" />
                <el-table-column :label="t('tableStructure.dataType')" width="120">
                  <template #default="{ row }">
                    <el-tag v-if="isPrimaryKey(row)" type="danger" size="small">PK</el-tag>
                    <span>{{ getDataTypeDisplay(row) }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="isNullable" :label="t('tableStructure.isNullable')" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.isNullable === 'YES' ? 'success' : 'info'" size="small">
                      {{ row.isNullable === 'YES' ? t('common.yes') : t('common.no') }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="columnDefault" :label="t('tableStructure.defaultValue')" show-overflow-tooltip />
                <el-table-column prop="columnComment" :label="t('tableStructure.columnComment')" show-overflow-tooltip />
              </el-table>
            </div>
          </div>
        </el-scrollbar>

        <el-empty
          v-if="filteredTables.length === 0 && !loading"
          :description="t('tableStructure.noTablesFound')"
        />
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose" :disabled="importing">
        {{ t('common.cancel') }}
      </el-button>
      <el-button
        type="primary"
        :loading="importing"
        :disabled="selectedTables.length === 0"
        @click="handleImport"
      >
        {{ t('tableStructure.importSelected') }} ({{ selectedTables.length }})
      </el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts">
import { Search, View } from '@element-plus/icons-vue'
export default {
  components: { Search, View }
}
</script>

<style scoped lang="scss">
.table-import-dialog {
  .search-bar {
    margin-bottom: 16px;
  }

  .table-list {
    border: 1px solid #ebeef5;
    border-radius: 8px;
    padding: 12px;

    .list-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 8px 12px;
      background-color: #f5f7fa;
      border-radius: 6px;
      margin-bottom: 12px;

      .selected-count {
        font-size: 14px;
        color: #909399;
      }
    }

    .table-item {
      border: 1px solid #ebeef5;
      border-radius: 6px;
      margin-bottom: 8px;
      overflow: hidden;
      transition: all 0.3s;

      &:hover {
        border-color: #c0c4cc;
      }

      &.selected {
        background-color: #ecf5ff;
        border-color: #409eff;
      }

      .table-main {
        display: flex;
        align-items: center;
        padding: 10px 12px;
        gap: 12px;

        .table-name {
          font-weight: 500;
          color: #303133;
        }

        .table-comment {
          flex: 1;
          color: #606266;
          font-size: 14px;
        }

        .column-count {
          color: #909399;
          font-size: 13px;
        }
      }

      .column-preview {
        border-top: 1px solid #ebeef5;
        padding: 8px 12px;
        background-color: #fafafa;
      }
    }
  }
}
</style>
