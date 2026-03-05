<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'

export type RelationType = 'OneToOne' | 'OneToMany' | 'ManyToOne' | 'ManyToMany'

export interface MetadataRelation {
  id?: number
  relationName: string
  relationType: RelationType
  relatedTableId: number
  relatedTableName: string
  foreignKeyField: string
  localKeyField: string
  joinTable?: string
  cascadeDelete: boolean
  description?: string
}

const props = defineProps<{
  relations: MetadataRelation[]
  readonly?: boolean
}>()

const emit = defineEmits<{
  add: []
  edit: [relation: MetadataRelation]
  delete: [relation: MetadataRelation]
}>()

const { t } = useI18n()

const relationTypeOptions: Array<{ label: string; value: RelationType }> = [
  { label: t('tableStructure.relationOneToOne'), value: 'OneToOne' },
  { label: t('tableStructure.relationOneToMany'), value: 'OneToMany' },
  { label: t('tableStructure.relationManyToOne'), value: 'ManyToOne' },
  { label: t('tableStructure.relationManyToMany'), value: 'ManyToMany' }
]

const getRelationTypeTag = (type: RelationType) => {
  const map: Record<RelationType, { type: string; label: string }> = {
    OneToOne: { type: 'primary', label: '1:1' },
    OneToMany: { type: 'success', label: '1:N' },
    ManyToOne: { type: 'info', label: 'N:1' },
    ManyToMany: { type: 'warning', label: 'N:M' }
  }
  return map[type]
}

const handleEdit = (relation: MetadataRelation) => {
  emit('edit', relation)
}

const handleDelete = (relation: MetadataRelation) => {
  emit('delete', relation)
}
</script>

<template>
  <div class="relation-list">
    <div class="relation-header">
      <el-button type="primary" :icon="Plus" @click="emit('add')" v-if="!readonly">
        {{ t('tableStructure.addRelation') }}
      </el-button>
    </div>

    <el-table
      :data="relations"
      border
      stripe
      style="width: 100%"
      row-key="id"
    >
      <el-table-column
        prop="relationName"
        :label="t('tableStructure.relationName')"
        min-width="150"
        show-overflow-tooltip
      />

      <el-table-column
        prop="relationType"
        :label="t('tableStructure.relationType')"
        width="100"
        align="center"
      >
        <template #default="{ row }">
          <el-tag :type="getRelationTypeTag(row.relationType).type" size="small">
            {{ getRelationTypeTag(row.relationType).label }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column
        prop="relatedTableName"
        :label="t('tableStructure.relatedTable')"
        min-width="150"
        show-overflow-tooltip
      />

      <el-table-column
        prop="foreignKeyField"
        :label="t('tableStructure.foreignKey')"
        min-width="120"
        show-overflow-tooltip
      />

      <el-table-column
        prop="localKeyField"
        :label="t('tableStructure.localKey')"
        min-width="120"
        show-overflow-tooltip
      />

      <el-table-column
        v-if="relations.some(r => r.relationType === 'ManyToMany')"
        prop="joinTable"
        :label="t('tableStructure.joinTable')"
        min-width="120"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          {{ row.joinTable || '-' }}
        </template>
      </el-table-column>

      <el-table-column
        prop="cascadeDelete"
        :label="t('tableStructure.cascadeDelete')"
        width="100"
        align="center"
      >
        <template #default="{ row }">
          <el-tag :type="row.cascadeDelete ? 'danger' : 'info'" size="small">
            {{ row.cascadeDelete ? t('common.yes') : t('common.no') }}
          </el-tag>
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
            @click="handleDelete(row)"
          >
            {{ t('common.delete') }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty
      v-if="relations.length === 0"
      :description="t('tableStructure.noRelations')"
    />
  </div>
</template>

<script lang="ts">
import { Plus } from '@element-plus/icons-vue'
export default {
  components: { Plus }
}
</script>

<style scoped lang="scss">
.relation-list {
  .relation-header {
    margin-bottom: 16px;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
