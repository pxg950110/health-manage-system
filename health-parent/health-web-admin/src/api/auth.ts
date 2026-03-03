import request from '@/utils/request'

// 登录
export function login(data: { username: string; password: string }) {
  return request({
    url: '/auth/login',
    method: 'POST',
    data
  })
}

// 登出
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'POST'
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/auth/user-info',
    method: 'GET'
  })
}
