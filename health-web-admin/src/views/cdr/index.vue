<template>
  <div class="cdr-dashboard">
    <PageHeader :title="$t('cdr.dashboard')" :subtitle="$t('cdr.dashboardDesc')" />

    <!-- 同步状态卡片 -->
    <el-row :gutter="20" class="sync-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <StatCard
          :title="$t('cdr.todaySync')"
          :value="dashboard.todaySyncCount"
          icon="Refresh"
          color="#409EFF"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <StatCard
          :title="$t('cdr.totalPatients')"
          :value="dashboard.totalPatients"
          icon="User"
          color="#67C23A"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <StatCard
          :title="$t('cdr.totalLabReports')"
          :value="dashboard.totalLabReports"
          icon="Document"
          color="#E6A23C"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <StatCard
          :title="$t('cdr.pendingAlerts')"
          :value="dashboard.pendingAlerts"
          icon="Warning"
          color="#F56C6C"
          :badge="dashboard.pendingAlerts > 0"
        />
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <!-- 同步状态 -->
      <el-col :xs="24" :lg="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>{{ $t('cdr.syncStatus') }}</span>
              <el-button text type="primary" @click="refreshSyncStatus">
                <el-icon><Refresh /></el-icon>
              </el-button>
            </div>
          </template>
          <el-table :data="dashboard.syncStatus" stripe>
            <el-table-column prop="dataType" :label="$t('cdr.dataType')">
              <template #default="{ row }">
                {{ getDataTypeName(row.dataType) }}
              </template>
            </el-table-column>
            <el-table-column prop="lastSyncTime" :label="$t('cdr.lastSyncTime')" width="180">
              <template #default="{ row }">
                {{ formatTime(row.lastSyncTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="syncCount" :label="$t('cdr.syncCount')" width="100" />
            <el-table-column prop="status" :label="$t('cdr.status')" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 最近同步记录 -->
      <el-col :xs="24" :lg="12">
        <el-card class="box-card">
          <template #header>
            <span>{{ $t('cdr.recentSyncs') }}</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="item in dashboard.recentSyncs"
              :key="item.time"
              :timestamp="formatTime(item.time)"
              placement="top"
            >
              <el-card shadow="hover" class="timeline-card">
                <div class="sync-item">
                  <span class="type">{{ getDataTypeName(item.type) }}</span>
                  <span class="count">+{{ item.count }}</span>
                  <el-tag :type="item.status === 'success' ? 'success' : 'danger'" size="small">
                    {{ item.status === 'success' ? $t('common.success') : $t('common.failed') }}
                  </el-tag>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <el-card class="quick-actions">
      <template #header>
        <span>{{ $t('cdr.quickActions') }}</span>
      </template>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="3">
          <div class="action-item" @click="$router.push('/cdr/lab-report')">
            <el-icon :size="32" color="#409EFF"><Document /></el-icon>
            <span>{{ $t('cdr.labReports') }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6" :lg="3">
          <div class="action-item" @click="$router.push('/cdr/lab-trend')">
            <el-icon :size="32" color="#67C23A"><TrendCharts /></el-icon>
            <span>{{ $t('cdr.labTrend') }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6" :lg="3">
          <div class="action-item" @click="$router.push('/cdr/diagnosis')">
            <el-icon :size="32" color="#E6A23C"><FirstAidKit /></el-icon>
            <span>{{ $t('cdr.diagnosisHistory') }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6" :lg="3">
          <div class="action-item" @click="$router.push('/cdr/prescription')">
            <el-icon :size="32" color="#909399"><Memo /></el-icon>
            <span>{{ $t('cdr.prescriptions') }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6" :lg="3">
          <div class="action-item" @click="$router.push('/cdr/exam-report')">
            <el-icon :size="32" color="#9B59B6"><Picture /></el-icon>
            <span>{{ $t('cdr.examReports') }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6" :lg="3">
          <div class="action-item" @click="$router.push('/cdr/inpatient')">
            <el-icon :size="32" color="#3498DB"><House /></el-icon>
            <span>{{ $t('cdr.inpatientRecords') }}</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6" :lg="3">
          <div class="action-item" @click="$router.push('/cdr/alerts')">
            <el-icon :size="32" color="#F56C6C"><Bell /></el-icon>
            <span>{{ $t('cdr.alerts') }}</span>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Document, TrendCharts, FirstAidKit, Memo, Picture, Bell, House, Refresh } from '@element-plus/icons-vue'
import { cdrApi, type CdrDashboard } from '@/api/cdr'
import PageHeader from '@/components/common/PageHeader.vue'
import StatCard from '@/components/common/StatCard.vue'

const { t } = useI18n()

const dashboard = ref<CdrDashboard>({
  syncStatus: [],
  todaySyncCount: 0,
  totalPatients: 0,
  totalLabReports: 0,
  totalDiagnoses: 0,
  pendingAlerts: 0,
  recentSyncs: []
})

const loading = ref(false)

onMounted(async () => {
  await loadDashboard()
})

async function loadDashboard() {
  loading.value = true
  try {
    const response = await cdrApi.getDashboard()
    dashboard.value = response.data
  } catch (error) {
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

async function refreshSyncStatus() {
  await loadDashboard()
  ElMessage.success(t('messages.refreshSuccess'))
}

function getDataTypeName(type: string): string {
  const typeMap: Record<string, string> = {
    diagnosis: t('cdr.dataTypeDiagnosis'),
    lab_report: t('cdr.dataTypeLabReport'),
    prescription: t('cdr.dataTypePrescription'),
    exam_report: t('cdr.dataTypeExamReport'),
    inpatient: t('cdr.dataTypeInpatient'),
    patient: t('cdr.dataTypePatient')
  }
  return typeMap[type] || type
}

function getStatusType(status: string): string {
  const typeMap: Record<string, string> = {
    success: 'success',
    failed: 'danger',
    syncing: 'warning'
  }
  return typeMap[status] || 'info'
}

function getStatusName(status: string): string {
  const nameMap: Record<string, string> = {
    success: t('cdr.statusSuccess'),
    failed: t('cdr.statusFailed'),
    syncing: t('cdr.statusSyncing')
  }
  return nameMap[status] || status
}

function formatTime(time: string): string {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}
</script>

<style scoped>
.cdr-dashboard {
  padding: 0;
}

.sync-cards {
  margin-bottom: 20px;
}

.sync-cards .el-col {
  margin-bottom: 10px;
}

.box-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.timeline-card {
  padding: 10px;
}

.sync-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sync-item .type {
  flex: 1;
  font-weight: 500;
}

.sync-item .count {
  color: #67C23A;
  font-weight: bold;
}

.quick-actions {
  margin-top: 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}

.action-item:hover {
  background: #f5f7fa;
  transform: translateY(-2px);
}

.action-item span {
  font-size: 14px;
  color: #606266;
}
</style>
