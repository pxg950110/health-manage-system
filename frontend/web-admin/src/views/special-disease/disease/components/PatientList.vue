<template>
  <div class="patient-list">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchForm.patientName"
        placeholder="搜索患者姓名"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>

      <el-select v-model="searchForm.riskLevel" placeholder="风险等级" clearable style="width: 140px">
        <el-option label="低危" value="low" />
        <el-option label="中危" value="medium" />
        <el-option label="高危" value="high" />
        <el-option label="极高危" value="very_high" />
      </el-select>

      <el-select v-model="searchForm.status" placeholder="管理状态" clearable style="width: 140px">
        <el-option label="活跃" value="active" />
        <el-option label="稳定" value="stable" />
        <el-option label="控制良好" value="controlled" />
        <el-option label="恶化" value="worsening" />
      </el-select>

      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>
        重置
      </el-button>
    </div>

    <!-- 表格 -->
    <el-table
      :data="records"
      v-loading="loading"
      stripe
      class="patient-table"
      @row-click="handleRowClick"
    >
      <el-table-column label="患者" min-width="180">
        <template #default="{ row }">
          <div class="patient-cell">
            <el-avatar :size="36" class="patient-avatar">
              {{ row.patientName?.charAt(0) }}
            </el-avatar>
            <div class="patient-info">
              <div class="patient-name">{{ row.patientName }}</div>
              <div class="patient-no">{{ row.patientNo }}</div>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="风险等级" width="120">
        <template #default="{ row }">
          <RiskBadge :level="row.riskLevel || 'low'" />
        </template>
      </el-table-column>

      <el-table-column label="最近指标" min-width="200">
        <template #default="{ row }">
          <div v-if="row.latestIndicators?.length" class="indicator-tags">
            <el-tag
              v-for="ind in row.latestIndicators.slice(0, 3)"
              :key="ind.code"
              size="small"
              :type="ind.isAbnormal ? 'danger' : 'success'"
              effect="light"
            >
              {{ ind.name }}: {{ ind.value }} {{ ind.unit }}
            </el-tag>
          </div>
          <span v-else class="text-muted">-</span>
        </template>
      </el-table-column>

      <el-table-column label="管理状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusTypeMap[row.status] || 'info'" size="small">
            {{ statusLabelMap[row.status] || row.status }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="下次随访" width="120">
        <template #default="{ row }">
          <span :class="{ 'overdue-text': isOverdue(row.nextFollowUp) }">
            {{ row.nextFollowUp || '-' }}
          </span>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click.stop="handleRowClick(row)">
            查看详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSearch"
        @current-change="loadRecords"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh } from '@element-plus/icons-vue'
import {
  specialDiseaseApi,
  specialDiseaseIndicatorApi,
  type SpecialDiseaseRecord,
} from '@/api/special-disease'
import type { DiseaseConfig } from '../../composables/diseaseConfigs'
import RiskBadge from '../../components/RiskBadge.vue'

const props = defineProps<{
  diseaseCode: string
  diseaseConfig: DiseaseConfig
}>()

const router = useRouter()
const loading = ref(false)
const records = ref<(SpecialDiseaseRecord & { latestIndicators?: any[] })[]>([])

const searchForm = reactive({
  patientName: '',
  riskLevel: '',
  status: '',
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
})

const statusTypeMap: Record<string, string> = {
  active: 'danger',
  stable: 'success',
  controlled: 'primary',
  worsening: 'warning',
  resolved: 'info',
}

const statusLabelMap: Record<string, string> = {
  active: '活跃',
  stable: '稳定',
  controlled: '控制良好',
  worsening: '恶化',
  resolved: '已解决',
}

function isOverdue(date?: string): boolean {
  if (!date) return false
  return new Date(date).getTime() < Date.now()
}

async function loadRecords() {
  loading.value = true
  try {
    const params: any = {
      diseaseCode: props.diseaseCode,
      page: pagination.page,
      size: pagination.size,
    }
    if (searchForm.patientName) params.patientName = searchForm.patientName
    if (searchForm.riskLevel) params.riskLevel = searchForm.riskLevel
    if (searchForm.status) params.status = searchForm.status

    const res = await specialDiseaseApi.getRecords(params)
    const data = res.data as any
    records.value = data?.data || data?.records || data || []
    pagination.total = data?.total || records.value.length

    // 尝试加载每个记录的最新指标
    for (const record of records.value) {
      try {
        const indRes = await specialDiseaseIndicatorApi.getIndicators(record.id, { code: '' })
        const indicators = (indRes.data as any)?.data || indRes.data || []
        if (Array.isArray(indicators) && indicators.length) {
          record.latestIndicators = indicators.slice(0, 3).map((ind: any) => ({
            code: ind.indicatorCode,
            name: ind.indicatorName || ind.indicatorCode,
            value: ind.indicatorValue,
            unit: ind.unit || '',
            isAbnormal: ind.isAbnormal || false,
          }))
        }
      } catch {
        // skip
      }
    }
  } catch (error) {
    console.error('[PatientList] loadRecords failed:', error)
    records.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  loadRecords()
}

function handleReset() {
  searchForm.patientName = ''
  searchForm.riskLevel = ''
  searchForm.status = ''
  handleSearch()
}

function handleRowClick(row: SpecialDiseaseRecord) {
  router.push(`/special-disease/records/${row.id}`)
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped lang="scss">
.patient-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.patient-table {
  border-radius: var(--radius-md);
}

.patient-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.patient-avatar {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: white;
  font-weight: 600;
  flex-shrink: 0;
}

.patient-name {
  font-weight: 500;
}

.patient-no {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.indicator-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.text-muted {
  color: var(--color-text-tertiary);
}

.overdue-text {
  color: var(--color-danger);
  font-weight: 500;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 12px;
}
</style>
