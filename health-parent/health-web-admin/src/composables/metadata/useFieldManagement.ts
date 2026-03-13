import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  metadataApi,
  type MetadataField,
  type FieldType
} from '@/api/metadata'

export function useFieldManagement(tableId: number) {
  const { t } = useI18n()

  // State
  const fields = ref<MetadataField[]>([])
  const loading = ref(false)
  const editingField = ref<MetadataField | null>(null)
  const fieldDialogVisible = ref(false)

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

  // Helper methods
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

  const getDefaultLength = (fieldType: FieldType): number | undefined => {
    const map: Record<FieldType, number | undefined> = {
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
    return map[fieldType]
  }

  // CRUD operations
  const loadFields = async () => {
    if (!tableId) return

    loading.value = true
    try {
      const data = await metadataApi.getFields(tableId)
      fields.value = data
    } catch (error) {
      console.error('Failed to load fields:', error)
      ElMessage.error(t('messages.loadFailed'))
    } finally {
      loading.value = false
    }
  }

  const handleAddField = () => {
    editingField.value = {
      id: 0,
      tableId: tableId,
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
      isSystem: false,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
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

  const handleSaveField = async (): Promise<boolean> => {
    if (!editingField.value) return false

    // Validation
    if (!editingField.value.fieldName) {
      ElMessage.warning(t('tableStructure.fieldNameRequired'))
      return false
    }
    if (!editingField.value.fieldCode) {
      ElMessage.warning(t('tableStructure.fieldCodeRequired'))
      return false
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
          tableId: tableId
        })
        fields.value.push(data)
      }

      fieldDialogVisible.value = false
      ElMessage.success(t('messages.saveSuccess'))
      return true
    } catch (error) {
      console.error('Failed to save field:', error)
      ElMessage.error(t('messages.saveFailed'))
      return false
    }
  }

  const handleFieldTypeChange = () => {
    if (editingField.value) {
      editingField.value.dbType = getDbType(editingField.value.fieldType)
      editingField.value.dbLength = getDefaultLength(editingField.value.fieldType)
    }
  }

  const handleFieldsReordered = (reorderedFields: MetadataField[]) => {
    fields.value = reorderedFields
  }

  const closeFieldDialog = () => {
    fieldDialogVisible.value = false
    editingField.value = null
  }

  return {
    // State
    fields,
    loading,
    editingField,
    fieldDialogVisible,
    fieldTypeOptions,
    inputTypeOptions,
    // Methods
    loadFields,
    handleAddField,
    handleEditField,
    handleDeleteField,
    handleSaveField,
    handleFieldTypeChange,
    handleFieldsReordered,
    closeFieldDialog,
    getDbType,
    getDefaultLength
  }
}
