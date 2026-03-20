import { Page, Locator, expect } from '@playwright/test'

/**
 * 慢性病/专病管理页面对象模型
 */
export class ChronicDiseasePage {
  readonly page: Page
  readonly diseaseCode: string
  
  // 页面元素
  readonly pageTitle: Locator
  readonly searchInput: Locator
  readonly searchButton: Locator
  readonly addButton: Locator
  readonly dataTable: Locator
  readonly pagination: Locator
  readonly loadingSpinner: Locator
  readonly dialog: Locator
  readonly dialogCloseButton: Locator
  readonly formSubmitButton: Locator
  readonly formCancelButton: Locator

  constructor(page: Page, diseaseCode?: string) {
    this.page = page
    this.diseaseCode = diseaseCode || ''
    
    // 通用元素定位
    this.pageTitle = page.locator('h1, h2, .page-title').first()
    this.searchInput = page.locator('input[placeholder*="搜索"], input[placeholder*="查询"], .search-input').first()
    this.searchButton = page.getByRole('button', { name: /搜索|查询/ })
    this.addButton = page.getByRole('button', { name: /新增|添加|新增患者/ })
    this.dataTable = page.locator('.el-table, table').first()
    this.pagination = page.locator('.el-pagination')
    this.loadingSpinner = page.locator('.el-loading-mask')
    this.dialog = page.locator('.el-dialog, .el-drawer')
    this.dialogCloseButton = page.locator('.el-dialog__close, .el-drawer__close-btn')
    this.formSubmitButton = page.getByRole('button', { name: /确定|提交|保存/ })
    this.formCancelButton = page.getByRole('button', { name: /取消/ })
  }

  /**
   * 导航到专病页面
   */
  async goto(diseasePath: string) {
    await this.page.goto(diseasePath)
    await this.waitForDataLoad()
  }

  /**
   * 等待数据加载完成
   */
  async waitForDataLoad() {
    await this.dataTable.waitFor({ state: 'visible', timeout: 10000 })
    await this.loadingSpinner.waitFor({ state: 'hidden', timeout: 10000 }).catch(() => {})
  }

  /**
   * 搜索患者
   */
  async search(keyword: string) {
    await this.searchInput.fill(keyword)
    await this.searchButton.click()
    await this.waitForDataLoad()
  }

  /**
   * 点击新增按钮
   */
  async clickAdd() {
    await this.addButton.click()
    await this.dialog.waitFor({ state: 'visible' })
  }

  /**
   * 关闭对话框
   */
  async closeDialog() {
    await this.dialogCloseButton.click()
    await this.dialog.waitFor({ state: 'hidden' })
  }

  /**
   * 提交表单
   */
  async submitForm() {
    await this.formSubmitButton.click()
  }

  /**
   * 取消表单
   */
  async cancelForm() {
    await this.formCancelButton.click()
  }

  /**
   * 获取表格行数
   */
  async getRowCount(): Promise<number> {
    return await this.dataTable.locator('tbody tr, .el-table__row').count()
  }

  /**
   * 点击表格行中的按钮
   */
  async clickRowButton(rowText: string, buttonText: string) {
    const row = this.dataTable.locator('tr', { hasText: rowText })
    await row.getByRole('button', { name: new RegExp(buttonText) }).click()
  }

  /**
   * 检查页面是否正确加载
   */
  async expectPageLoaded() {
    await expect(this.dataTable).toBeVisible()
    await expect(this.addButton).toBeVisible()
  }

  /**
   * 检查对话框是否打开
   */
  async expectDialogOpen() {
    await expect(this.dialog).toBeVisible()
  }

  /**
   * 检查对话框是否关闭
   */
  async expectDialogClosed() {
    await expect(this.dialog).not.toBeVisible()
  }

  /**
   * 等待成功提示
   */
  async expectSuccess() {
    await expect(this.page.locator('.el-message--success')).toBeVisible({ timeout: 5000 })
  }

  /**
   * 等待错误提示
   */
  async expectError() {
    await expect(this.page.locator('.el-message--error')).toBeVisible({ timeout: 5000 })
  }
}
