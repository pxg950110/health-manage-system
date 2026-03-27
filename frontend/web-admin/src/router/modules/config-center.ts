// 配置中心路由模块
import type { RouteRecordRaw } from 'vue-router'

const configCenterRoutes: RouteRecordRaw[] = [
  {
    path: '/config-center',
    name: 'ConfigCenter',
    component: () => import('@/layouts/ConfigCenterLayout.vue'),
    redirect: '/config-center/dashboard',
    meta: {
      title: 'configCenter.title',
      icon: 'Setting',
      order: 5
    },
    children: [
      // 概览仪表盘
      {
        path: 'dashboard',
        name: 'ConfigCenterDashboard',
        component: () => import('@/views/config-center/Dashboard.vue'),
        meta: {
          title: 'configCenter.dashboard',
          icon: 'DataBoard',
          showInMenu: true,
          order: 0
        }
      },
      // 数据字典管理
      {
        path: 'dictionary',
        name: 'ConfigCenterDictionary',
        redirect: '/config-center/dictionary/list',
        meta: {
          title: 'configCenter.dictionary',
          icon: 'Collection',
          showInMenu: true,
          order: 1
        },
        children: [
          {
            path: 'list',
            name: 'DictionaryList',
            component: () => import('@/views/config-center/dictionary/DictionaryList.vue'),
            meta: {
              title: 'configCenter.dictionaryList',
              icon: 'List',
              showInMenu: true
            }
          },
          {
            path: ':code',
            name: 'DictionaryDetail',
            component: () => import('@/views/config-center/dictionary/DictionaryDetail.vue'),
            meta: {
              title: 'configCenter.dictionaryDetail',
              icon: 'Document',
              showInMenu: false,
              hidden: true
            }
          }
        ]
      },
      // 指南文件管理
      {
        path: 'guideline',
        name: 'ConfigCenterGuideline',
        redirect: '/config-center/guideline/list',
        meta: {
          title: 'configCenter.guideline',
          icon: 'Notebook',
          showInMenu: true,
          order: 2
        },
        children: [
          {
            path: 'list',
            name: 'GuidelineList',
            component: () => import('@/views/config-center/guideline/GuidelineList.vue'),
            meta: {
              title: 'configCenter.guidelineList',
              icon: 'List',
              showInMenu: true
            }
          },
          {
            path: ':id',
            name: 'GuidelineDetail',
            component: () => import('@/views/config-center/guideline/GuidelineDetail.vue'),
            meta: {
              title: 'configCenter.guidelineDetail',
              icon: 'Document',
              showInMenu: false,
              hidden: true
            }
          },
          {
            path: ':id/edit',
            name: 'GuidelineEdit',
            component: () => import('@/views/config-center/guideline/GuidelineEditor.vue'),
            meta: {
              title: 'configCenter.guidelineEdit',
              icon: 'Edit',
              showInMenu: false,
              hidden: true
            }
          }
        ]
      },
      // 专病配置（整合现有）
      {
        path: 'chronic-disease',
        name: 'ConfigCenterChronicDisease',
        component: () => import('@/views/config/ChronicDiseaseConfig/index.vue'),
        meta: {
          title: 'configCenter.chronicDisease',
          icon: 'FirstAidKit',
          showInMenu: true,
          order: 3
        }
      },
      // CDR模型配置（整合现有）
      {
        path: 'cdr-model',
        name: 'ConfigCenterCdrModel',
        component: () => import('@/views/config/CdrModel/index.vue'),
        meta: {
          title: 'configCenter.cdrModel',
          icon: 'Database',
          showInMenu: true,
          order: 4
        }
      },
      // 表模型配置（整合现有）
      {
        path: 'table-model',
        name: 'ConfigCenterTableModel',
        component: () => import('@/views/config/TableModel/index.vue'),
        meta: {
          title: 'configCenter.tableModel',
          icon: 'Grid',
          showInMenu: true,
          order: 5
        }
      },
      // AI模型配置（整合现有）
      {
        path: 'ai-model',
        name: 'ConfigCenterAiModel',
        component: () => import('@/views/config/AiModel/index.vue'),
        meta: {
          title: 'configCenter.aiModel',
          icon: 'Cpu',
          showInMenu: true,
          order: 6
        }
      },
      // 全局设置
      {
        path: 'settings',
        name: 'ConfigCenterSettings',
        component: () => import('@/views/config-center/Settings.vue'),
        meta: {
          title: 'configCenter.settings',
          icon: 'Tools',
          showInMenu: true,
          order: 7
        }
      }
    ]
  },
  // 旧路径重定向（向后兼容）
  {
    path: '/config/table-models',
    redirect: '/config-center/table-model'
  },
  {
    path: '/config/cdr-models',
    redirect: '/config-center/cdr-model'
  },
  {
    path: '/config/ai-models',
    redirect: '/config-center/ai-model'
  },
  {
    path: '/config/chronic-disease',
    redirect: '/config-center/chronic-disease'
  }
]

export default configCenterRoutes
