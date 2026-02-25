<template>
  <div class="diagnosis-history">
    <PageHeader :title="$t('cdr.diagnosisHistory')" :subtitle="$t('cdr.diagnosisHistoryDesc')" />

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item :label="$t('cdr.empi')">
          <el-input v-model="searchForm.empi" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.diagnosisCode')">
          <el-input v-model="searchForm.diagnosisCode" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.diagnosisName')">
          <el-input v-model="searchForm.diagnosisName" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">{{ $t('common.search') }}</el-button>
          <el-button @click="handleReset">{{ $t('common.reset') }}</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20">
      <!-- 时间线视图 -->
      <el-col :xs="24" :lg="10">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ $t('cdr.diagnosisTimeline') }}</span>
              <el-radio-group v-model="viewMode" size="small">
                <el-radio-button label="timeline">{{ $t('cdr.timelineView') }}</el-radio-button>
                <el-radio-button label="list">{{ $t('cdr.listView') }}</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <!-- 时间线 -->
          <el-scrollbar v-if="viewMode === 'timeline'" max-height="600px">
            <el-timeline>
              <el-timeline-item
                v-for="diagnosis in diagnosisList"
                :key="diagnosis.id"
                :timestamp="formatDate(diagnosis.diagnosisDate)"
                placement="top"
                :type="diagnosis.diagnosisType === 'main' ? 'primary' : 'info'"
                :hollow="diagnosis.diagnosisType !== 'main'"
              >
                <el-card shadow="hover" class="diagnosis-card" @click="selectDiagnosis(diagnosis)">
                  <div class="diagnosis-content">
                    <div class="diagnosis-header">
                      <el-tag :type="diagnosis.diagnosisType === 'main' ? 'primary' : 'info'" size="small">
                        {{ diagnosis.diagnosisType === 'main' ? $t('cdr.mainDiagnosis') : $t('cdr.secondaryDiagnosis') }}
                      </el-tag>
                      <el-tag v-if="isChronicDisease(diagnosis.diagnosisCode)" type="warning" size="small">
                        {{ $t('cdr.chronicDisease') }}
                      </el-tag>
                    </div>
                    <div class="diagnosis-name">{{ diagnosis.diagnosisName }}</div>
                    <div class="diagnosis-code">ICD-10: {{ diagnosis.diagnosisCode }}</div>
                    <div class="diagnosis-meta">
                      <span><el-icon><OfficeBuilding /></el-icon> {{ diagnosis.deptName }}</span>
                      <span><el-icon><User /></el-icon> {{ diagnosis.doctorName }}</span>
                    </div>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </el-scrollbar>

          <!-- 列表视图 -->
          <el-table v-else :data="diagnosisList" stripe>
            <el-table-column prop="diagnosisDate" :label="$t('cdr.diagnosisDate')" width="120">
              <template #default="{ row }">
                {{ formatDate(row.diagnosisDate) }}
              </template>
            </el-table-column>
            <el-table-column prop="diagnosisName" :label="$t('cdr.diagnosisName')" min-width="150" />
            <el-table-column prop="diagnosisCode" :label="$t('cdr.diagnosisCode')" width="100" />
            <el-table-column :label="$t('common.operation')" width="80">
              <template #default="{ row }">
                <el-button type="primary" link @click="selectDiagnosis(row)">
                  {{ $t('common.view') }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.pageSize"
              :total="pagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, prev, pager, next"
              @current-change="loadData"
            />
          </div>
        </el-card>
      </el-col>

      <!-- 诊断详情 -->
      <el-col :xs="24" :lg="14">
        <el-card v-if="selectedDiagnosis">
          <template #header>
            <span>{{ $t('cdr.diagnosisDetail') }}</span>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item :label="$t('cdr.diagnosisName')" :span="2">
              <span class="diagnosis-title">{{ selectedDiagnosis.diagnosisName }}</span>
            </el-descriptions-item>
            <el-descriptions-item :label="$t('cdr.diagnosisCode')">
              {{ selectedDiagnosis.diagnosisCode }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('cdr.diagnosisType')">
              <el-tag :type="selectedDiagnosis.diagnosisType === 'main' ? 'primary' : 'info'" size="small">
                {{ selectedDiagnosis.diagnosisType === 'main' ? $t('cdr.mainDiagnosis') : $t('cdr.secondaryDiagnosis') }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item :label="$t('cdr.diagnosisDate')">
              {{ formatDate(selectedDiagnosis.diagnosisDate) }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('cdr.visitType')">
              {{ selectedDiagnosis.visitType === 'outpatient' ? $t('cdr.outpatient') : $t('cdr.inpatient') }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('cdr.department')">
              {{ selectedDiagnosis.deptName }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('cdr.doctor')">
              {{ selectedDiagnosis.doctorName }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('cdr.visitId')">
              {{ selectedDiagnosis.visitId }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('cdr.empi')">
              {{ selectedDiagnosis.empi }}
            </el-descriptions-item>
          </el-descriptions>

          <!-- 慢病管理建议 -->
          <div v-if="isChronicDisease(selectedDiagnosis.diagnosisCode)" class="chronic-suggestion">
            <el-alert
              :title="$t('cdr.chronicDiseaseAlert')"
              type="warning"
              :closable="false"
              show-icon
            >
              <template #default>
                <p>{{ $t('cdr.chronicDiseaseSuggestion') }}</p>
                <el-button type="primary" size="small" @click="createChronicProfile">
                  {{ $t('cdr.createChronicProfile') }}
                </el-button>
              </template>
            </el-alert>
          </div>

          <!-- 操作按钮 -->
          <div class="actions">
            <el-button type="primary" @click="viewPatient">
              <el-icon><User /></el-icon>
              {{ $t('cdr.viewPatient') }}
            </el-button>
            <el-button @click="viewLabReports">
              <el-icon><Document /></el-icon>
              {{ $t('cdr.viewLabReports') }}
            </el-button>
          </div>
        </el-card>

        <el-empty v-else :description="$t('cdr.selectDiagnosisToView')" />
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, User, Document } from '@element-plus/icons-vue'
import { cdrApi, type CdrDiagnosis } from '@/api/cdr'
import PageHeader from '@/components/common/PageHeader.vue'

const router = useRouter()
const { t } = useI18n()

const viewMode = ref('timeline')
const loading = ref(false)
const diagnosisList = ref<CdrDiagnosis[]>([])
const selectedDiagnosis = ref<CdrDiagnosis | null>(null)

const searchForm = reactive({
  empi: '',
  diagnosisCode: '',
  diagnosisName: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

// 慢病ICD编码范围
const chronicIcdRanges = [
  { prefix: 'I10', range: ['I10', 'I11', 'I12', 'I13', 'I14', 'I15'] }, // 高血压
  { prefix: 'E10', range: ['E10', 'E11', 'E12', 'E13', 'E14'] }, // 糖尿病
  { prefix: 'I20', range: ['I20', 'I21', 'I22', 'I23', 'I24', 'I25'] }, // 冠心病
  { prefix: 'I60', range: ['I60', 'I61', 'I62', 'I63', 'I64', 'I65', 'I66', 'I67', 'I68', 'I69'] }, // 脑卒中
  { prefix: 'J40', range: ['J40', 'J41', 'J42', 'J43', 'J44', 'J45', 'J46', 'J47'] }, // 慢阻肺
  { prefix: 'N18', range: ['N18', 'N19'] } // 慢性肾病
]

onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const response = await cdrApi.getDiagnoses({
      empi: searchForm.empi || undefined,
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    diagnosisList.value = response.data.list
    pagination.total = response.data.total
  } catch (error) {
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

function handleReset() {
  Object.assign(searchForm, {
    empi: '',
    diagnosisCode: '',
    diagnosisName: ''
  })
  handleSearch()
}

function selectDiagnosis(diagnosis: CdrDiagnosis) {
  selectedDiagnosis.value = diagnosis
}

function isChronicDisease(code: string): boolean {
  const prefix = code.substring(0, 3)
  return chronicIcdRanges.some(range => range.range.includes(prefix))
}

function formatDate(date: string): string {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}

function viewPatient() {
  if (selectedDiagnosis.value) {
    router.push(`/patient?empi=${selectedDiagnosis.value.empi}`)
  }
}

function viewLabReports() {
  if (selectedDiagnosis.value) {
    router.push(`/cdr/lab-report?empi=${selectedDiagnosis.value.empi}`)
  }
}

function createChronicProfile() {
  if (selectedDiagnosis.value) {
    router.push({
      path: '/chronic/create',
      query: {
        empi: selectedDiagnosis.value.empi,
        diagnosisCode: selectedDiagnosis.value.diagnosisCode,
        diagnosisName: selectedDiagnosis.value.diagnosisName
      }
    })
  }
}
</script>

<style scoped>
.diagnosis-history {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.diagnosis-card {
  cursor: pointer;
  transition: all 0.3s;
}

.diagnosis-card:hover {
  border-color: #409EFF;
}

.diagnosis-card.active {
  border-color: #409EFF;
  box-shadow: 0 0 8px rgba(64, 158, 255, 0.3);
}

.diagnosis-header {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.diagnosis-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.diagnosis-code {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.diagnosis-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #909399;
}

.diagnosis-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}

.diagnosis-title {
  font-size: 16px;
  font-weight: 600;
}

.chronic-suggestion {
  margin-top: 20px;
}

.chronic-suggestion p {
  margin-bottom: 12px;
}

.actions {
  margin-top: 20px;
  display: flex;
  gap: 12px;
}
</style>
