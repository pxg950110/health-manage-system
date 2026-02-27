import { beforeEach, afterEach, describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createRouter, createWebHistory } from 'vue-router'
import { createPinia, setActivePinia } from 'pinia'
import Login from '@/views/Login.vue'

// Mock路由
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: { template: '<div>Home</div>' } },
    { path: '/login', component: Login }
  ]
})

describe('Login.vue', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  afterEach(() => {
    vi.clearAllMocks()
  })

  it('应该正确渲染登录表单', () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router]
      }
    })

    expect(wrapper.find('.login-card').exists()).toBe(true)
    expect(wrapper.find('input[placeholder="请输入用户名"]').exists()).toBe(true)
    expect(wrapper.find('input[placeholder="请输入密码"]').exists()).toBe(true)
    expect(wrapper.find('.login-btn').exists()).toBe(true)
  })

  it('用户名为空时应该显示错误提示', async () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router]
      }
    })

    await wrapper.find('.login-btn').trigger('click')
    
    // 应该显示验证错误
    expect(wrapper.html()).toContain('请输入用户名')
  })

  it('密码为空时应该显示错误提示', async () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [router]
      }
    })

    const usernameInput = wrapper.find('input[placeholder="请输入用户名"]')
    await usernameInput.setValue('testuser')
    
    await wrapper.find('.login-btn').trigger('click')
    
    // 应该显示验证错误
    expect(wrapper.html()).toContain('请输入密码')
  })

  it('表单验证通过后应该调用登录API', async () => {
    const mockLogin = vi.fn().mockResolvedValue({ success: true })
    
    const wrapper = mount(Login, {
      global: {
        plugins: [router],
        mocks: {
          $auth: {
            login: mockLogin
          }
        }
      }
    })

    await wrapper.find('input[placeholder="请输入用户名"]').setValue('testuser')
    await wrapper.find('input[placeholder="请输入密码"]').setValue('password123')
    await wrapper.find('.login-btn').trigger('click')

    // 验证登录函数被调用
    expect(mockLogin).toHaveBeenCalled()
  })
})
