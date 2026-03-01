<template>
  <div class="alert-list">
    <div class="alert-list__filter">
      <el-radio-group v-model="filterStatus" size="small" @change="handleFilterChange">
        <el-radio-button label="all">全部 ({{ summary.total_alerts }})</el-radio-button>
        <el-radio-button label="unread">未读 ({{ summary.unread_alerts }})</el-radio-button>
        <el-radio-button label="critical">紧急 ({{ summary.critical_alerts }})</el-radio-button>
      </el-radio-group>
      <el-button v-if="unreadCount > 0" size="small" @click="handleMarkAllRead">
        全部已读
      </el-button>
    </div>

    <div v-loading="loading" class="alert-list__content">
      <el-empty v-if="!loading && alerts.length === 0" description="暂无预警" />

      <div v-else class="alert-list__items">
        <alert-card
          v-for="alert in alerts"
          :key="alert.id"
          :alert="alert"
          @refresh="loadAlerts"
          @resolve="handleResolve"
        />
      </div>

      <div v-if="hasMore" class="alert-list__more">
        <el-button text @click="loadMore">加载更多</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { AlertCard } from '.'
import { healthAlertApi, type HealthAlert, type AlertSummary } from '@/api/healthAlert'

const props = defineProps<{
  patientId?: number
  limit?: number
}>()

const loading = ref(false)
const alerts = ref<HealthAlert[]>([])
const summary = ref<AlertSummary>({
  total_alerts: 0,
  unread_alerts: 0,
  critical_alerts: 0,
  warning_alerts: 0,
  info_alerts: 0
})

const filterStatus = ref<'all' | 'unread' | 'critical'>('all')
const offset = ref(0)
const hasMore = ref(false)

const unreadCount = computed(() => summary.value.unread_alerts)

async function loadAlerts() {
  loading.value = true
  try {
    const params: any = { limit: props.limit || 20 }

    if (props.patientId) {
      params.user_id = props.patientId
    }

    if (filterStatus.value === 'unread') {
      params.is_read = false
    } else if (filterStatus.value === 'critical') {
      params.severity = 'CRITICAL'
    }

    const [alertsData, summaryData] = await Promise.all([
      healthAlertApi.getAlerts(params),
      healthAlertApi.getAlertSummary()
    ])

    if (offset.value === 0) {
      alerts.value = alertsData
    } else {
      alerts.value.push(...alertsData)
    }

    summary.value = summaryData
    hasMore.value = alertsData.length >= (props.limit || 20)
  } catch (error) {
    ElMessage.error('加载预警失败')
  } finally {
    loading.value = false
  }
}

function loadMore() {
  offset.value += props.limit || 20
  loadAlerts()
}

function handleFilterChange() {
  offset.value = 0
  loadAlerts()
}

async function handleMarkAllRead() {
  try {
    await ElMessageBox.confirm('确定将所有未读预警标记为已读吗？', '确认操作')
    await healthAlertApi.markAllRead()
    ElMessage.success('操作成功')
    loadAlerts()
  } catch (error) {
    // 用户取消
  }
}

async function handleResolve(alert: HealthAlert) {
  try {
    await ElMessageBox.confirm('确定已处理此预警吗？', '确认操作')
    await healthAlertApi.resolveAlert(alert.id)
    ElMessage.success('预警已处理')
    loadAlerts()
  } catch (error) {
    // 用户取消或操作失败
  }
}

onMounted(() => {
  loadAlerts()
})

defineExpose({ loadAlerts })
</script>

<style scoped>
.alert-list {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.alert-list__filter {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.alert-list__content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.alert-list__items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.alert-list__more {
  padding: 16px;
  text-align: center;
}
</style>
