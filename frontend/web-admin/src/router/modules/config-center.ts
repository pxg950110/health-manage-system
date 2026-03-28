// 配置中心路由
export default [
  {
    path: 'config-center',
    name: 'ConfigCenter',
    component: () => import('@/views/config-center/layout/ConfigCenterLayout.vue'),
    redirect: '/config-center/dashboard',
    meta: {
      title: 'configCenter.title',
      icon: 'Setting',
      order: 10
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
      // 设置
      {
        path: 'settings',
        name: 'ConfigCenterSettings',
        component: () => import('@/views/config-center/settings/index.vue'),
        meta: {
          title: 'configCenter.settings',
          icon: 'Tools',
          showInMenu: true,
          order: 8
        }
      }
    ]
  }
]
