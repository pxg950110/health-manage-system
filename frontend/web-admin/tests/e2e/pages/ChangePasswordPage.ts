import { Page, Locator, expect } from '@playwright/test'

/**
 * 修改密码页面对象模型
 */
export class ChangePasswordPage {
  readonly page: Page
  
  // 表单元素
  readonly oldPasswordInput: Locator
  readonly newPasswordInput: Locator
  readonly confirmPasswordInput: Locator
  readonly submitButton: Locator
  readonly successToast: Locator
  readonly errorToast: Locator

  constructor(page: Page) {
    this.page = page
    this.oldPasswordInput = page.locator('input[placeholder*="旧密码"], input[placeholder*="原密码"], input[placeholder*="当前密码"]').first()
    this.newPasswordInput = page.locator('input[placeholder*="新密码"]').first()
    this.confirmPasswordInput = page.locator('input[placeholder*="确认密码"], input[placeholder*="再次输入"]').first()
    this.submitButton = page.getByRole('button', { name: /修改|保存|提交|确认/ })
    this.successToast = page.locator('.el-message--success')
    this.errorToast = page.locator('.el-message--error')
  }

  /**
   * 导航到修改密码页
   */
  async goto() {
    await this.page.goto('/change-password')
  }

  /**
   * 修改密码
   */
  async changePassword(oldPassword: string, newPassword: string, confirmPassword: string) {
    await this.oldPasswordInput.fill(oldPassword)
    await this.newPasswordInput.fill(newPassword)
    await this.confirmPasswordInput.fill(confirmPassword)
    await this.submitButton.click()
  }

  /**
   * 等待成功提示
   */
  async expectSuccess() {
    await expect(this.successToast).toBeVisible({ timeout: 5000 })
  }

  /**
   * 等待错误提示
   */
  async expectError() {
    await expect(this.errorToast).toBeVisible({ timeout: 5000 })
  }
}
