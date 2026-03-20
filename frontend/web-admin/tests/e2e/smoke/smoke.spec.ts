import { test, expect } from '@playwright/test'

/**
 * 冒烟测试 - 验证应用基本功能
 */
test.describe('冒烟测试', () => {
  test('应用启动测试', async ({ page }) => {
    await page.goto('/')
    
    // 检查页面加载
    await expect(page).toHaveTitle(/健康管理系统/)
  })

  test('登录页面可访问', async ({ page }) => {
    await page.goto('/login')
    
    // 检查登录表单元素
    await expect(page.locator('input[type="text"]').first()).toBeVisible()
    await expect(page.locator('input[type="password"]').first()).toBeVisible()
  })

  test('注册页面可访问', async ({ page }) => {
    await page.goto('/register')
    
    // 检查注册表单元素
    await expect(page.locator('input[type="text"]').first()).toBeVisible()
  })
})
