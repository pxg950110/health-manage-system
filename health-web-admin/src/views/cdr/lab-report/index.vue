<template>
  <div class="lab-report-list">
    <PageHeader :title="$t('cdr.labReports')" :subtitle="$t('cdr.labReportsDesc')" />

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
            <el-option label="血常规" value="血常规" />
            <el-option label="生化全项" value="生化全项" />
            <el-option label="尿常规" value="尿常规" />
            <el-option label="凝血功能" value="凝血功能" />
            <el-option label="甲状腺功能" value="甲状腺功能" />
            <el-option label="肿瘤标志物" value="肿瘤标志物" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('cdr.reportDate')">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            :range-separator="$t('common.to')"
            :start-placeholder="$t('common.startDate')"
            :end-placeholder="$t('common.endDate')"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item :label="$t('cdr.abnormalFlag')">
          <el-select v-model="searchForm.hasAbnormal" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('common.all')" value="" />
            <el-option :label="$t('cdr.hasAbnormal')" value="true" />
            <el-option :label="$t('cdr.noAbnormal')" value="false" />
          </el-select>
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
        <el-table-column prop="examType" :label="$t('cdr.examType')" width="120" />
        <el-table-column prop="specimenType" :label="$t('cdr.specimenType')" width="100" />
        <el-table-column prop="reportDate" :label="$t('cdr.reportDate')" width="160">
          <template #default="{ row }">
            {{ formatTime(row.reportDate) }}
          </template>
        </el-table-column>
        <el-table-column :label="$t('cdr.abnormalItems')" min-width="200">
          <template #default="{ row }">
            <template v-if="getAbnormalItems(row.results).length > 0">
              <el-tag
                v-for="item in getAbnormalItems(row.results).slice(0, 3)"
                :key="item.itemCode"
                type="warning"
                size="small"
                class="abnormal-tag"
              >
                {{ item.itemName }} {{ item.resultIndicator }}
              </el-tag>
              <el-tag v-if="getAbnormalItems(row.results).length > 3" type="info" size="small">
                +{{ getAbnormalItems(row.results).length - 3 }}
              </el-tag>
            </template>
            <span v-else class="normal-text">{{ $t('cdr.allNormal') }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reportStatus" :label="$t('cdr.reportStatus')" width="100">
          <template #default="{ row }">
            <el-tag :type="row.reportStatus === 'final' ? 'success' : 'info'" size="small">
              {{ row.reportStatus === 'final' ? $t('cdr.finalReport') : $t('cdr.preliminaryReport') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.operation')" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row.id)">
              {{ $t('common.view') }}
            </el-button>
            <el-button type="primary" link @click="viewTrend(row)">
              {{ $t('cdr.viewTrend') }}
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { cdrApi, type CdrLabReport, type CdrLabResult } from '@/api/cdr'
import PageHeader from '@/components/common/PageHeader.vue'

const router = useRouter()
const { t } = useI18n()

const loading = ref(false)
const tableData = ref<CdrLabReport[]>([])

const searchForm = reactive({
  patientName: '',
  empi: '',
  examType: '',
  dateRange: [] as string[],
  hasAbnormal: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

// 患者名称缓存
const patientNameMap = ref<Record<string, string>>({})

onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const response = await cdrApi.getLabReports({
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
    dateRange: [],
    hasAbnormal: ''
  })
  handleSearch()
}

function viewDetail(id: number) {
  router.push(`/cdr/lab-report/${id}`)
}

function viewTrend(row: CdrLabReport) {
  router.push({
    path: '/cdr/lab-trend',
    query: { empi: row.empi }
  })
}

function getPatientName(empi: string): string {
  return patientNameMap.value[empi] || empi
}

function getAbnormalItems(results: CdrLabResult[]): CdrLabResult[] {
  if (!results) return []
  return results.filter(r => r.abnormalFlag !== 'N')
}

function formatTime(time: string): string {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}
</script>

<style scoped>
.lab-report-list {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.abnormal-tag {
  margin-right: 4px;
  margin-bottom: 4px;
}

.normal-text {
  color: #67C23A;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
