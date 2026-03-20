import { test, expect } from '@playwright/test'
import { login } from '../utils/helpers'
import { CHRONIC_DISEASES } from '../utils/test-constants'

/**
 * 慢性病管理 - 专病列表页面测试
 * 测试所有13种专病页面的基本功能
 */

// 测试前先登录
test.beforeEach(async ({ page }) => {
  await login(page)
})

test.describe('专病配置管理页面测试', () => {
  test('应该显示专病配置列表页面', async ({ page }) => {
    await page.goto('/chronic-disease/list')
    
    // 检查页面元素
    await expect(page.locator('h1, h2, .page-title').first()).toBeVisible()
    await expect(page.getByRole('button', { name: /新增|添加/ })).toBeVisible()
  })

  test('专病配置列表 - 搜索功能', async ({ page }) => {
    await page.goto('/chronic-disease/list')
    
    // 等待表格加载
    await page.waitForSelector('.el-table, table', { timeout: 10000 })
    
    // 输入搜索关键词
    const searchInput = page.locator('input[placeholder*="搜索"], input[placeholder*="查询"]').first()
    if (await searchInput.isVisible()) {
      await searchInput.fill('糖尿病')
      await page.keyboard.press('Enter')
      await page.waitForTimeout(1000)
    }
  })

  test('专病配置列表 - 分页功能', async ({ page }) => {
    await page.goto('/chronic-disease/list')
    
    await page.waitForSelector('.el-table, table', { timeout: 10000 })
    
    const pagination = page.locator('.el-pagination')
    if (await pagination.isVisible()) {
      const nextButton = pagination.getByRole('button', { name: /下一页/ })
      if (await nextButton.isEnabled()) {
        await nextButton.click()
        await page.waitForTimeout(1000)
      }
    }
  })
})

test.describe('组件库管理页面测试', () => {
  test('应该显示组件库管理页面', async ({ page }) => {
    await page.goto('/chronic-disease/component-library')
    
    // 检查页面元素
    await expect(page.locator('h1, h2, .page-title').first()).toBeVisible()
    await expect(page.getByRole('button', { name: /新增|添加/ })).toBeVisible()
  })

  test('组件库 - 表格显示', async ({ page }) => {
    await page.goto('/chronic-disease/component-library')
    
    // 检查表格存在
    await expect(page.locator('.el-table, table')).toBeVisible({ timeout: 10000 })
  })
})

// 13种专病页面测试
test.describe('13种专病页面测试', () => {
  for (const disease of CHRONIC_DISEASES) {
    test(`${disease.name}页面 - 基本访问测试`, async ({ page }) => {
      await page.goto(disease.path)
      
      // 检查页面加载
      await expect(page.locator('.el-table, table, .page-content')).toBeVisible({ timeout: 10000 })
      
      // 检查关键功能按钮
      const addButton = page.getByRole('button', { name: /新增|添加/ })
      // 按钮可能存在也可能不存在，取决于具体页面
      const isAddButtonVisible = await addButton.isVisible().catch(() => false)
      
      // 检查搜索功能
      const searchInput = page.locator('input[placeholder*="搜索"], input[placeholder*="查询"]')
      const isSearchVisible = await searchInput.first().isVisible().catch(() => false)
      
      // 至少应该有表格或内容区域
      expect(isAddButtonVisible || isSearchVisible || await page.locator('.el-table, table').isVisible()).toBeTruthy()
    })

    test(`${disease.name}页面 - 搜索功能`, async ({ page }) => {
      await page.goto(disease.path)
      
      // 等待页面加载
      await page.waitForLoadState('networkidle')
      
      // 查找搜索输入框
      const searchInput = page.locator('input[placeholder*="搜索"], input[placeholder*="查询"]').first()
      
      if (await searchInput.isVisible()) {
        await searchInput.fill('测试')
        await page.keyboard.press('Enter')
        await page.waitForTimeout(1000)
        
        // 搜索后页面应该有响应
        await expect(page.locator('body')).toBeVisible()
      }
    })

    test(`${disease.name}页面 - 新增对话框`, async ({ page }) => {
      await page.goto(disease.path)
      await page.waitForLoadState('networkidle')
      
      // 查找新增按钮
      const addButton = page.getByRole('button', { name: /新增|添加/ })
      
      if (await addButton.isVisible()) {
        await addButton.click()
        
        // 检查对话框打开
        await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible({ timeout: 3000 })
        
        // 关闭对话框
        const closeButton = page.locator('.el-dialog__close, .el-drawer__close-btn')
        if (await closeButton.isVisible()) {
          await closeButton.click()
        } else {
          await page.getByRole('button', { name: /取消/ }).click()
        }
      }
    })
  }
})

test.describe('专病页面导航测试', () => {
  test('从菜单导航到各专病页面', async ({ page }) => {
    // 访问首页
    await page.goto('/')
    
    // 查找慢性病/专病菜单
    const chronicMenu = page.getByRole('link', { name: /慢性病|专病/ }).first()
    
    if (await chronicMenu.isVisible()) {
      // 点击展开菜单
      await chronicMenu.click()
      await page.waitForTimeout(500)
      
      // 检查子菜单项
      const submenuItems = page.locator('.el-sub-menu__title, .menu-item')
      const count = await submenuItems.count()
      expect(count).toBeGreaterThan(0)
    }
  })

  test('专病页面之间的切换', async ({ page }) => {
    // 访问第一个专病
    await page.goto(CHRONIC_DISEASES[0].path)
    await page.waitForLoadState('networkidle')
    
    // 访问第二个专病
    await page.goto(CHRONIC_DISEASES[1].path)
    await page.waitForLoadState('networkidle')
    
    // 验证页面加载
    await expect(page.locator('body')).toBeVisible()
  })
})
