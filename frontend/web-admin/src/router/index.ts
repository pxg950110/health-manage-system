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
    path: '/follow-up',
    redirect: '/followup'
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
      // 专病管理 - 父菜单
      {
        path: 'special-disease',
        name: 'SpecialDisease',
        meta: {
          title: 'nav.specialDiseaseManagement',
          icon: 'Stethoscope',
          showInMenu: true,
          order: 3.5
        },
        children: [
          // 糖尿病
          {
            path: 'diabetes',
            name: 'DiabetesManagement',
            component: () => import('@/views/special-disease/index.vue'),
            props: { diseaseCode: 'DIABETES' },
            meta: {
              title: 'nav.diabetesManagement',
              icon: 'Syringe',
              showInMenu: true,
              order: 1
            }
          },
          // 高血压
          {
            path: 'hypertension',
            name: 'HypertensionManagement',
            component: () => import('@/views/special-disease/index.vue'),
            props: { diseaseCode: 'HYPERTENSION' },
            meta: {
              title: 'nav.hypertensionManagement',
              icon: 'Heart',
              showInMenu: true,
              order: 2
            }
          },
          // 冠心病
          {
            path: 'chd',
            name: 'CHDManagement',
            component: () => import('@/views/special-disease/index.vue'),
            props: { diseaseCode: 'CHD' },
            meta: {
              title: 'nav.chdManagement',
              icon: 'HeartFilled',
              showInMenu: true,
              order: 3
            }
          },
          // 脑卒中
          {
            path: 'stroke',
            name: 'StrokeManagement',
            component: () => import('@/views/special-disease/index.vue'),
            props: { diseaseCode: 'STROKE' },
            meta: {
              title: 'nav.strokeManagement',
              icon: 'Brain',
              showInMenu: true,
              order: 4
            }
          },
          // 慢阻肺
          {
            path: 'copd',
            name: 'COPDManagement',
            component: () => import('@/views/special-disease/index.vue'),
            props: { diseaseCode: 'COPD' },
            meta: {
              title: 'nav.copdManagement',
              icon: 'Lungs',
              showInMenu: true,
              order: 5
            }
          },
          // 专病类型配置
          {
            path: 'types',
            name: 'SpecialDiseaseTypes',
            component: () => import('@/views/special-disease/types/index.vue'),
            meta: {
              title: 'nav.specialDiseaseTypes',
              icon: 'SetUp',
              showInMenu: true,
              order: 6
            }
          }
        ]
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
        path: 'followup/template/generate',
        name: 'FollowUpTemplateGenerate',
        component: () => import('@/views/follow-up/template-generate.vue'),
        meta: {
          title: 'nav.templateGenerate',
          showInMenu: false
        }
      },
      {
        path: 'followup/templates',
        name: 'FollowUpTemplates',
        component: () => import('@/views/follow-up/template-list.vue'),
        meta: {
          title: 'nav.templateManagement',
          icon: 'Tickets',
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
          order: 6
        }
      },
      {
        path: 'questionnaire/create',
        name: 'QuestionnaireCreate',
        component: () => import('@/views/questionnaire/create.vue'),
        meta: {
          title: 'questionnaire.createQuestionnaire',
          showInMenu: false
        }
      },
      {
        path: 'questionnaire/edit/:id',
        name: 'QuestionnaireEdit',
        component: () => import('@/views/questionnaire/create.vue'),
        meta: {
          title: 'questionnaire.editQuestionnaire',
          showInMenu: false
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
          showInMenu: false
        }
      },
      {
        path: 'health-records',
        name: 'HealthRecords',
        component: () => import('@/views/HealthRecords.vue'),
        meta: {
          title: 'nav.healthRecords',
          icon: 'Files',
          showInMenu: false
        }
      },
      {
        path: 'ai-analysis',
        name: 'AIAnalysis',
        component: () => import('@/views/AIAnalysis.vue'),
        meta: {
          title: 'nav.aiAnalysis',
          icon: 'MagicStick',
          showInMenu: false
        }
      },
      {
        path: 'rbac-management',
        name: 'RbacManagement',
        component: () => import('@/views/RbacManagement.vue'),
        meta: {
          title: 'nav.rbacManagement',
          icon: 'UserFilled',
          showInMenu: false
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
          },
          {
            path: 'table-structure',
            name: 'TableStructure',
            component: () => import('@/views/TableStructureManagement.vue'),
            meta: {
              title: 'nav.tableStructure',
              icon: 'Grid',
              showInMenu: true,
              order: 10
            }
          },
          {
            path: 'table-structure/create',
            name: 'TableStructureCreate',
            component: () => import('@/components/metadata/TableDesigner.vue'),
            meta: {
              title: 'tableStructure.createTable',
              showInMenu: false
            }
          },
          {
            path: 'table-structure/edit/:id',
            name: 'TableStructureEdit',
            component: () => import('@/components/metadata/TableDesigner.vue'),
            meta: {
              title: 'tableStructure.editTable',
              showInMenu: false
            }
          },
          {
            path: 'table-structure/detail/:id',
            name: 'TableStructureDetail',
            component: () => import('@/views/table-structure/detail.vue'),
            meta: {
              title: 'tableStructure.viewDetail',
              showInMenu: false
            }
          },
          {
            path: 'followup-templates',
            name: 'FollowUpTemplatesManagement',
            component: () => import('@/views/follow-up/template-list.vue'),
            meta: {
              title: 'nav.templateManagement',
              icon: 'Tickets',
              showInMenu: true,
              order: 11
            }
          },
          {
            path: 'followup-template/generate',
            name: 'FollowUpTemplateGeneratePage',
            component: () => import('@/views/follow-up/template-generate.vue'),
            meta: {
              title: 'nav.templateGenerate',
              showInMenu: false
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
      },
      // 预警中心路由
      {
        path: 'alert/:id',
        name: 'AlertDetail',
        component: () => import('@/views/alert/detail.vue'),
        meta: {
          title: 'alert.detail',
          showInMenu: false
        }
      },
      // 激励系统路由
      {
        path: 'gamification',
        name: 'AchievementCenter',
        component: () => import('@/views/gamification/index.vue'),
        meta: {
          title: 'nav.achievementCenter',
          icon: 'Trophy',
          showInMenu: false,
          order: 6
        }
      },
      {
        path: 'gamification/leaderboard',
        name: 'Leaderboard',
        component: () => import('@/components/gamification/Leaderboard.vue'),
        meta: {
          title: 'nav.leaderboard',
          showInMenu: false
        }
      },
      {
        path: 'gamification/points-mall',
        name: 'PointsMall',
        component: () => import('@/components/gamification/PointsMall.vue'),
        meta: {
          title: 'nav.pointsMall',
          showInMenu: false
        }
      },
      // CDR 模块路由
      {
        path: 'cdr',
        name: 'CdrDashboard',
        component: () => import('@/views/cdr/index.vue'),
        meta: {
          title: 'nav.cdrCenter',
          icon: 'DataAnalysis',
          showInMenu: true,
          order: 7
        }
      },
      {
        path: 'cdr/lab-report',
        name: 'CdrLabReportList',
        component: () => import('@/views/cdr/lab-report/index.vue'),
        meta: {
          title: 'nav.cdrLabReport',
          showInMenu: false
        }
      },
      {
        path: 'cdr/lab-report/:id',
        name: 'CdrLabReportDetail',
        component: () => import('@/views/cdr/lab-report/detail.vue'),
        meta: {
          title: 'nav.cdrLabReportDetail',
          showInMenu: false
        }
      },
      {
        path: 'cdr/lab-trend',
        name: 'CdrLabTrend',
        component: () => import('@/views/cdr/lab-trend.vue'),
        meta: {
          title: 'nav.cdrLabTrend',
          showInMenu: false
        }
      },
      {
        path: 'cdr/diagnosis',
        name: 'CdrDiagnosis',
        component: () => import('@/views/cdr/diagnosis.vue'),
        meta: {
          title: 'nav.cdrDiagnosis',
          showInMenu: false
        }
      },
      {
        path: 'cdr/alerts',
        name: 'CdrAlerts',
        component: () => import('@/views/cdr/alerts.vue'),
        meta: {
          title: 'nav.cdrAlerts',
          showInMenu: false
        }
      },
      {
        path: 'cdr/prescription',
        name: 'CdrPrescription',
        component: () => import('@/views/cdr/prescription.vue'),
        meta: {
          title: 'nav.cdrPrescription',
          showInMenu: false
        }
      },
      {
        path: 'cdr/exam-report',
        name: 'CdrExamReport',
        component: () => import('@/views/cdr/exam-report.vue'),
        meta: {
          title: 'nav.cdrExamReport',
          showInMenu: false
        }
      },
      {
        path: 'cdr/inpatient',
        name: 'CdrInpatient',
        component: () => import('@/views/cdr/inpatient.vue'),
        meta: {
          title: 'nav.cdrInpatient',
          showInMenu: false
        }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore()

  // Check if we have a token in localStorage even if the store hasn't initialized yet
  const healthAuth = localStorage.getItem('health-auth')
  const authData = healthAuth ? JSON.parse(healthAuth) : null
  const hasToken = localStorage.getItem('token') || (authData && authData.token)
  const isAuthenticated = authStore.isAuthenticated || !!hasToken

  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
  } else if ((to.name === 'Login' || to.name === 'Register') && isAuthenticated) {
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
      // 正确拼接完整路径
      let fullPath: string
      if (route.path === '') {
        fullPath = '/'
      } else if (parentPath) {
        fullPath = `/${parentPath}/${route.path}`
      } else {
        fullPath = `/${route.path}`
      }
      
      if (route.meta?.title) {
        titleMap[fullPath] = route.meta.title
      }
      if (route.meta?.icon) {
        iconMap[fullPath] = route.meta.icon
      }

      if (route.children && route.children.length > 0) {
        // 传递正确的父路径
        const newParentPath = route.path === '' ? '' : route.path
        processRoutes(route.children, newParentPath)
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
