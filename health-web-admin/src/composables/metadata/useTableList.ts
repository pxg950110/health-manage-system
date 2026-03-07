import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  metadataApi,
  type MetadataTable,
  type TableQuery,
  type TableStatistics
} from '@/api/metadata'

export function useTableList() {
  const router = useRouter()
  const { t } = useI18n()

  // State
  const loading = ref(false)
  const statisticsLoading = ref(false)
  const tableList = ref<MetadataTable[]>([])
  const total = ref(0)
  const statistics = ref<TableStatistics>({
    total: 0,
    draft: 0,
    published: 0,
    archived: 0,
    byModule: {}
  })
  const queryParams = ref<TableQuery>({
    keyword: '',
    moduleCode: '',
    status: undefined,
    page: 1,
    size: 20
  })
  const importDialogVisible = ref(false)

  // Module tree
  const moduleTree = ref([
    { id: '', label: t('common.all'), children: [] }
  ])

  // Computed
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

  // Methods
  const loadStatistics = async () => {
    statisticsLoading.value = true
    try {
      const data = await metadataApi.getStatistics()
      statistics.value = data
    } catch (error) {
      console.error('Failed to load statistics:', error)
      // Fallback: calculate from table list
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

  const handleSearch = () => {
    queryParams.value.page = 1
    loadTableList()
  }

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

  const handleCreate = () => {
    router.push('/settings/table-structure/create')
  }

  const handleEdit = (row: MetadataTable) => {
    router.push(`/settings/table-structure/edit/${row.id}`)
  }

  const handleView = (row: MetadataTable) => {
    router.push(`/settings/table-structure/detail/${row.id}`)
  }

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

  const handlePageChange = (page: number) => {
    queryParams.value.page = page
    loadTableList()
  }

  const handleSizeChange = (size: number) => {
    queryParams.value.size = size
    queryParams.value.page = 1
    loadTableList()
  }

  const handleModuleFilter = (moduleCode: string) => {
    queryParams.value.moduleCode = moduleCode
    queryParams.value.page = 1
    loadTableList()
  }

  const handleRefresh = () => {
    loadTableList()
    loadStatistics()
  }

  const handleOpenImport = () => {
    importDialogVisible.value = true
  }

  const handleImportSuccess = () => {
    loadTableList()
    loadStatistics()
  }

  // Initialize
  const init = () => {
    loadStatistics()
    loadTableList()
  }

  return {
    // State
    loading,
    statisticsLoading,
    tableList,
    total,
    statistics,
    queryParams,
    moduleTree,
    importDialogVisible,
    statusOptions,
    // Methods
    getStatusType,
    loadStatistics,
    loadTableList,
    handleSearch,
    handleReset,
    handleCreate,
    handleEdit,
    handleView,
    handleDelete,
    handlePublish,
    handleArchive,
    handleClone,
    handlePageChange,
    handleSizeChange,
    handleModuleFilter,
    handleRefresh,
    handleOpenImport,
    handleImportSuccess,
    init
  }
}
