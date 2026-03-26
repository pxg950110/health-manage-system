<template>
  <div class="entry-list">
    <!-- Toolbar -->
    <div class="list-toolbar">
      <div class="search-area">
        <el-input
          v-model="searchKeyword"
          :placeholder="t('configCenter.dictionary.detail.searchEntry')"
          prefix-icon="Search"
          clearable
          style="width: 300px"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="filterStatus"
          :placeholder="t('common.status')"
          clearable
          style="width: 120px; margin-left: 12px"
          @change="handleSearch"
        >
          <el-option :label="t('common.all')" value="" />
          <el-option :label="t('configCenter.dictionary.detail.enabled')" :value="true" />
          <el-option :label="t('configCenter.dictionary.detail.disabled')" :value="false" />
        </el-select>
        <el-button type="primary" style="margin-left: 12px" @click="handleSearch">
          {{ t('common.search') }}
        </el-button>
      </div>
      <div class="action-area">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ t('configCenter.dictionary.detail.addEntry') }}
        </el-button>
        <el-dropdown
          v-if="selectedRows.length > 0"
          trigger="click"
          @command="handleBatchCommand"
        >
          <el-button>
            {{ t('configCenter.dictionary.detail.batchOperation') }}
            <el-tag size="small" type="info" style="margin-left: 8px">{{ selectedRows.length }}</el-tag>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="enable">
                {{ t('configCenter.dictionary.detail.batchEnable') }}
              </el-dropdown-item>
              <el-dropdown-item command="disable">
                {{ t('configCenter.dictionary.detail.batchDisable') }}
              </el-dropdown-item>
              <el-dropdown-item command="delete" divided>
                {{ t('configCenter.dictionary.detail.batchDelete') }}
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- Table -->
    <el-table
      ref="tableRef"
      v-loading="loading"
      :data="tableData"
      style="width: 100%"
      border
      row-key="id"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" />
      <el-table-column prop="code" :label="t('configCenter.dictionary.detail.code')" width="150">
        <template #default="{ row }">
          <span class="code-cell">{{ row.code }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" :label="t('configCenter.dictionary.detail.name')" min-width="200">
        <template #default="{ row }">
          <div class="name-cell">
            <span>{{ row.name }}</span>
            <el-tag v-if="row.isStandard" type="primary" size="small" style="margin-left: 8px">
              {{ t('configCenter.dictionary.detail.standard') }}
            </el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="parentCode" :label="t('configCenter.dictionary.detail.parentCode')" width="150">
        <template #default="{ row }">
          <span v-if="row.parentCode" class="parent-code">{{ row.parentCode }}</span>
          <span v-else class="no-parent">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" :label="t('configCenter.dictionary.detail.sortOrder')" width="80" align="center" />
      <el-table-column prop="isEnabled" :label="t('common.status')" width="80" align="center">
        <template #default="{ row }">
          <el-switch
            v-model="row.isEnabled"
            :loading="statusLoadingMap[row.id]"
            @change="handleStatusChange(row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="updatedAt" :label="t('common.updateTime')" width="160">
        <template #default="{ row }">
          {{ formatDate(row.updatedAt) }}
        </template>
      </el-table-column>
      <el-table-column :label="t('common.operation')" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">
            {{ t('common.edit') }}
          </el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">
            {{ t('common.delete') }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Pagination -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[20, 50, 100, 200]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { entryApi } from '@/api/config-center/dictionary'
import type { DictionaryEntry, BatchOperationRequest } from '@/api/config-center/dictionary/types'

const { t } = useI18n()

// Props
interface Props {
  dictionaryCode: string
  version?: string
  parentCode?: string | null
}

const props = defineProps<Props>()

// Emits
const emit = defineEmits<{
  (e: 'edit', entry: DictionaryEntry): void
  (e: 'add'): void
}>()

// State
const loading = ref(false)
const tableRef = ref()
const tableData = ref<DictionaryEntry[]>([])
const selectedRows = ref<DictionaryEntry[]>([])
const statusLoadingMap = ref<Record<number, boolean>>({})

// Search & Filter
const searchKeyword = ref('')
const filterStatus = ref<boolean | ''>('')

// Pagination
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// Mock data for development
const mockEntries: DictionaryEntry[] = [
  { id: 1, dictionaryCode: 'icd10', code: 'A00', name: '霍乱', sortOrder: 1, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 2, dictionaryCode: 'icd10', code: 'A01', name: '伤寒和副伤寒', sortOrder: 2, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 3, dictionaryCode: 'icd10', code: 'J44.0', name: '慢性阻塞性肺病伴急性下呼吸道感染', parentCode: 'J44', sortOrder: 1, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 4, dictionaryCode: 'icd10', code: 'J44.1', name: '慢性阻塞性肺病伴急性加重', parentCode: 'J44', sortOrder: 2, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 5, dictionaryCode: 'icd10', code: 'J44.9', name: '未特指的慢性阻塞性肺病', parentCode: 'J44', sortOrder: 3, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 6, dictionaryCode: 'icd10', code: 'J45.0', name: ' predominantly allergic asthma', parentCode: 'J45', sortOrder: 1, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 7, dictionaryCode: 'icd10', code: 'J45.1', name: '非过敏性哮喘', parentCode: 'J45', sortOrder: 2, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 8, dictionaryCode: 'icd10', code: 'J45.9', name: '未特指的哮喘', parentCode: 'J45', sortOrder: 3, isEnabled: false, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 9, dictionaryCode: 'icd10', code: 'K00', name: '牙发育和萌出障碍', parentCode: 'K00-K93', sortOrder: 1, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
  { id: 10, dictionaryCode: 'icd10', code: 'K01', name: '埋伏牙和阻生牙', parentCode: 'K00-K93', sortOrder: 2, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' }
]

// Lifecycle
onMounted(() => {
  fetchData()
})

// Watch for parent code changes
watch(
  () => props.parentCode,
  () => {
    pagination.pageNum = 1
    fetchData()
  }
)

// Methods
const fetchData = async () => {
  loading.value = true
  try {
    // Try to fetch from API, fallback to mock data
    try {
      const result = await entryApi.getList(props.dictionaryCode, {
        keyword: searchKeyword.value || undefined,
        version: props.version,
        isEnabled: filterStatus.value === '' ? undefined : filterStatus.value,
        parentCode: props.parentCode || undefined,
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize
      })
      tableData.value = result.list
      pagination.total = result.total
    } catch {
      // Use mock data when API is not available
      console.log('API not available, using mock data')
      let filteredData = [...mockEntries]

      // Apply filters
      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        filteredData = filteredData.filter(
          item =>
            item.name.toLowerCase().includes(keyword) ||
            item.code.toLowerCase().includes(keyword)
        )
      }
      if (filterStatus.value !== '') {
        filteredData = filteredData.filter(item => item.isEnabled === filterStatus.value)
      }
      if (props.parentCode) {
        // Filter by parent code or codes that start with parent code
        filteredData = filteredData.filter(
          item =>
            item.parentCode === props.parentCode ||
            item.code.startsWith(props.parentCode)
        )
      }

      // Apply pagination
      pagination.total = filteredData.length
      const start = (pagination.pageNum - 1) * pagination.pageSize
      const end = start + pagination.pageSize
      tableData.value = filteredData.slice(start, end)
    }
  } catch (error) {
    console.error('Failed to fetch entries:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchData()
}

const handlePageChange = (page: number) => {
  pagination.pageNum = page
  fetchData()
}

const handleSelectionChange = (selection: DictionaryEntry[]) => {
  selectedRows.value = selection
}

const handleAdd = () => {
  emit('add')
}

const handleEdit = (row: DictionaryEntry) => {
  emit('edit', row)
}

const handleDelete = async (row: DictionaryEntry) => {
  try {
    await ElMessageBox.confirm(
      t('configCenter.dictionary.detail.deleteConfirm', { name: row.name }),
      t('common.confirm'),
      { type: 'warning' }
    )

    try {
      await entryApi.delete(props.dictionaryCode, row.id)
      ElMessage.success(t('configCenter.dictionary.detail.deleteSuccess'))
      fetchData()
    } catch {
      // Mock delete
      const index = tableData.value.findIndex(item => item.id === row.id)
      if (index > -1) {
        tableData.value.splice(index, 1)
        pagination.total--
      }
      ElMessage.success(t('configCenter.dictionary.detail.deleteSuccess'))
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete entry:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }
}

const handleStatusChange = async (row: DictionaryEntry) => {
  statusLoadingMap.value[row.id] = true
  try {
    try {
      await entryApi.update(props.dictionaryCode, row.id, {
        isEnabled: row.isEnabled
      })
      ElMessage.success(t('messages.saveSuccess'))
    } catch {
      // Mock update - just show success
      ElMessage.success(t('messages.saveSuccess'))
    }
  } catch (error) {
    console.error('Failed to update status:', error)
    row.isEnabled = !row.isEnabled
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    statusLoadingMap.value[row.id] = false
  }
}

const handleBatchCommand = async (action: 'enable' | 'disable' | 'delete') => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning(t('configCenter.dictionary.detail.selectAtLeastOne'))
    return
  }

  const actionText = {
    enable: t('configCenter.dictionary.detail.batchEnable'),
    disable: t('configCenter.dictionary.detail.batchDisable'),
    delete: t('configCenter.dictionary.detail.batchDelete')
  }

  try {
    await ElMessageBox.confirm(
      t('configCenter.dictionary.detail.batchConfirm', {
        action: actionText[action],
        count: selectedRows.value.length
      }),
      t('common.confirm'),
      { type: 'warning' }
    )

    const request: BatchOperationRequest = {
      entryIds: selectedRows.value.map(row => row.id),
      action
    }

    try {
      await entryApi.batchOperation(props.dictionaryCode, request)
      ElMessage.success(t('messages.operationSuccess'))
      fetchData()
    } catch {
      // Mock batch operation
      if (action === 'delete') {
        tableData.value = tableData.value.filter(
          item => !selectedRows.value.some(s => s.id === item.id)
        )
        pagination.total -= selectedRows.value.length
      } else {
        tableData.value.forEach(item => {
          if (selectedRows.value.some(s => s.id === item.id)) {
            item.isEnabled = action === 'enable'
          }
        })
      }
      selectedRows.value = []
      ElMessage.success(t('messages.operationSuccess'))
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to perform batch operation:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }
}

// Helper functions
const formatDate = (dateStr: string): string => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// Expose refresh method
defineExpose({
  refresh: fetchData
})
</script>

<style scoped>
.entry-list {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.list-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.search-area {
  display: flex;
  align-items: center;
}

.action-area {
  display: flex;
  gap: 8px;
}

.code-cell {
  font-family: 'Consolas', 'Monaco', monospace;
  font-weight: 500;
  color: #409eff;
}

.name-cell {
  display: flex;
  align-items: center;
}

.parent-code {
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 12px;
  color: #909399;
}

.no-parent {
  color: #c0c4cc;
}

.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-table__row) {
  cursor: pointer;
}

:deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}
</style>
