<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import type { MetadataRelation, RelationType } from './RelationList.vue'

const props = defineProps<{
  modelValue: MetadataRelation | null
  availableTables?: Array<{ id: number; tableName: string }>
}>()

const emit = defineEmits<{
  'update:modelValue': [value: MetadataRelation | null]
  save: [relation: MetadataRelation]
  cancel: []
}>()

const { t } = useI18n()

const localRelation = ref<MetadataRelation | null>(null)

const relationTypeOptions: Array<{ label: string; value: RelationType }> = [
  { label: t('tableStructure.relationOneToOne'), value: 'OneToOne' },
  { label: t('tableStructure.relationOneToMany'), value: 'OneToMany' },
  { label: t('tableStructure.relationManyToOne'), value: 'ManyToOne' },
  { label: t('tableStructure.relationManyToMany'), value: 'ManyToMany' }
]

// Watch for external changes
watch(() => props.modelValue, (newValue) => {
  localRelation.value = newValue ? { ...newValue } : null
}, { immediate: true })

// Handle relation type change to show/hide join table field
const showJoinTable = computed(() => {
  return localRelation.value?.relationType === 'ManyToMany'
})

// Handle save
const handleSave = () => {
  if (!localRelation.value) return

  // Validation
  if (!localRelation.value.relationName) {
    emit('update:modelValue', localRelation.value)
    return
  }
  if (!localRelation.value.relatedTableId) {
    emit('update:modelValue', localRelation.value)
    return
  }
  if (!localRelation.value.foreignKeyField) {
    emit('update:modelValue', localRelation.value)
    return
  }

  emit('save', localRelation.value)
}

// Handle cancel
const handleCancel = () => {
  emit('cancel')
}

// Sync changes back to parent
watch(localRelation, (newValue) => {
  emit('update:modelValue', newValue)
}, { deep: true })

const dialogTitle = computed(() => {
  return localRelation.value?.id
    ? t('tableStructure.editRelation')
    : t('tableStructure.addRelation')
})
</script>

<template>
  <el-dialog
    :model-value="!!localRelation"
    :title="dialogTitle"
    width="600px"
    @close="handleCancel"
  >
    <el-form v-if="localRelation" :model="localRelation" label-width="140px">
      <el-form-item :label="t('tableStructure.relationName')" required>
        <el-input v-model="localRelation.relationName" />
      </el-form-item>

      <el-form-item :label="t('tableStructure.relationType')" required>
        <el-select
          v-model="localRelation.relationType"
          style="width: 100%"
        >
          <el-option
            v-for="item in relationTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item :label="t('tableStructure.relatedTable')" required>
        <el-select
          v-model="localRelation.relatedTableId"
          style="width: 100%"
          filterable
        >
          <el-option
            v-for="table in availableTables"
            :key="table.id"
            :label="table.tableName"
            :value="table.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item :label="t('tableStructure.foreignKey')" required>
        <el-input v-model="localRelation.foreignKeyField" />
      </el-form-item>

      <el-form-item :label="t('tableStructure.localKey')" required>
        <el-input v-model="localRelation.localKeyField" />
      </el-form-item>

      <el-form-item
        v-if="showJoinTable"
        :label="t('tableStructure.joinTable')"
      >
        <el-input v-model="localRelation.joinTable" />
      </el-form-item>

      <el-form-item :label="t('tableStructure.cascadeDelete')">
        <el-switch v-model="localRelation.cascadeDelete" />
      </el-form-item>

      <el-form-item :label="t('tableStructure.description')">
        <el-input
          v-model="localRelation.description"
          type="textarea"
          :rows="3"
        />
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
