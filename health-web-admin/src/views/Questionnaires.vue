<template>
  <div class="questionnaires">
    <el-tabs v-model="activeTab" class="tabs-container">
      <el-tab-pane label="问卷模板" name="templates">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>问卷模板管理</span>
              <div class="header-actions">
                <el-button type="primary" @click="showCreateDialog = true">
                  <el-icon><Plus /></el-icon>
                  新建模板
                </el-button>
                <el-button type="success" @click="showGenerateDialog = true">
                  <el-icon><MagicStick /></el-icon>
                  AI生成
                </el-button>
              </div>
            </div>
          </template>
          <el-table :data="templates" stripe v-loading="loading">
            <el-table-column prop="title" label="标题" min-width="150" />
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column prop="diseaseType" label="疾病类型" width="120" />
            <el-table-column prop="version" label="版本" width="80" />
            <el-table-column label="问题数" width="80">
              <template #default="{ row }">
                {{ row.questionList?.length || 0 }}
              </template>
            </el-table-column>
            <el-table-column label="提交数" width="80">
              <template #default="{ row }">
                {{ row.submissionCount || 0 }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="startQuestionnaire(row)">
                  填写
                </el-button>
                <el-button size="small" @click="editTemplate(row)">
                  编辑
                </el-button>
                <el-button size="small" type="warning" @click="createNewVersion(row)">
                  新版本
                </el-button>
                <el-button size="small" type="info" @click="viewStatistics(row)">
                  统计
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="我的问卷" name="myQuestionnaires">
        <el-card>
          <template #header>
            <span>我的问卷记录</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="q in myQuestionnaires"
              :key="q.id"
              :timestamp="new Date(q.createdAt).toLocaleString()"
              placement="top"
            >
              <el-card shadow="hover" class="timeline-card">
                <div class="questionnaire-item">
                  <div class="questionnaire-info">
                    <span class="template-title">{{ q.templateTitle }}</span>
                    <el-tag :type="q.status === 'completed' ? 'success' : 'info'" size="small">
                      {{ q.status === 'completed' ? '已完成' : q.status }}
                    </el-tag>
                  </div>
                  <div class="questionnaire-actions">
                    <el-button link type="primary" @click="viewQuestionnaire(q)">
                      查看详情
                    </el-button>
                    <el-button 
                      v-if="q.status === 'completed' && !q.aiAnalysis" 
                      link 
                      type="warning" 
                      @click="analyzeQuestionnaire(q)"
                    >
                      AI分析
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="统计分析" name="statistics">
        <el-card>
          <template #header>
            <span>问卷统计分析</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="8" v-for="stat in statistics" :key="stat.templateId">
              <el-card shadow="hover" class="stat-card">
                <template #header>
                  <span>{{ stat.templateTitle }}</span>
                </template>
                <el-descriptions :column="1" size="small">
                  <el-descriptions-item label="总提交数">
                    {{ stat.totalSubmissions }}
                  </el-descriptions-item>
                  <el-descriptions-item label="已完成">
                    {{ stat.completedSubmissions }}
                  </el-descriptions-item>
                  <el-descriptions-item label="完成率">
                    {{ stat.completionRate?.toFixed(1) }}%
                  </el-descriptions-item>
                </el-descriptions>
                <el-button size="small" type="primary" @click="viewStatisticsDetail(stat)" class="stat-btn">
                  查看详情
                </el-button>
              </el-card>
            </el-col>
          </el-row>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showGenerateDialog" title="AI生成问卷" width="500px">
      <el-form :model="generateForm" label-width="100px">
        <el-form-item label="疾病类型">
          <el-input v-model="generateForm.disease_type" placeholder="如：糖尿病、高血压" />
        </el-form-item>
        <el-form-item label="关注领域">
          <el-input
            v-model="generateForm.focus_areas_str"
            type="textarea"
            placeholder="如：症状、风险因素、生活方式"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showGenerateDialog = false">取消</el-button>
        <el-button type="primary" :loading="generating" @click="generateQuestionnaire">
          生成
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showCreateDialog" :title="editingTemplate ? '编辑问卷模板' : '新建问卷模板'" width="700px">
      <el-form :model="templateForm" label-width="100px">
        <el-form-item label="标题" required>
          <el-input v-model="templateForm.title" placeholder="请输入问卷标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="templateForm.description" type="textarea" placeholder="请输入问卷描述" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="templateForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="风险评估问卷" value="risk_assessment" />
            <el-option label="健康调查问卷" value="health_survey" />
            <el-option label="随访问卷" value="follow_up" />
            <el-option label="满意度问卷" value="satisfaction" />
          </el-select>
        </el-form-item>
        <el-form-item label="疾病类型">
          <el-input v-model="templateForm.diseaseType" placeholder="如：糖尿病、高血压" />
        </el-form-item>
        <el-form-item label="版本">
          <el-input v-model="templateForm.version" placeholder="如：1.0" />
        </el-form-item>
        <el-divider>问题列表</el-divider>
        <div v-for="(question, index) in templateForm.questionList" :key="index" class="question-item">
          <el-card shadow="never">
            <el-row :gutter="10">
              <el-col :span="20">
                <el-form-item :label="`问题${index + 1}`">
                  <el-input v-model="question.questionText" placeholder="请输入问题" />
                </el-form-item>
              </el-col>
              <el-col :span="4">
                <el-button type="danger" :icon="Delete" circle @click="removeQuestion(index)" />
              </el-col>
            </el-row>
            <el-row :gutter="10">
              <el-col :span="12">
                <el-form-item label="类型">
                  <el-select v-model="question.questionType" placeholder="选择类型">
                    <el-option label="单选题" value="SINGLE_CHOICE" />
                    <el-option label="多选题" value="MULTIPLE_CHOICE" />
                    <el-option label="文本题" value="TEXT_INPUT" />
                    <el-option label="数字题" value="NUMBER_INPUT" />
                    <el-option label="量表题" value="SCALE" />
                    <el-option label="是非题" value="YES_NO" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="必答">
                  <el-switch v-model="question.required" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item v-if="['SINGLE_CHOICE', 'MULTIPLE_CHOICE'].includes(question.questionType)" label="选项">
              <el-input v-model="question.options" type="textarea" placeholder='JSON格式，如：["选项1","选项2","选项3"]' />
            </el-form-item>
          </el-card>
        </div>
        <el-button type="primary" plain @click="addQuestion" style="width: 100%">
          <el-icon><Plus /></el-icon>
          添加问题
        </el-button>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveTemplate">
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showQuestionnaireDialog" :title="currentTemplate?.title" width="600px">
      <el-form :model="answers" label-width="200px">
        <el-form-item
          v-for="q in currentTemplate?.questionList"
          :key="q.id"
          :label="q.questionText"
          :required="q.required"
        >
          <el-input
            v-if="q.questionType === 'TEXT_INPUT'"
            v-model="answers[q.id]"
            type="textarea"
          />
          <el-select v-else-if="q.questionType === 'SINGLE_CHOICE'" v-model="answers[q.id]">
            <el-option
              v-for="opt in parseOptions(q.options)"
              :key="opt"
              :label="opt"
              :value="opt"
            />
          </el-select>
          <el-select v-else-if="q.questionType === 'MULTIPLE_CHOICE'" v-model="answers[q.id]" multiple>
            <el-option
              v-for="opt in parseOptions(q.options)"
              :key="opt"
              :label="opt"
              :value="opt"
            />
          </el-select>
          <el-radio-group v-else-if="q.questionType === 'YES_NO'" v-model="answers[q.id]">
            <el-radio label="是">是</el-radio>
            <el-radio label="否">否</el-radio>
          </el-radio-group>
          <el-slider v-else-if="q.questionType === 'SCALE'" v-model="answers[q.id]" :max="10" show-input />
          <el-input-number v-else-if="q.questionType === 'NUMBER_INPUT'" v-model="answers[q.id]" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showQuestionnaireDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitQuestionnaire">
          提交
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showStatisticsDialog" title="问卷统计详情" width="800px">
      <div v-if="currentStatistics">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="问卷标题">{{ currentStatistics.templateTitle }}</el-descriptions-item>
          <el-descriptions-item label="总提交数">{{ currentStatistics.totalSubmissions }}</el-descriptions-item>
          <el-descriptions-item label="已完成">{{ currentStatistics.completedSubmissions }}</el-descriptions-item>
          <el-descriptions-item label="待处理">{{ currentStatistics.pendingSubmissions }}</el-descriptions-item>
          <el-descriptions-item label="完成率">{{ currentStatistics.completionRate?.toFixed(1) }}%</el-descriptions-item>
          <el-descriptions-item label="最近提交">
            {{ currentStatistics.lastSubmissionTime ? new Date(currentStatistics.lastSubmissionTime).toLocaleString() : '-' }}
          </el-descriptions-item>
        </el-descriptions>
        <el-divider>问题统计</el-divider>
        <el-table :data="currentStatistics.questionStatistics" stripe>
          <el-table-column prop="questionText" label="问题" min-width="200" />
          <el-table-column prop="questionType" label="类型" width="100" />
          <el-table-column prop="totalResponses" label="回答数" width="80" />
          <el-table-column prop="mostCommonAnswer" label="最常见答案" width="120" />
          <el-table-column label="答案分布" min-width="200">
            <template #default="{ row }">
              <div v-for="(count, answer) in row.optionDistribution" :key="answer" class="distribution-item">
                {{ answer }}: {{ count }}
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="showDetailDialog" title="问卷详情" width="700px">
      <div v-if="currentQuestionnaire">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="问卷模板">{{ currentQuestionnaire.templateTitle }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentQuestionnaire.status === 'completed' ? 'success' : 'info'">
              {{ currentQuestionnaire.status === 'completed' ? '已完成' : currentQuestionnaire.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">
            {{ new Date(currentQuestionnaire.createdAt).toLocaleString() }}
          </el-descriptions-item>
          <el-descriptions-item label="完成时间">
            {{ currentQuestionnaire.completedAt ? new Date(currentQuestionnaire.completedAt).toLocaleString() : '-' }}
          </el-descriptions-item>
        </el-descriptions>
        <el-divider>答案</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item v-for="(value, key) in parseAnswers(currentQuestionnaire.answers)" :key="key" :label="`问题${key}`">
            {{ value }}
          </el-descriptions-item>
        </el-descriptions>
        <template v-if="currentQuestionnaire.aiAnalysis">
          <el-divider>AI分析结果</el-divider>
          <el-card shadow="never">
            <pre>{{ JSON.stringify(JSON.parse(currentQuestionnaire.aiAnalysis), null, 2) }}</pre>
          </el-card>
        </template>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, MagicStick } from '@element-plus/icons-vue'
import { 
  questionnairesApi, 
  type QuestionnaireTemplate, 
  type UserQuestionnaire,
  type QuestionnaireStatistics,
  type CreateTemplateRequest,
  type CreateQuestionRequest
} from '@/api/questionnaires'
import { aiApi } from '@/api/health'

const activeTab = ref('templates')
const loading = ref(false)
const templates = ref<QuestionnaireTemplate[]>([])
const myQuestionnaires = ref<UserQuestionnaire[]>([])
const statistics = ref<QuestionnaireStatistics[]>([])

const showGenerateDialog = ref(false)
const showCreateDialog = ref(false)
const showQuestionnaireDialog = ref(false)
const showStatisticsDialog = ref(false)
const showDetailDialog = ref(false)

const generating = ref(false)
const saving = ref(false)
const submitting = ref(false)

const currentTemplate = ref<QuestionnaireTemplate | null>(null)
const currentQuestionnaire = ref<UserQuestionnaire | null>(null)
const currentStatistics = ref<QuestionnaireStatistics | null>(null)
const editingTemplate = ref<QuestionnaireTemplate | null>(null)

const answers = ref<Record<string, any>>({})

const generateForm = ref({
  disease_type: '',
  focus_areas_str: ''
})

const templateForm = ref<CreateTemplateRequest>({
  title: '',
  description: '',
  category: '',
  diseaseType: '',
  version: '1.0',
  questionList: []
})

onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const [templatesRes, questionnairesRes, statsRes] = await Promise.all([
      questionnairesApi.getTemplates(),
      questionnairesApi.getMyQuestionnaires(),
      questionnairesApi.getAllStatistics()
    ])
    templates.value = templatesRes.data
    myQuestionnaires.value = questionnairesRes.data
    statistics.value = statsRes.data
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

async function generateQuestionnaire() {
  generating.value = true
  try {
    const focus_areas = generateForm.value.focus_areas_str
      ? generateForm.value.focus_areas_str.split(',').map(s => s.trim())
      : undefined

    const response = await aiApi.generateQuestionnaire(
      generateForm.value.disease_type,
      focus_areas
    )

    const newTemplate = response.data as any
    await questionnairesApi.createTemplate(newTemplate)
    showGenerateDialog.value = false
    generateForm.value = { disease_type: '', focus_areas_str: '' }
    ElMessage.success('问卷生成成功!')
    await loadData()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '生成问卷失败')
  } finally {
    generating.value = false
  }
}

function editTemplate(template: QuestionnaireTemplate) {
  editingTemplate.value = template
  templateForm.value = {
    title: template.title,
    description: template.description || '',
    category: template.category || '',
    diseaseType: template.diseaseType || '',
    version: template.version || '1.0',
    questionList: template.questionList?.map(q => ({
      templateId: template.id,
      questionText: q.questionText,
      questionType: q.questionType,
      options: q.options,
      required: q.required,
      orderNum: q.orderNum
    })) || []
  }
  showCreateDialog.value = true
}

async function saveTemplate() {
  saving.value = true
  try {
    if (editingTemplate.value) {
      await questionnairesApi.updateTemplate(editingTemplate.value.id, templateForm.value)
      ElMessage.success('问卷模板更新成功!')
    } else {
      await questionnairesApi.createTemplate(templateForm.value)
      ElMessage.success('问卷模板创建成功!')
    }
    showCreateDialog.value = false
    resetTemplateForm()
    await loadData()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '保存失败')
  } finally {
    saving.value = false
  }
}

function resetTemplateForm() {
  editingTemplate.value = null
  templateForm.value = {
    title: '',
    description: '',
    category: '',
    diseaseType: '',
    version: '1.0',
    questionList: []
  }
}

function addQuestion() {
  templateForm.value.questionList?.push({
    templateId: editingTemplate.value?.id || 0,
    questionText: '',
    questionType: 'SINGLE_CHOICE',
    required: true,
    orderNum: templateForm.value.questionList?.length || 0
  })
}

function removeQuestion(index: number) {
  templateForm.value.questionList?.splice(index, 1)
}

async function createNewVersion(template: QuestionnaireTemplate) {
  try {
    await ElMessageBox.confirm('确定要基于当前模板创建新版本吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await questionnairesApi.createNewVersion(template.id)
    ElMessage.success('新版本创建成功!')
    await loadData()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.detail || '创建新版本失败')
    }
  }
}

function startQuestionnaire(template: QuestionnaireTemplate) {
  currentTemplate.value = template
  answers.value = {}
  showQuestionnaireDialog.value = true
}

async function submitQuestionnaire() {
  submitting.value = true
  try {
    await questionnairesApi.submitQuestionnaire({
      template_id: currentTemplate.value!.id,
      answers: JSON.stringify(answers.value),
      status: 'completed'
    })
    showQuestionnaireDialog.value = false
    ElMessage.success('问卷提交成功!')
    await loadData()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '提交失败')
  } finally {
    submitting.value = false
  }
}

function viewQuestionnaire(q: UserQuestionnaire) {
  currentQuestionnaire.value = q
  showDetailDialog.value = true
}

async function analyzeQuestionnaire(q: UserQuestionnaire) {
  try {
    await questionnairesApi.analyzeQuestionnaire(q.id)
    ElMessage.success('AI分析完成!')
    await loadData()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || 'AI分析失败')
  }
}

function viewStatistics(template: QuestionnaireTemplate) {
  loadAndShowStatistics(template.id)
}

function viewStatisticsDetail(stat: QuestionnaireStatistics) {
  currentStatistics.value = stat
  showStatisticsDialog.value = true
}

async function loadAndShowStatistics(templateId: number) {
  try {
    const res = await questionnairesApi.getTemplateStatistics(templateId)
    currentStatistics.value = res.data
    showStatisticsDialog.value = true
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '获取统计数据失败')
  }
}

function parseOptions(options?: string): string[] {
  if (!options) return []
  try {
    return JSON.parse(options)
  } catch {
    return []
  }
}

function parseAnswers(answers?: string): Record<string, any> {
  if (!answers) return {}
  try {
    return JSON.parse(answers)
  } catch {
    return {}
  }
}
</script>

<style scoped lang="scss">
.questionnaires {
  padding: 0;
}

.tabs-container {
  background: var(--color-bg-elevated);
  padding: 20px;
  border-radius: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.question-item {
  margin-bottom: 10px;
}

.timeline-card {
  cursor: pointer;
}

.questionnaire-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.questionnaire-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.template-title {
  font-weight: 500;
}

.questionnaire-actions {
  display: flex;
  gap: 10px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-btn {
  margin-top: 10px;
  width: 100%;
}

.distribution-item {
  font-size: 12px;
  color: var(--color-text-secondary);
}
</style>
