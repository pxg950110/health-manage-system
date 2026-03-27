<template>
  <div class="version-history">
    <el-table
      v-loading="loading"
      :data="versions"
      style="width: 100%"
    >
      <el-table-column prop="version" :label="t('configCenter.guideline.version.version')" width="120" />
      <el-table-column prop="status" :label="t('configCenter.guideline.version.status')" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)" size="small">
            {{ getStatusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="changeLog" :label="t('configCenter.guideline.version.changeLog')" min-width="200" show-overflow-tooltip />
        <template #default="{ row }">
          {{ row.changeLog || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="publishedBy" :label="t('configCenter.guideline.version.publishedBy')" width="120" />
      <el-table-column prop="publishedAt" :label="t('configCenter.guideline.version.publishedAt')" width="160">
        <template #default="{ row }">
          {{ formatDate(row.publishedAt) }}
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" :label="t('common.createdAt')" width="160">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column :label="t('common.actions')" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="handleView(row)">
            {{ t('common.view') }}
          </el-button>
          <el-button
            v-if="row.status !== 'PUBLISHED'"
            link
            type="warning"
            size="small"
            @click="handleRollback(row)"
          >
            {{ t('configCenter.guideline.version.rollback') }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { guidelineApi } from '@/api/config-center/guideline'
import type { GuidelineVersion, GuidelineStatus } from '@/api/config-center/guideline/types'

const props = defineProps<{
  guidelineId: number
}>()

const emit = defineEmits<{
  (e: 'rollback', version: GuidelineVersion): void
}>()

const { t } = useI18n()

// State
const loading = ref(false)
const versions = ref<GuidelineVersion[]>([])
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// Mock versions data
const mockVersions: GuidelineVersion[] = [
  {
    id: 1,
    guidelineId: 1,
    version: 'v2.0.0',
    status: 'PUBLISHED',
    changeLog: '更新诊断标准和治疗方案',
    publishedBy: '张医生',
    publishedAt: '2024-01-15T10:00:00',
    createdAt: '2024-01-15T10:00:00'
  },
  {
    id: 2,
    guidelineId: 1,
    version: 'v1.5.0',
    status: 'ARCHIVED',
    changeLog: '新增高血压并发症管理章节',
    publishedBy: '张医生',
    publishedAt: '2023-06-20T14:30:00',
    createdAt: '2023-06-20T14:30:00'
  },
  {
    id: 3,
    guidelineId: 1,
    version: 'v1.0.0',
    status: 'ARCHIVED',
    changeLog: '初始版本',
    publishedBy: '张医生',
    publishedAt: '2018-01-01T09:00:00',
    createdAt: '2018-01-01T09:00:00'
  }
]

// Lifecycle
onMounted(() => {
  fetchVersions()
})

// Watch for guideline ID changes
watch(() => props.guidelineId, () => {
  fetchVersions()
})

// Methods
const fetchVersions = async () => {
  if (!props.guidelineId) return

  loading.value = true
  try {
    try {
      const result = await guidelineApi.getVersions(props.guidelineId, {
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize
      })
      versions.value = result.list
      pagination.total = result.total
    } catch {
      // Use mock data when API is not available
      console.log('API not available, using mock data')
      versions.value = mockVersions
      pagination.total = mockVersions.length
    }
  } catch (error) {
    console.error('Failed to fetch versions:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const refresh = () => {
  fetchVersions()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchVersions()
}

const handleCurrentChange = (page: number) => {
  pagination.pageNum = page
  fetchVersions()
}

const handleView = (version: GuidelineVersion) => {
  // View version details - could open a dialog or navigate to a view page
  ElMessage.info(t('configCenter.guideline.version.viewVersion', { version: version.version }))
}

const handleRollback = async (version: GuidelineVersion) => {
  try {
    await ElMessageBox.confirm(
      t('configCenter.guideline.version.rollbackConfirm', { version: version.version }),
      t('common.warning'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    emit('rollback', version)
  } catch {
    // User cancelled
  }
}

// Helper functions
const getStatusTagType = (status: GuidelineStatus): 'success' | 'warning' | 'info' | 'danger' => {
  const types: Record<GuidelineStatus, 'success' | 'warning' | 'info' | 'danger'> = {
    PUBLISHED: 'success',
    DRAFT: 'info',
    REVIEWING: 'warning',
    ARCHIVED: 'danger'
  }
  return types[status] || 'info'
}

 const getStatusLabel = (status: GuidelineStatus): string => {
  const labels: Record<GuidelineStatus, string> = {
    DRAFT: t('configCenter.guideline.status.draft'),
    REVIEWING: t('configCenter.guideline.status.reviewing'),
    PUBLISHED: t('configCenter.guideline.status.published'),
    ARCHIVED: t('configCenter.guideline.status.archived')
  }
  return labels[status] || status
}

const formatDate = (dateStr?: string): string => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// Expose refresh method
defineExpose({
  refresh
})
</script>

<style scoped>
.version-history {
  padding: 20px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
