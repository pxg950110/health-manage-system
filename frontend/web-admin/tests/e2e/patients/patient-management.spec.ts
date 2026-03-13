import { test, expect } from '@playwright/test'

/**
 * 患者管理页面 E2E 测试
 * 测试患者列表、搜索、新增、编辑等功能
 */

// 测试前先登录
test.beforeEach(async ({ page }) => {
  await page.goto('/login')
  await page.locator('input[type="text"]').first().fill('admin')
  await page.locator('input[type="password"]').first().fill('admin123')
  await page.getByRole('button', { name: /登录|登 录/ }).click()
  await expect(page).toHaveURL(/\/(dashboard|home|patients)/, { timeout: 10000 })
})

test.describe('患者列表功能', () => {
  test('应该显示患者列表页面', async ({ page }) => {
    // 导航到患者列表
    await page.goto('/patients')
    
    // 检查页面标题
    await expect(page.locator('h1, h2').filter({ hasText: /患者/ })).toBeVisible()
    
    // 检查搜索框
    await expect(page.locator('input[placeholder*="搜索"], input[placeholder*="查询"]')).toBeVisible()
    
    // 检查新增按钮
    await expect(page.getByRole('button', { name: /新增|添加/ })).toBeVisible()
    
    // 检查表格存在
    await expect(page.locator('.el-table, table')).toBeVisible()
  })

  test('搜索患者功能', async ({ page }) => {
    await page.goto('/patients')
    
    // 等待表格加载
    await expect(page.locator('.el-table, table')).toBeVisible()
    
    // 输入搜索关键词
    const searchInput = page.locator('input[placeholder*="搜索"], input[placeholder*="查询"]').first()
    await searchInput.fill('张三')
    
    // 点击搜索按钮或按回车
    await page.keyboard.press('Enter')
    
    // 等待搜索结果
    await page.waitForTimeout(1000)
    
    // 检查搜索结果包含关键词
    const tableText = await page.locator('.el-table, table').textContent()
    expect(tableText).toContain('张三')
  })

  test('分页功能', async ({ page }) => {
    await page.goto('/patients')
    
    // 等待表格加载
    await expect(page.locator('.el-table, table')).toBeVisible()
    
    // 检查分页器
    const pagination = page.locator('.el-pagination')
    if (await pagination.isVisible()) {
      // 点击下一页
      await pagination.getByRole('button', { name: /下一页/ }).click()
      
      // 等待数据加载
      await page.waitForTimeout(1000)
      
      // 验证页面已切换
      const activePage = await pagination.locator('.is-active').textContent()
      expect(activePage).toBe('2')
    }
  })
})

test.describe('患者新增功能', () => {
  test('打开新增患者对话框', async ({ page }) => {
    await page.goto('/patients')
    
    // 点击新增按钮
    await page.getByRole('button', { name: /新增|添加/ }).click()
    
    // 检查对话框打开
    await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible()
    
    // 检查表单字段
    await expect(page.locator('input[placeholder*="姓名"], input[label*="姓名"]')).toBeVisible()
    await expect(page.locator('input[placeholder*="身份证"], input[label*="身份证"]')).toBeVisible()
    await expect(page.locator('input[placeholder*="电话"], input[label*="电话"]')).toBeVisible()
  })

  test('新增患者 - 表单验证', async ({ page }) => {
    await page.goto('/patients')
    await page.getByRole('button', { name: /新增|添加/ }).click()
    
    // 直接提交空表单
    await page.getByRole('button', { name: /确定|提交|保存/ }).click()
    
    // 应该显示验证错误
    await expect(page.locator('.el-form-item__error')).toBeVisible()
  })

  test('新增患者 - 成功', async ({ page }) => {
    await page.goto('/patients')
    await page.getByRole('button', { name: /新增|添加/ }).click()
    
    // 填写表单
    const timestamp = Date.now()
    await page.locator('input[placeholder*="姓名"], input[label*="姓名"]').first().fill(`测试患者${timestamp}`)
    await page.locator('input[placeholder*="身份证"], input[label*="身份证"]').first().fill('110101199001011234')
    await page.locator('input[placeholder*="电话"], input[label*="电话"]').first().fill('13800138000')
    
    // 选择性别
    await page.locator('.el-radio, .el-select').first().click()
    await page.locator('text=男').click()
    
    // 提交表单
    await page.getByRole('button', { name: /确定|提交|保存/ }).click()
    
    // 等待成功提示
    await expect(page.locator('.el-message--success')).toBeVisible({ timeout: 5000 })
    
    // 对话框应该关闭
    await expect(page.locator('.el-dialog, .el-drawer')).not.toBeVisible()
  })
})

test.describe('患者详情功能', () => {
  test('查看患者详情', async ({ page }) => {
    await page.goto('/patients')
    
    // 等待表格加载
    await expect(page.locator('.el-table, table')).toBeVisible()
    
    // 点击第一个查看按钮
    const viewButton = page.locator('button:has-text("查看"), a:has-text("查看")').first()
    if (await viewButton.isVisible()) {
      await viewButton.click()
      
      // 检查详情页面或对话框
      await expect(page.locator('.patient-detail, .el-descriptions')).toBeVisible({ timeout: 3000 })
    }
  })
})

test.describe('患者编辑功能', () => {
  test('编辑患者信息', async ({ page }) => {
    await page.goto('/patients')
    
    // 等待表格加载
    await expect(page.locator('.el-table, table')).toBeVisible()
    
    // 点击第一个编辑按钮
    const editButton = page.locator('button:has-text("编辑"), a:has-text("编辑")').first()
    if (await editButton.isVisible()) {
      await editButton.click()
      
      // 检查编辑对话框
      await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible()
      
      // 修改电话号码
      const phoneInput = page.locator('input[placeholder*="电话"], input[label*="电话"]').first()
      await phoneInput.fill('13900139000')
      
      // 保存
      await page.getByRole('button', { name: /确定|提交|保存/ }).click()
      
      // 等待成功提示
      await expect(page.locator('.el-message--success')).toBeVisible({ timeout: 5000 })
    }
  })
})

test.describe('患者删除功能', () => {
  test('删除患者 - 取消操作', async ({ page }) => {
    await page.goto('/patients')
    
    // 等待表格加载
    await expect(page.locator('.el-table, table')).toBeVisible()
    
    // 点击第一个删除按钮
    const deleteButton = page.locator('button:has-text("删除")').first()
    if (await deleteButton.isVisible()) {
      await deleteButton.click()
      
      // 检查确认对话框
      await expect(page.locator('.el-message-box')).toBeVisible()
      
      // 点击取消
      await page.getByRole('button', { name: /取消/ }).click()
      
      // 对话框应该关闭
      await expect(page.locator('.el-message-box')).not.toBeVisible()
    }
  })
})
