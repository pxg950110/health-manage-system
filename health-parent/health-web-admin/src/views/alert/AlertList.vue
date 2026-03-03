<template>
  <main-layout>
    <h-card class="alert-list-card">
      <template #header>
        <span>预警列表</span>
      </template>
      <template #extra>
        <el-button type="primary" :icon="Refresh" @click="fetchAlerts">刷新</el-button>
      </template>

      <!-- 筛选条件 -->
      <h-form
        ref="filterFormRef"
        v-model="filterForm"
        :form-items="filterItems"
        label-width="80px"
      >
        <template #buttons>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </template>
      </h-form>

      <!-- 统计卡片 -->
      <div class="alert-stats">
        <div class="stat-item" v-for="stat in stats" :key="stat.level">
          <div class="stat-icon" :class="`stat-icon--${stat.level}`">
            <el-icon><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stat.count }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>

      <!-- 预警列表 -->
      <h-table
        :data="alertList"
        :columns="columns"
        :loading="loading"
        :total="total"
        @selection-change="handleSelectionChange"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      >
        <template #level="{ row }">
          <el-tag :type="getLevelType(row.level)">{{ getLevelText(row.level) }}</el-tag>
        </template>
        <template #status="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
        <template #action="{ row }">
          <el-button link type="primary" @click="viewDetail(row)">查看</el-button>
          <el-button link type="success" @click="handleAlert(row)" v-if="row.status === 'pending'">
            处理
          </el-button>
        </template>
      </h-table>
    </h-card>

    <!-- 预警详情对话框 -->
    <alert-detail v-model="showDetail" :alert-id="currentAlertId" @refresh="fetchAlerts" />

    <!-- 预警处理对话框 -->
    <alert-handle v-model="showHandle" :alert-id="currentAlertId" @success="fetchAlerts" />
  </main-layout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import MainLayout from '@/components/layout/MainLayout.vue'
import HCard from '@/components/common/HCard.vue'
import HForm from '@/components/common/HForm.vue'
import HTable from '@/components/common/HTable.vue'
import AlertDetail from './components/AlertDetail.vue'
import AlertHandle from './components/AlertHandle.vue'
import { getAlertList, getAlertStats } from '@/api/alert'
import { Refresh, Warning, InfoFilled, CircleClose } from '@element-plus/icons-vue'

const router = useRouter()

// 筛选表单
const filterFormRef = ref()
const filterForm = reactive({
  patientId: '',
  patientName: '',
  level: '',
  status: '',
  startDate: '',
  endDate: ''
})

const filterItems = [
  { prop: 'patientName', label: '患者姓名', type: 'input', span: 6 },
  {
    prop: 'level',
    label: '预警级别',
    type: 'select',
    span: 6,
    options: [
      { label: '全部', value: '' },
      { label: '严重', value: 'critical' },
      { label: '高', value: 'high' },
      { label: '中', value: 'medium' },
      { label: '低', value: 'low' }
    ]
  },
  {
    prop: 'status',
    label: '处理状态',
    type: 'select',
    span: 6,
    options: [
      { label: '全部', value: '' },
      { label: '待处理', value: 'pending' },
      { label: '处理中', value: 'processing' },
      { label: '已完成', value: 'completed' },
      { label: '已忽略', value: 'ignored' }
    ]
  },
  { prop: 'buttons', type: 'slot', span: 6 }
]

// 统计数据
const stats = ref([
  { level: 'critical', label: '严重预警', count: 0, icon: CircleClose },
  { level: 'high', label: '高级预警', count: 0, icon: Warning },
  { level: 'medium', label: '中级预警', count: 0, icon: InfoFilled },
  { level: 'low', label: '低级预警', count: 0, icon: InfoFilled }
])

// 列表数据
const loading = ref(false)
const alertList = ref([])
const total = ref(0)
const pageSize = ref(10)
const currentPage = ref(1)

const columns = [
  { prop: 'alertId', label: '预警ID', width: 120 },
  { prop: 'patientName', label: '患者姓名', width: 100 },
  { prop: 'alertType', label: '预警类型', width: 120 },
  { prop: 'level', label: '预警级别', width: 100, slot: true },
  { prop: 'alertValue', label: '预警值', width: 100 },
  { prop: 'status', label: '状态', width: 100, slot: true },
  { prop: 'createdAt', label: '创建时间', width: 180 },
  { prop: 'action', label: '操作', slot: true }
]

// 详情/处理对话框
const showDetail = ref(false)
const showHandle = ref(false)
const currentAlertId = ref('')

// 获取预警列表
async function fetchAlerts() {
  loading.value = true
  try {
    const params = {
      ...filterForm,
      page: currentPage.value,
      size: pageSize.value
    }
    const res = await getAlertList(params)
    alertList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取预警列表失败', error)
  } finally {
    loading.value = false
  }
}

// 获取统计数据
async function fetchStats() {
  try {
    const res = await getAlertStats()
    const data = res.data || {}
    stats.value.forEach((stat) => {
      stat.count = data[stat.level] || 0
    })
  } catch (error) {
    console.error('获取统计数据失败', error)
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchAlerts()
}

function handleReset() {
  filterFormRef.value?.resetFields()
  handleSearch()
}

function handleSizeChange(size: number) {
  pageSize.value = size
  fetchAlerts()
}

function handleCurrentChange(page: number) {
  currentPage.value = page
  fetchAlerts()
}

function viewDetail(row: any) {
  currentAlertId.value = row.alertId
  showDetail.value = true
}

function handleAlert(row: any) {
  currentAlertId.value = row.alertId
  showHandle.value = true
}

function handleSelectionChange(selection: any[]) {
  console.log('选中项:', selection)
}

function getLevelType(level: string) {
  const typeMap: Record<string, string> = {
    critical: 'danger',
    high: 'warning',
    medium: '',
    low: 'info'
  }
  return typeMap[level] || ''
}

function getLevelText(level: string) {
  const textMap: Record<string, string> = {
    critical: '严重',
    high: '高',
    medium: '中',
    low: '低'
  }
  return textMap[level] || level
}

function getStatusType(status: string) {
  const typeMap: Record<string, string> = {
    pending: 'warning',
    processing: 'primary',
    completed: 'success',
    ignored: 'info'
  }
  return typeMap[status] || ''
}

function getStatusText(status: string) {
  const textMap: Record<string, string> = {
    pending: '待处理',
    processing: '处理中',
    completed: '已完成',
    ignored: '已忽略'
  }
  return textMap[status] || status
}

onMounted(() => {
  fetchAlerts()
  fetchStats()
})
</script>

<style lang="scss" scoped>
.alert-list-card {
  .alert-stats {
    display: flex;
    gap: 20px;
    margin-bottom: 20px;

    .stat-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 16px 20px;
      background-color: $bg-page;
      border-radius: $border-radius-base;
      flex: 1;

      .stat-icon {
        width: 48px;
        height: 48px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: $border-radius-circle;
        font-size: 24px;
        color: #fff;

        &--critical {
          background-color: $danger-color;
        }

        &--high {
          background-color: $warning-color;
        }

        &--medium {
          background-color: $primary-color;
        }

        &--low {
          background-color: $info-color;
        }
      }

      .stat-content {
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: $text-primary;
        }

        .stat-label {
          font-size: 14px;
          color: $text-secondary;
        }
      }
    }
  }
}
</style>
