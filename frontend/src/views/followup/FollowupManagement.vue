<template>
  <div class="followup-page">
    <el-page-header @back="$router.go(-1)" title="随访管理">
      <template #content>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item to="/">首页</el-breadcrumb-item>
          <el-breadcrumb-item>健康管理</el-breadcrumb-item>
          <el-breadcrumb-item>随访管理</el-breadcrumb-item>
        </el-breadcrumb>
      </template>
    </el-page-header>

    <div class="content">
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-icon">
              <el-icon :size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboard.todayTasks || 0 }}</div>
              <div class="stat-label">今日任务</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-icon">
              <el-icon :size="32"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboard.weekTasks || 0 }}</div>
              <div class="stat-label">本周任务</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-icon">
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboard.activePlans || 0 }}</div>
              <div class="stat-label">活跃计划</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-icon">
              <el-icon :size="32"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboard.monthCompleted || 0 }}</div>
              <div class="stat-label">本月完成</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 标签页 -->
      <el-tabs v-model="activeTab" class="followup-tabs">
        <!-- 随访计划 -->
        <el-tab-pane label="随访计划" name="plans">
          <div class="toolbar">
            <el-button type="primary" @click="showCreatePlanDialog">
              <el-icon><Plus /></el-icon>
              创建随访计划
            </el-button>
          </div>

          <el-table :data="plans" v-loading="loading" stripe>
            <el-table-column prop="plan_name" label="计划名称" width="200" />
            <el-table-column prop="description" label="描述" width="250" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getPlanStatusType(row.status)">
                  {{ getPlanStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="start_date" label="开始日期" width="120" />
            <el-table-column prop="end_date" label="结束日期" width="120" />
            <el-table-column prop="completion_rate" label="完成率" width="100">
              <template #default="{ row }">
                {{ row.completion_rate ? (row.completion_rate * 100).toFixed(1) + '%' : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="next_execution_date" label="下次执行" width="120" />
            <el-table-column label="操作" width="250" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="viewPlanDetail(row)">详情</el-button>
                <el-button size="small" @click="pausePlan(row)" v-if="row.status === 'active'">暂停</el-button>
                <el-button size="small" @click="resumePlan(row)" v-if="row.status === 'paused'">恢复</el-button>
                <el-button size="small" type="danger" @click="deletePlan(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 随访任务 -->
        <el-tab-pane label="随访任务" name="tasks">
          <div class="toolbar">
            <el-select v-model="taskFilter.status" placeholder="任务状态" clearable @change="loadTasks" style="width: 120px">
              <el-option label="全部" value="" />
              <el-option label="待处理" value="pending" />
              <el-option label="已发送" value="sent" />
              <el-option label="已完成" value="completed" />
              <el-option label="失败" value="failed" />
            </el-select>
            <el-button @click="loadTasks">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>

          <el-table :data="tasks" v-loading="loading" stripe>
            <el-table-column prop="title" label="任务标题" width="200" />
            <el-table-column prop="task_type" label="类型" width="120">
              <template #default="{ row }">
                {{ getTaskTypeName(row.task_type) }}
              </template>
            </el-table-column>
            <el-table-column prop="scheduled_date" label="计划日期" width="120" />
            <el-table-column prop="scheduled_time" label="计划时间" width="100" />
            <el-table-column prop="channel" label="渠道" width="100">
              <template #default="{ row }">
                {{ getChannelName(row.channel) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getTaskStatusType(row.status)">
                  {{ getTaskStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="completeTask(row)" v-if="row.status === 'pending' || row.status === 'sent'">
                  完成
                </el-button>
                <el-button size="small" @click="resendTask(row)">
                  重发
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, Calendar, Clock, User, CircleCheck } from '@element-plus/icons-vue'
import * as followupApi from '@/api/followup'

const loading = ref(false)
const activeTab = ref('plans')
const plans = ref<any[]>([])
const tasks = ref<any[]>([])
const dashboard = ref<any>({})
const taskFilter = ref({ status: '' })

onMounted(() => {
  loadDashboard()
  loadPlans()
})

async function loadDashboard() {
  loading.value = true
  try {
    const res = await followupApi.getDashboard()
    dashboard.value = res.data || {}
  } catch (error) {
    ElMessage.error('加载仪表板失败')
  } finally {
    loading.value = false
  }
}

async function loadPlans() {
  loading.value = true
  try {
    const res = await followupApi.getPlans()
    plans.value = res.data || []
  } catch (error) {
    ElMessage.error('加载计划失败')
  } finally {
    loading.value = false
  }
}

async function loadTasks() {
  loading.value = true
  try {
    const res = await followupApi.getTasks(taskFilter.value)
    tasks.value = res.data || []
  } catch (error) {
    ElMessage.error('加载任务失败')
  } finally {
    loading.value = false
  }
}

function showCreatePlanDialog() {
  // 显示创建计划对话框
  ElMessage.info('功能开发中...')
}

function viewPlanDetail(row: any) {
  // 查看计划详情
  ElMessage.info('详情功能开发中...')
}

async function pausePlan(row: any) {
  try {
    await followupApi.pausePlan(row.id)
    ElMessage.success('计划已暂停')
    loadPlans()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function resumePlan(row: any) {
  try {
    await followupApi.resumePlan(row.id)
    ElMessage.success('计划已恢复')
    loadPlans()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function deletePlan(row: any) {
  try {
    await followupApi.deletePlan(row.id)
    ElMessage.success('计划已删除')
    loadPlans()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function completeTask(row: any) {
  try {
    await followupApi.completeTask(row.id, { outcome: 'completed', followup_method: 'phone' })
    ElMessage.success('任务已完成')
    loadTasks()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function resendTask(row: any) {
  try {
    const res = await followupApi.resendTask(row.id)
    if (res.data) {
      ElMessage.success('任务已重新发送')
    } else {
      ElMessage.warning('重新发送失败')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

function getPlanStatusName(status: string) {
  const nameMap: Record<string, string> = {
    active: '进行中',
    paused: '已暂停',
    completed: '已完成',
    cancelled: '已取消'
  }
  return nameMap[status] || status
}

function getTaskTypeName(type: string) {
  const nameMap: Record<string, string> = {
    questionnaire: '问卷随访',
    appointment: '就诊提醒',
    medication_reminder: '用药提醒',
    health_check: '健康检查'
  }
  return nameMap[type] || type
}

function getChannelName(channel: string) {
  const nameMap: Record<string, string> = {
    email: '邮件',
    sms: '短信',
    in_app: '站内信'
  }
  return nameMap[channel] || channel
}

function getTaskStatusType(status: string) {
  const typeMap: Record<string, string> = {
    pending: 'info',
    sent: '',
    completed: 'success',
    failed: 'danger',
    cancelled: 'info'
  }
  return typeMap[status] || ''
}
</script>

<style scoped>
.followup-page {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  margin-right: 15px;
  color: #409eff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.toolbar {
  margin-bottom: 20px;
}

.followup-tabs {
  background: white;
  padding: 20px;
  border-radius: 4px;
}
</style>
