import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

export interface MenuRoute extends RouteRecordRaw {
  meta?: {
    title?: string
    icon?: string
    showInMenu?: boolean
    order?: number
    children?: MenuRoute[]
  }
}

const routes: MenuRoute[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { showInMenu: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { showInMenu: false }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: {
          title: 'nav.dashboard',
          icon: 'HomeFilled',
          showInMenu: true,
          order: 1
        }
      },
      {
        path: 'patient',
        name: 'PatientList',
        component: () => import('@/views/patient/index.vue'),
        meta: {
          title: 'nav.patientManagement',
          icon: 'User',
          showInMenu: true,
          order: 2
        }
      },
      {
        path: 'patient/:id',
        name: 'PatientDetail',
        component: () => import('@/views/patient/detail.vue'),
        meta: {
          title: 'patient.patientDetail',
          showInMenu: false
        }
      },
      {
        path: 'chronic',
        name: 'ChronicList',
        component: () => import('@/views/chronic/index.vue'),
        meta: {
          title: 'nav.chronicManagement',
          icon: 'FirstAidKit',
          showInMenu: true,
          order: 3
        }
      },
      {
        path: 'chronic/:id',
        name: 'ChronicDetail',
        component: () => import('@/views/chronic/detail.vue'),
        meta: {
          title: 'chronic.detailTitle',
          showInMenu: false
        }
      },
      {
        path: 'followup',
        name: 'FollowUpList',
        component: () => import('@/views/followup/index.vue'),
        meta: {
          title: 'nav.followUpManagement',
          icon: 'Calendar',
          showInMenu: true,
          order: 4
        }
      },
      {
        path: 'followup/:id',
        name: 'FollowUpRecord',
        component: () => import('@/views/followup/record.vue'),
        meta: {
          title: 'followup.detailTitle',
          showInMenu: false
        }
      },
      {
        path: 'questionnaire',
        name: 'QuestionnaireList',
        component: () => import('@/views/questionnaire/index.vue'),
        meta: {
          title: 'nav.questionnaireManagement',
          icon: 'Document',
          showInMenu: true,
          order: 5
        }
      },
      {
        path: 'questionnaire/fill/:id',
        name: 'QuestionnaireFill',
        component: () => import('@/views/questionnaire/fill.vue'),
        meta: {
          title: 'questionnaire.fillQuestionnaire',
          showInMenu: false
        }
      },
      {
        path: 'health-exam',
        name: 'HealthExam',
        component: () => import('@/views/HealthExamPage.vue'),
        meta: {
          title: 'nav.patientRecords',
          icon: 'DocumentChecked',
          showInMenu: true,
          order: 4
        }
      },
      {
        path: 'health-records',
        name: 'HealthRecords',
        component: () => import('@/views/HealthRecords.vue'),
        meta: {
          title: 'nav.healthRecords',
          icon: 'Files',
          showInMenu: true,
          order: 5
        }
      },
      {
        path: 'ai-analysis',
        name: 'AIAnalysis',
        component: () => import('@/views/AIAnalysis.vue'),
        meta: {
          title: 'nav.aiAnalysis',
          icon: 'MagicStick',
          showInMenu: true,
          order: 6
        }
      },
      {
        path: 'rbac-management',
        name: 'RbacManagement',
        component: () => import('@/views/RbacManagement.vue'),
        meta: {
          title: 'nav.rbacManagement',
          icon: 'UserFilled',
          showInMenu: true,
          order: 7
        }
      },
      {
        path: 'settings',
        name: 'Settings',
        meta: {
          title: 'nav.settings',
          icon: 'Setting',
          showInMenu: true,
          order: 8
        },
        children: [
          {
            path: 'terminology',
            name: 'Terminology',
            component: () => import('@/views/TerminologyManagement.vue'),
            meta: {
              title: 'nav.terminology',
              icon: 'Collection',
              showInMenu: true,
              order: 1
            }
          },
          {
            path: 'tag-management',
            name: 'TagManagementPage',
            component: () => import('@/views/TagManagementPage.vue'),
            meta: {
              title: 'nav.tagManagement',
              icon: 'PriceTag',
              showInMenu: true,
              order: 2
            }
          },
          {
            path: 'department-management',
            name: 'DepartmentManagement',
            component: () => import('@/views/DepartmentManagement.vue'),
            meta: {
              title: 'nav.departmentManagement',
              icon: 'OfficeBuilding',
              showInMenu: true,
              order: 3
            }
          },
          {
            path: 'staff-management',
            name: 'StaffManagement',
            component: () => import('@/views/StaffManagement.vue'),
            meta: {
              title: 'nav.staffManagement',
              icon: 'Avatar',
              showInMenu: true,
              order: 4
            }
          },
          {
            path: 'diagnosis-dictionary',
            name: 'DiagnosisDictionary',
            component: () => import('@/views/DiagnosisDictionary.vue'),
            meta: {
              title: 'nav.diagnosisDictionary',
              icon: 'Document',
              showInMenu: true,
              order: 5
            }
          },
          {
            path: 'operation-dictionary',
            name: 'OperationDictionary',
            component: () => import('@/views/OperationDictionary.vue'),
            meta: {
              title: 'nav.operationDictionary',
              icon: 'Edit',
              showInMenu: true,
              order: 6
            }
          },
          {
            path: 'empi-management',
            name: 'EmpiManagement',
            component: () => import('@/views/EmpiManagement.vue'),
            meta: {
              title: 'nav.empiManagement',
              icon: 'UserFilled',
              showInMenu: true,
              order: 7
            }
          },
          {
            path: 'statistics',
            name: 'Statistics',
            component: () => import('@/views/StatisticsPage.vue'),
            meta: {
              title: 'nav.statistics',
              icon: 'TrendCharts',
              showInMenu: true,
              order: 8
            }
          },
          {
            path: 'system-settings',
            name: 'SystemSettings',
            component: () => import('@/views/SystemSettings.vue'),
            meta: {
              title: 'nav.systemSettings',
              icon: 'Tools',
              showInMenu: true,
              order: 9
            }
          }
        ]
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: {
          title: 'nav.userCenter',
          icon: 'User',
          showInMenu: false,
          order: 9
        }
      },
      {
        path: 'questionnaires',
        name: 'Questionnaires',
        component: () => import('@/views/Questionnaires.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'questionnaire/:id',
        name: 'QuestionnaireDetail',
        component: () => import('@/views/QuestionnaireDetail.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'tag-management-new',
        name: 'TagManagement',
        component: () => import('@/views/TagManagement.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'disease-center/:disease',
        name: 'DiseaseCenter',
        component: () => import('@/views/DiseaseCenter.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'change-password',
        name: 'ChangePassword',
        component: () => import('@/views/ChangePassword.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'health-alerts',
        name: 'HealthAlerts',
        component: () => import('@/views/HealthAlerts.vue'),
        meta: { showInMenu: false }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if ((to.name === 'Login' || to.name === 'Register') && authStore.isAuthenticated) {
    next('/')
  } else {
    next()
  }
})

export function getMenuRoutes() {
  const mainRoute = routes.find(r => r.path === '/')
  if (!mainRoute || !mainRoute.children) return []

  const menuRoutes = mainRoute.children
    .filter(child => child.meta?.showInMenu !== false)
    .sort((a, b) => (a.meta?.order || 999) - (b.meta?.order || 999))

  return menuRoutes.map(route => {
    const result: any = {
      path: route.path === '' ? '/' : `/${route.path}`,
      title: route.meta?.title || '',
      icon: route.meta?.icon || 'Document'
    }

    if (route.children && route.children.length > 0) {
      result.children = route.children
        .filter(child => child.meta?.showInMenu !== false)
        .sort((a, b) => (a.meta?.order || 999) - (b.meta?.order || 999))
        .map(child => ({
          path: `/${route.path}/${child.path}`,
          title: child.meta?.title || '',
          icon: child.meta?.icon || 'Document'
        }))
    }

    return result
  })
}

export function getRouteMetaMaps() {
  const titleMap: Record<string, string> = {}
  const iconMap: Record<string, string> = {}

  const mainRoute = routes.find(r => r.path === '/')
  if (!mainRoute || !mainRoute.children) return { titleMap, iconMap }

  function processRoutes(routeList: MenuRoute[], parentPath = '') {
    routeList.forEach(route => {
      const fullPath = route.path === '' ? '/' : (parentPath ? `${parentPath}/${route.path}` : `/${route.path}`)
      
      if (route.meta?.title) {
        titleMap[fullPath] = route.meta.title
      }
      if (route.meta?.icon) {
        iconMap[fullPath] = route.meta.icon
      }

      if (route.children && route.children.length > 0) {
        processRoutes(route.children, route.path === '' ? '' : route.path)
      }
    })
  }

  processRoutes(mainRoute.children)

  titleMap['/questionnaires'] = 'nav.questionnaires'
  titleMap['/questionnaire'] = 'questionnaire.questionnaireDetail'
  titleMap['/disease-center'] = 'disease.diseaseDetail'
  titleMap['/change-password'] = 'user.changePassword'
  titleMap['/tag-management-new'] = 'nav.tagManagement'

  iconMap['/questionnaires'] = 'Document'
  iconMap['/change-password'] = 'Lock'

  return { titleMap, iconMap }
}

export default router
