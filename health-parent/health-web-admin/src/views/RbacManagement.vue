<template>
  <PageContainer>
    <PageHeader title="权限管理" subtitle="角色与权限配置" />
    
    <el-tabs v-model="activeTab" class="mb-4">
      <el-tab-pane label="角色管理" name="roles">
        <el-card>
          <template #header>
            <div class="flex justify-between items-center">
              <span>角色列表</span>
              <el-button type="primary" @click="showRoleDialog()">
                <el-icon><Plus /></el-icon>
                新增角色
              </el-button>
            </div>
          </template>
          
          <el-table :data="roles" v-loading="loadingRoles">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="角色名称" width="150" />
            <el-table-column prop="code" label="角色编码" width="120" />
            <el-table-column prop="description" label="描述" />
            <el-table-column prop="is_enabled" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.is_enabled ? 'success' : 'danger'">
                  {{ row.is_enabled ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="权限数量" width="100">
              <template #default="{ row }">
                {{ row.permissions?.length || 0 }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" @click="showRoleDialog(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteRole(row)" :disabled="row.code === 'ADMIN'">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="权限管理" name="permissions">
        <el-card>
          <template #header>
            <div class="flex justify-between items-center">
              <span>权限列表</span>
              <el-button type="primary" @click="showPermissionDialog()">
                <el-icon><Plus /></el-icon>
                新增权限
              </el-button>
            </div>
          </template>
          
          <el-table :data="permissions" v-loading="loadingPermissions">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="权限名称" width="150" />
            <el-table-column prop="code" label="权限编码" width="180" />
            <el-table-column prop="resource_type" label="资源类型" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.resource_type" size="small">{{ row.resource_type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="resource_path" label="资源路径" />
            <el-table-column prop="description" label="描述" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" @click="showPermissionDialog(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deletePermission(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="用户授权" name="users">
        <el-card>
          <el-form :inline="true" class="mb-4">
            <el-form-item label="用户ID">
              <el-input v-model="searchUserId" placeholder="输入用户ID" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadUserPermissions">查询</el-button>
            </el-form-item>
          </el-form>
          
          <div v-if="userPermissions" class="mb-4">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="用户ID">{{ userPermissions.user_id }}</el-descriptions-item>
              <el-descriptions-item label="用户名">{{ userPermissions.username }}</el-descriptions-item>
              <el-descriptions-item label="角色">
                <el-tag v-for="role in userPermissions.roles" :key="role" class="mr-1">{{ role }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="权限数量">{{ userPermissions.permissions.length }}</el-descriptions-item>
            </el-descriptions>
            
            <div class="mt-4">
              <h4 class="mb-2">分配角色</h4>
              <el-checkbox-group v-model="selectedRoleIds">
                <el-checkbox v-for="role in roles" :key="role.id" :label="role.id" :disabled="!role.is_enabled">
                  {{ role.name }} ({{ role.code }})
                </el-checkbox>
              </el-checkbox-group>
              <el-button type="primary" class="mt-2" @click="saveUserRoles">保存角色</el-button>
            </div>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="roleDialogVisible" :title="editingRole ? '编辑角色' : '新增角色'" width="600px">
      <el-form :model="roleForm" label-width="100px">
        <el-form-item label="角色名称" required>
          <el-input v-model="roleForm.name" />
        </el-form-item>
        <el-form-item label="角色编码" required>
          <el-input v-model="roleForm.code" :disabled="!!editingRole" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roleForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="roleForm.is_enabled" />
        </el-form-item>
        <el-form-item label="权限">
          <el-checkbox-group v-model="roleForm.permission_ids">
            <el-checkbox v-for="perm in permissions" :key="perm.id" :label="perm.id">
              {{ perm.name }} ({{ perm.code }})
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRole">保存</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="permissionDialogVisible" :title="editingPermission ? '编辑权限' : '新增权限'" width="500px">
      <el-form :model="permissionForm" label-width="100px">
        <el-form-item label="权限名称" required>
          <el-input v-model="permissionForm.name" />
        </el-form-item>
        <el-form-item label="权限编码" required>
          <el-input v-model="permissionForm.code" :disabled="!!editingPermission" placeholder="如: user:read" />
        </el-form-item>
        <el-form-item label="资源类型">
          <el-select v-model="permissionForm.resource_type" clearable>
            <el-option label="菜单" value="menu" />
            <el-option label="按钮" value="button" />
            <el-option label="API" value="api" />
          </el-select>
        </el-form-item>
        <el-form-item label="资源路径">
          <el-input v-model="permissionForm.resource_path" placeholder="如: /api/users/**" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="permissionForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="permissionForm.sort_order" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePermission">保存</el-button>
      </template>
    </el-dialog>
  </PageContainer>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { PageContainer, PageHeader } from '@/components'
import { rbacApi, type Role, type Permission, type UserPermissions } from '@/api/rbac'

const activeTab = ref('roles')
const roles = ref<Role[]>([])
const permissions = ref<Permission[]>([])
const loadingRoles = ref(false)
const loadingPermissions = ref(false)

const roleDialogVisible = ref(false)
const permissionDialogVisible = ref(false)
const editingRole = ref<Role | null>(null)
const editingPermission = ref<Permission | null>(null)

const roleForm = ref({
  name: '',
  code: '',
  description: '',
  is_enabled: true,
  permission_ids: [] as number[]
})

const permissionForm = ref({
  name: '',
  code: '',
  resource_type: '',
  resource_path: '',
  description: '',
  sort_order: 0
})

const searchUserId = ref('')
const userPermissions = ref<UserPermissions | null>(null)
const selectedRoleIds = ref<number[]>([])

const loadRoles = async () => {
  loadingRoles.value = true
  try {
    roles.value = await rbacApi.getRoles()
  } finally {
    loadingRoles.value = false
  }
}

const loadPermissions = async () => {
  loadingPermissions.value = true
  try {
    permissions.value = await rbacApi.getPermissions()
  } finally {
    loadingPermissions.value = false
  }
}

const showRoleDialog = (role?: Role) => {
  editingRole.value = role || null
  if (role) {
    roleForm.value = {
      name: role.name,
      code: role.code,
      description: role.description || '',
      is_enabled: role.is_enabled,
      permission_ids: role.permissions?.map(p => p.id) || []
    }
  } else {
    roleForm.value = {
      name: '',
      code: '',
      description: '',
      is_enabled: true,
      permission_ids: []
    }
  }
  roleDialogVisible.value = true
}

const saveRole = async () => {
  try {
    if (editingRole.value) {
      await rbacApi.updateRole(editingRole.value.id, roleForm.value)
    } else {
      await rbacApi.createRole(roleForm.value)
    }
    ElMessage.success('保存成功')
    roleDialogVisible.value = false
    loadRoles()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '保存失败')
  }
}

const deleteRole = async (role: Role) => {
  await ElMessageBox.confirm(`确定要删除角色 "${role.name}" 吗？`, '确认删除')
  try {
    await rbacApi.deleteRole(role.id)
    ElMessage.success('删除成功')
    loadRoles()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '删除失败')
  }
}

const showPermissionDialog = (permission?: Permission) => {
  editingPermission.value = permission || null
  if (permission) {
    permissionForm.value = {
      name: permission.name,
      code: permission.code,
      resource_type: permission.resource_type || '',
      resource_path: permission.resource_path || '',
      description: permission.description || '',
      sort_order: permission.sort_order
    }
  } else {
    permissionForm.value = {
      name: '',
      code: '',
      resource_type: '',
      resource_path: '',
      description: '',
      sort_order: 0
    }
  }
  permissionDialogVisible.value = true
}

const savePermission = async () => {
  try {
    if (editingPermission.value) {
      await rbacApi.updatePermission(editingPermission.value.id, permissionForm.value)
    } else {
      await rbacApi.createPermission(permissionForm.value)
    }
    ElMessage.success('保存成功')
    permissionDialogVisible.value = false
    loadPermissions()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '保存失败')
  }
}

const deletePermission = async (permission: Permission) => {
  await ElMessageBox.confirm(`确定要删除权限 "${permission.name}" 吗？`, '确认删除')
  try {
    await rbacApi.deletePermission(permission.id)
    ElMessage.success('删除成功')
    loadPermissions()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '删除失败')
  }
}

const loadUserPermissions = async () => {
  if (!searchUserId.value) {
    ElMessage.warning('请输入用户ID')
    return
  }
  try {
    userPermissions.value = await rbacApi.getUserPermissions(Number(searchUserId.value))
    selectedRoleIds.value = roles.value
      .filter(r => userPermissions.value?.roles.includes(r.code))
      .map(r => r.id)
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '查询失败')
  }
}

const saveUserRoles = async () => {
  if (!userPermissions.value) return
  try {
    await rbacApi.assignUserRoles(userPermissions.value.user_id, selectedRoleIds.value)
    ElMessage.success('保存成功')
    loadUserPermissions()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || '保存失败')
  }
}

onMounted(() => {
  loadRoles()
  loadPermissions()
})
</script>

<style scoped>
.flex {
  display: flex;
}
.justify-between {
  justify-content: space-between;
}
.items-center {
  align-items: center;
}
.mb-2 {
  margin-bottom: 0.5rem;
}
.mb-4 {
  margin-bottom: 1rem;
}
.mt-2 {
  margin-top: 0.5rem;
}
.mt-4 {
  margin-top: 1rem;
}
.mr-1 {
  margin-right: 0.25rem;
}
</style>
