<template>
  <div class="dictionary-list-page">
    <!-- Toolbar -->
    <div class="toolbar-row">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索字典编码/名称..."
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
        <el-table-column prop="code" label="字典编码" width="160">
          <template #default="{ row }">
            <span class="table-link" @click="handleCodeClick(row)">{{ row.code }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="字典名称" min-width="200" />
        <el-table-column prop="count" label="数据项数" width="100" align="center">
          <template #default="{ row }">
            <span class="secondary-text">{{ row.count.toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" width="160">
          <template #default="{ row }">
            <span class="secondary-text">{{ row.updatedAt }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'active'" type="success" size="small">已启用</el-tag>
            <el-tag v-else type="warning" size="small">草稿</el-tag>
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

interface DictItem {
  code: string
  name: string
  count: number
  updatedAt: string
  status: 'active' | 'draft'
}

const searchKeyword = ref('')

const mockData = ref<DictItem[]>([
  { code: 'ICD-10', name: '国际疾病分类编码', count: 2586, updatedAt: '2026-03-28', status: 'active' },
  { code: 'BP_LEVEL', name: '血压等级字典', count: 5, updatedAt: '2026-03-25', status: 'active' },
  { code: 'FREQUENCY', name: '随访频率字典', count: 8, updatedAt: '2026-03-20', status: 'draft' },
  { code: 'MEDICATION', name: '常用药物字典', count: 1234, updatedAt: '2026-03-18', status: 'active' },
  { code: 'EXAM_ITEM', name: '检查检验项目', count: 456, updatedAt: '2026-03-15', status: 'active' },
  { code: 'SEVERITY', name: '严重程度分级', count: 4, updatedAt: '2026-03-10', status: 'draft' }
])

const filteredData = computed(() => {
  if (!searchKeyword.value) return mockData.value
  const kw = searchKeyword.value.toLowerCase()
  return mockData.value.filter(
    item => item.code.toLowerCase().includes(kw) || item.name.toLowerCase().includes(kw)
  )
})

const handleSearch = () => {
  // Filtering is reactive via computed
}

const handleAdd = () => {
  ElMessage.info('新增字典（待实现）')
}

const handleCodeClick = (row: DictItem) => {
  ElMessage.info(`查看字典: ${row.code}`)
}

const handleEdit = (row: DictItem) => {
  ElMessage.info(`编辑字典: ${row.name}`)
}

const handleDelete = (row: DictItem) => {
  ElMessageBox.confirm(`确定删除字典"${row.name}"吗？`, '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(() => {
    mockData.value = mockData.value.filter(item => item.code !== row.code)
    ElMessage.success('删除成功')
  }).catch(() => {})
}
</script>

<style scoped>
.dictionary-list-page {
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
