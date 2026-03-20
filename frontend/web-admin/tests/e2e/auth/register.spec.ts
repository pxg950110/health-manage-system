import { test, expect } from '@playwright/test'
import { RegisterPage } from '../pages/RegisterPage'

/**
 * 用户注册 E2E 测试
 */
test.describe('用户注册功能测试', () => {
  let registerPage: RegisterPage

  test.beforeEach(async ({ page }) => {
    registerPage = new RegisterPage(page)
    await registerPage.goto()
  })

  test('应该显示注册表单', async ({ page }) => {
    // 检查页面标题
    await expect(page).toHaveTitle(/健康管理系统/)
    
    // 检查关键元素存在
    await expect(registerPage.usernameInput).toBeVisible()
    await expect(registerPage.passwordInput).toBeVisible()
    await expect(registerPage.registerButton).toBeVisible()
  })

  test('注册失败 - 空表单提交', async ({ page }) => {
    // 直接点击注册按钮
    await registerPage.submit()
    
    // 应该显示验证错误
    await expect(page.locator('.el-form-item__error')).toBeVisible()
  })

  test('注册失败 - 密码不匹配', async ({ page }) => {
    await registerPage.fillForm({
      username: 'testuser',
      password: 'password123',
      confirmPassword: 'password456'
    })
    
    await registerPage.submit()
    
    // 应该显示密码不匹配错误
    await expect(page.locator('.el-form-item__error, .el-message--error')).toBeVisible()
  })

  test('注册失败 - 用户名已存在', async ({ page }) => {
    // 使用已存在的用户名
    await registerPage.fillForm({
      username: 'admin',
      password: 'admin123',
      confirmPassword: 'admin123'
    })
    
    await registerPage.submit()
    
    // 应该显示错误消息
    await expect(page.locator('.el-message--error')).toBeVisible({ timeout: 5000 })
  })

  test('注册成功 - 新用户', async ({ page }) => {
    const timestamp = Date.now()
    
    await registerPage.fillForm({
      username: `testuser_${timestamp}`,
      password: 'Test123456!',
      confirmPassword: 'Test123456!',
      realName: '测试用户',
      phone: '13800138000'
    })
    
    await registerPage.submit()
    
    // 等待成功提示或跳转
    try {
      await expect(page.locator('.el-message--success')).toBeVisible({ timeout: 5000 })
    } catch {
      // 可能直接跳转到登录页
      await expect(page).toHaveURL(/\/login/, { timeout: 5000 })
    }
  })

  test('从注册页跳转到登录页', async ({ page }) => {
    await registerPage.goToLogin()
    await expect(page).toHaveURL(/\/login/)
  })
})
