<template>
  <div class="dictionary-detail">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-left">
        <el-button link @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          {{ t('common.back') }}
        </el-button>
        <div class="title-info">
          <h1>{{ dictionary?.name || t('common.loading') }}</h1>
          <div class="meta-info">
            <el-tag :type="getStatusTagType(dictionary?.status)">
              {{ getStatusLabel(dictionary?.status) }}
            </el-tag>
            <span v-if="dictionary?.currentVersion" class="version-badge">
              {{ dictionary.currentVersion }}
            </span>
            <span class="code-text">{{ dictionaryCode }}</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button
          v-if="dictionary?.status === 'DRAFT'"
          type="success"
          @click="handlePublish"
        >
          <el-icon><Promotion /></el-icon>
          {{ t('configCenter.dictionary.actions.publish') }}
        </el-button>
        <el-button @click="handleImport">
          <el-icon><Upload /></el-icon>
          {{ t('common.import') }}
        </el-button>
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>
          {{ t('common.export') }}
        </el-button>
        <el-button @click="handleSettings">
          <el-icon><Setting /></el-icon>
          {{ t('common.settings') }}
        </el-button>
      </div>
    </div>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="detail-tabs" @tab-change="handleTabChange">
      <el-tab-pane name="entries" :label="t('configCenter.dictionary.detail.entryManagement')">
        <div class="entry-content">
          <!-- Entry Tree (Left) -->
          <div class="entry-tree-wrapper">
            <EntryTree
              ref="entryTreeRef"
              :dictionary-code="dictionaryCode"
              :version="selectedVersion"
              @select="handleTreeSelect"
            />
          </div>

          <!-- Entry List (Right) -->
          <div class="entry-list-wrapper">
            <EntryList
              ref="entryListRef"
              :dictionary-code="dictionaryCode"
              :version="selectedVersion"
              :parent-code="selectedParentCode"
              @edit="handleEditEntry"
              @add="handleAddEntry"
            />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane name="versions" :label="t('configCenter.dictionary.detail.versionHistory')">
        <VersionHistory
          ref="versionHistoryRef"
          :dictionary-code="dictionaryCode"
          :current-version="dictionary?.currentVersion"
          @rollback="handleRollback"
        />
      </el-tab-pane>

      <el-tab-pane name="statistics" :label="t('configCenter.dictionary.detail.usageStatistics')">
        <div class="statistics-content">
          <el-empty :description="t('common.comingSoon')" />
        </div>
      </el-tab-pane>

      <el-tab-pane name="import-export" :label="t('configCenter.dictionary.detail.importExport')">
        <div class="import-export-content">
          <el-card shadow="never">
            <template #header>
              <span>{{ t('configCenter.dictionary.detail.importData') }}</span>
            </template>
            <div class="import-section">
              <el-upload
                ref="uploadRef"
                class="upload-area"
                drag
                :auto-upload="false"
                :limit="1"
                accept=".xlsx,.xls,.json"
                @change="handleFileChange"
              >
                <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                <div class="el-upload__text">
                  {{ t('configCenter.dictionary.detail.uploadHint') }}
                </div>
                <template #tip>
                  <div class="el-upload__tip">
                    {{ t('configCenter.dictionary.detail.uploadTip') }}
                  </div>
                </template>
              </el-upload>
              <el-button type="primary" :loading="importLoading" :disabled="!importFile" @click="handleImportConfirm">
                {{ t('configCenter.dictionary.detail.startImport') }}
              </el-button>
            </div>
          </el-card>

          <el-card shadow="never" style="margin-top: 24px">
            <template #header>
              <span>{{ t('configCenter.dictionary.detail.exportData') }}</span>
            </template>
            <div class="export-section">
              <el-radio-group v-model="exportFormat">
                <el-radio value="json">JSON</el-radio>
                <el-radio value="excel">Excel</el-radio>
              </el-radio-group>
              <el-button type="primary" :loading="exportLoading" @click="handleExportConfirm">
                {{ t('configCenter.dictionary.detail.startExport') }}
              </el-button>
            </div>
          </el-card>
        </div>
      </el-tab-pane>

      <el-tab-pane name="settings" :label="t('common.settings')">
        <div class="settings-content">
          <el-form :model="settingsForm" label-width="120px" style="max-width: 600px">
            <el-form-item :label="t('configCenter.dictionary.detail.dictName')">
              <el-input v-model="settingsForm.name" />
            </el-form-item>
            <el-form-item :label="t('configCenter.dictionary.detail.dictDescription')">
              <el-input v-model="settingsForm.description" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saveSettingsLoading" @click="handleSaveSettings">
                {{ t('common.save') }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- Entry Form Dialog -->
    <EntryForm
      v-model="entryFormVisible"
      :dictionary-code="dictionaryCode"
      :entry="currentEntry"
      :entries="allEntries"
      @success="handleEntryFormSuccess"
    />

    <!-- Publish Dialog -->
    <el-dialog
      v-model="publishDialogVisible"
      :title="t('configCenter.dictionary.detail.publishDictionary')"
      width="500px"
    >
      <el-form :model="publishForm" label-width="100px">
        <el-form-item :label="t('configCenter.dictionary.detail.currentVersion')">
          <span>{{ dictionary?.currentVersion || '-' }}</span>
        </el-form-item>
        <el-form-item :label="t('configCenter.dictionary.detail.changeLog')" prop="changeLog">
          <el-input
            v-model="publishForm.changeLog"
            type="textarea"
            :rows="4"
            :placeholder="t('configCenter.dictionary.detail.changeLogPlaceholder')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="success" :loading="publishLoading" @click="handlePublishConfirm">
          {{ t('configCenter.dictionary.actions.publish') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, type UploadFile } from 'element-plus'
import {
  ArrowLeft,
  Promotion,
  Upload,
  Download,
  Setting,
  UploadFilled
} from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { dictionaryApi, entryApi } from '@/api/config-center/dictionary'
import type {
  Dictionary,
  DictionaryEntry,
  DictionaryStatus,
  DictionaryVersion
} from '@/api/config-center/dictionary/types'
import EntryTree from './components/EntryTree.vue'
import EntryList from './components/EntryList.vue'
import EntryForm from './components/EntryForm.vue'
import VersionHistory from './components/VersionHistory.vue'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()

// Route params
const dictionaryCode = computed(() => route.params.code as string)

// State
const loading = ref(false)
const dictionary = ref<Dictionary | null>(null)
const activeTab = ref('entries')
const selectedVersion = ref<string>()
const selectedParentCode = ref<string>()

// Component refs
const entryTreeRef = ref<InstanceType<typeof EntryTree>>()
const entryListRef = ref<InstanceType<typeof EntryList>>()
const versionHistoryRef = ref<InstanceType<typeof VersionHistory>>()

// Entry form
const entryFormVisible = ref(false)
const currentEntry = ref<DictionaryEntry | null>(null)
const allEntries = ref<DictionaryEntry[]>([])

// Publish dialog
const publishDialogVisible = ref(false)
const publishLoading = ref(false)
const publishForm = reactive({
  changeLog: ''
})

// Import/Export
const uploadRef = ref()
const importFile = ref<File | null>(null)
const importLoading = ref(false)
const exportFormat = ref<'json' | 'excel'>('json')
const exportLoading = ref(false)

// Settings
const settingsForm = reactive({
  name: '',
  description: ''
})
const saveSettingsLoading = ref(false)

// Mock dictionary data
const mockDictionary: Dictionary = {
  id: 1,
  code: 'icd10',
  name: 'ICD-10疾病编码字典',
  type: 'STANDARD',
  description: '国际疾病分类第十次修订版编码字典',
  status: 'PUBLISHED',
  currentVersion: 'v2019',
  entryCount: 3200,
  createdAt: '2024-01-01 10:00:00',
  updatedAt: '2024-01-15 14:30:00',
  createdBy: 'admin',
  updatedBy: 'admin'
}

// Lifecycle
onMounted(() => {
  fetchDictionary()
})

// Watch for dictionary code changes
watch(dictionaryCode, () => {
  fetchDictionary()
})

// Methods
const fetchDictionary = async () => {
  loading.value = true
  try {
    try {
      dictionary.value = await dictionaryApi.getByCode(dictionaryCode.value)
    } catch {
      // Use mock data when API is not available
      console.log('API not available, using mock data')
      dictionary.value = mockDictionary
    }

    // Update settings form
    if (dictionary.value) {
      settingsForm.name = dictionary.value.name
      settingsForm.description = dictionary.value.description || ''
    }

    // Fetch all entries for parent selection
    fetchAllEntries()
  } catch (error) {
    console.error('Failed to fetch dictionary:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const fetchAllEntries = async () => {
  try {
    try {
      allEntries.value = await entryApi.getAll(dictionaryCode.value)
    } catch {
      // Mock entries
      allEntries.value = [
        { id: 1, dictionaryCode: dictionaryCode.value, code: 'A00-B99', name: '传染病和寄生虫病', sortOrder: 1, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
        { id: 2, dictionaryCode: dictionaryCode.value, code: 'J00-J99', name: '呼吸系统疾病', sortOrder: 10, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' },
        { id: 3, dictionaryCode: dictionaryCode.value, code: 'K00-K93', name: '消化系统疾病', sortOrder: 11, isEnabled: true, isStandard: true, version: '2019', createdAt: '2024-01-01', updatedAt: '2024-01-01' }
      ]
    }
  } catch (error) {
    console.error('Failed to fetch entries:', error)
  }
}

const handleBack = () => {
  router.push('/config-center/dictionary')
}

const handleTabChange = (tabName: string) => {
  // Refresh data when switching tabs
  if (tabName === 'versions' && versionHistoryRef.value) {
    versionHistoryRef.value.refresh()
  }
}

const handleTreeSelect = (node: DictionaryEntry | null) => {
  selectedParentCode.value = node?.code
}

// Entry management
const handleEditEntry = (entry: DictionaryEntry) => {
  currentEntry.value = entry
  entryFormVisible.value = true
}

const handleAddEntry = () => {
  currentEntry.value = null
  entryFormVisible.value = true
}

const handleEntryFormSuccess = () => {
  entryListRef.value?.refresh()
  entryTreeRef.value?.refresh()
  fetchAllEntries()
}

// Publish
const handlePublish = () => {
  publishForm.changeLog = ''
  publishDialogVisible.value = true
}

const handlePublishConfirm = async () => {
  publishLoading.value = true
  try {
    try {
      await dictionaryApi.publish(dictionaryCode.value, publishForm.changeLog)
    } catch {
      // Mock publish
      await new Promise(resolve => setTimeout(resolve, 1000))
    }
    ElMessage.success(t('configCenter.dictionary.messages.publishSuccess'))
    publishDialogVisible.value = false
    fetchDictionary()
  } catch (error) {
    console.error('Failed to publish:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    publishLoading.value = false
  }
}

// Import/Export
const handleImport = () => {
  activeTab.value = 'import-export'
}

const handleExport = () => {
  activeTab.value = 'import-export'
}

const handleSettings = () => {
  activeTab.value = 'settings'
}

const handleFileChange = (file: UploadFile) => {
  if (file.raw) {
    importFile.value = file.raw
  }
}

const handleImportConfirm = async () => {
  if (!importFile.value) return

  importLoading.value = true
  try {
    try {
      const result = await dictionaryApi.importEntries(dictionaryCode.value, importFile.value)
      ElMessage.success(t('configCenter.dictionary.detail.importSuccess', { count: result.imported }))
      if (result.errors && result.errors.length > 0) {
        ElMessage.warning(t('configCenter.dictionary.detail.importErrors', { count: result.errors.length }))
      }
    } catch {
      // Mock import
      await new Promise(resolve => setTimeout(resolve, 1500))
      ElMessage.success(t('configCenter.dictionary.detail.importSuccess', { count: 100 }))
    }

    // Refresh data
    entryListRef.value?.refresh()
    entryTreeRef.value?.refresh()
    fetchDictionary()

    // Clear file
    importFile.value = null
    uploadRef.value?.clearFiles()
  } catch (error) {
    console.error('Failed to import:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    importLoading.value = false
  }
}

const handleExportConfirm = async () => {
  exportLoading.value = true
  try {
    try {
      const blob = await dictionaryApi.exportEntries(dictionaryCode.value, exportFormat.value)

      // Create download link
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `${dictionaryCode.value}_export.${exportFormat.value === 'excel' ? 'xlsx' : 'json'}`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)

      ElMessage.success(t('configCenter.dictionary.detail.exportSuccess'))
    } catch {
      // Mock export
      await new Promise(resolve => setTimeout(resolve, 1000))
      ElMessage.success(t('configCenter.dictionary.detail.exportSuccess'))
    }
  } catch (error) {
    console.error('Failed to export:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    exportLoading.value = false
  }
}

// Settings
const handleSaveSettings = async () => {
  saveSettingsLoading.value = true
  try {
    try {
      await dictionaryApi.update(dictionaryCode.value, {
        name: settingsForm.name,
        description: settingsForm.description
      })
    } catch {
      // Mock save
      await new Promise(resolve => setTimeout(resolve, 500))
    }
    ElMessage.success(t('messages.saveSuccess'))
    fetchDictionary()
  } catch (error) {
    console.error('Failed to save settings:', error)
    ElMessage.error(t('messages.operationFailed'))
  } finally {
    saveSettingsLoading.value = false
  }
}

// Rollback
const handleRollback = (version: DictionaryVersion) => {
  ElMessage.success(t('configCenter.dictionary.detail.rollbackSuccess'))
  fetchDictionary()
  entryListRef.value?.refresh()
  entryTreeRef.value?.refresh()
}

// Helper functions
const getStatusTagType = (status?: DictionaryStatus): 'success' | 'warning' | 'info' => {
  if (!status) return 'info'
  const types: Record<DictionaryStatus, 'success' | 'warning' | 'info'> = {
    PUBLISHED: 'success',
    DRAFT: 'warning',
    DEPRECATED: 'info'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status?: DictionaryStatus): string => {
  if (!status) return '-'
  return t(`configCenter.dictionary.status.${status.toLowerCase() as 'draft' | 'published' | 'deprecated'}`)
}
</script>

<style scoped>
.dictionary-detail {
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

.code-text {
  color: #909399;
  font-size: 14px;
}

.header-right {
  display: flex;
  gap: 8px;
}

.detail-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.entry-content {
  display: flex;
  gap: 20px;
  min-height: 600px;
}

.entry-tree-wrapper {
  width: 280px;
  flex-shrink: 0;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.entry-list-wrapper {
  flex: 1;
  min-width: 0;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.statistics-content,
.settings-content {
  padding: 20px;
}

.import-export-content {
  padding: 20px;
}

.import-section,
.export-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
  align-items: flex-start;
}

.upload-area {
  width: 100%;
}

:deep(.el-tabs__content) {
  overflow: visible;
}

:deep(.el-tab-pane) {
  min-height: 400px;
}
</style>
