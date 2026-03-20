import { Page, Locator, expect } from '@playwright/test'

/**
 * 注册页面对象模型
 */
export class RegisterPage {
  readonly page: Page
  
  // 表单元素
  readonly usernameInput: Locator
  readonly passwordInput: Locator
  readonly confirmPasswordInput: Locator
  readonly realNameInput: Locator
  readonly phoneInput: Locator
  readonly emailInput: Locator
  readonly registerButton: Locator
  readonly loginLink: Locator
  readonly errorMessage: Locator

  constructor(page: Page) {
    this.page = page
    this.usernameInput = page.locator('input[placeholder*="用户名"], input[placeholder*="账号"]').first()
    this.passwordInput = page.locator('input[type="password"]').first()
    this.confirmPasswordInput = page.locator('input[type="password"]').nth(1)
    this.realNameInput = page.locator('input[placeholder*="姓名"], input[placeholder*="真实姓名"]')
    this.phoneInput = page.locator('input[placeholder*="手机"], input[placeholder*="电话"]')
    this.emailInput = page.locator('input[placeholder*="邮箱"], input[type="email"]')
    this.registerButton = page.getByRole('button', { name: /注册|注 册/ })
    this.loginLink = page.getByRole('link', { name: /登录|已有账号/ })
    this.errorMessage = page.locator('.el-message--error, .el-form-item__error')
  }

  /**
   * 导航到注册页
   */
  async goto() {
    await this.page.goto('/register')
  }

  /**
   * 填写注册表单
   */
  async fillForm(data: {
    username: string
    password: string
    confirmPassword?: string
    realName?: string
    phone?: string
    email?: string
  }) {
    await this.usernameInput.fill(data.username)
    await this.passwordInput.fill(data.password)
    
    if (data.confirmPassword !== undefined) {
      await this.confirmPasswordInput.fill(data.confirmPassword)
    }
    if (data.realName) {
      await this.realNameInput.fill(data.realName)
    }
    if (data.phone) {
      await this.phoneInput.fill(data.phone)
    }
    if (data.email) {
      await this.emailInput.fill(data.email)
    }
  }

  /**
   * 提交注册
   */
  async submit() {
    await this.registerButton.click()
  }

  /**
   * 完整注册流程
   */
  async register(data: Parameters<RegisterPage['fillForm']>[0]) {
    await this.fillForm(data)
    await this.submit()
  }

  /**
   * 点击登录链接
   */
  async goToLogin() {
    await this.loginLink.click()
    await expect(this.page).toHaveURL(/\/login/)
  }

  /**
   * 检查是否显示错误
   */
  async expectError() {
    await expect(this.errorMessage).toBeVisible({ timeout: 5000 })
  }
}
