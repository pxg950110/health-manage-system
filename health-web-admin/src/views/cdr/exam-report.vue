<template>
  <div class="exam-report-list">
    <PageHeader :title="$t('cdr.examReports')" :subtitle="$t('cdr.examReportsDesc')" />

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item :label="$t('cdr.patientName')">
          <el-input v-model="searchForm.patientName" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.empi')">
          <el-input v-model="searchForm.empi" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.examType')">
          <el-select v-model="searchForm.examType" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option label="CT" value="CT" />
            <el-option label="MRI" value="MRI" />
            <el-option label="X光" value="XRAY" />
            <el-option label="超声" value="ULTRASOUND" />
            <el-option label="心电图" value="ECG" />
            <el-option label="内镜" value="ENDOSCOPY" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('cdr.examDate')">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            :range-separator="$t('common.to')"
            :start-placeholder="$t('common.startDate')"
            :end-placeholder="$t('common.endDate')"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">{{ $t('common.search') }}</el-button>
          <el-button @click="handleReset">{{ $t('common.reset') }}</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="reportNo" :label="$t('cdr.reportNo')" width="160" />
        <el-table-column prop="patientName" :label="$t('cdr.patientName')" width="100">
          <template #default="{ row }">
            {{ getPatientName(row.empi) }}
          </template>
        </el-table-column>
        <el-table-column prop="examType" :label="$t('cdr.examType')" width="100" />
        <el-table-column prop="examPart" :label="$t('cdr.examPart')" width="120" />
        <el-table-column prop="examDate" :label="$t('cdr.examDate')" width="120">
          <template #default="{ row }">
            {{ formatDate(row.examDate) }}
          </template>
        </el-table-column>
        <el-table-column :label="$t('cdr.conclusion')" min-width="200">
          <template #default="{ row }">
            <div class="conclusion-text">
              {{ row.conclusion?.substring(0, 50) }}{{ row.conclusion?.length > 50 ? '...' : '' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="reportStatus" :label="$t('cdr.reportStatus')" width="100">
          <template #default="{ row }">
            <el-tag :type="row.reportStatus === 'final' ? 'success' : 'info'" size="small">
              {{ row.reportStatus === 'final' ? $t('cdr.finalReport') : $t('cdr.preliminaryReport') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.operation')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">
              {{ $t('common.view') }}
            </el-button>
            <el-button v-if="row.imageUrls?.length > 0" type="primary" link @click="viewImages(row)">
              {{ $t('cdr.viewImages') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 报告详情弹窗 -->
    <el-dialog v-model="detailDialog.visible" :title="$t('cdr.examReportDetail')" width="800px">
      <template v-if="detailDialog.data">
        <el-descriptions :column="3" border>
          <el-descriptions-item :label="$t('cdr.reportNo')">{{ detailDialog.data.reportNo }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.examType')">{{ detailDialog.data.examType }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.examPart')">{{ detailDialog.data.examPart }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.examDate')">{{ formatDate(detailDialog.data.examDate) }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.reportDate')">{{ formatDate(detailDialog.data.reportDate) }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.reporter')">{{ detailDialog.data.reporterName }}</el-descriptions-item>
        </el-descriptions>

        <div class="report-section">
          <h4>{{ $t('cdr.reportText') }}</h4>
          <div class="report-text">{{ detailDialog.data.reportText }}</div>
        </div>

        <div class="report-section">
          <h4>{{ $t('cdr.conclusion') }}</h4>
          <div class="conclusion">{{ detailDialog.data.conclusion }}</div>
        </div>

        <div v-if="detailDialog.data.imageUrls?.length > 0" class="report-section">
          <h4>{{ $t('cdr.images') }}</h4>
          <div class="image-list">
            <el-image
              v-for="(url, index) in detailDialog.data.imageUrls"
              :key="index"
              :src="url"
              :preview-src-list="detailDialog.data.imageUrls"
              fit="cover"
              class="exam-image"
            />
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { cdrApi, type CdrExamReport } from '@/api/cdr'
import PageHeader from '@/components/common/PageHeader.vue'

const { t } = useI18n()

const loading = ref(false)
const tableData = ref<CdrExamReport[]>([])

const searchForm = reactive({
  patientName: '',
  empi: '',
  examType: '',
  dateRange: [] as string[]
})

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

const patientNameMap = ref<Record<string, string>>({})

const detailDialog = reactive({
  visible: false,
  data: null as CdrExamReport | null
})

onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const response = await cdrApi.getExamReports({
      empi: searchForm.empi || undefined,
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    tableData.value = response.data.list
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
    patientName: '',
    empi: '',
    examType: '',
    dateRange: []
  })
  handleSearch()
}

function viewDetail(row: CdrExamReport) {
  detailDialog.data = row
  detailDialog.visible = true
}

function viewImages(row: CdrExamReport) {
  detailDialog.data = row
  detailDialog.visible = true
}

function getPatientName(empi: string): string {
  return patientNameMap.value[empi] || empi
}

function formatDate(date: string): string {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}
</script>

<style scoped>
.exam-report-list {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.conclusion-text {
  color: #606266;
  line-height: 1.5;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.report-section {
  margin-top: 20px;
}

.report-section h4 {
  margin-bottom: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.report-text,
.conclusion {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.exam-image {
  width: 120px;
  height: 120px;
  border-radius: 4px;
  cursor: pointer;
}
</style>
