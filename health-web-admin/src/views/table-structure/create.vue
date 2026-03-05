<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus, Delete, Check, Close } from '@element-plus/icons-vue'
import { metadataApi, type MetadataTable, type MetadataField, type FieldType } from '@/api/metadata'
import RelationList from '@/components/metadata/RelationList.vue'
import RelationEditForm from '@/components/metadata/RelationEditForm.vue'
import VersionHistory from '@/components/metadata/VersionHistory.vue'
import CodePreview from '@/components/metadata/CodePreview.vue'
import type { MetadataRelation } from '@/components/metadata/RelationList.vue'
import type { MetadataVersion } from '@/components/metadata/VersionHistory.vue'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

// Is edit mode
const isEdit = computed(() => !!route.params.id)
const tableId = computed(() => Number(route.params.id))

// Loading state
const loading = ref(false)
const saving = ref(false)

// Active tab
const activeTab = ref('basic')

// Table data
const tableData = ref<MetadataTable>({
  id: 0,
  tableName: '',
  tableCode: '',
  tableComment: '',
  moduleCode: '',
  dbTableName: '',
  status: 'draft',
  version: '1.0.0',
  isLogical: false,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  isDeleted: false
})

// Fields
const fields = ref<MetadataField[]>([])
const editingField = ref<MetadataField | null>(null)
const fieldDialogVisible = ref(false)

// Relations
const relations = ref<MetadataRelation[]>([])
const editingRelation = ref<MetadataRelation | null>(null)
const relationDialogVisible = ref(false)

// Available tables for relation selection
const availableTables = ref<Array<{ id: number; tableName: string }>>([])

// Versions
const versions = ref<MetadataVersion[]>([])

// Code preview ref
const codePreviewRef = ref<InstanceType<typeof CodePreview> | null>(null)

// Field type options
const fieldTypeOptions: Array<{ label: string; value: FieldType }> = [
  { label: t('tableStructure.typeString'), value: 'String' },
  { label: t('tableStructure.typeInteger'), value: 'Integer' },
  { label: t('tableStructure.typeLong'), value: 'Long' },
  { label: t('tableStructure.typeDecimal'), value: 'Decimal' },
  { label: t('tableStructure.typeDateTime'), value: 'DateTime' },
  { label: t('tableStructure.typeDate'), value: 'Date' },
  { label: t('tableStructure.typeTime'), value: 'Time' },
  { label: t('tableStructure.typeBoolean'), value: 'Boolean' },
  { label: t('tableStructure.typeText'), value: 'Text' },
  { label: t('tableStructure.typeJSON'), value: 'JSON' },
  { label: t('tableStructure.typeEnum'), value: 'Enum' },
  { label: t('tableStructure.typeReference'), value: 'Reference' }
]

// Module options
const moduleOptions = [
  { label: '患者管理', value: 'patient' },
  { label: '慢病管理', value: 'chronic' },
  { label: '随访管理', value: 'followup' },
  { label: '问卷管理', value: 'questionnaire' },
  { label: 'CDR数据', value: 'cdr' },
  { label: '元数据', value: 'metadata' }
]

// Input type options
const inputTypeOptions = [
  { label: '文本框', value: 'input' },
  { label: '文本域', value: 'textarea' },
  { label: '数字输入', value: 'number' },
  { label: '日期选择', value: 'date' },
  { label: '日期时间', value: 'datetime' },
  { label: '下拉选择', value: 'select' },
  { label: '开关', value: 'switch' },
  { label: '单选框', value: 'radio' },
  { label: '复选框', value: 'checkbox' }
]

// Load table data (edit mode)
const loadTableData = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const data = await metadataApi.getTable(tableId.value)
    tableData.value = data

    // Load fields
    const fieldList = await metadataApi.getFields(tableId.value)
    fields.value = fieldList
  } catch (error) {
    console.error('Failed to load table data:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// Add field
const handleAddField = () => {
  editingField.value = {
    id: 0,
    tableId: tableId.value,
    fieldName: '',
    fieldCode: '',
    fieldType: 'String',
    dbType: 'VARCHAR',
    dbLength: 255,
    isNullable: true,
    isPrimaryKey: false,
    isUnique: false,
    sortOrder: fields.value.length + 1,
    isSystem: false,
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString()
  }
  fieldDialogVisible.value = true
}

// Edit field
const handleEditField = (field: MetadataField) => {
  editingField.value = { ...field }
  fieldDialogVisible.value = true
}

// Delete field
const handleDeleteField = async (field: MetadataField) => {
  try {
    await ElMessageBox.confirm(
      t('tableStructure.deleteConfirm'),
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
    }
  }
}

// Save field
const handleSaveField = async () => {
  if (!editingField.value) return

  // Validation
  if (!editingField.value.fieldName) {
    ElMessage.warning(t('tableStructure.fieldNameRequired'))
    return
  }
  if (!editingField.value.fieldCode) {
    ElMessage.warning(t('tableStructure.fieldCodeRequired'))
    return
  }

  try {
    if (editingField.value.id) {
      // Update existing field
      const data = await metadataApi.updateField(editingField.value.id, editingField.value)
      const index = fields.value.findIndex(f => f.id === editingField.value!.id)
      if (index !== -1) {
        fields.value[index] = data
      }
    } else {
      // Create new field
      const data = await metadataApi.createField({
        ...editingField.value,
        tableId: tableData.value.id || 0
      })
      fields.value.push(data)
    }

    fieldDialogVisible.value = false
    ElMessage.success(t('messages.saveSuccess'))
  } catch (error) {
    console.error('Failed to save field:', error)
  }
}

// ==================== Relation Handlers ====================
// Load available tables for relation selection
const loadAvailableTables = async () => {
  try {
    const data = await metadataApi.getTables({ page: 1, size: 1000 })
    availableTables.value = data.data?.map(t => ({
      id: t.id || 0,
      tableName: t.tableName
    })) || []
  } catch (error) {
    console.error('Failed to load available tables:', error)
  }
}

// Add relation
const handleAddRelation = () => {
  editingRelation.value = {
    relationName: '',
    relationType: 'ManyToOne',
    relatedTableId: 0,
    relatedTableName: '',
    foreignKeyField: '',
    localKeyField: 'id',
    cascadeDelete: false
  }
  relationDialogVisible.value = true
}

// Edit relation
const handleEditRelation = (relation: MetadataRelation) => {
  editingRelation.value = { ...relation }
  relationDialogVisible.value = true
}

// Delete relation
const handleDeleteRelation = async (relation: MetadataRelation) => {
  try {
    await ElMessageBox.confirm(
      t('tableStructure.deleteRelationConfirm'),
      t('common.warning'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    if (relation.id) {
      await metadataApi.deleteRelation(relation.id)
    }

    relations.value = relations.value.filter(r => r.id !== relation.id)
    ElMessage.success(t('messages.deleteSuccess'))
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete relation:', error)
    }
  }
}

// Save relation
const handleSaveRelation = async () => {
  if (!editingRelation.value) return

  // Validation
  if (!editingRelation.value.relationName) {
    ElMessage.warning(t('tableStructure.relationNameRequired'))
    return
  }
  if (!editingRelation.value.relatedTableId) {
    ElMessage.warning(t('tableStructure.relatedTableRequired'))
    return
  }
  if (!editingRelation.value.foreignKeyField) {
    ElMessage.warning(t('tableStructure.foreignKeyRequired'))
    return
  }

  try {
    if (editingRelation.value.id) {
      // Update existing relation
      const data = await metadataApi.updateRelation(editingRelation.value.id, editingRelation.value)
      const index = relations.value.findIndex(r => r.id === editingRelation.value!.id)
      if (index !== -1) {
        relations.value[index] = data
      }
    } else {
      // Create new relation
      const data = await metadataApi.createRelation({
        ...editingRelation.value,
        tableId: tableData.value.id || 0
      })
      relations.value.push(data)
    }

    relationDialogVisible.value = false
    ElMessage.success(t('messages.saveSuccess'))
  } catch (error) {
    console.error('Failed to save relation:', error)
  }
}

// ==================== Version Handlers ====================
// Load versions
const loadVersions = async () => {
  if (!isEdit.value) return

  try {
    const data = await metadataApi.getTableVersions(tableId.value)
    versions.value = data
  } catch (error) {
    console.error('Failed to load versions:', error)
  }
}

// Handle version compare
const handleVersionCompare = (versionId: number) => {
  ElMessage.info(t('tableStructure.versionCompareComingSoon'))
}

// Handle version restore
const handleVersionRestore = async (versionId: number) => {
  try {
    await ElMessageBox.confirm(
      t('tableStructure.restoreVersionConfirm'),
      t('common.warning'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    await metadataApi.restoreVersion(tableId.value, versionId)
    ElMessage.success(t('messages.restoreSuccess'))
    loadTableData()
    loadVersions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to restore version:', error)
    }
  }
}

// Handle version view
const handleVersionView = (versionId: number) => {
  ElMessage.info(t('tableStructure.versionViewComingSoon'))
}

// ==================== Code Generation Handlers ====================
// Generate code for specific language
const handleGenerateCode = async (language: string) => {
  if (!tableData.value.id) {
    ElMessage.warning(t('tableStructure.saveTableFirst'))
    return
  }

  try {
    const code = await metadataApi.generateCode(tableData.value.id, {
      language,
      tableCode: tableData.value.tableCode
    })

    if (codePreviewRef.value) {
      codePreviewRef.value.updateCode(
        language as any,
        code.content,
        code.fileName
      )
    }

    ElMessage.success(t('messages.codeGenerated'))
  } catch (error) {
    console.error('Failed to generate code:', error)
  }
}

// Download code file
const handleDownloadCode = async (language: string) => {
  if (!tableData.value.id) {
    ElMessage.warning(t('tableStructure.saveTableFirst'))
    return
  }

  try {
    const blob = await metadataApi.downloadCode(tableData.value.id, language)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${tableData.value.tableCode}_${language}.${getFileExtension(language)}`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success(t('messages.downloadSuccess'))
  } catch (error) {
    console.error('Failed to download code:', error)
  }
}

// Download all code files
const handleDownloadAllCode = async () => {
  if (!tableData.value.id) {
    ElMessage.warning(t('tableStructure.saveTableFirst'))
    return
  }

  try {
    const blob = await metadataApi.downloadAllCode(tableData.value.id)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${tableData.value.tableCode}_code.zip`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success(t('messages.downloadSuccess'))
  } catch (error) {
    console.error('Failed to download all code:', error)
  }
}

const getFileExtension = (lang: string): string => {
  const extensions: Record<string, string> = {
    entity: 'java',
    repository: 'java',
    service: 'java',
    controller: 'java',
    api: 'ts',
    vue: 'vue'
  }
  return extensions[lang] || 'txt'
}

// Get DB type by field type
const getDbType = (fieldType: FieldType): string => {
  const map: Record<FieldType, string> = {
    String: 'VARCHAR',
    Integer: 'INT',
    Long: 'BIGINT',
    Decimal: 'DECIMAL',
    DateTime: 'TIMESTAMP',
    Date: 'DATE',
    Time: 'TIME',
    Boolean: 'BOOLEAN',
    Text: 'TEXT',
    JSON: 'JSONB',
    Enum: 'VARCHAR',
    Reference: 'BIGINT'
  }
  return map[fieldType] || 'VARCHAR'
}

// Handle field type change
const handleFieldTypeChange = () => {
  if (editingField.value) {
    editingField.value.dbType = getDbType(editingField.value.fieldType)

    // Set default length based on type
    const lengthMap: Record<FieldType, number | undefined> = {
      String: 255,
      Integer: undefined,
      Long: undefined,
      Decimal: undefined,
      DateTime: undefined,
      Date: undefined,
      Time: undefined,
      Boolean: undefined,
      Text: undefined,
      JSON: undefined,
      Enum: 50,
      Reference: undefined
    }
    editingField.value.dbLength = lengthMap[editingField.value.fieldType]
  }
}

// Save table
const handleSave = async () => {
  // Validation
  if (!tableData.value.tableName) {
    ElMessage.warning(t('tableStructure.tableNameRequired'))
    activeTab.value = 'basic'
    return
  }
  if (!tableData.value.tableCode) {
    ElMessage.warning(t('tableStructure.tableCodeRequired'))
    activeTab.value = 'basic'
    return
  }
  if (!tableData.value.dbTableName) {
    ElMessage.warning(t('tableStructure.dbTableNameRequired'))
    activeTab.value = 'basic'
    return
  }

  saving.value = true
  try {
    if (isEdit.value) {
      await metadataApi.updateTable(tableId.value, tableData.value)
    } else {
      const data = await metadataApi.createTable(tableData.value)
      tableData.value = data
      // After creating, switch to edit mode
      router.replace(`/settings/table-structure/edit/${data.id}`)
    }

    ElMessage.success(t('messages.saveSuccess'))
  } catch (error) {
    console.error('Failed to save table:', error)
  } finally {
    saving.value = false
  }
}

// Save and close
const handleSaveAndClose = async () => {
  await handleSave()
  router.back()
}

// Cancel
const handleCancel = () => {
  router.back()
}

onMounted(() => {
  loadAvailableTables()

  if (isEdit.value) {
    loadTableData()
    loadVersions()
  }
})
</script>

<template>
  <div class="table-designer-container">
    <!-- Header -->
    <div class="header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" @click="handleCancel">
          {{ t('common.back') }}
        </el-button>
        <h2 class="title">
          {{ isEdit ? t('tableStructure.editTable') : t('tableStructure.addTable') }}
        </h2>
      </div>
      <div class="header-right">
        <el-button @click="handleCancel">
          {{ t('common.cancel') }}
        </el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">
          {{ t('common.save') }}
        </el-button>
        <el-button type="success" :loading="saving" @click="handleSaveAndClose">
          {{ t('common.save') }} & {{ t('common.close') }}
        </el-button>
      </div>
    </div>

    <!-- Content -->
    <div class="content" v-loading="loading">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- Basic Info Tab -->
        <el-tab-pane :label="t('tableStructure.basicInfo')" name="basic">
          <el-form :model="tableData" label-width="140px" class="table-form">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item :label="t('tableStructure.tableName')" required>
                  <el-input
                    v-model="tableData.tableName"
                    :placeholder="t('tableStructure.tableNamePlaceholder')"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item :label="t('tableStructure.tableCode')" required>
                  <el-input
                    v-model="tableData.tableCode"
                    :placeholder="t('tableStructure.tableCodePlaceholder')"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item :label="t('tableStructure.dbTableName')" required>
                  <el-input
                    v-model="tableData.dbTableName"
                    :placeholder="t('tableStructure.dbTableNamePlaceholder')"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item :label="t('tableStructure.module')">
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
                <el-form-item :label="t('tableStructure.tableComment')">
                  <el-input
                    v-model="tableData.tableComment"
                    type="textarea"
                    :rows="2"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item :label="t('tableStructure.version')">
                  <el-input v-model="tableData.version" disabled />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item :label="t('tableStructure.isLogical')">
                  <el-switch v-model="tableData.isLogical" />
                  <span class="form-tip">{{ t('tableStructure.logicalTableTip') }}</span>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="24">
                <el-form-item :label="t('tableStructure.extendsConfig')">
                  <el-input
                    v-model="tableData.extendsConfig"
                    type="textarea"
                    :rows="3"
                    placeholder="JSON格式的扩展配置"
                  />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </el-tab-pane>

        <!-- Fields Tab -->
        <el-tab-pane :label="t('tableStructure.fieldDesign')" name="fields">
          <div class="fields-toolbar">
            <el-button type="primary" :icon="Plus" @click="handleAddField">
              {{ t('tableStructure.addField') }}
            </el-button>
          </div>

          <el-table :data="fields" border stripe style="width: 100%">
            <el-table-column type="index" :label="t('tableStructure.sortOrder')" width="60" align="center" />
            <el-table-column prop="fieldName" :label="t('tableStructure.fieldName')" min-width="140" />
            <el-table-column prop="fieldCode" :label="t('tableStructure.fieldCode')" min-width="140" />
            <el-table-column prop="fieldType" :label="t('tableStructure.fieldType')" width="110" />
            <el-table-column prop="dbType" :label="t('tableStructure.dbType')" width="110" />
            <el-table-column prop="dbLength" :label="t('tableStructure.dbLength')" width="80" align="center" />
            <el-table-column :label="t('tableStructure.isPrimaryKey')" width="90" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isPrimaryKey" type="danger" size="small">PK</el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('tableStructure.isNullable')" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.isNullable ? 'success' : 'info'" size="small">
                  {{ row.isNullable ? t('common.yes') : t('common.no') }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('tableStructure.isSystem')" width="90" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isSystem" type="warning" size="small">SYS</el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('common.operation')" width="160" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditField(row)">
                  {{ t('common.edit') }}
                </el-button>
                <el-button
                  link
                  type="danger"
                  :disabled="row.isSystem"
                  @click="handleDeleteField(row)"
                >
                  {{ t('common.delete') }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- Relations Tab -->
        <el-tab-pane :label="t('tableStructure.relationManagement')" name="relations">
          <RelationList
            :relations="relations"
            @add="handleAddRelation"
            @edit="handleEditRelation"
            @delete="handleDeleteRelation"
          />
        </el-tab-pane>

        <!-- Version History Tab -->
        <el-tab-pane :label="t('tableStructure.versionHistory')" name="versions">
          <VersionHistory
            :versions="versions"
            :current-version-id="tableData.id"
            @compare="handleVersionCompare"
            @restore="handleVersionRestore"
            @view="handleVersionView"
          />
        </el-tab-pane>

        <!-- Code Preview Tab -->
        <el-tab-pane :label="t('tableStructure.codePreview')" name="codegen">
          <CodePreview
            ref="codePreviewRef"
            :table-code="tableData.tableCode"
            @generate="handleGenerateCode"
            @download="handleDownloadCode"
            @download-all="handleDownloadAllCode"
          />
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- Field Edit Dialog -->
    <el-dialog
      v-model="fieldDialogVisible"
      :title="editingField?.id ? t('tableStructure.editField') : t('tableStructure.addField')"
      width="600px"
    >
      <el-form v-if="editingField" :model="editingField" label-width="120px">
        <el-form-item :label="t('tableStructure.fieldName')" required>
          <el-input v-model="editingField.fieldName" />
        </el-form-item>
        <el-form-item :label="t('tableStructure.fieldCode')" required>
          <el-input v-model="editingField.fieldCode" />
        </el-form-item>
        <el-form-item :label="t('tableStructure.fieldType')" required>
          <el-select v-model="editingField.fieldType" style="width: 100%" @change="handleFieldTypeChange">
            <el-option
              v-for="item in fieldTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('tableStructure.dbType')">
          <el-input v-model="editingField.dbType" disabled />
        </el-form-item>
        <el-form-item :label="t('tableStructure.dbLength')">
          <el-input-number v-model="editingField.dbLength" :min="1" :max="65535" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="t('tableStructure.decimalScale')" v-if="editingField.fieldType === 'Decimal'">
          <el-input-number v-model="editingField.decimalScale" :min="0" :max="10" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="t('tableStructure.defaultValue')">
          <el-input v-model="editingField.defaultValue" />
        </el-form-item>
        <el-form-item :label="t('tableStructure.inputType')">
          <el-select v-model="editingField.inputType" style="width: 100%">
            <el-option
              v-for="item in inputTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="editingField.isPrimaryKey">{{ t('tableStructure.isPrimaryKey') }}</el-checkbox>
          <el-checkbox v-model="editingField.isUnique">{{ t('tableStructure.isUnique') }}</el-checkbox>
          <el-checkbox v-model="editingField.isNullable">{{ t('tableStructure.isNullable') }}</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="fieldDialogVisible = false">
          {{ t('common.cancel') }}
        </el-button>
        <el-button type="primary" @click="handleSaveField">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>

    <!-- Relation Edit Dialog -->
    <RelationEditForm
      v-model="editingRelation"
      :available-tables="availableTables"
      @save="handleSaveRelation"
      @cancel="relationDialogVisible = false"
    />
  </div>
</template>

<style scoped lang="scss">
.table-designer-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
  background: #f5f7fa;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: white;
  border-bottom: 1px solid #ebeef5;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;

    .title {
      font-size: 18px;
      font-weight: 600;
      margin: 0;
    }
  }

  .header-right {
    display: flex;
    gap: 12px;
  }
}

.content {
  flex: 1;
  padding: 20px;
  overflow: auto;

  .table-form {
    max-width: 900px;
    padding: 20px;
  }

  .form-tip {
    margin-left: 12px;
    font-size: 12px;
    color: #909399;
  }

  .fields-toolbar {
    padding: 12px 0;
    border-bottom: 1px solid #ebeef5;
    margin-bottom: 16px;
  }

  .coming-soon {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }
}
</style>
