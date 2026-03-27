<template>
  <div class="guideline-editor">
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
          v-if="guideline?.status === 'REVIEWING'"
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
      </div>
    </div>

    <!-- Editor Section -->
    <div class="editor-section">
      <el-empty v-if="!guideline" description="Loading..." />
      <div v-else class="editor-content">
        <el-input
          v-model="editorContent"
          type="textarea"
          :rows="20"
          :placeholder="t('configCenter.guideline.editor.contentPlaceholder')"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ArrowLeft, Edit, DocumentChecked, Promotion } from '@element-plus/icons-vue'
import { guidelineApi } from '@/api/config-center'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

const guideline = ref<any>(null)
const editorContent = ref('')

const getStatusTagType = (status?: string): 'info' | 'warning' | 'success' | 'danger' => {
  const types: Record<string, 'info' | 'warning' | 'success' | 'danger'> = {
    DRAFT: 'info',
    REVIEWING: 'warning',
    PUBLISHED: 'success',
    ARCHIVED: 'danger'
  }
  return types[status || 'DRAFT'] || 'info'
}

const getStatusLabel = (status?: string): string => {
  const labels: Record<string, string> = {
    DRAFT: t('configCenter.guideline.status.draft'),
    REVIEWING: t('configCenter.guideline.status.reviewing'),
    PUBLISHED: t('configCenter.guideline.status.published'),
    ARCHIVED: t('configCenter.guideline.status.archived')
  }
  return labels[status || 'DRAFT'] || status || ''
}

const handleBack = () => {
  router.push('/config-center/guideline')
}

const handleEdit = () => {
  const id = route.params.id
  if (id) {
    router.push(`/config-center/guideline/${id}/edit`)
  }
}

const handleSubmitReview = async () => {
  // TODO: Implement submit review logic
}

const handlePublish = async () => {
  // TODO: Implement publish logic
}

const loadGuideline = async () => {
  const id = route.params.id as string
  if (id && id !== 'new') {
    try {
      const response = await guidelineApi.getDetail(id)
      guideline.value = response
      editorContent.value = response.content || ''
    } catch (error) {
      console.error('Failed to load guideline:', error)
    }
  }
}

onMounted(() => {
  loadGuideline()
})
</script>

<style scoped>
.guideline-editor {
  padding: 24px;
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-info {
  flex: 1;
}

.title-info h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.meta-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}

.version-badge {
  display: inline-block;
  padding: 2px 8px;
  background: #f3f4f6;
  border-radius: 4px;
  font-size: 12px;
  color: #6b7280;
}

.header-right {
  display: flex;
  gap: 12px;
}

.editor-section {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.editor-content {
  height: 100%;
}
</style>
