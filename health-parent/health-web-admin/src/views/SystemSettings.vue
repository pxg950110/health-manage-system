<template>
  <div class="system-settings">
    <div class="page-header">
      <h1>{{ t('settings.systemSettings') }}</h1>
      <p class="subtitle">{{ t('settings.subtitle') }}</p>
    </div>

    <el-tabs v-model="activeTab" class="settings-tabs">
      <el-tab-pane :label="t('settings.userManagement')" name="users">
        <div class="tab-content">
          <div class="toolbar">
            <div class="search-area">
              <el-input
                v-model="userSearchKeyword"
                :placeholder="t('settings.searchUser')"
                prefix-icon="Search"
                clearable
                style="width: 250px"
              />
            </div>
            <el-button type="primary" @click="handleAddUser">
              <el-icon><Plus /></el-icon>
              {{ t('settings.addUser') }}
            </el-button>
          </div>

          <el-table :data="filteredUsers" border>
            <el-table-column prop="username" :label="t('settings.username')" width="150" />
            <el-table-column prop="email" :label="t('settings.email')" width="200" />
            <el-table-column prop="role" :label="t('settings.role')" width="120">
              <template #default="{ row }">
                <el-tag :type="getRoleTagType(row.role)">{{ getRoleLabel(row.role) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="isActive" :label="t('common.status')" width="100" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isActive" @change="handleUserStatusChange(row)" />
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" :label="t('common.createTime')" width="180" />
            <el-table-column :label="t('common.actions')" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditUser(row)">
                  {{ t('common.edit') }}
                </el-button>
                <el-button type="danger" link size="small" @click="handleDeleteUser(row)">
                  {{ t('common.delete') }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane :label="t('settings.roleManagement')" name="roles">
        <div class="tab-content">
          <div class="toolbar">
            <el-button type="primary" @click="handleAddRole">
              <el-icon><Plus /></el-icon>
              {{ t('settings.addRole') }}
            </el-button>
          </div>

          <el-table :data="roles" border>
            <el-table-column prop="name" :label="t('settings.roleName')" width="150" />
            <el-table-column prop="code" :label="t('settings.roleCode')" width="150" />
            <el-table-column prop="description" :label="t('common.description')" min-width="200" />
            <el-table-column prop="userCount" :label="t('settings.userCount')" width="100" align="center" />
            <el-table-column :label="t('common.actions')" width="150">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditRole(row)">
                  {{ t('common.edit') }}
                </el-button>
                <el-button type="primary" link size="small" @click="handleConfigPermissions(row)">
                  {{ t('settings.configPermissions') }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane :label="t('settings.systemParams')" name="params">
        <div class="tab-content">
          <div class="toolbar">
            <el-button type="primary" @click="handleAddParam">
              <el-icon><Plus /></el-icon>
              {{ t('settings.addParam') }}
            </el-button>
          </div>

          <el-table :data="systemParams" border>
            <el-table-column prop="paramKey" :label="t('settings.paramKey')" width="200" />
            <el-table-column prop="paramValue" :label="t('settings.paramValue')" min-width="200" />
            <el-table-column prop="description" :label="t('common.description')" width="200" />
            <el-table-column prop="updatedAt" :label="t('common.updateTime')" width="180" />
            <el-table-column :label="t('common.actions')" width="100">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditParam(row)">
                  {{ t('common.edit') }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane :label="t('settings.operationLog')" name="logs">
        <div class="tab-content">
          <div class="toolbar">
            <el-date-picker
              v-model="logDateRange"
              type="daterange"
              :range-separator="t('statistics.to')"
              :start-placeholder="t('statistics.startDate')"
              :end-placeholder="t('statistics.endDate')"
              value-format="YYYY-MM-DD"
            />
            <el-select v-model="logType" :placeholder="t('settings.logType')" clearable style="width: 150px; margin-left: 12px">
              <el-option :label="t('settings.logLogin')" value="LOGIN" />
              <el-option :label="t('settings.logOperation')" value="OPERATION" />
              <el-option :label="t('settings.logError')" value="ERROR" />
            </el-select>
          </div>

          <el-table :data="operationLogs" border>
            <el-table-column prop="operator" :label="t('settings.operator')" width="120" />
            <el-table-column prop="operationType" :label="t('settings.operationType')" width="120" />
            <el-table-column prop="module" :label="t('settings.module')" width="120" />
            <el-table-column prop="description" :label="t('common.description')" min-width="200" />
            <el-table-column prop="ip" :label="t('settings.ip')" width="130" />
            <el-table-column prop="createdAt" :label="t('common.createTime')" width="180" />
          </el-table>

          <div class="pagination-container">
            <el-pagination
              v-model:current-page="logCurrentPage"
              v-model:page-size="logPageSize"
              :total="logTotal"
              layout="total, sizes, prev, pager, next"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="userDialogVisible" :title="isEditUser ? t('settings.editUser') : t('settings.addUser')" width="500px">
      <el-form ref="userFormRef" :model="userForm" :rules="userRules" label-width="100px">
        <el-form-item :label="t('settings.username')" prop="username">
          <el-input v-model="userForm.username" :disabled="isEditUser" />
        </el-form-item>
        <el-form-item :label="t('settings.email')" prop="email">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item v-if="!isEditUser" :label="t('auth.password')" prop="password">
          <el-input v-model="userForm.password" type="password" />
        </el-form-item>
        <el-form-item :label="t('settings.role')" prop="role">
          <el-select v-model="userForm.role" style="width: 100%">
            <el-option v-for="role in roles" :key="role.code" :label="role.name" :value="role.code" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('common.status')">
          <el-switch v-model="userForm.isActive" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitUser">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleDialogVisible" :title="isEditRole ? t('settings.editRole') : t('settings.addRole')" width="500px">
      <el-form ref="roleFormRef" :model="roleForm" :rules="roleRules" label-width="100px">
        <el-form-item :label="t('settings.roleName')" prop="name">
          <el-input v-model="roleForm.name" />
        </el-form-item>
        <el-form-item :label="t('settings.roleCode')" prop="code">
          <el-input v-model="roleForm.code" :disabled="isEditRole" />
        </el-form-item>
        <el-form-item :label="t('common.description')">
          <el-input v-model="roleForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitRole">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="permissionDialogVisible" :title="t('settings.configPermissions')" width="600px">
      <el-tree
        ref="permissionTreeRef"
        :data="permissionTree"
        :props="{ label: 'name', children: 'children' }"
        show-checkbox
        node-key="id"
        default-expand-all
        :default-checked-keys="checkedPermissions"
      />
      <template #footer>
        <el-button @click="permissionDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitPermissions">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

const activeTab = ref('users')
const userSearchKeyword = ref('')
const submitLoading = ref(false)

const userDialogVisible = ref(false)
const roleDialogVisible = ref(false)
const permissionDialogVisible = ref(false)
const isEditUser = ref(false)
const isEditRole = ref(false)
const currentRoleId = ref<number | null>(null)

const userFormRef = ref<FormInstance>()
const roleFormRef = ref<FormInstance>()
const permissionTreeRef = ref()

const logDateRange = ref<string[]>([])
const logType = ref('')
const logCurrentPage = ref(1)
const logPageSize = ref(20)
const logTotal = ref(0)

interface User {
  id: number
  username: string
  email: string
  role: string
  isActive: boolean
  createdAt: string
}

interface Role {
  id: number
  name: string
  code: string
  description: string
  userCount: number
}

interface SystemParam {
  id: number
  paramKey: string
  paramValue: string
  description: string
  updatedAt: string
}

interface OperationLog {
  id: number
  operator: string
  operationType: string
  module: string
  description: string
  ip: string
  createdAt: string
}

const users = ref<User[]>([
  { id: 1, username: 'admin', email: 'admin@example.com', role: 'ADMIN', isActive: true, createdAt: '2026-01-01 10:00:00' },
  { id: 2, username: 'doctor1', email: 'doctor1@example.com', role: 'DOCTOR', isActive: true, createdAt: '2026-01-05 14:30:00' },
  { id: 3, username: 'nurse1', email: 'nurse1@example.com', role: 'NURSE', isActive: true, createdAt: '2026-01-10 09:00:00' }
])

const roles = ref<Role[]>([
  { id: 1, name: '系统管理员', code: 'ADMIN', description: '系统最高权限管理员', userCount: 1 },
  { id: 2, name: '医生', code: 'DOCTOR', description: '医生角色，可管理患者和查看健康数据', userCount: 5 },
  { id: 3, name: '护士', code: 'NURSE', description: '护士角色，可进行随访和数据录入', userCount: 10 }
])

const systemParams = ref<SystemParam[]>([
  { id: 1, paramKey: 'system.name', paramValue: '健康管理系统', description: '系统名称', updatedAt: '2026-01-01 10:00:00' },
  { id: 2, paramKey: 'session.timeout', paramValue: '30', description: '会话超时时间(分钟)', updatedAt: '2026-01-01 10:00:00' },
  { id: 3, paramKey: 'ai.model', paramValue: 'glm-4', description: 'AI分析模型', updatedAt: '2026-01-15 14:00:00' }
])

const operationLogs = ref<OperationLog[]>([
  { id: 1, operator: 'admin', operationType: 'LOGIN', module: '认证', description: '用户登录', ip: '192.168.1.100', createdAt: '2026-02-15 09:00:00' },
  { id: 2, operator: 'doctor1', operationType: 'CREATE', module: '患者管理', description: '新增患者记录', ip: '192.168.1.101', createdAt: '2026-02-15 10:30:00' }
])

const userForm = reactive({
  id: 0,
  username: '',
  email: '',
  password: '',
  role: '',
  isActive: true
})

const roleForm = reactive({
  id: 0,
  name: '',
  code: '',
  description: ''
})

const permissionTree = ref([
  {
    id: 'patient',
    name: '患者管理',
    children: [
      { id: 'patient:view', name: '查看患者' },
      { id: 'patient:create', name: '新增患者' },
      { id: 'patient:edit', name: '编辑患者' },
      { id: 'patient:delete', name: '删除患者' }
    ]
  },
  {
    id: 'health',
    name: '健康档案',
    children: [
      { id: 'health:view', name: '查看档案' },
      { id: 'health:create', name: '新增档案' },
      { id: 'health:edit', name: '编辑档案' }
    ]
  },
  {
    id: 'system',
    name: '系统管理',
    children: [
      { id: 'system:user', name: '用户管理' },
      { id: 'system:role', name: '角色管理' },
      { id: 'system:param', name: '参数配置' }
    ]
  }
])

const checkedPermissions = ref<string[]>([])

const userRules: FormRules = {
  username: [{ required: true, message: t('settings.usernameRequired'), trigger: 'blur' }],
  email: [
    { required: true, message: t('settings.emailRequired'), trigger: 'blur' },
    { type: 'email', message: t('auth.emailFormatError'), trigger: 'blur' }
  ],
  password: [{ required: true, message: t('auth.passwordRequired'), trigger: 'blur' }],
  role: [{ required: true, message: t('settings.roleRequired'), trigger: 'change' }]
}

const roleRules: FormRules = {
  name: [{ required: true, message: t('settings.roleNameRequired'), trigger: 'blur' }],
  code: [{ required: true, message: t('settings.roleCodeRequired'), trigger: 'blur' }]
}

const filteredUsers = computed(() => {
  if (!userSearchKeyword.value) return users.value
  const keyword = userSearchKeyword.value.toLowerCase()
  return users.value.filter(u =>
    u.username.toLowerCase().includes(keyword) ||
    u.email.toLowerCase().includes(keyword)
  )
})

function getRoleTagType(role: string): string {
  const types: Record<string, string> = {
    'ADMIN': 'danger',
    'DOCTOR': 'primary',
    'NURSE': 'success'
  }
  return types[role] || 'info'
}

function getRoleLabel(role: string): string {
  const labels: Record<string, string> = {
    'ADMIN': '系统管理员',
    'DOCTOR': '医生',
    'NURSE': '护士'
  }
  return labels[role] || role
}

function handleAddUser() {
  isEditUser.value = false
  userForm.id = 0
  userForm.username = ''
  userForm.email = ''
  userForm.password = ''
  userForm.role = ''
  userForm.isActive = true
  userDialogVisible.value = true
}

function handleEditUser(row: User) {
  isEditUser.value = true
  userForm.id = row.id
  userForm.username = row.username
  userForm.email = row.email
  userForm.role = row.role
  userForm.isActive = row.isActive
  userDialogVisible.value = true
}

async function handleDeleteUser(row: User) {
  try {
    await ElMessageBox.confirm(t('settings.deleteUserConfirm'), t('common.confirmDelete'), { type: 'warning' })
    users.value = users.value.filter(u => u.id !== row.id)
    ElMessage.success(t('common.deleteSuccess'))
  } catch (error) {
    // cancelled
  }
}

async function handleUserStatusChange(row: User) {
  ElMessage.success(t('common.updateSuccess'))
}

async function handleSubmitUser() {
  if (!userFormRef.value) return

  await userFormRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (isEditUser.value) {
        const index = users.value.findIndex(u => u.id === userForm.id)
        if (index > -1) {
          users.value[index] = { ...users.value[index], ...userForm }
        }
      } else {
        users.value.push({
          id: Date.now(),
          username: userForm.username,
          email: userForm.email,
          role: userForm.role,
          isActive: userForm.isActive,
          createdAt: new Date().toISOString().replace('T', ' ').slice(0, 19)
        })
      }
      ElMessage.success(t('common.success'))
      userDialogVisible.value = false
    } finally {
      submitLoading.value = false
    }
  })
}

function handleAddRole() {
  isEditRole.value = false
  roleForm.id = 0
  roleForm.name = ''
  roleForm.code = ''
  roleForm.description = ''
  roleDialogVisible.value = true
}

function handleEditRole(row: Role) {
  isEditRole.value = true
  roleForm.id = row.id
  roleForm.name = row.name
  roleForm.code = row.code
  roleForm.description = row.description
  roleDialogVisible.value = true
}

function handleConfigPermissions(row: Role) {
  currentRoleId.value = row.id
  checkedPermissions.value = ['patient:view', 'health:view']
  permissionDialogVisible.value = true
}

async function handleSubmitRole() {
  if (!roleFormRef.value) return

  await roleFormRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (isEditRole.value) {
        const index = roles.value.findIndex(r => r.id === roleForm.id)
        if (index > -1) {
          roles.value[index] = { ...roles.value[index], ...roleForm }
        }
      } else {
        roles.value.push({
          id: Date.now(),
          name: roleForm.name,
          code: roleForm.code,
          description: roleForm.description,
          userCount: 0
        })
      }
      ElMessage.success(t('common.success'))
      roleDialogVisible.value = false
    } finally {
      submitLoading.value = false
    }
  })
}

async function handleSubmitPermissions() {
  submitLoading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success(t('common.success'))
    permissionDialogVisible.value = false
  } finally {
    submitLoading.value = false
  }
}

function handleAddParam() {
  ElMessage.info(t('common.success'))
}

function handleEditParam(row: SystemParam) {
  ElMessageBox.prompt(t('settings.paramValue'), t('common.edit'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    inputValue: row.paramValue
  }).then(({ value }) => {
    row.paramValue = value
    row.updatedAt = new Date().toISOString().replace('T', ' ').slice(0, 19)
    ElMessage.success(t('common.updateSuccess'))
  }).catch(() => {})
}
</script>

<style scoped lang="scss">
.system-settings {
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

.settings-tabs {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.tab-content {
  padding-top: 20px;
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

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
