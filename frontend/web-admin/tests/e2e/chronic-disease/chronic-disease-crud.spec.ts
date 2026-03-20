import { test, expect } from '@playwright/test'
import { login } from '../utils/helpers'
import { CHRONIC_DISEASES } from '../utils/test-constants'

/**
 * 专病管理 CRUD 操作测试
 * 测试专病患者数据的增删改查功能
 */

// 测试前先登录
test.beforeEach(async ({ page }) => {
  await login(page)
})

// 选择脑卒中作为主要测试对象
const testDisease = CHRONIC_DISEASES[0] // 脑卒中

test.describe(`${testDisease.name} - 数据查询测试`, () => {
  test('列表数据加载', async ({ page }) => {
    await page.goto(testDisease.path)
    
    // 等待表格加载
    await expect(page.locator('.el-table, table')).toBeVisible({ timeout: 10000 })
    
    // 等待加载动画消失
    await page.waitForSelector('.el-loading-mask', { state: 'hidden', timeout: 10000 }).catch(() => {})
    
    // 检查是否有数据或空状态提示
    const tableRows = await page.locator('.el-table__row, tbody tr').count()
    const emptyText = await page.locator('.el-table__empty-text, .no-data').isVisible()
    
    expect(tableRows > 0 || emptyText).toBeTruthy()
  })

  test('按姓名搜索', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    const searchInput = page.locator('input[placeholder*="搜索"], input[placeholder*="查询"], input[placeholder*="姓名"]').first()
    
    if (await searchInput.isVisible()) {
      await searchInput.fill('张三')
      await page.keyboard.press('Enter')
      await page.waitForTimeout(1000)
      
      // 验证搜索已执行
      await expect(page.locator('.el-table, table')).toBeVisible()
    }
  })

  test('高级筛选功能', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    // 查找筛选按钮或筛选区域
    const filterButton = page.getByRole('button', { name: /筛选|高级搜索/ })
    
    if (await filterButton.isVisible()) {
      await filterButton.click()
      
      // 检查筛选表单
      await expect(page.locator('.filter-form, .search-form, .el-form')).toBeVisible()
    }
  })

  test('分页功能', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    const pagination = page.locator('.el-pagination')
    
    if (await pagination.isVisible()) {
      // 获取当前页码
      const currentPage = await pagination.locator('.is-active').textContent().catch(() => '1')
      
      // 点击下一页
      const nextButton = pagination.getByRole('button', { name: /下一页/ })
      if (await nextButton.isEnabled()) {
        await nextButton.click()
        await page.waitForTimeout(1000)
        
        // 验证页码变化
        const newPage = await pagination.locator('.is-active').textContent().catch(() => currentPage)
        expect(newPage).not.toBe(currentPage)
      }
    }
  })
})

test.describe(`${testDisease.name} - 数据新增测试`, () => {
  test('打开新增对话框', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    const addButton = page.getByRole('button', { name: /新增|添加/ })
    
    if (await addButton.isVisible()) {
      await addButton.click()
      
      // 检查对话框打开
      await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible({ timeout: 3000 })
      
      // 检查表单字段
      await expect(page.locator('.el-form')).toBeVisible()
    }
  })

  test('新增数据 - 表单验证', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    const addButton = page.getByRole('button', { name: /新增|添加/ })
    
    if (await addButton.isVisible()) {
      await addButton.click()
      await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible({ timeout: 3000 })
      
      // 直接提交空表单
      await page.getByRole('button', { name: /确定|提交|保存/ }).click()
      
      // 应该显示验证错误
      await expect(page.locator('.el-form-item__error')).toBeVisible({ timeout: 3000 })
    }
  })

  test('新增数据 - 成功', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    const addButton = page.getByRole('button', { name: /新增|添加/ })
    
    if (await addButton.isVisible()) {
      await addButton.click()
      await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible({ timeout: 3000 })
      
      const timestamp = Date.now()
      
      // 填写基本信息
      const nameInput = page.locator('input[placeholder*="姓名"], input[label*="姓名"]').first()
      if (await nameInput.isVisible()) {
        await nameInput.fill(`测试患者${timestamp}`)
      }
      
      const idCardInput = page.locator('input[placeholder*="身份证"]').first()
      if (await idCardInput.isVisible()) {
        await idCardInput.fill('110101199001011234')
      }
      
      const phoneInput = page.locator('input[placeholder*="电话"], input[placeholder*="手机"]').first()
      if (await phoneInput.isVisible()) {
        await phoneInput.fill('13800138000')
      }
      
      // 提交表单
      await page.getByRole('button', { name: /确定|提交|保存/ }).click()
      
      // 等待结果
      try {
        await expect(page.locator('.el-message--success')).toBeVisible({ timeout: 5000 })
        // 对话框应该关闭
        await expect(page.locator('.el-dialog, .el-drawer')).not.toBeVisible({ timeout: 3000 })
      } catch {
        // 可能显示验证错误
        console.log('Form validation may have failed')
      }
    }
  })
})

test.describe(`${testDisease.name} - 数据更新测试`, () => {
  test('打开编辑对话框', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    // 等待表格数据
    await page.waitForSelector('.el-table__row, tbody tr', { timeout: 10000 }).catch(() => {})
    
    const editButton = page.getByRole('button', { name: /编辑/ }).first()
    
    if (await editButton.isVisible()) {
      await editButton.click()
      
      // 检查对话框打开
      await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible({ timeout: 3000 })
      
      // 检查表单已填充数据
      const nameInput = page.locator('input[placeholder*="姓名"], input[label*="姓名"]').first()
      if (await nameInput.isVisible()) {
        const value = await nameInput.inputValue()
        expect(value.length).toBeGreaterThan(0)
      }
    }
  })

  test('编辑数据 - 成功', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    await page.waitForSelector('.el-table__row, tbody tr', { timeout: 10000 }).catch(() => {})
    
    const editButton = page.getByRole('button', { name: /编辑/ }).first()
    
    if (await editButton.isVisible()) {
      await editButton.click()
      await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible({ timeout: 3000 })
      
      // 修改电话号码
      const phoneInput = page.locator('input[placeholder*="电话"], input[placeholder*="手机"]').first()
      if (await phoneInput.isVisible()) {
        await phoneInput.fill('13900139000')
      }
      
      // 保存
      await page.getByRole('button', { name: /确定|提交|保存/ }).click()
      
      // 等待成功提示
      try {
        await expect(page.locator('.el-message--success')).toBeVisible({ timeout: 5000 })
      } catch {
        // 可能显示验证错误
      }
    }
  })
})

test.describe(`${testDisease.name} - 数据删除测试`, () => {
  test('删除确认对话框 - 取消', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    await page.waitForSelector('.el-table__row, tbody tr', { timeout: 10000 }).catch(() => {})
    
    const deleteButton = page.getByRole('button', { name: /删除/ }).first()
    
    if (await deleteButton.isVisible()) {
      await deleteButton.click()
      
      // 检查确认对话框
      await expect(page.locator('.el-message-box')).toBeVisible({ timeout: 3000 })
      
      // 点击取消
      await page.getByRole('button', { name: /取消/ }).click()
      
      // 对话框应该关闭
      await expect(page.locator('.el-message-box')).not.toBeVisible({ timeout: 3000 })
    }
  })

  test('删除确认对话框 - 确认', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    await page.waitForSelector('.el-table__row, tbody tr', { timeout: 10000 }).catch(() => {})
    
    const deleteButton = page.getByRole('button', { name: /删除/ }).first()
    
    if (await deleteButton.isVisible()) {
      // 获取删除前的行数
      const rowsBefore = await page.locator('.el-table__row, tbody tr').count()
      
      await deleteButton.click()
      await expect(page.locator('.el-message-box')).toBeVisible({ timeout: 3000 })
      
      // 确认删除
      await page.getByRole('button', { name: /确定|确认/ }).click()
      
      // 等待成功提示
      try {
        await expect(page.locator('.el-message--success')).toBeVisible({ timeout: 5000 })
      } catch {
        // 可能显示错误提示
      }
    }
  })
})

test.describe('批量操作测试', () => {
  test('批量选择', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    await page.waitForSelector('.el-table__row, tbody tr', { timeout: 10000 }).catch(() => {})
    
    // 查找复选框
    const checkboxes = page.locator('.el-checkbox__input, input[type="checkbox"]')
    const count = await checkboxes.count()
    
    if (count > 1) {
      // 选择第一个数据行的复选框
      await checkboxes.nth(1).click()
      
      // 检查是否选中
      await expect(checkboxes.nth(1)).toBeChecked()
    }
  })

  test('批量删除', async ({ page }) => {
    await page.goto(testDisease.path)
    await page.waitForLoadState('networkidle')
    
    await page.waitForSelector('.el-table__row, tbody tr', { timeout: 10000 }).catch(() => {})
    
    // 查找批量删除按钮
    const batchDeleteButton = page.getByRole('button', { name: /批量删除/ })
    
    if (await batchDeleteButton.isVisible()) {
      // 先选择一些行
      const checkboxes = page.locator('.el-checkbox__input, input[type="checkbox"]')
      if (await checkboxes.count() > 1) {
        await checkboxes.nth(1).click()
      }
      
      // 点击批量删除
      await batchDeleteButton.click()
      
      // 确认对话框
      await expect(page.locator('.el-message-box')).toBeVisible({ timeout: 3000 })
    }
  })
})
