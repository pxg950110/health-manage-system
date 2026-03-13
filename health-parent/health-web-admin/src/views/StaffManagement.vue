<template>
  <div class="staff-management">
    <div class="page-header">
      <h1>{{ t('staff.pageTitle') }}</h1>
      <p class="subtitle">{{ t('staff.subtitle') }}</p>
    </div>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon staff-icon">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">{{ t('staff.totalStaff') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon active-icon">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.active }}</div>
          <div class="stat-label">{{ t('staff.activeStaff') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon doctor-icon">
          <el-icon><UserFilled /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.doctors }}</div>
          <div class="stat-label">{{ t('staff.doctors') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon nurse-icon">
          <el-icon><Avatar /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.nurses }}</div>
          <div class="stat-label">{{ t('staff.nurses') }}</div>
        </div>
      </div>
    </div>

    <div class="content-card">
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            :placeholder="t('staff.searchPlaceholder')"
            prefix-icon="Search"
            clearable
            style="width: 250px"
            @input="handleSearch"
          />
          <el-select
            v-model="filterDepartment"
            :placeholder="t('staff.filterByDepartment')"
            clearable
            style="width: 180px; margin-left: 12px"
            @change="handleFilter"
          >
            <el-option
              v-for="dept in departments"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
          <el-select
            v-model="filterPosition"
            :placeholder="t('staff.filterByPosition')"
            clearable
            style="width: 120px; margin-left: 12px"
            @change="handleFilter"
          >
            <el-option :label="t('staff.positionDoctor')" value="医生" />
            <el-option :label="t('staff.positionNurse')" value="护士" />
            <el-option :label="t('staff.positionTechnician')" value="技师" />
            <el-option :label="t('staff.positionAdmin')" value="行政" />
          </el-select>
        </div>
        <div class="action-area">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            {{ t('staff.addStaff') }}
          </el-button>
        </div>
      </div>

      <el-table :data="filteredStaff" style="width: 100%" border>
        <el-table-column prop="employeeNo" :label="t('staff.employeeNo')" width="120" />
        <el-table-column prop="name" :label="t('staff.name')" width="100" />
        <el-table-column prop="gender" :label="t('staff.gender')" width="80" align="center">
          <template #default="{ row }">
            {{ row.gender === 'MALE' ? t('staff.male') : t('staff.female') }}
          </template>
        </el-table-column>
        <el-table-column prop="departmentName" :label="t('staff.department')" min-width="150">
          <template #default="{ row }">
            {{ getDepartmentName(row.departmentId) }}
          </template>
        </el-table-column>
        <el-table-column prop="position" :label="t('staff.position')" width="100" />
        <el-table-column prop="title" :label="t('staff.title')" width="120" />
        <el-table-column prop="phone" :label="t('staff.phone')" width="130" />
        <el-table-column prop="isActive" :label="t('staff.status')" width="100" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.isActive" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              {{ t('common.edit') }}
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              {{ t('common.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalElements"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? t('staff.editStaff') : t('staff.addStaff')"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('staff.employeeNo')" prop="employeeNo">
              <el-input v-model="formData.employeeNo" :placeholder="t('staff.employeeNoPlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('staff.name')" prop="name">
              <el-input v-model="formData.name" :placeholder="t('staff.namePlaceholder')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('staff.gender')" prop="gender">
              <el-select v-model="formData.gender" style="width: 100%">
                <el-option :label="t('staff.male')" value="MALE" />
                <el-option :label="t('staff.female')" value="FEMALE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('staff.department')" prop="departmentId">
              <el-tree-select
                v-model="formData.departmentId"
                :data="departmentTreeData"
                :props="{ label: 'name', value: 'id', children: 'children' }"
                :placeholder="t('staff.selectDepartment')"
                check-strictly
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('staff.position')" prop="position">
              <el-select v-model="formData.position" style="width: 100%">
                <el-option :label="t('staff.positionDoctor')" value="医生" />
                <el-option :label="t('staff.positionNurse')" value="护士" />
                <el-option :label="t('staff.positionTechnician')" value="技师" />
                <el-option :label="t('staff.positionAdmin')" value="行政" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('staff.title')">
              <el-input v-model="formData.title" :placeholder="t('staff.titlePlaceholder')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('staff.phone')">
              <el-input v-model="formData.phone" :placeholder="t('staff.phonePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('staff.email')">
              <el-input v-model="formData.email" :placeholder="t('staff.emailPlaceholder')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="t('staff.isActive')">
          <el-switch v-model="formData.isActive" />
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
import { User, CircleCheck, UserFilled, Avatar, Plus } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { staffApi, type Staff, type StaffCreateRequest, type StaffUpdateRequest } from '@/api/staff'
import { departmentApi, type Department } from '@/api/department'

const { t } = useI18n()

const staffList = ref<Staff[]>([])
const departments = ref<Department[]>([])
const searchKeyword = ref('')
const filterDepartment = ref<number | null>(null)
const filterPosition = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)

const stats = reactive({
  total: 0,
  active: 0,
  doctors: 0,
  nurses: 0
})

const formData = reactive<StaffCreateRequest & { id?: number }>({
  employeeNo: '',
  name: '',
  departmentId: 0,
  position: '医生',
  title: '',
  phone: '',
  email: '',
  gender: 'MALE',
  isActive: true
})

const formRules: FormRules = {
  employeeNo: [
    { required: true, message: t('staff.employeeNoRequired'), trigger: 'blur' }
  ],
  name: [
    { required: true, message: t('staff.nameRequired'), trigger: 'blur' }
  ],
  departmentId: [
    { required: true, message: t('staff.departmentRequired'), trigger: 'change' }
  ],
  position: [
    { required: true, message: t('staff.positionRequired'), trigger: 'change' }
  ],
  gender: [
    { required: true, message: t('staff.genderRequired'), trigger: 'change' }
  ]
}

const filteredStaff = computed(() => {
  let result = staffList.value

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(staff =>
      staff.name.toLowerCase().includes(keyword) ||
      staff.employeeNo.toLowerCase().includes(keyword) ||
      (staff.phone && staff.phone.includes(keyword))
    )
  }

  if (filterDepartment.value) {
    result = result.filter(staff => staff.departmentId === filterDepartment.value)
  }

  if (filterPosition.value) {
    result = result.filter(staff => staff.position === filterPosition.value)
  }

  totalElements.value = result.length
  const start = (currentPage.value - 1) * pageSize.value
  return result.slice(start, start + pageSize.value)
})

const departmentTreeData = computed(() => {
  return buildTree(departments.value)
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

function getDepartmentName(departmentId: number): string {
  const dept = departments.value.find(d => d.id === departmentId)
  return dept?.name || '-'
}

async function loadData() {
  try {
    const [staffData, deptData] = await Promise.all([
      staffApi.getAll(),
      departmentApi.getAll()
    ])
    staffList.value = staffData
    departments.value = deptData
    updateStats(staffData)
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  }
}

function updateStats(data: Staff[]) {
  stats.total = data.length
  stats.active = data.filter(s => s.isActive).length
  stats.doctors = data.filter(s => s.position === '医生').length
  stats.nurses = data.filter(s => s.position === '护士').length
}

function handleSearch() {
  currentPage.value = 1
}

function handleFilter() {
  currentPage.value = 1
}

function handleSizeChange() {
  currentPage.value = 1
}

function handlePageChange() {
}

function resetForm() {
  formData.id = undefined
  formData.employeeNo = ''
  formData.name = ''
  formData.departmentId = 0
  formData.position = '医生'
  formData.title = ''
  formData.phone = ''
  formData.email = ''
  formData.gender = 'MALE'
  formData.isActive = true
}

function handleAdd() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row: Staff) {
  isEdit.value = true
  formData.id = row.id
  formData.employeeNo = row.employeeNo
  formData.name = row.name
  formData.departmentId = row.departmentId
  formData.position = row.position
  formData.title = row.title
  formData.phone = row.phone
  formData.email = row.email
  formData.gender = row.gender
  formData.isActive = row.isActive
  dialogVisible.value = true
}

async function handleDelete(row: Staff) {
  try {
    await ElMessageBox.confirm(
      t('staff.deleteConfirm', { name: row.name }),
      t('common.confirmDelete'),
      { type: 'warning' }
    )
    await staffApi.delete(row.id)
    ElMessage.success(t('common.deleteSuccess'))
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFailed'))
    }
  }
}

async function handleStatusChange(row: Staff) {
  try {
    await staffApi.update(row.id, { isActive: row.isActive })
    ElMessage.success(t('common.updateSuccess'))
  } catch (error) {
    row.isActive = !row.isActive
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
        const updateData: StaffUpdateRequest = {
          employeeNo: formData.employeeNo,
          name: formData.name,
          departmentId: formData.departmentId,
          position: formData.position,
          title: formData.title,
          phone: formData.phone,
          email: formData.email,
          gender: formData.gender,
          isActive: formData.isActive
        }
        await staffApi.update(formData.id, updateData)
        ElMessage.success(t('common.updateSuccess'))
      } else {
        const createData: StaffCreateRequest = {
          employeeNo: formData.employeeNo,
          name: formData.name,
          departmentId: formData.departmentId,
          position: formData.position,
          title: formData.title,
          phone: formData.phone,
          email: formData.email,
          gender: formData.gender,
          isActive: formData.isActive
        }
        await staffApi.create(createData)
        ElMessage.success(t('common.addSuccess'))
      }
      dialogVisible.value = false
      loadData()
    } catch (error: any) {
      const message = error.response?.data?.message || t('common.operationFailed')
      ElMessage.error(message)
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.staff-management {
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

.staff-icon {
  background: #eff6ff;
  color: #3b82f6;
}

.active-icon {
  background: #f0fdf4;
  color: #22c55e;
}

.doctor-icon {
  background: #fef3c7;
  color: #f59e0b;
}

.nurse-icon {
  background: #fce7f3;
  color: #ec4899;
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

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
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
    flex-wrap: wrap;
    gap: 8px;
  }

  .search-area .el-input,
  .search-area .el-select {
    width: 100% !important;
    margin-left: 0 !important;
  }
}
</style>
