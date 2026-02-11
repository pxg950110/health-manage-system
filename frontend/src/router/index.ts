import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue')
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue')
    },
    {
      path: '/',
      component: () => import('@/views/Layout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          name: 'Dashboard',
          component: () => import('@/views/Dashboard.vue')
        },
        {
          path: 'questionnaires',
          name: 'Questionnaires',
          component: () => import('@/views/Questionnaires.vue')
        },
        {
          path: 'questionnaire/:id',
          name: 'QuestionnaireDetail',
          component: () => import('@/views/QuestionnaireDetail.vue')
        },
        {
          path: 'health-records',
          name: 'HealthRecords',
          component: () => import('@/views/HealthRecords.vue')
        },
        {
          path: 'ai-analysis',
          name: 'AIAnalysis',
          component: () => import('@/views/AIAnalysis.vue')
        },
        {
          path: 'disease-center/:disease',
          name: 'DiseaseCenter',
          component: () => import('@/views/DiseaseCenter.vue')
        },
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('@/views/Profile.vue')
        },
        {
          path: 'change-password',
          name: 'ChangePassword',
          component: () => import('@/views/ChangePassword.vue')
        }
      ]
    }
  ]
})

// Navigation guard for authentication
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

export default router
