<template>
  <div class="questionnaire-create-page">
    <PageHeader :title="isEdit ? $t('questionnaire.editQuestionnaire') : $t('questionnaire.createQuestionnaire')" :subtitle="isEdit ? $t('questionnaire.editQuestionnaireDesc') : $t('questionnaire.createQuestionnaireDesc')">
      <template #actions>
        <el-button @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          {{ $t('common.back') }}
        </el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          <el-icon><Check /></el-icon>
          {{ $t('common.save') }}
        </el-button>
      </template>
    </PageHeader>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="questionnaire-form">
      <el-row :gutter="24">
        <!-- 左侧：基本信息 -->
        <el-col :span="8">
          <el-card shadow="never" class="info-card">
            <template #header>
              <div class="card-header">
                <el-icon><Setting /></el-icon>
                <span>{{ $t('questionnaire.basicInfo') }}</span>
              </div>
            </template>

            <el-form-item :label="$t('questionnaire.templateTitle')" prop="title">
              <el-input v-model="form.title" :placeholder="$t('common.pleaseInput')" maxlength="100" show-word-limit />
            </el-form-item>

            <el-form-item :label="$t('questionnaire.description')" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="3" :placeholder="$t('common.pleaseInput')" maxlength="500" show-word-limit />
            </el-form-item>

            <el-form-item :label="$t('questionnaire.diseaseType')" prop="diseaseType">
              <el-select v-model="form.diseaseType" :placeholder="$t('common.pleaseSelect')" filterable allow-create clearable style="width: 100%">
                <el-option v-for="dt in diseaseTypes" :key="dt" :label="dt" :value="dt" />
              </el-select>
            </el-form-item>

            <el-form-item :label="$t('questionnaire.category')" prop="category">
              <el-select v-model="form.category" :placeholder="$t('common.pleaseSelect')" filterable allow-create clearable style="width: 100%">
                <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
              </el-select>
            </el-form-item>

            <el-form-item :label="$t('questionnaire.version')" prop="version">
              <el-input v-model="form.version" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-card>
        </el-col>

        <!-- 右侧：问题列表 -->
        <el-col :span="16">
          <el-card shadow="never" class="questions-card">
            <template #header>
              <div class="card-header">
                <div class="left">
                  <el-icon><List /></el-icon>
                  <span>{{ $t('questionnaire.questionsList') }}</span>
                  <el-tag type="info" size="small">{{ form.questionList.length }} {{ $t('questionnaire.questionCount') }}</el-tag>
                </div>
                <el-button type="primary" size="small" @click="addQuestion">
                  <el-icon><Plus /></el-icon>
                  {{ $t('questionnaire.addQuestion') }}
                </el-button>
              </div>
            </template>

            <div class="questions-container" v-if="form.questionList.length > 0">
              <draggable
                v-model="form.questionList"
                item-key="id"
                handle=".drag-handle"
                animation="200"
                ghost-class="ghost"
              >
                <template #item="{ element, index }">
                  <div class="question-item">
                    <div class="question-header">
                      <div class="left">
                        <el-icon class="drag-handle"><Rank /></el-icon>
                        <span class="question-number">{{ index + 1 }}</span>
                        <el-tag :type="getQuestionTypeTag(element.questionType)" size="small">
                          {{ getQuestionTypeLabel(element.questionType) }}
                        </el-tag>
                        <el-tag v-if="element.required" type="danger" size="small">{{ $t('questionnaire.required') }}</el-tag>
                      </div>
                      <div class="right">
                        <el-button type="primary" link size="small" @click="editQuestion(index)">
                          <el-icon><Edit /></el-icon>
                        </el-button>
                        <el-button type="danger" link size="small" @click="deleteQuestion(index)">
                          <el-icon><Delete /></el-icon>
                        </el-button>
                      </div>
                    </div>
                    <div class="question-content">{{ element.questionText }}</div>
                    <div class="question-options" v-if="element.options && getParsedOptions(element.options).length > 0">
                      <el-tag v-for="(opt, i) in getParsedOptions(element.options)" :key="i" size="small" class="option-tag">
                        {{ opt.label || opt }}
                      </el-tag>
                    </div>
                  </div>
                </template>
              </draggable>
            </div>

            <el-empty v-else :description="$t('questionnaire.noQuestions')">
              <el-button type="primary" @click="addQuestion">
                <el-icon><Plus /></el-icon>
                {{ $t('questionnaire.addFirstQuestion') }}
              </el-button>
            </el-empty>
          </el-card>
        </el-col>
      </el-row>
    </el-form>

    <!-- 问题编辑弹窗 -->
    <el-dialog
      v-model="questionDialogVisible"
      :title="editingQuestionIndex === -1 ? $t('questionnaire.addQuestion') : $t('questionnaire.editQuestion')"
      width="650px"
      destroy-on-close
      @closed="resetQuestionForm"
    >
      <el-form ref="questionFormRef" :model="questionForm" :rules="questionRules" label-position="top">
        <el-form-item :label="$t('questionnaire.questionType')" prop="questionType">
          <el-radio-group v-model="questionForm.questionType" @change="handleQuestionTypeChange">
            <el-radio-button value="single">{{ $t('questionnaire.typeSingle') }}</el-radio-button>
            <el-radio-button value="multiple">{{ $t('questionnaire.typeMultiple') }}</el-radio-button>
            <el-radio-button value="text">{{ $t('questionnaire.typeText') }}</el-radio-button>
            <el-radio-button value="number">{{ $t('questionnaire.typeNumber') }}</el-radio-button>
            <el-radio-button value="scale">{{ $t('questionnaire.typeScale') }}</el-radio-button>
            <el-radio-button value="date">{{ $t('questionnaire.typeDate') }}</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item :label="$t('questionnaire.questionContent')" prop="questionText">
          <el-input v-model="questionForm.questionText" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>

        <!-- 选项配置 -->
        <template v-if="['single', 'multiple'].includes(questionForm.questionType)">
          <el-form-item :label="$t('questionnaire.options')">
            <div class="options-editor">
              <div v-for="(opt, index) in questionForm.optionList" :key="index" class="option-row">
                <el-input v-model="opt.label" :placeholder="$t('questionnaire.optionLabel')" />
                <el-input-number v-model="opt.score" :placeholder="$t('questionnaire.score')" :min="0" :max="100" controls-position="right" style="width: 100px" />
                <el-button type="danger" link @click="removeOption(index)" :disabled="questionForm.optionList.length <= 1">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
              <el-button type="primary" link @click="addOption">
                <el-icon><Plus /></el-icon>
                {{ $t('questionnaire.addOption') }}
              </el-button>
            </div>
          </el-form-item>
        </template>

        <!-- 量表配置 -->
        <template v-if="questionForm.questionType === 'scale'">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item :label="$t('questionnaire.minValue')">
                <el-input-number v-model="questionForm.minValue" :min="0" :max="100" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="$t('questionnaire.maxValue')">
                <el-input-number v-model="questionForm.maxValue" :min="1" :max="100" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item :label="$t('questionnaire.minLabel')">
            <el-input v-model="questionForm.minLabel" :placeholder="$t('questionnaire.minLabelPlaceholder')" />
          </el-form-item>
          <el-form-item :label="$t('questionnaire.maxLabel')">
            <el-input v-model="questionForm.maxLabel" :placeholder="$t('questionnaire.maxLabelPlaceholder')" />
          </el-form-item>
        </template>

        <!-- 数字配置 -->
        <template v-if="questionForm.questionType === 'number'">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item :label="$t('questionnaire.minValue')">
                <el-input-number v-model="questionForm.minValue" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item :label="$t('questionnaire.maxValue')">
                <el-input-number v-model="questionForm.maxValue" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item :label="$t('questionnaire.unit')">
            <el-input v-model="questionForm.unit" :placeholder="$t('questionnaire.unitPlaceholder')" />
          </el-form-item>
        </template>

        <el-form-item :label="$t('questionnaire.required')">
          <el-switch v-model="questionForm.required" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="questionDialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="saveQuestion">{{ $t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { ArrowLeft, Check, Setting, List, Plus, Edit, Delete, Rank } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import PageHeader from '@/components/common/PageHeader.vue'
import { questionnaireApi } from '@/api/questionnaire'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const formRef = ref<FormInstance>()
const questionFormRef = ref<FormInstance>()
const saving = ref(false)
const questionDialogVisible = ref(false)
const editingQuestionIndex = ref(-1)
const diseaseTypes = ref<string[]>(['高血压', '糖尿病', '冠心病', '脑卒中', '慢阻肺', '肿瘤', '其他'])
const categories = ref<string[]>(['健康评估', '慢病管理', '随访调查', '满意度调查', '其他'])

// 问卷表单
const form = reactive({
  title: '',
  description: '',
  diseaseType: '',
  category: '',
  version: '1.0',
  questionList: [] as any[]
})

// 问题表单
const questionForm = reactive({
  questionType: 'single',
  questionText: '',
  options: '',
  optionList: [{ label: '', score: 0 }] as { label: string; score: number }[],
  required: true,
  minValue: 0,
  maxValue: 10,
  minLabel: '',
  maxLabel: '',
  unit: ''
})

// 表单校验规则
const rules: FormRules = {
  title: [{ required: true, message: t('common.pleaseInput'), trigger: 'blur' }],
  category: [{ required: true, message: t('common.pleaseSelect'), trigger: 'change' }]
}

const questionRules: FormRules = {
  questionType: [{ required: true, message: t('common.pleaseSelect'), trigger: 'change' }],
  questionText: [{ required: true, message: t('common.pleaseInput'), trigger: 'blur' }]
}

// 问题类型标签
function getQuestionTypeTag(type: string) {
  const map: Record<string, string> = {
    single: 'primary',
    multiple: 'success',
    text: 'warning',
    number: 'info',
    scale: 'danger',
    date: ''
  }
  return map[type] || ''
}

function getQuestionTypeLabel(type: string) {
  const map: Record<string, string> = {
    single: t('questionnaire.typeSingle'),
    multiple: t('questionnaire.typeMultiple'),
    text: t('questionnaire.typeText'),
    number: t('questionnaire.typeNumber'),
    scale: t('questionnaire.typeScale'),
    date: t('questionnaire.typeDate')
  }
  return map[type] || type
}

function getParsedOptions(options: string) {
  try {
    return JSON.parse(options) || []
  } catch {
    return []
  }
}

// 问题操作
function addQuestion() {
  editingQuestionIndex.value = -1
  resetQuestionForm()
  questionDialogVisible.value = true
}

function editQuestion(index: number) {
  editingQuestionIndex.value = index
  const question = form.questionList[index]
  Object.assign(questionForm, {
    questionType: question.questionType,
    questionText: question.questionText,
    required: question.required,
    options: question.options || '',
    optionList: question.options ? JSON.parse(question.options) : [{ label: '', score: 0 }],
    minValue: question.minValue || 0,
    maxValue: question.maxValue || 10,
    minLabel: question.minLabel || '',
    maxLabel: question.maxLabel || '',
    unit: question.unit || ''
  })
  questionDialogVisible.value = true
}

async function deleteQuestion(index: number) {
  try {
    await ElMessageBox.confirm(t('messages.confirmDelete'), t('common.tip'), { type: 'warning' })
    form.questionList.splice(index, 1)
  } catch {}
}

function resetQuestionForm() {
  Object.assign(questionForm, {
    questionType: 'single',
    questionText: '',
    options: '',
    optionList: [{ label: '', score: 0 }],
    required: true,
    minValue: 0,
    maxValue: 10,
    minLabel: '',
    maxLabel: '',
    unit: ''
  })
}

function handleQuestionTypeChange() {
  if (questionForm.questionType === 'scale') {
    questionForm.minValue = 0
    questionForm.maxValue = 10
  } else if (questionForm.questionType === 'number') {
    questionForm.minValue = 0
    questionForm.maxValue = 100
  }
}

function addOption() {
  questionForm.optionList.push({ label: '', score: 0 })
}

function removeOption(index: number) {
  questionForm.optionList.splice(index, 1)
}

function saveQuestion() {
  questionFormRef.value?.validate(async (valid) => {
    if (!valid) return

    // 构建选项JSON
    let options = ''
    if (['single', 'multiple'].includes(questionForm.questionType)) {
      const validOptions = questionForm.optionList.filter(o => o.label.trim())
      if (validOptions.length === 0) {
        ElMessage.warning(t('questionnaire.pleaseAddOption'))
        return
      }
      options = JSON.stringify(validOptions)
    } else if (questionForm.questionType === 'scale') {
      options = JSON.stringify({
        min: questionForm.minValue,
        max: questionForm.maxValue,
        minLabel: questionForm.minLabel,
        maxLabel: questionForm.maxLabel
      })
    } else if (questionForm.questionType === 'number') {
      options = JSON.stringify({
        min: questionForm.minValue,
        max: questionForm.maxValue,
        unit: questionForm.unit
      })
    }

    const questionData = {
      id: Date.now(), // 临时ID
      questionType: questionForm.questionType,
      questionText: questionForm.questionText,
      options,
      required: questionForm.required,
      orderNum: editingQuestionIndex.value === -1 ? form.questionList.length + 1 : editingQuestionIndex.value + 1
    }

    if (editingQuestionIndex.value === -1) {
      form.questionList.push(questionData)
    } else {
      form.questionList[editingQuestionIndex.value] = questionData
    }

    questionDialogVisible.value = false
    ElMessage.success(t('messages.operationSuccess'))
  })
}

// 保存问卷
async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  if (form.questionList.length === 0) {
    ElMessage.warning(t('questionnaire.pleaseAddQuestion'))
    return
  }

  saving.value = true
  try {
    const data = {
      title: form.title,
      description: form.description,
      diseaseType: form.diseaseType,
      category: form.category,
      version: form.version,
      questionList: form.questionList.map((q, index) => ({
        ...q,
        orderNum: index + 1
      }))
    }

    if (isEdit.value) {
      await questionnaireApi.updateTemplate(Number(route.params.id), data)
    } else {
      await questionnaireApi.createTemplate(data)
    }

    ElMessage.success(t('messages.saveSuccess'))
    handleBack()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || t('messages.saveFailed'))
  } finally {
    saving.value = false
  }
}

function handleBack() {
  router.push('/questionnaire')
}

// 加载问卷详情（编辑模式）
async function loadQuestionnaire() {
  if (!isEdit.value) return

  try {
    const response = await questionnaireApi.getTemplate(Number(route.params.id))
    const data = response.data as any
    Object.assign(form, {
      title: data.title,
      description: data.description,
      diseaseType: data.diseaseType,
      category: data.category,
      version: data.version,
      questionList: data.questionList || []
    })
  } catch (error) {
    ElMessage.error(t('messages.loadFailed'))
    handleBack()
  }
}

onMounted(() => {
  loadQuestionnaire()
})
</script>

<style scoped>
.questionnaire-create-page {
  padding: 0;
}

.questionnaire-form {
  margin-top: 16px;
}

.info-card,
.questions-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.card-header .left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-header .el-icon {
  font-size: 18px;
}

.questions-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.question-item {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.2s;
}

.question-item:hover {
  background: #ecf5ff;
}

.question-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.question-header .left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.drag-handle {
  cursor: move;
  color: #909399;
}

.question-number {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  color: #fff;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 600;
}

.question-content {
  font-size: 14px;
  color: #303133;
  line-height: 1.5;
}

.question-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.option-tag {
  background: #fff;
  border: 1px solid #dcdfe6;
}

.ghost {
  opacity: 0.5;
  background: #c8ebfb;
}

.options-editor {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.option-row .el-input {
  flex: 1;
}
</style>
