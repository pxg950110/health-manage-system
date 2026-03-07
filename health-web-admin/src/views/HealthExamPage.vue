<template>
  <PageContainer>
    <PageHeader :title="t('healthExam.title')" :subtitle="t('healthExam.subtitle')">
      <template #actions>
        <SearchBar
          v-model="searchEmpiId"
          :placeholder="t('healthExam.searchPlaceholder')"
          @search="handleSearch"
        />
      </template>
    </PageHeader>

    <CardPanel no-padding>
      <el-tabs v-model="activeTab" class="data-tabs">
        <el-tab-pane label="体检记录" name="exams">
          <DataTable
            :data="exams"
            :loading="loading"
            :show-pagination="false"
          >
            <el-table-column prop="examNo" :label="t('healthExam.examNo')" width="150" />
            <el-table-column prop="examDate" :label="t('healthExam.examDate')" width="120" />
            <el-table-column prop="examType" :label="t('healthExam.examType')" width="100" />
            <el-table-column prop="examOrg" :label="t('healthExam.examOrg')" />
            <el-table-column prop="status" :label="t('common.status')" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'completed' ? 'success' : 'warning'">
                  {{ row.status === 'completed' ? t('common.completed') : t('common.pending') }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('common.operation')" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="viewExamDetail(row)">
                  {{ t('common.view') }}
                </el-button>
              </template>
            </el-table-column>
          </DataTable>
        </el-tab-pane>

        <el-tab-pane label="门诊就诊" name="visits">
          <DataTable
            :data="visits"
            :loading="loading"
            :show-pagination="false"
          >
            <el-table-column prop="visitNo" label="就诊号" width="150" />
            <el-table-column prop="visitDate" label="就诊日期" width="120" />
            <el-table-column prop="visitType" label="就诊类型" width="100" />
            <el-table-column prop="deptName" label="科室" width="120" />
            <el-table-column prop="doctorName" label="医生" width="100" />
            <el-table-column prop="chiefComplaint" label="主诉" show-overflow-tooltip />
            <el-table-column prop="diagnosisText" label="诊断" show-overflow-tooltip />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="viewVisitDetail(row)">
                  查看
                </el-button>
              </template>
            </el-table-column>
          </DataTable>
        </el-tab-pane>

        <el-tab-pane label="住院记录" name="admissions">
          <DataTable
            :data="admissions"
            :loading="loading"
            :show-pagination="false"
          >
            <el-table-column prop="admissionNo" label="住院号" width="150" />
            <el-table-column prop="admissionDate" label="入院日期" width="160" />
            <el-table-column prop="dischargeDate" label="出院日期" width="160" />
            <el-table-column prop="deptName" label="科室" width="120" />
            <el-table-column prop="ward" label="病区" width="80" />
            <el-table-column prop="bedNo" label="床位" width="80" />
            <el-table-column prop="attendingDoctorName" label="主治医生" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'admitted' ? 'warning' : 'success'">
                  {{ row.status === 'admitted' ? '在院' : '已出院' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="totalDays" label="住院天数" width="100" />
          </DataTable>
        </el-tab-pane>
      </el-tabs>
    </CardPanel>

    <FormDialog
      v-model="examDetailVisible"
      :title="t('healthExam.examDetail')"
      width="80%"
    >
      <div v-if="currentExam" class="exam-detail">
        <InfoDescriptions :column="3" class="exam-info">
          <el-descriptions-item label="体检编号">{{ currentExam.examNo }}</el-descriptions-item>
          <el-descriptions-item label="体检日期">{{ currentExam.examDate }}</el-descriptions-item>
          <el-descriptions-item label="体检类型">{{ currentExam.examType }}</el-descriptions-item>
          <el-descriptions-item label="体检机构">{{ currentExam.examOrg }}</el-descriptions-item>
          <el-descriptions-item label="检查医生">{{ currentExam.examiner }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentExam.status === 'completed' ? 'success' : 'warning'">
              {{ currentExam.status === 'completed' ? '已完成' : '待审核' }}
            </el-tag>
          </el-descriptions-item>
        </InfoDescriptions>

        <CardPanel title="体检结论" class="section-card">
          <p>{{ currentExam.conclusion || '暂无' }}</p>
        </CardPanel>

        <CardPanel title="健康建议" class="section-card">
          <p>{{ currentExam.suggestion || '暂无' }}</p>
        </CardPanel>

        <CardPanel title="检验结果" class="section-card">
          <div class="result-grid">
            <ExamResultItem
              v-for="result in labResults"
              :key="result.id"
              :result="result"
            />
          </div>
          <el-empty v-if="!labResults.length" description="暂无检验结果" />
        </CardPanel>

        <CardPanel title="检查结果" class="section-card">
          <div class="result-grid">
            <ExamResultItem
              v-for="result in examResults"
              :key="result.id"
              :result="result"
              :show-ref-range="false"
            />
          </div>
          <el-empty v-if="!examResults.length" description="暂无检查结果" />
        </CardPanel>
      </div>
    </FormDialog>

    <FormDialog
      v-model="visitDetailVisible"
      title="就诊详情"
      width="70%"
    >
      <div v-if="currentVisit" class="visit-detail">
        <InfoDescriptions :column="2">
          <el-descriptions-item label="就诊号">{{ currentVisit.visitNo }}</el-descriptions-item>
          <el-descriptions-item label="就诊日期">{{ currentVisit.visitDate }}</el-descriptions-item>
          <el-descriptions-item label="科室">{{ currentVisit.deptName }}</el-descriptions-item>
          <el-descriptions-item label="医生">{{ currentVisit.doctorName }}</el-descriptions-item>
        </InfoDescriptions>

        <CardPanel title="主诉" class="section-card">
          <p>{{ currentVisit.chiefComplaint || '暂无' }}</p>
        </CardPanel>

        <CardPanel title="诊断" class="section-card">
          <p>{{ currentVisit.diagnosisText || '暂无' }}</p>
        </CardPanel>

        <CardPanel title="治疗方案" class="section-card">
          <p>{{ currentVisit.treatmentPlan || '暂无' }}</p>
        </CardPanel>
      </div>
    </FormDialog>
  </PageContainer>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import { 
  PageContainer, 
  PageHeader, 
  CardPanel, 
  SearchBar, 
  DataTable, 
  FormDialog, 
  InfoDescriptions 
} from '@/components/common'
import { ExamResultItem } from '@/components/business'
import { healthDataApi, type HealthExam, type ExamResult, type LabResult, type OutpatientVisit, type InpatientAdmission } from '@/api/healthData'

const { t } = useI18n()

const loading = ref(false)
const searchEmpiId = ref('')
const activeTab = ref('exams')

const exams = ref<HealthExam[]>([])
const visits = ref<OutpatientVisit[]>([])
const admissions = ref<InpatientAdmission[]>([])

const examDetailVisible = ref(false)
const visitDetailVisible = ref(false)
const currentExam = ref<HealthExam | null>(null)
const currentVisit = ref<OutpatientVisit | null>(null)
const labResults = ref<LabResult[]>([])
const examResults = ref<ExamResult[]>([])

const handleSearch = async () => {
  if (!searchEmpiId.value) {
    ElMessage.warning('请输入EMPI ID')
    return
  }
  
  loading.value = true
  try {
    const empiId = parseInt(searchEmpiId.value)
    
    const [examsRes, visitsRes, admissionsRes] = await Promise.all([
      healthDataApi.getExamsByEmpi(empiId),
      healthDataApi.getVisitsByEmpi(empiId),
      healthDataApi.getAdmissionsByEmpi(empiId)
    ])
    
    exams.value = examsRes.data
    visits.value = visitsRes.data
    admissions.value = admissionsRes.data
    
    ElMessage.success(`查询成功：体检${exams.value.length}条，门诊${visits.value.length}条，住院${admissions.value.length}条`)
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '查询失败')
  } finally {
    loading.value = false
  }
}

const viewExamDetail = async (exam: HealthExam) => {
  currentExam.value = exam
  examDetailVisible.value = true
  
  try {
    const [labRes, examRes] = await Promise.all([
      healthDataApi.getLabResults(exam.id),
      healthDataApi.getExamResults(exam.id)
    ])
    
    labResults.value = labRes.data
    examResults.value = examRes.data
  } catch (error: any) {
    ElMessage.error('获取详情失败')
  }
}

const viewVisitDetail = (visit: OutpatientVisit) => {
  currentVisit.value = visit
  visitDetailVisible.value = true
}
</script>

<style scoped lang="scss">
.data-tabs {
  padding: 0 20px;
}

.exam-detail,
.visit-detail {
  padding: 10px;
}

.exam-info {
  margin-bottom: 20px;
}

.section-card {
  margin-bottom: 16px;
}

.section-card p {
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin: 0;
}

.result-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 12px;
}
</style>
