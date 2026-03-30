import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export type ThemeMode = 'light' | 'dark' | 'auto'

// 侧边栏主题类型
export type SidebarTheme = 'dark' | 'light' | 'teal' | 'blue' | 'purple' | 'orange' | 'navy'

// 侧边栏主题配置
export const SIDEBAR_THEMES: Record<SidebarTheme, {
  label: string
  labelEn: string
  primary: string
  secondary: string
}> = {
  dark: {
    label: '深色',
    labelEn: 'Dark',
    primary: '#1e293b',
    secondary: '#0f172a'
  },
  light: {
    label: '浅色',
    labelEn: 'Light',
    primary: '#ffffff',
    secondary: '#f8fafc'
  },
  navy: {
    label: '深蓝',
    labelEn: 'Navy',
    primary: '#1B2A4A',
    secondary: '#253A5E'
  },
  teal: {
    label: '青绿',
    labelEn: 'Teal',
    primary: '#0d9488',
    secondary: '#0f766e'
  },
  blue: {
    label: '蓝色',
    labelEn: 'Blue',
    primary: '#2563eb',
    secondary: '#1d4ed8'
  },
  purple: {
    label: '紫色',
    labelEn: 'Purple',
    primary: '#7c3aed',
    secondary: '#6d28d9'
  },
  orange: {
    label: '橙色',
    labelEn: 'Orange',
    primary: '#ea580c',
    secondary: '#c2410c'
  }
}

export const useThemeStore = defineStore('theme', () => {
  // 当前主题模式
  const mode = ref<ThemeMode>((localStorage.getItem('theme-mode') as ThemeMode) || 'auto')

  // 实际应用的主题（auto模式下根据系统设置决定）
  const currentTheme = ref<'light' | 'dark'>('light')

  // 侧边栏主题
  const sidebarTheme = ref<SidebarTheme>(
    (localStorage.getItem('sidebar-theme') as SidebarTheme) || 'navy'
  )

  // 颜色配置 - 亮色主题
  const lightColors = {
    // 主色调 - 蓝绿科技色
    primary: '#0EA5E9',
    primaryLight: '#38BDF8',
    primaryDark: '#0284C7',
    primaryBg: '#E0F2FE',

    // 中性色 - 淡蓝色调
    bgPage: '#F0F9FF',
    bgPrimary: '#FFFFFF',
    bgSecondary: '#F8FAFC',
    bgTertiary: '#F1F5F9',
    bgElevated: '#FFFFFF',

    // Layout 特定
    sidebarBg: '#FFFFFF',
    headerBg: 'rgba(255, 255, 255, 0.95)',
    popoverBg: '#FFFFFF',
    sidebarBorder: '#E2E8F0',
    sidebarItemHover: '#F1F5F9',
    sidebarText: '#475569',
    sidebarTextMuted: '#94A3B8',
    sidebarSubmenuBorder: 'rgba(0, 0, 0, 0.06)',
    sidebarScrollbarThumb: 'rgba(0, 0, 0, 0.2)',
    sidebarScrollbarThumbHover: 'rgba(0, 0, 0, 0.3)',
    hoverOverlay: 'rgba(0, 0, 0, 0.04)',

    // 文字颜色
    textPrimary: '#0F172A',
    textSecondary: '#475569',
    textTertiary: '#94A3B8',
    textDisabled: '#CBD5E1',

    // 边框
    borderLight: '#E2E8F0',
    borderMedium: '#CBD5E1',

    // 功能色
    success: '#10B981',
    warning: '#F59E0B',
    danger: '#EF4444',
    info: '#3B82F6',
  }

  // 颜色配置 - 暗色主题
  const darkColors = {
    // 主色调 - 蓝绿科技色
    primary: '#0EA5E9',
    primaryLight: '#38BDF8',
    primaryDark: '#0284C7',
    primaryBg: 'rgba(14, 165, 233, 0.15)',

    // 中性色
    bgPage: '#0F172A',
    bgPrimary: '#0F172A',
    bgSecondary: '#1E293B',
    bgTertiary: '#334155',
    bgElevated: '#1E293B',

    // Layout 特定
    sidebarBg: 'linear-gradient(180deg, #0f172a 0%, #1e293b 100%)',
    headerBg: 'rgba(15, 23, 42, 0.95)',
    popoverBg: '#1e293b',
    sidebarBorder: 'rgba(255, 255, 255, 0.08)',
    sidebarItemHover: 'rgba(255, 255, 255, 0.08)',
    sidebarText: '#F1F5F9',
    sidebarTextMuted: 'rgba(255, 255, 255, 0.5)',
    sidebarSubmenuBorder: 'rgba(255, 255, 255, 0.1)',
    sidebarScrollbarThumb: 'rgba(255, 255, 255, 0.2)',
    sidebarScrollbarThumbHover: 'rgba(255, 255, 255, 0.3)',
    hoverOverlay: 'rgba(255, 255, 255, 0.08)',

    // 文字颜色
    textPrimary: '#F1F5F9',
    textSecondary: '#CBD5E1',
    textTertiary: '#64748B',
    textDisabled: '#475569',

    // 边框
    borderLight: 'rgba(255, 255, 255, 0.1)',
    borderMedium: 'rgba(255, 255, 255, 0.15)',

    // 功能色
    success: '#10B981',
    warning: '#F59E0B',
    danger: '#EF4444',
    info: '#3B82F6',
  }

  // 获取当前颜色配置
  const colors = computed(() => currentTheme.value === 'dark' ? darkColors : lightColors)

  // 检测系统主题偏好
  const getSystemTheme = (): 'light' | 'dark' => {
    if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
      return 'dark'
    }
    return 'light'
  }

  // 更新实际应用的主题
  const updateCurrentTheme = () => {
    if (mode.value === 'auto') {
      currentTheme.value = getSystemTheme()
    } else {
      currentTheme.value = mode.value
    }
    applyTheme()
  }

  // 应用主题到DOM
  const applyTheme = () => {
    const root = document.documentElement
    const c = currentTheme.value === 'dark' ? darkColors : lightColors

    // 添加过渡效果以平滑切换主题
    root.style.transition = 'background-color 0.3s ease, color 0.3s ease, border-color 0.3s ease'

    // 设置CSS变量
    root.style.setProperty('--color-primary', c.primary)
    root.style.setProperty('--color-primary-light', c.primaryLight)
    root.style.setProperty('--color-primary-dark', c.primaryDark)
    root.style.setProperty('--color-primary-bg', c.primaryBg)

    root.style.setProperty('--color-bg-page', c.bgPage)
    root.style.setProperty('--color-bg-primary', c.bgPrimary)
    root.style.setProperty('--color-bg-secondary', c.bgSecondary)
    root.style.setProperty('--color-bg-tertiary', c.bgTertiary)
    root.style.setProperty('--color-bg-elevated', c.bgElevated)

    root.style.setProperty('--color-text-primary', c.textPrimary)
    root.style.setProperty('--color-text-secondary', c.textSecondary)
    root.style.setProperty('--color-text-tertiary', c.textTertiary)
    root.style.setProperty('--color-text-disabled', c.textDisabled)

    root.style.setProperty('--color-border-light', c.borderLight)
    root.style.setProperty('--color-border-medium', c.borderMedium)

    root.style.setProperty('--color-success', c.success)
    root.style.setProperty('--color-warning', c.warning)
    root.style.setProperty('--color-danger', c.danger)
    root.style.setProperty('--color-info', c.info)

    // Layout 特定变量
    root.style.setProperty('--sidebar-bg', c.sidebarBg)
    root.style.setProperty('--header-bg', c.headerBg)
    root.style.setProperty('--popover-bg', c.popoverBg)
    root.style.setProperty('--sidebar-border', c.sidebarBorder)
    root.style.setProperty('--sidebar-item-hover', c.sidebarItemHover)
    root.style.setProperty('--sidebar-text', c.sidebarText)
    root.style.setProperty('--sidebar-text-muted', c.sidebarTextMuted)
    root.style.setProperty('--sidebar-submenu-border', c.sidebarSubmenuBorder)
    root.style.setProperty('--sidebar-scrollbar-thumb', c.sidebarScrollbarThumb)
    root.style.setProperty('--sidebar-scrollbar-thumb-hover', c.sidebarScrollbarThumbHover)
    root.style.setProperty('--hover-overlay', c.hoverOverlay)

    // 设置data-theme属性用于CSS选择器
    root.setAttribute('data-theme', currentTheme.value)

    // 更新Element Plus主题
    updateElementPlusTheme()

    // 在过渡完成后移除transition属性以避免影响其他动画
    setTimeout(() => {
      root.style.transition = ''
    }, 300)
  }

  // 应用侧边栏主题
  const applySidebarTheme = () => {
    const root = document.documentElement
    const theme = SIDEBAR_THEMES[sidebarTheme.value]
    const isLight = sidebarTheme.value === 'light'

    // 设置侧边栏背景
    if (isLight) {
      root.style.setProperty('--sidebar-bg', theme.primary)
      root.style.setProperty('--sidebar-text', '#1e293b')
      root.style.setProperty('--sidebar-text-muted', '#64748b')
      root.style.setProperty('--sidebar-item-hover', '#f1f5f9')
      root.style.setProperty('--sidebar-border', '#e2e8f0')
      root.style.setProperty('--sidebar-scrollbar-thumb', 'rgba(0, 0, 0, 0.2)')
      root.style.setProperty('--sidebar-scrollbar-thumb-hover', 'rgba(0, 0, 0, 0.3)')
    } else {
      root.style.setProperty('--sidebar-bg', `linear-gradient(180deg, ${theme.primary} 0%, ${theme.secondary} 100%)`)
      root.style.setProperty('--sidebar-text', 'rgba(255, 255, 255, 0.9)')
      root.style.setProperty('--sidebar-text-muted', 'rgba(255, 255, 255, 0.6)')
      root.style.setProperty('--sidebar-item-hover', 'rgba(255, 255, 255, 0.1)')
      root.style.setProperty('--sidebar-border', 'rgba(255, 255, 255, 0.1)')
      root.style.setProperty('--sidebar-scrollbar-thumb', 'rgba(255, 255, 255, 0.2)')
      root.style.setProperty('--sidebar-scrollbar-thumb-hover', 'rgba(255, 255, 255, 0.3)')
    }

    root.setAttribute('data-sidebar-theme', sidebarTheme.value)
  }

  // 设置侧边栏主题
  const setSidebarTheme = (theme: SidebarTheme) => {
    sidebarTheme.value = theme
    localStorage.setItem('sidebar-theme', theme)
    applySidebarTheme()
  }

  // 更新Element Plus主题变量
  const updateElementPlusTheme = () => {
    const isDark = currentTheme.value === 'dark'

    // Element Plus CSS变量
    const root = document.documentElement
    if (isDark) {
      // 基础颜色
      root.style.setProperty('--el-bg-color', '#1E293B')
      root.style.setProperty('--el-bg-color-page', '#0F172A')
      root.style.setProperty('--el-bg-color-overlay', '#1E293B')
      root.style.setProperty('--el-bg-color-dark', '#1E293B')

      // 文字颜色
      root.style.setProperty('--el-text-color-primary', '#F1F5F9')
      root.style.setProperty('--el-text-color-regular', '#CBD5E1')
      root.style.setProperty('--el-text-color-secondary', '#94A3B8')
      root.style.setProperty('--el-text-color-placeholder', '#64748B')
      root.style.setProperty('--el-text-color-disabled', '#475569')

      // 边框颜色
      root.style.setProperty('--el-border-color', 'rgba(255, 255, 255, 0.1)')
      root.style.setProperty('--el-border-color-light', 'rgba(255, 255, 255, 0.08)')
      root.style.setProperty('--el-border-color-lighter', 'rgba(255, 255, 255, 0.05)')
      root.style.setProperty('--el-border-color-extra-light', 'rgba(255, 255, 255, 0.03)')
      root.style.setProperty('--el-border-color-dark', 'rgba(255, 255, 255, 0.15)')
      root.style.setProperty('--el-border-color-darker', 'rgba(255, 255, 255, 0.2)')

      // 填充颜色
      root.style.setProperty('--el-fill-color', 'rgba(255, 255, 255, 0.08)')
      root.style.setProperty('--el-fill-color-light', 'rgba(255, 255, 255, 0.05)')
      root.style.setProperty('--el-fill-color-lighter', 'rgba(255, 255, 255, 0.03)')
      root.style.setProperty('--el-fill-color-extra-light', 'rgba(255, 255, 255, 0.01)')
      root.style.setProperty('--el-fill-color-dark', 'rgba(0, 0, 0, 0.2)')
      root.style.setProperty('--el-fill-color-darker', 'rgba(0, 0, 0, 0.3)')
      root.style.setProperty('--el-fill-color-blank', '#1E293B')

      // 阴影
      root.style.setProperty('--el-box-shadow', '0 12px 32px 4px rgba(0, 0, 0, 0.36)')
      root.style.setProperty('--el-box-shadow-light', '0 0 12px rgba(0, 0, 0, 0.72)')
      root.style.setProperty('--el-box-shadow-lighter', '0 0 6px rgba(0, 0, 0, 0.54)')
      root.style.setProperty('--el-box-shadow-dark', '0 16px 48px 16px rgba(0, 0, 0, 0.72)')

      // 边框圆角
      root.style.setProperty('--el-border-radius-base', '8px')
      root.style.setProperty('--el-border-radius-small', '6px')
      root.style.setProperty('--el-border-radius-round', '20px')
      root.style.setProperty('--el-border-radius-circle', '100%')

      // 禁用状态
      root.style.setProperty('--el-disabled-bg-color', 'rgba(255, 255, 255, 0.03)')
      root.style.setProperty('--el-disabled-border-color', 'rgba(255, 255, 255, 0.05)')
      root.style.setProperty('--el-disabled-text-color', 'rgba(255, 255, 255, 0.25)')

      // 组件特定 - 输入框
      root.style.setProperty('--el-input-bg-color', '#1E293B')
      root.style.setProperty('--el-input-border-color', 'rgba(255, 255, 255, 0.1)')
      root.style.setProperty('--el-input-hover-border-color', 'rgba(255, 255, 255, 0.2)')
      root.style.setProperty('--el-input-focus-border-color', '#0EA5E9')
      root.style.setProperty('--el-input-placeholder-color', '#64748B')
      root.style.setProperty('--el-input-clear-color', '#94A3B8')
      root.style.setProperty('--el-input-icon-color', '#94A3B8')

      // 组件特定 - 选择器
      root.style.setProperty('--el-select-bg-color', '#1E293B')
      root.style.setProperty('--el-select-border-color', 'rgba(255, 255, 255, 0.1)')
      root.style.setProperty('--el-select-input-focus-border-color', '#0EA5E9')

      // 组件特定 - 下拉菜单
      root.style.setProperty('--el-dropdown-bg-color', '#1E293B')
      root.style.setProperty('--el-dropdown-menu-item-hover-fill', 'rgba(255, 255, 255, 0.08)')
      root.style.setProperty('--el-dropdown-menu-item-hover-color', '#F1F5F9')

      // 组件特定 - 弹出层
      root.style.setProperty('--el-popover-bg-color', '#1E293B')
      root.style.setProperty('--el-popover-border-color', 'rgba(255, 255, 255, 0.1)')

      // 组件特定 - 日期选择器
      root.style.setProperty('--el-datepicker-border-color', 'rgba(255, 255, 255, 0.1)')
      root.style.setProperty('--el-datepicker-inner-border-color', 'rgba(255, 255, 255, 0.05)')
      root.style.setProperty('--el-datepicker-inrange-bg-color', 'rgba(14, 165, 233, 0.2)')
      root.style.setProperty('--el-datepicker-inrange-hover-bg-color', 'rgba(14, 165, 233, 0.3)')
      root.style.setProperty('--el-datepicker-active-color', '#0EA5E9')
      root.style.setProperty('--el-datepicker-hover-text-color', '#F1F5F9')
      root.style.setProperty('--el-datepicker-header-color', '#94A3B8')

      // 组件特定 - 表格
      root.style.setProperty('--el-table-border-color', 'rgba(255, 255, 255, 0.08)')
      root.style.setProperty('--el-table-bg-color', '#1E293B')
      root.style.setProperty('--el-table-tr-bg-color', 'transparent')
      root.style.setProperty('--el-table-current-row-bg-color', 'rgba(14, 165, 233, 0.1)')
      root.style.setProperty('--el-table-header-bg-color', 'rgba(255, 255, 255, 0.03)')
      root.style.setProperty('--el-table-fixed-box-shadow', '0 0 10px rgba(0, 0, 0, 0.5)')
      root.style.setProperty('--el-table-row-hover-bg-color', 'rgba(255, 255, 255, 0.05)')

      // 组件特定 - 标签页
      root.style.setProperty('--el-tabs-active-color', '#0EA5E9')

      // 组件特定 - 按钮
      root.style.setProperty('--el-button-border-color', 'rgba(255, 255, 255, 0.2)')
      root.style.setProperty('--el-button-disabled-border-color', 'rgba(255, 255, 255, 0.1)')
      root.style.setProperty('--el-button-disabled-bg-color', 'rgba(255, 255, 255, 0.03)')
      root.style.setProperty('--el-button-disabled-text-color', 'rgba(255, 255, 255, 0.25)')

      // 组件特定 - 对话框
      root.style.setProperty('--el-dialog-bg-color', '#1E293B')

      // 组件特定 - Tag 标签
      // Success 标签 - 绿色
      root.style.setProperty('--el-tag-bg-color', 'rgba(16, 185, 129, 0.15)')
      root.style.setProperty('--el-tag-border-color', 'rgba(16, 185, 129, 0.3)')
      root.style.setProperty('--el-tag-text-color', '#34D399')
      root.style.setProperty('--el-tag-success-bg-color', 'rgba(16, 185, 129, 0.15)')
      root.style.setProperty('--el-tag-success-border-color', 'rgba(16, 185, 129, 0.3)')
      root.style.setProperty('--el-tag-success-text-color', '#34D399')
      // Warning 标签 - 橙色
      root.style.setProperty('--el-tag-warning-bg-color', 'rgba(245, 158, 11, 0.15)')
      root.style.setProperty('--el-tag-warning-border-color', 'rgba(245, 158, 11, 0.3)')
      root.style.setProperty('--el-tag-warning-text-color', '#FBBF24')
      // Danger 标签 - 红色
      root.style.setProperty('--el-tag-danger-bg-color', 'rgba(239, 68, 68, 0.15)')
      root.style.setProperty('--el-tag-danger-border-color', 'rgba(239, 68, 68, 0.3)')
      root.style.setProperty('--el-tag-danger-text-color', '#F87171')
      // Info 标签 - 蓝色
      root.style.setProperty('--el-tag-info-bg-color', 'rgba(59, 130, 246, 0.15)')
      root.style.setProperty('--el-tag-info-border-color', 'rgba(59, 130, 246, 0.3)')
      root.style.setProperty('--el-tag-info-text-color', '#60A5FA')
      // Primary 标签
      root.style.setProperty('--el-tag-primary-bg-color', 'rgba(14, 165, 233, 0.15)')
      root.style.setProperty('--el-tag-primary-border-color', 'rgba(14, 165, 233, 0.3)')
      root.style.setProperty('--el-tag-primary-text-color', '#38BDF8')

    } else {
      // 基础颜色
      root.style.setProperty('--el-bg-color', '#FFFFFF')
      root.style.setProperty('--el-bg-color-page', '#F8FAFC')
      root.style.setProperty('--el-bg-color-overlay', '#FFFFFF')
      root.style.setProperty('--el-bg-color-dark', '#F8FAFC')

      // 文字颜色
      root.style.setProperty('--el-text-color-primary', '#0F172A')
      root.style.setProperty('--el-text-color-regular', '#475569')
      root.style.setProperty('--el-text-color-secondary', '#94A3B8')
      root.style.setProperty('--el-text-color-placeholder', '#CBD5E1')
      root.style.setProperty('--el-text-color-disabled', '#E2E8F0')

      // 边框颜色
      root.style.setProperty('--el-border-color', '#E2E8F0')
      root.style.setProperty('--el-border-color-light', '#E2E8F0')
      root.style.setProperty('--el-border-color-lighter', '#EDF2F7')
      root.style.setProperty('--el-border-color-extra-light', '#F1F5F9')
      root.style.setProperty('--el-border-color-dark', '#CBD5E1')
      root.style.setProperty('--el-border-color-darker', '#94A3B8')

      // 填充颜色
      root.style.setProperty('--el-fill-color', '#F8FAFC')
      root.style.setProperty('--el-fill-color-light', '#F1F5F9')
      root.style.setProperty('--el-fill-color-lighter', '#F8FAFC')
      root.style.setProperty('--el-fill-color-extra-light', '#F8FAFC')
      root.style.setProperty('--el-fill-color-dark', '#E2E8F0')
      root.style.setProperty('--el-fill-color-darker', '#CBD5E1')
      root.style.setProperty('--el-fill-color-blank', '#FFFFFF')

      // 阴影
      root.style.setProperty('--el-box-shadow', '0 12px 32px 4px rgba(0, 0, 0, 0.08)')
      root.style.setProperty('--el-box-shadow-light', '0 0 12px rgba(0, 0, 0, 0.12)')
      root.style.setProperty('--el-box-shadow-lighter', '0 0 6px rgba(0, 0, 0, 0.08)')
      root.style.setProperty('--el-box-shadow-dark', '0 16px 48px 16px rgba(0, 0, 0, 0.16)')

      // 边框圆角
      root.style.setProperty('--el-border-radius-base', '8px')
      root.style.setProperty('--el-border-radius-small', '6px')
      root.style.setProperty('--el-border-radius-round', '20px')
      root.style.setProperty('--el-border-radius-circle', '100%')

      // 禁用状态
      root.style.setProperty('--el-disabled-bg-color', '#F1F5F9')
      root.style.setProperty('--el-disabled-border-color', '#E2E8F0')
      root.style.setProperty('--el-disabled-text-color', '#CBD5E1')

      // 组件特定 - 输入框
      root.style.setProperty('--el-input-bg-color', '#FFFFFF')
      root.style.setProperty('--el-input-border-color', '#E2E8F0')
      root.style.setProperty('--el-input-hover-border-color', '#CBD5E1')
      root.style.setProperty('--el-input-focus-border-color', '#0EA5E9')
      root.style.setProperty('--el-input-placeholder-color', '#CBD5E1')
      root.style.setProperty('--el-input-clear-color', '#94A3B8')
      root.style.setProperty('--el-input-icon-color', '#94A3B8')

      // 组件特定 - 选择器
      root.style.setProperty('--el-select-bg-color', '#FFFFFF')
      root.style.setProperty('--el-select-border-color', '#E2E8F0')
      root.style.setProperty('--el-select-input-focus-border-color', '#0EA5E9')

      // 组件特定 - 下拉菜单
      root.style.setProperty('--el-dropdown-bg-color', '#FFFFFF')
      root.style.setProperty('--el-dropdown-menu-item-hover-fill', '#F1F5F9')
      root.style.setProperty('--el-dropdown-menu-item-hover-color', '#0F172A')

      // 组件特定 - 弹出层
      root.style.setProperty('--el-popover-bg-color', '#FFFFFF')
      root.style.setProperty('--el-popover-border-color', '#E2E8F0')

      // 组件特定 - 日期选择器
      root.style.setProperty('--el-datepicker-border-color', '#E2E8F0')
      root.style.setProperty('--el-datepicker-inner-border-color', '#F1F5F9')
      root.style.setProperty('--el-datepicker-inrange-bg-color', 'rgba(14, 165, 233, 0.1)')
      root.style.setProperty('--el-datepicker-inrange-hover-bg-color', 'rgba(14, 165, 233, 0.15)')
      root.style.setProperty('--el-datepicker-active-color', '#0EA5E9')
      root.style.setProperty('--el-datepicker-hover-text-color', '#0F172A')
      root.style.setProperty('--el-datepicker-header-color', '#94A3B8')

      // 组件特定 - 表格
      root.style.setProperty('--el-table-border-color', '#E2E8F0')
      root.style.setProperty('--el-table-bg-color', '#FFFFFF')
      root.style.setProperty('--el-table-tr-bg-color', 'transparent')
      root.style.setProperty('--el-table-current-row-bg-color', 'rgba(14, 165, 233, 0.1)')
      root.style.setProperty('--el-table-header-bg-color', '#F8FAFC')
      root.style.setProperty('--el-table-fixed-box-shadow', '0 0 10px rgba(0, 0, 0, 0.15)')
      root.style.setProperty('--el-table-row-hover-bg-color', '#F1F5F9')

      // 组件特定 - 标签页
      root.style.setProperty('--el-tabs-active-color', '#0EA5E9')

      // 组件特定 - 按钮
      root.style.setProperty('--el-button-border-color', '#E2E8F0')
      root.style.setProperty('--el-button-disabled-border-color', '#E2E8F0')
      root.style.setProperty('--el-button-disabled-bg-color', '#F8FAFC')
      root.style.setProperty('--el-button-disabled-text-color', '#CBD5E1')

      // 组件特定 - 对话框
      root.style.setProperty('--el-dialog-bg-color', '#FFFFFF')

      // 组件特定 - Tag 标签
      // Success 标签 - 绿色
      root.style.setProperty('--el-tag-bg-color', '#F0FDF4')
      root.style.setProperty('--el-tag-border-color', '#BBF7D0')
      root.style.setProperty('--el-tag-text-color', '#059669')
      root.style.setProperty('--el-tag-success-bg-color', '#F0FDF4')
      root.style.setProperty('--el-tag-success-border-color', '#BBF7D0')
      root.style.setProperty('--el-tag-success-text-color', '#059669')
      // Warning 标签 - 橙色
      root.style.setProperty('--el-tag-warning-bg-color', '#FEF3C7')
      root.style.setProperty('--el-tag-warning-border-color', '#FDE68A')
      root.style.setProperty('--el-tag-warning-text-color', '#D97706')
      // Danger 标签 - 红色
      root.style.setProperty('--el-tag-danger-bg-color', '#FEE2E2')
      root.style.setProperty('--el-tag-danger-border-color', '#FECACA')
      root.style.setProperty('--el-tag-danger-text-color', '#DC2626')
      // Info 标签 - 蓝色
      root.style.setProperty('--el-tag-info-bg-color', '#DBEAFE')
      root.style.setProperty('--el-tag-info-border-color', '#BFDBFE')
      root.style.setProperty('--el-tag-info-text-color', '#2563EB')
      // Primary 标签
      root.style.setProperty('--el-tag-primary-bg-color', '#E0F2FE')
      root.style.setProperty('--el-tag-primary-border-color', '#BAE6FD')
      root.style.setProperty('--el-tag-primary-text-color', '#0284C7')
    }
  }

  // 切换主题模式
  const setTheme = (newMode: ThemeMode) => {
    mode.value = newMode
    localStorage.setItem('theme-mode', newMode)
    updateCurrentTheme()
  }

  // 切换到下一个主题
  const toggleTheme = () => {
    const modes: ThemeMode[] = ['light', 'dark', 'auto']
    const currentIndex = modes.indexOf(mode.value)
    const nextIndex = (currentIndex + 1) % modes.length
    setTheme(modes[nextIndex])
  }

  // 初始化
  const init = () => {
    // 监听系统主题变化
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
    mediaQuery.addEventListener('change', () => {
      if (mode.value === 'auto') {
        updateCurrentTheme()
      }
    })

    // 应用初始主题
    updateCurrentTheme()

    // 应用侧边栏主题
    applySidebarTheme()
  }

  return {
    mode,
    currentTheme,
    colors,
    sidebarTheme,
    setTheme,
    toggleTheme,
    setSidebarTheme,
    SIDEBAR_THEMES,
    init
  }
}, {
  persist: {
    key: 'health-theme',
    paths: ['mode']
  }
})
