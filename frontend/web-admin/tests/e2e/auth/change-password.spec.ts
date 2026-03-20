import { test, expect } from '@playwright/test'
import { ChangePasswordPage } from '../pages/ChangePasswordPage'
import { login } from '../utils/helpers'

/**
 * 修改密码 E2E 测试
 */
test.describe('修改密码功能测试', () => {
  let changePasswordPage: ChangePasswordPage

  test.beforeEach(async ({ page }) => {
    // 先登录
    await login(page)
    
    // 导航到修改密码页
    changePasswordPage = new ChangePasswordPage(page)
    await changePasswordPage.goto()
  })

  test('应该显示修改密码表单', async ({ page }) => {
    // 检查表单元素存在
    await expect(changePasswordPage.oldPasswordInput).toBeVisible()
    await expect(changePasswordPage.newPasswordInput).toBeVisible()
    await expect(changePasswordPage.confirmPasswordInput).toBeVisible()
    await expect(changePasswordPage.submitButton).toBeVisible()
  })

  test('修改密码失败 - 空表单提交', async ({ page }) => {
    // 直接提交空表单
    await changePasswordPage.submitButton.click()
    
    // 应该显示验证错误
    await expect(page.locator('.el-form-item__error')).toBeVisible()
  })

  test('修改密码失败 - 旧密码错误', async ({ page }) => {
    await changePasswordPage.changePassword(
      'wrongpassword',  // 错误的旧密码
      'NewPassword123!',
      'NewPassword123!'
    )
    
    // 应该显示错误消息
    await changePasswordPage.expectError()
  })

  test('修改密码失败 - 新密码不匹配', async ({ page }) => {
    await changePasswordPage.changePassword(
      'admin123',
      'NewPassword123!',
      'DifferentPassword!'  // 不匹配的确认密码
    )
    
    // 应该显示验证错误
    await expect(page.locator('.el-form-item__error')).toBeVisible()
  })

  test('修改密码失败 - 新密码格式不正确', async ({ page }) => {
    await changePasswordPage.changePassword(
      'admin123',
      '123',  // 太短的密码
      '123'
    )
    
    // 应该显示格式错误
    await expect(page.locator('.el-form-item__error, .el-message--error')).toBeVisible()
  })

  test('修改密码成功', async ({ page }) => {
    const newPassword = 'NewAdmin123!'
    
    await changePasswordPage.changePassword(
      'admin123',
      newPassword,
      newPassword
    )
    
    // 等待成功提示
    await changePasswordPage.expectSuccess()
    
    // 可能跳转到登录页要求重新登录
    try {
      await expect(page).toHaveURL(/\/login/, { timeout: 5000 })
    } catch {
      // 或者显示成功消息
    }
    
    // TODO: 将密码改回原密码，以便后续测试正常运行
    // 这需要在测试结束后执行清理
  })
})
