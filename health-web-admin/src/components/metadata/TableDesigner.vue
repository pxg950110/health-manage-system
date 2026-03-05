<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Grid, Plus, Delete, Edit, Check, Close, Refresh, Document, Setting,
  Connection, Clock, Download
} from '@element-plus/icons-vue'
import { metadataApi, type MetadataTable, type MetadataField } from '@/api/metadata'
import FieldList from './FieldList.vue'
import FieldEditForm from './FieldEditForm.vue'
import RelationList from './RelationList.vue'
import VersionHistory from './VersionHistory.vue'
import CodePreview from './CodePreview.vue'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

// Props
const props = defineProps<{
  tableId?: string | number
  mode?: 'create' | 'edit' | 'view'
}>()

// Emits
const emit = defineEmits<{
  (e: 'saved', data: MetadataTable): void
  (e: 'cancelled'): void
}>()

// Active tab
const activeTab = ref('basic')

// Loading state
const loading = ref(false)
const saving = ref(false)

// Table data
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

// Original data for comparison
const originalData = ref<MetadataTable | null>(null)

// Field list
const fields = ref<MetadataField[]>([])

// Editing field
const editingField = ref<MetadataField | null>(null)
const fieldDialogVisible = ref(false)

// Relations
const relations = ref([])

// Form ref
const tableFormRef = ref()

// Form rules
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

// Status options
const statusOptions = computed(() => [
  { label: t('tableStructure.statusDraft'), value: 'draft' },
  { label: t('tableStructure.statusPublished'), value: 'published' },
  { label: t('tableStructure.statusArchived'), value: 'archived' }
])

// Check if has changes
const hasChanges = computed(() => {
  if (!originalData.value) return false
  return JSON.stringify(tableData.value) !== JSON.stringify(originalData.value)
})

// Load table data
const loadTableData = async () => {
  if (!props.tableId || props.mode === 'create') return

  loading.value = true
  try {
    const data = await metadataApi.getTable(Number(props.tableId))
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

// Save table
const saveTable = async () => {
  try {
    await tableFormRef.value?.validate()
  } catch {
    return
  }

  saving.value = true
  try {
    const isEdit = props.mode === 'edit' || !!tableData.value.id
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
    emit('saved', result)
  } catch (error) {
    console.error('Failed to save table:', error)
    ElMessage.error(t('messages.saveFailed'))
  } finally {
    saving.value = false
  }
}

// Cancel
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
      emit('cancelled')
    }).catch(() => {})
  } else {
    emit('cancelled')
  }
}

// Field operations
const handleAddField = () => {
  editingField.value = {
    id: 0,
    tableId: tableData.value.id || 0,
    fieldName: '',
    fieldCode: '',
    fieldType: 'String',
    dbType: 'VARCHAR',
    dbLength: 255,
    isNullable: true,
    isPrimaryKey: false,
    isUnique: false,
    defaultValue: '',
    validationRule: '{}',
    displayConfig: '{}',
    inputType: 'input',
    dictType: '',
    sortOrder: fields.value.length + 1,
    isSystem: false
  }
  fieldDialogVisible.value = true
}

const handleEditField = (field: MetadataField) => {
  editingField.value = JSON.parse(JSON.stringify(field))
  fieldDialogVisible.value = true
}

const handleDeleteField = async (field: MetadataField) => {
  try {
    await ElMessageBox.confirm(
      t('tableStructure.deleteFieldConfirm', { name: field.fieldName }),
      t('common.warning'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    if (field.id) {
      await metadataApi.deleteField(field.id)
    }

    fields.value = fields.value.filter(f => f.id !== field.id)
    ElMessage.success(t('messages.deleteSuccess'))
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete field:', error)
      ElMessage.error(t('messages.deleteFailed'))
    }
  }
}

const handleFieldSaved = (field: MetadataField) => {
  const index = fields.value.findIndex(f => f.id === field.id || f.fieldCode === field.fieldCode)
  if (index >= 0) {
    fields.value[index] = field
  } else {
    fields.value.push(field)
  }
  fieldDialogVisible.value = false
}

const handleFieldCancel = () => {
  fieldDialogVisible.value = false
}

// Handle fields reordered
const handleFieldsReordered = (reorderedFields: MetadataField[]) => {
  fields.value = reorderedFields
}

// Publish table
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

// Archive table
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

// Clone table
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

// Sync to database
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

// Initialize
onMounted(() => {
  loadTableData()
})

// Watch for tableId changes
watch(() => props.tableId, () => {
  loadTableData()
})
</script>

<template>
  <div class="table-designer" v-loading="loading">
    <!-- Header -->
    <div class="designer-header">
      <div class="header-left">
        <el-icon :size="20"><Grid /></el-icon>
        <h3>{{ mode === 'create' ? t('tableStructure.createTable') : (mode === 'edit' ? t('tableStructure.editTable') : t('tableStructure.viewTable')) }}</h3>
      </div>
      <div class="header-right">
        <template v-if="mode !== 'view'">
          <el-button v-if="tableData.status === 'draft'" @click="handlePublish" type="success" :icon="Check">
            {{ t('tableStructure.publish') }}
          </el-button>
          <el-button v-if="tableData.status === 'published'" @click="handleArchive" type="warning" :icon="Download">
            {{ t('tableStructure.archive') }}
          </el-button>
          <el-button @click="handleSyncToDatabase" :icon="Refresh">
            {{ t('tableStructure.syncToDatabase') }}
          </el-button>
          <el-button @click="handleClone" :icon="Document">
            {{ t('tableStructure.clone') }}
          </el-button>
          <el-button @click="handleCancel">
            {{ t('common.cancel') }}
          </el-button>
          <el-button type="primary" @click="saveTable" :loading="saving" :icon="Check">
            {{ t('common.save') }}
          </el-button>
        </template>
        <template v-else>
          <el-button @click="router.back()">
            {{ t('common.back') }}
          </el-button>
          <el-button type="primary" @click="router.push(`/settings/table-structure/edit/${tableId}`)">
            {{ t('common.edit') }}
          </el-button>
        </template>
      </div>
    </div>

    <!-- Content -->
    <div class="designer-content">
      <el-tabs v-model="activeTab" class="designer-tabs">
        <!-- Basic Info -->
        <el-tab-pane name="basic">
          <template #label>
            <span class="tab-label">
              <el-icon><Setting /></el-icon>
              {{ t('tableStructure.basicInfo') }}
            </span>
          </template>
          <el-card class="tab-card">
            <el-form
              ref="tableFormRef"
              :model="tableData"
              :rules="tableRules"
              label-width="140px"
              :disabled="mode === 'view'"
            >
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item :label="t('tableStructure.tableName')" prop="tableName">
                    <el-input v-model="tableData.tableName" :placeholder="t('tableStructure.tableNamePlaceholder')" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="t('tableStructure.tableCode')" prop="tableCode">
                    <el-input v-model="tableData.tableCode" :placeholder="t('tableStructure.tableCodePlaceholder')" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item :label="t('tableStructure.tableComment')" prop="tableComment">
                    <el-input v-model="tableData.tableComment" type="textarea" :rows="2" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="t('tableStructure.module')" prop="moduleCode">
                    <el-select v-model="tableData.moduleCode" style="width: 100%">
                      <el-option
                        v-for="item in moduleOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item :label="t('tableStructure.dbTableName')" prop="dbTableName">
                    <el-input v-model="tableData.dbTableName" :placeholder="t('tableStructure.dbTableNamePlaceholder')" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="t('tableStructure.version')" prop="version">
                    <el-input v-model="tableData.version" disabled />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item :label="t('tableStructure.isLogical')">
                    <el-switch v-model="tableData.isLogical" />
                    <span class="form-tip">{{ t('tableStructure.isLogicalTip') }}</span>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="t('tableStructure.status')">
                    <el-tag v-if="tableData.status === 'draft'" type="info">{{ t('tableStructure.statusDraft') }}</el-tag>
                    <el-tag v-else-if="tableData.status === 'published'" type="success">{{ t('tableStructure.statusPublished') }}</el-tag>
                    <el-tag v-else type="warning">{{ t('tableStructure.statusArchived') }}</el-tag>
                  </el-form-item>
                </el-col>
              </el-row>
            </el-form>
          </el-card>
        </el-tab-pane>

        <!-- Fields -->
        <el-tab-pane name="fields">
          <template #label>
            <span class="tab-label">
              <el-icon><Document /></el-icon>
              {{ t('tableStructure.fields') }}
              <el-badge v-if="fields.length > 0" :value="fields.length" class="tab-badge" />
            </span>
          </template>
          <el-card class="tab-card fields-card">
            <template #header>
              <div class="card-header">
                <span>{{ t('tableStructure.fieldList') }}</span>
                <el-button
                  v-if="mode !== 'view'"
                  type="primary"
                  size="small"
                  @click="handleAddField"
                  :icon="Plus"
                >
                  {{ t('tableStructure.addField') }}
                </el-button>
              </div>
            </template>
            <FieldList
              :fields="fields"
              :readonly="mode === 'view'"
              @edit="handleEditField"
              @delete="handleDeleteField"
              @reordered="handleFieldsReordered"
            />
          </el-card>
        </el-tab-pane>

        <!-- Relations -->
        <el-tab-pane name="relations">
          <template #label>
            <span class="tab-label">
              <el-icon><Connection /></el-icon>
              {{ t('tableStructure.relations') }}
            </span>
          </template>
          <el-card class="tab-card">
            <RelationList :table-id="tableData.id" :readonly="mode === 'view'" />
          </el-card>
        </el-tab-pane>

        <!-- Version History -->
        <el-tab-pane name="versions">
          <template #label>
            <span class="tab-label">
              <el-icon><Clock /></el-icon>
              {{ t('tableStructure.versionHistory') }}
            </span>
          </template>
          <el-card class="tab-card">
            <VersionHistory :table-id="tableData.id" />
          </el-card>
        </el-tab-pane>

        <!-- Code Preview -->
        <el-tab-pane name="code">
          <template #label>
            <span class="tab-label">
              <el-icon><Download /></el-icon>
              {{ t('tableStructure.codePreview') }}
            </span>
          </template>
          <el-card class="tab-card">
            <CodePreview :table="tableData" :fields="fields" />
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- Field Edit Dialog -->
    <el-dialog
      v-model="fieldDialogVisible"
      :title="editingField?.id ? t('tableStructure.editField') : t('tableStructure.addField')"
      width="800px"
      :close-on-click-modal="false"
    >
      <FieldEditForm
        v-if="editingField"
        :field="editingField"
        :table-id="tableData.id"
        @save="handleFieldSaved"
        @cancel="handleFieldCancel"
      />
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.table-designer {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #f5f7fa;
}

.designer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: white;
  border-bottom: 1px solid #ebeef5;

  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;

    h3 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
  }

  .header-right {
    display: flex;
    gap: 12px;
  }
}

.designer-content {
  flex: 1;
  padding: 20px;
  overflow: auto;
}

.designer-tabs {
  :deep(.el-tabs__header) {
    background: white;
    border-radius: 8px 8px 0 0;
    padding: 0 20px;
  }

  :deep(.el-tabs__content) {
    overflow: visible;
  }
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

.tab-badge {
  margin-left: 4px;
}

.tab-card {
  border-radius: 0 0 8px 8px;
  border-top: none;

  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid #ebeef5;
  }

  :deep(.el-card__body) {
    padding: 20px;
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.fields-card {
  min-height: 400px;
}

.form-tip {
  margin-left: 12px;
  font-size: 12px;
  color: #909399;
}
</style>
