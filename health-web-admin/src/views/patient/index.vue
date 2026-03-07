<template>
  <div class="patient-list-page">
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
      <PageActions class="table-actions">
        <el-button @click="showTestDataDialog = true" type="warning" plain>
          <el-icon><MagicStick /></el-icon>
          生成测试数据
        </el-button>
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
      </PageActions>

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

    <!-- 测试数据生成对话框 -->
    <el-dialog
      v-model="showTestDataDialog"
      title="生成测试数据"
      width="500px"
    >
      <el-alert type="warning" :closable="false" style="margin-bottom: 20px">
        此功能仅用于开发测试环境，生成的数据为模拟数据
      </el-alert>

      <el-form label-width="100px">
        <el-form-item label="生成数量">
          <el-input-number
            v-model="testDataCount"
            :min="1"
            :max="100"
            :step="10"
          />
          <span style="margin-left: 10px; color: var(--color-text-secondary)">条记录</span>
        </el-form-item>

        <el-form-item label="数据选项">
          <el-checkbox-group v-model="testDataOptions">
            <el-checkbox label="randomAge">随机年龄</el-checkbox>
            <el-checkbox label="randomRisk">随机风险等级</el-checkbox>
            <el-checkbox label="randomStatus">随机状态</el-checkbox>
            <el-checkbox label="withAllergies">包含过敏史</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="风险分布">
          <el-radio-group v-model="testRiskDistribution">
            <el-radio value="normal">正常分布</el-radio>
            <el-radio value="high">高风险偏多</el-radio>
            <el-radio value="low">低风险偏多</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showTestDataDialog = false">取消</el-button>
        <el-button type="primary" @click="generateTestData" :loading="testDataGenerating">
          <el-icon><MagicStick /></el-icon>
          生成数据
        </el-button>
      </template>
    </el-dialog>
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
  User, CircleCheck, Warning, Timer, ChatDotRound,
  Service, Promotion, Refresh, MagicStick
} from '@element-plus/icons-vue'
import PageActions from '@/components/common/PageActions.vue'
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

// 测试数据生成状态
const showTestDataDialog = ref(false)
const testDataCount = ref(10)
const testDataOptions = ref(['randomAge', 'randomRisk', 'randomStatus'])
const testRiskDistribution = ref('normal')
const testDataGenerating = ref(false)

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
    tableData.value = response?.records || []
    pagination.total = response?.total || 0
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
    statistics.value = response || statistics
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

// 生成测试数据
async function generateTestData() {
  testDataGenerating.value = true
  try {
    const response = await patientApi.generateTestData(testDataCount.value, {
      riskDistribution: testRiskDistribution.value as any,
      withAllergies: testDataOptions.value.includes('withAllergies')
    })

    ElMessage.success(`成功创建 ${response?.data?.created || testDataCount.value} 条测试数据`)
    showTestDataDialog.value = false

    // 刷新数据
    await loadData()
    await loadStatistics()
  } catch (error: any) {
    console.error('Failed to generate test data:', error)
    if (error?.response?.status === 404) {
      ElMessage.warning('后台测试数据接口未实现，请联系后端开发人员')
    } else {
      ElMessage.error('生成测试数据失败: ' + (error?.message || '未知错误'))
    }
  } finally {
    testDataGenerating.value = false
  }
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
  loadData()
  loadStatistics()
})
</script>

<style scoped lang="scss">
.patient-list-page {
  padding: 0;
}

.table-actions {
  margin-bottom: 16px;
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
  background: var(--color-bg-page);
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
  background: var(--color-bg-page);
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
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.chat-message.user .extracted-conditions {
  border-top-color: rgba(255, 255, 255, 0.2);
}

.chat-message.assistant .extracted-conditions {
  border-top-color: var(--color-border-light);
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
  background: var(--color-text-tertiary);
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
  border-bottom: 1px solid var(--color-border-light);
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
  background: var(--color-bg-page);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.result-item:hover {
  background: var(--color-bg-hover);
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
  background: var(--color-bg-hover);
  color: #7c3aed;
}
</style>
