// 配置管理路由
export default [
  {
    path: '/config',
    name: 'Config',
    meta: {
      title: '配置管理',
      icon: 'Setting',
      order: 5
    },
    children: [
      {
        path: '/config/table-models',
        name: 'TableModels',
        component: () => import('@/views/config/TableModel/index.vue'),
        meta: {
          title: '表模型管理',
          icon: 'Grid'
        }
      },
      {
        path: '/config/cdr-models',
        name: 'CdrModels',
        component: () => import('@/views/config/CdrModel/index.vue'),
        meta: {
          title: 'CDR模型管理',
          icon: 'Database'
        }
      },
      {
        path: '/config/ai-models',
        name: 'AiModels',
        component: () => import('@/views/config/AiModel/index.vue'),
        meta: {
          title: 'AI模型管理',
          icon: 'Cpu'
        }
      },
      {
        path: '/config/chronic-disease',
        name: 'ChronicDiseaseConfig',
        component: () => import('@/views/config/ChronicDiseaseConfig/index.vue'),
        meta: {
          title: '专病配置',
          icon: 'FirstAidKit'
        }
      },
      {
        path: '/config/system',
        name: 'SystemConfig',
        component: () => import('@/views/config/SystemConfig/index.vue'),
        meta: {
          title: '系统配置',
          icon: 'Tools'
        }
      }
    ]
  }
]
