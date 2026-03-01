<template>
  <div class="lab-report-detail">
    <PageHeader :title="$t('cdr.labReportDetail')" show-back @back="$router.back()" />

    <el-card v-loading="loading">
      <!-- 报告基本信息 -->
      <template #header>
        <div class="report-header">
          <div class="report-info">
            <h3>{{ report.examType }}</h3>
            <p class="report-no">{{ $t('cdr.reportNo') }}: {{ report.reportNo }}</p>
          </div>
          <div class="report-status">
            <el-tag :type="report.reportStatus === 'final' ? 'success' : 'info'" size="large">
              {{ report.reportStatus === 'final' ? $t('cdr.finalReport') : $t('cdr.preliminaryReport') }}
            </el-tag>
          </div>
        </div>
      </template>

      <!-- 患者信息 -->
      <el-descriptions :column="4" border class="patient-info">
        <el-descriptions-item :label="$t('cdr.empi')">{{ report.empi }}</el-descriptions-item>
        <el-descriptions-item :label="$t('cdr.specimenType')">{{ report.specimenType }}</el-descriptions-item>
        <el-descriptions-item :label="$t('cdr.orderDate')">{{ formatTime(report.orderDate) }}</el-descriptions-item>
        <el-descriptions-item :label="$t('cdr.reportDate')">{{ formatTime(report.reportDate) }}</el-descriptions-item>
      </el-descriptions>

      <!-- 检验结果 -->
      <div class="results-section">
        <h4>{{ $t('cdr.labResults') }}</h4>
        <el-table :data="report.results" stripe border>
          <el-table-column prop="itemCode" :label="$t('cdr.itemCode')" width="100" />
          <el-table-column prop="itemName" :label="$t('cdr.itemName')" min-width="150" />
          <el-table-column prop="resultValue" :label="$t('cdr.resultValue')" width="120">
            <template #default="{ row }">
              <span :class="{ 'abnormal-value': row.abnormalFlag !== 'N' }">
                {{ row.resultValue }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="resultUnit" :label="$t('cdr.resultUnit')" width="80" />
          <el-table-column prop="resultIndicator" :label="$t('cdr.indicator')" width="80" align="center">
            <template #default="{ row }">
              <span v-if="row.resultIndicator === '↑'" class="indicator-high">↑</span>
              <span v-else-if="row.resultIndicator === '↓'" class="indicator-low">↓</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="referenceRange" :label="$t('cdr.referenceRange')" width="120" />
          <el-table-column prop="abnormalFlag" :label="$t('cdr.abnormalFlag')" width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.abnormalFlag === 'N'" type="success" size="small">
                {{ $t('cdr.normal') }}
              </el-tag>
              <el-tag v-else-if="row.abnormalFlag === 'H' || row.abnormalFlag === 'HH'" type="warning" size="small">
                {{ row.abnormalFlag === 'HH' ? $t('cdr.highHigh') : $t('cdr.high') }}
              </el-tag>
              <el-tag v-else-if="row.abnormalFlag === 'L' || row.abnormalFlag === 'LL'" type="danger" size="small">
                {{ row.abnormalFlag === 'LL' ? $t('cdr.lowLow') : $t('cdr.low') }}
              </el-tag>
              <el-tag v-else type="info" size="small">{{ row.abnormalFlag }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 报告信息 -->
      <div class="report-meta">
        <el-descriptions :column="2" border>
          <el-descriptions-item :label="$t('cdr.reporter')">{{ report.reporterName }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.reviewer')">{{ report.reviewerName }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.reviewTime')">{{ formatTime(report.reviewTime) }}</el-descriptions-item>
          <el-descriptions-item :label="$t('cdr.createdAt')">{{ formatTime(report.createdAt) }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 操作按钮 -->
      <div class="actions">
        <el-button type="primary" @click="viewTrend">
          <el-icon><TrendCharts /></el-icon>
          {{ $t('cdr.viewTrend') }}
        </el-button>
        <el-button @click="printReport">
          <el-icon><Printer /></el-icon>
          {{ $t('common.print') }}
        </el-button>
        <el-button @click="exportReport">
          <el-icon><Download /></el-icon>
          {{ $t('common.export') }}
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { TrendCharts, Printer, Download } from '@element-plus/icons-vue'
import { cdrApi, type CdrLabReport } from '@/api/cdr'
import PageHeader from '@/components/common/PageHeader.vue'

const route = useRoute()
const router = useRouter()
const { t } = useI18n()

const loading = ref(false)
const report = ref<CdrLabReport>({
  id: 0,
  empi: '',
  orderId: '',
  orderNo: '',
  orderDate: '',
  examType: '',
  specimenType: '',
  reportId: '',
  reportNo: '',
  reportDate: '',
  reportStatus: '',
  reporterName: '',
  reviewerName: '',
  reviewTime: '',
  results: [],
  createdAt: ''
})

onMounted(async () => {
  const id = Number(route.params.id)
  if (id) {
    await loadReport(id)
  }
})

async function loadReport(id: number) {
  loading.value = true
  try {
    const response = await cdrApi.getLabReport(id)
    report.value = response.data
  } catch (error) {
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

function viewTrend() {
  router.push({
    path: '/cdr/lab-trend',
    query: { empi: report.value.empi }
  })
}

function printReport() {
  window.print()
}

function exportReport() {
  import('@/utils/export').then(({ exportToExcel, exportTableToExcel }) => {
    const headers = [
      { key: 'itemCode', label: t('cdr.itemCode') },
      { key: 'itemName', label: t('cdr.itemName') },
      { key: 'resultValue', label: t('cdr.resultValue') },
      { key: 'resultUnit', label: t('cdr.resultUnit') },
      { key: 'resultIndicator', label: t('cdr.indicator') },
      { key: 'referenceRange', label: t('cdr.referenceRange') },
      { key: 'abnormalFlag', label: t('cdr.abnormalFlag') }
    ]

    const data = report.value.results.map(item => ({
      itemCode: item.itemCode,
      itemName: item.itemName,
      resultValue: item.resultValue,
      resultUnit: item.resultUnit,
      resultIndicator: item.resultIndicator || '-',
      referenceRange: item.referenceRange || '-',
      abnormalFlag: item.abnormalFlag === 'N' ? t('cdr.normal') : item.abnormalFlag
    }))

    exportTableToExcel(
      headers,
      data,
      `${report.value.examType}_${report.value.reportNo}`
    )
    ElMessage.success(t('messages.exportSuccess'))
  }).catch(() => {
    ElMessage.error(t('messages.exportFailed'))
  })
}

function formatTime(time: string): string {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}
</script>

<style scoped>
.lab-report-detail {
  padding: 0;
}

.report-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.report-info h3 {
  margin: 0 0 4px;
  font-size: 18px;
}

.report-no {
  margin: 0;
  color: #909399;
  font-size: 13px;
}

.patient-info {
  margin-bottom: 20px;
}

.results-section {
  margin: 20px 0;
}

.results-section h4 {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 600;
}

.abnormal-value {
  color: #E6A23C;
  font-weight: bold;
}

.indicator-high {
  color: #E6A23C;
  font-weight: bold;
}

.indicator-low {
  color: #409EFF;
  font-weight: bold;
}

.report-meta {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #EBEEF5;
}

.actions {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #EBEEF5;
  display: flex;
  gap: 12px;
}

@media print {
  .actions {
    display: none;
  }
}
</style>
