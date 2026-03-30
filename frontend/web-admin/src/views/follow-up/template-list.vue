<template>
  <div class="follow-up-templates">
    <div class="page-header">
      <div class="page-header-content">
        <h1>{{ t('template.title') }}</h1>
        <p class="subtitle">{{ t('template.subtitle') }}</p>
      </div>
      <div class="page-header-actions">
        <el-button type="primary" @click="handleGenerate">
          <el-icon><MagicStick /></el-icon>
          {{ t('template.aiGenerate') }}
        </el-button>
        <el-button @click="handleImport">
          <el-icon><Upload /></el-icon>
          {{ t('template.import') }}
        </el-button>
      </div>
    </div>

    <div class="content-card">
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            :placeholder="t('template.searchPlaceholder')"
            prefix-icon="Search"
            clearable
            style="width: 300px"
            @keyup.enter="handleSearch"
          />
          <el-select
            v-model="filterCategory"
            :placeholder="t('template.allCategories')"
            clearable
            style="width: 150px; margin-left: 12px"
            @change="handleSearch"
          >
            <el-option
              v-for="cat in categories"
              :key="cat"
              :label="cat"
              :value="cat"
            />
          </el-select>
          <el-button type="primary" style="margin-left: 12px" @click="handleSearch">
            {{ t('common.search') }}
          </el-button>
        </div>
      </div>

      <el-table :data="templateList" style="width: 100%" border v-loading="loading">
        <el-table-column prop="templateName" :label="t('template.templateName')" min-width="180" />
        <el-table-column prop="templateDescription" :label="t('template.description')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="diseaseCategory" :label="t('template.diseaseCategory')" width="120" />
        <el-table-column prop="estimatedDuration" :label="t('template.duration')" width="100" align="center">
          <template #default="{ row }">
            {{ row.estimatedDuration }}{{ t('template.minutes') }}
          </template>
        </el-table-column>
        <el-table-column prop="questions" :label="t('template.questionCount')" width="100" align="center">
          <template #default="{ row }">
            {{ row.questions?.length || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" :label="t('common.createTime')" width="180" />
        <el-table-column :label="t('common.operation')" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              {{ t('common.view') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              {{ t('common.edit') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleExport(row)">
              {{ t('common.export') }}
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              {{ t('common.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handlePagination"
        @current-change="handlePagination"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </div>

    <!-- 模板详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      :title="currentTemplate?.templateName"
      width="800px"
      destroy-on-close
    >
      <div v-if="currentTemplate" class="template-detail">
        <div class="template-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item :label="t('template.description')">
              {{ currentTemplate.templateDescription }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('template.diseaseCategory')">
              {{ currentTemplate.diseaseCategory }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('template.duration')">
              {{ currentTemplate.estimatedDuration }}{{ t('template.minutes') }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('template.questionCount')">
              {{ currentTemplate.questions?.length || 0 }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <el-divider />

        <div class="questions-section">
          <h4>{{ t('template.questionList') }}</h4>
          <div class="questions-list">
            <div
              v-for="(question, index) in currentTemplate.questions"
              :key="question.id"
              class="question-item"
            >
              <div class="question-header">
                <el-tag size="small" type="primary">{{ question.category }}</el-tag>
                <span class="question-type">{{ getQuestionTypeText(question.questionType) }}</span>
                <el-tag v-if="question.required" size="small" type="danger">{{ t('template.required') }}</el-tag>
              </div>
              <div class="question-text">
                {{ index + 1 }}. {{ question.questionText }}
              </div>
              <div v-if="question.options" class="question-options">
                <div
                  v-for="option in question.options"
                  :key="option.value"
                  class="option-item"
                >
                  <span>{{ option.label }}</span>
                  <span v-if="option.score" class="option-score">({{ option.score }}分)</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <el-divider v-if="currentTemplate.scoringRule" />

        <div v-if="currentTemplate.scoringRule" class="scoring-section">
          <h4>{{ t('template.scoringRule') }}</h4>
          <div class="score-levels">
            <div
              v-for="level in currentTemplate.scoringRule.levels"
              :key="level.name"
              class="level-item"
            >
              <div class="level-header">
                <span class="level-name">{{ level.name }}</span>
                <span class="level-range">{{ level.minScore }}-{{ level.maxScore }}分</span>
              </div>
              <div class="level-desc">{{ level.description }}</div>
              <div class="level-recommendation">{{ level.recommendation }}</div>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">{{ t('common.close') }}</el-button>
        <el-button type="primary" @click="handleUseTemplate">{{ t('template.useTemplate') }}</el-button>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog
      v-model="importVisible"
      :title="t('template.importTemplate')"
      width="500px"
    >
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :limit="1"
        accept=".json"
        :on-change="handleFileChange"
        :on-exceed="handleExceed"
        drag
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          {{ t('template.uploadText') }}<em>{{ t('template.clickUpload') }}</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            {{ t('template.uploadTip') }}
          </div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="importVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="importing" @click="handleConfirmImport">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox, type UploadInstance, type UploadFile } from 'element-plus'
import { MagicStick, Upload, UploadFilled } from '@element-plus/icons-vue'
import {
  getFollowUpTemplates,
  deleteFollowUpTemplate,
  saveFollowUpTemplate,
  type FollowUpTemplateOutput
} from '@/api/follow-up'

const { t } = useI18n()
const router = useRouter()

const loading = ref(false)
const importing = ref(false)
const searchKeyword = ref('')
const filterCategory = ref('')
const detailVisible = ref(false)
const importVisible = ref(false)
const currentTemplate = ref<FollowUpTemplateOutput | null>(null)
const uploadRef = ref<UploadInstance>()
const importFile = ref<File | null>(null)

const templateList = ref<FollowUpTemplateOutput[]>([])
const categories = ref<string[]>([])

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

onMounted(() => {
  loadTemplates()
})

async function loadTemplates() {
  loading.value = true
  try {
    const response = await getFollowUpTemplates({
      page: pagination.page - 1,
      size: pagination.size,
      diseaseCategory: filterCategory.value || undefined
    })
    templateList.value = response?.data?.content || []
    pagination.total = response?.data?.totalElements || 0

    // Extract categories
    const cats = new Set<string>()
    templateList.value.forEach(t => {
      if (t.diseaseCategory) cats.add(t.diseaseCategory)
    })
    categories.value = Array.from(cats)
  } catch (error) {
    console.error('Failed to load templates:', error)
    ElMessage.error(t('common.loadFailed'))
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  loadTemplates()
}

function handlePagination() {
  loadTemplates()
}

function handleGenerate() {
  router.push('/followup/template/generate')
}

function handleImport() {
  importVisible.value = true
}

function handleFileChange(file: UploadFile) {
  if (file.raw) {
    importFile.value = file.raw
  }
}

function handleExceed() {
  ElMessage.warning(t('template.fileExceed'))
}

async function handleConfirmImport() {
  if (!importFile.value) {
    ElMessage.warning(t('template.selectFile'))
    return
  }

  importing.value = true
  try {
    const text = await importFile.value.text()
    const data = JSON.parse(text) as FollowUpTemplateOutput

    await saveFollowUpTemplate(data)
    ElMessage.success(t('template.importSuccess'))
    importVisible.value = false
    importFile.value = null
    uploadRef.value?.clearFiles()
    loadTemplates()
  } catch (error: any) {
    ElMessage.error(error.message || t('template.importFailed'))
  } finally {
    importing.value = false
  }
}

function handleView(row: FollowUpTemplateOutput) {
  currentTemplate.value = row
  detailVisible.value = true
}

function handleEdit(row: FollowUpTemplateOutput) {
  // Navigate to edit page (to be implemented)
  ElMessage.info(t('template.comingSoon'))
}

function handleExport(row: FollowUpTemplateOutput) {
  const data = JSON.stringify(row, null, 2)
  const blob = new Blob([data], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${row.templateName || '随访模板'}.json`
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success(t('template.exportSuccess'))
}

async function handleDelete(row: FollowUpTemplateOutput) {
  try {
    await ElMessageBox.confirm(t('template.deleteConfirm'), t('common.confirm'), { type: 'warning' })
    await deleteFollowUpTemplate(row.id!)
    ElMessage.success(t('common.deleteSuccess'))
    loadTemplates()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || t('common.deleteFailed'))
    }
  }
}

function handleUseTemplate() {
  // Use the template for creating a follow-up (to be implemented)
  detailVisible.value = false
  ElMessage.info(t('template.comingSoon'))
}

function getQuestionTypeText(type: string) {
  const map: Record<string, string> = {
    single: t('template.typeSingle'),
    multiple: t('template.typeMultiple'),
    text: t('template.typeText'),
    scale: t('template.typeScale'),
    number: t('template.typeNumber')
  }
  return map[type] || type
}
</script>

<style scoped lang="scss">
.follow-up-templates {
  padding: 0;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-header-content {
  h1 {
    font-size: 24px;
    font-weight: 700;
    color: var(--color-text-primary);
    margin: 0 0 4px 0;
    font-family: 'Space Grotesk', 'Inter', sans-serif;
  }
}

.page-header-actions {
  display: flex;
  gap: 12px;
}

.subtitle {
  color: var(--color-text-tertiary);
  font-size: 14px;
  margin: 0;
}

.content-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 24px;
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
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

.template-detail {
  .template-info {
    margin-bottom: 20px;
  }

  .questions-section {
    h4 {
      margin: 0 0 16px 0;
      color: var(--color-text-primary);
      font-family: 'Space Grotesk', 'Inter', sans-serif;
    }
  }

  .questions-list {
    max-height: 400px;
    overflow-y: auto;
  }

  .question-item {
    padding: 14px;
    margin-bottom: 12px;
    background: var(--color-bg-page);
    border-radius: 8px;
    border: 1px solid var(--color-border-light);
    transition: all 0.2s ease;

    &:hover {
      border-color: var(--color-primary);
      box-shadow: 0 2px 8px rgba(59, 130, 246, 0.08);
    }
  }

  .question-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
  }

  .question-type {
    font-size: 12px;
    color: var(--color-text-tertiary);
  }

  .question-text {
    font-size: 14px;
    color: var(--color-text-primary);
    margin-bottom: 8px;
  }

  .question-options {
    .option-item {
      padding: 4px 0;
      font-size: 13px;
      color: var(--color-text-secondary);

      .option-score {
        color: var(--color-text-tertiary);
        font-size: 12px;
        margin-left: 8px;
      }
    }
  }

  .scoring-section {
    h4 {
      margin: 0 0 16px 0;
      color: var(--color-text-primary);
      font-family: 'Space Grotesk', 'Inter', sans-serif;
    }
  }

  .score-levels {
    .level-item {
      padding: 12px;
      margin-bottom: 10px;
      background: var(--color-bg-page);
      border-radius: 8px;
      border-left: 4px solid var(--color-primary);
      border: 1px solid var(--color-border-light);
      border-left: 4px solid #3B82F6;
    }

    .level-header {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;
    }

    .level-name {
      font-weight: 600;
      color: var(--color-text-primary);
    }

    .level-range {
      color: #3B82F6;
      font-weight: 500;
    }

    .level-desc {
      font-size: 13px;
      color: var(--color-text-secondary);
      margin-bottom: 4px;
    }

    .level-recommendation {
      font-size: 13px;
      color: var(--color-text-tertiary);
    }
  }
}

.el-upload {
  width: 100%;
}

.el-upload .el-upload-dragger {
  width: 100%;
  padding: 40px;
}
</style>
