<template>
  <div class="cdr-alerts">
    <PageHeader :title="$t('cdr.alerts')" :subtitle="$t('cdr.alertsDesc')" />

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="12" :sm="6">
        <StatCard
          :title="$t('cdr.totalAlerts')"
          :value="stats.total"
          icon="Bell"
          color="#409EFF"
        />
      </el-col>
      <el-col :xs="12" :sm="6">
        <StatCard
          :title="$t('cdr.pendingAlerts')"
          :value="stats.pending"
          icon="Clock"
          color="#E6A23C"
        />
      </el-col>
      <el-col :xs="12" :sm="6">
        <StatCard
          :title="$t('cdr.processedAlerts')"
          :value="stats.processed"
          icon="CircleCheck"
          color="#67C23A"
        />
      </el-col>
      <el-col :xs="12" :sm="6">
        <StatCard
          :title="$t('cdr.criticalAlerts')"
          :value="stats.critical"
          icon="Warning"
          color="#F56C6C"
          :badge="stats.critical > 0"
        />
      </el-col>
    </el-row>

    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item :label="$t('cdr.alertLevel')">
          <el-select v-model="searchForm.level" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('cdr.levelCritical')" value="critical" />
            <el-option :label="$t('cdr.levelWarning')" value="warning" />
            <el-option :label="$t('cdr.levelInfo')" value="info" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('cdr.alertStatus')">
          <el-select v-model="searchForm.status" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('cdr.statusPending')" value="pending" />
            <el-option :label="$t('cdr.statusProcessing')" value="processing" />
            <el-option :label="$t('cdr.statusProcessed')" value="processed" />
            <el-option :label="$t('cdr.statusIgnored')" value="ignored" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('cdr.alertType')">
          <el-select v-model="searchForm.type" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('cdr.typeLabCritical')" value="lab_critical" />
            <el-option :label="$t('cdr.typeLabAbnormal')" value="lab_abnormal" />
            <el-option :label="$t('cdr.typeTrendAbnormal')" value="trend_abnormal" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">{{ $t('common.search') }}</el-button>
          <el-button @click="handleReset">{{ $t('common.reset') }}</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 预警列表 -->
    <el-card>
      <el-table :data="alertList" v-loading="loading" stripe>
        <el-table-column prop="createdAt" :label="$t('cdr.alertTime')" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="patientName" :label="$t('cdr.patientName')" width="100" />
        <el-table-column prop="type" :label="$t('cdr.alertType')" width="120">
          <template #default="{ row }">
            {{ getAlertTypeName(row.type) }}
          </template>
        </el-table-column>
        <el-table-column :label="$t('cdr.alertContent')" min-width="250">
          <template #default="{ row }">
            <div class="alert-content">
              <div class="alert-item">
                <span class="item-name">{{ row.itemName }}</span>
                <span class="item-value" :class="getValueClass(row)">
                  {{ row.resultValue }} {{ row.resultUnit }}
                </span>
                <span class="reference">({{ $t('cdr.reference') }}: {{ row.referenceRange }})</span>
              </div>
              <div class="alert-message">{{ row.message }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="level" :label="$t('cdr.alertLevel')" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)" size="small">
              {{ getLevelName(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="$t('cdr.alertStatus')" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.operation')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'pending'"
              type="primary"
              size="small"
              @click="handleProcess(row)"
            >
              {{ $t('cdr.process') }}
            </el-button>
            <el-button type="primary" link @click="viewDetail(row)">
              {{ $t('common.view') }}
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              type="warning"
              link
              @click="handleIgnore(row)"
            >
              {{ $t('cdr.ignore') }}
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

    <!-- 处理弹窗 -->
    <el-dialog v-model="processDialog.visible" :title="$t('cdr.processAlert')" width="500px">
      <el-form :model="processForm" label-width="100px">
        <el-form-item :label="$t('cdr.processMethod')">
          <el-radio-group v-model="processForm.method">
            <el-radio label="notify">{{ $t('cdr.notifyPatient') }}</el-radio>
            <el-radio label="appointment">{{ $t('cdr.createAppointment') }}</el-radio>
            <el-radio label="note">{{ $t('cdr.addNote') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="$t('cdr.processNote')">
          <el-input
            v-model="processForm.note"
            type="textarea"
            :rows="4"
            :placeholder="$t('cdr.processNotePlaceholder')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialog.visible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitProcess">{{ $t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import StatCard from '@/components/common/StatCard.vue'

const { t } = useI18n()

const loading = ref(false)

const stats = reactive({
  total: 156,
  pending: 23,
  processed: 128,
  critical: 5
})

const searchForm = reactive({
  level: '',
  status: '',
  type: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

// 模拟数据
const alertList = ref([
  {
    id: 1,
    createdAt: '2026-02-25T06:30:00',
    patientName: '张三',
    empi: 'EMPI001',
    type: 'lab_critical',
    itemName: '血钾',
    resultValue: '7.2',
    resultUnit: 'mmol/L',
    referenceRange: '3.5-5.5',
    level: 'critical',
    status: 'pending',
    message: '血钾危急值，请立即处理'
  },
  {
    id: 2,
    createdAt: '2026-02-25T05:45:00',
    patientName: '李四',
    empi: 'EMPI002',
    type: 'lab_abnormal',
    itemName: '空腹血糖',
    resultValue: '8.5',
    resultUnit: 'mmol/L',
    referenceRange: '3.9-6.1',
    level: 'warning',
    status: 'processing',
    message: '空腹血糖偏高，建议复诊调整用药'
  }
])

const processDialog = reactive({
  visible: false,
  alertId: 0
})

const processForm = reactive({
  method: 'notify',
  note: ''
})

onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    // TODO: 调用API获取数据
    pagination.total = alertList.value.length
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
    level: '',
    status: '',
    type: ''
  })
  handleSearch()
}

function handleProcess(row: any) {
  processDialog.alertId = row.id
  processDialog.visible = true
  processForm.method = 'notify'
  processForm.note = ''
}

async function submitProcess() {
  try {
    // TODO: 调用API处理预警
    ElMessage.success(t('cdr.processSuccess'))
    processDialog.visible = false
    await loadData()
  } catch (error) {
    ElMessage.error(t('messages.operationFailed'))
  }
}

async function handleIgnore(row: any) {
  try {
    await ElMessageBox.confirm(t('cdr.ignoreConfirm'), t('common.warning'), {
      type: 'warning'
    })
    // TODO: 调用API忽略预警
    ElMessage.success(t('cdr.ignoreSuccess'))
    await loadData()
  } catch {
    // 用户取消
  }
}

function viewDetail(row: any) {
  // 跳转到检验报告详情
  // router.push(`/cdr/lab-report/${row.reportId}`)
}

function getAlertTypeName(type: string): string {
  const typeMap: Record<string, string> = {
    lab_critical: t('cdr.typeLabCritical'),
    lab_abnormal: t('cdr.typeLabAbnormal'),
    trend_abnormal: t('cdr.typeTrendAbnormal')
  }
  return typeMap[type] || type
}

function getLevelType(level: string): string {
  const typeMap: Record<string, string> = {
    critical: 'danger',
    warning: 'warning',
    info: 'info'
  }
  return typeMap[level] || 'info'
}

function getLevelName(level: string): string {
  const nameMap: Record<string, string> = {
    critical: t('cdr.levelCritical'),
    warning: t('cdr.levelWarning'),
    info: t('cdr.levelInfo')
  }
  return nameMap[level] || level
}

function getStatusType(status: string): string {
  const typeMap: Record<string, string> = {
    pending: 'warning',
    processing: 'primary',
    processed: 'success',
    ignored: 'info'
  }
  return typeMap[status] || 'info'
}

function getStatusName(status: string): string {
  const nameMap: Record<string, string> = {
    pending: t('cdr.statusPending'),
    processing: t('cdr.statusProcessing'),
    processed: t('cdr.statusProcessed'),
    ignored: t('cdr.statusIgnored')
  }
  return nameMap[status] || status
}

function getValueClass(row: any): string {
  if (row.level === 'critical') return 'value-critical'
  if (row.level === 'warning') return 'value-warning'
  return ''
}

function formatTime(time: string): string {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}
</script>

<style scoped>
.cdr-alerts {
  padding: 0;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-cards .el-col {
  margin-bottom: 10px;
}

.filter-card {
  margin-bottom: 20px;
}

.alert-content {
  line-height: 1.6;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.item-name {
  font-weight: 500;
}

.item-value {
  font-weight: 600;
}

.value-critical {
  color: #F56C6C;
}

.value-warning {
  color: #E6A23C;
}

.reference {
  color: #909399;
  font-size: 12px;
}

.alert-message {
  color: #606266;
  font-size: 13px;
  margin-top: 4px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
