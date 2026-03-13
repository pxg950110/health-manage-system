<template>
  <div class="patient-management">
    <div class="page-header">
      <div class="header-content">
        <h1>{{ $t('management.patientManagement') }}</h1>
        <p class="subtitle">{{ $t('management.patientManagementDesc') }}</p>
      </div>
      <div class="header-actions">
        <button class="btn-chat" @click="startChatSearch">
          <el-icon><ChatDotRound /></el-icon>
          {{ $t('management.chatSearch') || '对话式检索' }}
        </button>
        <button class="btn-primary" @click="handleAddPatient">
          <el-icon><Plus /></el-icon>
          {{ $t('management.addPatient') }}
        </button>
      </div>
    </div>

    <div class="stats-cards">
      <div class="stat-card" v-for="stat in patientStats" :key="stat.key">
        <div class="stat-icon" :class="stat.class">
          <el-icon :size="24">
            <User v-if="stat.icon === 'User'" />
            <FirstAidKit v-else-if="stat.icon === 'FirstAidKit'" />
            <DocumentChecked v-else-if="stat.icon === 'DocumentChecked'" />
            <Notebook v-else-if="stat.icon === 'Notebook'" />
            <User v-else />
          </el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stat.value }}</span>
          <span class="stat-label">{{ $t(stat.label) }}</span>
        </div>
      </div>
    </div>

    <div class="search-section">
      <div class="search-form">
        <div class="form-item">
          <el-input v-model="searchForm.name" :placeholder="$t('management.patientName')" clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
        <div class="form-item">
          <el-input v-model="searchForm.patientNo" :placeholder="$t('management.patientNo')" clearable />
        </div>
        <div class="form-item">
          <el-input v-model="searchForm.phone" :placeholder="$t('management.phone')" clearable />
        </div>
        <div class="form-item">
          <el-select v-model="searchForm.status" :placeholder="$t('management.status')" clearable>
            <el-option :label="$t('management.statusActive')" value="active" />
            <el-option :label="$t('management.statusHospitalized')" value="hospitalized" />
            <el-option :label="$t('management.statusDischarged')" value="discharged" />
          </el-select>
        </div>
        <div class="form-item">
          <el-select v-model="searchForm.riskLevel" :placeholder="$t('management.riskLevel')" clearable>
            <el-option :label="$t('questionnaire.low')" value="low" />
            <el-option :label="$t('questionnaire.medium')" value="medium" />
            <el-option :label="$t('questionnaire.high')" value="high" />
            <el-option :label="$t('management.critical')" value="critical" />
          </el-select>
        </div>
        <button class="btn-search" @click="handleSearch">
          <el-icon><Search /></el-icon>
          {{ $t('common.search') }}
        </button>
        <button class="btn-reset" @click="handleReset">{{ $t('common.reset') }}</button>
      </div>
    </div>

    <!-- AI 语义搜索 -->
    <div class="ai-search-section">
      <div class="ai-search-header">
        <el-icon class="ai-icon"><MagicStick /></el-icon>
        <span>{{ $t('management.aiSearch') || 'AI 智能搜索' }}</span>
        <el-tooltip :content="$t('management.aiSearchTooltip') || '使用自然语言描述您要查找的患者，如：查找60岁以上患有高血压的患者'" placement="top">
          <el-icon class="help-icon"><QuestionFilled /></el-icon>
        </el-tooltip>
      </div>
      <div class="ai-search-input-wrapper">
        <el-input
          v-model="aiSearchQuery"
          :placeholder="$t('management.aiSearchPlaceholder') || '输入自然语言描述，如：老年高血压患者'"
          class="ai-search-input"
          @keyup.enter="handleAISearch"
          clearable
        >
          <template #prefix>
            <el-icon class="ai-prefix-icon"><Search /></el-icon>
          </template>
          <template #append>
            <el-button :icon="MagicStick" @click="handleAISearch" :loading="aiSearching" type="primary">
              {{ $t('management.aiSearchBtn') || 'AI 搜索' }}
            </el-button>
          </template>
        </el-input>
      </div>
      <!-- AI 搜索结果 -->
      <div v-if="aiSearchResults.length > 0" class="ai-search-results">
        <div class="ai-search-meta">
          <span class="result-count">{{ $t('management.foundResults') || '找到' }} {{ aiSearchResults.length }} {{ $t('management.results') || '条结果' }}</span>
          <span class="search-duration">{{ aiSearchDuration }}ms</span>
        </div>
        <!-- 解析的查询意图 -->
        <div v-if="aiSearchIntent.conditions?.length" class="ai-search-intent">
          <span class="intent-label">{{ $t('management.searchIntent') || '搜索意图' }}:</span>
          <el-tag v-for="cond in aiSearchIntent.conditions" :key="cond.field" size="small" class="intent-tag">
            {{ cond.displayText }}
          </el-tag>
        </div>
        <!-- 结果列表 -->
        <div class="ai-result-list">
          <div v-for="patient in aiSearchResults" :key="patient.id" class="ai-result-item" @click="viewPatient(patient)">
            <div class="result-main">
              <div class="result-name">{{ patient.name }}</div>
              <div class="result-info">
                <span class="patient-no">{{ patient.patientNo }}</span>
                <span class="separator">|</span>
                <span class="age-gender">
                  {{ patient.gender === 'male' ? $t('common.male') : $t('common.female') }}
                  {{ patient.age }}{{ $t('management.ageUnit') || '岁' }}
                </span>
                <span v-if="patient.phone" class="separator">|</span>
                <span v-if="patient.phone" class="phone">{{ patient.phone }}</span>
              </div>
            </div>
            <div class="result-match">
              <div class="match-score">
                <el-progress :percentage="Math.round(patient.score * 100)" :stroke-width="6" :show-text="false" :color="getScoreColor(patient.score)" />
                <span class="score-text">{{ Math.round(patient.score * 100) }}%</span>
              </div>
              <div class="match-reason">{{ patient.reason }}</div>
              <div v-if="patient.highlights?.length" class="match-highlights">
                <span v-for="hl in patient.highlights.slice(0, 2)" :key="hl.field" class="highlight-tag">
                  <span class="highlight-label">{{ hl.label }}:</span>
                  <span class="highlight-value">{{ hl.matchedText }}</span>
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="table-section">
      <el-table :data="patients" v-loading="loading" stripe class="data-table">
        <el-table-column prop="patientNo" :label="$t('management.patientNo')" width="120" />
        <el-table-column prop="name" :label="$t('management.patientName')" width="100">
          <template #default="{ row }">
            <span class="patient-name" @click="viewPatient(row)">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('management.gender')" width="60">
          <template #default="{ row }">
            {{ row.gender === 'male' ? $t('common.male') : row.gender === 'female' ? $t('common.female') : '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="$t('management.age')" width="60">
          <template #default="{ row }">{{ row.age || '-' }}</template>
        </el-table-column>
        <el-table-column prop="phone" :label="$t('management.phone')" width="120" />
        <el-table-column :label="$t('management.status')" width="100">
          <template #default="{ row }">
            <span class="status-tag" :class="row.status">{{ getStatusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('management.riskLevel')" width="100">
          <template #default="{ row }">
            <span class="risk-tag" :class="row.riskLevel">{{ getRiskText(row.riskLevel) }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('management.tags')" min-width="150">
          <template #default="{ row }">
            <div class="tags-cell">
              <span v-for="tag in row.tags?.slice(0, 3)" :key="tag.id" class="tag-item" :style="{ background: tag.color }">
                {{ tag.name }}
              </span>
              <span v-if="row.tags?.length > 3" class="tag-more">+{{ row.tags.length - 3 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.operation')" width="180" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <button class="action-btn view" @click="viewPatient(row)">
                <el-icon><View /></el-icon>
              </button>
              <button class="action-btn edit" @click="editPatient(row)">
                <el-icon><Edit /></el-icon>
              </button>
              <button class="action-btn chronic" @click="viewChronicRecords(row)">
                <el-icon><Document /></el-icon>
              </button>
              <el-dropdown trigger="click" @command="(cmd: string) => handleCommand(cmd, row)">
                <button class="action-btn more">
                  <el-icon><More /></el-icon>
                </button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="followUp">{{ $t('management.addFollowUp') }}</el-dropdown-item>
                    <el-dropdown-item command="tags">{{ $t('management.manageTags') }}</el-dropdown-item>
                    <el-dropdown-item command="archive" divided>{{ $t('management.archive') }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-section">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadPatients"
          @current-change="loadPatients"
        />
      </div>
    </div>

    <el-dialog
      v-model="showCreateDialog"
      :title="editingPatient ? $t('management.editPatient') : $t('management.addPatient')"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="patientFormRef"
        :model="patientForm"
        :rules="patientFormRules"
        label-width="100px"
        class="patient-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.patientName')" prop="name">
              <el-input v-model="patientForm.name" :placeholder="$t('common.pleaseInput')" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.patientNo')">
              <el-input v-model="patientForm.patientNo" :placeholder="$t('management.autoGenerate')" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.gender')" prop="gender">
              <el-radio-group v-model="patientForm.gender">
                <el-radio value="male">{{ $t('common.male') }}</el-radio>
                <el-radio value="female">{{ $t('common.female') }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.birthDate')">
              <el-date-picker
                v-model="patientForm.birthDate"
                type="date"
                style="width: 100%"
                :placeholder="$t('common.pleaseSelect')"
                value-format="YYYY-MM-DD"
                :disabled-date="disabledDate"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.phone')" prop="phone">
              <el-input v-model="patientForm.phone" :placeholder="$t('common.pleaseInput')" clearable maxlength="11" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.bloodType')">
              <el-select v-model="patientForm.bloodType" style="width: 100%" :placeholder="$t('common.pleaseSelect')" clearable>
                <el-option label="A" value="A" />
                <el-option label="B" value="B" />
                <el-option label="AB" value="AB" />
                <el-option label="O" value="O" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.status')" prop="status">
              <el-select v-model="patientForm.status" style="width: 100%" :placeholder="$t('common.pleaseSelect')">
                <el-option :label="$t('management.statusActive')" value="active" />
                <el-option :label="$t('management.statusHospitalized')" value="hospitalized" />
                <el-option :label="$t('management.statusDischarged')" value="discharged" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.riskLevel')" prop="riskLevel">
              <el-select v-model="patientForm.riskLevel" style="width: 100%" :placeholder="$t('common.pleaseSelect')">
                <el-option :label="$t('questionnaire.low')" value="low" />
                <el-option :label="$t('questionnaire.medium')" value="medium" />
                <el-option :label="$t('questionnaire.high')" value="high" />
                <el-option :label="$t('management.critical')" value="critical" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.department')">
              <el-select
                v-model="patientForm.departmentId"
                style="width: 100%"
                :placeholder="$t('common.pleaseSelect')"
                clearable
                filterable
                :loading="loadingDepartments"
              >
                <el-option
                  v-for="dept in departments"
                  :key="dept.id"
                  :label="dept.name"
                  :value="dept.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.emergencyContact')">
              <el-input v-model="patientForm.emergencyContact" :placeholder="$t('common.pleaseInput')" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.emergencyPhone')">
              <el-input v-model="patientForm.emergencyPhone" :placeholder="$t('common.pleaseInput')" clearable maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="$t('management.address')">
          <el-input v-model="patientForm.address" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleCancelForm">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="savePatient" :loading="saving">{{ $t('common.save') }}</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="showPatientDetail" :title="$t('management.patientDetail')" size="600px">
      <div class="patient-detail" v-if="currentPatient">
        <div class="detail-header">
          <div class="avatar">
            {{ currentPatient.name?.[0] }}
          </div>
          <div class="info">
            <h2>{{ currentPatient.name }}</h2>
            <p>{{ currentPatient.patientNo }}</p>
          </div>
          <div class="status-badges">
            <span class="status-tag" :class="currentPatient.status">{{ getStatusText(currentPatient.status) }}</span>
            <span class="risk-tag" :class="currentPatient.riskLevel">{{ getRiskText(currentPatient.riskLevel) }}</span>
          </div>
        </div>
        
        <el-descriptions :column="2" border class="detail-info">
          <el-descriptions-item :label="$t('management.gender')">
            {{ currentPatient.gender === 'male' ? $t('common.male') : $t('common.female') }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('management.age')">{{ currentPatient.age }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.phone')">{{ currentPatient.phone }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.bloodType')">{{ currentPatient.bloodType }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.address')" :span="2">{{ currentPatient.address }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.emergencyContact')">{{ currentPatient.emergencyContact }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.emergencyPhone')">{{ currentPatient.emergencyPhone }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <h3>{{ $t('management.chronicDiseases') }}</h3>
          <div class="chronic-list" v-if="chronicRecords.length">
            <div v-for="record in chronicRecords" :key="record.id" class="chronic-item">
              <span class="disease-name">{{ record.diseaseName || '未命名疾病' }}</span>
              <span class="disease-status">{{ record.status }}</span>
            </div>
          </div>
          <el-empty v-else :description="$t('management.noChronicRecords')" />
        </div>
      </div>
    </el-drawer>

    <!-- 对话式检索抽屉 -->
    <el-drawer v-model="showChatDrawer" :title="$t('management.chatSearch') || '对话式检索'" size="450px" class="chat-drawer">
      <div class="chat-container">
        <div class="chat-messages" ref="chatMessagesRef">
          <div v-for="(msg, index) in chatMessages" :key="index" :class="['chat-message', msg.role]">
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'user'"><User /></el-icon>
              <el-icon v-else><Service /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-text" v-html="formatMessage(msg.content)"></div>
              <div v-if="msg.conditions?.descriptions?.length" class="extracted-conditions">
                <div class="condition-title">{{ $t('management.extractedConditions') || '提取的搜索条件' }}:</div>
                <el-tag v-for="desc in msg.conditions.descriptions" :key="desc" size="small" type="info">
                  {{ desc }}
                </el-tag>
              </div>
              <div v-if="msg.conditions && chatSession?.status === 'waiting_confirm'" class="confirm-actions">
                <el-button type="primary" size="small" @click="confirmSearch" :loading="searching">
                  {{ $t('management.confirmSearch') || '确认搜索' }}
                </el-button>
                <el-button size="small" @click="resetChat">
                  {{ $t('management.reset') || '重置' }}
                </el-button>
              </div>
              <div class="message-time">{{ formatTime(msg.timestamp) }}</div>
            </div>
          </div>
          <div v-if="chatTyping" class="chat-message assistant typing">
            <div class="message-avatar">
              <el-icon><Service /></el-icon>
            </div>
            <div class="message-content">
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>
        <div class="search-results" v-if="searchResults.length > 0">
          <div class="results-header">
            <span>{{ $t('management.foundResults') || '找到' }} {{ searchResults.length }} {{ $t('management.results') || '条结果' }}</span>
            <el-button size="small" text @click="showResultsInTable">
              {{ $t('management.showInTable') || '在表格中查看' }}
            </el-button>
          </div>
          <div class="results-list">
            <div v-for="patient in searchResults.slice(0, 5)" :key="patient.id" class="result-item" @click="viewPatient(patient)">
              <div class="result-name">{{ patient.name }}</div>
              <div class="result-info">{{ patient.patientNo }} | {{ patient.age }}{{ $t('management.ageUnit') || '岁' }}</div>
            </div>
          </div>
        </div>
        <div class="chat-input-area">
          <el-input
            v-model="chatInput"
            :placeholder="$t('management.chatInputPlaceholder') || '输入您的搜索需求，如：查找60岁以上患有高血压的患者'"
            @keyup.enter="sendChatMessage"
            :disabled="chatSession?.status === 'executed'"
            clearable
          >
            <template #append>
              <el-button :icon="Promotion" @click="sendChatMessage" :loading="chatSending" />
            </template>
          </el-input>
        </div>
        <div class="quick-queries">
          <span class="quick-label">{{ $t('management.quickQueries') || '快捷查询' }}:</span>
          <el-tag
            v-for="query in quickQueries"
            :key="query"
            size="small"
            @click="chatInput = query; sendChatMessage()"
            class="quick-tag"
          >
            {{ query }}
          </el-tag>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { managementApi, type Patient, type ChronicDisease } from '@/api/management'
import { patientApi, type AISearchRequest, type PatientMatch, type QueryIntent, type PatientMatchHighlight, type ChatSession, type ChatMessage } from '@/api/patient'
import { departmentApi, type Department } from '@/api/department'
import { User, House, Notebook, FirstAidKit, DocumentChecked, MagicStick, QuestionFilled, Search, ChatDotRound, Service, Promotion, Plus, Edit, View, Document, More } from '@element-plus/icons-vue'

const { t } = useI18n()
const router = useRouter()

// 表单引用
const patientFormRef = ref<FormInstance>()

const loading = ref(false)
const saving = ref(false)
const patients = ref<Patient[]>([])
const showCreateDialog = ref(false)
const showPatientDetail = ref(false)
const editingPatient = ref<Patient | null>(null)
const currentPatient = ref<Patient | null>(null)
const chronicRecords = ref<ChronicDisease[]>([])

// 科室列表
const departments = ref<Department[]>([])
const loadingDepartments = ref(false)

const searchForm = reactive({
  name: '',
  patientNo: '',
  phone: '',
  status: '',
  riskLevel: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const patientForm = reactive({
  name: '',
  patientNo: '',
  gender: 'male',
  birthDate: '',
  phone: '',
  bloodType: '',
  emergencyContact: '',
  emergencyPhone: '',
  address: '',
  riskLevel: 'low',
  status: 'active',
  departmentId: undefined as number | undefined
})

// 表单验证规则
const patientFormRules = reactive<FormRules>({
  name: [
    { required: true, message: t('common.pleaseInput') + t('management.patientName'), trigger: 'blur' },
    { min: 2, max: 50, message: t('validation.lengthRange', { min: 2, max: 50 }), trigger: 'blur' }
  ],
  phone: [
    { required: true, message: t('common.pleaseInput') + t('management.phone'), trigger: 'blur' },
    {
      pattern: /^1[3-9]\d{9}$/,
      message: t('validation.invalidPhone'),
      trigger: 'blur'
    }
  ],
  gender: [
    { required: true, message: t('common.pleaseSelect') + t('management.gender'), trigger: 'change' }
  ],
  status: [
    { required: true, message: t('common.pleaseSelect') + t('management.status'), trigger: 'change' }
  ],
  riskLevel: [
    { required: true, message: t('common.pleaseSelect') + t('management.riskLevel'), trigger: 'change' }
  ]
})

const stats = ref({
  totalPatients: 0,
  inpatientVisits: 0,
  outpatientVisits: 0,
  healthExamVisits: 0
})

const iconMap = {
  User, House, Notebook, FirstAidKit, DocumentChecked
}

// AI 搜索状态
const aiSearchQuery = ref('')
const aiSearching = ref(false)
const aiSearchResults = ref<PatientMatch[]>([])
const aiSearchIntent = ref<QueryIntent>({ type: '' })
const aiSearchDuration = ref(0)
const showAISearch = ref(true)

// 对话式检索状态
const showChatDrawer = ref(false)
const chatSession = ref<ChatSession | null>(null)
const chatMessages = ref<ChatMessage[]>([])
const chatInput = ref('')
const chatSending = ref(false)
const chatTyping = ref(false)
const searching = ref(false)
const searchResults = ref<Patient[]>([])
const chatMessagesRef = ref<HTMLElement>()
const quickQueries = ref([
  '高血压患者',
  '糖尿病患者',
  '冠心病患者',
  '60岁以上老年患者',
  '住院患者',
  '高风险患者',
  '男性患者',
  '女性患者',
  'A型血患者'
])

const patientStats = computed(() => [
  { key: 'total', icon: 'User', label: 'patient.totalPatients', value: stats.value.totalPatients, class: 'blue' },
  { key: 'inpatient', icon: 'FirstAidKit', label: 'patient.inpatientVisits', value: stats.value.inpatientVisits, class: 'orange' },
  { key: 'outpatient', icon: 'DocumentChecked', label: 'patient.outpatientVisits', value: stats.value.outpatientVisits, class: 'green' },
  { key: 'exam', icon: 'Notebook', label: 'patient.healthExamVisits', value: stats.value.healthExamVisits, class: 'purple' }
])

function getStatusText(status: string) {
  const map: Record<string, string> = {
    active: t('management.statusActive'),
    hospitalized: t('management.statusHospitalized'),
    discharged: t('management.statusDischarged'),
    archived: t('management.statusArchived')
  }
  return map[status] || status
}

function getRiskText(risk: string) {
  const map: Record<string, string> = {
    low: t('questionnaire.low'),
    medium: t('questionnaire.medium'),
    high: t('questionnaire.high'),
    critical: t('management.critical')
  }
  return map[risk] || risk
}

async function loadPatients() {
  loading.value = true
  try {
    const response = await managementApi.getPatients({
      ...searchForm,
      page: pagination.page - 1,
      size: pagination.size
    })
    // 后端返回 PageResult 结构，使用 records 字段
    patients.value = response.data.records || []
    pagination.total = response.data.total || 0
  } catch (error) {
    console.error('Failed to load patients:', error)
  } finally {
    loading.value = false
  }
}

async function loadStatistics() {
  try {
    // 获取患者统计数据
    const response = await managementApi.getPatientStatistics()
    const data = response.data

    stats.value = {
      totalPatients: data.total || 0,
      inpatientVisits: data.inpatientVisits || 0,
      outpatientVisits: data.outpatientVisits || 0,
      healthExamVisits: data.healthExamVisits || 0
    }
  } catch (error) {
    console.error('Failed to load statistics:', error)
    // 使用默认值
    stats.value = {
      totalPatients: 0,
      inpatientVisits: 156,
      outpatientVisits: 823,
      healthExamVisits: 124
    }
  }
}

// 加载科室列表
async function loadDepartments() {
  loadingDepartments.value = true
  try {
    const response = await departmentApi.getAll()
    departments.value = response || []
  } catch (error) {
    console.error('Failed to load departments:', error)
    ElMessage.error(t('messages.loadDepartmentsFailed'))
    departments.value = []
  } finally {
    loadingDepartments.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  loadPatients()
}

function handleReset() {
  Object.assign(searchForm, { name: '', patientNo: '', phone: '', status: '', riskLevel: '' })
  handleSearch()
}

// 点击新增患者按钮
function handleAddPatient() {
  resetPatientForm()
  showCreateDialog.value = true
}

// AI 搜索函数
async function handleAISearch() {
  const query = aiSearchQuery.value.trim()
  if (!query) {
    ElMessage.warning($t('management.aiSearchEmptyWarning') || '请输入搜索内容')
    return
  }

  aiSearching.value = true
  aiSearchResults.value = []

  try {
    const request: AISearchRequest = {
      query,
      searchType: 'hybrid',
      size: 10,
      includeDetails: false
    }

    const response = await patientApi.aiSearch(request)
    const result = response.data

    aiSearchResults.value = result.patients || []
    aiSearchIntent.value = result.intent || { type: '' }
    aiSearchDuration.value = result.duration || 0

    if (aiSearchResults.value.length === 0) {
      ElMessage.info($t('management.aiSearchNoResults') || '未找到匹配的患者')
    }
  } catch (error) {
    console.error('AI search failed:', error)
    ElMessage.error($t('messages.requestFailed'))
  } finally {
    aiSearching.value = false
  }
}

function getScoreColor(score: number): string {
  if (score >= 0.8) return '#67c23a'
  if (score >= 0.6) return '#e6a23c'
  if (score >= 0.4) return '#f56c6c'
  return 'var(--color-text-tertiary)'
}

function clearAISearch() {
  aiSearchQuery.value = ''
  aiSearchResults.value = []
  aiSearchIntent.value = { type: '' }
}

// 对话式检索函数
async function startChatSearch() {
  showChatDrawer.value = true
  if (!chatSession.value) {
    chatSending.value = true
    try {
      const response = await patientApi.createChatSession()
      chatSession.value = response.data
      chatMessages.value = response.data.messages || []
      await nextTick()
      scrollToBottom()
    } catch (error) {
      console.error('Failed to create chat session:', error)
      ElMessage.error($t('messages.requestFailed'))
    } finally {
      chatSending.value = false
    }
  }
}

async function sendChatMessage() {
  const message = chatInput.value.trim()
  if (!message) return

  if (!chatSession.value) {
    await startChatSearch()
    return
  }

  // 添加用户消息
  chatMessages.value.push({
    role: 'user',
    content: message,
    timestamp: Date.now()
  })

  chatInput.value = ''
  chatSending.value = true
  chatTyping.value = true

  await nextTick()
  scrollToBottom()

  try {
    // 检查是否是确认消息
    const lowerMsg = message.toLowerCase()
    if (lowerMsg.includes('确认') || lowerMsg.includes('搜索') || lowerMsg.includes('confirm') || lowerMsg.includes('search')) {
      await confirmSearch()
      return
    }

    if (lowerMsg.includes('重置') || lowerMsg.includes('reset') || lowerMsg.includes('清除')) {
      resetChat()
      return
    }

    // 发送消息给后端
    const response = await patientApi.sendChatMessage(chatSession.value.sessionId, message)
    chatSession.value = response.data

    // 添加助手回复
    if (response.data.messages && response.data.messages.length > 0) {
      const lastMsg = response.data.messages[response.data.messages.length - 1]
      chatMessages.value.push(lastMsg)
    }

    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error('Failed to send message:', error)
    ElMessage.error($t('messages.requestFailed'))
  } finally {
    chatSending.value = false
    chatTyping.value = false
  }
}

async function confirmSearch() {
  if (!chatSession.value) return

  searching.value = true
  try {
    const response = await patientApi.confirmAndSearch(chatSession.value.sessionId)
    chatSession.value = response.data

    // 添加结果消息
    if (response.data.messages && response.data.messages.length > 0) {
      const lastMsg = response.data.messages[response.data.messages.length - 1]
      chatMessages.value.push(lastMsg)
    }

    // 保存搜索结果
    if (response.data.searchResults?.patients) {
      searchResults.value = response.data.searchResults.patients
    }

    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error('Failed to confirm search:', error)
    ElMessage.error($t('messages.requestFailed'))
  } finally {
    searching.value = false
  }
}

function resetChat() {
  chatSession.value = null
  chatMessages.value = []
  searchResults.value = []
  chatInput.value = ''
}

function showResultsInTable() {
  if (searchResults.value.length > 0) {
    patients.value = searchResults.value
    pagination.total = searchResults.value.length
    showChatDrawer.value = false
  }
}

function formatMessage(content: string): string {
  return content.replace(/\n/g, '<br>')
}

function formatTime(timestamp: number): string {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

function scrollToBottom() {
  if (chatMessagesRef.value) {
    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
  }
}

async function savePatient() {
  // 表单验证
  if (!patientFormRef.value) return

  const valid = await patientFormRef.value.validate().catch(() => false)
  if (!valid) {
    ElMessage.warning(t('validation.pleaseCompleteForm'))
    return
  }

  saving.value = true
  try {
    if (editingPatient.value) {
      await managementApi.updatePatient(editingPatient.value.id, patientForm)
      ElMessage.success(t('messages.updateSuccess'))
    } else {
      await managementApi.createPatient(patientForm)
      ElMessage.success(t('messages.createSuccess'))
    }
    showCreateDialog.value = false
    resetPatientForm()
    loadPatients()
    loadStatistics()
  } catch (error: any) {
    console.error('Failed to save patient:', error)
    const errorMsg = error.response?.data?.message || error.message || t('messages.operationFailed')
    ElMessage.error(errorMsg)
  } finally {
    saving.value = false
  }
}

// 重置患者表单
function resetPatientForm() {
  Object.assign(patientForm, {
    name: '',
    patientNo: '',
    gender: 'male',
    birthDate: '',
    phone: '',
    bloodType: '',
    emergencyContact: '',
    emergencyPhone: '',
    address: '',
    riskLevel: 'low',
    status: 'active',
    departmentId: undefined
  })
  editingPatient.value = null
  patientFormRef.value?.resetFields()
}

// 取消表单
function handleCancelForm() {
  showCreateDialog.value = false
  resetPatientForm()
}

// 禁用未来日期
function disabledDate(time: Date) {
  return time.getTime() > Date.now()
}

function editPatient(patient: Patient) {
  editingPatient.value = patient
  Object.assign(patientForm, {
    name: patient.name,
    patientNo: patient.patientNo,
    gender: patient.gender || 'male',
    birthDate: patient.birthDate,
    phone: patient.phone,
    bloodType: patient.bloodType,
    emergencyContact: patient.emergencyContact,
    emergencyPhone: patient.emergencyPhone,
    address: patient.address,
    riskLevel: patient.riskLevel || 'low',
    status: patient.status || 'active',
    departmentId: patient.departmentId
  })
  showCreateDialog.value = true
}

async function viewPatient(patient: Patient) {
  currentPatient.value = patient
  showPatientDetail.value = true
  
  try {
    const response = await managementApi.getChronicRecords(patient.id)
    chronicRecords.value = response.data
  } catch (error) {
    chronicRecords.value = []
  }
}

function viewChronicRecords(patient: Patient) {
  router.push({ path: '/chronic-management', query: { patientId: patient.id } })
}

async function handleCommand(command: string, patient: Patient) {
  switch (command) {
    case 'followUp':
      router.push({ path: '/chronic-management', query: { patientId: patient.id, action: 'followUp' } })
      break
    case 'tags':
      ElMessage.info('标签管理功能开发中')
      break
    case 'archive':
      try {
        await managementApi.updatePatientStatus(patient.id, 'archived')
        ElMessage.success(t('messages.operationSuccess'))
        loadPatients()
      } catch (error) {
        ElMessage.error(t('messages.operationFailed'))
      }
      break
  }
}

onMounted(() => {
  loadPatients()
  loadStatistics()
  loadDepartments()
})
</script>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap');

.patient-management {
  font-family: 'Plus Jakarta Sans', sans-serif;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 4px 0 0;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 212, 170, 0.4);
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--color-bg-elevated);
  border-radius: 14px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.blue { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.stat-icon.green { background: rgba(0, 212, 170, 0.1); color: #00d4aa; }
.stat-icon.orange { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.stat-icon.red { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
.stat-icon.purple { background: rgba(139, 92, 246, 0.1); color: #8b5cf6; }

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  display: block;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.search-section {
  background: var(--color-bg-elevated);
  border-radius: 14px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.search-form {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.form-item {
  flex: 1;
  min-width: 150px;
}

.btn-search {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: var(--color-text-primary);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
}

.btn-reset {
  padding: 10px 20px;
  background: var(--color-bg-page);
  border: none;
  border-radius: 8px;
  color: var(--color-text-secondary);
  font-size: 14px;
  cursor: pointer;
}

/* AI 搜索样式 */
.ai-search-section {
  background: linear-gradient(135deg, #f8f9ff 0%, #f0f4ff 100%);
  border-radius: 14px;
  padding: 20px;
  margin-bottom: 20px;
  border: 1px solid #e8ecf4;
}

.ai-search-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.ai-icon {
  font-size: 20px;
  color: #6366f1;
}

.ai-search-header span {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.help-icon {
  font-size: 16px;
  color: #9ca3af;
  cursor: help;
  margin-left: 4px;
}

.ai-search-input-wrapper {
  position: relative;
}

.ai-search-input {
  --el-input-border-radius: 10px;
}

.ai-search-input :deep(.el-input__wrapper) {
  box-shadow: 0 2px 12px rgba(99, 102, 241, 0.1);
  border: 1px solid #c7d2fe;
}

.ai-search-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 16px rgba(99, 102, 241, 0.15);
  border-color: #a5b4fc;
}

.ai-search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 20px rgba(99, 102, 241, 0.2);
  border-color: #6366f1;
}

.ai-prefix-icon {
  color: #6366f1;
}

.ai-search-results {
  margin-top: 20px;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.ai-search-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 12px;
}

.result-count {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.search-duration {
  font-size: 12px;
  color: #9ca3af;
}

.ai-search-intent {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.intent-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.intent-tag {
  margin: 0;
}

.ai-result-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ai-result-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f8fafc;
  border-radius: 10px;
  border: 1px solid #e8ecf4;
  cursor: pointer;
  transition: all 0.2s ease;
}

.ai-result-item:hover {
  background: #f0f4ff;
  border-color: #c7d2fe;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.1);
}

.result-main {
  flex: 1;
}

.result-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 6px;
}

.result-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.patient-no {
  color: #6366f1;
  font-weight: 500;
}

.separator {
  color: #d1d5db;
}

.result-match {
  text-align: right;
  min-width: 200px;
}

.match-score {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  margin-bottom: 6px;
}

.match-score :deep(.el-progress) {
  width: 80px;
}

.score-text {
  font-size: 14px;
  font-weight: 600;
  color: #6366f1;
}

.match-reason {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-bottom: 6px;
}

.match-highlights {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.highlight-tag {
  font-size: 12px;
  padding: 2px 8px;
  background: #ede9fe;
  border-radius: 4px;
  color: #6366f1;
}

.highlight-label {
  font-weight: 500;
}

.highlight-value {
  color: #4f46e5;
}

.table-section {
  background: var(--color-bg-elevated);
  border-radius: 14px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.data-table {
  width: 100%;
}

.patient-name {
  color: #00d4aa;
  cursor: pointer;
  font-weight: 500;
}

.patient-name:hover {
  text-decoration: underline;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag.active { background: rgba(0, 212, 170, 0.1); color: #00d4aa; }
.status-tag.hospitalized { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.status-tag.discharged { background: rgba(107, 114, 128, 0.1); color: var(--color-text-tertiary); }

.risk-tag {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.risk-tag.low { background: rgba(0, 212, 170, 0.1); color: #00d4aa; }
.risk-tag.medium { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.risk-tag.high { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
.risk-tag.critical { background: #ef4444; color: #fff; }

.tags-cell {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.tag-item {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  color: #fff;
}

.tag-more {
  padding: 2px 6px;
  background: var(--color-bg-page);
  border-radius: 4px;
  font-size: 11px;
  color: var(--color-text-secondary);
}

.action-buttons {
  display: flex;
  gap: 4px;
}

.action-btn {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.action-btn.view { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.action-btn.edit { background: rgba(0, 212, 170, 0.1); color: #00d4aa; }
.action-btn.chronic { background: rgba(139, 92, 246, 0.1); color: #8b5cf6; }
.action-btn.more { background: var(--color-bg-page); color: var(--color-text-secondary); }

.action-btn:hover {
  transform: scale(1.1);
}

.pagination-section {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.patient-detail {
  padding: 0 20px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
}

.detail-header .info h2 {
  margin: 0;
  font-size: 20px;
  color: var(--color-text-primary);
}

.detail-header .info p {
  margin: 4px 0 0;
  color: var(--color-text-secondary);
  font-size: 14px;
}

.status-badges {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.detail-info {
  margin-bottom: 24px;
}

.detail-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 16px;
}

.chronic-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chronic-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: var(--color-bg-page);
  border-radius: 10px;
}

.disease-name {
  font-weight: 500;
  color: var(--color-text-primary);
}

.disease-status {
  font-size: 12px;
  padding: 4px 10px;
  background: rgba(0, 212, 170, 0.1);
  color: #00d4aa;
  border-radius: 6px;
}

@media (max-width: 1024px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .search-form {
    flex-direction: column;
  }
  
  .form-item {
    width: 100%;
  }
}

/* 对话式检索样式 */
.btn-chat {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-chat:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 92, 246, 0.3);
}

.chat-drawer :deep(.el-drawer__header) {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: #fff;
  padding: 20px;
  margin-bottom: 0;
}

.chat-drawer :deep(.el-drawer__body) {
  padding: 0;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 16px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;
  margin-bottom: 16px;
}

.chat-message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  animation: messageSlide 0.3s ease;
}

@keyframes messageSlide {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.chat-message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.chat-message.assistant .message-avatar {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: #fff;
}

.chat-message.user .message-avatar {
  background: #e2e8f0;
  color: var(--color-text-secondary);
}

.message-content {
  max-width: 80%;
}

.chat-message.assistant .message-content {
  background: var(--color-bg-elevated);
  border-radius: 4px 16px 16px 16px;
  padding: 12px 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.chat-message.user .message-content {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: #fff;
  border-radius: 16px 4px 16px 16px;
  padding: 12px 16px;
}

.message-text {
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.extracted-conditions {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e2e8f0;
}

.condition-title {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.extracted-conditions .el-tag {
  margin: 4px 4px 4px 0;
}

.confirm-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.message-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
  margin-top: 6px;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 8px 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #cbd5e1;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-8px);
    opacity: 1;
  }
}

.search-results {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.results-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.result-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: #f8fafc;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.result-item:hover {
  background: #ede9fe;
}

.result-name {
  font-weight: 500;
  color: var(--color-text-primary);
}

.result-info {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.chat-input-area {
  margin-bottom: 12px;
}

.quick-queries {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.quick-label {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.quick-tag {
  cursor: pointer;
  transition: all 0.2s ease;
}

.quick-tag:hover {
  background: #ede9fe;
  color: #7c3aed;
}
</style>
