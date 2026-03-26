<template>
  <div class="version-history">
    <!-- Header -->
    <div class="history-header">
      <h3>{{ t('configCenter.dictionary.detail.versionHistory') }}</h3>
      <el-button type="primary" size="small" @click="handleRefresh">
        <el-icon><Refresh /></el-icon>
        {{ t('common.refresh') }}
      </el-button>
    </div>

    <!-- Timeline -->
    <div v-loading="loading" class="timeline-container">
      <el-timeline v-if="versions.length > 0">
        <el-timeline-item
          v-for="version in versions"
          :key="version.id"
          :timestamp="formatDate(version.publishedAt || version.createdAt)"
          :type="getTimelineType(version.status)"
          placement="top"
          :hollow="version.status !== 'PUBLISHED'"
        >
          <div class="version-card" :class="{ 'is-current': isCurrentVersion(version) }">
            <div class="version-header">
              <div class="version-info">
                <span class="version-number">{{ version.version }}</span>
                <el-tag :type="getStatusTagType(version.status)" size="small">
                  {{ getStatusLabel(version.status) }}
                </el-tag>
                <el-tag v-if="isCurrentVersion(version)" type="success" size="small">
                  {{ t('configCenter.dictionary.detail.current') }}
                </el-tag>
              </div>
              <div class="version-actions">
                <el-button type="primary" link size="small" @click="handleViewSnapshot(version)">
                  <el-icon><View /></el-icon>
                  {{ t('configCenter.dictionary.detail.viewSnapshot') }}
                </el-button>
                <el-button
                  v-if="!isCurrentVersion(version)"
                  type="warning"
                  link
                  size="small"
                  @click="handleRollback(version)"
                >
                  <el-icon><RefreshLeft /></el-icon>
                  {{ t('configCenter.dictionary.detail.rollback') }}
                </el-button>
              </div>
            </div>

            <div class="version-meta">
              <div class="meta-item">
                <el-icon><Document /></el-icon>
                <span>{{ t('configCenter.dictionary.detail.entryCount') }}: {{ version.entryCount }}</span>
              </div>
              <div v-if="version.publishedBy" class="meta-item">
                <el-icon><User /></el-icon>
                <span>{{ version.publishedBy }}</span>
              </div>
            </div>

            <div v-if="version.changeLog" class="version-changelog">
              <div class="changelog-label">{{ t('configCenter.dictionary.detail.changeLog') }}:</div>
              <div class="changelog-content">{{ version.changeLog }}</div>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>

      <el-empty v-else :description="t('configCenter.dictionary.detail.noVersions')" />
    </div>

    <!-- Pagination -->
    <div v-if="pagination.total > pagination.pageSize" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>

    <!-- Rollback Dialog -->
    <el-dialog
      v-model="rollbackDialogVisible"
      :title="t('configCenter.dictionary.detail.rollbackConfirm')"
      width="450px"
    >
      <div class="rollback-content">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <p>{{ t('configCenter.dictionary.detail.rollbackWarning', { version: rollbackVersion?.version }) }}</p>
        <el-input
          v-model="rollbackReason"
          type="textarea"
          :rows="3"
          :placeholder="t('configCenter.dictionary.detail.rollbackReasonPlaceholder')"
        />
      </div>
      <template #footer>
        <el-button @click="rollbackDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="warning" :loading="rollbackLoading" @click="confirmRollback">
          {{ t('configCenter.dictionary.detail.confirmRollback') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, View, RefreshLeft, Document, User, Warning } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { dictionaryApi } from '@/api/config-center/dictionary'
import type { DictionaryVersion, DictionaryStatus } from '@/api/config-center/dictionary/types'

const { t } = useI18n()

// Props
interface Props {
  dictionaryCode: string
  currentVersion?: string
}

const props = defineProps<Props>()

// Emits
const emit = defineEmits<{
  (e: 'rollback', version: DictionaryVersion): void
}>()

// State
const loading = ref(false)
const versions = ref<DictionaryVersion[]>([])
const rollbackDialogVisible = ref(false)
const rollbackLoading = ref(false)
const rollbackVersion = ref<DictionaryVersion | null>(null)
const rollbackReason = ref('')

// Pagination
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// Mock data
const mockVersions: DictionaryVersion[] = [
  {
    id: 1,
    dictionaryCode: 'icd10',
    version: 'v2019',
    status: 'PUBLISHED',
    changeLog: 'ICD-10 2019版本发布，包含最新的疾病分类编码',
    entryCount: 3200,
    publishedAt: '2019-01-15 10:30:00',
    publishedBy: 'admin',
    createdAt: '2019-01-10 09:00:00'
  },
  {
    id: 2,
    dictionaryCode: 'icd10',
    version: 'v2018',
    status: 'PUBLISHED',
    changeLog: 'ICD-10 2018版本更新',
    entryCount: 3100,
    publishedAt: '2018-01-20 14:00:00',
    publishedBy: 'admin',
    createdAt: '2018-01-15 09:00:00'
  },
  {
    id: 3,
    dictionaryCode: 'icd10',
    version: 'v2017',
    status: 'DEPRECATED',
    changeLog: '历史版本',
    entryCount: 3000,
    publishedAt: '2017-02-01 09:00:00',
    publishedBy: 'admin',
    createdAt: '2017-01-20 09:00:00'
  },
  {
    id: 4,
    dictionaryCode: 'icd10',
    version: 'v1.0.0',
    status: 'DEPRECATED',
    changeLog: '初始版本',
    entryCount: 2800,
    publishedAt: '2016-06-01 10:00:00',
    publishedBy: 'admin',
    createdAt: '2016-05-15 09:00:00'
  }
]

// Lifecycle
onMounted(() => {
  fetchVersions()
})

// Methods
const fetchVersions = async () => {
  loading.value = true
  try {
    try {
      const result = await dictionaryApi.getVersions(props.dictionaryCode, {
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

const handleRefresh = () => {
  fetchVersions()
}

const handlePageChange = (page: number) => {
  pagination.pageNum = page
  fetchVersions()
}

const handleViewSnapshot = (version: DictionaryVersion) => {
  if (version.snapshotUrl) {
    window.open(version.snapshotUrl, '_blank')
  } else {
    ElMessage.info(t('configCenter.dictionary.detail.snapshotNotAvailable'))
  }
}

const handleRollback = (version: DictionaryVersion) => {
  rollbackVersion.value = version
  rollbackReason.value = ''
  rollbackDialogVisible.value = true
}

const confirmRollback = async () => {
  if (!rollbackVersion.value) return

  if (!rollbackReason.value.trim()) {
    ElMessage.warning(t('configCenter.dictionary.detail.rollbackReasonRequired'))
    return
  }

  rollbackLoading.value = true
  try {
    // In real implementation, call API to rollback
    // await dictionaryApi.rollback(props.dictionaryCode, rollbackVersion.value.version, rollbackReason.value)

    // Mock rollback
    await new Promise(resolve => setTimeout(resolve, 1000))

    ElMessage.success(t('configCenter.dictionary.detail.rollbackSuccess'))
    rollbackDialogVisible.value = false
    emit('rollback', rollbackVersion.value)
    fetchVersions()
  } catch (error) {
    console.error('Failed to rollback:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    rollbackLoading.value = false
  }
}

const isCurrentVersion = (version: DictionaryVersion): boolean => {
  return version.version === props.currentVersion
}

const getTimelineType = (status: DictionaryStatus): 'primary' | 'success' | 'warning' | 'info' | 'danger' => {
  const types: Record<DictionaryStatus, 'primary' | 'success' | 'warning' | 'info' | 'danger'> = {
    PUBLISHED: 'success',
    DRAFT: 'warning',
    DEPRECATED: 'info'
  }
  return types[status] || 'info'
}

const getStatusTagType = (status: DictionaryStatus): 'success' | 'warning' | 'info' => {
  const types: Record<DictionaryStatus, 'success' | 'warning' | 'info'> = {
    PUBLISHED: 'success',
    DRAFT: 'warning',
    DEPRECATED: 'info'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status: DictionaryStatus): string => {
  return t(`configCenter.dictionary.status.${status.toLowerCase() as 'draft' | 'published' | 'deprecated'}`)
}

const formatDate = (dateStr: string): string => {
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
  refresh: fetchVersions
})
</script>

<style scoped>
.version-history {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.history-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.timeline-container {
  min-height: 200px;
}

.version-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  transition: all 0.3s;
}

.version-card:hover {
  background: #f0f2f5;
}

.version-card.is-current {
  background: #ecf5ff;
  border: 1px solid #409eff;
}

.version-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.version-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.version-number {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.version-actions {
  display: flex;
  gap: 8px;
}

.version-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #606266;
}

.version-changelog {
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.changelog-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.changelog-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.rollback-content {
  text-align: center;
}

.warning-icon {
  font-size: 48px;
  color: #e6a23c;
  margin-bottom: 16px;
}

.rollback-content p {
  color: #606266;
  margin-bottom: 16px;
}
</style>
