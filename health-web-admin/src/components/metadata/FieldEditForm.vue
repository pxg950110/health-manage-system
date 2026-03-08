<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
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
const formRef = ref()

// Field type options with database types
const fieldTypeOptions: Array<{ label: string; value: FieldType; dbType: string; hasLength?: boolean }> = [
  { label: 'String (VARCHAR)', value: 'String', dbType: 'VARCHAR', hasLength: true },
  { label: 'Integer (INT)', value: 'Integer', dbType: 'INT' },
  { label: 'Long (BIGINT)', value: 'Long', dbType: 'BIGINT' },
  { label: 'Decimal (DECIMAL)', value: 'Decimal', dbType: 'DECIMAL' },
  { label: 'DateTime (TIMESTAMP)', value: 'DateTime', dbType: 'TIMESTAMP' },
  { label: 'Date (DATE)', value: 'Date', dbType: 'DATE' },
  { label: 'Time (TIME)', value: 'Time', dbType: 'TIME' },
  { label: 'Boolean (BOOLEAN)', value: 'Boolean', dbType: 'BOOLEAN' },
  { label: 'Text (TEXT)', value: 'Text', dbType: 'TEXT' },
  { label: 'JSON (JSONB)', value: 'JSON', dbType: 'JSONB' },
  { label: 'Enum (VARCHAR)', value: 'Enum', dbType: 'VARCHAR', hasLength: true },
  { label: 'Reference (BIGINT)', value: 'Reference', dbType: 'BIGINT' }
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

// Handle field type change
const handleFieldTypeChange = () => {
  if (localField.value) {
    const selectedType = fieldTypeOptions.find(opt => opt.value === localField.value?.fieldType)
    if (selectedType) {
      localField.value.dbType = selectedType.dbType
      if (selectedType.hasLength) {
        localField.value.dbLength = localField.value.dbLength || 255
      } else {
        localField.value.dbLength = undefined
      }
    }
  }
}

// Watch for external changes
watch(() => props.modelValue || props.field, (newValue) => {
  localField.value = newValue ? { ...newValue } : null
}, { immediate: true })

// Handle save
const handleSave = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    if (!localField.value) return

    // Validation
    if (!localField.value.fieldName?.trim()) {
      ElMessage.error('请输入字段名称')
      return
    }
    if (!localField.value.fieldCode?.trim()) {
      ElMessage.error('请输入字段代码')
      return
    }

    // Validate field code format
    const codeRegex = /^[a-z][a-z0-9_]*$/
    if (!codeRegex.test(localField.value.fieldCode)) {
      ElMessage.error('字段代码只能包含小写字母、数字和下划线，且必须以字母开头')
      return
    }

    emit('save', localField.value)
  } catch (error) {
    console.error('Form validation failed:', error)
  }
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
    ? '编辑字段'
    : '添加字段'
})

// Form validation rules
const rules = {
  fieldName: [
    { required: true, message: '请输入字段名称', trigger: 'blur' }
  ],
  fieldCode: [
    { required: true, message: '请输入字段代码', trigger: 'blur' },
    {
      pattern: /^[a-z][a-z0-9_]*$/,
      message: '字段代码只能包含小写字母、数字和下划线，且必须以字母开头',
      trigger: 'blur'
    }
  ],
  fieldType: [
    { required: true, message: '请选择字段类型', trigger: 'change' }
  ]
}
</script>

<template>
  <el-dialog
    :model-value="!!localField"
    :title="dialogTitle"
    width="640px"
    :close-on-click-modal="false"
    @close="handleCancel"
  >
    <el-form
      v-if="localField"
      ref="formRef"
      :model="localField"
      :rules="rules"
      label-width="100px"
      class="field-edit-form"
    >
      <!-- 字段名称 -->
      <el-form-item label="字段名称" prop="fieldName">
        <el-input
          v-model="localField.fieldName"
          placeholder="请输入字段名称"
          clearable
        />
      </el-form-item>

      <!-- 字段代码 -->
      <el-form-item label="字段代码" prop="fieldCode">
        <el-input
          v-model="localField.fieldCode"
          placeholder="请输入字段代码，如：patient_name"
          clearable
        >
          <template #append>
            <span class="input-hint">小写字母开头</span>
          </template>
        </el-input>
      </el-form-item>

      <!-- 数据类型 -->
      <el-form-item label="数据类型" prop="fieldType">
        <el-select
          v-model="localField.fieldType"
          placeholder="请选择数据类型"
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

      <!-- 数据库类型（只读） -->
      <el-form-item label="数据库类型">
        <el-input
          v-model="localField.dbType"
          disabled
          placeholder="自动生成"
        />
      </el-form-item>

      <!-- 字段长度 -->
      <el-form-item
        label="字段长度"
        v-if="localField.dbType === 'VARCHAR' || localField.dbType === 'DECIMAL'"
      >
        <el-input-number
          v-model="localField.dbLength"
          :min="1"
          :max="localField.dbType === 'VARCHAR' ? 65535 : 65"
          placeholder="请输入字段长度"
          style="width: 100%"
        />
      </el-form-item>

      <!-- 小数位数 -->
      <el-form-item
        label="小数位数"
        v-if="localField.fieldType === 'Decimal'"
      >
        <el-input-number
          v-model="localField.decimalScale"
          :min="0"
          :max="30"
          placeholder="请输入小数位数"
          style="width: 100%"
        />
      </el-form-item>

      <!-- 默认值 -->
      <el-form-item label="默认值">
        <el-input
          v-model="localField.defaultValue"
          placeholder="请输入默认值，如：NULL、'未知'"
          clearable
        />
      </el-form-item>

      <!-- 字段选项 -->
      <el-form-item label="字段选项">
        <div class="field-options">
          <el-checkbox v-model="localField.isPrimaryKey">
            <span class="checkbox-label">
              <span class="checkbox-title">主键</span>
              <span class="checkbox-desc">设为主键后，字段不可为空且必须唯一</span>
            </span>
          </el-checkbox>
          <el-checkbox
            v-model="localField.isUnique"
            :disabled="localField.isPrimaryKey"
          >
            <span class="checkbox-label">
              <span class="checkbox-title">唯一</span>
              <span class="checkbox-desc">字段值必须唯一</span>
            </span>
          </el-checkbox>
          <el-checkbox
            v-model="localField.isNullable"
            :disabled="localField.isPrimaryKey"
          >
            <span class="checkbox-label">
              <span class="checkbox-title">可空</span>
              <span class="checkbox-desc">允许字段值为NULL</span>
            </span>
          </el-checkbox>
        </div>
      </el-form-item>

      <!-- 输入类型 -->
      <el-form-item label="输入类型">
        <el-select
          v-model="localField.inputType"
          placeholder="请选择表单输入类型"
          style="width: 100%"
          clearable
        >
          <el-option
            v-for="item in inputTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <!-- 字典类型 -->
      <el-form-item label="字典类型">
        <el-input
          v-model="localField.dictType"
          placeholder="请输入字典类型代码"
          clearable
        />
      </el-form-item>

      <!-- 系统字段 -->
      <el-form-item v-if="!localField.id">
        <el-checkbox v-model="localField.isSystem">
          <span class="checkbox-label">
            <span class="checkbox-title">系统字段</span>
            <span class="checkbox-desc">系统字段不可被用户编辑或删除</span>
          </span>
        </el-checkbox>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" size="large">
          取消
        </el-button>
        <el-button type="primary" @click="handleSave" size="large">
          确认
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped lang="scss">
.field-edit-form {
  :deep(.el-form-item__label) {
    font-weight: 500;
    color: var(--el-text-color-primary);
  }

  .input-hint {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    padding: 0 8px;
  }

  .field-options {
    display: flex;
    flex-direction: column;
    gap: 12px;
    width: 100%;

    .el-checkbox {
      margin-right: 0;
      display: flex;
      align-items: flex-start;
      padding: 12px;
      border-radius: var(--el-border-radius-base);
      border: 1px solid var(--el-border-color);
      transition: all 0.2s;

      &:hover {
        border-color: var(--el-color-primary);
        background-color: var(--el-fill-color-light);
      }

      :deep(.el-checkbox__label) {
        width: 100%;
        white-space: normal;
      }
    }

    .checkbox-label {
      display: flex;
      flex-direction: column;
      gap: 4px;
      width: 100%;

      .checkbox-title {
        font-weight: 500;
        color: var(--el-text-color-primary);
      }

      .checkbox-desc {
        font-size: 12px;
        color: var(--el-text-color-secondary);
        line-height: 1.4;
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-lighter);
}

// 对话框样式优化
:deep(.el-dialog) {
  border-radius: var(--el-border-radius-round);

  .el-dialog__header {
    padding: 24px 24px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    margin: 0;

    .el-dialog__title {
      font-size: 20px;
      font-weight: 600;
    }
  }

  .el-dialog__body {
    padding: 24px;
    max-height: 60vh;
    overflow-y: auto;
  }

  .el-dialog__footer {
    padding: 16px 24px 24px;
  }
}

// 响应式调整
@media (max-width: 768px) {
  :deep(.el-dialog) {
    width: 95% !important;
  }

  .field-options .el-checkbox {
    padding: 8px;
  }
}
</style>
