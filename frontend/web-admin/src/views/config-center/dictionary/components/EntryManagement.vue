<template>
  <div class="entry-management">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="search-area">
        <el-input
          v-model="queryParams.keyword"
          placeholder="搜索条目名称或代码"
          clearable
          style="width: 280px"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="queryParams.isEnabled" placeholder="启用状态" clearable @change="handleSearch">
          <el-option label="已启用" :value="true" />
          <el-option label="已禁用" :value="false" />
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
      <div class="action-area">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          添加条目
        </el-button>
        <el-button @click="handleBatchEnable" :disabled="!selectedIds.length">
          批量启用
        </el-button>
        <el-button @click="handleBatchDisable" :disabled="!selectedIds.length">
          批量禁用
        </el-button>
        <el-button type="danger" @click="handleBatchDelete" :disabled="!selectedIds.length">
          批量删除
        </el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <el-table
      :data="tableData"
      v-loading="loading"
      stripe
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" />
      <el-table-column prop="code" label="条目代码" width="180" />
      <el-table-column prop="name" label="条目名称" min-width="200" />
      <el-table-column prop="parentCode" label="父级代码" width="150">
        <template #default="{ row }">
          {{ row.parentCode || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
      <el-table-column prop="isEnabled" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.isEnabled ? 'success' : 'info'" size="small">
            {{ row.isEnabled ? '已启用' : '已禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isStandard" label="标准条目" width="100" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.isStandard" type="warning" size="small">标准</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button
            :type="row.isEnabled ? 'warning' : 'success'"
            link
            @click="handleToggleEnable(row)"
          >
            {{ row.isEnabled ? '禁用' : '启用' }}
          </el-button>
          <el-button type="danger" link @click="handleDelete(row)" :disabled="row.isStandard">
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
        :page-sizes="[20, 50, 100, 200]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑条目' : '添加条目'"
      width="500px"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="条目代码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入条目代码" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="条目名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入条目名称" />
        </el-form-item>
        <el-form-item label="父级代码">
          <el-input v-model="formData.parentCode" placeholder="可选，用于树形结构" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="formData.isEnabled" />
        </el-form-item>
        <el-form-item label="扩展属性">
          <el-input
            v-model="formData.attributesJson"
            type="textarea"
            :rows="3"
            placeholder="JSON 格式的扩展属性"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { entryApi, type DictionaryEntry, type DictionaryEntryQueryParams } from '@/api/config-center'

const props = defineProps<{
  dictionaryCode: string
  currentVersion?: string
}>()

const emit = defineEmits<{
  refresh: []
}>()

// 查询参数
const queryParams = reactive<DictionaryEntryQueryParams & { page: number; size: number }>({
  keyword: '',
  isEnabled: undefined,
  parentCode: undefined,
  version: props.currentVersion,
  page: 1,
  size: 20
})

// 表格数据
const tableData = ref<DictionaryEntry[]>([])
const total = ref(0)
const loading = ref(false)
const selectedIds = ref<string[]>([])

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const formData = reactive({
  id: '',
  code: '',
  name: '',
  parentCode: '',
  sortOrder: 0,
  isEnabled: true,
  attributesJson: ''
})

const formRules: FormRules = {
  code: [
    { required: true, message: '请输入条目代码', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_\-\.]+$/, message: '只能包含字母、数字、下划线、连字符和点', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入条目名称', trigger: 'blur' }
  ]
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const result = await entryApi.getList(props.dictionaryCode, queryParams)
    tableData.value = result.data
    total.value = result.total
  } catch (error) {
    console.error('Failed to load entries:', error)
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
  queryParams.isEnabled = undefined
  queryParams.parentCode = undefined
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

// 选择
function handleSelectionChange(selection: DictionaryEntry[]) {
  selectedIds.value = selection.map(item => item.id)
}

// 添加
function handleAdd() {
  isEdit.value = false
  formData.id = ''
  formData.code = ''
  formData.name = ''
  formData.parentCode = ''
  formData.sortOrder = 0
  formData.isEnabled = true
  formData.attributesJson = ''
  dialogVisible.value = true
}

// 编辑
function handleEdit(row: DictionaryEntry) {
  isEdit.value = true
  formData.id = row.id
  formData.code = row.code
  formData.name = row.name
  formData.parentCode = row.parentCode || ''
  formData.sortOrder = row.sortOrder
  formData.isEnabled = row.isEnabled
  formData.attributesJson = row.attributes ? JSON.stringify(row.attributes, null, 2) : ''
  dialogVisible.value = true
}

// 提交
async function handleSubmit() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      const data = {
        code: formData.code,
        name: formData.name,
        parentCode: formData.parentCode || undefined,
        sortOrder: formData.sortOrder,
        isEnabled: formData.isEnabled,
        attributes: formData.attributesJson ? JSON.parse(formData.attributesJson) : undefined
      }

      if (isEdit.value) {
        await entryApi.update(props.dictionaryCode, formData.id, data)
        ElMessage.success('更新成功')
      } else {
        await entryApi.create(props.dictionaryCode, data)
        ElMessage.success('添加成功')
      }

      dialogVisible.value = false
      loadData()
      emit('refresh')
    } catch (error) {
      console.error('Failed to save entry:', error)
      ElMessage.error('保存失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 切换启用状态
async function handleToggleEnable(row: DictionaryEntry) {
  try {
    await entryApi.update(props.dictionaryCode, row.id, { isEnabled: !row.isEnabled })
    ElMessage.success(row.isEnabled ? '已禁用' : '已启用')
    loadData()
  } catch (error) {
    console.error('Failed to toggle enable:', error)
    ElMessage.error('操作失败')
  }
}

// 删除
async function handleDelete(row: DictionaryEntry) {
  try {
    await ElMessageBox.confirm(`确定要删除条目"${row.name}"吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await entryApi.delete(props.dictionaryCode, row.id)
    ElMessage.success('删除成功')
    loadData()
    emit('refresh')
  } catch {
    // 用户取消
  }
}

// 批量启用
async function handleBatchEnable() {
  try {
    await entryApi.batchOperation(props.dictionaryCode, 'ENABLE', selectedIds.value)
    ElMessage.success('批量启用成功')
    loadData()
  } catch (error) {
    console.error('Failed to batch enable:', error)
    ElMessage.error('操作失败')
  }
}

// 批量禁用
async function handleBatchDisable() {
  try {
    await entryApi.batchOperation(props.dictionaryCode, 'DISABLE', selectedIds.value)
    ElMessage.success('批量禁用成功')
    loadData()
  } catch (error) {
    console.error('Failed to batch disable:', error)
    ElMessage.error('操作失败')
  }
}

// 批量删除
async function handleBatchDelete() {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个条目吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await entryApi.batchOperation(props.dictionaryCode, 'DELETE', selectedIds.value)
    ElMessage.success('批量删除成功')
    loadData()
    emit('refresh')
  } catch {
    // 用户取消
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.entry-management {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.search-area,
.action-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
