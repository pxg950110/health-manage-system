import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  test: {
    // 测试环境
    environment: 'jsdom',
    
    // 全局变量
    globals: true,
    
    // 测试文件匹配
    include: ['tests/**/*.{test,spec}.{js,ts}'],
    
    // 排除文件
    exclude: ['node_modules', 'dist'],
    
    // 覆盖率配置
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html', 'lcov'],
      exclude: [
        'node_modules/',
        'tests/',
        '**/*.d.ts',
        '**/*.config.*',
        '**/mockData/*'
      ],
      statements: 70,
      branches: 60,
      functions: 70,
      lines: 70
    },
    
    // 设置文件
    setupFiles: ['./tests/setup.ts'],
    
    // 超时设置
    testTimeout: 10000,
    hookTimeout: 10000,
    
    // 并行执行
    pool: 'threads',
    poolOptions: {
      threads: {
        singleThread: false,
        minThreads: 1,
        maxThreads: 4
      }
    },
    
    // 报告器
    reporters: ['default', 'html'],
    outputFile: {
      html: './tests/report/test-report.html'
    },
    
    // 监听模式
    watch: false,
    
    // 失败时退出
    bail: 5
  },
  
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  
  // 服务器配置
  server: {
    port: 3000,
    host: true
  }
})
