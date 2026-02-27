<template>
  <div class="ai-model-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="模型类型">
          <el-select v-model="searchForm.modelType" placeholder="请选择" clearable>
            <el-option label="风险评估" value="risk_assessment" />
            <el-option label="智能问答" value="consultation" />
            <el-option label="文本分析" value="analysis" />
            <el-option label="辅助诊断" value="diagnosis" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="启用" value="enabled" />
            <el-option label="禁用" value="disabled" />
            <el-option label="测试中" value="testing" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input
            v-model="searchForm.keyword"
            placeholder="模型名称/标识"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="toolbar-card">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新建模型
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="modelName" label="模型名称" min-width="180" />
        <el-table-column prop="modelCode" label="模型标识" min-width="180" />
        <el-table-column prop="modelType" label="模型类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getModelTypeTagType(row.modelType)">
              {{ getModelTypeText(row.modelType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="provider" label="提供商" width="100" />
        <el-table-column prop="modelVersion" label="模型版本" min-width="180" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              active-value="enabled"
              inactive-value="disabled"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="totalCalls" label="调用次数" width="100" align="center" />
        <el-table-column prop="totalCost" label="总成本($)" width="110" align="center" />
        <el-table-column prop="updatedTime" label="更新时间" width="160" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleConfig(row)">
              <el-icon><Setting /></el-icon>
              配置
            </el-button>
            <el-button link type="primary" @click="handleTest(row)">
              <el-icon><VideoPlay /></el-icon>
              测试
            </el-button>
            <el-button link type="primary" @click="handleStats(row)">
              <el-icon><DataAnalysis /></el-icon>
              统计
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>

    <!-- 配置对话框 -->
    <el-dialog
      v-model="configDialogVisible"
      title="AI模型配置"
      width="85%"
      :close-on-click-modal="false"
    >
      <ai-model-config
        v-if="configDialogVisible"
        :model-id="currentModelId"
        @success="handleConfigSuccess"
        @cancel="configDialogVisible = false"
      />
    </el-dialog>

    <!-- 测试对话框 -->
    <el-dialog
      v-model="testDialogVisible"
      title="模型测试"
      width="70%"
    >
      <ai-model-test
        v-if="testDialogVisible"
        :model-id="currentModelId"
      />
    </el-dialog>

    <!-- 统计对话框 -->
    <el-dialog
      v-model="statsDialogVisible"
      title="调用统计"
      width="70%"
    >
      <ai-model-stats
        v-if="statsDialogVisible"
        :model-id="currentModelId"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Setting, VideoPlay, DataAnalysis, Delete } from '@element-plus/icons-vue'
import AiModelConfig from './components/AiModelConfig.vue'
import AiModelTest from './components/AiModelTest.vue'
import AiModelStats from './components/AiModelStats.vue'

const searchForm = reactive({
  modelType: '',
  status: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const tableData = ref([])
const loading = ref(false)
const configDialogVisible = ref(false)
const testDialogVisible = ref(false)
const statsDialogVisible = ref(false)
const currentModelId = ref<number | null>(null)

const loadData = async () => {
  loading.value = true
  try {
    // TODO: 调用API
    const mockData = [
      {
        id: 1,
        modelName: '健康风险评估模型',
        modelCode: 'health_risk_assessment',
        modelType: 'risk_assessment',
        provider: 'Anthropic',
        modelVersion: 'claude-3-opus-20240229',
        status: 'enabled',
        totalCalls: 1250,
        totalCost: 15.6,
        updatedTime: '2026-02-27 16:30:00'
      },
      {
        id: 2,
        modelName: '健康咨询助手',
        modelCode: 'health_consultation',
        modelType: 'consultation',
        provider: 'Anthropic',
        modelVersion: 'claude-3-opus-20240229',
        status: 'enabled',
        totalCalls: 3580,
        totalCost: 42.3,
        updatedTime: '2026-02-27 18:45:00'
      },
      {
        id: 3,
        modelName: '问卷答案分析',
        modelCode: 'questionnaire_analysis',
        modelType: 'analysis',
        provider: 'Anthropic',
        modelVersion: 'claude-3-sonnet-20240229',
        status: 'testing',
        totalCalls: 156,
        totalCost: 1.2,
        updatedTime: '2026-02-27 14:20:00'
      }
    ]
    tableData.value = mockData
    pagination.total = 3
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.modelType = ''
  searchForm.status = ''
  searchForm.keyword = ''
  handleSearch()
}

const handleCreate = () => {
  currentModelId.value = null
  configDialogVisible.value = true
}

const handleConfig = (row: any) => {
  currentModelId.value = row.id
  configDialogVisible.value = true
}

const handleTest = (row: any) => {
  currentModelId.value = row.id
  testDialogVisible.value = true
}

const handleStats = (row: any) => {
  currentModelId.value = row.id
  statsDialogVisible.value = true
}

const handleStatusChange = async (row: any) => {
  try {
    // TODO: 调用API
    ElMessage.success('状态更新成功')
  } catch (error) {
    row.status = row.status === 'enabled' ? 'disabled' : 'enabled'
    ElMessage.error('状态更新失败')
  }
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除模型"${row.modelName}"吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // TODO: 调用API
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  loadData()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  loadData()
}

const handleConfigSuccess = () => {
  configDialogVisible.value = false
  loadData()
}

const getModelTypeTagType = (type: string) => {
  const map: Record<string, any> = {
    risk_assessment: 'danger',
    consultation: 'success',
    analysis: 'warning',
    diagnosis: 'info'
  }
  return map[type] || ''
}

const getModelTypeText = (type: string) => {
  const map: Record<string, string> = {
    risk_assessment: '风险评估',
    consultation: '智能问答',
    analysis: '文本分析',
    diagnosis: '辅助诊断'
  }
  return map[type] || type
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.ai-model-container {
  padding: 20px;

  .search-card,
  .toolbar-card,
  .table-card {
    margin-bottom: 16px;
  }
}
</style>
