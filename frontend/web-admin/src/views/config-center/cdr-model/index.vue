<template>
  <div class="cdr-model-page">
    <!-- Toolbar -->
    <div class="toolbar-row">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索模型名称..."
        :prefix-icon="Search"
        clearable
        style="width: 280px"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <div style="flex: 1" />
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
    </div>

    <!-- Table -->
    <div class="table-card">
      <el-table :data="filteredData" style="width: 100%">
        <el-table-column prop="name" label="模型名称" min-width="200">
          <template #default="{ row }">
            <span class="table-link" @click="handleNameClick(row)">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="dataType" label="数据类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.dataType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="数据源" width="100" align="center">
          <template #default="{ row }">
            <span class="source-badge">{{ row.source }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="fields" label="字段数" width="80" align="center">
          <template #default="{ row }">
            <span>{{ row.fields }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="mappingStatus" label="映射状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.mappingStatus === 'completed'" type="success" size="small">已完成</el-tag>
            <el-tag v-else-if="row.mappingStatus === 'in_progress'" type="warning" size="small">进行中</el-tag>
            <el-tag v-else type="danger" size="small">未开始</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" width="120">
          <template #default="{ row }">
            <span class="secondary-text">{{ row.updatedAt }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-divider direction="vertical" />
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from 'lucide-vue-next'

interface CdrModelItem {
  name: string
  dataType: string
  source: string
  fields: number
  mappingStatus: 'completed' | 'in_progress' | 'pending'
  updatedAt: string
}

const searchKeyword = ref('')

const mockData = ref<CdrModelItem[]>([
  { name: '患者基本信息模型', dataType: '患者信息', source: 'HIS', fields: 32, mappingStatus: 'completed', updatedAt: '2026-03-28' },
  { name: '检验报告模型', dataType: '检验数据', source: 'LIS', fields: 28, mappingStatus: 'completed', updatedAt: '2026-03-25' },
  { name: '检查报告模型', dataType: '检查数据', source: 'PACS', fields: 24, mappingStatus: 'in_progress', updatedAt: '2026-03-22' },
  { name: '诊断记录模型', dataType: '诊断信息', source: 'EMR', fields: 18, mappingStatus: 'completed', updatedAt: '2026-03-20' },
  { name: '处方记录模型', dataType: '处方数据', source: 'HIS', fields: 22, mappingStatus: 'in_progress', updatedAt: '2026-03-18' },
  { name: '住院记录模型', dataType: '住院信息', source: 'HIS', fields: 36, mappingStatus: 'pending', updatedAt: '2026-03-15' }
])

const filteredData = computed(() => {
  if (!searchKeyword.value) return mockData.value
  const kw = searchKeyword.value.toLowerCase()
  return mockData.value.filter(
    item => item.name.toLowerCase().includes(kw) || item.dataType.toLowerCase().includes(kw)
  )
})

const handleSearch = () => {
  // Filtering is reactive via computed
}

const handleAdd = () => {
  ElMessage.info('新增模型（待实现）')
}

const handleNameClick = (row: CdrModelItem) => {
  ElMessage.info(`查看模型: ${row.name}`)
}

const handleEdit = (row: CdrModelItem) => {
  ElMessage.info(`编辑模型: ${row.name}`)
}

const handleDelete = (row: CdrModelItem) => {
  ElMessageBox.confirm(`确定删除模型"${row.name}"吗？`, '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(() => {
    mockData.value = mockData.value.filter(item => item.name !== row.name)
    ElMessage.success('删除成功')
  }).catch(() => {})
}
</script>

<style scoped>
.cdr-model-page {
  padding: 0;
}

.toolbar-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.table-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.secondary-text {
  color: #9CA3AF;
  font-size: 13px;
}

.table-link {
  color: #3B82F6;
  cursor: pointer;
  font-weight: 500;
}

.table-link:hover {
  text-decoration: underline;
}

.source-badge {
  display: inline-block;
  padding: 2px 10px;
  background: #F3F4F6;
  border-radius: 4px;
  font-size: 12px;
  color: #6B7280;
  font-weight: 500;
}

:deep(.el-table th.el-table__cell) {
  background: #F9FAFB !important;
  color: #6B7280 !important;
  font-size: 13px !important;
  font-weight: 600 !important;
  padding: 14px 0 !important;
}

:deep(.el-table td.el-table__cell) {
  padding: 14px 0 !important;
  color: #1F2937;
  font-size: 14px;
}

:deep(.el-table) {
  --el-table-border-color: #F3F4F6;
}

:deep(.el-table::before) {
  display: none;
}

:deep(.el-table .el-table__inner-wrapper::before) {
  display: none;
}
</style>
