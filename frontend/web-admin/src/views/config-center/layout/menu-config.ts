import {
  DataBoard,
  Collection,
  Document,
  FirstAidKit,
  DataAnalysis,
  Grid,
  Cpu,
  Setting,
  ChatDotRound,
  OfficeBuilding,
  User,
  Connection,
  DataLine
} from '@element-plus/icons-vue'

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
        title: 'configCenter.nav.dashboard',
        icon: 'DataBoard'
      }
    ]
  },
  {
    title: 'configCenter.groups.basic',
    items: [
      {
        path: '/config-center/dictionary',
        title: 'configCenter.nav.dictionary',
        icon: 'Collection'
      },
      {
        path: '/config-center/terminology',
        title: 'configCenter.nav.terminology',
        icon: 'ChatDotRound'
      },
      {
        path: '/config-center/tag-management',
        title: 'configCenter.nav.tagManagement',
        icon: 'Collection'
      },
      {
        path: '/config-center/guideline',
        title: 'configCenter.nav.guideline',
        icon: 'Document'
      }
    ]
  },
  {
    title: 'configCenter.groups.business',
    items: [
      {
        path: '/config-center/chronic-disease',
        title: 'configCenter.nav.chronicDisease',
        icon: 'FirstAidKit'
      },
      {
        path: '/config-center/cdr-model',
        title: 'configCenter.nav.cdrModel',
        icon: 'DataAnalysis'
      },
      {
        path: '/config-center/table-model',
        title: 'configCenter.nav.tableModel',
        icon: 'Grid'
      },
      {
        path: '/config-center/ai-model',
        title: 'configCenter.nav.aiModel',
        icon: 'Cpu'
      },
      {
        path: '/config-center/followup-template',
        title: 'configCenter.nav.followupTemplate',
        icon: 'Document'
      }
    ]
  },
  {
    title: 'configCenter.groups.organization',
    items: [
      {
        path: '/config-center/department',
        title: 'configCenter.nav.department',
        icon: 'OfficeBuilding'
      },
      {
        path: '/config-center/staff',
        title: 'configCenter.nav.staff',
        icon: 'User'
      }
    ]
  },
  {
    title: 'configCenter.groups.system',
    items: [
      {
        path: '/config-center/empi',
        title: 'configCenter.nav.empi',
        icon: 'Connection'
      },
      {
        path: '/config-center/statistics',
        title: 'configCenter.nav.statistics',
        icon: 'DataLine'
      },
      {
        path: '/config-center/settings',
        title: 'configCenter.nav.settings',
        icon: 'Setting'
      }
    ]
  }
]
