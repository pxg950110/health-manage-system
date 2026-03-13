<template>
  <div class="register-container">
    <!-- 动态背景效果 -->
    <div class="background-effects">
      <!-- 网格背景 -->
      <div class="grid-background"></div>

      <!-- 粒子效果 -->
      <div class="particles" ref="particlesRef"></div>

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

      <!-- DNA螺旋 -->
      <div class="dna-container" ref="dnaRef">
        <div class="dna-strand" v-for="i in 20" :key="i" :style="{ top: (i * 20) + 'px', animationDelay: (i * 0.1) + 's' }">
          <div class="dna-node" :class="{ even: i % 2 === 0 }"></div>
        </div>
      </div>

      <!-- 医疗十字 -->
      <div class="medical-cross">
        <div class="cross-vertical"></div>
        <div class="cross-horizontal"></div>
      </div>

      <!-- 脉冲圆环 -->
      <div class="pulse-rings">
        <div class="pulse-ring" v-for="i in 3" :key="i" :style="{ animationDelay: (i * 0.5) + 's' }"></div>
      </div>

      <!-- 数据流线 -->
      <div class="data-flow">
        <div class="flow-line" v-for="i in 5" :key="i"
             :style="{ top: (100 + i * 100) + 'px', width: (100 + Math.random() * 200) + 'px', animationDelay: (i * 0.5) + 's' }">
        </div>
      </div>
    </div>

    <!-- 左上角标题 -->
    <div class="corner-title">
      <h1>智慧健康管理平台</h1>
      <div class="subtitle">SMART HEALTH MANAGEMENT SYSTEM</div>
    </div>

    <!-- 注册卡片 -->
    <el-card class="register-card">
      <template #header>
        <div class="card-header">
          <div class="language-switcher-wrapper">
            <LanguageSwitcher />
          </div>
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
              <el-icon v-if="usernameStatus.checking" class="is-loading"><Loading /></el-icon>
              <el-icon v-else-if="usernameStatus.exists" class="status-error"><CircleClose /></el-icon>
              <el-icon v-else-if="usernameStatus.available" class="status-success"><CircleCheck /></el-icon>
            </template>
          </el-input>
          <div v-if="usernameStatus.exists" class="field-error">该用户名已被注册</div>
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

        <!-- 密码强度指示器 -->
        <div class="password-strength" v-if="form.password">
          <div class="strength-bar">
            <div 
              class="strength-fill" 
              :style="{ width: passwordStrength.percent + '%' }"
              :class="passwordStrength.level"
            ></div>
          </div>
          <div class="strength-text" :class="passwordStrength.level">
            {{ passwordStrength.text }}
          </div>
        </div>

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

      <div class="footer-links">
        <span>已有账号？</span>
        <router-link to="/login">立即登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api/auth'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const particlesRef = ref<HTMLElement>()
const dnaRef = ref<HTMLElement>()

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

// 用户名检查状态
const usernameStatus = reactive({
  checking: false,
  exists: false,
  available: false
})

// 防抖定时器
let checkTimer: NodeJS.Timeout | null = null

// 检查用户名是否存在
async function checkUsername() {
  // 清除之前的定时器
  if (checkTimer) {
    clearTimeout(checkTimer)
  }

  const username = form.username.trim()
  if (!username || username.length < 3) {
    usernameStatus.checking = false
    usernameStatus.exists = false
    usernameStatus.available = false
    return
  }

  usernameStatus.checking = true
  usernameStatus.exists = false
  usernameStatus.available = false

  // 防抖：500ms 后执行检查
  checkTimer = setTimeout(async () => {
    try {
      // 调用后端 API 检查用户名
      // 注意：这里假设后端有一个检查用户名的接口，如果没有则使用注册接口尝试
      await authApi.checkUsername(username)
      usernameStatus.available = true
      usernameStatus.exists = false
    } catch (error: any) {
      // 如果返回 409 或 400 且提示用户名存在，则标记为已存在
      if (error.response?.status === 409 || error.response?.data?.message?.includes('已存在')) {
        usernameStatus.exists = true
        usernameStatus.available = false
      }
    } finally {
      usernameStatus.checking = false
    }
  }, 500)
}

// 密码强度计算
const passwordStrength = computed(() => {
  const pwd = form.password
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

// 验证规则
const validatePass = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请输入密码'))
  } else if (value.length < 6) {
    callback(new Error('密码长度不能少于6位'))
  } else {
    if (form.confirmPassword !== '') {
      formRef.value?.validateField('confirmPassword')
    }
    callback()
  }
}

const validatePass2 = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const validateEmail = (rule: any, value: any, callback: any) => {
  const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  if (!value) {
    callback(new Error('请输入邮箱'))
  } else if (!emailRegex.test(value)) {
    callback(new Error('邮箱格式不正确'))
  } else {
    callback()
  }
}

const validateUsername = (rule: any, value: any, callback: any) => {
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
  email: [
    { required: true, validator: validateEmail, trigger: 'blur' }
  ],
  password: [
    { required: true, validator: validatePass, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validatePass2, trigger: 'blur' }
  ]
}

// 注册
async function handleRegister() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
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

        // 如果提示用户名已存在，更新状态
        if (msg.includes('用户名') && msg.includes('已存在')) {
          usernameStatus.exists = true
          usernameStatus.available = false
          formRef.value?.validateField('username')
        }
      } finally {
        loading.value = false
      }
    }
  })
}

// 初始化粒子效果
onMounted(() => {
  if (particlesRef.value) {
    for (let i = 0; i < 50; i++) {
      const particle = document.createElement('div')
      particle.className = 'particle'
      particle.style.left = Math.random() * 100 + '%'
      particle.style.animationDelay = Math.random() * 15 + 's'
      particle.style.animationDuration = (10 + Math.random() * 10) + 's'
      particlesRef.value.appendChild(particle)
    }
  }
})
</script>

<style scoped>
.register-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0e27 0%, #1a1a3e 50%, #0d1b3a 100%);
  overflow: hidden;
}

/* ========== 背景特效 ========== */
.background-effects {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

/* 网格背景 */
.grid-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image:
    linear-gradient(rgba(0, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: gridMove 20s linear infinite;
}

@keyframes gridMove {
  0% { transform: perspective(500px) rotateX(60deg) translateY(0); }
  100% { transform: perspective(500px) rotateX(60deg) translateY(50px); }
}

/* 粒子效果 */
.particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  background: #00ffff;
  border-radius: 50%;
  animation: float 15s infinite;
  opacity: 0.6;
}

@keyframes float {
  0%, 100% {
    transform: translateY(100vh) rotate(0deg);
    opacity: 0;
  }
  10% { opacity: 0.6; }
  90% { opacity: 0.6; }
  100% {
    transform: translateY(-100vh) rotate(720deg);
    opacity: 0;
  }
}

/* 心电图波形 */
.ecg-container {
  position: absolute;
  width: 100%;
  height: 200px;
  bottom: 0;
  left: 0;
  overflow: hidden;
}

.ecg-line {
  position: absolute;
  width: 100%;
  height: 100%;
}

.ecg-path {
  stroke: #00ffff;
  stroke-width: 2;
  fill: none;
  filter: drop-shadow(0 0 10px #00ffff);
  stroke-dasharray: 2000;
  animation: ecgDraw 3s linear infinite;
}

@keyframes ecgDraw {
  0% { stroke-dashoffset: 2000; }
  100% { stroke-dashoffset: 0; }
}

/* DNA螺旋 */
.dna-container {
  position: absolute;
  right: 5%;
  top: 20%;
  width: 150px;
  height: 400px;
}

.dna-strand {
  position: absolute;
  width: 100%;
  height: 20px;
}

.dna-node {
  position: absolute;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  animation: dnaRotate 4s linear infinite;
}

.dna-node:nth-child(odd) {
  background: #00ffff;
  box-shadow: 0 0 10px #00ffff, 0 0 20px #00ffff;
}

.dna-node.even {
  background: #ff00ff;
  box-shadow: 0 0 10px #ff00ff, 0 0 20px #ff00ff;
}

@keyframes dnaRotate {
  0% { transform: translateX(0) scale(1); }
  25% { transform: translateX(30px) scale(0.8); }
  50% { transform: translateX(60px) scale(1); }
  75% { transform: translateX(30px) scale(1.2); }
  100% { transform: translateX(0) scale(1); }
}

/* 医疗十字 */
.medical-cross {
  position: absolute;
  left: 5%;
  top: 30%;
  width: 100px;
  height: 100px;
  animation: crossRotate 10s linear infinite;
}

.cross-vertical,
.cross-horizontal {
  position: absolute;
  background: linear-gradient(to bottom, #00ffff, #0080ff);
  border-radius: 5px;
}

.cross-vertical {
  width: 30px;
  height: 100px;
  left: 35px;
  top: 0;
}

.cross-horizontal {
  width: 100px;
  height: 30px;
  left: 0;
  top: 35px;
}

@keyframes crossRotate {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 脉冲圆环 */
.pulse-rings {
  position: absolute;
  left: 8%;
  top: 25%;
}

.pulse-ring {
  position: absolute;
  width: 300px;
  height: 300px;
  border: 2px solid rgba(0, 255, 255, 0.3);
  border-radius: 50%;
  animation: pulse 2s ease-out infinite;
}

@keyframes pulse {
  0% {
    transform: scale(0.8);
    opacity: 1;
  }
  100% {
    transform: scale(1.5);
    opacity: 0;
  }
}

/* 数据流线 */
.data-flow {
  position: absolute;
  width: 100%;
  height: 100%;
}

.flow-line {
  position: absolute;
  height: 2px;
  background: linear-gradient(90deg, transparent, #00ffff, transparent);
  animation: flowMove 3s linear infinite;
}

@keyframes flowMove {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100vw); }
}

/* ========== 左上角标题 ========== */
.corner-title {
  position: absolute;
  top: 40px;
  left: 50px;
  z-index: 5;
}

.corner-title h1 {
  font-size: 32px;
  color: #fff;
  margin-bottom: 5px;
  text-shadow: 0 0 20px rgba(0, 255, 255, 0.5);
}

.corner-title .subtitle {
  color: #00ffff;
  font-size: 14px;
  letter-spacing: 5px;
}

/* ========== 注册卡片 ========== */
.register-card {
  position: relative;
  width: 420px;
  border-radius: 20px;
  background: rgba(10, 20, 50, 0.85);
  border: 1px solid rgba(0, 255, 255, 0.3);
  backdrop-filter: blur(20px);
  box-shadow:
    0 0 40px rgba(0, 255, 255, 0.1),
    inset 0 0 60px rgba(0, 255, 255, 0.05);
  z-index: 10;
}

.register-card::before {
  content: '';
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  background: linear-gradient(45deg, #00ffff, #ff00ff, #00ffff, #ff00ff);
  border-radius: 22px;
  z-index: -1;
  opacity: 0.5;
  animation: borderGlow 3s linear infinite;
  background-size: 400% 400%;
  pointer-events: none;
}

@keyframes borderGlow {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

:deep(.el-card__header) {
  background: transparent;
  border-bottom: 1px solid rgba(0, 255, 255, 0.2);
  padding: 30px 30px 10px;
}

.card-header {
  text-align: center;
  position: relative;
}

.language-switcher-wrapper {
  position: absolute;
  top: -8px;
  right: 0;
}

.card-header .title {
  margin: 0 0 8px 0;
  font-size: 28px;
  color: #00ffff;
  text-shadow: 0 0 20px rgba(0, 255, 255, 0.5);
}

.card-header .subtitle {
  margin: 0;
  color: #888;
}

/* ========== 表单样式 ========== */
:deep(.tech-input .el-input__wrapper) {
  background: rgba(0, 20, 40, 0.8);
  border: 1px solid rgba(0, 255, 255, 0.3);
  border-radius: 10px;
  box-shadow: none;
  transition: all 0.3s;
}

:deep(.tech-input .el-input__wrapper:hover),
:deep(.tech-input .el-input__wrapper.is-focus) {
  border-color: #00ffff;
  box-shadow: 0 0 20px rgba(0, 255, 255, 0.3);
}

:deep(.tech-input .el-input__inner) {
  color: #fff;
}

:deep(.tech-input .el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.3);
}

:deep(.tech-input .el-input__prefix-inner) {
  color: #00ffff;
}

/* 密码强度指示器 */
.password-strength {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: -10px 0 15px;
  padding: 0 5px;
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
  transition: all 0.3s;
  border-radius: 2px;
}

.strength-fill.weak {
  background: linear-gradient(90deg, #ff4444, #ff6666);
}

.strength-fill.medium {
  background: linear-gradient(90deg, #ffaa00, #ffcc00);
}

.strength-fill.strong {
  background: linear-gradient(90deg, #00ffff, #00ff88);
}

.strength-text {
  font-size: 12px;
  width: 30px;
}

.strength-text.weak { color: #ff4444; }
.strength-text.medium { color: #ffaa00; }
.strength-text.strong { color: #00ff88; }

/* ========== 注册按钮 ========== */
.register-btn {
  width: 100%;
  height: 50px;
  background: linear-gradient(135deg, #00ffff 0%, #0080ff 100%);
  border: none;
  border-radius: 10px;
  color: #000;
  font-size: 18px;
  font-weight: bold;
  text-transform: uppercase;
  letter-spacing: 2px;
  transition: all 0.3s;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(0, 255, 255, 0.4);
}

/* ========== 底部链接 ========== */
.footer-links {
  text-align: center;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 255, 255, 0.1);
  color: #888;
}

.footer-links a {
  color: #00ffff;
  text-decoration: none;
  margin-left: 8px;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: #ff00ff;
}

/* ========== 用户名检查状态 ========== */
.field-error {
  color: #ff4444;
  font-size: 12px;
  margin-top: 4px;
  padding-left: 5px;
}

:deep(.el-input__suffix) {
  display: flex;
  align-items: center;
}

.status-success {
  color: #00ff88;
  font-size: 16px;
}

.status-error {
  color: #ff4444;
  font-size: 16px;
}

:deep(.is-loading) {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
