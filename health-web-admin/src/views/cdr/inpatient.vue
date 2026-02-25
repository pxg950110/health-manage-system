<template>
  <div class="inpatient-list">
    <PageHeader :title="$t('cdr.inpatientRecords')" :subtitle="$t('cdr.inpatientRecordsDesc')" />

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item :label="$t('cdr.patientName')">
          <el-input v-model="searchForm.patientName" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.empi')">
          <el-input v-model="searchForm.empi" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.admissionDate')">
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
        <el-table-column prop="visitId" :label="$t('cdr.visitId')" width="140" />
        <el-table-column prop="patientName" :label="$t('cdr.patientName')" width="100">
          <template #default="{ row }">
            {{ getPatientName(row.empi) }}
          </template>
        </el-table-column>
        <el-table-column prop="admissionDate" :label="$t('cdr.admissionDate')" width="120">
          <template #default="{ row }">
            {{ formatDate(row.admissionDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="dischargeDate" :label="$t('cdr.dischargeDate')" width="120">
          <template #default="{ row }">
            {{ row.dischargeDate ? formatDate(row.dischargeDate) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="deptName" :label="$t('cdr.department')" width="120" />
        <el-table-column prop="wardName" :label="$t('cdr.ward')" width="100" />
        <el-table-column prop="bedNo" :label="$t('cdr.bedNo')" width="80" />
        <el-table-column :label="$t('cdr.hospitalDays')" width="100">
          <template #default="{ row }">
            {{ calculateDays(row.admissionDate, row.dischargeDate) }} {{ $t('cdr.days') }}
          </template>
        </el-table-column>
        <el-table-column prop="dischargeDiagnosis" :label="$t('cdr.dischargeDiagnosis')" min-width="150" />
        <el-table-column prop="dischargeType" :label="$t('cdr.dischargeType')" width="100">
          <template #default="{ row }">
            <el-tag :type="getDischargeTypeColor(row.dischargeType)" size="small">
              {{ getDischargeTypeName(row.dischargeType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.operation')" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">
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
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialog.visible" :title="$t('cdr.inpatientDetail')" width="700px">
      <template v-if="detailDialog.data">
        <el-descriptions :column="2" border>
          <el-descriptions-item :label="$t('cdr.visitId')">{{ detailDialog.data.visitId }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.empi')">{{ detailDialog.data.empi }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.admissionDate')">{{ formatDate(detailDialog.data.admissionDate) }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.dischargeDate')">{{ detailDialog.data.dischargeDate ? formatDate(detailDialog.data.dischargeDate) : '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.department')">{{ detailDialog.data.deptName }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.ward')">{{ detailDialog.data.wardName }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.bedNo')">{{ detailDialog.data.bedNo }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.hospitalDays')">{{ calculateDays(detailDialog.data.admissionDate, detailDialog.data.dischargeDate) }} {{ $t('cdr.days') }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <h4>{{ $t('cdr.admissionDiagnosis') }}</h4>
          <p>{{ detailDialog.data.admissionDiagnosis }}</p>
        </div>

        <div class="detail-section">
          <h4>{{ $t('cdr.dischargeDiagnosis') }}</h4>
          <p>{{ detailDialog.data.dischargeDiagnosis }}</p>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item :label="$t('cdr.dischargeType')">
            <el-tag :type="getDischargeTypeColor(detailDialog.data.dischargeType)" size="small">
              {{ getDischargeTypeName(detailDialog.data.dischargeType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.totalCost')">
            ¥{{ detailDialog.data.totalCost?.toFixed(2) || '0.00' }}
          </el-descriptions-item>
        </el-descriptions>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { cdrApi, type CdrInpatientRecord } from '@/api/cdr'
import PageHeader from '@/components/common/PageHeader.vue'

const { t } = useI18n()

const loading = ref(false)
const tableData = ref<CdrInpatientRecord[]>([])

const searchForm = reactive({
  patientName: '',
  empi: '',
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
  data: null as CdrInpatientRecord | null
})

onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const response = await cdrApi.getInpatientRecords({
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
    dateRange: []
  })
  handleSearch()
}

function viewDetail(row: CdrInpatientRecord) {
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

function calculateDays(admission: string, discharge: string): number {
  if (!admission) return 0
  const start = new Date(admission).getTime()
  const end = discharge ? new Date(discharge).getTime() : Date.now()
  return Math.ceil((end - start) / (1000 * 60 * 60 * 24))
}

function getDischargeTypeName(type: string): string {
  const typeMap: Record<string, string> = {
    cured: t('cdr.dischargeCured'),
    improved: t('cdr.dischargeImproved'),
    unchanged: t('cdr.dischargeUnchanged'),
    deteriorated: t('cdr.dischargeDeteriorated'),
    death: t('cdr.dischargeDeath'),
    transfer: t('cdr.dischargeTransfer'),
    auto: t('cdr.dischargeAuto')
  }
  return typeMap[type] || type
}

function getDischargeTypeColor(type: string): string {
  const colorMap: Record<string, string> = {
    cured: 'success',
    improved: 'success',
    unchanged: 'info',
    deteriorated: 'warning',
    death: 'danger',
    transfer: 'primary',
    auto: 'warning'
  }
  return colorMap[type] || 'info'
}
</script>

<style scoped>
.inpatient-list {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.detail-section {
  margin: 20px 0;
}

.detail-section h4 {
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.detail-section p {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  line-height: 1.6;
  margin: 0;
}
</style>
