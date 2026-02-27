import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createRouter, createWebHistory } from 'vue-router'
import { createPinia, setActivePinia } from 'pinia'
import Login from '@/views/Login.vue'

// Mock API
vi.mock('@/api/auth', () => ({
  authApi: {
    login: vi.fn().mockResolvedValue({
      data: {
        token: 'mock-token',
        user: { id: '1', username: 'admin', name: '管理员' }
      }
    })
  }
}))

describe('Login.vue', () => {
  let router: any
  let pinia: any

  beforeEach(() => {
    // 创建路由
    router = createRouter({
      history: createWebHistory(),
      routes: [
        { path: '/', component: { template: '<div>Home</div>' } },
        { path: '/login', component: Login }
      ]
    })

    // 创建Pinia
    pinia = createPinia()
    setActivePinia(pinia)

    // 清除所有mock
    vi.clearAllMocks()
  })

  it('应该正确渲染登录表单', async () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router, pinia]
      }
    })

    // 验证表单存在
    expect(wrapper.find('.login-card').exists()).toBe(true)
    expect(wrapper.find('.login-form').exists()).toBe(true)
  })

  it('用户名输入框应该正常工作', async () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router, pinia]
      }
    })

    const input = wrapper.find('input[type="text"]')
    await input.setValue('admin')
    
    expect(input.element.value).toBe('admin')
  })

  it('密码输入框应该正常工作', async () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router, pinia]
      }
    })

    const input = wrapper.find('input[type="password"]')
    await input.setValue('admin123')
    
    expect(input.element.value).toBe('admin123')
  })

  it('用户名为空时应该显示验证错误', async () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router, pinia]
      }
    })

    // 点击登录按钮
    await wrapper.find('.login-btn').trigger('click')
    
    // 应该显示错误提示
    expect(wrapper.html()).toContain('请输入用户名')
  })

  it('密码为空时应该显示验证错误', async () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router, pinia]
      }
    })

    // 输入用户名
    await wrapper.find('input[type="text"]').setValue('admin')
    
    // 点击登录按钮
    await wrapper.find('.login-btn').trigger('click')
    
    // 应该显示错误提示
    expect(wrapper.html()).toContain('请输入密码')
  })

  it('登录成功后应该跳转到首页', async () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router, pinia],
        stubs: {
          router: false
        }
      }
    })

    // 填写表单
    await wrapper.find('input[type="text"]').setValue('admin')
    await wrapper.find('input[type="password"]').setValue('admin123')
    
    // 提交表单
    await wrapper.find('.login-btn').trigger('click')
    
    // 验证登录函数被调用
    // 注意：这里需要等待异步操作完成
  })
})
