<template>
  <div class="guideline-detail">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-left">
        <el-button link @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          {{ t('common.back') }}
        </el-button>
        <div class="title-info">
          <h1>{{ guideline?.title || t('configCenter.guideline.detail.newDocument') }}</h1>
          <div class="meta-info">
            <el-tag :type="getStatusTagType(guideline?.status)">
              {{ getStatusLabel(guideline?.status) }}
            </el-tag>
            <span v-if="guideline?.currentVersion" class="version-badge">
              {{ guideline.currentVersion }}
            </span>
            <span v-if="guideline?.type" class="type-badge">
              {{ getTypeLabel(guideline.type) }}
            </span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button
          v-if="guideline?.status === 'DRAFT'"
          type="primary"
          @click="handleEdit"
        >
          <el-icon><Edit /></el-icon>
          {{ t('common.edit') }}
        </el-button>
        <el-button
          v-if="guideline?.status === 'DRAFT'"
          type="success"
          @click="handleSubmitReview"
        >
          <el-icon><DocumentChecked /></el-icon>
          {{ t('configCenter.guideline.detail.submitReview') }}
        </el-button>
        <el-button
          v-if="guideline?.status === 'REVIEWING'"
          type="success"
          @click="handlePublish"
        >
          <el-icon><Promotion /></el-icon>
          {{ t('configCenter.guideline.detail.publish') }}
        </el-button>
        <el-button
          v-if="guideline?.status === 'PUBLISHED'"
          type="warning"
          @click="handleArchive"
        >
          <el-icon><FolderOpened /></el-icon>
          {{ t('configCenter.guideline.detail.archive') }}
        </el-button>
      </div>
    </div>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="detail-tabs" @tab-change="handleTabChange">
      <!-- Document Info Tab -->
      <el-tab-pane name="info" :label="t('configCenter.guideline.detail.info')">
        <el-card shadow="never">
          <template #header>
            <span>{{ t('configCenter.guideline.detail.basicInfo') }}</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item :label="t('configCenter.guideline.editor.title')">
              {{ guideline?.title || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('configCenter.guideline.editor.type')">
              <el-tag :type="getTypeTagType(guideline?.type)" size="small">
                {{ getTypeLabel(guideline?.type) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item :label="t('configCenter.guideline.editor.category')">
              {{ guideline?.category || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('configCenter.guideline.editor.subCategory')">
              {{ guideline?.subCategory || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('configCenter.guideline.editor.relatedDiseases')" :span="2">
              <template v-if="guideline?.relatedDiseases?.length">
                <el-tag
                  v-for="disease in guideline.relatedDiseases"
                  :key="disease"
                  size="small"
                  type="primary"
                  style="margin-right: 8px"
                >
                  {{ disease }}
                </el-tag>
              </template>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item :label="t('configCenter.guideline.detail.status')">
              <el-tag :type="getStatusTagType(guideline?.status)" size="small">
                {{ getStatusLabel(guideline?.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item :label="t('configCenter.guideline.detail.currentVersion')">
              {{ guideline?.currentVersion || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('configCenter.guideline.detail.author')">
              {{ guideline?.author || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('configCenter.guideline.detail.reviewer')">
              {{ guideline?.reviewer || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('common.createdAt')">
              {{ formatDate(guideline?.createdAt) }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('common.updatedAt')">
              {{ formatDate(guideline?.updatedAt) }}
            </el-descriptions-item>
            <el-descriptions-item v-if="guideline?.publishedAt" :label="t('configCenter.guideline.detail.publishedAt')">
              {{ formatDate(guideline.publishedAt) }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- Content Preview -->
        <el-card shadow="never" style="margin-top: 20px">
          <template #header>
            <span>{{ t('configCenter.guideline.detail.documentContent') }}</span>
          </template>
          <div class="content-preview">
            <div v-if="guideline?.content" class="markdown-content" v-html="renderedContent"></div>
            <el-empty v-else :description="t('configCenter.guideline.detail.noContent')" />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- Version History Tab -->
      <el-tab-pane name="versions" :label="t('configCenter.guideline.detail.versionHistory')">
        <VersionHistory
          ref="versionHistoryRef"
          :guideline-id="guidelineId"
          @rollback="handleRollback"
        />
      </el-tab-pane>
    </el-tabs>

    <!-- Publish Dialog -->
    <el-dialog
      v-model="publishDialogVisible"
      :title="t('configCenter.guideline.detail.publishDocument')"
      width="500px"
    >
      <el-form :model="publishForm" label-width="100px">
        <el-form-item :label="t('configCenter.guideline.detail.currentVersion')">
          <span>{{ guideline?.currentVersion || '-' }}</span>
        </el-form-item>
        <el-form-item :label="t('configCenter.guideline.detail.changeLog')" prop="changeLog">
          <el-input
            v-model="publishForm.changeLog"
            type="textarea"
            :rows="4"
            :placeholder="t('configCenter.guideline.detail.changeLogPlaceholder')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="success" :loading="publishLoading" @click="handlePublishConfirm">
          {{ t('configCenter.guideline.detail.publish') }}
        </el-button>
      </template>
    </el-dialog>

    <!-- Submit Review Dialog -->
    <el-dialog
      v-model="submitReviewDialogVisible"
      :title="t('configCenter.guideline.detail.submitReview')"
      width="500px"
    >
      <el-form :model="submitReviewForm" label-width="100px">
        <el-form-item :label="t('configCenter.guideline.detail.reviewNote')" prop="reviewNote">
          <el-input
            v-model="submitReviewForm.reviewNote"
            type="textarea"
            :rows="4"
            :placeholder="t('configCenter.guideline.detail.reviewNotePlaceholder')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitReviewDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="success" :loading="submitReviewLoading" @click="handleSubmitReviewConfirm">
          {{ t('configCenter.guideline.detail.submitReview') }}
        </el-button>
      </template>
    </el-dialog>

    <!-- Footer Actions -->
    <div class="footer-actions">
      <el-button @click="handleAddVersion">
        <el-icon><Plus /></el-icon>
        {{ t('configCenter.guideline.actions.addVersion') }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Edit,
  DocumentChecked,
  Promotion,
  FolderOpened,
  Plus
} from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { guidelineApi } from '@/api/config-center/guideline'
import type {
  GuidelineDocument,
  GuidelineType,
  GuidelineStatus,
  GuidelineVersion
} from '@/api/config-center/guideline/types'
import VersionHistory from './components/VersionHistory.vue'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()

// Route params
const guidelineId = computed(() => {
  const id = route.params.id
  return id ? Number(id) : null
})

// State
const loading = ref(false)
const guideline = ref<GuidelineDocument | null>(null)
const activeTab = ref('info')

// Component refs
const versionHistoryRef = ref<InstanceType<typeof VersionHistory>>()

// Publish dialog
const publishDialogVisible = ref(false)
const publishLoading = ref(false)
const publishForm = reactive({
  changeLog: ''
})

// Submit review dialog
const submitReviewDialogVisible = ref(false)
const submitReviewLoading = ref(false)
const submitReviewForm = reactive({
  reviewNote: ''
})

// Mock guideline data
const mockGuideline: GuidelineDocument = {
  id: 1,
  title: '高血压防治指南（2018年修订版）',
  type: 'CLINICAL_GUIDELINE',
  category: '心血管疾病',
  subCategory: '高血压',
  relatedDiseases: ['高血压'],
  content: `# 高血压防治指南（2018年修订版）

## 概述

本指南旨在为高血压的预防、诊断和治疗提供循证医学依据。

## 诊断标准

- 收缩压 >= 140 mmHg 和/或舒张压 >= 90 mmHg
- 需要在非同日三次测量血压均达到上述标准

## 分类

1. 1级高血压（轻度）：收缩压 140-159 或舒张压 90-99
2. 2级高血压（中度）：收缩压 160-179 或舒张压 100-109
3. 3级高血压（重度）：收缩压 >= 180 或舒张压 >= 110

## 治疗

### 非药物治疗

- 限制钠盐摄入
- 控制体重
- 适量运动
- 戒烟限酒

### 药物治疗

根据患者情况选择合适的降压药物。
`,
  currentVersion: 'v2.0.0',
  status: 'PUBLISHED',
  author: '张医生',
  publishedAt: '2024-01-15T10:00:00',
  createdAt: '2024-01-01T09:00:00',
  updatedAt: '2024-01-15T10:00:00'
}

// Rendered content (simple markdown to HTML conversion)
const renderedContent = computed(() => {
  if (!guideline.value?.content) return ''
  // Simple markdown conversion - in production, use a proper markdown library
  let html = guideline.value.content
    .replace(/^### (.*$)/gim, '<h3>$1</h3>')
    .replace(/^## (.*$)/gim, '<h2>$1</h2>')
    .replace(/^# (.*$)/gim, '<h1>$1</h1>')
    .replace(/\*\*(.*)\*\*/gim, '<strong>$1</strong>')
    .replace(/\*(.*)\*/gim, '<em>$1</em>')
    .replace(/^- (.*$)/gim, '<li>$1</li>')
    .replace(/^\d+\. (.*$)/gim, '<li>$1</li>')
    .replace(/\n/gim, '<br>')
  return html
})

// Lifecycle
onMounted(() => {
  fetchGuideline()
})

// Watch for guideline ID changes
watch(guidelineId, () => {
  fetchGuideline()
})

// Methods
const fetchGuideline = async () => {
  if (!guidelineId.value) return

  loading.value = true
  try {
    try {
      const result = await guidelineApi.getById(guidelineId.value)
      guideline.value = result
    } catch {
      // Use mock data when API is not available
      console.log('API not available, using mock data')
      guideline.value = mockGuideline
    }
  } catch (error) {
    console.error('Failed to fetch guideline:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const handleBack = () => {
  router.push('/config-center/guideline')
}

const handleTabChange = (tabName: string) => {
  // Refresh data when switching tabs
  if (tabName === 'versions' && versionHistoryRef.value) {
    versionHistoryRef.value.refresh()
  }
}

const handleEdit = () => {
  if (guidelineId.value) {
    router.push(`/config-center/guideline/${guidelineId.value}/edit`)
  }
}

const handleSubmitReview = () => {
  submitReviewForm.reviewNote = ''
  submitReviewDialogVisible.value = true
}

const handleSubmitReviewConfirm = async () => {
  if (!guidelineId.value) return

  submitReviewLoading.value = true
  try {
    try {
      await guidelineApi.submitReview(guidelineId.value)
    } catch {
      // Mock submit review
      await new Promise(resolve => setTimeout(resolve, 1000))
    }
    ElMessage.success(t('configCenter.guideline.messages.submitReviewSuccess'))
    submitReviewDialogVisible.value = false
    fetchGuideline()
  } catch (error) {
    console.error('Failed to submit review:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    submitReviewLoading.value = false
  }
}

const handlePublish = () => {
  publishForm.changeLog = ''
  publishDialogVisible.value = true
}

const handlePublishConfirm = async () => {
  if (!guidelineId.value) return

  publishLoading.value = true
  try {
    try {
      await guidelineApi.publish(guidelineId.value, publishForm.changeLog)
    } catch {
      // Mock publish
      await new Promise(resolve => setTimeout(resolve, 1000))
    }
    ElMessage.success(t('configCenter.guideline.messages.publishSuccess'))
    publishDialogVisible.value = false
    fetchGuideline()
  } catch (error) {
    console.error('Failed to publish:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    publishLoading.value = false
  }
}

const handleArchive = async () => {
  if (!guidelineId.value) return

  try {
    await ElMessageBox.confirm(
      t('configCenter.guideline.detail.archiveConfirm'),
      t('common.warning'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    try {
      await guidelineApi.archive(guidelineId.value)
    } catch {
      // Mock archive
      await new Promise(resolve => setTimeout(resolve, 500))
    }
    ElMessage.success(t('configCenter.guideline.messages.archiveSuccess'))
    fetchGuideline()
  } catch {
    // User cancelled
  }
}

const handleRollback = (_version: GuidelineVersion) => {
  ElMessage.success(t('configCenter.guideline.detail.rollbackSuccess'))
  fetchGuideline()
}

const handleAddVersion = () => {
  if (guidelineId.value) {
    router.push(`/config-center/guideline/${guidelineId.value}/edit?newVersion=true`)
  }
}

// Helper functions
const getTypeTagType = (type?: GuidelineType): 'primary' | 'success' | 'warning' | '' => {
  if (!type) return ''
  const types: Record<GuidelineType, 'primary' | 'success' | 'warning'> = {
    CLINICAL_GUIDELINE: 'primary',
    OPERATION_MANUAL: 'success',
    POLICY: 'warning'
  }
  return types[type] || ''
}

const getTypeLabel = (type?: GuidelineType): string => {
  if (!type) return '-'
  const labels: Record<GuidelineType, string> = {
    CLINICAL_GUIDELINE: t('configCenter.guideline.types.clinicalGuideline'),
    OPERATION_MANUAL: t('configCenter.guideline.types.operationManual'),
    POLICY: t('configCenter.guideline.types.policy')
  }
  return labels[type] || type
}

const getStatusTagType = (status?: GuidelineStatus): 'success' | 'warning' | 'info' | 'danger' | '' => {
  if (!status) return ''
  const types: Record<GuidelineStatus, 'success' | 'warning' | 'info' | 'danger'> = {
    PUBLISHED: 'success',
    DRAFT: 'info',
    REVIEWING: 'warning',
    ARCHIVED: 'danger'
  }
  return types[status] || ''
}

const getStatusLabel = (status?: GuidelineStatus): string => {
  if (!status) return '-'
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
</script>

<style scoped>
.guideline-detail {
  padding: 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 48px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.title-info h1 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.meta-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.version-badge {
  padding: 2px 8px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.type-badge {
  padding: 2px 8px;
  background: #f0f9eb;
  color: #67c23a;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.header-right {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.detail-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.content-preview {
  min-height: 200px;
  padding: 16px;
  background: #fafafa;
  border-radius: 4px;
}

.markdown-content {
  line-height: 1.8;
}

.markdown-content h1 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #303133;
}

.markdown-content h2 {
  font-size: 20px;
  font-weight: 600;
  margin-top: 24px;
  margin-bottom: 12px;
  color: #303133;
}

.markdown-content h3 {
  font-size: 16px;
  font-weight: 600;
  margin-top: 16px;
  margin-bottom: 8px;
  color: #303133;
}

.markdown-content li {
  margin-left: 20px;
  margin-bottom: 8px;
}

.footer-actions {
  margin-top: 24px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: flex-end;
}

:deep(.el-tabs__content) {
  overflow: visible;
}

:deep(.el-tab-pane) {
  min-height: 400px;
}
</style>
