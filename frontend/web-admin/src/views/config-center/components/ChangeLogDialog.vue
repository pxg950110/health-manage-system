<template>
  <el-dialog
    v-model="visible"
    title="变更历史"
    width="900px"
    destroy-on-close="handleClose"
  >
    <div class="log-filters">
      <el-form :inline="true" size="small">
        <el-form-item label="模块">
          <el-select v-model="queryParams.module" placeholder="全部模块" clearable style="width: 120px">
            <el-option label="数据字典" value="DICTIONARY" />
            <el-option label="指南文件" value="GUIDELINE" />
            <el-option label="专病配置" value="CHRONIC_DISEASE" />
            <el-option label="CDR模型" value="CDR_MODEL" />
            <el-option label="表模型" value="TABLE_MODEL" />
            <el-option label="AI模型" value="AI_MODEL" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="queryParams.action" placeholder="全部操作" clearable style="width: 120px">
            <el-option label="创建" value="CREATE" />
            <el-option label="更新" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="发布" value="PUBLISH" />
            <el-option label="归档" value="ARCHIVE" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="queryParams.operator" placeholder="操作人" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryParams.startTime"
            type="datetime"
            placeholder="开始时间"
            style="width: 150px"
          />
          <span style="margin: 0 8px">至</span>
          <el-date-picker
            v-model="queryParams.endTime"
            type="datetime"
            placeholder="结束时间"
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="logs" v-loading="loading" max-height="400">
      <el-table-column prop="module" label="模块" width="100">
        <template #default="{ row }">
          <el-tag :type="getModuleTagType(row.module)" size="small">
            {{ getModuleTitle(row.module) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="entityType" label="实体类型" width="100" />

      <el-table-column prop="entityId" label="实体ID" width="120" />

      <el-table-column prop="action" label="操作" width="80">
        <template #default="{ row }">
          <el-tag :type="getActionTagType(row.action)" size="small">
            {{ getActionTitle(row.action) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="operator" label="操作人" width="100" />

      <el-table-column prop="operatedAt" label="操作时间" width="160">
        <template #default="{ row }">
          {{ formatDate(row.operatedAt) }}
        </template>
      </el-table-column>

      <el-table-column prop="changeSummary" label="变更摘要" min-width="200" show-overflow-tooltip />

      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleViewDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="queryParams.page"
        :page-size="queryParams.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="变更详情" width="600px">
      <el-descriptions :column="1" border v-if="currentLog">
        <el-descriptions-item label="模块">{{ currentLog.module }}</el-descriptions-item>
        <el-descriptions-item label="实体类型">{{ currentLog.entityType }}</el-descriptions-item>
        <el-descriptions-item label="实体ID">{{ currentLog.entityId }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ currentLog.action }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentLog.operator }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ formatDate(currentLog.operatedAt) }}</el-descriptions-item>
        <el-descriptions-item label="操作IP">{{ currentLog.operatorIp || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="currentLog?.changeSummary" class="detail-section">
        <h4>变更摘要</h4>
        <p>{{ currentLog.changeSummary }}</p>
      </div>

      <div v-if="currentLog?.oldValue || currentLog?.newValue" class="detail-section">
        <h4>变更内容</h4>
        <div class="change-compare">
          <div v-if="currentLog.oldValue" class="change-item">
            <span class="label">旧值:</span>
            <pre class="value-content">{{ formatJson(currentLog.oldValue) }}</pre>
          </div>
          <div v-if="currentLog.newValue" class="change-item">
            <span class="label">新值:</span>
            <pre class="value-content">{{ formatJson(currentLog.newValue) }}</pre>
          </div>
        </div>
      </div>
    </el-dialog>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api/client'
import type { AxiosResponse } from 'axios'

interface QueryParams {
  module: string
  action: string
  operator: string
  startTime: Date | null
  endTime: Date | null
  page: number
  size: number
}

interface ChangeLog {
  id: number
  module: string
  moduleTitle: string
  entityType: string
  entityId: string
  action: string
  actionTitle: string
  oldValue: string
  newValue: string
  changeSummary: string
  operator: string
  operatorIp: string
  operatedAt: string
  tenantId: number
}

const visible = defineModel<boolean>(false)
const loading = ref(false)
const logs = ref<ChangeLog[]>([])
const total = ref(0)
const detailVisible = ref(false)
const currentLog = ref<ChangeLog | null>(null)

const queryParams = reactive<QueryParams>({
  module: '',
  action: '',
  operator: '',
  startTime: null,
  endTime: null,
  page: 1,
  size: 20
})

async function loadData() {
  loading.value = true
  try {
    const params = {
      ...queryParams,
      startTime: queryParams.startTime?.toISOString(),
      endTime: queryParams.endTime?.toISOString()
    }
    const response: AxiosResponse<{ data: ChangeLog[]; total: number }> = await request.get('/api/config-center/audit/logs', { params })
    logs.value = response.data.data
    total.value = response.data.total
  } catch (error) {
    console.error('Failed to load audit logs:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.page = 1
  loadData()
}

function handleReset() {
  queryParams.module = ''
  queryParams.action = ''
  queryParams.operator = ''
  queryParams.startTime = null
  queryParams.endTime = null
  queryParams.page = 1
  loadData()
}

function handleSizeChange(size: number) {
  queryParams.size = size
  queryParams.page = 1
  loadData()
}

function handlePageChange(page: number) {
  queryParams.page = page
  loadData()
}

function handleViewDetail(row: ChangeLog) {
  currentLog.value = row
  detailVisible.value = true
}

function handleClose() {
  visible.value = false
}

function getModuleTagType(module: string) {
  const map: Record<string, string> = {
    DICTIONARY: 'primary',
    GUIDELINE: 'success',
    CHRONIC_DISEASE: 'warning',
    CDR_MODEL: 'info',
    TABLE_MODEL: '',
    AI_MODEL: 'danger'
  }
  return map[module] || 'info'
}

function getModuleTitle(module: string) {
  const map: Record<string, string> = {
    DICTIONARY: '数据字典',
    GUIDELINE: '指南文件',
    CHRONIC_DISEASE: '专病配置',
    CDR_MODEL: 'CDR模型',
    TABLE_MODEL: '表模型',
    AI_MODEL: 'AI模型'
  }
  return map[module] || module
}

function getActionTagType(action: string) {
  const map: Record<string, string> = {
    CREATE: 'success',
    UPDATE: 'warning',
    DELETE: 'danger',
    PUBLISH: 'primary',
    ARCHIVE: 'info'
  }
  return map[action] || 'info'
}

function getActionTitle(action: string) {
  const map: Record<string, string> = {
    CREATE: '创建',
    UPDATE: '更新',
    DELETE: '删除',
    PUBLISH: '发布',
    ARCHIVE: '归档',
    SUBMIT_REVIEW: '提交审核'
  }
  return map[action] || action
}

function formatDate(dateStr: string) {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

function formatJson(str: string) {
  if (!str) return ''
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.log-filters {
  margin-bottom: 16px;
}

.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.detail-section {
  margin-top: 16px;

  h4 {
    font-size: 14px;
    font-weight: 600;
    color: var(--color-text-primary);
    margin-bottom: 8px;
  }

  p {
    color: var(--color-text-secondary);
    margin: 0;
  }
}

.change-compare {
  display: flex;
  gap: 16px;
}

.change-item {
  flex: 1;

  .label {
    font-size: 12px;
    color: var(--color-text-tertiary);
    display: block;
    margin-bottom: 4px;
  }

  .value-content {
    background: var(--color-bg-secondary);
    padding: 8px 12px;
    border-radius: 4px;
    font-size: 12px;
    margin: 0;
    max-height: 200px;
    overflow: auto;
  }
}
</style>
