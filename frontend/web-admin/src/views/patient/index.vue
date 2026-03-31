<template>
  <div class="patient-list-page">
    <PageBar :title="$t('patient.patientManagement')" icon="User" />

    <!-- Filter toolbar -->
    <div class="filter-row">
      <div class="filter-left">
        <div class="search-input-wrapper">
          <Search class="search-icon" :size="16" />
          <input
            v-model="searchForm.keyword"
            type="text"
            class="search-input"
            placeholder="搜索姓名、身份证、手机号..."
            @keyup.enter="handleSearch"
          />
        </div>
        <el-select
          v-model="searchForm.disease"
          placeholder="全部病种"
          clearable
          class="filter-select"
          :suffix-icon="ChevronDown"
        >
          <el-option label="高血压" value="高血压" />
          <el-option label="糖尿病" value="糖尿病" />
          <el-option label="COPD" value="COPD" />
          <el-option label="冠心病" value="冠心病" />
          <el-option label="慢性肾病" value="慢性肾病" />
          <el-option label="骨质疏松" value="骨质疏松" />
        </el-select>
        <el-select
          v-model="searchForm.status"
          placeholder="全部状态"
          clearable
          class="filter-select"
          :suffix-icon="ChevronDown"
        >
          <el-option label="管理中" value="managed" />
          <el-option label="待随访" value="pending" />
          <el-option label="逾期" value="overdue" />
        </el-select>
      </div>
      <div class="filter-right">
        <button class="reset-btn" @click="handleReset">
          <RotateCcw :size="14" />
          <span>重置</span>
        </button>
      </div>
    </div>

    <!-- Data table card -->
    <div class="table-card">
      <div class="table-container">
        <table class="custom-table">
          <thead>
            <tr>
              <th style="width: 220px">患者信息</th>
              <th style="width: 100px">性别/年龄</th>
              <th style="width: 120px">病种</th>
              <th style="width: 140px">联系电话</th>
              <th style="width: 120px">最近随访</th>
              <th style="width: 100px">状态</th>
              <th style="width: 120px">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in tableData" :key="row.id || row.name">
              <td>
                <div class="patient-info">
                  <div class="patient-avatar" :style="{ backgroundColor: row.avatarColor }">
                    {{ row.avatarText }}
                  </div>
                  <div class="patient-meta">
                    <span class="patient-name">{{ row.name }}</span>
                    <span class="patient-id">{{ row.id }}</span>
                  </div>
                </div>
              </td>
              <td class="text-secondary">{{ row.gender }} / {{ row.age }}岁</td>
              <td class="text-primary-dark">{{ row.disease }}</td>
              <td class="text-secondary">{{ row.phone }}</td>
              <td class="text-secondary">{{ row.lastFollowup }}</td>
              <td>
                <span class="status-badge" :class="'status-' + row.status">
                  {{ getStatusLabel(row.status) }}
                </span>
              </td>
              <td>
                <div class="action-links">
                  <span class="action-link" @click="handleView(row)">查看</span>
                  <span class="action-link" @click="handleEditRow(row)">编辑</span>
                </div>
              </td>
            </tr>
            <tr v-if="tableData.length === 0">
              <td colspan="7" class="empty-cell">
                <el-empty description="暂无数据" />
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Pagination -->
      <div class="pagination-row">
        <div class="pagination-info">
          共 {{ pagination.total.toLocaleString() }} 条记录 &nbsp; 第 {{ pagination.page }}/{{ totalPages }} 页
        </div>
        <div class="pagination-buttons">
          <button
            class="page-btn"
            :disabled="pagination.page <= 1"
            @click="changePage(pagination.page - 1)"
          >
            <ChevronLeft :size="14" />
          </button>
          <button
            v-for="p in visiblePages"
            :key="p"
            class="page-btn"
            :class="{ active: p === pagination.page }"
            @click="changePage(p)"
          >
            {{ p }}
          </button>
          <button
            class="page-btn"
            :disabled="pagination.page >= totalPages"
            @click="changePage(pagination.page + 1)"
          >
            <ChevronRight :size="14" />
          </button>
        </div>
      </div>
    </div>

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
    <el-drawer v-model="showChatDrawer" :title="$t('patient.chatSearch')" size="700px" class="chat-drawer">
      <template #header>
        <div class="drawer-header">
          <span>{{ $t('patient.chatSearch') }}</span>
          <el-button size="small" @click="resetChat" :icon="Refresh" circle />
        </div>
      </template>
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
              <div class="message-time">{{ formatTime(msg.timestamp || Date.now()) }}</div>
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
  Plus, Upload, Search as ElSearch, View, Edit, ArrowDown,
  FirstAidKit, Calendar, PriceTag, Download, FolderOpened,
  User, CircleCheck, Warning, Timer, ChatDotRound,
  Service, Promotion, Refresh, MagicStick
} from '@element-plus/icons-vue'
import { Search, RotateCcw, ChevronDown, ChevronLeft, ChevronRight } from 'lucide-vue-next'
import PageBar from '@/components/common/PageBar.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import { patientApi, type Patient, type PatientFormData, type PatientStatistics, type PatientQuery, type ChatSession, type ChatMessage as ChatMessageType } from '@/api/patient'

const { t } = useI18n()
const router = useRouter()

// Status label map
function getStatusLabel(status: string): string {
  const map: Record<string, string> = {
    managed: '管理中',
    pending: '待随访',
    overdue: '逾期'
  }
  return map[status] || status
}

// Mock data
interface MockPatient {
  id: string
  name: string
  gender: string
  age: number
  disease: string
  phone: string
  lastFollowup: string
  status: string
  avatarColor: string
  avatarText: string
}

const mockData: MockPatient[] = [
  { id: '320102****1234', name: '张明华', gender: '男', age: 58, disease: '高血压', phone: '138****5678', lastFollowup: '2026-03-28', status: 'managed', avatarColor: '#DBEAFE', avatarText: '张' },
  { id: '320104****5678', name: '李秀英', gender: '女', age: 65, disease: '糖尿病', phone: '139****9012', lastFollowup: '2026-03-27', status: 'pending', avatarColor: '#FEF3C7', avatarText: '李' },
  { id: '320106****9012', name: '王建国', gender: '男', age: 72, disease: 'COPD', phone: '136****3456', lastFollowup: '2026-03-25', status: 'overdue', avatarColor: '#FCE7F3', avatarText: '王' },
  { id: '320108****3456', name: '赵丽芳', gender: '女', age: 54, disease: '冠心病', phone: '137****7890', lastFollowup: '2026-03-24', status: 'managed', avatarColor: '#EDE9FE', avatarText: '赵' },
  { id: '320110****7890', name: '陈大明', gender: '男', age: 68, disease: '高血压', phone: '135****2345', lastFollowup: '2026-03-22', status: 'pending', avatarColor: '#DBEAFE', avatarText: '陈' },
  { id: '320112****2345', name: '刘桂兰', gender: '女', age: 76, disease: '糖尿病', phone: '133****6789', lastFollowup: '2026-03-20', status: 'managed', avatarColor: '#FEF3C7', avatarText: '刘' },
  { id: '320114****6789', name: '孙伟强', gender: '男', age: 61, disease: '慢性肾病', phone: '131****0123', lastFollowup: '2026-03-18', status: 'overdue', avatarColor: '#DBEAFE', avatarText: '孙' },
  { id: '320116****0123', name: '周秀珍', gender: '女', age: 70, disease: '骨质疏松', phone: '132****4567', lastFollowup: '2026-03-15', status: 'pending', avatarColor: '#FCE7F3', avatarText: '周' }
]

// State
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentPatient = ref<Patient | null>(null)
const tableData = ref<any[]>(mockData)

// Search form
const searchForm = reactive({
  keyword: '',
  disease: '',
  status: ''
})

// Pagination
const pagination = reactive({
  page: 1,
  size: 10,
  total: 1286
})

const totalPages = computed(() => Math.ceil(pagination.total / pagination.size))

const visiblePages = computed(() => {
  const total = totalPages.value
  const current = pagination.page
  const pages: number[] = []
  let start = Math.max(1, current - 2)
  let end = Math.min(total, current + 2)
  if (end - start < 4) {
    if (start === 1) {
      end = Math.min(total, start + 4)
    } else {
      start = Math.max(1, end - 4)
    }
  }
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})

function changePage(page: number) {
  if (page < 1 || page > totalPages.value) return
  pagination.page = page
}

// Form
const formRef = ref()
const formData = reactive<PatientFormData>({
  name: '',
  gender: 'male'
})

const formRules = {
  name: [{ required: true, message: t('patient.nameRequired'), trigger: 'blur' }],
  gender: [{ required: true, message: t('patient.genderRequired'), trigger: 'change' }]
}

// Chat drawer state
const showChatDrawer = ref(false)
const chatSession = ref<ChatSession | null>(null)
const chatMessages = ref<ChatMessageType[]>([])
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
  '待随访患者',
  '未管理患者',
  '男性患者',
  '女性患者',
  'A型血患者'
])

// Actions
function handleSearch() {
  pagination.page = 1
  // Filter mock data by keyword
  let filtered = [...mockData]
  if (searchForm.keyword) {
    const kw = searchForm.keyword.toLowerCase()
    filtered = filtered.filter(r =>
      r.name.includes(kw) || r.id.includes(kw) || r.phone.includes(kw)
    )
  }
  if (searchForm.disease) {
    filtered = filtered.filter(r => r.disease === searchForm.disease)
  }
  if (searchForm.status) {
    filtered = filtered.filter(r => r.status === searchForm.status)
  }
  tableData.value = filtered
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.disease = ''
  searchForm.status = ''
  tableData.value = mockData
  pagination.page = 1
}

function handleView(row: any) {
  router.push(`/patient/${row.id || row.patientNo}`)
}

function handleEditRow(row: any) {
  isEdit.value = true
  Object.assign(formData, {
    name: row.name,
    patientNo: row.id,
    gender: row.gender === '男' ? 'male' : 'female',
    birthDate: '',
    phone: row.phone,
    idCard: '',
    bloodType: '',
    emergencyContact: '',
    emergencyPhone: '',
    address: '',
    allergies: []
  })
  dialogVisible.value = true
}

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
  } catch (error: any) {
    if (error !== false) {
      ElMessage.error(error.response?.data?.message || t('messages.operationFailed'))
    }
  } finally {
    submitting.value = false
  }
}

// Chat functions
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
    const lowerMsg = message.toLowerCase()
    if (lowerMsg.includes('确认') || lowerMsg.includes('搜索') || lowerMsg.includes('confirm') || lowerMsg.includes('search')) {
      await confirmSearch()
      return
    }

    if (lowerMsg.includes('重置') || lowerMsg.includes('reset') || lowerMsg.includes('清除')) {
      resetChat()
      return
    }

    const response = await patientApi.sendChatMessage(chatSession.value.sessionId, message)
    chatSession.value = response.data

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

    if (response.data.messages && response.data.messages.length > 0) {
      const lastMsg = response.data.messages[response.data.messages.length - 1]
      chatMessages.value.push(lastMsg)
    }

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

async function resetChat() {
  if (chatSession.value) {
    try {
      const response = await patientApi.resetChatSession(chatSession.value.sessionId)
      chatSession.value = response.data
      chatMessages.value = response.data.messages || []
      searchResults.value = []
      chatInput.value = ''
      await nextTick()
      scrollToBottom()
    } catch (error) {
      console.error('Failed to reset chat session:', error)
      ElMessage.error(t('messages.requestFailed'))
    }
  } else {
    chatMessages.value = []
    searchResults.value = []
    chatInput.value = ''
  }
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
  // Using mock data, no API call needed
})
</script>

<style scoped>
.patient-list-page {
  padding: 0;
  min-height: 100%;
  background: #F9FAFB;
}

/* Filter row */
.filter-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  gap: 12px;
}

.filter-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-right {
  display: flex;
  align-items: center;
}

.search-input-wrapper {
  position: relative;
  width: 300px;
  height: 40px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #9CA3AF;
  pointer-events: none;
}

.search-input {
  width: 100%;
  height: 100%;
  padding: 0 12px 0 36px;
  border: 1px solid #E5E7EB;
  border-radius: 8px;
  font-size: 14px;
  color: #1F2937;
  outline: none;
  background: #FFFFFF;
  transition: border-color 0.2s;
}

.search-input::placeholder {
  color: #9CA3AF;
}

.search-input:focus {
  border-color: #3B82F6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
}

.filter-select {
  width: auto;
  min-width: 120px;
}

.filter-select :deep(.el-input__wrapper) {
  border-radius: 8px;
  height: 40px;
  box-shadow: 0 0 0 1px #E5E7EB inset;
}

.filter-select :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #3B82F6 inset;
}

.reset-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  height: 40px;
  border: 1px solid #E5E7EB;
  border-radius: 8px;
  background: #FFFFFF;
  color: #6B7280;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.reset-btn:hover {
  border-color: #3B82F6;
  color: #3B82F6;
}

/* Table card */
.table-card {
  background: #FFFFFF;
  border-radius: 12px;
  margin: 0 24px 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06), 0 1px 2px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.table-container {
  overflow-x: auto;
}

.custom-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.custom-table thead tr {
  background: #F9FAFB;
}

.custom-table th {
  font-size: 13px;
  font-weight: 600;
  color: #6B7280;
  padding: 14px 20px;
  text-align: left;
  border-bottom: 1px solid #E5E7EB;
  white-space: nowrap;
}

.custom-table td {
  padding: 14px 20px;
  border-bottom: 1px solid #F3F4F6;
  font-size: 14px;
  vertical-align: middle;
}

.custom-table tbody tr:last-child td {
  border-bottom: none;
}

.custom-table tbody tr:hover {
  background: #F9FAFB;
}

/* Patient info cell */
.patient-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.patient-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  font-weight: 500;
  color: #1F2937;
  flex-shrink: 0;
}

.patient-meta {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.patient-name {
  font-weight: 500;
  color: #1F2937;
  font-size: 14px;
  line-height: 1.4;
}

.patient-id {
  font-size: 11px;
  color: #9CA3AF;
  line-height: 1.4;
}

/* Text helpers */
.text-secondary {
  color: #6B7280;
}

.text-primary-dark {
  color: #1F2937;
}

/* Status badge */
.status-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.6;
}

.status-badge.status-managed {
  background: #F0FDF4;
  color: #22C55E;
}

.status-badge.status-pending {
  background: #FFFBEB;
  color: #F59E0B;
}

.status-badge.status-overdue {
  background: #FEF2F2;
  color: #EF4444;
}

/* Action links */
.action-links {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-link {
  color: #3B82F6;
  cursor: pointer;
  font-size: 14px;
  transition: opacity 0.2s;
}

.action-link:hover {
  opacity: 0.8;
  text-decoration: underline;
}

/* Empty cell */
.empty-cell {
  text-align: center;
  padding: 60px 20px !important;
}

/* Pagination */
.pagination-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-top: 1px solid #F3F4F6;
}

.pagination-info {
  font-size: 13px;
  color: #6B7280;
}

.pagination-buttons {
  display: flex;
  align-items: center;
  gap: 4px;
}

.page-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid #E5E7EB;
  background: #FFFFFF;
  color: #6B7280;
  font-size: 13px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled):not(.active) {
  border-color: #3B82F6;
  color: #3B82F6;
}

.page-btn.active {
  background: #3B82F6;
  border-color: #3B82F6;
  color: #FFFFFF;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

/* Form dialog */
.patient-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.patient-form :deep(.el-select) {
  width: 100%;
}

/* Chat drawer */
.chat-drawer :deep(.el-drawer__header) {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
  padding: 20px;
  margin-bottom: 0;
}

.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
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
  background: var(--color-bg-page, #F5F5F5);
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
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
}

.chat-message.user .message-avatar {
  background: var(--color-bg-page, #F5F5F5);
  color: #6B7280;
}

.message-content {
  max-width: 80%;
}

.chat-message.assistant .message-content {
  background: #FFFFFF;
  border-radius: 4px 16px 16px 16px;
  padding: 12px 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.chat-message.user .message-content {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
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

.chat-message.assistant .extracted-conditions {
  border-top-color: #E5E7EB;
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
  background: #9CA3AF;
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
  background: #FFFFFF;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #E5E7EB;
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
  background: #F9FAFB;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.result-item:hover {
  background: #EFF6FF;
}

.result-name {
  font-weight: 500;
  color: #1F2937;
}

.result-info {
  font-size: 12px;
  color: #6B7280;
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
  color: #6B7280;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.2s ease;
}

.quick-tag:hover {
  background: #EFF6FF;
  color: #3B82F6;
}
</style>
