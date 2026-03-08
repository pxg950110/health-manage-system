<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Delete, Plus } from '@element-plus/icons-vue'
import { type MetadataField } from '@/api/metadata'

const props = defineProps<{
  fields: MetadataField[]
  readonly?: boolean
}>()

const emit = defineEmits<{
  edit: [field: MetadataField]
  delete: [field: MetadataField]
  reorder: [fields: MetadataField[]]
  batchDelete: [fields: MetadataField[]]
}>()

const { t } = useI18n()

const selectedFields = ref<number[]>([])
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
  ElMessageBox.confirm(
    t('tableStructure.confirmDeleteField'),
    t('common.warning'),
    {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning',
    }
  ).then(() => {
    emit('delete', field)
  }).catch(() => {
    // User cancelled
  })
}

const handleSelectionChange = (selection: MetadataField[]) => {
  selectedFields.value = selection.map(f => f.id)
}

const handleBatchDelete = () => {
  if (selectedFields.value.length === 0) {
    ElMessage.warning(t('tableStructure.selectFieldsToDelete'))
    return
  }

  ElMessageBox.confirm(
    t('tableStructure.confirmDeleteSelectedFields', { count: selectedFields.value.length }),
    t('common.warning'),
    {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning',
    }
  ).then(() => {
    const fieldsToDelete = props.fields.filter(f => selectedFields.value.includes(f.id))
    emit('batchDelete', fieldsToDelete)
    selectedFields.value = []
  }).catch(() => {
    // User cancelled
  })
}

const isSystemField = (field: MetadataField) => {
  return field.isSystem || ['id', 'createdAt', 'updatedAt', 'isDeleted'].includes(field.fieldCode)
}

const getFieldTypeClass = (fieldType: string) => {
  const typeMap: Record<string, string> = {
    'BIGINT': 'type-number',
    'VARCHAR': 'type-string',
    'INT': 'type-number',
    'DATE': 'type-date',
    'DATETIME': 'type-datetime',
    'DECIMAL': 'type-decimal',
    'TEXT': 'type-text',
    'BOOLEAN': 'type-boolean',
    'JSON': 'type-json',
  }
  return typeMap[fieldType] || 'type-default'
}

const getRowClass = (index: number) => {
  return index % 2 === 0 ? 'row-even' : 'row-odd'
}
</script>

<template>
  <div class="field-list-container">
    <!-- 字段列表标题栏 -->
    <div class="field-list-header">
      <h3 class="field-list-title">{{ $t('tableStructure.fieldDefinition') }}</h3>
      <div class="field-list-actions" v-if="!readonly">
        <el-button
          :disabled="selectedFields.length === 0"
          @click="handleBatchDelete"
        >
          <el-icon><Delete /></el-icon>
          {{ $t('tableStructure.batchDelete') }}
        </el-button>
        <el-button type="primary" @click="$emit('add-field')">
          <el-icon><Plus /></el-icon>
          {{ $t('tableStructure.addField') }}
        </el-button>
      </div>
    </div>

    <!-- 字段表格 -->
    <div class="field-table-wrapper">
      <el-table
        :data="fields"
        border
        style="width: 100%"
        row-key="id"
        :row-class-name="getRowClass"
        @selection-change="handleSelectionChange"
      >
        <el-table-column
          v-if="!readonly"
          type="selection"
          width="50"
          align="center"
        />

        <!-- 拖拽手柄列 -->
        <el-table-column
          v-if="!readonly"
          width="50"
          align="center"
        >
          <template #default="{ row, $index }">
            <span
              class="drag-handle"
              draggable="true"
              @dragstart="handleDragStart($index)"
              @dragover="handleDragOver"
              @drop="handleDrop($index)"
            >
              ⋮⋮
            </span>
          </template>
        </el-table-column>

        <!-- 字段图标列 -->
        <el-table-column
          width="50"
          align="center"
        >
          <template #default="{ row }">
            <!-- 主键标识 -->
            <el-tag v-if="row.isPrimaryKey" type="primary" size="small" class="field-badge">
              K
            </el-tag>
            <!-- 必填标识 -->
            <el-tag v-else-if="!row.isNullable" type="warning" size="small" class="field-badge">
              !
            </el-tag>
          </template>
        </el-table-column>

        <!-- 字段名称 -->
        <el-table-column
          prop="fieldName"
          :label="$t('tableStructure.fieldName')"
          min-width="160"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <span class="field-name">{{ row.fieldName }}</span>
          </template>
        </el-table-column>

        <!-- 字段代码 -->
        <el-table-column
          prop="fieldCode"
          :label="$t('tableStructure.fieldCode')"
          min-width="180"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <span class="field-code">{{ row.fieldCode }}</span>
          </template>
        </el-table-column>

        <!-- 数据类型 -->
        <el-table-column
          prop="dbType"
          :label="$t('tableStructure.dbType')"
          width="140"
        >
          <template #default="{ row }">
            <el-tag :class="getFieldTypeClass(row.dbType)" size="small">
              {{ row.dbType }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 长度 -->
        <el-table-column
          :label="$t('tableStructure.dbLength')"
          width="80"
          align="center"
        >
          <template #default="{ row }">
            <span class="field-length">{{ row.dbLength || '-' }}</span>
          </template>
        </el-table-column>

        <!-- 可空 -->
        <el-table-column
          :label="$t('tableStructure.isNullable')"
          width="70"
          align="center"
        >
          <template #default="{ row }">
            <span :class="row.isNullable ? 'text-success' : 'text-error'">
              {{ row.isNullable ? $t('common.yes') : $t('common.no') }}
            </span>
          </template>
        </el-table-column>

        <!-- 主键 -->
        <el-table-column
          :label="$t('tableStructure.isPrimaryKey')"
          width="70"
          align="center"
        >
          <template #default="{ row }">
            <span :class="row.isPrimaryKey ? 'text-primary' : 'text-muted'">
              {{ row.isPrimaryKey ? $t('common.yes') : $t('common.no') }}
            </span>
          </template>
        </el-table-column>

        <!-- 默认值 -->
        <el-table-column
          prop="defaultValue"
          :label="$t('tableStructure.defaultValue')"
          min-width="120"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <span class="field-default">{{ row.defaultValue || '-' }}</span>
          </template>
        </el-table-column>

        <!-- 说明 -->
        <el-table-column
          :label="$t('tableStructure.description')"
          min-width="200"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <span class="field-desc">{{ row.validationRule || '-' }}</span>
          </template>
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column
          v-if="!readonly"
          :label="$t('common.operation')"
          width="120"
          fixed="right"
          align="center"
        >
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              @click="handleEdit(row)"
            >
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button
              link
              type="danger"
              :disabled="isSystemField(row)"
              @click="handleDelete(row)"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<style scoped lang="scss">
.field-list-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;
}

.field-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;

  .field-list-title {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  .field-list-actions {
    display: flex;
    gap: 12px;
    align-items: center;
  }
}

.field-table-wrapper {
  flex: 1;
  overflow: auto;
  border-radius: var(--el-border-radius-base);
  border: 1px solid var(--el-border-color);

  :deep(.el-table) {
    .row-even {
      background-color: var(--el-fill-color-lighter);
    }

    .row-odd {
      background-color: var(--el-bg-color);
    }

    .drag-handle {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      cursor: move;
      color: var(--el-text-color-secondary);
      font-size: 16px;
      font-weight: bold;
      user-select: none;
      padding: 4px;
      border-radius: 4px;
      transition: all 0.2s;

      &:hover {
        color: var(--el-color-primary);
        background-color: var(--el-fill-color-light);
      }
    }

    .field-badge {
      font-weight: 700;
      border-radius: 12px;
      min-width: 24px;
      height: 24px;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      padding: 0 6px;
    }

    .field-name {
      font-weight: 500;
      color: var(--el-text-color-primary);
    }

    .field-code {
      font-family: 'Courier New', monospace;
      color: var(--el-text-color-secondary);
      font-size: 13px;
    }

    .field-length,
    .field-default,
    .field-desc {
      color: var(--el-text-color-secondary);
      font-size: 13px;
    }

    // 类型标签样式
    .type-number {
      background-color: #e1f5fe;
      color: #0277bd;
      border: 1px solid #b3e5fc;
    }

    .type-string {
      background-color: #f3e5f5;
      color: #7b1fa2;
      border: 1px solid #e1bee7;
    }

    .type-date {
      background-color: #e8f5e9;
      color: #388e3c;
      border: 1px solid #c8e6c9;
    }

    .type-datetime {
      background-color: #fff3e0;
      color: #f57c00;
      border: 1px solid #ffe0b2;
    }

    .type-decimal {
      background-color: #fce4ec;
      color: #c2185b;
      border: 1px solid #f8bbd0;
    }

    .type-boolean {
      background-color: #fff9c4;
      color: #f9a825;
      border: 1px solid #fff59d;
    }

    .type-json {
      background-color: #efebe9;
      color: #5d4037;
      border: 1px solid #d7ccc8;
    }

    .type-default {
      background-color: #f5f5f5;
      color: #616161;
      border: 1px solid #e0e0e0;
    }

    // 文本颜色类
    .text-success {
      color: var(--el-color-success);
      font-weight: 500;
    }

    .text-error {
      color: var(--el-color-danger);
      font-weight: 500;
    }

    .text-primary {
      color: var(--el-color-primary);
      font-weight: 500;
    }

    .text-muted {
      color: var(--el-text-color-secondary);
    }
  }
}

// 表头样式优化
:deep(.el-table__header-wrapper) {
  th {
    background-color: var(--el-fill-color-light) !important;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }
}

// 行高优化
:deep(.el-table__body-wrapper) {
  .el-table__row {
    height: 64px;

    td {
      padding: 12px 0;
    }
  }
}
</style>
