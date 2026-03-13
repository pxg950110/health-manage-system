<template>
  <PageContainer>
    <PageHeader title="健康预警" subtitle="异常数据预警管理" />
    
    <el-row :gutter="20" class="mb-4">
      <el-col :span="6">
        <StatCard title="总预警数" :value="summary.total_alerts" icon="Bell" color="#409EFF" />
      </el-col>
      <el-col :span="6">
        <StatCard title="未读预警" :value="summary.unread_alerts" icon="Message" color="#E6A23C" />
      </el-col>
      <el-col :span="6">
        <StatCard title="严重预警" :value="summary.critical_alerts" icon="Warning" color="#F56C6C" />
      </el-col>
      <el-col :span="6">
        <StatCard title="一般预警" :value="summary.warning_alerts" icon="InfoFilled" color="#909399" />
      </el-col>
    </el-row>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="预警列表" name="alerts">
        <el-card>
          <template #header>
            <div class="flex justify-between items-center">
              <span>预警记录</span>
              <div>
                <el-select v-model="filterSeverity" placeholder="严重程度" clearable class="mr-2" style="width: 120px">
                  <el-option label="严重" value="critical" />
                  <el-option label="警告" value="warning" />
                  <el-option label="信息" value="info" />
                </el-select>
                <el-button @click="markAllRead" :disabled="summary.unread_alerts === 0">
                  全部已读
                </el-button>
              </div>
            </div>
          </template>
          
          <el-table :data="alerts" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="metric_name" label="指标名称" width="150" />
            <el-table-column prop="detected_value" label="检测值" width="100" />
            <el-table-column label="正常范围" width="150">
              <template #default="{ row }">
                {{ row.normal_min || '-' }} ~ {{ row.normal_max || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="severity" label="严重程度" width="100">
              <template #default="{ row }">
                <el-tag :type="getSeverityType(row.severity)">
                  {{ getSeverityLabel(row.severity) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="message" label="消息" show-overflow-tooltip />
            <el-table-column prop="is_read" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.is_read ? 'info' : 'warning'" size="small">
                  {{ row.is_read ? '已读' : '未读' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="created_at" label="时间" width="180">
              <template #default="{ row }">
                {{ formatTime(row.created_at) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" @click="markRead(row)" v-if="!row.is_read">标记已读</el-button>
                <el-button size="small" type="success" @click="resolveAlert(row)" v-if="!row.is_resolved">
                  解决
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="预警规则" name="rules">
        <el-card>
          <template #header>
            <div class="flex justify-between items-center">
              <span>预警规则配置</span>
              <el-button type="primary" @click="showRuleDialog()">
                <el-icon><Plus /></el-icon>
                新增规则
              </el-button>
            </div>
          </template>
          
          <el-table :data="rules" v-loading="loadingRules">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="data_type" label="数据类型" width="120" />
            <el-table-column prop="metric_name" label="指标名称" width="150" />
            <el-table-column prop="rule_type" label="规则类型" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ getRuleTypeLabel(row.rule_type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="范围" width="150">
              <template #default="{ row }">
                {{ row.min_value || '-' }} ~ {{ row.max_value || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="severity" label="严重程度" width="100">
              <template #default="{ row }">
                <el-tag :type="getSeverityType(row.severity)" size="small">
                  {{ getSeverityLabel(row.severity) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="is_enabled" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.is_enabled ? 'success' : 'info'" size="small">
                  {{ row.is_enabled ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" @click="showRuleDialog(row)" :disabled="row.user_id === null">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteRule(row)" :disabled="row.user_id === null">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="通知设置" name="preferences">
        <el-card>
          <el-form :model="preferences" label-width="120px" v-loading="loadingPrefs">
            <el-form-item label="邮件通知">
              <el-switch v-model="preferences.email_enabled" />
            </el-form-item>
            <el-form-item label="短信通知">
              <el-switch v-model="preferences.sms_enabled" />
            </el-form-item>
            <el-form-item label="推送通知">
              <el-switch v-model="preferences.push_enabled" />
            </el-form-item>
            <el-form-item label="通知频率">
              <el-select v-model="preferences.frequency" style="width: 150px">
                <el-option label="实时" value="realtime" />
                <el-option label="每日" value="daily" />
                <el-option label="每周" value="weekly" />
              </el-select>
            </el-form-item>
            <el-form-item label="免打扰时段">
              <el-time-select v-model="preferences.quiet_hours_start" placeholder="开始时间" :max-time="preferences.quiet_hours_end" style="width: 120px" />
              <span class="mx-2">至</span>
              <el-time-select v-model="preferences.quiet_hours_end" placeholder="结束时间" :min-time="preferences.quiet_hours_start" style="width: 120px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="savePreferences">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="ruleDialogVisible" :title="editingRule ? '编辑规则' : '新增规则'" width="500px">
      <el-form :model="ruleForm" label-width="100px">
        <el-form-item label="数据类型" required>
          <el-select v-model="ruleForm.data_type" style="width: 100%">
            <el-option label="生命体征" value="vital_signs" />
            <el-option label="检验结果" value="lab_results" />
            <el-option label="症状" value="symptoms" />
          </el-select>
        </el-form-item>
        <el-form-item label="指标名称" required>
          <el-input v-model="ruleForm.metric_name" placeholder="如: heartRate, bloodPressure.systolic" />
        </el-form-item>
        <el-form-item label="规则类型" required>
          <el-select v-model="ruleForm.rule_type" style="width: 100%">
            <el-option label="范围检查" value="range" />
            <el-option label="变化率检查" value="change_rate" />
            <el-option label="模式检查" value="pattern" />
          </el-select>
        </el-form-item>
        <el-form-item label="最小值">
          <el-input v-model="ruleForm.min_value" placeholder="正常范围最小值" />
        </el-form-item>
        <el-form-item label="最大值">
          <el-input v-model="ruleForm.max_value" placeholder="正常范围最大值" />
        </el-form-item>
        <el-form-item label="严重程度" required>
          <el-select v-model="ruleForm.severity" style="width: 100%">
            <el-option label="严重" value="critical" />
            <el-option label="警告" value="warning" />
            <el-option label="信息" value="info" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="ruleForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="ruleForm.is_enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ruleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRule">保存</el-button>
      </template>
    </el-dialog>
  </PageContainer>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { PageContainer, PageHeader, StatCard } from '@/components'
import { healthAlertApi, type HealthAlert, type AlertRule, type AlertPreference, type AlertSummary } from '@/api/healthAlert'

const activeTab = ref('alerts')
const loading = ref(false)
const loadingRules = ref(false)
const loadingPrefs = ref(false)

const alerts = ref<HealthAlert[]>([])
const rules = ref<AlertRule[]>([])
const summary = ref<AlertSummary>({
  total_alerts: 0,
  unread_alerts: 0,
  critical_alerts: 0,
  warning_alerts: 0,
  info_alerts: 0
})
const filterSeverity = ref('')

const preferences = ref<AlertPreference>({
  id: 0,
  user_id: 0,
  email_enabled: true,
  sms_enabled: false,
  push_enabled: true,
  frequency: 'daily',
  quiet_hours_start: '22:00:00',
  quiet_hours_end: '08:00:00',
  created_at: '',
  updated_at: null
})

const ruleDialogVisible = ref(false)
const editingRule = ref<AlertRule | null>(null)
const ruleForm = ref({
  data_type: 'vital_signs',
  metric_name: '',
  rule_type: 'range',
  min_value: '',
  max_value: '',
  severity: 'warning',
  description: '',
  is_enabled: true
})

const loadAlerts = async () => {
  loading.value = true
  try {
    const params: any = { limit: 50 }
    if (filterSeverity.value) {
      params.severity = filterSeverity.value
    }
    alerts.value = await healthAlertApi.getAlerts(params)
  } finally {
    loading.value = false
  }
}

const loadSummary = async () => {
  summary.value = await healthAlertApi.getAlertSummary()
}

const loadRules = async () => {
  loadingRules.value = true
  try {
    rules.value = await healthAlertApi.getRules()
  } finally {
    loadingRules.value = false
  }
}

const loadPreferences = async () => {
  loadingPrefs.value = true
  try {
    const data = await healthAlertApi.getPreferences()
    preferences.value = data
  } finally {
    loadingPrefs.value = false
  }
}

const markRead = async (alert: HealthAlert) => {
  await healthAlertApi.markAsRead(alert.id)
  ElMessage.success('已标记为已读')
  loadAlerts()
  loadSummary()
}

const resolveAlert = async (alert: HealthAlert) => {
  await healthAlertApi.resolveAlert(alert.id)
  ElMessage.success('已标记为已解决')
  loadAlerts()
  loadSummary()
}

const markAllRead = async () => {
  await healthAlertApi.markAllRead()
  ElMessage.success('已全部标记为已读')
  loadAlerts()
  loadSummary()
}

const showRuleDialog = (rule?: AlertRule) => {
  editingRule.value = rule || null
  if (rule) {
    ruleForm.value = {
      data_type: rule.data_type,
      metric_name: rule.metric_name,
      rule_type: rule.rule_type,
      min_value: rule.min_value || '',
      max_value: rule.max_value || '',
      severity: rule.severity,
      description: rule.description || '',
      is_enabled: rule.is_enabled
    }
  } else {
    ruleForm.value = {
      data_type: 'vital_signs',
      metric_name: '',
      rule_type: 'range',
      min_value: '',
      max_value: '',
      severity: 'warning',
      description: '',
      is_enabled: true
    }
  }
  ruleDialogVisible.value = true
}

const saveRule = async () => {
  try {
    if (editingRule.value) {
      await healthAlertApi.updateRule(editingRule.value.id, ruleForm.value)
    } else {
      await healthAlertApi.createRule(ruleForm.value)
    }
    ElMessage.success('保存成功')
    ruleDialogVisible.value = false
    loadRules()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '保存失败')
  }
}

const deleteRule = async (rule: AlertRule) => {
  await ElMessageBox.confirm(`确定要删除规则 "${rule.metric_name}" 吗？`, '确认删除')
  try {
    await healthAlertApi.deleteRule(rule.id)
    ElMessage.success('删除成功')
    loadRules()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '删除失败')
  }
}

const savePreferences = async () => {
  try {
    await healthAlertApi.updatePreferences(preferences.value)
    ElMessage.success('保存成功')
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '保存失败')
  }
}

const getSeverityType = (severity: string) => {
  const map: Record<string, string> = {
    critical: 'danger',
    warning: 'warning',
    info: 'info'
  }
  return map[severity] || 'info'
}

const getSeverityLabel = (severity: string) => {
  const map: Record<string, string> = {
    critical: '严重',
    warning: '警告',
    info: '信息'
  }
  return map[severity] || severity
}

const getRuleTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    range: '范围',
    change_rate: '变化率',
    pattern: '模式'
  }
  return map[type] || type
}

const formatTime = (time: string) => {
  return new Date(time).toLocaleString('zh-CN')
}

watch(filterSeverity, () => {
  loadAlerts()
})

onMounted(() => {
  loadAlerts()
  loadSummary()
  loadRules()
  loadPreferences()
})
</script>

<style scoped>
.flex {
  display: flex;
}
.justify-between {
  justify-content: space-between;
}
.items-center {
  align-items: center;
}
.mb-4 {
  margin-bottom: 1rem;
}
.mr-2 {
  margin-right: 0.5rem;
}
.mx-2 {
  margin-left: 0.5rem;
  margin-right: 0.5rem;
}
</style>
