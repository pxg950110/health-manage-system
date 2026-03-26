// 配置管理路由 - 重定向到配置中心
// 这些路由已被 /config-center 替代，保留重定向以兼容旧链接
export default [
  {
    path: '/config',
    redirect: '/config-center'
  },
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
  },
  {
    path: '/config/system',
    redirect: '/config-center/settings'
  }
]
