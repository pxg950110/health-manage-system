<template>
  <div class="dictionary-list">
    <!-- Page Header -->
    <div class="page-header">
      <h1>{{ t('configCenter.dictionary.title') }}</h1>
      <p class="subtitle">{{ t('configCenter.dictionary.subtitle') }}</p>
    </div>

    <!-- Statistics Cards -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon total-icon">
          <el-icon><Folder /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">{{ t('configCenter.dictionary.stats.total') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon standard-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.standard }}</div>
          <div class="stat-label">{{ t('configCenter.dictionary.stats.standard') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon business-icon">
          <el-icon><Briefcase /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.business }}</div>
          <div class="stat-label">{{ t('configCenter.dictionary.stats.business') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon disease-icon">
          <el-icon><FirstAidKit /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.disease }}</div>
          <div class="stat-label">{{ t('configCenter.dictionary.stats.disease') }}</div>
        </div>
      </div>
    </div>

    <!-- Content Card -->
    <div class="content-card">
      <!-- Category Tabs -->
      <div class="category-tabs">
        <el-radio-group v-model="activeCategory" @change="handleCategoryChange">
          <el-radio-button value="">{{ t('common.all') }}</el-radio-button>
          <el-radio-button value="STANDARD">{{ t('configCenter.dictionary.types.standard') }}</el-radio-button>
          <el-radio-button value="BUSINESS">{{ t('configCenter.dictionary.types.business') }}</el-radio-button>
          <el-radio-button value="DISEASE">{{ t('configCenter.dictionary.types.disease') }}</el-radio-button>
          <el-radio-button value="CUSTOM">{{ t('configCenter.dictionary.types.custom') }}</el-radio-button>
        </el-radio-group>
      </div>

      <!-- Toolbar -->
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            :placeholder="t('configCenter.dictionary.searchPlaceholder')"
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
            <el-option :label="t('configCenter.dictionary.status.draft')" value="DRAFT" />
            <el-option :label="t('configCenter.dictionary.status.published')" value="PUBLISHED" />
            <el-option :label="t('configCenter.dictionary.status.deprecated')" value="DEPRECATED" />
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
            {{ t('configCenter.dictionary.actions.add') }}
          </el-button>
          <el-button @click="handleImport">
            <el-icon><Upload /></el-icon>
            {{ t('common.import') }}
          </el-button>
          <el-button @click="handleExport">
            <el-icon><Download /></el-icon>
            {{ t('common.export') }}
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
        <el-table-column prop="name" :label="t('configCenter.dictionary.fields.name')" min-width="180">
          <template #default="{ row }">
            <div class="dict-name">
              <span>{{ row.name }}</span>
              <el-tag v-if="row.isSystem" type="info" size="small" style="margin-left: 8px">
                {{ t('configCenter.dictionary.fields.system') }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="code" :label="t('configCenter.dictionary.fields.code')" width="150" />
        <el-table-column prop="type" :label="t('configCenter.dictionary.fields.type')" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="entryCount" :label="t('configCenter.dictionary.fields.entryCount')" width="100" align="center">
          <template #default="{ row }">
            <span>{{ formatNumber(row.entryCount || 0) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="version" :label="t('configCenter.dictionary.fields.version')" width="100" align="center" />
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
        <el-table-column :label="t('common.operation')" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleManage(row)">
              {{ t('configCenter.dictionary.actions.manage') }}
            </el-button>
            <el-button
              v-if="row.status === 'DRAFT'"
              type="success"
              link
              size="small"
              @click="handlePublish(row)"
            >
              {{ t('configCenter.dictionary.actions.publish') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleDuplicate(row)">
              {{ t('configCenter.dictionary.actions.copy') }}
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              :disabled="row.isSystem"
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

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? t('configCenter.dictionary.dialog.editTitle') : t('configCenter.dictionary.dialog.addTitle')"
      width="550px"
      destroy-on-close
      @closed="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item :label="t('configCenter.dictionary.dialog.code')" prop="code">
          <el-input
            v-model="formData.code"
            :placeholder="t('configCenter.dictionary.dialog.codePlaceholder')"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item :label="t('configCenter.dictionary.dialog.name')" prop="name">
          <el-input v-model="formData.name" :placeholder="t('configCenter.dictionary.dialog.namePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('configCenter.dictionary.dialog.type')" prop="type">
          <el-select v-model="formData.type" style="width: 100%">
            <el-option label="STANDARD" :label="t('configCenter.dictionary.types.standard')" value="STANDARD" />
            <el-option label="BUSINESS" :label="t('configCenter.dictionary.types.business')" value="BUSINESS" />
            <el-option label="DISEASE" :label="t('configCenter.dictionary.types.disease')" value="DISEASE" />
            <el-option label="CUSTOM" :label="t('configCenter.dictionary.types.custom')" value="CUSTOM" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('configCenter.dictionary.dialog.parentCode')">
          <el-select
            v-model="formData.parentCode"
            :placeholder="t('configCenter.dictionary.dialog.selectParent')"
            clearable
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in parentOptions"
              :key="item.code"
              :label="item.name"
              :value="item.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('configCenter.dictionary.dialog.description')">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            :placeholder="t('configCenter.dictionary.dialog.descriptionPlaceholder')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>

    <!-- Duplicate Dialog -->
    <el-dialog
      v-model="duplicateDialogVisible"
      :title="t('configCenter.dictionary.actions.copy')"
      width="450px"
      destroy-on-close
    >
      <el-form
        ref="duplicateFormRef"
        :model="duplicateForm"
        :rules="duplicateFormRules"
        label-width="100px"
      >
        <el-form-item :label="t('configCenter.dictionary.dialog.code')" prop="newCode">
          <el-input v-model="duplicateForm.newCode" :placeholder="t('configCenter.dictionary.dialog.codePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('configCenter.dictionary.dialog.name')" prop="newName">
          <el-input v-model="duplicateForm.newName" :placeholder="t('configCenter.dictionary.dialog.namePlaceholder')" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="duplicateDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="duplicateLoading" @click="handleDuplicateSubmit">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Folder, Document, Briefcase, FirstAidKit, Plus, Upload, Download } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { dictionaryApi } from '@/api/config-center/dictionary'
import type { Dictionary, DictionaryDTO, DictionaryType, DictionaryStatus } } from '@/api/config-center/dictionary/types'

const { t } = useI18n()
const router = useRouter()

// State
const loading = ref(false)
const submitLoading = ref(false)
const duplicateLoading = ref(false)
const dialogVisible = ref(false)
const duplicateDialogVisible = ref(false)
const isEdit = ref(false)

// Data
const tableData = ref<Dictionary[]>([])
const parentOptions = ref<Dictionary[]>([])

// Search & Filter
const searchKeyword = ref('')
const filterStatus = ref<DictionaryStatus | ''>('')
const activeCategory = ref<DictionaryType | ''>('')

// Pagination
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// Statistics
const stats = reactive({
  total: 0,
  standard: 0,
  business: 0,
  disease: 0
})

// Form
const formRef = ref<FormInstance>()
const formData = reactive<DictionaryDTO & { parentCode?: string }>({
  code: '',
  name: '',
  type: 'CUSTOM',
  description: '',
  parentCode: ''
})

const formRules: FormRules = {
  code: [
    { required: true, message: t('configCenter.dictionary.validation.codeRequired'), trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/, message: t('configCenter.dictionary.validation.codeFormat'), trigger: 'blur' }
  ],
  name: [
    { required: true, message: t('configCenter.dictionary.validation.nameRequired'), trigger: 'blur' }
  ],
  type: [
    { required: true, message: t('configCenter.dictionary.validation.typeRequired'), trigger: 'change' }
  ]
}

// Duplicate Form
const duplicateFormRef = ref<FormInstance>()
const currentDict = ref<Dictionary | null>(null)
const duplicateForm = reactive({
  newCode: '',
  newName: ''
})

const duplicateFormRules: FormRules = {
  newCode: [
    { required: true, message: t('configCenter.dictionary.validation.codeRequired'), trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/, message: t('configCenter.dictionary.validation.codeFormat'), trigger: 'blur' }
  ],
  newName: [
    { required: true, message: t('configCenter.dictionary.validation.nameRequired'), trigger: 'blur' }
  ]
}

// Mock data for development
const mockDictionaries: Dictionary[] = [
  { id: 1, code: 'icd10', name: 'ICD-10疾病编码', type: 'STANDARD', entryCount: 3200, version: '2019', status: 'PUBLISHED', isSystem: true, createdAt: '2024-01-01 10:00:00', updatedAt: '2024-01-15 14:30:00' },
  { id: 2, code: 'surgery', name: '手术操作编码', type: 'STANDARD', entryCount: 1500, version: '2019', status: 'PUBLISHED', isSystem: true, createdAt: '2024-01-01 10:00:00', updatedAt: '2024-01-20 09:15:00' },
  { id: 3, code: 'lab', name: '检验项目字典', type: 'STANDARD', entryCount: 800, version: '1.2.0', status: 'DRAFT', isSystem: false, createdAt: '2024-02-01 11:00:00', updatedAt: '2024-02-10 16:45:00' },
  { id: 4, code: 'patient', name: '患者属性字典', type: 'BUSINESS', entryCount: 70, version: '1.0.0', status: 'PUBLISHED', isSystem: false, createdAt: '2024-01-05 09:00:00', updatedAt: '2024-01-10 11:20:00' },
  { id: 5, code: 'copd', name: 'COPD专病字典', type: 'DISEASE', entryCount: 45, version: '1.0.0', status: 'PUBLISHED', isSystem: false, createdAt: '2024-01-10 14:00:00', updatedAt: '2024-01-18 10:30:00' },
  { id: 6, code: 'diabetes', name: '糖尿病专病字典', type: 'DISEASE', entryCount: 60, version: '1.0.0', status: 'PUBLISHED', isSystem: false, createdAt: '2024-01-12 15:00:00', updatedAt: '2024-01-20 11:45:00' },
  { id: 7, code: 'hypertension', name: '高血压专病字典', type: 'DISEASE', entryCount: 55, version: '1.0.0', status: 'PUBLISHED', isSystem: false, createdAt: '2024-01-08 10:00:00', updatedAt: '2024-01-15 09:30:00' },
  { id: 8, code: 'medication', name: '药品字典', type: 'STANDARD', entryCount: 5000, version: '2024', status: 'PUBLISHED', isSystem: true, createdAt: '2024-01-01 08:00:00', updatedAt: '2024-03-01 15:00:00' },
  { id: 9, code: 'custom_tag', name: '自定义标签字典', type: 'CUSTOM', entryCount: 30, version: '1.0.0', status: 'DRAFT', isSystem: false, createdAt: '2024-03-10 09:00:00', updatedAt: '2024-03-10 09:00:00' }
]

// Lifecycle
onMounted(() => {
  fetchData()
  fetchParentOptions()
})

// Methods
const fetchData = async () => {
  loading.value = true
  try {
    // Try to fetch from API, fallback to mock data
    try {
      const result = await dictionaryApi.getList({
        keyword: searchKeyword.value || undefined,
        type: activeCategory.value || undefined,
        status: filterStatus.value || undefined,
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize
      })
      tableData.value = result.list
      pagination.total = result.total
    } catch {
      // Use mock data when API is not available
      console.log('API not available, using mock data')
      let filteredData = [...mockDictionaries]

      // Apply filters
      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        filteredData = filteredData.filter(
          item => item.name.toLowerCase().includes(keyword) || item.code.toLowerCase().includes(keyword)
        )
      }
      if (activeCategory.value) {
        filteredData = filteredData.filter(item => item.type === activeCategory.value)
      }
      if (filterStatus.value) {
        filteredData = filteredData.filter(item => item.status === filterStatus.value)
      }

      // Calculate stats
      stats.total = mockDictionaries.length
      stats.standard = mockDictionaries.filter(d => d.type === 'STANDARD').length
      stats.business = mockDictionaries.filter(d => d.type === 'BUSINESS').length
      stats.disease = mockDictionaries.filter(d => d.type === 'DISEASE').length

      // Apply pagination
      pagination.total = filteredData.length
      const start = (pagination.pageNum - 1) * pagination.pageSize
      const end = start + pagination.pageSize
      tableData.value = filteredData.slice(start, end)
    }

    // Update stats from current data
    stats.total = pagination.total
  } catch (error) {
    console.error('Failed to fetch data:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const fetchParentOptions = async () => {
  try {
    const result = await dictionaryApi.getList({ pageSize: 1000 })
    parentOptions.value = result.list
  } catch {
    // Use mock data as parent options
    parentOptions.value = mockDictionaries
  }
}

const handleCategoryChange = () => {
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
  activeCategory.value = ''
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
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleManage = (row: Dictionary) => {
  router.push({
    path: `/config-center/dictionary/detail/${row.code}`
  })
}

const handlePublish = async (row: Dictionary) => {
  try {
    await ElMessageBox.confirm(
      t('configCenter.dictionary.messages.publishConfirm', { name: row.name }),
      t('common.confirm'),
      { type: 'warning' }
    )

    await dictionaryApi.publish(row.code)
    ElMessage.success(t('configCenter.dictionary.messages.publishSuccess'))
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to publish:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }
}

const handleDuplicate = (row: Dictionary) => {
  currentDict.value = row
  duplicateForm.newCode = `${row.code}_copy`
  duplicateForm.newName = `${row.name} (副本)`
  duplicateDialogVisible.value = true
}

const handleDuplicateSubmit = async () => {
  if (!duplicateFormRef.value) return

  try {
    await duplicateFormRef.value.validate()
  } catch {
    return
  }

  if (!currentDict.value) return

  duplicateLoading.value = true
  try {
    await dictionaryApi.duplicate(currentDict.value.code, duplicateForm.newCode, duplicateForm.newName)
    ElMessage.success(t('configCenter.dictionary.messages.duplicateSuccess'))
    duplicateDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('Failed to duplicate:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    duplicateLoading.value = false
  }
}

const handleDelete = async (row: Dictionary) => {
  try {
    await ElMessageBox.confirm(
      t('configCenter.dictionary.messages.deleteConfirm', { name: row.name }),
      t('common.confirm'),
      { type: 'warning' }
    )

    await dictionaryApi.delete(row.code)
    ElMessage.success(t('configCenter.dictionary.messages.deleteSuccess'))
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete:', error)
      ElMessage.error(t('messages.operationFailed'))
    }
  }
}

const handleImport = () => {
  ElMessage.info(t('common.comingSoon'))
}

const handleExport = () => {
  ElMessage.info(t('common.comingSoon'))
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await dictionaryApi.update(formData.code, formData)
    } else {
      await dictionaryApi.create(formData)
    }
    ElMessage.success(t('messages.saveSuccess'))
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('Failed to save:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    submitLoading.value = false
  }
}

const handleDialogClose = () => {
  resetForm()
}

const resetForm = () => {
  formData.code = ''
  formData.name = ''
  formData.type = 'CUSTOM'
  formData.description = ''
  formData.parentCode = ''
  formRef.value?.resetFields()
}

// Helper functions
const getTypeTagType = (type: DictionaryType): 'primary' | 'success' | 'warning' | 'info' => {
  const types: Record<DictionaryType, 'primary' | 'success' | 'warning' | 'info'> = {
    STANDARD: 'primary',
    BUSINESS: 'success',
    DISEASE: 'warning',
    CUSTOM: 'info'
  }
  return types[type] || 'info'
}

const getTypeLabel = (type: DictionaryType): string => {
  return t(`configCenter.dictionary.types.${type.toLowerCase() as 'standard' | 'business' | 'disease' | 'custom'}`)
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

const formatNumber = (num: number): string => {
  return num.toLocaleString('zh-CN')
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
.dictionary-list {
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

.stat-icon.standard-icon {
  background: #fef0f0;
  color: #f56c6c;
}

.stat-icon.business-icon {
  background: #f0f9eb;
  color: #67c23a;
}

.stat-icon.disease-icon {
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

.category-tabs {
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

.dict-name {
  display: flex;
  align-items: center;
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
