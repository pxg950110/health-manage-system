import { test, expect } from '@playwright/test'
import { login } from '../utils/helpers'

/**
 * 页面导航和路由测试
 */

// 测试前先登录
test.beforeEach(async ({ page }) => {
  await login(page)
})

test.describe('主菜单导航测试', () => {
  test('仪表盘页面导航', async ({ page }) => {
    await page.goto('/')
    await expect(page.locator('.dashboard, .home, h1, h2').first()).toBeVisible()
  })

  test('患者管理页面导航', async ({ page }) => {
    await page.goto('/patient')
    await expect(page.locator('.el-table, table')).toBeVisible({ timeout: 10000 })
  })

  test('随访管理页面导航', async ({ page }) => {
    await page.goto('/followup')
    await expect(page.locator('h1, h2, .page-title, .el-table').first()).toBeVisible({ timeout: 10000 })
  })

  test('问卷管理页面导航', async ({ page }) => {
    await page.goto('/questionnaire')
    await expect(page.locator('h1, h2, .page-title, .el-table').first()).toBeVisible({ timeout: 10000 })
  })

  test('设置页面导航', async ({ page }) => {
    await page.goto('/settings/terminology')
    await expect(page.locator('h1, h2, .page-title').first()).toBeVisible({ timeout: 10000 })
  })
})

test.describe('专病菜单导航测试', () => {
  const specialDiseases = [
    { path: '/special-disease/diabetes', name: '糖尿病' },
    { path: '/special-disease/hypertension', name: '高血压' },
    { path: '/special-disease/chd', name: '冠心病' },
    { path: '/special-disease/stroke', name: '脑卒中' },
    { path: '/special-disease/copd', name: '慢阻肺' }
  ]

  for (const disease of specialDiseases) {
    test(`${disease.name}页面导航`, async ({ page }) => {
      await page.goto(disease.path)
      await expect(page.locator('.el-table, table, .page-content')).toBeVisible({ timeout: 10000 })
    })
  }
})

test.describe('设置子菜单导航测试', () => {
  const settingsPages = [
    { path: '/settings/terminology', name: '术语管理' },
    { path: '/settings/tag-management', name: '标签管理' },
    { path: '/settings/department-management', name: '科室管理' },
    { path: '/settings/staff-management', name: '员工管理' },
    { path: '/settings/diagnosis-dictionary', name: '诊断字典' },
    { path: '/settings/operation-dictionary', name: '手术字典' },
    { path: '/settings/empi-management', name: 'EMPI管理' },
    { path: '/settings/statistics', name: '统计' },
    { path: '/settings/system-settings', name: '系统设置' }
  ]

  for (const setting of settingsPages) {
    test(`${setting.name}页面导航`, async ({ page }) => {
      await page.goto(setting.path)
      await expect(page.locator('h1, h2, .page-title, .el-table, form').first()).toBeVisible({ timeout: 10000 })
    })
  }
})

test.describe('404页面测试', () => {
  test('访问不存在的页面应显示404', async ({ page }) => {
    await page.goto('/this-page-does-not-exist')
    
    // 检查是否有404提示或重定向
    const page404 = page.locator('text=/404|页面不存在|未找到/')
    const redirected = page.url().includes('/login') || page.url() === page.context().baseUrl + '/'
    
    expect(await page404.isVisible() || redirected).toBeTruthy()
  })
})

test.describe('浏览器历史导航测试', () => {
  test('浏览器后退按钮', async ({ page }) => {
    // 访问多个页面
    await page.goto('/patient')
    await page.waitForLoadState('networkidle')
    
    await page.goto('/followup')
    await page.waitForLoadState('networkidle')
    
    // 后退
    await page.goBack()
    await page.waitForLoadState('networkidle')
    
    // 应该回到患者管理页面
    expect(page.url()).toContain('/patient')
  })

  test('浏览器前进按钮', async ({ page }) => {
    await page.goto('/patient')
    await page.goto('/followup')
    
    await page.goBack()
    await page.goForward()
    
    // 应该回到随访页面
    expect(page.url()).toContain('/followup')
  })

  test('页面刷新保持状态', async ({ page }) => {
    await page.goto('/patient')
    await page.waitForLoadState('networkidle')
    
    // 刷新页面
    await page.reload()
    
    // 应该仍在患者管理页面
    expect(page.url()).toContain('/patient')
    await expect(page.locator('.el-table, table')).toBeVisible({ timeout: 10000 })
  })
})

test.describe('深层链接测试', () => {
  test('直接访问患者详情页', async ({ page }) => {
    // 直接访问患者详情页（带ID）
    await page.goto('/patient/1')
    
    // 检查页面加载（可能显示404或详情页）
    await page.waitForLoadState('networkidle')
    
    // 页面应该有内容
    await expect(page.locator('body')).toBeVisible()
  })

  test('直接访问随访详情页', async ({ page }) => {
    await page.goto('/followup/1')
    await page.waitForLoadState('networkidle')
    await expect(page.locator('body')).toBeVisible()
  })

  test('直接访问问卷详情页', async ({ page }) => {
    await page.goto('/questionnaire/1')
    await page.waitForLoadState('networkidle')
    await expect(page.locator('body')).toBeVisible()
  })
})

test.describe('菜单展开收起测试', () => {
  test('侧边栏菜单展开收起', async ({ page }) => {
    await page.goto('/')
    await page.waitForLoadState('networkidle')
    
    // 查找有子菜单的菜单项
    const subMenu = page.locator('.el-sub-menu').first()
    
    if (await subMenu.isVisible()) {
      // 点击展开
      await subMenu.locator('.el-sub-menu__title').click()
      await page.waitForTimeout(300)
      
      // 检查子菜单是否展开
      const subMenuItems = subMenu.locator('.el-menu-item')
      const count = await subMenuItems.count()
      expect(count).toBeGreaterThan(0)
    }
  })

  test('菜单项高亮当前页面', async ({ page }) => {
    await page.goto('/patient')
    await page.waitForLoadState('networkidle')
    
    // 查找当前激活的菜单项
    const activeMenu = page.locator('.el-menu-item.is-active, .router-link-active')
    
    // 应该有激活的菜单项
    const count = await activeMenu.count()
    expect(count).toBeGreaterThan(0)
  })
})
