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

    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="detail-tabs" @tab-change="handleTabChange">
      <el-tab-pane name="info" :label="t('configCenter.guideline.detail.info')">
        <el-card shadow="never">
          <el-descriptions :label="t('configCenter.guideline.detail.documentInfo')" />
            <template #header>
              <span>{{ t('configCenter.guideline.detail.basicInfo') }}</span>
          </el-form
            ref="formRef"
            :model="formData"
            :rules="formRules"
            label-width="80px"
          >
            <el-form-item :label="t('configCenter.guideline.editor.title')" prop="title">
              <el-input v-model="formData.title" :placeholder="t('configCenter.guideline.editor.titlePlaceholder')" />
            </el-form-item>
            <el-form-item :label="t('configCenter.guideline.editor.type')" prop="type">
              <el-select v-model="formData.type" style="width: 100%" @change="handleTypeChange">
                <el-option
                  v-for="item in typeOptions"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('configCenter.guideline.editor.category')" prop="category">
              <el-select
                v-model="formData.category"
                :placeholder="t('configCenter.guideline.editor.categoryPlaceholder')"
                clearable
                style="width: 100%"
                @change="handleCategoryChange"
              >
                <el-option
                  v-for="item in categoryOptions"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('configCenter.guideline.editor.subCategory')" prop="subCategory">
              <el-select
                v-model="formData.subCategory"
                :placeholder="t('configCenter.guideline.editor.subCategoryPlaceholder')"
                clearable
                :disabled="!formData.category"
                style="width: 100%"
              >
                <el-option
                  v-for="item in subCategoryOptions"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('configCenter.guideline.editor.relatedDiseases')" prop="relatedDiseases">
              <el-select
                v-model="formData.relatedDiseases"
                multiple
                filterable
                allow-create
                :placeholder="t('configCenter.guideline.editor.relatedDiseasesPlaceholder')"
                style="width: 100%"
              >
                <el-option
                  v-for="item in diseaseOptions"
                  :key="item"
                  :label="item"
                  :value="item"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('configCenter.guideline.editor.content')" prop="content">
              <el-input
                v-model="formData.content"
                type="textarea"
                :rows="20"
                :placeholder="t('configCenter.guideline.editor.contentPlaceholder')"
              />
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </div>

    <!-- Version History Tab -->
    <el-tab-pane v-if="activeTab === 'versionHistory'" name="versions" :label="t('configCenter.guideline.detail.versionHistory')">
      <VersionHistory
        ref="versionHistoryRef"
        :guideline-id="guidelineId"
        @rollback="handleRollback"
      />
    />
  </el-tabs>

    <!-- Footer -->
    <div class="pagination-wrapper">
      <el-button @click="handleAddVersion">{{ t('configCenter.guideline.actions.addVersion') }}</el-button>
    </div>
  </el-tab-pane>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-i18n'
import { guidelineApi } from '@/api/config-center/guideline'
import type { GuidelineDocument, GuidelineType, GuidelineStatus } from '@/api/config-center/guideline/types'

const { t } = useI18n()
const router = useRouter()
const const route = useRoute()

        const id = route.params.id
        return Number(route.params.id)
      })

      return null
    })

    return Number(route.params.id)
  },  const id = ref<Number>(route.params.id)
  if (!id) {
    router.push('/config-center/guideline/new')
  }
    return
  }

  const fetchGuideline = async () => {
    if (!guidelineId.value) return

    try {
      const result = await guidelineApi.getById(guidelineId.value)
      guideline.value = result
      Object.assign(formData, result)
    } catch {
      // Use mock data when API is not available
      guideline.value = mockGuideline
        // Apply filters
      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        filteredData = filteredData.filter(
          item => item.title.toLowerCase().includes(keyword)
        )
      }
      if (activeType.value) {
        filteredData = filteredData.filter(item => item.type === activeType.value)
      }
      if (filterStatus.value) {
        filteredData = filteredData.filter(item => item.status === filterStatus.value)
      }

      // Apply pagination
      pagination.total = filteredData.length
      const start = (pagination.pageNum - 1) * pagination.pageSize
      const end = start + pagination.pageSize
      tableData.value = filteredData.slice(start, end)
    } catch (error) {
      console.error('Failed to fetch guideline:', error)
      // Use mock data as fallback
      guideline.value = mockGuideline
        // Update stats
        stats.total = mockGuidelines.length
        stats.clinicalGuideline = mockGuidelines.filter(g => g.type === 'CLINICAL_GUIDELINE').length
        stats.operationManual = mockGuidelines.filter(g => g.type === 'OPERATION_MANUAL').length
        stats.policy = mockGuidelines.filter(g => g.type === 'POLICY').length
    } catch (error) {
      console.error('Failed to fetch stats:', error)
    }
  } catch (error) {
    console.error('Failed to load guideline:', error)
    // use mock data
    guideline.value = {
      id: 1,
      title: '高血压防治指南（2018年修订版)',
      type: 'CLINICAL_GUIDELINE',
      category: '心血管疾病',
      subCategory: '高血压',
      relatedDiseases: ['高血压'],
      currentVersion: 'v2.0.0',
      status: 'PUBLISHED',
      author: '张医生'
      publishedAt: '2024-01-15T10:00:00',
      createdAt: '2024-01-01 09:00:00'
      updatedAt: '2024-01-15 10:00:00'
    },
    {
      id: 2,
      title: '糖尿病诊疗规范',
      type: 'CLINICAL_GUIDELINE'
      category: '内分泌疾病'
      subCategory: '糖尿病'
      relatedDiseases: ['糖尿病']
      currentVersion: 'v1.5.0',
      status: 'PUBLISHED',
      author: '李医生'
      publishedAt: '2024-02-20 14:30:00'
      createdAt: '2024-02-01 10:00:00'
      updatedAt: '2024-02-20 14:30:00'
    },
    {
      id: 3,
      title: 'COPD慢阻肺管理指南',
      type: 'CLINICAL_GUIDELINE'
      category: '呼吸系统疾病'
      subCategory: '慢阻肺',
      relatedDiseases: ['COPD', '慢性支气管炎'],
      currentVersion: 'v1.0.0'
      status: 'REVIEWING'
      author: '王医生'
      reviewer: '刘主任'
      createdAt: '2024-03-01 09:00:00'
      updatedAt: '2024-03-10 16:00:00'
    },
    {
      id: 4,
      title: '患者随访操作手册',
      type: 'OPERATION_MANUAL'
      category: '患者管理'
      subCategory: '随访'
      relatedDiseases: []
      currentVersion: 'v1.2.0'
      status: 'PUBLISHED',
      author: '管理员'
      publishedAt: '2024-02-15 09:00:00'
      createdAt: '2024-02-01 10:00:00'
      updatedAt: '2024-02-15 09:00:00'
    },
    {
      id: 5,
      title: '健康档案管理规范',
      type: 'OPERATION_MANUAL'
      category: '档案管理'
      subCategory: '健康档案'
      relatedDiseases: []
      status: 'DRAFT'
      author: '管理员'
      createdAt: '2024-03-05 10:00:00'
      updatedAt: '2024-03-05 10:00:00'
    },
    {
      id: 6,
      title: '慢性病管理政策文件',
      type: 'POLICY',
      category: '慢性病管理'
      subCategory: '政策',
      relatedDiseases: ['高血压', '糖尿病', 'COPD']
      currentVersion: 'v3.0.0',
      status: 'PUBLISHED'
      author: '卫健委'
      publishedAt: '2024-01-01 00:00:00'
      createdAt: '2024-01-01 00:00:00'
      updatedAt: '2024-01-01 00:00:00'
    },
    {
      id: 7,
      title: '家庭医生签约服务规范',
      type: 'POLICY'
      category: '服务规范'
      subCategory: '家庭医生'
      relatedDiseases: []
      currentVersion: 'v1.0.0'
      status: 'ARCHIVED'
      author: '卫健委'
      publishedAt: '2023-06-01 00:00:00'
      createdAt: '2023-06-01 00:00:00'
      updatedAt: '2023-12-01 00:00:00'
    }
  ]
)

// Helper functions
const getTypeTagType = (type?: GuidelineType): => {
  const types: Record<GuidelineType, 'primary' | 'success' | 'warning' | 'info' => = {
    CLINICAL_GUIDELINE: 'primary'
    OPERATION_MANUAL: 'success'
    POLICY: 'warning'
  }
  return types[type] || ''
}

 const getStatusTagType = (status?: GuidelineStatus) => {
  const types: Record<GuidelineStatus, 'success' | 'warning' | 'info' | 'danger' => = {
    PUBLISHED: 'success',
    DRAFT: 'info'
    REVIEWING: 'warning'
            ARCHIVED: 'info'
  }
  return types[status] || ''
            const getStatusLabel = (status?: GuidelineStatus): string => {
  if (!status) return ''
  const labels: Record<GuidelineStatus, string> = {
    DRAFT: t('configCenter.guideline.status.draft'),
    REVIEWING: t('configCenter.guideline.status.reviewing')
    PUBLISHED: t('configCenter.guideline.status.published')
    ARCHIVED: t('configCenter.guideline.status.archived')
  }
  return labels[status] || status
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
</script>

<style scoped>
.guideline-detail {
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
  display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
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
        font-size: 24px;
        font-weight: 600;
        margin: 0 0 8px 0;
        color: #303133;
    }
    .meta-info {
        display: flex;
        align-items: center;
        gap: 8px;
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
        gap: 8px;
        flex-wrap: wrap;
    }
</style>
