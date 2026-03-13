<template>
  <div class="table-model-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="所属模块">
          <el-select v-model="searchForm.moduleCode" placeholder="请选择" clearable style="width: 200px">
            <el-option label="患者管理" value="patient" />
            <el-option label="健康档案" value="health" />
            <el-option label="随访管理" value="followup" />
            <el-option label="问卷管理" value="questionnaire" />
            <el-option label="系统管理" value="system" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 150px">
            <el-option label="草稿" value="draft" />
            <el-option label="已发布" value="published" />
            <el-option label="已归档" value="archived" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input
            v-model="searchForm.keyword"
            placeholder="模型名称/标识"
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
        新建模型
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
        <el-table-column prop="modelName" label="模型名称" min-width="150" />
        <el-table-column prop="modelCode" label="模型标识" min-width="150" />
        <el-table-column prop="moduleCode" label="所属模块" width="120">
          <template #default="{ row }">
            <el-tag :type="getModuleTagType(row.moduleCode)">
              {{ getModuleText(row.moduleCode) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tableName" label="数据库表名" min-width="150" />
        <el-table-column prop="fieldCount" label="字段数" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="100" align="center" />
        <el-table-column prop="updatedTime" label="更新时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button 
              link 
              type="success" 
              @click="handlePublish(row)"
              v-if="row.status === 'draft'"
            >
              <el-icon><Upload /></el-icon>
              发布
            </el-button>
            <el-button link type="primary" @click="handleViewVersion(row)">
              <el-icon><Clock /></el-icon>
              版本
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

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="80%"
      :close-on-click-modal="false"
    >
      <table-model-form
        v-if="dialogVisible"
        :model-id="currentModelId"
        @success="handleFormSuccess"
        @cancel="dialogVisible = false"
      />
    </el-dialog>

    <!-- 版本历史对话框 -->
    <el-dialog
      v-model="versionDialogVisible"
      title="版本历史"
      width="70%"
    >
      <version-history v-if="versionDialogVisible" :model-id="currentModelId" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Upload, Clock } from '@element-plus/icons-vue'
import TableModelForm from './components/TableModelForm.vue'
import VersionHistory from './components/VersionHistory.vue'

// 搜索表单
const searchForm = reactive({
  moduleCode: '',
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
const tableData = ref([])
const loading = ref(false)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新建表模型')
const currentModelId = ref<number | null>(null)
const versionDialogVisible = ref(false)

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    // TODO: 调用API
    const mockData = [
      {
        id: 1,
        modelName: '健康记录表',
        modelCode: 'health_record',
        moduleCode: 'health',
        tableName: 't_health_record',
        fieldCount: 12,
        status: 'published',
        version: '1.2.0',
        updatedTime: '2026-02-27 18:30:00'
      },
      {
        id: 2,
        modelName: '患者信息表',
        modelCode: 'patient_info',
        moduleCode: 'patient',
        tableName: 't_patient_info',
        fieldCount: 18,
        status: 'published',
        version: '1.0.0',
        updatedTime: '2026-02-26 10:20:00'
      },
      {
        id: 3,
        modelName: '随访记录表',
        modelCode: 'followup_record',
        moduleCode: 'followup',
        tableName: 't_followup_record',
        fieldCount: 15,
        status: 'draft',
        version: '1.1.0',
        updatedTime: '2026-02-27 15:45:00'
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

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.moduleCode = ''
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
  currentModelId.value = null
  dialogTitle.value = '新建表模型'
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: any) => {
  currentModelId.value = row.id
  dialogTitle.value = '编辑表模型'
  dialogVisible.value = true
}

// 发布
const handlePublish = (row: any) => {
  ElMessageBox.confirm(
    `确定要发布模型"${row.modelName}"吗？`,
    '确认发布',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // TODO: 调用API
      ElMessage.success('发布成功')
      loadData()
    } catch (error) {
      ElMessage.error('发布失败')
    }
  })
}

// 查看版本
const handleViewVersion = (row: any) => {
  currentModelId.value = row.id
  versionDialogVisible.value = true
}

// 删除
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

// 获取模块标签类型
const getModuleTagType = (moduleCode: string) => {
  const map: Record<string, any> = {
    patient: '',
    health: 'success',
    followup: 'warning',
    questionnaire: 'info',
    system: 'danger'
  }
  return map[moduleCode] || ''
}

// 获取模块文本
const getModuleText = (moduleCode: string) => {
  const map: Record<string, string> = {
    patient: '患者管理',
    health: '健康档案',
    followup: '随访管理',
    questionnaire: '问卷管理',
    system: '系统管理'
  }
  return map[moduleCode] || moduleCode
}

// 获取状态标签类型
const getStatusTagType = (status: string) => {
  const map: Record<string, any> = {
    draft: 'info',
    published: 'success',
    archived: 'warning'
  }
  return map[status] || ''
}

// 获取状态文本
const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    draft: '草稿',
    published: '已发布',
    archived: '已归档'
  }
  return map[status] || status
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.table-model-container {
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
}
</style>
