<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { type MetadataField } from '@/api/metadata'

const props = defineProps<{
  fields: MetadataField[]
  readonly?: boolean
}>()

const emit = defineEmits<{
  edit: [field: MetadataField]
  delete: [field: MetadataField]
  reorder: [fields: MetadataField[]]
}>()

const { t } = useI18n()

const draggingIndex = ref<number | null>(null)

const handleDragStart = (index: number) => {
  draggingIndex.value = index
}

const handleDragOver = (event: DragEvent) => {
  event.preventDefault()
}

const handleDrop = (index: number) => {
  if (draggingIndex.value === null || draggingIndex.value === index) return

  const newFields = [...props.fields]
  const [movedField] = newFields.splice(draggingIndex.value, 1)
  newFields.splice(index, 0, movedField)

  // Update sort orders
  newFields.forEach((field, i) => {
    field.sortOrder = i + 1
  })

  emit('reorder', newFields)
  draggingIndex.value = null
}

const handleEdit = (field: MetadataField) => {
  emit('edit', field)
}

const handleDelete = (field: MetadataField) => {
  emit('delete', field)
}

const isSystemField = (field: MetadataField) => {
  return field.isSystem || ['id', 'createdAt', 'updatedAt', 'isDeleted'].includes(field.fieldCode)
}

const getStatusType = (field: MetadataField) => {
  if (field.isPrimaryKey) return 'danger'
  if (field.isUnique) return 'warning'
  if (!field.isNullable) return 'info'
  return ''
}

const getStatusLabel = (field: MetadataField) => {
  if (field.isPrimaryKey) return 'PK'
  if (field.isUnique) return 'UNI'
  if (!field.isNullable) return 'NOT NULL'
  return ''
}
</script>

<template>
  <div class="field-list">
    <el-table
      :data="fields"
      border
      stripe
      style="width: 100%"
      row-key="id"
    >
      <el-table-column
        type="index"
        :label="t('tableStructure.sortOrder')"
        width="60"
        align="center"
      />

      <el-table-column
        :label="t('tableStructure.fieldName')"
        min-width="140"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          <span
            v-if="!readonly"
            class="drag-handle"
            draggable="true"
            @dragstart="handleDragStart($event, fields.indexOf(row))"
            @dragover="handleDragOver"
            @drop="handleDrop(fields.indexOf(row))"
          >
            <el-icon><Rank /></el-icon>
          </span>
          {{ row.fieldName }}
        </template>
      </el-table-column>

      <el-table-column
        prop="fieldCode"
        :label="t('tableStructure.fieldCode')"
        min-width="140"
        show-overflow-tooltip
      />

      <el-table-column
        prop="fieldType"
        :label="t('tableStructure.fieldType')"
        width="110"
      />

      <el-table-column
        prop="dbType"
        :label="t('tableStructure.dbType')"
        width="110"
      />

      <el-table-column
        prop="dbLength"
        :label="t('tableStructure.dbLength')"
        width="80"
        align="center"
      >
        <template #default="{ row }">
          {{ row.dbLength || '-' }}
        </template>
      </el-table-column>

      <el-table-column
        :label="t('tableStructure.isPrimaryKey')"
        width="90"
        align="center"
      >
        <template #default="{ row }">
          <el-tag v-if="row.isPrimaryKey" type="danger" size="small">PK</el-tag>
        </template>
      </el-table-column>

      <el-table-column
        :label="t('tableStructure.isNullable')"
        width="90"
        align="center"
      >
        <template #default="{ row }">
          <el-tag :type="row.isNullable ? 'success' : 'info'" size="small">
            {{ row.isNullable ? t('common.yes') : t('common.no') }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column
        prop="defaultValue"
        :label="t('tableStructure.defaultValue')"
        min-width="120"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          {{ row.defaultValue || '-' }}
        </template>
      </el-table-column>

      <el-table-column
        :label="t('tableStructure.isSystem')"
        width="90"
        align="center"
      >
        <template #default="{ row }">
          <el-tag v-if="isSystemField(row)" type="warning" size="small">SYS</el-tag>
        </template>
      </el-table-column>

      <el-table-column
        v-if="!readonly"
        :label="t('common.operation')"
        width="160"
        fixed="right"
      >
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            @click="handleEdit(row)"
          >
            {{ t('common.edit') }}
          </el-button>
          <el-button
            link
            type="danger"
            :disabled="isSystemField(row)"
            @click="handleDelete(row)"
          >
            {{ t('common.delete') }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style scoped lang="scss">
.field-list {
  .drag-handle {
    display: inline-flex;
    align-items: center;
    cursor: move;
    margin-right: 8px;
    color: #909399;

    &:hover {
      color: #409eff;
    }
  }
}
</style>
