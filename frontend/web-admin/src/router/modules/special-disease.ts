// 专病管理路由（统一入口）
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: 'special-disease',
    name: 'SpecialDisease',
    meta: { title: '专病管理', icon: 'Stethoscope', order: 3 },
    redirect: '/special-disease',
    children: [
      {
        path: '',
        name: 'SpecialDiseaseIndex',
        component: () => import('@/views/special-disease/index.vue'),
        meta: { title: '专病管理中心', showInMenu: true },
      },
      {
        path: 'records',
        name: 'SpecialDiseaseRecords',
        component: () => import('@/views/special-disease/records/index.vue'),
        meta: { title: '专病档案', showInMenu: true },
      },
      {
        path: 'records/:id',
        name: 'SpecialDiseaseRecordDetail',
        component: () => import('@/views/special-disease/records/Detail.vue'),
        meta: { title: '档案详情', showInMenu: false },
      },
      {
        path: 'types',
        name: 'SpecialDiseaseTypes',
        component: () => import('@/views/special-disease/types/index.vue'),
        meta: { title: '专病类型配置', showInMenu: true },
      },
      {
        path: 'disease/:code',
        name: 'SpecialDiseaseByType',
        component: () => import('@/views/special-disease/disease/DiseaseDetail.vue'),
        meta: { title: '病种详情', showInMenu: false },
      },
    ],
  },
]

export default routes
