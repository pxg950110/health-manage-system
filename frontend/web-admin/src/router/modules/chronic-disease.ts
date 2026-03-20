// 专病管理路由
export default [
  {
    path: '/chronic-disease',
    name: 'ChronicDisease',
    meta: {
      title: 'chronicDisease.title',
      icon: 'Stethoscope',
      order: 3
    },
    children: [
      // 专病配置列表页（新增）
      {
        path: '/chronic-disease/list',
        name: 'ChronicDiseaseList',
        component: () => import('@/views/chronic-disease/list/index.vue'),
        meta: {
          title: '专病配置管理',
          icon: 'List',
          showInMenu: true
        }
      },
      // 专病配置页（新增/编辑）
      {
        path: '/chronic-disease/config/:id?',
        name: 'ChronicDiseaseConfig',
        component: () => import('@/views/chronic-disease/config/index.vue'),
        meta: {
          title: '专病配置',
          icon: 'Setting',
          showInMenu: false,
          hidden: true
        }
      },
      // 组件库管理（新增）
      {
        path: '/chronic-disease/component-library',
        name: 'ComponentLibrary',
        component: () => import('@/views/chronic-disease/component-library/index.vue'),
        meta: {
          title: '组件库管理',
          icon: 'Grid',
          showInMenu: true
        }
      },
      // 旧的卡片视图（保留）
      {
        path: '/chronic-disease-cards',
        name: 'ChronicDiseaseCards',
        component: () => import('@/views/chronic-disease/index.vue'),
        meta: {
          title: 'chronicDisease.cards',
          icon: 'Grid',
          showInMenu: false,
          hidden: true
        }
      },
      // 脑卒中
      {
        path: '/chronic-disease/stroke',
        name: 'StrokeManagement',
        component: () => import('@/views/chronic-disease/stroke/index.vue'),
        meta: {
          title: 'chronicDisease.stroke',
          icon: 'Brain',
          showInMenu: true
        }
      },
      // 慢阻肺
      {
        path: '/chronic-disease/copd',
        name: 'COPDManagement',
        component: () => import('@/views/chronic-disease/copd/index.vue'),
        meta: {
          title: 'chronicDisease.copd',
          icon: 'Lungs',
          showInMenu: true
        }
      },
      // 高脂血症
      {
        path: '/chronic-disease/hyperlipidemia',
        name: 'HyperlipidemiaManagement',
        component: () => import('@/views/chronic-disease/hyperlipidemia/index.vue'),
        meta: {
          title: 'chronicDisease.hyperlipidemia',
          icon: 'Cpu',
          showInMenu: true
        }
      },
      // 痛风
      {
        path: '/chronic-disease/gout',
        name: 'GoutManagement',
        component: () => import('@/views/chronic-disease/gout/index.vue'),
        meta: {
          title: 'chronicDisease.gout',
          icon: 'Warning',
          showInMenu: true
        }
      },
      // 哮喘
      {
        path: '/chronic-disease/asthma',
        name: 'AsthmaManagement',
        component: () => import('@/views/chronic-disease/asthma/index.vue'),
        meta: {
          title: 'chronicDisease.asthma',
          icon: 'WindPower',
          showInMenu: true
        }
      },
      // 慢性支气管炎
      {
        path: '/chronic-disease/chronic-bronchitis',
        name: 'ChronicBronchitisManagement',
        component: () => import('@/views/chronic-disease/chronic-bronchitis/index.vue'),
        meta: {
          title: 'chronicDisease.chronicBronchitis',
          icon: 'Operation',
          showInMenu: true
        }
      },
      // 肺源性心脏病
      {
        path: '/chronic-disease/cor-pulmonale',
        name: 'CorPulmonaleManagement',
        component: () => import('@/views/chronic-disease/cor-pulmonale/index.vue'),
        meta: {
          title: 'chronicDisease.corPulmonale',
          icon: 'Heart',
          showInMenu: true
        }
      },
      // 肺栓塞
      {
        path: '/chronic-disease/pulmonary-embolism',
        name: 'PulmonaryEmbolismManagement',
        component: () => import('@/views/chronic-disease/pulmonary-embolism/index.vue'),
        meta: {
          title: 'chronicDisease.pulmonaryEmbolism',
          icon: 'Promotion',
          showInMenu: true
        }
      },
      // 慢性乙型肝炎
      {
        path: '/chronic-disease/hepatitis-b',
        name: 'HepatitisBManagement',
        component: () => import('@/views/chronic-disease/hepatitis-b/index.vue'),
        meta: {
          title: 'chronicDisease.hepatitisB',
          icon: 'Operation',
          showInMenu: true
        }
      },
      // 骨质疏松症
      {
        path: '/chronic-disease/osteoporosis',
        name: 'OsteoporosisManagement',
        component: () => import('@/views/chronic-disease/osteoporosis/index.vue'),
        meta: {
          title: 'chronicDisease.osteoporosis',
          icon: 'Trophy',
          showInMenu: true
        }
      },
      // 类风湿关节炎
      {
        path: '/chronic-disease/rheumatoid-arthritis',
        name: 'RheumatoidArthritisManagement',
        component: () => import('@/views/chronic-disease/rheumatoid-arthritis/index.vue'),
        meta: {
          title: 'chronicDisease.rheumatoidArthritis',
          icon: 'Pointer',
          showInMenu: true
        }
      },
      // 甲状腺疾病
      {
        path: '/chronic-disease/thyroid',
        name: 'ThyroidManagement',
        component: () => import('@/views/chronic-disease/thyroid/index.vue'),
        meta: {
          title: 'chronicDisease.thyroid',
          icon: 'Connection',
          showInMenu: true
        }
      },
      // 慢性肾脏病
      {
        path: '/chronic-disease/kidney',
        name: 'KidneyManagement',
        component: () => import('@/views/chronic-disease/kidney/index.vue'),
        meta: {
          title: 'chronicDisease.kidney',
          icon: 'Filter',
          showInMenu: true
        }
      }
    ]
  }
]
