<template>
  <div class="questionnaire-list-page">
    <PageBar :title="$t('nav.questionnaireManagement')" icon="Document">
      <template #actions>
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ $t('questionnaire.addQuestionnaire') }}
        </el-button>
      </template>
    </PageBar>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6" v-for="stat in statisticsCards" :key="stat.key">
        <el-card shadow="hover" class="stat-card" :class="stat.class">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ $t(stat.label) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab 切换 -->
    <el-card shadow="never" class="main-card">
      <el-tabs v-model="activeTab">
        <!-- 问卷模板 -->
        <el-tab-pane name="templates" :label="$t('questionnaire.templates')">
          <div class="search-bar">
            <el-form :model="searchForm" inline>
              <el-form-item :label="$t('questionnaire.templateTitle')">
                <el-input v-model="searchForm.title" :placeholder="$t('common.pleaseInput')" clearable />
              </el-form-item>
              <el-form-item :label="$t('questionnaire.diseaseType')">
                <el-select v-model="searchForm.diseaseType" :placeholder="$t('common.pleaseSelect')" clearable>
                  <el-option v-for="dt in diseaseTypes" :key="dt" :label="dt" :value="dt" />
                </el-select>
              </el-form-item>
              <el-form-item :label="$t('questionnaire.category')">
                <el-select v-model="searchForm.category" :placeholder="$t('common.pleaseSelect')" clearable>
                  <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch">
                  <el-icon><Search /></el-icon>
                  {{ $t('common.search') }}
                </el-button>
                <el-button @click="handleReset">{{ $t('common.reset') }}</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-table :data="templates" v-loading="loading" stripe>
            <el-table-column prop="title" :label="$t('questionnaire.templateTitle')" min-width="200">
              <template #default="{ row }">
                <div class="template-title">
                  <span class="title">{{ row.title }}</span>
                  <el-tag v-if="!row.isActive" type="info" size="small">{{ $t('common.inactive') }}</el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="diseaseType" :label="$t('questionnaire.diseaseType')" width="120" />
            <el-table-column prop="category" :label="$t('questionnaire.category')" width="120" />
            <el-table-column prop="version" :label="$t('questionnaire.version')" width="80" />
            <el-table-column :label="$t('questionnaire.questions')" width="100">
              <template #default="{ row }">
                {{ row.questions?.length || 0 }} {{ $t('questionnaire.questionCount') }}
              </template>
            </el-table-column>
            <el-table-column prop="fillCount" :label="$t('questionnaire.fillCount')" width="100" />
            <el-table-column prop="createdByName" :label="$t('questionnaire.creator')" width="100" />
            <el-table-column prop="createdAt" :label="$t('common.createTime')" width="160" />
            <el-table-column :label="$t('common.operation')" width="250" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handlePreview(row)">
                  <el-icon><View /></el-icon>
                  {{ $t('questionnaire.preview') }}
                </el-button>
                <el-button type="success" link size="small" @click="handleFill(row)">
                  <el-icon><Edit /></el-icon>
                  {{ $t('questionnaire.fill') }}
                </el-button>
                <el-dropdown trigger="click" @command="(cmd: string) => handleCommand(cmd, row)">
                  <el-button type="primary" link size="small">
                    {{ $t('common.more') }}
                    <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="edit">
                        <el-icon><Edit /></el-icon>
                        {{ $t('common.edit') }}
                      </el-dropdown-item>
                      <el-dropdown-item command="copy">
                        <el-icon><CopyDocument /></el-icon>
                        {{ $t('questionnaire.copy') }}
                      </el-dropdown-item>
                      <el-dropdown-item command="toggle" :divided="true">
                        <el-icon><Switch /></el-icon>
                        {{ row.isActive ? $t('common.disable') : $t('common.enable') }}
                      </el-dropdown-item>
                      <el-dropdown-item command="delete">
                        <el-icon><Delete /></el-icon>
                        {{ $t('common.delete') }}
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-section">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.size"
              :total="pagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="loadTemplates"
              @current-change="loadTemplates"
            />
          </div>
        </el-tab-pane>

        <!-- 填写记录 -->
        <el-tab-pane name="fills" :label="$t('questionnaire.fillRecords')">
          <div class="search-bar">
            <el-form :model="fillSearchForm" inline>
              <el-form-item :label="$t('questionnaire.patientName')">
                <el-input v-model="fillSearchForm.patientName" :placeholder="$t('common.pleaseInput')" clearable />
              </el-form-item>
              <el-form-item :label="$t('questionnaire.status')">
                <el-select v-model="fillSearchForm.status" :placeholder="$t('common.pleaseSelect')" clearable>
                  <el-option :label="$t('questionnaire.statusDraft')" value="draft" />
                  <el-option :label="$t('questionnaire.statusSubmitted')" value="submitted" />
                  <el-option :label="$t('questionnaire.statusAnalyzed')" value="analyzed" />
                </el-select>
              </el-form-item>
              <el-form-item :label="$t('questionnaire.riskLevel')">
                <el-select v-model="fillSearchForm.riskLevel" :placeholder="$t('common.pleaseSelect')" clearable>
                  <el-option :label="$t('questionnaire.low')" value="low" />
                  <el-option :label="$t('questionnaire.medium')" value="medium" />
                  <el-option :label="$t('questionnaire.high')" value="high" />
                  <el-option :label="$t('questionnaire.critical')" value="critical" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleFillSearch">
                  <el-icon><Search /></el-icon>
                  {{ $t('common.search') }}
                </el-button>
                <el-button @click="handleFillReset">{{ $t('common.reset') }}</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-table :data="fills" v-loading="fillLoading" stripe>
            <el-table-column prop="questionnaireTitle" :label="$t('questionnaire.templateTitle')" min-width="180" />
            <el-table-column prop="patientName" :label="$t('questionnaire.patientName')" width="100" />
            <el-table-column :label="$t('questionnaire.status')" width="100">
              <template #default="{ row }">
                <el-tag :type="getFillStatusType(row.status)" size="small">
                  {{ getFillStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="$t('questionnaire.score')" width="80">
              <template #default="{ row }">
                {{ row.score ?? '-' }}
              </template>
            </el-table-column>
            <el-table-column :label="$t('questionnaire.riskLevel')" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.riskLevel" :type="getRiskType(row.riskLevel)" size="small" effect="dark">
                  {{ getRiskLabel(row.riskLevel) }}
                </el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="filledAt" :label="$t('questionnaire.fillTime')" width="160" />
            <el-table-column prop="submittedAt" :label="$t('questionnaire.completeTime')" width="160" />
            <el-table-column :label="$t('common.operation')" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="viewFillDetail(row)">
                  <el-icon><View /></el-icon>
                  {{ $t('common.view') }}
                </el-button>
                <el-button
                  v-if="row.status === 'submitted'"
                  type="success"
                  link
                  size="small"
                  @click="handleAnalyze(row)"
                >
                  <el-icon><MagicStick /></el-icon>
                  {{ $t('questionnaire.aiAnalysis') }}
                </el-button>
                <el-button
                  v-if="row.status === 'analyzed'"
                  type="primary"
                  link
                  size="small"
                  @click="viewAnalysisResult(row)"
                >
                  <el-icon><DataAnalysis /></el-icon>
                  {{ $t('questionnaire.viewResult') }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-section">
            <el-pagination
              v-model:current-page="fillPagination.page"
              v-model:page-size="fillPagination.size"
              :total="fillPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="loadFills"
              @current-change="loadFills"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 问卷预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      :title="currentTemplate?.title || $t('questionnaire.preview')"
      width="700px"
      destroy-on-close
    >
      <div class="questionnaire-preview" v-if="currentTemplate">
        <div class="preview-header">
          <p class="description">{{ currentTemplate.description }}</p>
        </div>
        <div class="questions-list">
          <div v-for="(question, index) in currentTemplate.questions" :key="question.id" class="question-item">
            <div class="question-header">
              <span class="question-number">{{ index + 1 }}.</span>
              <span class="question-content">{{ question.content }}</span>
              <el-tag v-if="question.required" type="danger" size="small">{{ $t('questionnaire.required') }}</el-tag>
            </div>
            <div class="question-options">
              <template v-if="question.type === 'single'">
                <el-radio-group disabled>
                  <el-radio v-for="opt in question.options" :key="opt.id" :label="opt.content">
                    {{ opt.content }}
                  </el-radio>
                </el-radio-group>
              </template>
              <template v-else-if="question.type === 'multiple'">
                <el-checkbox-group disabled>
                  <el-checkbox v-for="opt in question.options" :key="opt.id" :label="opt.content">
                    {{ opt.content }}
                  </el-checkbox>
                </el-checkbox-group>
              </template>
              <template v-else-if="question.type === 'text'">
                <el-input type="textarea" :rows="2" disabled :placeholder="$t('common.pleaseInput')" />
              </template>
              <template v-else-if="question.type === 'number'">
                <el-input-number disabled />
              </template>
              <template v-else-if="question.type === 'scale'">
                <el-slider :min="0" :max="10" disabled show-stops />
              </template>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, View, Edit, ArrowDown, CopyDocument, Switch, Delete, MagicStick, DataAnalysis, Document, CircleCheck, Warning, Timer } from '@element-plus/icons-vue'
import { questionnaireApi, type Questionnaire, type QuestionnaireFill, type QuestionnaireStatistics } from '@/api/questionnaire'
import PageActions from '@/components/common/PageActions.vue'
import PageBar from '@/components/common/PageBar.vue'

const { t } = useI18n()
const router = useRouter()

// 状态
const activeTab = ref('templates')
const loading = ref(false)
const fillLoading = ref(false)
const templates = ref<Questionnaire[]>([])
const fills = ref<QuestionnaireFill[]>([])
const diseaseTypes = ref<string[]>([])
const categories = ref<string[]>([])
const previewVisible = ref(false)
const currentTemplate = ref<Questionnaire | null>(null)

// 统计
const statistics = ref<QuestionnaireStatistics>({
  total: 0,
  active: 0,
  totalFills: 0,
  pendingAnalysis: 0,
  byCategory: {},
  byRiskLevel: {}
})

// 搜索表单
const searchForm = reactive({
  title: '',
  diseaseType: '',
  category: ''
})

const fillSearchForm = reactive({
  patientName: '',
  status: '',
  riskLevel: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const fillPagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 统计卡片
const statisticsCards = computed(() => [
  { key: 'total', icon: Document, label: 'questionnaire.totalTemplates', value: statistics.value.total, class: 'card-blue' },
  { key: 'totalFills', icon: CircleCheck, label: 'questionnaire.totalFills', value: statistics.value.totalFills, class: 'card-green' },
  { key: 'pendingAnalysis', icon: Timer, label: 'questionnaire.pendingAnalysis', value: statistics.value.pendingAnalysis, class: 'card-orange' },
  { key: 'highRisk', icon: Warning, label: 'questionnaire.highRiskFills', value: statistics.value.byRiskLevel?.high || 0, class: 'card-red' }
])

// 辅助函数
function getFillStatusType(status: string) {
  const map: Record<string, string> = {
    draft: 'info',
    submitted: 'primary',
    analyzed: 'success'
  }
  return map[status] || 'info'
}

function getFillStatusLabel(status: string) {
  const map: Record<string, string> = {
    draft: t('questionnaire.statusDraft'),
    submitted: t('questionnaire.statusSubmitted'),
    analyzed: t('questionnaire.statusAnalyzed')
  }
  return map[status] || status
}

function getRiskType(risk: string) {
  const map: Record<string, string> = {
    low: 'success',
    medium: 'warning',
    high: 'danger',
    critical: 'danger'
  }
  return map[risk] || 'info'
}

function getRiskLabel(risk: string) {
  const map: Record<string, string> = {
    low: t('questionnaire.low'),
    medium: t('questionnaire.medium'),
    high: t('questionnaire.high'),
    critical: t('questionnaire.critical')
  }
  return map[risk] || risk
}

// 加载问卷模板
async function loadTemplates() {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      page: pagination.page - 1,
      size: pagination.size
    }
    const response = await questionnaireApi.getQuestionnaires(params)
    templates.value = response.data?.data || []
    pagination.total = response.data?.total || 0
  } catch (error) {
    console.error('Failed to load templates:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 加载填写记录
async function loadFills() {
  fillLoading.value = true
  try {
    const params = {
      ...fillSearchForm,
      page: fillPagination.page - 1,
      size: fillPagination.size
    }
    const response = await questionnaireApi.getFills(params)
    fills.value = response.data?.data || []
    fillPagination.total = response.data?.total || 0
  } catch (error) {
    console.error('Failed to load fills:', error)
  } finally {
    fillLoading.value = false
  }
}

// 加载统计
async function loadStatistics() {
  try {
    const response = await questionnaireApi.getStatistics()
    statistics.value = response.data
  } catch (error) {
    console.error('Failed to load statistics:', error)
  }
}

// 加载疾病类型
async function loadDiseaseTypes() {
  try {
    const response = await questionnaireApi.getDiseaseTypes()
    diseaseTypes.value = response.data || []
  } catch (error) {
    console.error('Failed to load disease types:', error)
  }
}

// 加载分类
async function loadCategories() {
  try {
    const response = await questionnaireApi.getCategories()
    categories.value = response.data || []
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

// 搜索
function handleSearch() {
  pagination.page = 1
  loadTemplates()
}

function handleReset() {
  Object.assign(searchForm, { title: '', diseaseType: '', category: '' })
  handleSearch()
}

function handleFillSearch() {
  fillPagination.page = 1
  loadFills()
}

function handleFillReset() {
  Object.assign(fillSearchForm, { patientName: '', status: '', riskLevel: '' })
  handleFillSearch()
}

// 操作
function handleCreate() {
  router.push('/questionnaire/create')
}

function handlePreview(row: Questionnaire) {
  currentTemplate.value = row
  previewVisible.value = true
}

function handleFill(row: Questionnaire) {
  router.push(`/questionnaire/fill/${row.id}`)
}

async function handleCommand(command: string, row: Questionnaire) {
  switch (command) {
    case 'edit':
      router.push(`/questionnaire/edit/${row.id}`)
      break
    case 'copy':
      try {
        await questionnaireApi.copyQuestionnaire(row.id)
        ElMessage.success(t('messages.operationSuccess'))
        loadTemplates()
      } catch (error) {
        ElMessage.error(t('messages.operationFailed'))
      }
      break
    case 'toggle':
      try {
        await questionnaireApi.toggleQuestionnaire(row.id, !row.isActive)
        ElMessage.success(t('messages.operationSuccess'))
        loadTemplates()
        loadStatistics()
      } catch (error) {
        ElMessage.error(t('messages.operationFailed'))
      }
      break
    case 'delete':
      try {
        await ElMessageBox.confirm(t('messages.confirmDelete'), t('common.tip'), { type: 'warning' })
        await questionnaireApi.deleteQuestionnaire(row.id)
        ElMessage.success(t('messages.deleteSuccess'))
        loadTemplates()
        loadStatistics()
      } catch (error) {
        // 取消
      }
      break
  }
}

function viewFillDetail(row: QuestionnaireFill) {
  router.push(`/questionnaire/fill/${row.questionnaireId}/result/${row.id}`)
}

async function handleAnalyze(row: QuestionnaireFill) {
  try {
    ElMessage.info(t('ai.analyzing'))
    await questionnaireApi.analyzeFill(row.id)
    ElMessage.success(t('questionnaire.analysisCompleted'))
    loadFills()
  } catch (error) {
    ElMessage.error(t('ai.analysisFailed'))
  }
}

function viewAnalysisResult(row: QuestionnaireFill) {
  router.push(`/questionnaire/fill/${row.questionnaireId}/result/${row.id}`)
}

onMounted(() => {
  loadTemplates()
  loadFills()
  loadStatistics()
  loadDiseaseTypes()
  loadCategories()
})
</script>

<style scoped lang="scss">
.questionnaire-list-page {
  padding: 0;
}

.stat-cards {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 12px;
}

.stat-card.card-blue :deep(.el-card__body) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.stat-card.card-green :deep(.el-card__body) {
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
  color: #fff;
}

.stat-card.card-orange :deep(.el-card__body) {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.stat-card.card-red :deep(.el-card__body) {
  background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
  color: #fff;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 4px;
}

.main-card {
  border-radius: 12px;
}

.search-bar {
  margin-bottom: 16px;
}

.template-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.template-title .title {
  font-weight: 500;
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.questionnaire-preview {
  max-height: 60vh;
  overflow-y: auto;
}

.preview-header {
  margin-bottom: 24px;
}

.preview-header .description {
  color: var(--color-text-secondary);
  margin: 0;
}

.questions-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.question-item {
  padding: 16px;
  background: var(--color-bg-page);
  border-radius: 8px;
}

.question-header {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 12px;
}

.question-number {
  font-weight: 600;
  color: #409eff;
}

.question-content {
  flex: 1;
  font-weight: 500;
}

.question-options {
  padding-left: 24px;
}

.page-actions-top {
  margin-bottom: 16px;
}
</style>
