import { Page, Locator, expect } from '@playwright/test'

/**
 * 主布局/仪表盘页面对象模型
 */
export class DashboardPage {
  readonly page: Page
  
  // 导航元素
  readonly sidebar: Locator
  readonly userDropdown: Locator
  readonly logoutButton: Locator
  readonly profileLink: Locator
  readonly changePasswordLink: Locator
  
  // 菜单项
  readonly dashboardMenu: Locator
  readonly patientMenu: Locator
  readonly specialDiseaseMenu: Locator
  readonly chronicDiseaseMenu: Locator
  readonly followupMenu: Locator
  readonly settingsMenu: Locator

  constructor(page: Page) {
    this.page = page
    
    // 导航元素
    this.sidebar = page.locator('.el-aside, .sidebar, nav')
    this.userDropdown = page.locator('.user-info, .el-dropdown-link, .user-avatar').first()
    this.logoutButton = page.getByRole('menuitem', { name: /退出|注销|登出/ })
    this.profileLink = page.getByRole('menuitem', { name: /个人中心|用户中心/ })
    this.changePasswordLink = page.getByRole('menuitem', { name: /修改密码/ })
    
    // 菜单项
    this.dashboardMenu = page.getByRole('link', { name: /首页|仪表盘|Dashboard/ })
    this.patientMenu = page.getByRole('link', { name: /患者/ })
    this.specialDiseaseMenu = page.getByRole('link', { name: /专病/ })
    this.chronicDiseaseMenu = page.getByRole('link', { name: /慢性病/ })
    this.followupMenu = page.getByRole('link', { name: /随访/ })
    this.settingsMenu = page.getByRole('link', { name: /设置/ })
  }

  /**
   * 导航到仪表盘
   */
  async goto() {
    await this.page.goto('/')
    await this.page.waitForLoadState('networkidle')
  }

  /**
   * 退出登录
   */
  async logout() {
    await this.userDropdown.click()
    await this.logoutButton.click()
    await expect(this.page).toHaveURL(/\/login/, { timeout: 5000 })
  }

  /**
   * 打开用户菜单
   */
  async openUserMenu() {
    await this.userDropdown.click()
  }

  /**
   * 导航到个人中心
   */
  async goToProfile() {
    await this.openUserMenu()
    await this.profileLink.click()
  }

  /**
   * 导航到修改密码
   */
  async goToChangePassword() {
    await this.openUserMenu()
    await this.changePasswordLink.click()
  }

  /**
   * 点击菜单项
   */
  async clickMenu(menuName: string) {
    await this.page.getByRole('link', { name: new RegExp(menuName) }).click()
  }

  /**
   * 检查侧边栏是否可见
   */
  async expectSidebarVisible() {
    await expect(this.sidebar).toBeVisible()
  }

  /**
   * 检查用户下拉菜单是否可见
   */
  async expectUserMenuVisible() {
    await expect(this.userDropdown).toBeVisible()
  }
}
