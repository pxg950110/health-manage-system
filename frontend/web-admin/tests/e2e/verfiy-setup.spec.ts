import { test, expect } from '@playwright/test'

/**
 * 测试配置验证
 * 验证Playwright配置是否正确
 */

test.describe('Playwright配置验证', () => {
  test('baseURL配置正确', async ({ page }) => {
    // 测试baseURL是否配置正确
    await page.goto('/')
    const url = page.url()
    expect(url).toContain('localhost:3000')
  })

  test('页面加载正常', async ({ page }) => {
    await page.goto('/')
    
    // 检查页面基本元素
    const title = await page.title()
    expect(title).toBeTruthy()
  })

  test('浏览器上下文配置正确', async ({ page }) => {
    // 检查viewport配置
    const viewport = page.viewportSize()
    expect(viewport).toBeTruthy()
    expect(viewport?.width).toBe(1280)
    expect(viewport?.height).toBe(720)
  })
})
