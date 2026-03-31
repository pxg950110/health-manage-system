<template>
  <div class="terminology-page">
    <div class="split-layout">
      <!-- Left: Category Tree -->
      <div class="left-panel">
        <div class="panel-header">
          <span class="panel-title">术语体系</span>
        </div>
        <div class="category-list">
          <div
            v-for="cat in categories"
            :key="cat.label"
            class="category-item"
            :class="{ active: activeCategory === cat.label }"
            @click="activeCategory = cat.label"
          >
            <component :is="cat.icon" :size="16" class="cat-icon" />
            <span class="cat-label">{{ cat.label }}</span>
            <span class="cat-count">{{ cat.count }}</span>
          </div>
        </div>
      </div>

      <!-- Right: Term List -->
      <div class="right-panel">
        <!-- Toolbar -->
        <div class="toolbar-row">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索术语编码/名称..."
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
            <el-table-column prop="code" label="术语编码" width="180">
              <template #default="{ row }">
                <span class="table-link" @click="handleCodeClick(row)">{{ row.code }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="术语名称" min-width="180" />
            <el-table-column prop="englishName" label="英文名" width="200">
              <template #default="{ row }">
                <span class="english-text">{{ row.englishName }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="system" label="所属体系" width="100" align="center">
              <template #default="{ row }">
                <el-tag size="small">{{ row.system }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.status === 'active'" type="success" size="small">已启用</el-tag>
                <el-tag v-else type="warning" size="small">审核中</el-tag>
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
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, markRaw } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, FileText, Activity, FlaskConical, Pill, Scissors, Tag } from 'lucide-vue-next'

interface CategoryItem {
  label: string
  icon: any
  count: number
}

interface TermItem {
  code: string
  name: string
  englishName: string
  system: string
  status: 'active' | 'reviewing'
}

const activeCategory = ref('ICD-10 编码')
const searchKeyword = ref('')

const categories = ref<CategoryItem[]>([
  { label: 'ICD-10 编码', icon: markRaw(FileText), count: 2586 },
  { label: 'SNOMED CT', icon: markRaw(Activity), count: 1200 },
  { label: 'LOINC 编码', icon: markRaw(FlaskConical), count: 890 },
  { label: '药品编码', icon: markRaw(Pill), count: 3420 },
  { label: '手术编码', icon: markRaw(Scissors), count: 1560 },
  { label: '自定义术语', icon: markRaw(Tag), count: 45 }
])

const mockData = ref<TermItem[]>([
  { code: 'I10', name: '原发性高血压', englishName: 'Essential Hypertension', system: 'ICD-10', status: 'active' },
  { code: 'E11.9', name: '2型糖尿病', englishName: 'Type 2 Diabetes Mellitus', system: 'ICD-10', status: 'active' },
  { code: 'J44.1', name: 'COPD伴急性加重', englishName: 'COPD with acute exacerbation', system: 'ICD-10', status: 'active' },
  { code: '38341003', name: '高血压病', englishName: 'Hypertensive disorder', system: 'SNOMED', status: 'active' },
  { code: '44054006', name: '糖尿病', englishName: 'Diabetes mellitus', system: 'SNOMED', status: 'reviewing' },
  { code: 'LP14449-0', name: '收缩压', englishName: 'Systolic blood pressure', system: 'LOINC', status: 'active' }
])

const filteredData = computed(() => {
  let data = mockData.value
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    data = data.filter(
      item =>
        item.code.toLowerCase().includes(kw) ||
        item.name.toLowerCase().includes(kw) ||
        item.englishName.toLowerCase().includes(kw)
    )
  }
  return data
})

const handleSearch = () => {
  // Filtering is reactive via computed
}

const handleAdd = () => {
  ElMessage.info('新增术语（待实现）')
}

const handleCodeClick = (row: TermItem) => {
  ElMessage.info(`查看术语: ${row.code}`)
}

const handleEdit = (row: TermItem) => {
  ElMessage.info(`编辑术语: ${row.name}`)
}

const handleDelete = (row: TermItem) => {
  ElMessageBox.confirm(`确定删除术语"${row.name}"吗？`, '提示', {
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
.terminology-page {
  padding: 0;
}

.split-layout {
  display: flex;
  gap: 20px;
  height: 100%;
}

/* Left Panel */
.left-panel {
  width: 240px;
  flex-shrink: 0;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.panel-header {
  padding: 16px 20px;
  border-bottom: 1px solid #F3F4F6;
}

.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.category-list {
  padding: 8px;
  flex: 1;
  overflow-y: auto;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s ease;
  margin-bottom: 2px;
}

.category-item:hover {
  background: #F9FAFB;
}

.category-item.active {
  background: #EFF6FF;
  color: #3B82F6;
}

.category-item.active .cat-label {
  color: #3B82F6;
  font-weight: 500;
}

.category-item.active .cat-icon {
  color: #3B82F6;
}

.category-item.active .cat-count {
  color: #3B82F6;
  background: #DBEAFE;
}

.cat-icon {
  color: #9CA3AF;
  flex-shrink: 0;
}

.cat-label {
  flex: 1;
  font-size: 13px;
  color: #374151;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cat-count {
  font-size: 11px;
  color: #9CA3AF;
  background: #F3F4F6;
  padding: 1px 6px;
  border-radius: 10px;
  flex-shrink: 0;
}

/* Right Panel */
.right-panel {
  flex: 1;
  min-width: 0;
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

.table-link {
  color: #3B82F6;
  cursor: pointer;
  font-weight: 500;
}

.table-link:hover {
  text-decoration: underline;
}

.english-text {
  color: #9CA3AF;
  font-size: 13px;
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
