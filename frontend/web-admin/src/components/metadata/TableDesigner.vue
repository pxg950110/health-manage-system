<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import {
  Grid, Plus, Delete, Edit, Check, Close, Refresh, Document, Setting,
  Connection, Clock, Download
} from '@element-plus/icons-vue'
import { useTableForm, useFieldManagement, type TableFormMode } from '@/composables'
import { type MetadataTable } from '@/api/metadata'
import FieldList from './FieldList.vue'
import FieldEditForm from './FieldEditForm.vue'
import RelationList from './RelationList.vue'
import VersionHistory from './VersionHistory.vue'
import CodePreview from './CodePreview.vue'

// Props
const props = defineProps<{
  tableId?: string | number
  mode?: TableFormMode
}>()

// Emits
const emit = defineEmits<{
  (e: 'saved', data: MetadataTable): void
  (e: 'cancelled'): void
}>()

const router = useRouter()
const { t } = useI18n()

// Active tab
const activeTab = ref('basic')

// Use form composable
const {
  loading,
  saving,
  tableData,
  fields,
  tableFormRef,
  mode,
  tableId,
  tableRules,
  statusOptions,
  moduleOptions,
  hasChanges,
  loadTableData,
  saveTable,
  handleCancel,
  handlePublish,
  handleArchive,
  handleClone,
  handleSyncToDatabase
} = useTableForm({
  tableId: props.tableId,
  mode: props.mode || 'create',
  onSave: (data) => emit('saved', data),
  onCancel: () => emit('cancelled')
})

// Use field management composable
const fieldManagement = useFieldManagement(tableData.value.id || 0)

// Field operations
const handleAddField = () => {
  fieldManagement.handleAddField()
}

const handleEditField = (field: any) => {
  fieldManagement.handleEditField(field)
}

const handleDeleteField = (field: any) => {
  fieldManagement.handleDeleteField(field)
}

const handleFieldSaved = (field: any) => {
  // Update local fields list
  const index = fields.value.findIndex(f => f.id === field.id || f.fieldCode === field.fieldCode)
  if (index >= 0) {
    fields.value[index] = field
  } else {
    fields.value.push(field)
  }
  // Update table field count
  tableData.value.fieldCount = fields.value.length
  fieldManagement.closeFieldDialog()
}

const handleFieldCancel = () => {
  fieldManagement.closeFieldDialog()
}

const handleFieldsReordered = (reorderedFields: any[]) => {
  fieldManagement.handleFieldsReordered(reorderedFields)
  fields.value = reorderedFields
}

// Override local methods with composable methods
const handleSaveClick = async () => {
  const result = await saveTable()
  if (result) {
    // Update field management with new table ID if creating new table
    if (result.id && !tableId.value) {
      tableId.value = result.id
      // Reload fields for the new table
      await loadTableData()
    }
  }
}

// Sync fields between form and field management
watch(() => fields.value, (newFields) => {
  fieldManagement.fields = newFields
}, { deep: true })

watch(() => fieldManagement.fields, (newFields) => {
  fields.value = newFields
}, { deep: true })

// Initialize
onMounted(() => {
  loadTableData()
})

// Watch for tableId changes
watch(() => props.tableId, (newId) => {
  if (newId !== tableId.value) {
    tableId.value = newId
    loadTableData()
  }
})

// Watch for mode changes
watch(() => props.mode, (newMode) => {
  if (newMode && newMode !== mode.value) {
    mode.value = newMode
  }
})
</script>

<template>
  <div class="table-designer" v-loading="loading">
    <!-- Header -->
    <div class="designer-header">
      <div class="header-left">
        <el-icon :size="20"><Grid /></el-icon>
        <h3>{{ mode === 'create' ? $t('tableStructure.createTable') : (mode === 'edit' ? $t('tableStructure.editTable') : $t('tableStructure.viewTable')) }}</h3>
      </div>
      <div class="header-right">
        <template v-if="mode !== 'view'">
          <el-button v-if="tableData.status === 'draft'" @click="handlePublish" type="success" :icon="Check">
            {{ $t('tableStructure.publish') }}
          </el-button>
          <el-button v-if="tableData.status === 'published'" @click="handleArchive" type="warning" :icon="Download">
            {{ $t('tableStructure.archive') }}
          </el-button>
          <el-button @click="handleSyncToDatabase" :icon="Refresh">
            {{ $t('tableStructure.syncToDatabase') }}
          </el-button>
          <el-button @click="handleClone" :icon="Document">
            {{ $t('tableStructure.clone') }}
          </el-button>
          <el-button @click="handleCancel">
            {{ $t('common.cancel') }}
          </el-button>
          <el-button type="primary" @click="handleSaveClick" :loading="saving" :icon="Check">
            {{ $t('common.save') }}
          </el-button>
        </template>
        <template v-else>
          <el-button @click="router.back()">
            {{ $t('common.back') }}
          </el-button>
          <el-button type="primary" @click="router.push(`/settings/table-structure/edit/${tableId}`)">
            {{ $t('common.edit') }}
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
              {{ $t('tableStructure.basicInfo') }}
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
                  <el-form-item :label="$t('tableStructure.tableName')" prop="tableName">
                    <el-input v-model="tableData.tableName" :placeholder="$t('tableStructure.tableNamePlaceholder')" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="$t('tableStructure.tableCode')" prop="tableCode">
                    <el-input v-model="tableData.tableCode" :placeholder="$t('tableStructure.tableCodePlaceholder')" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item :label="$t('tableStructure.tableComment')" prop="tableComment">
                    <el-input v-model="tableData.tableComment" type="textarea" :rows="2" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="$t('tableStructure.module')" prop="moduleCode">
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
                  <el-form-item :label="$t('tableStructure.dbTableName')" prop="dbTableName">
                    <el-input v-model="tableData.dbTableName" :placeholder="$t('tableStructure.dbTableNamePlaceholder')" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="$t('tableStructure.version')" prop="version">
                    <el-input v-model="tableData.version" disabled />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item :label="$t('tableStructure.isLogical')">
                    <el-switch v-model="tableData.isLogical" />
                    <span class="form-tip">{{ $t('tableStructure.isLogicalTip') }}</span>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="$t('tableStructure.status')">
                    <el-tag v-if="tableData.status === 'draft'" type="info">{{ $t('tableStructure.statusDraft') }}</el-tag>
                    <el-tag v-else-if="tableData.status === 'published'" type="success">{{ $t('tableStructure.statusPublished') }}</el-tag>
                    <el-tag v-else type="warning">{{ $t('tableStructure.statusArchived') }}</el-tag>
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
              {{ $t('tableStructure.fields') }}
              <el-badge v-if="fields.length > 0" :value="fields.length" class="tab-badge" />
            </span>
          </template>
          <el-card class="tab-card fields-card">
            <template #header>
              <div class="card-header">
                <span>{{ $t('tableStructure.fieldList') }}</span>
                <el-button
                  v-if="mode !== 'view'"
                  type="primary"
                  size="small"
                  @click="handleAddField"
                  :icon="Plus"
                >
                  {{ $t('tableStructure.addField') }}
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
              {{ $t('tableStructure.relations') }}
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
              {{ $t('tableStructure.versionHistory') }}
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
              {{ $t('tableStructure.codePreview') }}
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
      v-model="fieldManagement.fieldDialogVisible"
      :title="fieldManagement.editingField?.id ? $t('tableStructure.editField') : $t('tableStructure.addField')"
      width="800px"
      :close-on-click-modal="false"
    >
      <FieldEditForm
        v-if="fieldManagement.editingField"
        :field="fieldManagement.editingField"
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
  background: var(--color-bg-page);
}

.designer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: var(--color-bg-elevated);
  border-bottom: 1px solid var(--color-border-light);

  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;

    h3 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: var(--color-text-primary);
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
    background: var(--color-bg-elevated);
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
    border-bottom: 1px solid var(--color-border-light);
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
  color: var(--color-text-secondary);
}
</style>
