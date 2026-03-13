/**
 * 集成测试配置
 * Integration Test Configuration
 */

export const API_BASE_URL = process.env.API_BASE_URL || 'http://localhost:8080'
export const TEST_TIMEOUT = 30000

export interface TestUser {
  username: string
  password: string
  token?: string
}

export const testUsers: Record<string, TestUser> = {
  admin: {
    username: 'admin',
    password: 'admin123'
  },
  doctor: {
    username: 'doctor',
    password: 'doctor123'
  },
  nurse: {
    username: 'nurse',
    password: 'nurse123'
  }
}

/**
 * 获取测试用户Token
 */
export async function getAuthToken(userType: string = 'admin'): Promise<string> {
  const user = testUsers[userType]
  
  try {
    const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        username: user.username,
        password: user.password
      })
    })

    if (!response.ok) {
      throw new Error(`认证失败: ${response.status}`)
    }

    const data = await response.json()
    return data.data?.token || data.token || 'mock-token'
  } catch (error) {
    console.error('获取Token失败:', error)
    // 返回模拟token用于测试
    return 'mock-test-token'
  }
}

/**
 * 创建测试请求头
 */
export function createAuthHeaders(token: string): Record<string, string> {
  return {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
}

/**
 * 等待服务启动
 */
export async function waitForService(url: string, maxRetries: number = 10): Promise<boolean> {
  for (let i = 0; i < maxRetries; i++) {
    try {
      const response = await fetch(url, { method: 'GET' })
      if (response.ok || response.status === 401) {
        return true
      }
    } catch (error) {
      console.log(`服务未就绪，重试 ${i + 1}/${maxRetries}`)
      await new Promise(resolve => setTimeout(resolve, 1000))
    }
  }
  return false
}
