<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { type MetadataField, type FieldType } from '@/api/metadata'

const props = defineProps<{
  modelValue?: MetadataField | null
  field?: MetadataField | null
  tableId?: number
}>()

const emit = defineEmits<{
  'update:modelValue': [value: MetadataField | null]
  save: [field: MetadataField]
  cancel: []
}>()

const { t } = useI18n()

const localField = ref<MetadataField | null>(null)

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
  { label: 'Input', value: 'input' },
  { label: 'Textarea', value: 'textarea' },
  { label: 'Number', value: 'number' },
  { label: 'Date', value: 'date' },
  { label: 'DateTime', value: 'datetime' },
  { label: 'Select', value: 'select' },
  { label: 'Switch', value: 'switch' },
  { label: 'Radio', value: 'radio' },
  { label: 'Checkbox', value: 'checkbox' }
]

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

// Get default length by field type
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

// Handle field type change
const handleFieldTypeChange = () => {
  if (localField.value) {
    localField.value.dbType = getDbType(localField.value.fieldType)
    localField.value.dbLength = getDefaultLength(localField.value.fieldType)
  }
}

// Watch for external changes
watch(() => props.modelValue || props.field, (newValue) => {
  localField.value = newValue ? { ...newValue } : null
}, { immediate: true })

// Handle save
const handleSave = () => {
  if (!localField.value) return

  // Validation
  if (!localField.value.fieldName) {
    emit('update:modelValue', localField.value)
    return
  }
  if (!localField.value.fieldCode) {
    emit('update:modelValue', localField.value)
    return
  }

  emit('save', localField.value)
}

// Handle cancel
const handleCancel = () => {
  emit('cancel')
}

// Sync changes back to parent
watch(localField, (newValue) => {
  emit('update:modelValue', newValue)
}, { deep: true })

const dialogTitle = computed(() => {
  return localField.value?.id
    ? t('tableStructure.editField')
    : t('tableStructure.addField')
})
</script>

<template>
  <el-dialog
    :model-value="!!localField"
    :title="dialogTitle"
    width="600px"
    @close="handleCancel"
  >
    <el-form v-if="localField" :model="localField" label-width="140px">
      <el-form-item :label="t('tableStructure.fieldName')" required>
        <el-input v-model="localField.fieldName" />
      </el-form-item>

      <el-form-item :label="t('tableStructure.fieldCode')" required>
        <el-input v-model="localField.fieldCode" />
      </el-form-item>

      <el-form-item :label="t('tableStructure.fieldType')" required>
        <el-select
          v-model="localField.fieldType"
          style="width: 100%"
          @change="handleFieldTypeChange"
        >
          <el-option
            v-for="item in fieldTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item :label="t('tableStructure.dbType')">
        <el-input v-model="localField.dbType" disabled />
      </el-form-item>

      <el-form-item :label="t('tableStructure.dbLength')" v-if="localField.dbType === 'VARCHAR'">
        <el-input-number
          v-model="localField.dbLength"
          :min="1"
          :max="65535"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item :label="t('tableStructure.decimalScale')" v-if="localField.fieldType === 'Decimal'">
        <el-input-number
          v-model="localField.decimalScale"
          :min="0"
          :max="10"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item :label="t('tableStructure.defaultValue')">
        <el-input v-model="localField.defaultValue" />
      </el-form-item>

      <el-form-item :label="t('tableStructure.inputType')">
        <el-select v-model="localField.inputType" style="width: 100%" clearable>
          <el-option
            v-for="item in inputTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item :label="t('tableStructure.dictType')">
        <el-input v-model="localField.dictType" />
      </el-form-item>

      <el-form-item>
        <el-checkbox v-model="localField.isPrimaryKey">
          {{ t('tableStructure.isPrimaryKey') }}
        </el-checkbox>
        <el-checkbox v-model="localField.isUnique" :disabled="localField.isPrimaryKey">
          {{ t('tableStructure.isUnique') }}
        </el-checkbox>
        <el-checkbox v-model="localField.isNullable" :disabled="localField.isPrimaryKey">
          {{ t('tableStructure.isNullable') }}
        </el-checkbox>
      </el-form-item>

      <el-form-item v-if="!localField.id">
        <el-checkbox v-model="localField.isSystem">
          {{ t('tableStructure.isSystem') }}
        </el-checkbox>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleCancel">
        {{ t('common.cancel') }}
      </el-button>
      <el-button type="primary" @click="handleSave">
        {{ t('common.confirm') }}
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped lang="scss">
// Additional styles if needed
</style>
