import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
      'vue': 'vue/dist/vue.esm-bundler.js'
    }
  },
  server: {
    port: 3000,
    host: '0.0.0.0', // 允许局域网访问
    strictPort: false, // 端口被占用时自动尝试下一个
    open: true, // 自动打开浏览器
    // 热更新配置 - 增强版
    hmr: {
      overlay: true, // 显示错误覆盖层
      protocol: 'ws', // 使用 WebSocket 协议
      host: 'localhost' // HMR 连接主机
    },
    watch: {
      // Windows 下启用轮询以确保热更新生效
      usePolling: true,
      interval: 100, // 轮询间隔 (ms)
      ignored: [
        '**/node_modules/**',
        '**/.git/**',
        '**/dist/**',
        '**/coverage/**',
        '**/.vscode/**',
        '**/test-results/**'
      ]
    },
    proxy: {
      // Auth service (8081)
      '/api/auth': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      // User Center service (8082) - 所有管理相关API
      '/api/dashboard': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/departments': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/staff': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/users': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/patients': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/follow-up': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/follow-ups': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/visits': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/vital-signs': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/health-exams': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/health-exam': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/chronic': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/special-disease': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/dynamic-search': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/ai-usage': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management/cdr': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/management': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/tags': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/dict': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/empi': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/health-data': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      // Data Center service (8083) - chronic disease config, cdr, health, questionnaires
      '/api/chronic-disease-config': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/chronic-disease-patients': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/cdr': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/health': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/questionnaires': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/alerts': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/rules': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/analysis': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      // Intelligence service (8084) - ai
      '/api/ai': {
        target: 'http://localhost:8084',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      // Support service (8085) - config-center, gamification, metadata, disease
      '/api/config-center': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/gamification': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/metadata': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/disease': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/integration': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/chronic-disease': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/questionnaire': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/statistics': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/alert': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      // Fallback to Gateway (8080)
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  // 构建优化
  optimizeDeps: {
    include: ['vue', 'vue-router', 'pinia', 'element-plus', 'axios', 'echarts'],
    exclude: []
  },
  // 缓存配置
  cacheDir: 'node_modules/.vite',
  // 全局样式优化
  css: {
    devSourcemap: true, // 开发环境下启用 CSS source map
    preprocessorOptions: {
      scss: {
        api: 'modern-compiler' // 使用新的 Sass API 以消除弃用警告
      }
    }
  }
})
