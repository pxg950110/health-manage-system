<template>
  <div class="chronic-disease-config-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="已归档" value="ARCHIVED" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input
            v-model="searchForm.keyword"
            placeholder="专病名称/代码"
            clearable
            style="width: 250px"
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
        新建专病配置
      </el-button>
      <el-button @click="handleRefresh">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="name" label="专病名称" min-width="150">
          <template #default="{ row }">
            <div class="disease-name">
              <el-icon :style="{ color: row.color }" class="disease-icon">
                <component :is="row.icon || 'Document'" />
              </el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="专病代码" min-width="120" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="CDR绑定" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.cdrBindings?.length" type="success">
              {{ row.cdrBindings.length }} 项
            </el-tag>
            <el-tag v-else type="info">未配置</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="指标定义" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.indicators?.length" type="primary">
              {{ row.indicators.length }} 项
            </el-tag>
            <el-tag v-else type="info">未配置</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" align="center" />
        <el-table-column prop="updatedAt" label="更新时间" width="160" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button
              link
              type="success"
              @click="handlePublish(row)"
              v-if="row.status === 'DRAFT'"
            >
              <el-icon><Upload /></el-icon>
              发布
            </el-button>
            <el-button link type="primary" @click="handleDuplicate(row)">
              <el-icon><CopyDocument /></el-icon>
              复制
            </el-button>
            <el-button
              link
              type="warning"
              @click="handleArchive(row)"
              v-if="row.status === 'PUBLISHED'"
            >
              <el-icon><FolderOpened /></el-icon>
              归档
            </el-button>
            <el-button
              link
              type="danger"
              @click="handleDelete(row)"
              v-if="row.status === 'DRAFT'"
            >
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

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="95%"
      top="2vh"
      :close-on-click-modal="false"
      class="config-dialog"
    >
      <ChronicDiseaseConfigForm
        v-if="dialogVisible"
        :config-id="currentConfigId"
        @success="handleFormSuccess"
        @cancel="dialogVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Edit, Delete, Upload,
  CopyDocument, FolderOpened
} from '@element-plus/icons-vue'
import ChronicDiseaseConfigForm from './components/ChronicDiseaseConfigForm.vue'
import type { ChronicDiseaseConfigV2 } from '@/api/chronic-disease/types'

// 搜索表单
const searchForm = reactive({
  status: '',
  keyword: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 表格数据
const tableData = ref<ChronicDiseaseConfigV2[]>([])
const loading = ref(false)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新建专病配置')
const currentConfigId = ref<string | null>(null)

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    // TODO: 调用真实API
    // const response = await chronicDiseaseConfigApi.list({
    //   ...searchForm,
    //   page: pagination.page,
    //   pageSize: pagination.size
    // })
    // tableData.value = response.data.list
    // pagination.total = response.data.total

    // Mock数据
    await new Promise(resolve => setTimeout(resolve, 300))
    tableData.value = [
      {
        id: '1',
        name: '慢性阻塞性肺疾病',
        code: 'COPD',
        description: '慢性阻塞性肺疾病（COPD）患者管理，包含肺功能监测、CAT评分、急性加重管理等',
        icon: 'Lungs',
        color: '#3B82F6',
        status: 'PUBLISHED',
        version: '1.0.0',
        cdrBindings: [
          { source: 'diagnosis', icdRanges: [{ prefix: 'J44', codes: ['J44.0', 'J44.1', 'J44.9'] }], isPrimary: true }
        ],
        indicators: [
          { id: '1', name: 'FEV1', code: 'FEV1', dataSource: 'lab' }
        ],
        patientIdentification: {
          primaryIcdRanges: ['J44'],
          minCriteriaCount: 1
        },
        components: [],
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      },
      {
        id: '2',
        name: '糖尿病',
        code: 'DIABETES',
        description: '2型糖尿病患者管理，包含血糖监测、并发症筛查、生活方式干预等',
        icon: 'Cpu',
        color: '#F59E0B',
        status: 'PUBLISHED',
        version: '1.0.0',
        cdrBindings: [
          { source: 'diagnosis', icdRanges: [{ prefix: 'E11', codes: ['E11.0', 'E11.1', 'E11.9'] }], isPrimary: true }
        ],
        indicators: [
          { id: '1', name: '空腹血糖', code: 'FPG', dataSource: 'lab' },
          { id: '2', name: '糖化血红蛋白', code: 'HBA1C', dataSource: 'lab' }
        ],
        patientIdentification: {
          primaryIcdRanges: ['E11'],
          minCriteriaCount: 1
        },
        components: [],
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      },
      {
        id: '3',
        name: '高血压',
        code: 'HYPERTENSION',
        description: '原发性高血压患者管理，包含血压监测、心血管风险评估、药物管理等',
        icon: 'Heart',
        color: '#EF4444',
        status: 'DRAFT',
        version: '1.0.0',
        cdrBindings: [],
        indicators: [],
        patientIdentification: {
          primaryIcdRanges: ['I10'],
          minCriteriaCount: 1
        },
        components: [],
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      }
    ]
    pagination.total = 3
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.status = ''
  searchForm.keyword = ''
  handleSearch()
}

// 刷新
const handleRefresh = () => {
  loadData()
}

// 新建
const handleCreate = () => {
  currentConfigId.value = null
  dialogTitle.value = '新建专病配置'
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: ChronicDiseaseConfigV2) => {
  currentConfigId.value = row.id
  dialogTitle.value = '编辑专病配置'
  dialogVisible.value = true
}

// 发布
const handlePublish = (row: ChronicDiseaseConfigV2) => {
  ElMessageBox.confirm(
    `确定要发布专病"${row.name}"吗？发布后将对所有用户可见。`,
    '确认发布',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // await chronicDiseaseConfigApi.publish(row.id)
      ElMessage.success('发布成功')
      loadData()
    } catch (error) {
      ElMessage.error('发布失败')
    }
  })
}

// 复制
const handleDuplicate = (row: ChronicDiseaseConfigV2) => {
  ElMessageBox.prompt('请输入新配置名称', '复制配置', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputValue: `${row.name} (副本)`,
    inputPattern: /\S+/,
    inputErrorMessage: '请输入配置名称'
  }).then(async ({ value }) => {
    try {
      // await chronicDiseaseConfigApi.duplicate(row.id, value)
      ElMessage.success('复制成功')
      loadData()
    } catch (error) {
      ElMessage.error('复制失败')
    }
  })
}

// 归档
const handleArchive = (row: ChronicDiseaseConfigV2) => {
  ElMessageBox.confirm(
    `确定要归档专病"${row.name}"吗？归档后将不再对患者可见。`,
    '确认归档',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // await chronicDiseaseConfigApi.archive(row.id)
      ElMessage.success('归档成功')
      loadData()
    } catch (error) {
      ElMessage.error('归档失败')
    }
  })
}

// 删除
const handleDelete = (row: ChronicDiseaseConfigV2) => {
  ElMessageBox.confirm(
    `确定要删除专病"${row.name}"吗？此操作不可恢复。`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // await chronicDiseaseConfigApi.delete(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadData()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  loadData()
}

// 表单提交成功
const handleFormSuccess = () => {
  dialogVisible.value = false
  loadData()
}

// 获取状态标签类型
const getStatusTagType = (status: string) => {
  const map: Record<string, any> = {
    DRAFT: 'info',
    PUBLISHED: 'success',
    ARCHIVED: 'warning'
  }
  return map[status] || ''
}

// 获取状态文本
const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    ARCHIVED: '已归档'
  }
  return map[status] || status
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.chronic-disease-config-container {
  padding: 20px;

  .search-card,
  .toolbar-card,
  .table-card {
    margin-bottom: 16px;
  }

  .toolbar-card {
    display: flex;
    align-items: center;
  }

  .disease-name {
    display: flex;
    align-items: center;
    gap: 8px;

    .disease-icon {
      font-size: 18px;
    }
  }
}

.config-dialog {
  :deep(.el-dialog__body) {
    padding: 10px 20px;
    max-height: calc(100vh - 150px);
    overflow-y: auto;
  }
}
</style>
