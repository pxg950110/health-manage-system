<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft, Edit, Delete, CircleCheck, FolderOpened, CopyDocument,
  Refresh, Download
} from '@element-plus/icons-vue'
import { metadataApi, type MetadataTable, type MetadataField } from '@/api/metadata'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

const tableId = computed(() => Number(route.params.id))

// Loading state
const loading = ref(false)

// Active tab
const activeTab = ref('basic')

// Table data
const tableData = ref<MetadataTable | null>(null)

// Fields
const fields = ref<MetadataField[]>([])

// Get status type
const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    draft: 'info',
    published: 'success',
    archived: 'warning'
  }
  return map[status] || 'info'
}

// Load table data
const loadData = async () => {
  loading.value = true
  try {
    const [table, fieldList] = await Promise.all([
      metadataApi.getTable(tableId.value),
      metadataApi.getFields(tableId.value)
    ])
    tableData.value = table
    fields.value = fieldList
  } catch (error) {
    console.error('Failed to load data:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// Edit table
const handleEdit = () => {
  router.push(`/settings/table-structure/edit/${tableId.value}`)
}

// Delete table
const handleDelete = async () => {
  if (!tableData.value) return

  try {
    await ElMessageBox.confirm(
      t('tableStructure.deleteConfirm', { name: tableData.value.tableName }),
      t('common.warning'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    await metadataApi.deleteTable(tableId.value)
    ElMessage.success(t('messages.deleteSuccess'))
    router.back()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete table:', error)
    }
  }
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

    await metadataApi.publishTable(tableId.value)
    ElMessage.success(t('tableStructure.publishSuccess'))
    loadData()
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

    await metadataApi.archiveTable(tableId.value)
    ElMessage.success(t('tableStructure.archiveSuccess'))
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to archive table:', error)
    }
  }
}

// Clone table
const handleClone = async () => {
  try {
    await metadataApi.cloneTable(tableId.value)
    ElMessage.success(t('tableStructure.cloneSuccess'))
  } catch (error) {
    console.error('Failed to clone table:', error)
  }
}

// Refresh
const handleRefresh = () => {
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="table-detail-container">
    <!-- Header -->
    <div class="header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" @click="router.back()">
          {{ $t('common.back') }}
        </el-button>
        <div class="title-group">
          <h2 class="title">{{ tableData?.tableName }}</h2>
          <el-tag v-if="tableData" :type="getStatusType(tableData.status)" size="small">
            {{ $t(`tableStructure.status${tableData.status.charAt(0).toUpperCase() + tableData.status.slice(1)}`) }}
          </el-tag>
        </div>
      </div>
      <div class="header-right">
        <el-button :icon="Refresh" @click="handleRefresh">
          {{ $t('common.refresh') }}
        </el-button>
        <el-button :icon="Edit" type="primary" @click="handleEdit">
          {{ $t('common.edit') }}
        </el-button>
        <el-button
          v-if="tableData?.status === 'draft'"
          :icon="CircleCheck"
          type="success"
          @click="handlePublish"
        >
          {{ $t('tableStructure.publish') }}
        </el-button>
        <el-button
          v-if="tableData?.status === 'published'"
          :icon="FolderOpened"
          type="warning"
          @click="handleArchive"
        >
          {{ $t('tableStructure.archive') }}
        </el-button>
        <el-button :icon="CopyDocument" @click="handleClone">
          {{ $t('tableStructure.clone') }}
        </el-button>
        <el-button :icon="Delete" type="danger" @click="handleDelete">
          {{ $t('common.delete') }}
        </el-button>
      </div>
    </div>

    <!-- Content -->
    <div class="content" v-loading="loading">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- Basic Info Tab -->
        <el-tab-pane :label="$t('tableStructure.basicInfo')" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item :label="$t('tableStructure.tableName')">
              {{ tableData?.tableName }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.tableCode')">
              {{ tableData?.tableCode }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.dbTableName')">
              {{ tableData?.dbTableName }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.module')">
              {{ tableData?.moduleCode }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.tableComment')">
              {{ tableData?.tableComment || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.status')">
              <el-tag v-if="tableData" :type="getStatusType(tableData.status)" size="small">
                {{ $t(`tableStructure.status${tableData.status.charAt(0).toUpperCase() + tableData.status.slice(1)}`) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.version')">
              {{ tableData?.version }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.isLogical')">
              {{ tableData?.isLogical ? $t('common.yes') : $t('common.no') }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('common.createTime')">
              {{ tableData?.createdAt }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('common.updateTime')">
              {{ tableData?.updatedAt }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.createdBy')">
              {{ tableData?.createdBy || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('tableStructure.fieldCount')">
              {{ fields.length }}
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <!-- Fields Tab -->
        <el-tab-pane :label="$t('tableStructure.fieldDesign')" name="fields">
          <el-table :data="fields" border stripe style="width: 100%">
            <el-table-column type="index" :label="$t('tableStructure.sortOrder')" width="60" align="center" />
            <el-table-column prop="fieldName" :label="$t('tableStructure.fieldName')" min-width="140" />
            <el-table-column prop="fieldCode" :label="$t('tableStructure.fieldCode')" min-width="140" />
            <el-table-column prop="fieldType" :label="$t('tableStructure.fieldType')" width="110" />
            <el-table-column prop="dbType" :label="$t('tableStructure.dbType')" width="110" />
            <el-table-column prop="dbLength" :label="$t('tableStructure.dbLength')" width="80" align="center" />
            <el-table-column :label="$t('tableStructure.isPrimaryKey')" width="90" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isPrimaryKey" type="danger" size="small">PK</el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="$t('tableStructure.isNullable')" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.isNullable ? 'success' : 'info'" size="small">
                  {{ row.isNullable ? $t('common.yes') : $t('common.no') }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="defaultValue" :label="$t('tableStructure.defaultValue')" min-width="120" />
            <el-table-column :label="$t('tableStructure.isSystem')" width="90" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isSystem" type="warning" size="small">SYS</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- Relations Tab -->
        <el-tab-pane :label="$t('tableStructure.relationManagement')" name="relations">
          <div class="coming-soon">
            <el-empty :description="$t('common.comingSoon')" />
          </div>
        </el-tab-pane>

        <!-- Version History Tab -->
        <el-tab-pane :label="$t('tableStructure.versionHistory')" name="versions">
          <div class="coming-soon">
            <el-empty :description="$t('common.comingSoon')" />
          </div>
        </el-tab-pane>

        <!-- Code Preview Tab -->
        <el-tab-pane :label="$t('tableStructure.codePreview')" name="codegen">
          <div class="coming-soon">
            <el-empty :description="$t('common.comingSoon')" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<style scoped lang="scss">
.table-detail-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
  background: var(--color-bg-page);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: var(--color-bg-elevated);
  border-bottom: 1px solid var(--color-border-light);

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;

    .title-group {
      display: flex;
      align-items: center;
      gap: 12px;

      .title {
        font-size: 18px;
        font-weight: 600;
        margin: 0;
        color: var(--color-text-primary);
      }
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

  .coming-soon {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }
}
</style>
