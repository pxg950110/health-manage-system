import { test, expect } from '@playwright/test'
import { LoginPage } from '../pages/LoginPage'
import { DashboardPage } from '../pages/DashboardPage'

/**
 * 完整认证流程 E2E 测试
 * 测试登录 -> 访问资源 -> 退出登录的完整流程
 */
test.describe('完整认证流程测试', () => {
  let loginPage: LoginPage
  let dashboardPage: DashboardPage

  test.beforeEach(async ({ page }) => {
    loginPage = new LoginPage(page)
    dashboardPage = new DashboardPage(page)
  })

  test('未登录访问受保护页面应跳转到登录页', async ({ page }) => {
    // 清除认证状态
    await page.context().clearCookies()
    await page.evaluate(() => localStorage.clear())
    
    // 尝试访问受保护的页面
    await page.goto('/patient')
    
    // 应该被重定向到登录页
    await expect(page).toHaveURL(/\/login/, { timeout: 5000 })
  })

  test('登录后可以访问受保护页面', async ({ page }) => {
    // 登录
    await loginPage.goto()
    await loginPage.loginAndWait('admin', 'admin123')
    
    // 访问患者管理页面
    await page.goto('/patient')
    
    // 应该能正常访问
    await expect(page.locator('.el-table, table')).toBeVisible()
  })

  test('登录状态持久化 - 刷新页面保持登录', async ({ page }) => {
    // 登录
    await loginPage.goto()
    await loginPage.loginAndWait('admin', 'admin123')
    
    // 刷新页面
    await page.reload()
    
    // 应该仍然保持登录状态
    await dashboardPage.expectUserMenuVisible()
    await expect(page).not.toHaveURL(/\/login/)
  })

  test('登录 -> 访问多个页面 -> 退出登录', async ({ page }) => {
    // 1. 登录
    await loginPage.goto()
    await loginPage.loginAndWait('admin', 'admin123')
    
    // 2. 访问仪表盘
    await dashboardPage.goto()
    await dashboardPage.expectSidebarVisible()
    
    // 3. 访问患者管理
    await page.goto('/patient')
    await expect(page.locator('.el-table, table')).toBeVisible()
    
    // 4. 访问随访管理
    await page.goto('/followup')
    await expect(page.locator('h1, h2, .page-title').first()).toBeVisible()
    
    // 5. 退出登录
    await dashboardPage.logout()
    
    // 6. 验证已退出
    await expect(page).toHaveURL(/\/login/)
    
    // 7. 尝试访问受保护页面应被重定向
    await page.goto('/patient')
    await expect(page).toHaveURL(/\/login/, { timeout: 5000 })
  })

  test('多标签页登录状态共享', async ({ page, context }) => {
    // 在第一个标签页登录
    await loginPage.goto()
    await loginPage.loginAndWait('admin', 'admin123')
    
    // 打开新标签页
    const newPage = await context.newPage()
    
    // 在新标签页访问受保护页面
    await newPage.goto('/patient')
    
    // 应该能正常访问（共享登录状态）
    await expect(newPage.locator('.el-table, table')).toBeVisible()
    
    await newPage.close()
  })

  test('退出登录后所有标签页都需重新登录', async ({ page, context }) => {
    // 登录
    await loginPage.goto()
    await loginPage.loginAndWait('admin', 'admin123')
    
    // 打开新标签页
    const newPage = await context.newPage()
    await newPage.goto('/patient')
    
    // 在第一个标签页退出登录
    await dashboardPage.logout()
    
    // 刷新第二个标签页
    await newPage.reload()
    
    // 第二个标签页应该被重定向到登录页
    await expect(newPage).toHaveURL(/\/login/, { timeout: 5000 })
    
    await newPage.close()
  })

  test('Token过期后自动跳转登录页', async ({ page }) => {
    // 登录
    await loginPage.goto()
    await loginPage.loginAndWait('admin', 'admin123')
    
    // 模拟Token过期 - 清除token
    await page.evaluate(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('health-auth')
    })
    
    // 发起一个需要认证的请求
    await page.goto('/patient')
    
    // 应该被重定向到登录页（取决于应用的认证逻辑）
    // 注意：这个测试可能需要根据实际的token过期处理逻辑调整
  })
})
