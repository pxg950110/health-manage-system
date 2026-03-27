<template>
  <div class="guideline-list">
    <div class="page-header">
      <h2 class="page-title">{{ $t('configCenter.guidelineList') }}</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        {{ $t('configCenter.createGuideline') }}
      </el-button>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索指南标题"
        clearable
        class="search-input"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-select v-model="queryParams.type" placeholder="文档类型" clearable @change="handleSearch">
        <el-option label="临床指南" value="CLINICAL_GUIDELINE" />
        <el-option label="操作手册" value="OPERATION_MANUAL" />
        <el-option label="政策文件" value="POLICY" />
      </el-select>

      <el-select v-model="queryParams.status" placeholder="状态" clearable @change="handleSearch">
        <el-option label="草稿" value="DRAFT" />
        <el-option label="审核中" value="REVIEWING" />
        <el-option label="已发布" value="PUBLISHED" />
        <el-option label="已归档" value="ARCHIVED" />
      </el-select>

      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>

      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>
        重置
      </el-button>
    </div>

    <!-- 数据表格 -->
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="250">
          <template #default="{ row }">
            <div class="doc-title">
              <span class="title">{{ row.title }}</span>
              <span class="version">v{{ row.currentVersion }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small">
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="category" label="分类" width="120" />

        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="author" label="作者" width="100" />

        <el-table-column prop="updatedAt" label="更新时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.updatedAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">
              查看
            </el-button>
            <el-button type="primary" link @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button
              v-if="row.status === 'DRAFT'"
              type="success"
              link
              @click="handleSubmitReview(row)"
            >
              提交审核
            </el-button>
            <el-button
              v-if="row.status === 'REVIEWING'"
              type="success"
              link
              @click="handlePublish(row)"
            >
              发布
            </el-button>
            <el-button
              v-if="row.status === 'PUBLISHED'"
              type="warning"
              link
              @click="handleArchive(row)"
            >
              归档
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { guidelineApi, type Guideline, type GuidelineQueryParams } from '@/api/config-center'

const router = useRouter()

// 查询参数
const queryParams = reactive<GuidelineQueryParams & { page: number; size: number }>({
  keyword: '',
  type: '',
  status: '',
  page: 1,
  size: 20
})

// 表格数据
const tableData = ref<Guideline[]>([])
const total = ref(0)
const loading = ref(false)

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const result = await guidelineApi.getList(queryParams)
    tableData.value = result.data
    total.value = result.total
  } catch (error) {
    console.error('Failed to load guideline list:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
function handleSearch() {
  queryParams.page = 1
  loadData()
}

// 重置
function handleReset() {
  queryParams.keyword = ''
  queryParams.type = ''
  queryParams.status = ''
  queryParams.page = 1
  loadData()
}

// 分页
function handleSizeChange(size: number) {
  queryParams.size = size
  queryParams.page = 1
  loadData()
}

function handlePageChange(page: number) {
  queryParams.page = page
  loadData()
}

// 新建
function handleCreate() {
  router.push('/config-center/guideline/new/edit')
}

// 查看
function handleView(row: Guideline) {
  router.push(`/config-center/guideline/${row.id}`)
}

// 编辑
function handleEdit(row: Guideline) {
  router.push(`/config-center/guideline/${row.id}/edit`)
}

// 提交审核
async function handleSubmitReview(row: Guideline) {
  try {
    await ElMessageBox.confirm(`确定要提交"${row.title}"进行审核吗？`, '提交审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await guidelineApi.submitReview(row.id)
    ElMessage.success('已提交审核')
    loadData()
  } catch (error) {
    // 用户取消
  }
}

// 发布
async function handlePublish(row: Guideline) {
  try {
    await ElMessageBox.confirm(`确定要发布"${row.title}"吗？`, '发布确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await guidelineApi.publish(row.id)
    ElMessage.success('发布成功')
    loadData()
  } catch (error) {
    // 用户取消
  }
}

// 归档
async function handleArchive(row: Guideline) {
  try {
    await ElMessageBox.confirm(`确定要归档"${row.title}"吗？`, '归档确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await guidelineApi.archive(row.id)
    ElMessage.success('归档成功')
    loadData()
  } catch (error) {
    // 用户取消
  }
}

// 删除
async function handleDelete(row: Guideline) {
  try {
    await ElMessageBox.confirm(`确定要删除"${row.title}"吗？此操作不可恢复。`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await guidelineApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    // 用户取消
  }
}

// 工具函数
function getTypeTagType(type: string) {
  const map: Record<string, string> = {
    CLINICAL_GUIDELINE: 'primary',
    OPERATION_MANUAL: 'success',
    POLICY: 'warning'
  }
  return map[type] || 'info'
}

function getTypeName(type: string) {
  const map: Record<string, string> = {
    CLINICAL_GUIDELINE: '临床指南',
    OPERATION_MANUAL: '操作手册',
    POLICY: '政策文件'
  }
  return map[type] || type
}

function getStatusTagType(status: string) {
  const map: Record<string, string> = {
    DRAFT: 'info',
    REVIEWING: 'warning',
    PUBLISHED: 'success',
    ARCHIVED: 'danger'
  }
  return map[status] || 'info'
}

function getStatusName(status: string) {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    REVIEWING: '审核中',
    PUBLISHED: '已发布',
    ARCHIVED: '已归档'
  }
  return map[status] || status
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

onMounted(loadData)
</script>

<style scoped lang="scss">
.guideline-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.filter-bar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.search-input {
  width: 280px;
}

.table-container {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
  overflow: hidden;
}

.doc-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.doc-title .title {
  font-weight: 500;
  color: var(--color-text-primary);
}

.doc-title .version {
  font-size: 12px;
  color: var(--color-text-tertiary);
  background: var(--color-bg-secondary);
  padding: 2px 6px;
  border-radius: 4px;
}

.pagination-container {
  padding: 16px;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid var(--color-border-light);
}
</style>
