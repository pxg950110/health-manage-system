export interface User {
  id: string
  username: string
  name: string
  email?: string
  phone?: string
  avatar?: string
  roles?: string[]
  permissions?: string[]
  createdAt?: string
  updatedAt?: string
}

export interface LoginCredentials {
  username: string
  password: string
}

export interface LoginResponse {
  data: {
    token: string
    user: User
    expiresIn?: number
  }
}
