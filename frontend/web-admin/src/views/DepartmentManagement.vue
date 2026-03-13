<template>
  <div class="department-management">
    <div class="page-header">
      <h1>{{ t('department.title') }}</h1>
      <p class="subtitle">{{ t('department.subtitle') }}</p>
    </div>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon department-icon">
          <el-icon><OfficeBuilding /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">{{ t('department.totalDepartments') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon enabled-icon">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.enabled }}</div>
          <div class="stat-label">{{ t('department.enabledDepartments') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon clinical-icon">
          <el-icon><FirstAidKit /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.clinical }}</div>
          <div class="stat-label">{{ t('department.clinicalDepartments') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon admin-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.admin }}</div>
          <div class="stat-label">{{ t('department.adminDepartments') }}</div>
        </div>
      </div>
    </div>

    <div class="content-card">
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            :placeholder="t('department.searchPlaceholder')"
            prefix-icon="Search"
            clearable
            style="width: 300px"
            @input="handleSearch"
          />
          <el-select v-model="filterType" :placeholder="t('department.filterByType')" clearable style="width: 150px; margin-left: 12px" @change="handleFilter">
            <el-option :label="t('department.typeClinical')" value="CLINICAL" />
            <el-option :label="t('department.typeAdmin')" value="ADMIN" />
            <el-option :label="t('department.typeSupport')" value="SUPPORT" />
          </el-select>
        </div>
        <div class="action-area">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            {{ t('department.addDepartment') }}
          </el-button>
        </div>
      </div>

      <el-table
        :data="filteredDepartments"
        style="width: 100%"
        row-key="id"
        border
        default-expand-all
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      >
        <el-table-column prop="name" :label="t('department.name')" min-width="180" />
        <el-table-column prop="code" :label="t('department.code')" width="120" />
        <el-table-column prop="type" :label="t('department.type')" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" :label="t('department.sortOrder')" width="100" align="center" />
        <el-table-column prop="isEnabled" :label="t('department.status')" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isEnabled"
              :disabled="row.isSystem"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="isSystem" :label="t('department.systemFlag')" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isSystem" type="info" size="small">{{ t('common.yes') }}</el-tag>
            <el-tag v-else type="default" size="small">{{ t('common.no') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              {{ t('common.edit') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleAddChild(row)">
              {{ t('department.addChild') }}
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              :disabled="row.isSystem"
              @click="handleDelete(row)"
            >
              {{ t('common.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? t('department.editDepartment') : t('department.addDepartment')"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item :label="t('department.name')" prop="name">
          <el-input v-model="formData.name" :placeholder="t('department.namePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('department.code')" prop="code">
          <el-input v-model="formData.code" :placeholder="t('department.codePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('department.parentDepartment')">
          <el-tree-select
            v-model="formData.parentId"
            :data="departmentTreeData"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            :placeholder="t('department.selectParent')"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item :label="t('department.type')" prop="type">
          <el-select v-model="formData.type" style="width: 100%">
            <el-option :label="t('department.typeClinical')" value="CLINICAL" />
            <el-option :label="t('department.typeAdmin')" value="ADMIN" />
            <el-option :label="t('department.typeSupport')" value="SUPPORT" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('department.sortOrder')">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item :label="t('department.description')">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            :placeholder="t('department.descriptionPlaceholder')"
          />
        </el-form-item>
        <el-form-item :label="t('department.isEnabled')">
          <el-switch v-model="formData.isEnabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { OfficeBuilding, CircleCheck, FirstAidKit, Document, Plus } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { departmentApi, type Department, type DepartmentCreateRequest, type DepartmentUpdateRequest } from '@/api/department'

const { t } = useI18n()

const departments = ref<Department[]>([])
const searchKeyword = ref('')
const filterType = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const currentEditId = ref<number | null>(null)

const stats = reactive({
  total: 0,
  enabled: 0,
  clinical: 0,
  admin: 0
})

const formData = reactive<DepartmentCreateRequest & { id?: number }>({
  name: '',
  code: '',
  parentId: null,
  type: 'CLINICAL',
  description: '',
  sortOrder: 0,
  isEnabled: true
})

const formRules: FormRules = {
  name: [
    { required: true, message: t('department.nameRequired'), trigger: 'blur' }
  ],
  code: [
    { required: true, message: t('department.codeRequired'), trigger: 'blur' }
  ],
  type: [
    { required: true, message: t('department.typeRequired'), trigger: 'change' }
  ]
}

const filteredDepartments = computed(() => {
  let result = departments.value

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(dept =>
      dept.name.toLowerCase().includes(keyword) ||
      dept.code.toLowerCase().includes(keyword)
    )
  }

  if (filterType.value) {
    result = result.filter(dept => dept.type === filterType.value)
  }

  return result
})

const departmentTreeData = computed(() => {
  return buildTree(departments.value.filter(d => d.id !== currentEditId.value))
})

function buildTree(items: Department[]): Department[] {
  const map = new Map<number, Department>()
  const roots: Department[] = []

  items.forEach(item => {
    map.set(item.id, { ...item, children: [] })
  })

  items.forEach(item => {
    const node = map.get(item.id)!
    if (item.parentId === null) {
      roots.push(node)
    } else {
      const parent = map.get(item.parentId)
      if (parent) {
        parent.children = parent.children || []
        parent.children.push(node)
      }
    }
  })

  return roots
}

function getTypeTagType(type: string): string {
  const types: Record<string, string> = {
    'CLINICAL': 'primary',
    'ADMIN': 'success',
    'SUPPORT': 'warning'
  }
  return types[type] || 'info'
}

function getTypeLabel(type: string): string {
  const labels: Record<string, string> = {
    'CLINICAL': t('department.typeClinical'),
    'ADMIN': t('department.typeAdmin'),
    'SUPPORT': t('department.typeSupport')
  }
  return labels[type] || type
}

async function loadDepartments() {
  try {
    const data = await departmentApi.getAll()
    departments.value = buildTree(data)
    updateStats(data)
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  }
}

function updateStats(data: Department[]) {
  stats.total = data.length
  stats.enabled = data.filter(d => d.isEnabled).length
  stats.clinical = data.filter(d => d.type === 'CLINICAL').length
  stats.admin = data.filter(d => d.type === 'ADMIN').length
}

function handleSearch() {
}

function handleFilter() {
}

function resetForm() {
  formData.id = undefined
  formData.name = ''
  formData.code = ''
  formData.parentId = null
  formData.type = 'CLINICAL'
  formData.description = ''
  formData.sortOrder = 0
  formData.isEnabled = true
}

function handleAdd() {
  isEdit.value = false
  currentEditId.value = null
  resetForm()
  dialogVisible.value = true
}

function handleAddChild(row: Department) {
  isEdit.value = false
  currentEditId.value = null
  resetForm()
  formData.parentId = row.id
  dialogVisible.value = true
}

function handleEdit(row: Department) {
  isEdit.value = true
  currentEditId.value = row.id
  formData.id = row.id
  formData.name = row.name
  formData.code = row.code
  formData.parentId = row.parentId
  formData.type = row.type
  formData.description = row.description
  formData.sortOrder = row.sortOrder
  formData.isEnabled = row.isEnabled
  dialogVisible.value = true
}

async function handleDelete(row: Department) {
  try {
    await ElMessageBox.confirm(
      t('department.deleteConfirm', { name: row.name }),
      t('common.confirmDelete'),
      { type: 'warning' }
    )
    await departmentApi.delete(row.id)
    ElMessage.success(t('common.deleteSuccess'))
    loadDepartments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFailed'))
    }
  }
}

async function handleStatusChange(row: Department) {
  try {
    await departmentApi.update(row.id, { isEnabled: row.isEnabled })
    ElMessage.success(t('common.updateSuccess'))
  } catch (error) {
    row.isEnabled = !row.isEnabled
    ElMessage.error(t('common.updateFailed'))
  }
}

async function handleSubmit() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (isEdit.value && formData.id) {
        const updateData: DepartmentUpdateRequest = {
          name: formData.name,
          code: formData.code,
          parentId: formData.parentId,
          type: formData.type,
          description: formData.description,
          sortOrder: formData.sortOrder,
          isEnabled: formData.isEnabled
        }
        await departmentApi.update(formData.id, updateData)
        ElMessage.success(t('common.updateSuccess'))
      } else {
        const createData: DepartmentCreateRequest = {
          name: formData.name,
          code: formData.code,
          parentId: formData.parentId,
          type: formData.type,
          description: formData.description,
          sortOrder: formData.sortOrder,
          isEnabled: formData.isEnabled
        }
        await departmentApi.create(createData)
        ElMessage.success(t('common.addSuccess'))
      }
      dialogVisible.value = false
      loadDepartments()
    } catch (error: any) {
      const message = error.response?.data?.message || t('common.operationFailed')
      ElMessage.error(message)
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  loadDepartments()
})
</script>

<style scoped lang="scss">
.department-management {
  padding: 24px;
  background: var(--color-bg-page);
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.subtitle {
  color: var(--color-text-secondary);
  font-size: 14px;
  margin: 0;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.department-icon {
  background: #eff6ff;
  color: #3b82f6;
}

.enabled-icon {
  background: #f0fdf4;
  color: #22c55e;
}

.clinical-icon {
  background: #fef3c7;
  color: #f59e0b;
}

.admin-icon {
  background: #f3e8ff;
  color: #a855f7;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.content-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-area {
  display: flex;
  align-items: center;
}

.action-area {
  display: flex;
  gap: 12px;
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }

  .toolbar {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .search-area {
    flex-direction: column;
    gap: 8px;
  }

  .search-area .el-input,
  .search-area .el-select {
    width: 100% !important;
    margin-left: 0 !important;
  }
}
</style>
