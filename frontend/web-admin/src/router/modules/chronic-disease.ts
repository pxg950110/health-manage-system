// 专病管理路由
export default [
  {
    path: 'chronic-disease',
    name: 'ChronicDisease',
    redirect: '/chronic-disease/list',
    meta: {
      title: 'chronicDisease.title',
      icon: 'Stethoscope',
      order: 3
    },
    children: [
      // 专病列表页（统一入口）
      {
        path: 'list',
        name: 'ChronicDiseaseList',
        component: () => import('@/views/chronic-disease/list/index.vue'),
        meta: {
          title: '专病管理',
          icon: 'List',
          showInMenu: true
        }
      },
      // 动态专病详情页
      {
        path: ':code',
        name: 'ChronicDiseaseDetail',
        component: () => import('@/views/chronic-disease/disease/[code]/index.vue'),
        meta: {
          title: '专病详情',
          icon: 'Document',
          showInMenu: false,
          hidden: true
        }
      },
      // 动态专病患者列表
      {
        path: ':code/patients',
        name: 'ChronicDiseasePatients',
        component: () => import('@/views/chronic-disease/disease/[code]/patients.vue'),
        meta: {
          title: '患者列表',
          icon: 'User',
          showInMenu: false,
          hidden: true
        }
      },
      // 患者明细页
      {
        path: 'patient/:empi',
        name: 'ChronicDiseasePatientDetail',
        component: () => import('@/views/chronic-disease/patient/[empi]/index.vue'),
        meta: {
          title: '患者详情',
          icon: 'UserFilled',
          showInMenu: false,
          hidden: true
        }
      },
      // 科研汇总页
      {
        path: 'research',
        name: 'ChronicDiseaseResearch',
        component: () => import('@/views/chronic-disease/research/index.vue'),
        meta: {
          title: '科研汇总',
          icon: 'DataAnalysis',
          showInMenu: true
        }
      },
      // 专病配置页（新增/编辑）- 保留向后兼容
      {
        path: 'config/:id?',
        name: 'ChronicDiseaseConfig',
        component: () => import('@/views/chronic-disease/config/index.vue'),
        meta: {
          title: '专病配置',
          icon: 'Setting',
          showInMenu: false,
          hidden: true
        }
      },
      // 组件库管理
      {
        path: 'component-library',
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
        path: 'cards',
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
        path: 'stroke',
        name: 'StrokeManagement',
        component: () => import('@/views/chronic-disease/stroke/index.vue'),
        meta: {
          title: 'chronicDisease.stroke',
          icon: 'Brain',
          showInMenu: false // 改为不在菜单显示，通过统一列表访问
        }
      },
      // 慢阻肺
      {
        path: 'copd',
        name: 'COPDManagement',
        component: () => import('@/views/chronic-disease/copd/index.vue'),
        meta: {
          title: 'chronicDisease.copd',
          icon: 'Lungs',
          showInMenu: false
        }
      },
      // 高脂血症
      {
        path: 'hyperlipidemia',
        name: 'HyperlipidemiaManagement',
        component: () => import('@/views/chronic-disease/hyperlipidemia/index.vue'),
        meta: {
          title: 'chronicDisease.hyperlipidemia',
          icon: 'Cpu',
          showInMenu: false
        }
      },
      // 痛风
      {
        path: 'gout',
        name: 'GoutManagement',
        component: () => import('@/views/chronic-disease/gout/index.vue'),
        meta: {
          title: 'chronicDisease.gout',
          icon: 'Warning',
          showInMenu: false
        }
      },
      // 哮喘
      {
        path: 'asthma',
        name: 'AsthmaManagement',
        component: () => import('@/views/chronic-disease/asthma/index.vue'),
        meta: {
          title: 'chronicDisease.asthma',
          icon: 'WindPower',
          showInMenu: false
        }
      },
      // 慢性支气管炎
      {
        path: 'chronic-bronchitis',
        name: 'ChronicBronchitisManagement',
        component: () => import('@/views/chronic-disease/chronic-bronchitis/index.vue'),
        meta: {
          title: 'chronicDisease.chronicBronchitis',
          icon: 'Operation',
          showInMenu: false
        }
      },
      // 肺源性心脏病
      {
        path: 'cor-pulmonale',
        name: 'CorPulmonaleManagement',
        component: () => import('@/views/chronic-disease/cor-pulmonale/index.vue'),
        meta: {
          title: 'chronicDisease.corPulmonale',
          icon: 'Heart',
          showInMenu: false
        }
      },
      // 肺栓塞
      {
        path: 'pulmonary-embolism',
        name: 'PulmonaryEmbolismManagement',
        component: () => import('@/views/chronic-disease/pulmonary-embolism/index.vue'),
        meta: {
          title: 'chronicDisease.pulmonaryEmbolism',
          icon: 'Promotion',
          showInMenu: false
        }
      },
      // 慢性乙型肝炎
      {
        path: 'hepatitis-b',
        name: 'HepatitisBManagement',
        component: () => import('@/views/chronic-disease/hepatitis-b/index.vue'),
        meta: {
          title: 'chronicDisease.hepatitisB',
          icon: 'Operation',
          showInMenu: false
        }
      },
      // 骨质疏松症
      {
        path: 'osteoporosis',
        name: 'OsteoporosisManagement',
        component: () => import('@/views/chronic-disease/osteoporosis/index.vue'),
        meta: {
          title: 'chronicDisease.osteoporosis',
          icon: 'Trophy',
          showInMenu: false
        }
      },
      // 类风湿关节炎
      {
        path: 'rheumatoid-arthritis',
        name: 'RheumatoidArthritisManagement',
        component: () => import('@/views/chronic-disease/rheumatoid-arthritis/index.vue'),
        meta: {
          title: 'chronicDisease.rheumatoidArthritis',
          icon: 'Pointer',
          showInMenu: false
        }
      },
      // 甲状腺疾病
      {
        path: 'thyroid',
        name: 'ThyroidManagement',
        component: () => import('@/views/chronic-disease/thyroid/index.vue'),
        meta: {
          title: 'chronicDisease.thyroid',
          icon: 'Connection',
          showInMenu: false
        }
      },
      // 慢性肾脏病
      {
        path: 'kidney',
        name: 'KidneyManagement',
        component: () => import('@/views/chronic-disease/kidney/index.vue'),
        meta: {
          title: 'chronicDisease.kidney',
          icon: 'Filter',
          showInMenu: false
        }
      }
    ]
  }
]
