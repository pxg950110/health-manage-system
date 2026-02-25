<template>
  <div class="questionnaires">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>Questionnaire Templates</span>
              <el-button type="primary" @click="showGenerateDialog = true">
                <el-icon><MagicStick /></el-icon>
                AI Generate
              </el-button>
            </div>
          </template>
          <el-table :data="templates" stripe>
            <el-table-column prop="title" label="Title" />
            <el-table-column prop="disease_type" label="Disease Type" />
            <el-table-column label="Questions">
              <template #default="{ row }">
                {{ row.questions?.length || 0 }}
              </template>
            </el-table-column>
            <el-table-column label="Actions" width="200">
              <template #default="{ row }">
                <el-button size="small" @click="startQuestionnaire(row)">
                  Start
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>
            <span>My Questionnaires</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="q in myQuestionnaires"
              :key="q.id"
              :timestamp="new Date(q.created_at).toLocaleString()"
            >
              <el-button link @click="viewQuestionnaire(q)">
                Questionnaire #{{ q.id }}
              </el-button>
              <el-tag :type="q.status === 'completed' ? 'success' : 'info'" size="small">
                {{ q.status }}
              </el-tag>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <!-- AI Generate Dialog -->
    <el-dialog v-model="showGenerateDialog" title="Generate Questionnaire with AI" width="500px">
      <el-form :model="generateForm">
        <el-form-item label="Disease Type">
          <el-input v-model="generateForm.disease_type" placeholder="e.g., Diabetes, Hypertension" />
        </el-form-item>
        <el-form-item label="Focus Areas (optional)">
          <el-input
            v-model="generateForm.focus_areas_str"
            type="textarea"
            placeholder="e.g., symptoms, risk factors, lifestyle"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showGenerateDialog = false">Cancel</el-button>
        <el-button type="primary" :loading="generating" @click="generateQuestionnaire">
          Generate
        </el-button>
      </template>
    </el-dialog>

    <!-- Questionnaire Dialog -->
    <el-dialog v-model="showQuestionnaireDialog" :title="currentTemplate?.title" width="600px">
      <el-form :model="answers" label-width="200px">
        <el-form-item
          v-for="q in currentTemplate?.questions"
          :key="q.id"
          :label="q.question"
          :required="q.required"
        >
          <el-input
            v-if="q.type === 'text'"
            v-model="answers[q.id]"
            type="textarea"
          />
          <el-select v-else-if="q.type === 'multiple_choice'" v-model="answers[q.id]">
            <el-option
              v-for="opt in q.options"
              :key="opt"
              :label="opt"
              :value="opt"
            />
          </el-select>
          <el-radio-group v-else-if="q.type === 'yes_no'" v-model="answers[q.id]">
            <el-radio label="Yes">Yes</el-radio>
            <el-radio label="No">No</el-radio>
          </el-radio-group>
          <el-slider v-else-if="q.type === 'scale'" v-model="answers[q.id]" :max="10" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showQuestionnaireDialog = false">Cancel</el-button>
        <el-button type="primary" :loading="submitting" @click="submitQuestionnaire">
          Submit
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { questionnairesApi, type QuestionnaireTemplate } from '@/api/questionnaires'
import { aiApi } from '@/api/health'

const templates = ref<QuestionnaireTemplate[]>([])
const myQuestionnaires = ref([])
const showGenerateDialog = ref(false)
const showQuestionnaireDialog = ref(false)
const generating = ref(false)
const submitting = ref(false)
const currentTemplate = ref<QuestionnaireTemplate | null>(null)
const answers = ref<Record<string, any>>({})

const generateForm = ref({
  disease_type: '',
  focus_areas_str: ''
})

onMounted(async () => {
  await loadData()
})

async function loadData() {
  try {
    const [templatesRes, questionnairesRes] = await Promise.all([
      questionnairesApi.getTemplates(),
      questionnairesApi.getMyQuestionnaires()
    ])
    templates.value = templatesRes.data
    myQuestionnaires.value = questionnairesRes.data
  } catch (error) {
    ElMessage.error('Failed to load data')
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
    ElMessage.success('Questionnaire generated successfully!')
    await loadData()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || 'Failed to generate questionnaire')
  } finally {
    generating.value = false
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
      answers: answers.value
    })
    showQuestionnaireDialog.value = false
    ElMessage.success('Questionnaire submitted successfully!')
    await loadData()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || 'Failed to submit questionnaire')
  } finally {
    submitting.value = false
  }
}

function viewQuestionnaire(q: any) {
  // View questionnaire details
  console.log(q)
}
</script>

<style scoped>
.questionnaires {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}
</style>
