// 配置中心路由
export default [
  {
    path: 'config-center',
    name: 'ConfigCenter',
    component: () => import('@/views/config-center/layout/ConfigCenterLayout.vue'),
    redirect: '/config-center/dashboard',
    meta: {
      title: 'configCenter.title',
      icon: 'Settings',
      order: 10,
      hideChildrenInMenu: true
    },
    children: [
      // Dashboard 概览
      {
        path: '',
        name: 'ConfigCenterDashboardIndex',
        component: () => import('@/views/config-center/dashboard/index.vue'),
        meta: {
          title: 'configCenter.dashboard',
          icon: 'DataBoard',
          showInMenu: false,
          hidden: true
        }
      },
      {
        path: 'dashboard',
        name: 'ConfigCenterDashboard',
        component: () => import('@/views/config-center/dashboard/index.vue'),
        meta: {
          title: 'configCenter.dashboard',
          icon: 'DataBoard',
          showInMenu: true,
          order: 1
        }
      },
      // 字典列表
      {
        path: 'dictionary',
        name: 'DictionaryList',
        component: () => import('@/views/config-center/dictionary/list/index.vue'),
        meta: {
          title: 'configCenter.dictionary.list',
          icon: 'Collection',
          showInMenu: true,
          order: 2
        }
      },
      // 字典详情
      {
        path: 'dictionary/:code',
        name: 'DictionaryDetail',
        component: () => import('@/views/config-center/dictionary/detail/index.vue'),
        meta: {
          title: 'configCenter.dictionary.detail',
          icon: 'Document',
          showInMenu: false,
          hidden: true
        }
      },
      // 指南列表
      {
        path: 'guideline',
        name: 'GuidelineList',
        component: () => import('@/views/config-center/guideline/list/index.vue'),
        meta: {
          title: 'configCenter.guideline.list',
          icon: 'Reading',
          showInMenu: true,
          order: 3
        }
      },
      // 指南详情
      {
        path: 'guideline/:id',
        name: 'GuidelineDetail',
        component: () => import('@/views/config-center/guideline/detail/index.vue'),
        meta: {
          title: 'configCenter.guideline.detail',
          icon: 'Document',
          showInMenu: false,
          hidden: true
        }
      },
      // 指南编辑
      {
        path: 'guideline/:id/edit',
        name: 'GuidelineEditor',
        component: () => import('@/views/config-center/guideline/editor/index.vue'),
        meta: {
          title: 'configCenter.guideline.editor',
          icon: 'Edit',
          showInMenu: false,
          hidden: true
        }
      },
      // 专病配置（复用现有模块）
      {
        path: 'chronic-disease',
        name: 'ChronicDiseaseConfig',
        component: () => import('@/views/config/ChronicDiseaseConfig/index.vue'),
        meta: {
          title: 'configCenter.chronicDisease',
          icon: 'FirstAidKit',
          showInMenu: true,
          order: 4
        }
      },
      // CDR 模型配置（复用现有模块）
      {
        path: 'cdr-model',
        name: 'CdrModelConfig',
        component: () => import('@/views/config/CdrModel/index.vue'),
        meta: {
          title: 'configCenter.cdrModel',
          icon: 'DataAnalysis',
          showInMenu: true,
          order: 5
        }
      },
      // 表模型配置（复用现有模块）
      {
        path: 'table-model',
        name: 'TableModelConfig',
        component: () => import('@/views/config/TableModel/index.vue'),
        meta: {
          title: 'configCenter.tableModel',
          icon: 'Grid',
          showInMenu: true,
          order: 6
        }
      },
      // AI 模型配置（复用现有模块）
      {
        path: 'ai-model',
        name: 'AiModelConfig',
        component: () => import('@/views/config/AiModel/index.vue'),
        meta: {
          title: 'configCenter.aiModel',
          icon: 'Cpu',
          showInMenu: true,
          order: 7
        }
      },
      // 术语管理（从设置迁移）
      {
        path: 'terminology',
        name: 'ConfigCenterTerminology',
        component: () => import('@/views/config-center/terminology/index.vue'),
        meta: {
          title: 'configCenter.nav.terminology',
          icon: 'Reading',
          showInMenu: true,
          order: 8
        }
      },
      // 标签管理（从设置迁移）
      {
        path: 'tag-management',
        name: 'ConfigCenterTagManagement',
        component: () => import('@/views/TagManagementPage.vue'),
        meta: {
          title: 'configCenter.nav.tagManagement',
          icon: 'PriceTag',
          showInMenu: true,
          order: 9
        }
      },
      // 随访模板管理（从设置迁移）
      {
        path: 'followup-template',
        name: 'ConfigCenterFollowupTemplate',
        component: () => import('@/views/follow-up/template-list.vue'),
        meta: {
          title: 'configCenter.nav.followupTemplate',
          icon: 'Tickets',
          showInMenu: true,
          order: 10
        }
      },
      // 部门管理（从设置迁移）
      {
        path: 'department',
        name: 'ConfigCenterDepartment',
        component: () => import('@/views/DepartmentManagement.vue'),
        meta: {
          title: 'configCenter.nav.department',
          icon: 'OfficeBuilding',
          showInMenu: true,
          order: 11
        }
      },
      // 员工管理（从设置迁移）
      {
        path: 'staff',
        name: 'ConfigCenterStaff',
        component: () => import('@/views/StaffManagement.vue'),
        meta: {
          title: 'configCenter.nav.staff',
          icon: 'Avatar',
          showInMenu: true,
          order: 12
        }
      },
      // 主索引管理（从设置迁移）
      {
        path: 'empi',
        name: 'ConfigCenterEmpi',
        component: () => import('@/views/EmpiManagement.vue'),
        meta: {
          title: 'configCenter.nav.empi',
          icon: 'UserFilled',
          showInMenu: true,
          order: 13
        }
      },
      // 数据统计（从设置迁移）
      {
        path: 'statistics',
        name: 'ConfigCenterStatistics',
        component: () => import('@/views/StatisticsPage.vue'),
        meta: {
          title: 'configCenter.nav.statistics',
          icon: 'TrendCharts',
          showInMenu: true,
          order: 14
        }
      },
      // 设置
      {
        path: 'settings',
        name: 'ConfigCenterSettings',
        component: () => import('@/views/config-center/settings/index.vue'),
        meta: {
          title: 'configCenter.nav.settings',
          icon: 'Tools',
          showInMenu: true,
          order: 15
        }
      }
    ]
  }
]
