import client from './client'

export interface Permission {
  id: number
  name: string
  code: string
  resource_type: string | null
  resource_path: string | null
  description: string | null
  parent_id: number | null
  sort_order: number
  created_at: string
  updated_at: string | null
}

export interface Role {
  id: number
  name: string
  code: string
  description: string | null
  is_enabled: boolean
  created_at: string
  updated_at: string | null
  permissions: Permission[]
}

export interface UserPermissions {
  user_id: number
  username: string
  roles: string[]
  permissions: string[]
}

export const rbacApi = {
  async getPermissions(): Promise<Permission[]> {
    const response = await client.get('/rbac/permissions')
    return response.data
  },

  async createPermission(data: Partial<Permission>): Promise<Permission> {
    const response = await client.post('/rbac/permissions', data)
    return response.data
  },

  async updatePermission(id: number, data: Partial<Permission>): Promise<Permission> {
    const response = await client.put(`/rbac/permissions/${id}`, data)
    return response.data
  },

  async deletePermission(id: number): Promise<void> {
    await client.delete(`/rbac/permissions/${id}`)
  },

  async getRoles(): Promise<Role[]> {
    const response = await client.get('/rbac/roles')
    return response.data
  },

  async createRole(data: { name: string; code: string; description?: string; permission_ids?: number[] }): Promise<Role> {
    const response = await client.post('/rbac/roles', data)
    return response.data
  },

  async updateRole(id: number, data: Partial<Role> & { permission_ids?: number[] }): Promise<Role> {
    const response = await client.put(`/rbac/roles/${id}`, data)
    return response.data
  },

  async deleteRole(id: number): Promise<void> {
    await client.delete(`/rbac/roles/${id}`)
  },

  async assignUserRoles(userId: number, roleIds: number[]): Promise<UserPermissions> {
    const response = await client.post(`/rbac/users/${userId}/roles`, { role_ids: roleIds })
    return response.data
  },

  async getUserPermissions(userId: number): Promise<UserPermissions> {
    const response = await client.get(`/rbac/users/${userId}/permissions`)
    return response.data
  },

  async getMyPermissions(): Promise<UserPermissions> {
    const response = await client.get('/rbac/me/permissions')
    return response.data
  }
}
