import { test, expect } from '@playwright/test'

/**
 * 登录页面 E2E 测试
 * 测试用户认证流程
 */
test.describe('登录功能测试', () => {
  test.beforeEach(async ({ page }) => {
    // 导航到登录页面
    await page.goto('/login')
  })

  test('应该显示登录表单', async ({ page }) => {
    // 检查页面标题
    await expect(page).toHaveTitle(/健康管理系统/)
    
    // 检查关键元素存在
    await expect(page.locator('input[type="text"]').first()).toBeVisible()
    await expect(page.locator('input[type="password"]').first()).toBeVisible()
    await expect(page.getByRole('button', { name: /登录|登 录/ })).toBeVisible()
  })

  test('登录失败 - 空表单提交', async ({ page }) => {
    // 点击登录按钮
    await page.getByRole('button', { name: /登录|登 录/ }).click()
    
    // 应该显示验证错误
    await expect(page.locator('.el-form-item__error, .error-message')).toBeVisible()
  })

  test('登录失败 - 错误的凭据', async ({ page }) => {
    // 填写错误的用户名和密码
    await page.locator('input[type="text"]').first().fill('wronguser')
    await page.locator('input[type="password"]').first().fill('wrongpass')
    
    // 点击登录
    await page.getByRole('button', { name: /登录|登 录/ }).click()
    
    // 应该显示错误消息
    await expect(page.locator('.el-message--error, .error-toast')).toBeVisible({ timeout: 5000 })
  })

  test('登录成功 - 管理员账户', async ({ page }) => {
    // 使用测试账号登录
    await page.locator('input[type="text"]').first().fill('admin')
    await page.locator('input[type="password"]').first().fill('admin123')
    
    // 点击登录
    await page.getByRole('button', { name: /登录|登 录/ }).click()
    
    // 等待跳转到首页
    await expect(page).toHaveURL(/\/(dashboard|home|patients)/, { timeout: 10000 })
    
    // 检查用户信息显示
    await expect(page.locator('.user-info, .el-dropdown-link')).toBeVisible()
  })

  test('记住密码功能', async ({ page, context }) => {
    // 勾选记住密码
    await page.locator('input[type="text"]').first().fill('admin')
    await page.locator('input[type="password"]').first().fill('admin123')
    await page.locator('text=记住密码').click()
    
    // 登录
    await page.getByRole('button', { name: /登录|登 录/ }).click()
    await expect(page).toHaveURL(/\/(dashboard|home|patients)/, { timeout: 10000 })
    
    // 检查localStorage是否保存了相关信息
    const storage = await context.storageState()
    expect(storage.cookies.length).toBeGreaterThan(0)
  })

  test('退出登录', async ({ page }) => {
    // 先登录
    await page.locator('input[type="text"]').first().fill('admin')
    await page.locator('input[type="password"]').first().fill('admin123')
    await page.getByRole('button', { name: /登录|登 录/ }).click()
    await expect(page).toHaveURL(/\/(dashboard|home|patients)/, { timeout: 10000 })
    
    // 点击退出按钮
    await page.locator('.user-info, .el-dropdown-link').click()
    await page.getByRole('menuitem', { name: /退出|注销/ }).click()
    
    // 应该返回登录页
    await expect(page).toHaveURL(/\/login/, { timeout: 5000 })
  })
})
