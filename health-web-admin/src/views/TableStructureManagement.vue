<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Grid, Plus, Upload, Download, Refresh, Search, Filter,
  Document, CircleCheck, Warning, FolderOpened
} from '@element-plus/icons-vue'
import { metadataApi, type MetadataTable, type TableQuery, type TableStatistics } from '@/api/metadata'
import TableImportDialog from '@/components/metadata/TableImportDialog.vue'

const router = useRouter()
const { t } = useI18n()

// Loading state
const loading = ref(false)
const statisticsLoading = ref(false)

// Statistics
const statistics = ref<TableStatistics>({
  total: 0,
  draft: 0,
  published: 0,
  archived: 0,
  byModule: {}
})

// Table list
const tableList = ref<MetadataTable[]>([])
const total = ref(0)

// Query params
const queryParams = ref<TableQuery>({
  keyword: '',
  moduleCode: '',
  status: undefined,
  page: 1,
  size: 20
})

// Module tree
const moduleTree = ref([
  { id: '', label: t('common.all'), children: [] }
])

// Status options
const statusOptions = computed(() => [
  { label: t('common.all'), value: undefined },
  { label: t('tableStructure.statusDraft'), value: 'draft' },
  { label: t('tableStructure.statusPublished'), value: 'published' },
  { label: t('tableStructure.statusArchived'), value: 'archived' }
])

// Status tag type
const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    draft: 'info',
    published: 'success',
    archived: 'warning'
  }
  return map[status] || 'info'
}

// Load statistics
const loadStatistics = async () => {
  statisticsLoading.value = true
  try {
    const data = await metadataApi.getStatistics()
    statistics.value = data
  } catch (error) {
    console.error('Failed to load statistics:', error)
    // Calculate statistics from table list
    statistics.value = {
      total: tableList.value.length,
      draft: tableList.value.filter(table => table.status === 'draft').length,
      published: tableList.value.filter(table => table.status === 'published').length,
      archived: tableList.value.filter(table => table.status === 'archived').length,
      byModule: {}
    }
  } finally {
    statisticsLoading.value = false
  }
}

// Load table list
const loadTableList = async () => {
  loading.value = true
  try {
    const data = await metadataApi.getTables(queryParams.value)
    // Handle both array response and paginated response
    if (Array.isArray(data)) {
      tableList.value = data
      total.value = data.length
    } else {
      tableList.value = data.records || data.list || []
      total.value = data.total || 0
    }
  } catch (error) {
    console.error('Failed to load table list:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// Search
const handleSearch = () => {
  queryParams.value.page = 1
  loadTableList()
}

// Reset search
const handleReset = () => {
  queryParams.value = {
    keyword: '',
    moduleCode: '',
    status: undefined,
    page: 1,
    size: 20
  }
  loadTableList()
}

// Create table
const handleCreate = () => {
  router.push('/settings/table-structure/create')
}

// Edit table
const handleEdit = (row: MetadataTable) => {
  router.push(`/settings/table-structure/edit/${row.id}`)
}

// View table detail
const handleView = (row: MetadataTable) => {
  router.push(`/settings/table-structure/detail/${row.id}`)
}

// Delete table
const handleDelete = async (row: MetadataTable) => {
  try {
    await ElMessageBox.confirm(
      t('tableStructure.deleteTableConfirm'),
      t('common.warning'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )
    await metadataApi.deleteTable(row.id)
    ElMessage.success(t('messages.deleteSuccess'))
    loadTableList()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete table:', error)
    }
  }
}

// Publish table
const handlePublish = async (row: MetadataTable) => {
  try {
    await ElMessageBox.confirm(
      t('tableStructure.publishConfirm'),
      t('common.confirm'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )
    await metadataApi.publishTable(row.id)
    ElMessage.success(t('tableStructure.publishSuccess'))
    loadTableList()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to publish table:', error)
    }
  }
}

// Archive table
const handleArchive = async (row: MetadataTable) => {
  try {
    await ElMessageBox.confirm(
      t('tableStructure.archiveConfirm'),
      t('common.confirm'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )
    await metadataApi.archiveTable(row.id)
    ElMessage.success(t('tableStructure.archiveSuccess'))
    loadTableList()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to archive table:', error)
    }
  }
}

// Clone table
const handleClone = async (row: MetadataTable) => {
  try {
    const data = await metadataApi.cloneTable(row.id)
    ElMessage.success(t('tableStructure.cloneSuccess'))
    loadTableList()
    loadStatistics()
  } catch (error) {
    console.error('Failed to clone table:', error)
  }
}

// Page change
const handlePageChange = (page: number) => {
  queryParams.value.page = page
  loadTableList()
}

// Size change
const handleSizeChange = (size: number) => {
  queryParams.value.size = size
  queryParams.value.page = 1
  loadTableList()
}

// Module filter
const handleModuleFilter = (moduleCode: string) => {
  queryParams.value.moduleCode = moduleCode
  queryParams.value.page = 1
  loadTableList()
}

// Refresh
const handleRefresh = () => {
  loadTableList()
  loadStatistics()
}

// Import dialog
const importDialogVisible = ref(false)

const handleOpenImport = () => {
  importDialogVisible.value = true
}

const handleImportSuccess = () => {
  loadTableList()
  loadStatistics()
}

onMounted(() => {
  loadStatistics()
  loadTableList()
})
</script>

<template>
  <div class="table-structure-container">
    <!-- Page Header -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon :size="24"><Grid /></el-icon>
        {{ t('tableStructure.title') }}
      </h2>
      <p class="page-subtitle">{{ t('tableStructure.subtitle') }}</p>
    </div>

    <!-- Statistics Cards -->
    <div class="statistics-cards" v-loading="statisticsLoading">
      <div class="stat-card stat-total">
        <div class="stat-icon">
          <el-icon :size="32"><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ statistics.total }}</div>
          <div class="stat-label">{{ t('tableStructure.totalTables') }}</div>
        </div>
      </div>
      <div class="stat-card stat-published">
        <div class="stat-icon">
          <el-icon :size="32"><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ statistics.published }}</div>
          <div class="stat-label">{{ t('tableStructure.publishedTables') }}</div>
        </div>
      </div>
      <div class="stat-card stat-draft">
        <div class="stat-icon">
          <el-icon :size="32"><Warning /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ statistics.draft }}</div>
          <div class="stat-label">{{ t('tableStructure.draftTables') }}</div>
        </div>
      </div>
      <div class="stat-card stat-archived">
        <div class="stat-icon">
          <el-icon :size="32"><FolderOpened /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ statistics.archived }}</div>
          <div class="stat-label">{{ t('tableStructure.archivedTables') }}</div>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="main-content">
      <!-- Left Sidebar - Module Tree -->
      <div class="sidebar">
        <div class="sidebar-header">
          <span>{{ t('tableStructure.module') }}</span>
        </div>
        <div class="sidebar-content">
          <el-tree
            :data="moduleTree"
            :props="{ children: 'children', label: 'label' }"
            node-key="id"
            highlight-current
            @node-click="(data) => handleModuleFilter(data.id)"
          />
        </div>
      </div>

      <!-- Right Content - Table List -->
      <div class="content-area">
        <!-- Toolbar -->
        <div class="toolbar">
          <div class="toolbar-left">
            <el-input
              v-model="queryParams.keyword"
              :placeholder="t('tableStructure.searchPlaceholder')"
              clearable
              style="width: 240px"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select
              v-model="queryParams.status"
              :placeholder="t('tableStructure.status')"
              clearable
              style="width: 140px"
              @change="handleSearch"
            >
              <el-option
                v-for="item in statusOptions"
                :key="item.value || 'all'"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              {{ t('common.search') }}
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              {{ t('common.reset') }}
            </el-button>
          </div>
          <div class="toolbar-right">
            <el-button @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
            </el-button>
            <el-button @click="handleOpenImport">
              <el-icon><Upload /></el-icon>
              {{ t('tableStructure.importDatabaseTable') }}
            </el-button>
            <el-button type="primary" @click="handleCreate">
              <el-icon><Plus /></el-icon>
              {{ t('tableStructure.createTable') }}
            </el-button>
          </div>
        </div>

        <!-- Table -->
        <div class="table-wrapper">
          <el-table
            v-loading="loading"
            :data="tableList"
            stripe
            border
            style="width: 100%"
          >
            <el-table-column prop="tableName" :label="t('tableStructure.tableName')" min-width="150" />
            <el-table-column prop="tableCode" :label="t('tableStructure.tableCode')" min-width="140" />
            <el-table-column prop="dbTableName" :label="t('tableStructure.dbTableName')" min-width="160" />
            <el-table-column prop="moduleCode" :label="t('tableStructure.module')" width="120" />
            <el-table-column :label="t('tableStructure.status')" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ t(`tableStructure.status${row.status.charAt(0).toUpperCase() + row.status.slice(1)}`) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="version" :label="t('tableStructure.version')" width="100" />
            <el-table-column prop="fieldCount" :label="t('tableStructure.sortOrder')" width="80" align="center">
              <template #default="{ row }">
                {{ row.fieldCount || 0 }}
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" :label="t('common.createTime')" width="160" />
            <el-table-column :label="t('common.operation')" width="280" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleView(row)">
                  {{ t('common.view') }}
                </el-button>
                <el-button link type="primary" @click="handleEdit(row)">
                  {{ t('common.edit') }}
                </el-button>
                <el-button
                  v-if="row.status === 'draft'"
                  link
                  type="success"
                  @click="handlePublish(row)"
                >
                  {{ t('tableStructure.publish') }}
                </el-button>
                <el-button
                  v-if="row.status === 'published'"
                  link
                  type="warning"
                  @click="handleArchive(row)"
                >
                  {{ t('tableStructure.archive') }}
                </el-button>
                <el-button link @click="handleClone(row)">
                  {{ t('tableStructure.clone') }}
                </el-button>
                <el-button link type="danger" @click="handleDelete(row)">
                  {{ t('common.delete') }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- Pagination -->
          <div class="pagination-wrapper">
            <el-pagination
              :current-page="queryParams.page"
              :page-size="queryParams.size"
              :total="total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="handlePageChange"
              @size-change="handleSizeChange"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- Import Dialog -->
    <TableImportDialog
      v-model="importDialogVisible"
      @imported="handleImportSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.table-structure-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 20px;

  .page-title {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 8px 0;
  }

  .page-subtitle {
    font-size: 14px;
    color: #909399;
    margin: 0;
  }
}

.statistics-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;

  .stat-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    background: white;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
    transition: all 0.3s;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }

    .stat-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 56px;
      height: 56px;
      border-radius: 12px;
    }

    .stat-content {
      flex: 1;

      .stat-value {
        font-size: 28px;
        font-weight: 600;
        line-height: 1.2;
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 4px;
      }
    }

    &.stat-total {
      .stat-icon {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
      }
      .stat-value {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
      }
    }

    &.stat-published {
      .stat-icon {
        background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
        color: #67c23a;
      }
      .stat-value {
        color: #67c23a;
      }
    }

    &.stat-draft {
      .stat-icon {
        background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
        color: #e6a23c;
      }
      .stat-value {
        color: #e6a23c;
      }
    }

    &.stat-archived {
      .stat-icon {
        background: linear-gradient(135deg, #e0c3fc 0%, #8ec5fc 100%);
        color: #909399;
      }
      .stat-value {
        color: #909399;
      }
    }
  }
}

.main-content {
  display: flex;
  gap: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.sidebar {
  width: 240px;
  border-right: 1px solid #ebeef5;
  flex-shrink: 0;

  .sidebar-header {
    padding: 16px;
    font-weight: 600;
    border-bottom: 1px solid #ebeef5;
  }

  .sidebar-content {
    padding: 12px;
    max-height: 600px;
    overflow-y: auto;
  }
}

.content-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  gap: 12px;

  .toolbar-left,
  .toolbar-right {
    display: flex;
    gap: 12px;
    align-items: center;
  }
}

.table-wrapper {
  flex: 1;
  padding: 16px;
  overflow: auto;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
