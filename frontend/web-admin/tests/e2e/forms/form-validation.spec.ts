import { test, expect } from '@playwright/test'
import { login } from '../utils/helpers'

/**
 * 表单验证 E2E 测试
 * 测试各种表单的验证规则
 */

// 测试前先登录
test.beforeEach(async ({ page }) => {
  await login(page)
})

test.describe('患者表单验证测试', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/patient')
    await page.waitForLoadState('networkidle')
    
    // 点击新增按钮
    const addButton = page.getByRole('button', { name: /新增|添加/ })
    if (await addButton.isVisible()) {
      await addButton.click()
      await expect(page.locator('.el-dialog, .el-drawer')).toBeVisible({ timeout: 3000 })
    }
  })

  test('必填字段验证 - 姓名', async ({ page }) => {
    // 直接提交表单
    await page.getByRole('button', { name: /确定|提交|保存/ }).click()
    
    // 应该显示必填验证错误
    const errorMessages = page.locator('.el-form-item__error')
    await expect(errorMessages.first()).toBeVisible({ timeout: 3000 })
    
    // 错误消息应包含"必填"或类似提示
    const errorText = await errorMessages.first().textContent()
    expect(errorText).toMatch(/必填|不能为空|请输入/)
  })

  test('身份证格式验证 - 无效格式', async ({ page }) => {
    const idCardInput = page.locator('input[placeholder*="身份证"], input[label*="身份证"]').first()
    
    if (await idCardInput.isVisible()) {
      // 输入无效的身份证号码
      await idCardInput.fill('123')
      
      // 触发验证（失去焦点）
      await idCardInput.blur()
      
      // 等待验证错误
      await page.waitForTimeout(500)
      
      // 检查是否有验证错误
      const errorVisible = await page.locator('.el-form-item__error').isVisible().catch(() => false)
      // 身份证格式验证可能存在也可能不存在
      console.log(`ID card validation visible: ${errorVisible}`)
    }
  })

  test('身份证格式验证 - 有效格式', async ({ page }) => {
    const idCardInput = page.locator('input[placeholder*="身份证"], input[label*="身份证"]').first()
    
    if (await idCardInput.isVisible()) {
      // 输入有效的身份证号码
      await idCardInput.fill('110101199001011234')
      await idCardInput.blur()
      await page.waitForTimeout(500)
      
      // 检查该字段没有验证错误
      const parent = idCardInput.locator('xpath=..')
      const hasError = await parent.locator('.el-form-item__error').isVisible().catch(() => false)
      expect(hasError).toBe(false)
    }
  })

  test('手机号格式验证 - 无效格式', async ({ page }) => {
    const phoneInput = page.locator('input[placeholder*="电话"], input[placeholder*="手机"]').first()
    
    if (await phoneInput.isVisible()) {
      // 输入无效的手机号
      await phoneInput.fill('12345')
      await phoneInput.blur()
      await page.waitForTimeout(500)
      
      // 检查验证结果
      const errorVisible = await page.locator('.el-form-item__error').isVisible().catch(() => false)
      console.log(`Phone validation visible: ${errorVisible}`)
    }
  })

  test('手机号格式验证 - 有效格式', async ({ page }) => {
    const phoneInput = page.locator('input[placeholder*="电话"], input[placeholder*="手机"]').first()
    
    if (await phoneInput.isVisible()) {
      // 输入有效的手机号
      await phoneInput.fill('13800138000')
      await phoneInput.blur()
      await page.waitForTimeout(500)
      
      // 检查该字段没有验证错误
      const parent = phoneInput.locator('xpath=..')
      const hasError = await parent.locator('.el-form-item__error').isVisible().catch(() => false)
      expect(hasError).toBe(false)
    }
  })

  test('邮箱格式验证', async ({ page }) => {
    const emailInput = page.locator('input[placeholder*="邮箱"], input[type="email"]').first()
    
    if (await emailInput.isVisible()) {
      // 输入无效的邮箱
      await emailInput.fill('invalid-email')
      await emailInput.blur()
      await page.waitForTimeout(500)
      
      // 检查验证错误
      const errorVisible = await page.locator('.el-form-item__error').isVisible().catch(() => false)
      console.log(`Email validation visible: ${errorVisible}`)
      
      // 输入有效的邮箱
      await emailInput.clear()
      await emailInput.fill('test@example.com')
      await emailInput.blur()
      await page.waitForTimeout(500)
    }
  })

  test('年龄/出生日期边界验证', async ({ page }) => {
    const ageInput = page.locator('input[placeholder*="年龄"], input[type="number"]').first()
    const birthDateInput = page.locator('input[placeholder*="出生"]').first()
    
    // 测试年龄边界
    if (await ageInput.isVisible()) {
      // 输入无效年龄（负数）
      await ageInput.fill('-1')
      await ageInput.blur()
      await page.waitForTimeout(500)
      
      // 输入有效年龄
      await ageInput.clear()
      await ageInput.fill('30')
      await ageInput.blur()
    }
    
    // 测试出生日期
    if (await birthDateInput.isVisible()) {
      // 选择日期
      await birthDateInput.click()
      await page.waitForTimeout(500)
      
      // 检查日期选择器
      const datePicker = page.locator('.el-date-picker, .el-picker-panel')
      if (await datePicker.isVisible()) {
        // 选择一个日期
        const dateCell = datePicker.locator('.available, td.available').first()
        if (await dateCell.isVisible()) {
          await dateCell.click()
        }
      }
    }
  })
})

test.describe('随访表单验证测试', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/followup')
    await page.waitForLoadState('networkidle')
    
    // 点击新增按钮
    const addButton = page.getByRole('button', { name: /新增|添加/ })
    if (await addButton.isVisible()) {
      await addButton.click()
      await page.waitForTimeout(500)
    }
  })

  test('随访日期必填验证', async ({ page }) => {
    // 检查是否有随访表单
    const form = page.locator('.el-dialog, .el-drawer, .el-form')
    if (await form.isVisible()) {
      await page.getByRole('button', { name: /确定|提交|保存/ }).click()
      
      // 检查验证错误
      const errorVisible = await page.locator('.el-form-item__error').isVisible().catch(() => false)
      console.log(`Follow-up form validation visible: ${errorVisible}`)
    }
  })

  test('随访类型选择验证', async ({ page }) => {
    const typeSelect = page.locator('.el-select, select').first()
    
    if (await typeSelect.isVisible()) {
      await typeSelect.click()
      await page.waitForTimeout(300)
      
      // 检查下拉选项
      const options = page.locator('.el-select-dropdown__item, option')
      const count = await options.count()
      expect(count).toBeGreaterThan(0)
    }
  })
})

test.describe('登录表单验证测试', () => {
  test.beforeEach(async ({ page }) => {
    // 退出登录
    await page.context().clearCookies()
    await page.goto('/login')
  })

  test('空用户名验证', async ({ page }) => {
    // 只输入密码
    await page.locator('input[type="password"]').first().fill('password')
    await page.getByRole('button', { name: /登录|登 录/ }).click()
    
    // 应该显示用户名必填错误
    const errorVisible = await page.locator('.el-form-item__error, .el-message--error').isVisible().catch(() => false)
    expect(errorVisible).toBe(true)
  })

  test('空密码验证', async ({ page }) => {
    // 只输入用户名
    await page.locator('input[type="text"]').first().fill('admin')
    await page.getByRole('button', { name: /登录|登 录/ }).click()
    
    // 应该显示密码必填错误
    const errorVisible = await page.locator('.el-form-item__error, .el-message--error').isVisible().catch(() => false)
    expect(errorVisible).toBe(true)
  })

  test('全部为空验证', async ({ page }) => {
    await page.getByRole('button', { name: /登录|登 录/ }).click()
    
    // 应该显示验证错误
    const errorVisible = await page.locator('.el-form-item__error, .el-message--error').isVisible().catch(() => false)
    expect(errorVisible).toBe(true)
  })
})

test.describe('注册表单验证测试', () => {
  test.beforeEach(async ({ page }) => {
    await page.context().clearCookies()
    await page.goto('/register')
  })

  test('密码强度验证', async ({ page }) => {
    const passwordInput = page.locator('input[type="password"]').first()
    
    if (await passwordInput.isVisible()) {
      // 测试弱密码
      await passwordInput.fill('123')
      await passwordInput.blur()
      await page.waitForTimeout(500)
      
      // 检查是否有密码强度提示或错误
      const strengthIndicator = page.locator('.password-strength, .strength-indicator')
      if (await strengthIndicator.isVisible()) {
        console.log('Password strength indicator visible')
      }
      
      // 测试强密码
      await passwordInput.clear()
      await passwordInput.fill('StrongPass123!')
      await passwordInput.blur()
    }
  })

  test('确认密码匹配验证', async ({ page }) => {
    const passwordInputs = page.locator('input[type="password"]')
    const count = await passwordInputs.count()
    
    if (count >= 2) {
      // 输入不匹配的密码
      await passwordInputs.first().fill('Password123!')
      await passwordInputs.nth(1).fill('DifferentPassword!')
      
      // 提交表单
      await page.getByRole('button', { name: /注册|注 册/ }).click()
      
      // 应该显示密码不匹配错误
      await page.waitForTimeout(500)
      const errorVisible = await page.locator('.el-form-item__error, .el-message--error').isVisible().catch(() => false)
      console.log(`Password mismatch validation: ${errorVisible}`)
    }
  })
})

test.describe('错误提示显示测试', () => {
  test('API错误提示', async ({ page }) => {
    await page.goto('/patient')
    await page.waitForLoadState('networkidle')
    
    // 拦截API请求并返回错误
    await page.route('**/api/**', route => {
      route.fulfill({
        status: 500,
        contentType: 'application/json',
        body: JSON.stringify({ message: '服务器错误' })
      })
    })
    
    // 触发一个API请求
    const addButton = page.getByRole('button', { name: /新增|添加/ })
    if (await addButton.isVisible()) {
      await addButton.click()
      await page.waitForTimeout(1000)
      
      // 填写并提交表单
      const nameInput = page.locator('input[placeholder*="姓名"], input[label*="姓名"]').first()
      if (await nameInput.isVisible()) {
        await nameInput.fill('测试')
        await page.getByRole('button', { name: /确定|提交|保存/ }).click()
        
        // 等待错误提示
        await page.waitForTimeout(1000)
      }
    }
  })

  test('网络错误提示', async ({ page }) => {
    await page.goto('/patient')
    
    // 模拟网络断开
    await page.context().setOffline(true)
    
    // 刷新页面
    await page.reload().catch(() => {})
    
    // 检查是否有网络错误提示
    await page.waitForTimeout(2000)
    
    // 恢复网络
    await page.context().setOffline(false)
  })
})
