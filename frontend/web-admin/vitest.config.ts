import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  test: {
    // 测试环境
    environment: 'happy-dom',
    
    // 全局变量
    globals: true,
    
    // 测试文件匹配（包含 tests 目录和 src 下的 __tests__ 目录）
    include: ['tests/**/*.{test,spec}.{js,ts}', 'src/**/__tests__/**/*.{test,spec}.{js,ts}'],

    // 排除文件（e2e 测试由 Playwright 运行，不由 vitest 运行）
    exclude: ['node_modules', 'dist', 'tests/e2e/**'],
    
    // Setup 文件
    setupFiles: ['./tests/setup/echarts-mock.ts'],

    // 覆盖率配置
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html'],
      exclude: [
        'node_modules/',
        'tests/',
        '**/*.d.ts',
        '**/*.config.*',
        '**/mockData/*',
        'coverage/'
      ],
      reportsDirectory: './coverage',
      statements: 50,
      branches: 40,
      functions: 50,
      lines: 50
    },
    
    // 设置文件（如果存在）
    setupFiles: ['./tests/setup.ts'],
    
    // 超时设置
    testTimeout: 10000,
    hookTimeout: 10000,
    
    // 并行执行优化
    pool: 'threads',
    poolOptions: {
      threads: {
        singleThread: false,
        minThreads: 2,
        maxThreads: 8,
        useAtomics: true
      }
    },
    
    // 性能优化
    maxConcurrency: 10,
    minWorkers: 2,
    maxWorkers: 8,
    
    // 缓存优化
    cache: {
      dir: 'node_modules/.vitest'
    },
    
    // 报告器
    reporters: ['default'],
    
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
