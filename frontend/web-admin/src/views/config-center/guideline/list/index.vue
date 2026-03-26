<template>
  <div class="guideline-list">
    <!-- Page Header -->
    <div class="page-header">
      <h1>{{ t('configCenter.guideline.title') }}</h1>
      <p class="subtitle">{{ t('configCenter.guideline.subtitle') }}</p>
    </div>

    <!-- Statistics Cards -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon total-icon">
          <el-icon><Reading /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">{{ t('configCenter.guideline.stats.total') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon clinical-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.clinicalGuideline }}</div>
          <div class="stat-label">{{ t('configCenter.guideline.stats.clinicalGuideline') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon operation-icon">
          <el-icon><Notebook /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.operationManual }}</div>
          <div class="stat-label">{{ t('configCenter.guideline.stats.operationManual') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon policy-icon">
          <el-icon><Tickets /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.policy }}</div>
          <div class="stat-label">{{ t('configCenter.guideline.stats.policy') }}</div>
        </div>
      </div>
    </div>

    <!-- Content Card -->
    <div class="content-card">
      <!-- Type Tabs -->
      <div class="type-tabs">
        <el-radio-group v-model="activeType" @change="handleTypeChange">
          <el-radio-button value="">{{ t('common.all') }}</el-radio-button>
          <el-radio-button value="CLINICAL_GUIDELINE">{{ t('configCenter.guideline.types.clinicalGuideline') }}</el-radio-button>
          <el-radio-button value="OPERATION_MANUAL">{{ t('configCenter.guideline.types.operationManual') }}</el-radio-button>
          <el-radio-button value="POLICY">{{ t('configCenter.guideline.types.policy') }}</el-radio-button>
        </el-radio-group>
      </div>

      <!-- Toolbar -->
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            :placeholder="t('configCenter.guideline.searchPlaceholder')"
            prefix-icon="Search"
            clearable
            style="width: 300px"
            @keyup.enter="handleSearch"
          />
          <el-select
            v-model="filterStatus"
            :placeholder="t('common.status')"
            clearable
            style="width: 150px; margin-left: 12px"
            @change="handleSearch"
          >
            <el-option :label="t('common.all')" value="" />
            <el-option :label="t('configCenter.guideline.status.draft')" value="DRAFT" />
            <el-option :label="t('configCenter.guideline.status.reviewing')" value="REVIEWING" />
            <el-option :label="t('configCenter.guideline.status.published')" value="PUBLISHED" />
            <el-option :label="t('configCenter.guideline.status.archived')" value="ARCHIVED" />
          </el-select>
          <el-button type="primary" style="margin-left: 12px" @click="handleSearch">
            {{ t('common.search') }}
          </el-button>
          <el-button @click="handleReset">
            {{ t('common.reset') }}
          </el-button>
        </div>
        <div class="action-area">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            {{ t('configCenter.guideline.actions.add') }}
          </el-button>
        </div>
      </div>

      <!-- Data Table -->
      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        border
        row-key="id"
      >
        <el-table-column prop="title" :label="t('configCenter.guideline.fields.title')" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <el-link type="primary" @click="handleView(row)">{{ row.title }}</el-link>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" :label="t('configCenter.guideline.fields.type')" width="140">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" :label="t('configCenter.guideline.fields.category')" width="150">
          <template #default="{ row }">
            <span>{{ row.category || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="currentVersion" :label="t('configCenter.guideline.fields.version')" width="100" align="center">
          <template #default="{ row }">
            <span v-if="row.currentVersion" class="version-badge">{{ row.currentVersion }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="t('common.status')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" :label="t('common.updateTime')" width="180">
          <template #default="{ row }">
            {{ formatDate(row.updatedAt) }}
          </template>
        </el-table-column>
        <el-table-column :label="t('common.operation')" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              {{ t('common.view') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              {{ t('common.edit') }}
            </el-button>
            <el-button
              v-if="row.status === 'DRAFT'"
              type="warning"
              link
              size="small"
              @click="handleSubmitReview(row)"
            >
              {{ t('configCenter.guideline.actions.submitReview') }}
            </el-button>
            <el-button
              v-if="row.status === 'REVIEWING'"
              type="success"
              link
              size="small"
              @click="handlePublish(row)"
            >
              {{ t('configCenter.guideline.actions.publish') }}
            </el-button>
            <el-button
              v-if="row.status === 'PUBLISHED'"
              type="info"
              link
              size="small"
              @click="handleArchive(row)"
            >
              {{ t('configCenter.guideline.actions.archive') }}
            </el-button>
            <el-button
              v-if="row.status === 'DRAFT'"
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
            >
              {{ t('common.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Reading, Document, Notebook, Tickets, Plus } from '@element-plus/icons-vue'
import { guidelineApi } from '@/api/config-center/guideline'
import type { GuidelineDocument, GuidelineType, GuidelineStatus } from '@/api/config-center/guideline/types'

const { t } = useI18n()
const router = useRouter()

// State
const loading = ref(false)
const tableData = ref<GuidelineDocument[]>([])
const searchKeyword = ref('')
const filterStatus = ref<GuidelineStatus | ''>('')
const activeType = ref<GuidelineType | ''>('')

// Pagination
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// Statistics
const stats = reactive({
  total: 0,
  clinicalGuideline: 0,
  operationManual: 0,
  policy: 0
})

// Mock data for development
const mockGuidelines: GuidelineDocument[] = [
  {
    id: 1,
    title: '高血压防治指南（2018年修订版）',
    type: 'CLINICAL_GUIDELINE',
    category: '心血管疾病',
    subCategory: '高血压',
    relatedDiseases: ['高血压'],
    currentVersion: 'v2.0.0',
    status: 'PUBLISHED',
    author: '张医生',
    publishedAt: '2024-01-15 10:00:00',
    createdAt: '2024-01-01 09:00:00',
    updatedAt: '2024-01-15 10:00:00'
  },
  {
    id: 2,
    title: '糖尿病诊疗规范',
    type: 'CLINICAL_GUIDELINE',
    category: '内分泌疾病',
    subCategory: '糖尿病',
    relatedDiseases: ['糖尿病'],
    currentVersion: 'v1.5.0',
    status: 'PUBLISHED',
    author: '李医生',
    publishedAt: '2024-02-20 14:30:00',
    createdAt: '2024-02-01 10:00:00',
    updatedAt: '2024-02-20 14:30:00'
  },
  {
    id: 3,
    title: 'COPD慢阻肺管理指南',
    type: 'CLINICAL_GUIDELINE',
    category: '呼吸系统疾病',
    subCategory: '慢阻肺',
    relatedDiseases: ['COPD', '慢性支气管炎'],
    currentVersion: 'v1.0.0',
    status: 'REVIEWING',
    author: '王医生',
    reviewer: '刘主任',
    createdAt: '2024-03-01 09:00:00',
    updatedAt: '2024-03-10 16:00:00'
  },
  {
    id: 4,
    title: '患者随访操作手册',
    type: 'OPERATION_MANUAL',
    category: '患者管理',
    subCategory: '随访',
    relatedDiseases: [],
    currentVersion: 'v1.2.0',
    status: 'PUBLISHED',
    author: '管理员',
    publishedAt: '2024-02-15 09:00:00',
    createdAt: '2024-02-01 10:00:00',
    updatedAt: '2024-02-15 09:00:00'
  },
  {
    id: 5,
    title: '健康档案管理规范',
    type: 'OPERATION_MANUAL',
    category: '档案管理',
    subCategory: '健康档案',
    relatedDiseases: [],
    status: 'DRAFT',
    author: '管理员',
    createdAt: '2024-03-05 10:00:00',
    updatedAt: '2024-03-05 10:00:00'
  },
  {
    id: 6,
    title: '慢性病管理政策文件',
    type: 'POLICY',
    category: '慢性病管理',
    subCategory: '政策',
    relatedDiseases: ['高血压', '糖尿病', 'COPD'],
    currentVersion: 'v3.0.0',
    status: 'PUBLISHED',
    author: '卫健委',
    publishedAt: '2024-01-01 00:00:00',
    createdAt: '2024-01-01 00:00:00',
    updatedAt: '2024-01-01 00:00:00'
  },
  {
    id: 7,
    title: '家庭医生签约服务规范',
    type: 'POLICY',
    category: '服务规范',
    subCategory: '家庭医生',
    relatedDiseases: [],
    currentVersion: 'v1.0.0',
    status: 'ARCHIVED',
    author: '卫健委',
    publishedAt: '2023-06-01 00:00:00',
    createdAt: '2023-06-01 00:00:00',
    updatedAt: '2023-12-01 00:00:00'
  }
]

// Lifecycle
onMounted(() => {
  fetchData()
  fetchStats()
})

// Methods
const fetchData = async () => {
  loading.value = true
  try {
    // Try to fetch from API, fallback to mock data
    try {
      const result = await guidelineApi.getList({
        keyword: searchKeyword.value || undefined,
        status: filterStatus.value || undefined,
        type: activeType.value || undefined,
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize
      })
      tableData.value = result.list
      pagination.total = result.total
    } catch {
      // Use mock data when API is not available
      console.log('API not available, using mock data')
      let filteredData = [...mockGuidelines]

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
    }
  } catch (error) {
    console.error('Failed to fetch data:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    // Calculate stats from mock data
    stats.total = mockGuidelines.length
    stats.clinicalGuideline = mockGuidelines.filter(g => g.type === 'CLINICAL_GUIDELINE').length
    stats.operationManual = mockGuidelines.filter(g => g.type === 'OPERATION_MANUAL').length
    stats.policy = mockGuidelines.filter(g => g.type === 'POLICY').length
  } catch (error) {
    console.error('Failed to fetch stats:', error)
  }
}

const handleTypeChange = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchKeyword.value = ''
  filterStatus.value = ''
  activeType.value = ''
  pagination.pageNum = 1
  fetchData()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchData()
}

const handlePageChange = (page: number) => {
  pagination.pageNum = page
  fetchData()
}

const handleAdd = () => {
  router.push('/config-center/guideline/new/edit')
}

const handleView = (row: GuidelineDocument) => {
  router.push(`/config-center/guideline/${row.id}`)
}

const handleEdit = (row: GuidelineDocument) => {
  router.push(`/config-center/guideline/${row.id}/edit`)
}

const handleSubmitReview = async (row: GuidelineDocument) => {
  try {
    await ElMessageBox.confirm(
      t('configCenter.guideline.messages.submitReviewConfirm', { title: row.title }),
      t('common.confirm'),
      { type: 'warning' }
    )

    await guidelineApi.submitReview(row.id)
    ElMessage.success(t('configCenter.guideline.messages.submitReviewSuccess'))
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to submit review:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }
}

const handlePublish = async (row: GuidelineDocument) => {
  try {
    await ElMessageBox.confirm(
      t('configCenter.guideline.messages.publishConfirm', { title: row.title }),
      t('common.confirm'),
      { type: 'warning' }
    )

    await guidelineApi.publish(row.id)
    ElMessage.success(t('configCenter.guideline.messages.publishSuccess'))
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to publish:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }
}

const handleArchive = async (row: GuidelineDocument) => {
  try {
    await ElMessageBox.confirm(
      t('configCenter.guideline.messages.archiveConfirm', { title: row.title }),
      t('common.confirm'),
      { type: 'warning' }
    )

    await guidelineApi.archive(row.id)
    ElMessage.success(t('configCenter.guideline.messages.archiveSuccess'))
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to archive:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }
}

const handleDelete = async (row: GuidelineDocument) => {
  try {
    await ElMessageBox.confirm(
      t('configCenter.guideline.messages.deleteConfirm', { title: row.title }),
      t('common.confirm'),
      { type: 'warning' }
    )

    await guidelineApi.delete(row.id)
    ElMessage.success(t('configCenter.guideline.messages.deleteSuccess'))
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }
}

// Helper functions
const getTypeTagType = (type: GuidelineType): 'primary' | 'success' | 'warning' | 'info' => {
  const types: Record<GuidelineType, 'primary' | 'success' | 'warning' | 'info'> = {
    CLINICAL_GUIDELINE: 'primary',
    OPERATION_MANUAL: 'success',
    POLICY: 'warning'
  }
  return types[type] || 'info'
}

const getTypeLabel = (type: GuidelineType): string => {
  const labels: Record<GuidelineType, string> = {
    CLINICAL_GUIDELINE: t('configCenter.guideline.types.clinicalGuideline'),
    OPERATION_MANUAL: t('configCenter.guideline.types.operationManual'),
    POLICY: t('configCenter.guideline.types.policy')
  }
  return labels[type] || type
}

const getStatusTagType = (status: GuidelineStatus): 'success' | 'warning' | 'info' | 'danger' => {
  const types: Record<GuidelineStatus, 'success' | 'warning' | 'info' | 'danger'> = {
    PUBLISHED: 'success',
    DRAFT: 'info',
    REVIEWING: 'warning',
    ARCHIVED: 'info'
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
.guideline-list {
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.page-header .subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
  color: #fff;
}

.stat-icon.total-icon {
  background: #ecf5ff;
  color: #409eff;
}

.stat-icon.clinical-icon {
  background: #fef0f0;
  color: #f56c6c;
}

.stat-icon.operation-icon {
  background: #f0f9eb;
  color: #67c23a;
}

.stat-icon.policy-icon {
  background: #fdf6ec;
  color: #e6a23c;
}

.stat-content .stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  line-height: 1.2;
}

.stat-content .stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.content-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.type-tabs {
  margin-bottom: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-area {
  display: flex;
  align-items: center;
}

.action-area {
  display: flex;
  gap: 8px;
}

.title-cell .el-link {
  font-weight: 500;
}

.version-badge {
  display: inline-block;
  padding: 2px 8px;
  background: #f3f4f6;
  border-radius: 4px;
  font-size: 12px;
  color: #6b7280;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }

  .toolbar {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .search-area {
    flex-wrap: wrap;
  }

  .action-area {
    justify-content: flex-end;
  }
}
</style>
