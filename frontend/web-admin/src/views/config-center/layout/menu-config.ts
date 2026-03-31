import type { RouteRecordRaw } from 'vue-router'

export interface SubNavItem {
  path: string
  title: string
  icon: string
}

export const subNavItems: SubNavItem[] = [
  {
    path: '/config-center/dictionary',
    title: 'configCenter.nav.dictionary.list',
    icon: 'BookOpen'
  },
  {
    path: '/config-center/guideline',
    title: 'configCenter.nav.guideline.list',
    icon: 'FileText'
  },
  {
    path: '/config-center/chronic-disease',
    title: 'configCenter.nav.chronicDisease',
    icon: 'HeartPulse'
  },
  {
    path: '/config-center/cdr-model',
    title: 'configCenter.nav.cdrModel',
    icon: 'Database'
  },
  {
    path: '/config-center/terminology',
    title: 'configCenter.nav.terminology',
    icon: 'Languages'
  },
  {
    path: '/config-center/department',
    title: 'configCenter.nav.department',
    icon: 'Building2'
  },
  {
    path: '/config-center/staff',
    title: 'configCenter.nav.staff',
    icon: 'Users'
  }
]

// 保持向后兼容
export interface MenuItem {
  path: string
  title: string
  icon: string
  badge?: string
  children?: MenuItem[]
}

export interface MenuGroup {
  title?: string
  items: MenuItem[]
}

export const menuItems: MenuGroup[] = [
  {
    items: subNavItems
  }
]
