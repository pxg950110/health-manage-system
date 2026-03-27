<template>
  <div class="dictionary-list">
    <div class="page-header">
      <h2 class="page-title">{{ $t('configCenter.dictionaryList') }}</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        {{ $t('configCenter.createDictionary') }}
      </el-button>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索字典名称或代码"
        clearable
        class="search-input"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-select v-model="queryParams.type" placeholder="字典类型" clearable @change="handleSearch">
        <el-option label="标准字典" value="STANDARD" />
        <el-option label="业务字典" value="BUSINESS" />
        <el-option label="专病字典" value="DISEASE" />
        <el-option label="自定义字典" value="CUSTOM" />
      </el-select>

      <el-select v-model="queryParams.status" placeholder="状态" clearable @change="handleSearch">
        <el-option label="草稿" value="DRAFT" />
        <el-option label="已发布" value="PUBLISHED" />
        <el-option label="已废弃" value="DEPRECATED" />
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
        <el-table-column prop="name" label="字典名称" min-width="200">
          <template #default="{ row }">
            <div class="dict-name">
              <span class="name">{{ row.name }}</span>
              <span class="code">{{ row.code }}</span>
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

        <el-table-column prop="entryCount" label="数据量" width="100" align="center" />

        <el-table-column prop="currentVersion" label="当前版本" width="100" align="center" />

        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="updatedAt" label="更新时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.updatedAt) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleManage(row)">
              管理
            </el-button>
            <el-button
              v-if="row.status === 'DRAFT'"
              type="success"
              link
              @click="handlePublish(row)"
            >
              发布
            </el-button>
            <el-button type="info" link @click="handleCopy(row)">
              复制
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

    <!-- 新建字典对话框 -->
    <el-dialog
      v-model="createDialogVisible"
      title="新建字典"
      width="500px"
    >
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="80px">
        <el-form-item label="字典代码" prop="code">
          <el-input v-model="createForm.code" placeholder="请输入字典代码" />
        </el-form-item>
        <el-form-item label="字典名称" prop="name">
          <el-input v-model="createForm.name" placeholder="请输入字典名称" />
        </el-form-item>
        <el-form-item label="字典类型" prop="type">
          <el-select v-model="createForm.type" placeholder="请选择字典类型" style="width: 100%">
            <el-option label="标准字典" value="STANDARD" />
            <el-option label="业务字典" value="BUSINESS" />
            <el-option label="专病字典" value="DISEASE" />
            <el-option label="自定义字典" value="CUSTOM" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="请输入字典描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateSubmit" :loading="createLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { dictionaryApi, type Dictionary, type DictionaryQueryParams } from '@/api/config-center'

const router = useRouter()

// 查询参数
const queryParams = reactive<DictionaryQueryParams & { page: number; size: number }>({
  keyword: '',
  type: '',
  status: '',
  page: 1,
  size: 20
})

// 表格数据
const tableData = ref<Dictionary[]>([])
const total = ref(0)
const loading = ref(false)

// 创建对话框
const createDialogVisible = ref(false)
const createLoading = ref(false)
const createFormRef = ref<FormInstance>()
const createForm = reactive({
  code: '',
  name: '',
  type: '',
  description: ''
})

const createRules: FormRules = {
  code: [
    { required: true, message: '请输入字典代码', trigger: 'blur' },
    { pattern: /^[A-Z_]+$/, message: '字典代码只能包含大写字母和下划线', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入字典名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择字典类型', trigger: 'change' }
  ]
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const result = await dictionaryApi.getList(queryParams)
    tableData.value = result.data
    total.value = result.total
  } catch (error) {
    console.error('Failed to load dictionary list:', error)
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
  createForm.code = ''
  createForm.name = ''
  createForm.type = ''
  createForm.description = ''
  createDialogVisible.value = true
}

async function handleCreateSubmit() {
  if (!createFormRef.value) return

  await createFormRef.value.validate(async (valid) => {
    if (valid) {
      createLoading.value = true
      try {
        await dictionaryApi.create(createForm)
        ElMessage.success('创建成功')
        createDialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('Failed to create dictionary:', error)
        ElMessage.error('创建失败')
      } finally {
        createLoading.value = false
      }
    }
  })
}

// 管理
function handleManage(row: Dictionary) {
  router.push(`/config-center/dictionary/${row.code}`)
}

// 发布
async function handlePublish(row: Dictionary) {
  try {
    await ElMessageBox.prompt('请输入版本变更说明', '发布字典', {
      confirmButtonText: '发布',
      cancelButtonText: '取消',
      inputType: 'textarea'
    }).then(async ({ value }) => {
      await dictionaryApi.publish(row.code, value)
      ElMessage.success('发布成功')
      loadData()
    })
  } catch (error) {
    // 用户取消
  }
}

// 复制
async function handleCopy(row: Dictionary) {
  try {
    await ElMessageBox.confirm(`确定要复制字典"${row.name}"吗？`, '确认复制', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    // TODO: 实现复制功能
    ElMessage.success('复制成功')
  } catch (error) {
    // 用户取消
  }
}

// 删除
async function handleDelete(row: Dictionary) {
  try {
    await ElMessageBox.confirm(`确定要删除字典"${row.name}"吗？此操作不可恢复。`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await dictionaryApi.delete(row.code)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    // 用户取消
  }
}

// 工具函数
function getTypeTagType(type: string) {
  const map: Record<string, string> = {
    STANDARD: 'primary',
    BUSINESS: 'success',
    DISEASE: 'warning',
    CUSTOM: 'info'
  }
  return map[type] || 'info'
}

function getTypeName(type: string) {
  const map: Record<string, string> = {
    STANDARD: '标准字典',
    BUSINESS: '业务字典',
    DISEASE: '专病字典',
    CUSTOM: '自定义'
  }
  return map[type] || type
}

function getStatusTagType(status: string) {
  const map: Record<string, string> = {
    DRAFT: 'info',
    PUBLISHED: 'success',
    DEPRECATED: 'danger'
  }
  return map[status] || 'info'
}

function getStatusName(status: string) {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    DEPRECATED: '已废弃'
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
.dictionary-list {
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

.dict-name {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dict-name .name {
  font-weight: 500;
  color: var(--color-text-primary);
}

.dict-name .code {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.pagination-container {
  padding: 16px;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid var(--color-border-light);
}
</style>
