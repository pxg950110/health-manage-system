// 慢性病管理路由（保留 patient 路由和重定向，病种详情已迁移到 special-disease）
export default [
  {
    path: 'chronic-disease',
    name: 'ChronicDisease',
    redirect: '/special-disease',
    meta: {
      title: 'chronicDisease.title',
      icon: 'Stethoscope',
      order: 3,
      showInMenu: false
    },
    children: [
      // 重定向到新的专病管理入口
      {
        path: 'list',
        name: 'ChronicDiseaseList',
        redirect: '/special-disease',
        meta: { showInMenu: false }
      },
      // 患者明细页（保留）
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
      // 科研汇总页（保留）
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
      // 专病配置页（保留向后兼容）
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
      // 组件库管理（保留）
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
    ]
  }
]
