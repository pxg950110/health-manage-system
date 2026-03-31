<template>
  <div class="guideline-list-page">
    <!-- Toolbar -->
    <div class="toolbar-row">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索指南名称..."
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
        <el-table-column prop="name" label="指南名称" min-width="260">
          <template #default="{ row }">
            <span class="primary-text">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" align="center">
          <template #default="{ row }">
            <span class="version-badge">{{ row.version }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishDate" label="发布日期" width="120">
          <template #default="{ row }">
            <span class="secondary-text">{{ row.publishDate || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'published'" type="success" size="small">已发布</el-tag>
            <el-tag v-else-if="row.status === 'reviewing'" type="warning" size="small">审核中</el-tag>
            <el-tag v-else type="info" size="small">草稿</el-tag>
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

interface GuidelineItem {
  name: string
  version: string
  type: string
  publishDate: string
  status: 'published' | 'reviewing' | 'draft'
}

const searchKeyword = ref('')

const mockData = ref<GuidelineItem[]>([
  { name: '高血压防治指南(2024修订版)', version: 'v3.2', type: '临床指南', publishDate: '2026-03-20', status: 'published' },
  { name: '2型糖尿病诊疗指南', version: 'v2.1', type: '临床指南', publishDate: '2026-03-15', status: 'published' },
  { name: 'COPD诊断与治疗指南', version: 'v1.0', type: '临床指南', publishDate: '', status: 'reviewing' },
  { name: '冠心病介入治疗操作规范', version: 'v4.0', type: '操作规范', publishDate: '2026-02-28', status: 'published' },
  { name: '慢性肾病筛查指南', version: 'v1.5', type: '筛查指南', publishDate: '', status: 'draft' }
])

const filteredData = computed(() => {
  if (!searchKeyword.value) return mockData.value
  const kw = searchKeyword.value.toLowerCase()
  return mockData.value.filter(item => item.name.toLowerCase().includes(kw))
})

const handleSearch = () => {
  // Filtering is reactive via computed
}

const handleAdd = () => {
  ElMessage.info('新增指南（待实现）')
}

const handleEdit = (row: GuidelineItem) => {
  ElMessage.info(`编辑指南: ${row.name}`)
}

const handleDelete = (row: GuidelineItem) => {
  ElMessageBox.confirm(`确定删除指南"${row.name}"吗？`, '提示', {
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
.guideline-list-page {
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

.primary-text {
  color: #1F2937;
  font-weight: 500;
}

.secondary-text {
  color: #9CA3AF;
  font-size: 13px;
}

.version-badge {
  display: inline-block;
  padding: 2px 8px;
  background: #F3F4F6;
  border-radius: 4px;
  font-size: 12px;
  color: #6B7280;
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
