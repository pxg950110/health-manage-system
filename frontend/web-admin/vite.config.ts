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
      '/api/metadata': {
        target: 'http://localhost:8089',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/auth': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api/dashboard': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path.replace('/api', '')
      },
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path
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
