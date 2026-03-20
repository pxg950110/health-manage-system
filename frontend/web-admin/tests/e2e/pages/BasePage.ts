import { Page, Locator, expect } from '@playwright/test'

/**
 * 基础页面对象模型
 * 提供所有页面共有的功能
 */
export class BasePage {
  readonly page: Page
  
  // 通用元素
  readonly loadingSpinner: Locator
  readonly successToast: Locator
  readonly errorToast: Locator
  readonly confirmDialog: Locator
  readonly confirmButton: Locator
  readonly cancelButton: Locator

  constructor(page: Page) {
    this.page = page
    this.loadingSpinner = page.locator('.el-loading-mask, .loading')
    this.successToast = page.locator('.el-message--success')
    this.errorToast = page.locator('.el-message--error')
    this.confirmDialog = page.locator('.el-message-box')
    this.confirmButton = page.getByRole('button', { name: /确定|确认/ })
    this.cancelButton = page.getByRole('button', { name: /取消/ })
  }

  /**
   * 等待加载完成
   */
  async waitForLoading() {
    await this.loadingSpinner.waitFor({ state: 'hidden', timeout: 10000 }).catch(() => {})
  }

  /**
   * 等待成功提示
   */
  async expectSuccess(timeout = 5000) {
    await expect(this.successToast).toBeVisible({ timeout })
  }

  /**
   * 等待错误提示
   */
  async expectError(timeout = 5000) {
    await expect(this.errorToast).toBeVisible({ timeout })
  }

  /**
   * 确认对话框
   */
  async confirm() {
    await this.confirmButton.click()
  }

  /**
   * 取消对话框
   */
  async cancel() {
    await this.cancelButton.click()
  }

  /**
   * 截图
   */
  async screenshot(name: string) {
    await this.page.screenshot({ path: `test-results/screenshots/${name}.png` })
  }
}
