# 注册页重新设计实现计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 优化现有科技风格注册页，提升视觉体验和性能，保持现有表单字段不变

**Architecture:** 重构 Register.vue 组件，优化 CSS 动画性能，使用 CSS 变量统一主题，减少 DOM 元素数量，添加 will-change 优化

**Tech Stack:** Vue 3 + TypeScript + Element Plus + CSS3

---

## 文件结构

```
frontend/web-admin/src/
├── views/
│   └── Register.vue          # 主要修改：重构模板和样式
├── assets/
│   └── styles/
│       └── register.css      # 新建：提取注册页专用样式
└── components/
    └── register/
        ├── BackgroundEffects.vue  # 新建：背景特效组件
        └── PasswordStrength.vue   # 新建：密码强度组件
```

---

## Task 1: 提取背景特效组件

**Files:**
- Create: `frontend/web-admin/src/components/register/BackgroundEffects.vue`

- [ ] **Step 1: 创建 BackgroundEffects 组件**

```vue
<template>
  <div class="background-effects">
    <!-- 网格背景 -->
    <div class="grid-background"></div>

    <!-- 优化的粒子效果 - 减少数量 -->
    <div class="particles">
      <div
        v-for="i in 25"
        :key="i"
        class="particle"
        :style="getParticleStyle(i)"
      />
    </div>

    <!-- 心电图波形 -->
    <div class="ecg-container">
      <svg class="ecg-line" viewBox="0 0 1200 100" preserveAspectRatio="none">
        <path class="ecg-path" d="M0,50 L100,50 L120,50 L140,20 L160,80 L180,10 L200,90 L220,50 L300,50
            L320,50 L340,30 L360,70 L380,40 L400,60 L420,50 L500,50
            L520,50 L540,20 L560,80 L580,10 L600,90 L620,50 L700,50
            L720,50 L740,30 L760,70 L780,40 L800,60 L820,50 L900,50
            L920,50 L940,20 L960,80 L980,10 L1000,90 L1020,50 L1200,50"/>
      </svg>
    </div>

    <!-- 脉冲圆环 - 减少数量 -->
    <div class="pulse-rings">
      <div
        v-for="i in 2"
        :key="i"
        class="pulse-ring"
        :style="{ animationDelay: (i * 0.8) + 's' }"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
function getParticleStyle(index: number) {
  return {
    left: `${Math.random() * 100}%`,
    animationDelay: `${Math.random() * 15}s`,
    animationDuration: `${10 + Math.random() * 10}s`
  }
}
</script>

<style scoped>
.background-effects {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.grid-background {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(0, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: gridMove 20s linear infinite;
  will-change: transform;
}

@keyframes gridMove {
  0% { transform: perspective(500px) rotateX(60deg) translateY(0); }
  100% { transform: perspective(500px) rotateX(60deg) translateY(50px); }
}

.particles {
  position: absolute;
  inset: 0;
}

.particle {
  position: absolute;
  width: 3px;
  height: 3px;
  background: #00ffff;
  border-radius: 50%;
  animation: float 15s infinite;
  opacity: 0.5;
  will-change: transform, opacity;
}

@keyframes float {
  0%, 100% {
    transform: translateY(100vh) scale(0.5);
    opacity: 0;
  }
  10% { opacity: 0.5; }
  90% { opacity: 0.5; }
  100% {
    transform: translateY(-100vh) scale(1);
    opacity: 0;
  }
}

.ecg-container {
  position: absolute;
  width: 100%;
  height: 150px;
  bottom: 0;
  left: 0;
}

.ecg-line {
  width: 100%;
  height: 100%;
}

.ecg-path {
  stroke: #00ffff;
  stroke-width: 2;
  fill: none;
  filter: drop-shadow(0 0 8px #00ffff);
  stroke-dasharray: 2000;
  animation: ecgDraw 3s linear infinite;
  will-change: stroke-dashoffset;
}

@keyframes ecgDraw {
  0% { stroke-dashoffset: 2000; }
  100% { stroke-dashoffset: 0; }
}

.pulse-rings {
  position: absolute;
  left: 8%;
  top: 25%;
}

.pulse-ring {
  position: absolute;
  width: 250px;
  height: 250px;
  border: 2px solid rgba(0, 255, 255, 0.25);
  border-radius: 50%;
  animation: pulse 2.5s ease-out infinite;
  will-change: transform, opacity;
}

@keyframes pulse {
  0% {
    transform: scale(0.8);
    opacity: 0.8;
  }
  100% {
    transform: scale(1.4);
    opacity: 0;
  }
}
</style>
```

- [ ] **Step 2: 提交背景组件**

```bash
git add frontend/web-admin/src/components/register/BackgroundEffects.vue
git commit -m "feat(register): add optimized background effects component"
```

---

## Task 2: 提取密码强度组件

**Files:**
- Create: `frontend/web-admin/src/components/register/PasswordStrength.vue`

- [ ] **Step 1: 创建 PasswordStrength 组件**

```vue
<template>
  <div class="password-strength" v-if="password">
    <div class="strength-bar">
      <div
        class="strength-fill"
        :class="strength.level"
        :style="{ width: strength.percent + '%' }"
      />
    </div>
    <span class="strength-text" :class="strength.level">
      {{ strength.text }}
    </span>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  password: string
}>()

const strength = computed(() => {
  const pwd = props.password
  if (!pwd) return { level: '', text: '', percent: 0 }

  let score = 0
  if (pwd.length >= 8) score += 25
  if (pwd.length >= 12) score += 15
  if (/[a-z]/.test(pwd)) score += 15
  if (/[A-Z]/.test(pwd)) score += 15
  if (/[0-9]/.test(pwd)) score += 15
  if (/[^a-zA-Z0-9]/.test(pwd)) score += 15

  if (score < 40) return { level: 'weak', text: '弱', percent: score }
  if (score < 70) return { level: 'medium', text: '中', percent: score }
  return { level: 'strong', text: '强', percent: Math.min(score, 100) }
})
</script>

<style scoped>
.password-strength {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: -8px 0 16px;
  padding: 0 4px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition: width 0.3s ease, background 0.3s ease;
  border-radius: 2px;
}

.strength-fill.weak {
  background: linear-gradient(90deg, #ef4444, #f87171);
}

.strength-fill.medium {
  background: linear-gradient(90deg, #f59e0b, #fbbf24);
}

.strength-fill.strong {
  background: linear-gradient(90deg, #10b981, #34d399);
}

.strength-text {
  font-size: 12px;
  min-width: 24px;
  text-align: right;
}

.strength-text.weak { color: #ef4444; }
.strength-text.medium { color: #f59e0b; }
.strength-text.strong { color: #10b981; }
</style>
```

- [ ] **Step 2: 提交密码强度组件**

```bash
git add frontend/web-admin/src/components/register/PasswordStrength.vue
git commit -m "feat(register): extract password strength component"
```

---

## Task 3: 重构 Register.vue 主组件

**Files:**
- Modify: `frontend/web-admin/src/views/Register.vue`

- [ ] **Step 1: 重构模板部分**

将现有模板替换为优化后的版本，使用新组件：

```vue
<template>
  <div class="register-container">
    <!-- 背景特效 -->
    <BackgroundEffects />

    <!-- 左上角标题 -->
    <header class="brand-header">
      <h1 class="brand-title">智慧健康管理平台</h1>
      <p class="brand-subtitle">SMART HEALTH MANAGEMENT SYSTEM</p>
    </header>

    <!-- 注册卡片 -->
    <main class="register-main">
      <el-card class="register-card">
        <template #header>
          <div class="card-header">
            <LanguageSwitcher class="language-switch" />
            <h2 class="title">用户注册</h2>
            <p class="subtitle">创建您的健康管理账户</p>
          </div>
        </template>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="0"
          @submit.prevent="handleRegister"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入账号"
              prefix-icon="User"
              size="large"
              class="tech-input"
              @blur="checkUsername"
            >
              <template #suffix>
                <el-icon v-if="usernameStatus.checking" class="is-loading">
                  <Loading />
                </el-icon>
                <el-icon v-else-if="usernameStatus.exists" class="status-error">
                  <CircleClose />
                </el-icon>
                <el-icon v-else-if="usernameStatus.available" class="status-success">
                  <CircleCheck />
                </el-icon>
              </template>
            </el-input>
            <Transition name="fade">
              <p v-if="usernameStatus.exists" class="field-error">
                该用户名已被注册
              </p>
            </Transition>
          </el-form-item>

          <el-form-item prop="email">
            <el-input
              v-model="form.email"
              placeholder="请输入邮箱"
              prefix-icon="Message"
              size="large"
              class="tech-input"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
              class="tech-input"
            />
          </el-form-item>

          <PasswordStrength :password="form.password" />

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请确认密码"
              prefix-icon="Lock"
              size="large"
              show-password
              class="tech-input"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="register-btn"
              @click="handleRegister"
            >
              立即注册
            </el-button>
          </el-form-item>
        </el-form>

        <footer class="card-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="login-link">立即登录</router-link>
        </footer>
      </el-card>
    </main>
  </div>
</template>
```

- [ ] **Step 2: 重构脚本部分**

```typescript
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api/auth'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'
import BackgroundEffects from '@/components/register/BackgroundEffects.vue'
import PasswordStrength from '@/components/register/PasswordStrength.vue'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const usernameStatus = reactive({
  checking: false,
  exists: false,
  available: false
})

let checkTimer: ReturnType<typeof setTimeout> | null = null

async function checkUsername() {
  if (checkTimer) clearTimeout(checkTimer)

  const username = form.username.trim()
  if (!username || username.length < 3) {
    Object.assign(usernameStatus, { checking: false, exists: false, available: false })
    return
  }

  usernameStatus.checking = true
  usernameStatus.exists = false
  usernameStatus.available = false

  checkTimer = setTimeout(async () => {
    try {
      await authApi.checkUsername(username)
      usernameStatus.available = true
      usernameStatus.exists = false
    } catch (error: any) {
      if (error.response?.status === 409 || error.response?.data?.message?.includes('已存在')) {
        usernameStatus.exists = true
        usernameStatus.available = false
      }
    } finally {
      usernameStatus.checking = false
    }
  }, 500)
}

const validatePass = (_rule: any, value: string, callback: (error?: Error) => void) => {
  if (!value) {
    callback(new Error('请输入密码'))
  } else if (value.length < 6) {
    callback(new Error('密码长度不能少于6位'))
  } else {
    if (form.confirmPassword) {
      formRef.value?.validateField('confirmPassword')
    }
    callback()
  }
}

const validatePass2 = (_rule: any, value: string, callback: (error?: Error) => void) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const validateEmail = (_rule: any, value: string, callback: (error?: Error) => void) => {
  const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  if (!value) {
    callback(new Error('请输入邮箱'))
  } else if (!emailRegex.test(value)) {
    callback(new Error('邮箱格式不正确'))
  } else {
    callback()
  }
}

const validateUsername = (_rule: any, _value: string, callback: (error?: Error) => void) => {
  if (usernameStatus.exists) {
    callback(new Error('该用户名已被注册'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 50, message: '账号长度在3-50个字符', trigger: 'blur' },
    { validator: validateUsername, trigger: 'blur' }
  ],
  email: [{ required: true, validator: validateEmail, trigger: 'blur' }],
  password: [{ required: true, validator: validatePass, trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validatePass2, trigger: 'blur' }]
}

async function handleRegister() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await authApi.register({
        username: form.username,
        email: form.email,
        password: form.password,
        confirmPassword: form.confirmPassword
      })
      ElMessage.success('注册成功！请登录')
      router.push('/login')
    } catch (error: any) {
      const msg = error.response?.data?.message || error.response?.data?.detail || '注册失败'
      ElMessage.error(msg)

      if (msg.includes('用户名') && msg.includes('已存在')) {
        usernameStatus.exists = true
        usernameStatus.available = false
        formRef.value?.validateField('username')
      }
    } finally {
      loading.value = false
    }
  })
}
</script>
```

- [ ] **Step 3: 重构样式部分**

```css
<style scoped>
/* CSS 变量 */
.register-container {
  --primary-color: #00ffff;
  --primary-glow: rgba(0, 255, 255, 0.5);
  --secondary-color: #10b981;
  --bg-dark: rgba(10, 20, 50, 0.9);
  --border-color: rgba(0, 255, 255, 0.3);
  --text-muted: #6b7280;

  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0e27 0%, #1a1a3e 50%, #0d1b3a 100%);
  overflow: hidden;
}

/* 品牌头部 */
.brand-header {
  position: absolute;
  top: 40px;
  left: 50px;
  z-index: 5;
}

.brand-title {
  font-size: 28px;
  color: #fff;
  margin: 0 0 4px;
  text-shadow: 0 0 20px var(--primary-glow);
  font-weight: 600;
}

.brand-subtitle {
  color: var(--primary-color);
  font-size: 13px;
  letter-spacing: 4px;
  margin: 0;
  text-transform: uppercase;
}

/* 注册主体 */
.register-main {
  position: relative;
  z-index: 10;
}

/* 注册卡片 */
.register-card {
  width: 400px;
  border-radius: 16px;
  background: var(--bg-dark);
  border: 1px solid var(--border-color);
  backdrop-filter: blur(20px);
  box-shadow: 0 0 40px rgba(0, 255, 255, 0.1);
}

.register-card::before {
  content: '';
  position: absolute;
  inset: -1px;
  background: linear-gradient(45deg, var(--primary-color), #8b5cf6, var(--primary-color));
  border-radius: 17px;
  z-index: -1;
  opacity: 0.4;
  animation: borderGlow 4s linear infinite;
  background-size: 300% 300%;
}

@keyframes borderGlow {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

:deep(.el-card__header) {
  background: transparent;
  border-bottom: 1px solid var(--border-color);
  padding: 24px 28px 12px;
}

.card-header {
  text-align: center;
  position: relative;
}

.language-switch {
  position: absolute;
  top: -4px;
  right: 0;
}

.card-header .title {
  margin: 0 0 6px;
  font-size: 26px;
  color: var(--primary-color);
  text-shadow: 0 0 15px var(--primary-glow);
  font-weight: 600;
}

.card-header .subtitle {
  margin: 0;
  color: var(--text-muted);
  font-size: 14px;
}

/* 表单样式 */
:deep(.el-form) {
  padding: 0 4px;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.tech-input .el-input__wrapper) {
  background: rgba(0, 20, 40, 0.8);
  border: 1px solid var(--border-color);
  border-radius: 10px;
  box-shadow: none;
  transition: all 0.25s ease;
}

:deep(.tech-input .el-input__wrapper:hover),
:deep(.tech-input .el-input__wrapper.is-focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 15px rgba(0, 255, 255, 0.25);
}

:deep(.tech-input .el-input__inner) {
  color: #fff;
}

:deep(.tech-input .el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.35);
}

:deep(.tech-input .el-input__prefix-inner) {
  color: var(--primary-color);
}

/* 用户名状态 */
.field-error {
  color: #ef4444;
  font-size: 12px;
  margin: 4px 0 0 4px;
}

.status-success { color: var(--secondary-color); }
.status-error { color: #ef4444; }

:deep(.is-loading) {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, var(--primary-color) 0%, #0080ff 100%);
  border: none;
  border-radius: 10px;
  color: #000;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
  transition: all 0.25s ease;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 255, 255, 0.35);
}

/* 卡片底部 */
.card-footer {
  text-align: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 255, 255, 0.1);
  color: var(--text-muted);
  font-size: 14px;
}

.login-link {
  color: var(--primary-color);
  text-decoration: none;
  margin-left: 6px;
  transition: color 0.2s ease;
}

.login-link:hover {
  color: #8b5cf6;
}

/* 响应式 */
@media (max-width: 480px) {
  .brand-header {
    top: 20px;
    left: 20px;
  }

  .brand-title {
    font-size: 22px;
  }

  .brand-subtitle {
    font-size: 11px;
    letter-spacing: 2px;
  }

  .register-card {
    width: calc(100% - 32px);
    margin: 80px 16px 16px;
  }
}
</style>
```

- [ ] **Step 4: 提交重构**

```bash
git add frontend/web-admin/src/views/Register.vue
git commit -m "refactor(register): optimize layout and extract components"
```

---

## Task 4: 创建组件索引文件

**Files:**
- Create: `frontend/web-admin/src/components/register/index.ts`

- [ ] **Step 1: 创建索引文件**

```typescript
export { default as BackgroundEffects } from './BackgroundEffects.vue'
export { default as PasswordStrength } from './PasswordStrength.vue'
```

- [ ] **Step 2: 提交索引文件**

```bash
git add frontend/web-admin/src/components/register/index.ts
git commit -m "feat(register): add component index file"
```

---

## Task 5: 验证和测试

- [ ] **Step 1: 启动前端验证**

```bash
cd frontend/web-admin && npm run dev
```

访问 http://localhost:3000/register 验证：
- 页面正常渲染
- 背景动画流畅
- 表单验证正常
- 密码强度指示器工作
- 注册流程完整

- [ ] **Step 2: 类型检查**

```bash
cd frontend/web-admin && npm run type-check
```

Expected: 无类型错误

- [ ] **Step 3: 最终提交**

```bash
git add -A
git commit -m "feat(register): complete registration page redesign with optimized performance"
```

---

## 验证清单

| 检查项 | 预期结果 |
|--------|----------|
| 页面渲染 | 正常显示，无白屏 |
| 背景动画 | 流畅，CPU占用低 |
| 表单验证 | 所有规则正常触发 |
| 密码强度 | 实时更新颜色和文字 |
| 用户名检查 | 防抖检查，状态图标正确 |
| 注册流程 | 成功后跳转登录页 |
| 响应式 | 移动端正常显示 |
| 类型检查 | 无 TypeScript 错误 |

---

## 性能优化要点

1. **减少 DOM 元素**: 粒子从 50 个减少到 25 个
2. **移除冗余动画**: 删除 DNA 螺旋、医疗十字、数据流线
3. **添加 will-change**: 关键动画元素添加性能提示
4. **组件化**: 背景和密码强度独立组件，便于维护
5. **CSS 变量**: 统一主题色，便于调整
