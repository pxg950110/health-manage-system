import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/Dashboard.vue'),
    meta: { title: '仪表板', icon: 'Dashboard' }
  },
  {
    path: '/alert',
    name: 'Alert',
    component: () => import('@/views/layout/Layout.vue'),
    meta: { title: '预警中心', icon: 'Bell' },
    redirect: '/alert/list',
    children: [
      {
        path: 'list',
        name: 'AlertList',
        component: () => import('@/views/alert/AlertList.vue'),
        meta: { title: '预警列表' }
      },
      {
        path: 'detail/:id',
        name: 'AlertDetail',
        component: () => import('@/views/alert/AlertDetail.vue'),
        meta: { title: '预警详情', hidden: true }
      }
    ]
  },
  {
    path: '/health',
    name: 'Health',
    component: () => import('@/views/layout/Layout.vue'),
    meta: { title: '健康管理', icon: 'Heart' },
    redirect: '/health/records',
    children: [
      {
        path: 'records',
        name: 'HealthRecords',
        component: () => import('@/views/health/HealthRecords.vue'),
        meta: { title: '健康档案' }
      },
      {
        path: 'data',
        name: 'HealthData',
        component: () => import('@/views/health/HealthData.vue'),
        meta: { title: '健康数据' }
      }
    ]
  },
  {
    path: '/ai',
    name: 'AI',
    component: () => import('@/views/layout/Layout.vue'),
    meta: { title: '智能助手', icon: 'ChatDotRound' },
    redirect: '/ai/chat',
    children: [
      {
        path: 'chat',
        name: 'AIChat',
        component: () => import('@/views/ai/AIChat.vue'),
        meta: { title: '智能问答' }
      },
      {
        path: 'knowledge',
        name: 'Knowledge',
        component: () => import('@/views/ai/KnowledgeBase.vue'),
        meta: { title: '知识库' }
      }
    ]
  },
  {
    path: '/gamification',
    name: 'Gamification',
    component: () => import('@/views/layout/Layout.vue'),
    meta: { title: '健康激励', icon: 'Medal' },
    redirect: '/gamification/achievement',
    children: [
      {
        path: 'achievement',
        name: 'Achievement',
        component: () => import('@/views/gamification/Achievement.vue'),
        meta: { title: '成就中心' }
      },
      {
        path: 'rank',
        name: 'Rank',
        component: () => import('@/views/gamification/Rank.vue'),
        meta: { title: '排行榜' }
      },
      {
        path: 'mall',
        name: 'Mall',
        component: () => import('@/views/gamification/Mall.vue'),
        meta: { title: '积分商城' }
      }
    ]
  },
  {
    path: '/system',
    name: 'System',
    component: () => import('@/views/layout/Layout.vue'),
    meta: { title: '系统管理', icon: 'Setting' },
    redirect: '/system/user',
    children: [
      {
        path: 'user',
        name: 'SystemUser',
        component: () => import('@/views/system/User.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'role',
        name: 'SystemRole',
        component: () => import('@/views/system/Role.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/Menu.vue'),
        meta: { title: '菜单管理' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', hidden: true }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || '健康管理系统'} - ${import.meta.env.VITE_APP_TITLE}`

  const token = localStorage.getItem(import.meta.env.VITE_APP_TOKEN_KEY)

  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
