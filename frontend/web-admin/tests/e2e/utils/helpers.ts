import { Page, BrowserContext } from '@playwright/test'

/**
 * 测试辅助工具
 * 提供常用的测试工具函数
 */

/**
 * 登录辅助函数
 */
export async function login(page: Page, username = 'admin', password = 'admin123') {
  await page.goto('/login')
  await page.locator('input[type="text"]').first().fill(username)
  await page.locator('input[type="password"]').first().fill(password)
  await page.getByRole('button', { name: /登录|登 录/ }).click()
  
  // 等待跳转完成
  await page.waitForURL(/\/(dashboard|home|patients)/, { timeout: 10000 })
}

/**
 * 退出登录
 */
export async function logout(page: Page) {
  await page.locator('.user-info, .el-dropdown-link').click()
  await page.getByRole('menuitem', { name: /退出|注销/ }).click()
  await page.waitForURL(/\/login/, { timeout: 5000 })
}

/**
 * 等待表格加载完成
 */
export async function waitForTable(page: Page) {
  await page.locator('.el-table, table').waitFor({ state: 'visible' })
  // 等待加载指示器消失
  await page.waitForSelector('.el-loading-mask', { state: 'hidden', timeout: 10000 }).catch(() => {})
}

/**
 * 填写表单
 */
export async function fillForm(page: Page, fields: Record<string, string>) {
  for (const [label, value] of Object.entries(fields)) {
    const input = page.locator(`input[placeholder*="${label}"], input[label*="${label}"]`).first()
    await input.fill(value)
  }
}

/**
 * 检查Toast消息
 */
export async function checkToast(page: Page, type: 'success' | 'error' | 'warning', timeout = 5000) {
  await page.locator(`.el-message--${type}`).waitFor({ state: 'visible', timeout })
}

/**
 * 等待API响应
 */
export async function waitForAPIResponse(page: Page, urlPattern: string | RegExp) {
  return page.waitForResponse(response => 
    response.url().match(urlPattern) !== null
  )
}

/**
 * Mock API响应
 */
export async function mockAPI(
  page: Page, 
  urlPattern: string | RegExp, 
  response: any,
  status = 200
) {
  await page.route(urlPattern, route => {
    route.fulfill({
      status,
      contentType: 'application/json',
      body: JSON.stringify(response)
    })
  })
}

/**
 * 截图对比辅助
 */
export async function takeScreenshot(page: Page, name: string) {
  await page.screenshot({ 
    path: `test-results/screenshots/${name}.png`,
    fullPage: true 
  })
}

/**
 * 清除测试数据
 */
export async function clearTestData(context: BrowserContext) {
  await context.clearCookies()
}

/**
 * 生成测试数据
 */
export function generateTestData() {
  const timestamp = Date.now()
  return {
    patientName: `测试患者${timestamp}`,
    phone: `138${timestamp.toString().slice(-8)}`,
    idCard: `110101${new Date().toISOString().slice(0, 10).replace(/-/g, '')}${Math.floor(Math.random() * 10000).toString().padStart(4, '0')}`
  }
}
