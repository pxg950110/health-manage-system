<template>
  <div class="follow-up-plan">
    <!-- 待随访患者列表 -->
    <div class="section-title">
      <el-icon><Bell /></el-icon>
      待随访患者
      <el-tag type="warning" size="small" style="margin-left: 8px">
        {{ pendingPatients.length }} 人
      </el-tag>
    </div>

    <el-table
      v-if="pendingPatients.length"
      :data="pendingPatients"
      stripe
      size="small"
      class="pending-table"
    >
      <el-table-column label="患者" min-width="150">
        <template #default="{ row }">
          <div class="patient-cell">
            <el-avatar :size="32" class="patient-avatar">
              {{ row.patientName?.charAt(0) }}
            </el-avatar>
            <div>
              <div class="patient-name">{{ row.patientName }}</div>
              <div class="patient-no">{{ row.patientNo }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="风险等级" width="100">
        <template #default="{ row }">
          <RiskBadge :level="row.riskLevel || 'low'" />
        </template>
      </el-table-column>
      <el-table-column label="应随访日期" width="120">
        <template #default="{ row }">
          <span class="overdue-text">{{ row.nextFollowUp }}</span>
        </template>
      </el-table-column>
      <el-table-column label="逾期天数" width="100">
        <template #default="{ row }">
          <el-tag type="danger" size="small" effect="dark">
            {{ getOverdueDays(row.nextFollowUp) }} 天
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleViewPatient(row)">
            查看详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-else :image-size="60" description="暂无待随访患者" />

    <!-- 随访计划表格 -->
    <div class="section-title" style="margin-top: 24px">
      <el-icon><Calendar /></el-icon>
      随访计划列表
    </div>

    <el-table
      :data="followUpPlans"
      v-loading="loading"
      stripe
      class="plan-table"
    >
      <el-table-column prop="nextFollowUp" label="计划日期" width="120" sortable>
        <template #default="{ row }">
          {{ row.nextFollowUp || '-' }}
        </template>
      </el-table-column>

      <el-table-column label="患者" min-width="140">
        <template #default="{ row }">
          <div>{{ row.patientName }}</div>
          <div class="patient-no">{{ row.patientNo }}</div>
        </template>
      </el-table-column>

      <el-table-column label="类型" width="120">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">
            {{ getFollowUpType(row) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getFollowUpStatusType(row.nextFollowUp)" size="small">
            {{ getFollowUpStatusLabel(row.nextFollowUp) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="风险等级" width="110">
        <template #default="{ row }">
          <RiskBadge :level="row.riskLevel || 'low'" />
        </template>
      </el-table-column>

      <el-table-column label="管理状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTypeMap[row.status] || 'info'" size="small">
            {{ statusLabelMap[row.status] || row.status }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleViewPatient(row)">
            查看详情
          </el-button>
          <el-button type="success" link size="small" @click="handleMarkDone(row)">
            已完成
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!followUpPlans.length && !loading" description="暂无随访计划" />

    <!-- 分页 -->
    <div v-if="followUpPlans.length" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, Calendar } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  specialDiseaseApi,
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
const records = ref<SpecialDiseaseRecord[]>([])

const pagination = reactive({
  page: 1,
  size: 20,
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

// 全部随访计划（按 nextFollowUp 排序）
const followUpPlans = computed(() => {
  return [...records.value]
    .filter(r => r.nextFollowUp)
    .sort((a, b) => new Date(a.nextFollowUp!).getTime() - new Date(b.nextFollowUp!).getTime())
})

// 待随访患者（7天内到期或已逾期）
const pendingPatients = computed(() => {
  const now = Date.now()
  const sevenDaysLater = now + 7 * 24 * 3600 * 1000
  return records.value.filter(r => {
    if (!r.nextFollowUp) return false
    const d = new Date(r.nextFollowUp).getTime()
    return d <= sevenDaysLater
  })
})

function getOverdueDays(date?: string): number {
  if (!date) return 0
  const diff = Date.now() - new Date(date).getTime()
  return Math.max(0, Math.ceil(diff / (24 * 3600 * 1000)))
}

function getFollowUpType(record: SpecialDiseaseRecord): string {
  const freq = record.followUpFrequency || props.diseaseConfig.followUpDefaultFrequency || 30
  if (freq <= 7) return '周随访'
  if (freq <= 30) return '月随访'
  if (freq <= 90) return '季随访'
  return '年随访'
}

function getFollowUpStatusType(date?: string): string {
  if (!date) return 'info'
  const d = new Date(date).getTime()
  if (d < Date.now()) return 'danger'
  if (d < Date.now() + 7 * 24 * 3600 * 1000) return 'warning'
  return 'success'
}

function getFollowUpStatusLabel(date?: string): string {
  if (!date) return '未知'
  const d = new Date(date).getTime()
  if (d < Date.now()) return '已逾期'
  if (d < Date.now() + 7 * 24 * 3600 * 1000) return '即将到期'
  return '待执行'
}

function handleViewPatient(row: SpecialDiseaseRecord) {
  router.push(`/special-disease/records/${row.id}`)
}

async function handleMarkDone(row: SpecialDiseaseRecord) {
  try {
    // 设置下次随访日期为 N 天后
    const freq = row.followUpFrequency || props.diseaseConfig.followUpDefaultFrequency || 30
    const nextDate = new Date(Date.now() + freq * 24 * 3600 * 1000)
      .toISOString().slice(0, 10)
    await specialDiseaseApi.updateRecord(row.id, { nextFollowUp: nextDate })
    ElMessage.success('已标记完成，下次随访日期已更新')
    loadData()
  } catch {
    ElMessage.error('操作失败')
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await specialDiseaseApi.getRecords({
      diseaseCode: props.diseaseCode,
      size: 100,
      page: pagination.page,
    })
    const data = res.data as any
    records.value = data?.data || data?.records || data || []
    pagination.total = data?.total || records.value.length
  } catch (error) {
    console.error('[FollowUpPlan] loadData failed:', error)
    records.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.follow-up-plan {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.pending-table,
.plan-table {
  border-radius: var(--radius-md);
}

.patient-cell {
  display: flex;
  align-items: center;
  gap: 10px;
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
