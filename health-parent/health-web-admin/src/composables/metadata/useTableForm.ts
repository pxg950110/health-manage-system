import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  metadataApi,
  type MetadataTable,
  type MetadataField
} from '@/api/metadata'

export type TableFormMode = 'create' | 'edit' | 'view'

export interface UseTableFormOptions {
  tableId?: string | number
  mode?: TableFormMode
  onSave?: (data: MetadataTable) => void
  onCancel?: () => void
}

export function useTableForm(options: UseTableFormOptions = {}) {
  const router = useRouter()
  const { t } = useI18n()

  // Props
  const tableId = ref(options.tableId)
  const mode = ref<TableFormMode>(options.mode || 'create')

  // State
  const loading = ref(false)
  const saving = ref(false)
  const tableData = ref<MetadataTable>({
    id: 0,
    tableName: '',
    tableCode: '',
    tableComment: '',
    moduleCode: 'cdr',
    dbTableName: '',
    status: 'draft',
    version: '1.0.0',
    isLogical: true,
    parentTableId: null,
    extendsConfig: '{}',
    displayConfig: '{}',
    permissionConfig: '{}',
    fieldCount: 0,
    fields: []
  })
  const originalData = ref<MetadataTable | null>(null)
  const fields = ref<MetadataField[]>([])

  // Form ref
  const tableFormRef = ref()

  // Module options
  const moduleOptions = [
    { label: 'CDR (临床数据仓库)', value: 'cdr' },
    { label: 'EMR (电子病历)', value: 'emr' },
    { label: 'LIS (检验系统)', value: 'lis' },
    { label: 'PACS (影像系统)', value: 'pacs' },
    { label: 'Patient (患者管理)', value: 'patient' },
    { label: 'Dashboard (仪表盘)', value: 'dashboard' },
    { label: 'Chronic (慢病管理)', value: 'chronic' },
    { label: 'FollowUp (随访管理)', value: 'followup' },
    { label: 'System (系统管理)', value: 'system' }
  ]

  // Computed
  const tableRules = computed(() => ({
    tableName: [
      { required: true, message: t('tableStructure.tableNameRequired'), trigger: 'blur' }
    ],
    tableCode: [
      { required: true, message: t('tableStructure.tableCodeRequired'), trigger: 'blur' },
      { pattern: /^[a-z][a-z0-9]*$/, message: t('tableStructure.tableCodePattern'), trigger: 'blur' }
    ],
    moduleCode: [
      { required: true, message: t('tableStructure.moduleRequired'), trigger: 'change' }
    ]
  }))

  const statusOptions = computed(() => [
    { label: t('tableStructure.statusDraft'), value: 'draft' },
    { label: t('tableStructure.statusPublished'), value: 'published' },
    { label: t('tableStructure.statusArchived'), value: 'archived' }
  ])

  const hasChanges = computed(() => {
    if (!originalData.value) return false
    return JSON.stringify(tableData.value) !== JSON.stringify(originalData.value)
  })

  // Methods
  const loadTableData = async () => {
    if (!tableId.value || mode.value === 'create') return

    loading.value = true
    try {
      const data = await metadataApi.getTable(Number(tableId.value))
      tableData.value = data
      originalData.value = JSON.parse(JSON.stringify(data))

      // Load fields
      if (data.id) {
        const fieldData = await metadataApi.getFields(data.id)
        fields.value = fieldData
        tableData.value.fields = fieldData
      }
    } catch (error) {
      console.error('Failed to load table data:', error)
      ElMessage.error(t('messages.loadFailed'))
    } finally {
      loading.value = false
    }
  }

  const saveTable = async () => {
    try {
      await tableFormRef.value?.validate()
    } catch {
      return false
    }

    saving.value = true
    try {
      const isEdit = mode.value === 'edit' || !!tableData.value.id
      const data = {
        ...tableData.value,
        fields: fields.value
      }

      let result: MetadataTable
      if (isEdit) {
        result = await metadataApi.updateTable(tableData.value.id, data)
        ElMessage.success(t('messages.updateSuccess'))
      } else {
        result = await metadataApi.createTable(data)
        ElMessage.success(t('messages.createSuccess'))
      }

      originalData.value = JSON.parse(JSON.stringify(result))

      if (options.onSave) {
        options.onSave(result)
      }

      return result
    } catch (error) {
      console.error('Failed to save table:', error)
      ElMessage.error(t('messages.saveFailed'))
      return null
    } finally {
      saving.value = false
    }
  }

  const handleCancel = () => {
    if (hasChanges.value) {
      ElMessageBox.confirm(
        t('messages.unsavedChangesWarning'),
        t('common.warning'),
        {
          confirmButtonText: t('common.confirm'),
          cancelButtonText: t('common.cancel'),
          type: 'warning'
        }
      ).then(() => {
        if (options.onCancel) {
          options.onCancel()
        } else {
          router.back()
        }
      }).catch(() => {})
    } else {
      if (options.onCancel) {
        options.onCancel()
      } else {
        router.back()
      }
    }
  }

  const handlePublish = async () => {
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

      await metadataApi.publishTable(tableData.value.id)
      tableData.value.status = 'published'
      ElMessage.success(t('tableStructure.publishSuccess'))
      loadTableData()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('Failed to publish table:', error)
      }
    }
  }

  const handleArchive = async () => {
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

      await metadataApi.archiveTable(tableData.value.id)
      tableData.value.status = 'archived'
      ElMessage.success(t('tableStructure.archiveSuccess'))
      loadTableData()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('Failed to archive table:', error)
      }
    }
  }

  const handleClone = async () => {
    try {
      const data = await metadataApi.cloneTable(tableData.value.id)
      ElMessage.success(t('tableStructure.cloneSuccess'))
      router.push(`/settings/table-structure/edit/${data.id}`)
    } catch (error) {
      console.error('Failed to clone table:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }

  const handleSyncToDatabase = async () => {
    try {
      await ElMessageBox.confirm(
        t('tableStructure.syncToDatabaseConfirm'),
        t('common.warning'),
        {
          confirmButtonText: t('common.confirm'),
          cancelButtonText: t('common.cancel'),
          type: 'warning'
        }
      )

      await metadataApi.syncToDatabase(tableData.value.id)
      ElMessage.success(t('tableStructure.syncSuccess'))
    } catch (error) {
      if (error !== 'cancel') {
        console.error('Failed to sync to database:', error)
        ElMessage.error(t('messages.operationFailed'))
      }
    }
  }

  // Watch for tableId changes
  watch(() => tableId.value, () => {
    loadTableData()
  })

  return {
    // State
    loading,
    saving,
    tableData,
    originalData,
    fields,
    tableFormRef,
    mode,
    tableId,
    // Computed
    tableRules,
    statusOptions,
    moduleOptions,
    hasChanges,
    // Methods
    loadTableData,
    saveTable,
    handleCancel,
    handlePublish,
    handleArchive,
    handleClone,
    handleSyncToDatabase
  }
}
