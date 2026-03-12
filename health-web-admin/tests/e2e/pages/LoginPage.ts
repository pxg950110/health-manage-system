import { Page, Locator, expect } from '@playwright/test'

/**
 * 登录页面对象模型
 */
export class LoginPage {
  readonly page: Page
  readonly usernameInput: Locator
  readonly passwordInput: Locator
  readonly loginButton: Locator
  readonly rememberCheckbox: Locator
  readonly errorMessage: Locator

  constructor(page: Page) {
    this.page = page
    this.usernameInput = page.locator('input[type="text"]').first()
    this.passwordInput = page.locator('input[type="password"]').first()
    this.loginButton = page.getByRole('button', { name: /登录|登 录/ })
    this.rememberCheckbox = page.locator('text=记住密码')
    this.errorMessage = page.locator('.el-message--error, .error-toast')
  }

  /**
   * 导航到登录页
   */
  async goto() {
    await this.page.goto('/login')
    await expect(this.page).toHaveTitle(/健康管理系统/)
  }

  /**
   * 执行登录
   */
  async login(username: string, password: string, remember = false) {
    await this.usernameInput.fill(username)
    await this.passwordInput.fill(password)
    
    if (remember) {
      await this.rememberCheckbox.click()
    }
    
    await this.loginButton.click()
  }

  /**
   * 登录并等待跳转
   */
  async loginAndWait(username: string, password: string) {
    await this.login(username, password)
    await this.page.waitForURL(/\/(dashboard|home|patients)/, { timeout: 10000 })
  }

  /**
   * 检查是否显示错误消息
   */
  async expectError() {
    await expect(this.errorMessage).toBeVisible({ timeout: 5000 })
  }

  /**
   * 检查是否登录成功
   */
  async expectSuccess() {
    await expect(this.page).toHaveURL(/\/(dashboard|home|patients)/, { timeout: 10000 })
  }
}
