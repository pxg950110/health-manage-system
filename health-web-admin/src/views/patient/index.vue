<template>
  <div class="patient-list-page">
    <PageHeader :title="$t('patient.title')" :subtitle="$t('patient.subtitle')">
      <template #actions>
        <el-button @click="showChatDrawer = true" class="btn-chat">
          <el-icon><ChatDotRound /></el-icon>
          {{ $t('patient.chatSearch') }}
        </el-button>
        <el-button @click="handleImport">
          <el-icon><Upload /></el-icon>
          {{ $t('common.import') }}
        </el-button>
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ $t('patient.addPatient') }}
        </el-button>
      </template>
    </PageHeader>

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

    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <!-- AI智能搜索 -->
      <div class="ai-search-section">
        <div class="ai-search-header">
          <div class="ai-search-title">
            <el-icon class="ai-icon"><MagicStick /></el-icon>
            <span>{{ $t('patient.aiSearch') }}</span>
            <el-tag type="success" size="small" effect="plain">AI</el-tag>
          </div>
          <div class="ai-search-tips">
            {{ $t('patient.aiSearchTips') }}
          </div>
        </div>
        <div class="ai-search-input">
          <el-input
            v-model="aiSearchQuery"
            :placeholder="$t('patient.aiSearchPlaceholder')"
            size="large"
            clearable
            @keyup.enter="handleAISearch"
          >
            <template #prefix>
              <el-icon><MagicStick /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" @click="handleAISearch" :loading="aiSearchLoading">
            <el-icon><Search /></el-icon>
            {{ $t('patient.smartSearch') }}
          </el-button>
        </div>
        <!-- 快捷搜索标签 -->
        <div class="quick-search-tags">
          <span class="quick-label">{{ $t('patient.quickSearch') }}:</span>
          <el-tag
            v-for="tag in quickSearchTags"
            :key="tag.query"
            class="quick-tag"
            @click="handleQuickSearch(tag.query)"
          >
            {{ tag.label }}
          </el-tag>
        </div>
      </div>

      <!-- AI搜索结果解析 -->
      <el-collapse-transition>
        <div v-if="aiSearchResult" class="ai-search-result">
          <div class="result-header">
            <div class="result-info">
              <el-icon><CaretRight /></el-icon>
              <span>{{ $t('patient.searchUnderstanding') }}</span>
            </div>
            <div class="result-meta">
              <span>{{ $t('patient.foundCount', { count: aiSearchResult.total }) }}</span>
              <span class="duration">{{ aiSearchResult.duration }}ms</span>
            </div>
          </div>
          <div class="result-intent" v-if="aiSearchResult.intent">
            <div class="intent-conditions" v-if="aiSearchResult.intent.conditions?.length">
              <el-tag
                v-for="(cond, idx) in aiSearchResult.intent.conditions"
                :key="idx"
                type="info"
                size="small"
                class="condition-tag"
              >
                {{ cond.displayText }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-collapse-transition>

      <el-divider />

      <!-- 常规搜索 -->
      <el-form :model="searchForm" inline>
        <el-form-item :label="$t('patient.patientName')">
          <el-input v-model="searchForm.name" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('patient.patientNo')">
          <el-input v-model="searchForm.patientNo" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('patient.phone')">
          <el-input v-model="searchForm.phone" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('patient.status')">
          <el-select v-model="searchForm.status" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('patient.statusActive')" value="active" />
            <el-option :label="$t('patient.statusHospitalized')" value="hospitalized" />
            <el-option :label="$t('patient.statusDischarged')" value="discharged" />
            <el-option :label="$t('patient.statusArchived')" value="archived" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('patient.riskLevel')">
          <el-select v-model="searchForm.riskLevel" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('patient.riskLow')" value="low" />
            <el-option :label="$t('patient.riskMedium')" value="medium" />
            <el-option :label="$t('patient.riskHigh')" value="high" />
            <el-option :label="$t('patient.riskCritical')" value="critical" />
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
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <DataTable
        :data="tableData"
        :loading="loading"
        :total="pagination.total"
        :page="pagination.page"
        :limit="pagination.size"
        @pagination="handlePagination"
      >
        <el-table-column prop="patientNo" :label="$t('patient.patientNo')" width="120" />
        <el-table-column prop="name" :label="$t('patient.patientName')" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.name }}</el-link>
          </template>
        </el-table-column>
        <el-table-column :label="$t('patient.gender')" width="70">
          <template #default="{ row }">
            {{ row.gender === 'male' ? $t('common.male') : row.gender === 'female' ? $t('common.female') : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="age" :label="$t('patient.age')" width="70" />
        <el-table-column prop="phone" :label="$t('patient.phone')" width="130" />
        <el-table-column :label="$t('patient.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('patient.riskLevel')" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.riskLevel)" size="small" effect="dark">
              {{ getRiskLabel(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('patient.tags')" min-width="150">
          <template #default="{ row }">
            <el-tag
              v-for="tag in row.tags?.slice(0, 3)"
              :key="tag.id"
              :style="{ backgroundColor: tag.color, borderColor: tag.color, color: '#fff' }"
              size="small"
              class="tag-item"
            >
              {{ tag.name }}
            </el-tag>
            <el-tag v-if="row.tags?.length > 3" size="small" type="info">
              +{{ row.tags.length - 3 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="departmentName" :label="$t('patient.department')" width="120" />
        <el-table-column :label="$t('common.operation')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              <el-icon><View /></el-icon>
              {{ $t('common.view') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              {{ $t('common.edit') }}
            </el-button>
            <el-dropdown trigger="click" @command="(cmd: string) => handleCommand(cmd, row)">
              <el-button type="primary" link size="small">
                {{ $t('common.more') }}
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="chronic">
                    <el-icon><FirstAidKit /></el-icon>
                    {{ $t('patient.viewChronic') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="followUp">
                    <el-icon><Calendar /></el-icon>
                    {{ $t('patient.addFollowUp') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="tags">
                    <el-icon><PriceTag /></el-icon>
                    {{ $t('patient.manageTags') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="export" divided>
                    <el-icon><Download /></el-icon>
                    {{ $t('common.export') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="archive" v-if="row.status !== 'archived'">
                    <el-icon><FolderOpened /></el-icon>
                    {{ $t('patient.archive') }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </DataTable>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <FormDialog
      v-model="dialogVisible"
      :title="isEdit ? $t('patient.editPatient') : $t('patient.addPatient')"
      width="800px"
      :show-footer="true"
      :confirm-loading="submitting"
      @confirm="handleSubmit"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        class="patient-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.patientName')" prop="name">
              <el-input v-model="formData.name" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.patientNo')">
              <el-input v-model="formData.patientNo" :placeholder="$t('patient.autoGenerate')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.gender')" prop="gender">
              <el-radio-group v-model="formData.gender">
                <el-radio value="male">{{ $t('common.male') }}</el-radio>
                <el-radio value="female">{{ $t('common.female') }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.birthDate')">
              <el-date-picker
                v-model="formData.birthDate"
                type="date"
                :placeholder="$t('common.pleaseSelect')"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.phone')">
              <el-input v-model="formData.phone" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.idCard')">
              <el-input v-model="formData.idCard" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.bloodType')">
              <el-select v-model="formData.bloodType" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option label="A" value="A" />
                <el-option label="B" value="B" />
                <el-option label="AB" value="AB" />
                <el-option label="O" value="O" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.riskLevel')">
              <el-select v-model="formData.riskLevel" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option :label="$t('patient.riskLow')" value="low" />
                <el-option :label="$t('patient.riskMedium')" value="medium" />
                <el-option :label="$t('patient.riskHigh')" value="high" />
                <el-option :label="$t('patient.riskCritical')" value="critical" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.emergencyContact')">
              <el-input v-model="formData.emergencyContact" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.emergencyPhone')">
              <el-input v-model="formData.emergencyPhone" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="$t('patient.address')">
          <el-input v-model="formData.address" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
        <el-form-item :label="$t('patient.allergies')">
          <el-select v-model="formData.allergies" multiple filterable allow-create :placeholder="$t('common.pleaseSelect')" style="width: 100%">
            <el-option label="青霉素" value="青霉素" />
            <el-option label="磺胺类" value="磺胺类" />
            <el-option label="头孢类" value="头孢类" />
          </el-select>
        </el-form-item>
      </el-form>
    </FormDialog>

    <!-- 对话式检索抽屉 -->
    <el-drawer v-model="showChatDrawer" :title="$t('patient.chatSearch')" size="450px" class="chat-drawer">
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
                <div class="condition-title">{{ $t('patient.extractedConditions') }}:</div>
                <el-tag v-for="desc in msg.conditions.descriptions" :key="desc" size="small" type="info">
                  {{ desc }}
                </el-tag>
              </div>
              <div v-if="msg.conditions && chatSession?.status === 'waiting_confirm'" class="confirm-actions">
                <el-button type="primary" size="small" @click="confirmSearch" :loading="searching">
                  {{ $t('patient.confirmSearch') }}
                </el-button>
                <el-button size="small" @click="resetChat">
                  {{ $t('common.reset') }}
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
            <span>{{ $t('patient.foundCount', { count: searchResults.length }) }}</span>
            <el-button size="small" text @click="showResultsInTable">
              {{ $t('patient.showInTable') }}
            </el-button>
          </div>
          <div class="results-list">
            <div v-for="patient in searchResults.slice(0, 5)" :key="patient.id" class="result-item" @click="handleView(patient)">
              <div class="result-name">{{ patient.name }}</div>
              <div class="result-info">{{ patient.patientNo }} | {{ patient.age }}{{ $t('patient.ageUnit') }}</div>
            </div>
          </div>
        </div>
        <div class="chat-input-area">
          <el-input
            v-model="chatInput"
            :placeholder="$t('patient.chatInputPlaceholder')"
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
          <span class="quick-label">{{ $t('patient.quickQueries') }}:</span>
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
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Upload, Search, View, Edit, ArrowDown,
  FirstAidKit, Calendar, PriceTag, Download, FolderOpened,
  User, CircleCheck, Warning, Timer, MagicStick, CaretRight,
  ChatDotRound, Service, Promotion
} from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import DataTable from '@/components/common/DataTable.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import { patientApi, type Patient, type PatientFormData, type PatientStatistics, type ChatSession, type ChatMessage } from '@/api/patient'

const { t } = useI18n()
const router = useRouter()

// 状态
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentPatient = ref<Patient | null>(null)
const tableData = ref<Patient[]>([])
const statistics = ref<PatientStatistics>({
  total: 0,
  active: 0,
  hospitalized: 0,
  discharged: 0,
  highRisk: 0,
  criticalRisk: 0
})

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
  '查找60岁以上患有高血压的患者',
  '找出所有住院的糖尿病患者',
  '女性老年高危患者',
  'A型血的老年患者'
])

// 搜索表单
const searchForm = reactive({
  name: '',
  patientNo: '',
  phone: '',
  status: '',
  riskLevel: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表单
const formRef = ref()
const formData = reactive<PatientFormData>({
  name: '',
  gender: 'male',
  riskLevel: 'low'
})

const formRules = {
  name: [{ required: true, message: t('patient.nameRequired'), trigger: 'blur' }],
  gender: [{ required: true, message: t('patient.genderRequired'), trigger: 'change' }]
}

// 统计卡片
const statisticsCards = computed(() => [
  { key: 'total', icon: User, label: 'patient.totalPatients', value: statistics.value.total, class: 'card-blue' },
  { key: 'active', icon: CircleCheck, label: 'patient.activePatients', value: statistics.value.active, class: 'card-green' },
  { key: 'hospitalized', icon: Timer, label: 'patient.hospitalizedPatients', value: statistics.value.hospitalized, class: 'card-orange' },
  { key: 'highRisk', icon: Warning, label: 'patient.highRiskPatients', value: statistics.value.highRisk + statistics.value.criticalRisk, class: 'card-red' }
])

// 获取状态类型
function getStatusType(status: string) {
  const map: Record<string, string> = {
    active: 'success',
    hospitalized: 'warning',
    discharged: 'info',
    archived: 'info'
  }
  return map[status] || 'info'
}

// 获取状态标签
function getStatusLabel(status: string) {
  const map: Record<string, string> = {
    active: t('patient.statusActive'),
    hospitalized: t('patient.statusHospitalized'),
    discharged: t('patient.statusDischarged'),
    archived: t('patient.statusArchived')
  }
  return map[status] || status
}

// 获取风险类型
function getRiskType(risk: string) {
  const map: Record<string, string> = {
    low: 'success',
    medium: 'warning',
    high: 'danger',
    critical: 'danger'
  }
  return map[risk] || 'info'
}

// 获取风险标签
function getRiskLabel(risk: string) {
  const map: Record<string, string> = {
    low: t('patient.riskLow'),
    medium: t('patient.riskMedium'),
    high: t('patient.riskHigh'),
    critical: t('patient.riskCritical')
  }
  return map[risk] || risk
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      page: pagination.page - 1,
      size: pagination.size
    }
    const response = await patientApi.getPatients(params)
    // PageResult 直接返回 {page, size, total, records, ...} 结构
    tableData.value = response.data?.records || []
    pagination.total = response.data?.total || 0
  } catch (error) {
    console.error('Failed to load patients:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 加载统计
async function loadStatistics() {
  try {
    const response = await patientApi.getStatistics()
    statistics.value = response.data
  } catch (error) {
    console.error('Failed to load statistics:', error)
  }
}

// 搜索
function handleSearch() {
  pagination.page = 1
  loadData()
}

// 重置
function handleReset() {
  Object.assign(searchForm, {
    name: '',
    patientNo: '',
    phone: '',
    status: '',
    riskLevel: ''
  })
  handleSearch()
}

// 分页
function handlePagination(page: number, size: number) {
  pagination.page = page
  pagination.size = size
  loadData()
}

// 新增
function handleCreate() {
  isEdit.value = false
  currentPatient.value = null
  Object.assign(formData, {
    name: '',
    patientNo: '',
    gender: 'male',
    birthDate: '',
    phone: '',
    idCard: '',
    bloodType: '',
    riskLevel: 'low',
    emergencyContact: '',
    emergencyPhone: '',
    address: '',
    allergies: []
  })
  dialogVisible.value = true
}

// 编辑
function handleEdit(row: Patient) {
  isEdit.value = true
  currentPatient.value = row
  Object.assign(formData, {
    name: row.name,
    patientNo: row.patientNo,
    gender: row.gender || 'male',
    birthDate: row.birthDate,
    phone: row.phone,
    idCard: row.idCard,
    bloodType: row.bloodType,
    riskLevel: row.riskLevel || 'low',
    emergencyContact: row.emergencyContact,
    emergencyPhone: row.emergencyPhone,
    address: row.address,
    allergies: row.allergies || []
  })
  dialogVisible.value = true
}

// 查看
function handleView(row: Patient) {
  router.push(`/patient/${row.id}`)
}

// 提交
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (isEdit.value && currentPatient.value) {
      await patientApi.updatePatient(currentPatient.value.id, formData)
      ElMessage.success(t('messages.updateSuccess'))
    } else {
      await patientApi.createPatient(formData)
      ElMessage.success(t('messages.createSuccess'))
    }
    
    dialogVisible.value = false
    loadData()
    loadStatistics()
  } catch (error: any) {
    if (error !== false) {
      ElMessage.error(error.response?.data?.message || t('messages.operationFailed'))
    }
  } finally {
    submitting.value = false
  }
}

// 更多操作
async function handleCommand(command: string, row: Patient) {
  switch (command) {
    case 'chronic':
      router.push({ path: '/chronic', query: { patientId: row.id } })
      break
    case 'followUp':
      router.push({ path: '/followup', query: { patientId: row.id, action: 'create' } })
      break
    case 'tags':
      ElMessage.info(t('patient.tagsManagementComing'))
      break
    case 'export':
      try {
        const response = await patientApi.exportPatient(row.id)
        const blob = new Blob([response.data], { type: 'application/pdf' })
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = `patient_${row.patientNo}.pdf`
        a.click()
        URL.revokeObjectURL(url)
      } catch (error) {
        ElMessage.error(t('messages.operationFailed'))
      }
      break
    case 'archive':
      try {
        await ElMessageBox.confirm(t('patient.archiveConfirm'), t('common.tip'), {
          type: 'warning'
        })
        await patientApi.updateStatus(row.id, 'archived')
        ElMessage.success(t('messages.operationSuccess'))
        loadData()
        loadStatistics()
      } catch (error) {
        // 取消操作
      }
      break
  }
}

// 导入
function handleImport() {
  ElMessage.info(t('patient.importComing'))
}

// ============ AI 搜索相关 ============
const aiSearchQuery = ref('')
const aiSearchLoading = ref(false)
const aiSearchResult = ref<any>(null)

const quickSearchTags = [
  { label: t('patient.quickSearchElderly'), query: '65岁以上的老年患者' },
  { label: t('patient.quickSearchHypertension'), query: '有高血压的患者' },
  { label: t('patient.quickSearchDiabetes'), query: '糖尿病患者' },
  { label: t('patient.quickSearchHighRisk'), query: '高风险患者' },
  { label: t('patient.quickSearchHospitalized'), query: '住院患者' }
]

async function handleAISearch() {
  if (!aiSearchQuery.value.trim()) {
    ElMessage.warning(t('patient.pleaseInputSearchQuery'))
    return
  }

  aiSearchLoading.value = true
  aiSearchResult.value = null

  try {
    const response = await patientApi.aiSearch({
      query: aiSearchQuery.value,
      searchType: 'hybrid',
      size: 20,
      includeDetails: true
    })

    aiSearchResult.value = response.data

    // 将AI搜索结果填充到表格
    if (response.data?.patients?.length > 0) {
      tableData.value = response.data.patients.map((p: any) => ({
        id: p.id,
        patientNo: p.patientNo,
        name: p.name,
        gender: p.gender,
        age: p.age,
        phone: p.phone,
        status: p.status,
        riskLevel: p.riskLevel,
        tags: [],
        _aiScore: p.score,
        _aiReason: p.reason
      }))
      pagination.total = response.data.total
    } else {
      tableData.value = []
      pagination.total = 0
      ElMessage.info(t('patient.noSearchResults'))
    }
  } catch (error: any) {
    console.error('AI search failed:', error)
    ElMessage.error(error.response?.data?.message || t('patient.aiSearchFailed'))
  } finally {
    aiSearchLoading.value = false
  }
}

function handleQuickSearch(query: string) {
  aiSearchQuery.value = query
  handleAISearch()
}

function clearAISearch() {
  aiSearchQuery.value = ''
  aiSearchResult.value = null
  handleSearch()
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
      ElMessage.error(t('messages.requestFailed'))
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
    ElMessage.error(t('messages.requestFailed'))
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
    ElMessage.error(t('messages.requestFailed'))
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
    tableData.value = searchResults.value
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

onMounted(() => {
  loadData()
  loadStatistics()
})
</script>

<style scoped>
.patient-list-page {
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
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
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

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

/* 搜索表单中的输入框和下拉框宽度 */
.search-card :deep(.el-form-item) {
  margin-bottom: 0;
}

.search-card :deep(.el-input) {
  width: 160px;
}

.search-card :deep(.el-select) {
  width: 140px;
}

.table-card {
  border-radius: 12px;
}

.tag-item {
  margin-right: 4px;
}

.patient-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

/* 表单中的下拉框宽度 */
.patient-form :deep(.el-select) {
  width: 100%;
}

/* AI 搜索区域样式 */
.ai-search-section {
  margin-bottom: 20px;
}

.ai-search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.ai-search-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1a1f36;
}

.ai-icon {
  color: #a855f7;
  font-size: 20px;
}

.ai-search-tips {
  font-size: 13px;
  color: #6b7280;
}

.ai-search-input {
  display: flex;
  gap: 12px;
}

.ai-search-input .el-input {
  flex: 1;
}

.quick-search-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.quick-label {
  font-size: 13px;
  color: #6b7280;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.2s;
}

.quick-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* AI 搜索结果解析 */
.ai-search-result {
  margin-top: 16px;
  padding: 16px;
  background: linear-gradient(135deg, #f5f3ff 0%, #ede9fe 100%);
  border-radius: 10px;
  border: 1px solid #e9d5ff;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.result-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #7c3aed;
}

.result-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #6b7280;
}

.duration {
  color: #a855f7;
  font-weight: 500;
}

.intent-conditions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.condition-tag {
  background: #fff;
  border-color: #c4b5fd;
  color: #7c3aed;
}

/* 对话式检索样式 */
.btn-chat {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  border: none;
  color: #fff;
}

.btn-chat:hover {
  background: linear-gradient(135deg, #7c3aed 0%, #6d28d9 100%);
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
  color: #64748b;
}

.message-content {
  max-width: 80%;
}

.chat-message.assistant .message-content {
  background: #fff;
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
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.chat-message.user .extracted-conditions {
  border-top-color: rgba(255, 255, 255, 0.2);
}

.chat-message.assistant .extracted-conditions {
  border-top-color: #e2e8f0;
}

.condition-title {
  font-size: 12px;
  opacity: 0.9;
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
  opacity: 0.7;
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
  background: #fff;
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
  color: #1a1f36;
}

.result-info {
  font-size: 12px;
  color: #64748b;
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
  color: #64748b;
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
