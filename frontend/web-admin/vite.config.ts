import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    host: '0.0.0.0', // 允许局域网访问
    strictPort: false, // 端口被占用时自动尝试下一个
    open: false, // 不自动打开浏览器
    // 热更新配置
    hmr: {
      overlay: true // 显示错误覆盖层
    },
    watch: {
      usePolling: false, // Windows 下如果热更新不生效可设为 true
      ignored: ['**/node_modules/**', '**/.git/**', '**/dist/**']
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
  cacheDir: 'node_modules/.vite'
})
