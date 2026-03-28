import { DataBoard, Collection, Document, FirstAidKit, DataAnalysis, Grid, Cpu, Setting } from '@element-plus/icons-vue'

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
    title: '', // No group title for overview
    items: [
      {
        path: '/config-center/dashboard',
        title: 'configCenter.dashboard',
        icon: 'DataBoard'
      }
    ]
  },
  {
    title: 'configCenter.groups.basic',
    items: [
      {
        path: '/config-center/dictionary',
        title: 'configCenter.dictionary',
        icon: 'Collection'
      },
      {
        path: '/config-center/guideline',
        title: 'configCenter.guideline',
        icon: 'Document'
      }
    ]
  },
  {
    title: 'configCenter.groups.business',
    items: [
      {
        path: '/config-center/chronic-disease',
        title: 'configCenter.chronicDisease',
        icon: 'FirstAidKit'
      },
      {
        path: '/config-center/cdr-model',
        title: 'configCenter.cdrModel',
        icon: 'DataAnalysis'
      },
      {
        path: '/config-center/table-model',
        title: 'configCenter.tableModel',
        icon: 'Grid'
      },
      {
        path: '/config-center/ai-model',
        title: 'configCenter.aiModel',
        icon: 'Cpu'
      }
    ]
  },
  {
    title: 'configCenter.groups.system',
    items: [
      {
        path: '/config-center/settings',
        title: 'configCenter.settings',
        icon: 'Setting'
      }
    ]
  }
]

