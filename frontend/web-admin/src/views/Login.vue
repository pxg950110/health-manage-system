<template>
  <div class="login-container">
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
      <div class="title-background">
        <div class="title-glow"></div>
        <div class="title-grid"></div>
        <div class="title-border-top"></div>
        <div class="title-border-left"></div>
        <div class="title-corner-bracket top-left"></div>
        <div class="title-corner-bracket bottom-right"></div>
      </div>
      <div class="title-content">
        <h1>智慧健康管理平台</h1>
        <div class="subtitle">SMART HEALTH MANAGEMENT SYSTEM</div>
      </div>
    </div>

    <!-- 登录卡片 -->
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <div class="card-header-background">
            <div class="header-glow"></div>
            <div class="header-grid"></div>
            <div class="header-border-bottom"></div>
            <div class="header-decorative-dots">
              <span class="dot" v-for="i in 8" :key="i"></span>
            </div>
          </div>
          <div class="language-switcher-wrapper">
            <LanguageSwitcher />
          </div>
          <div class="header-content">
            <h2 class="title">{{ $t('common.appName') }}</h2>
            <p class="subtitle">{{ $t('auth.welcomeBack') }}</p>
          </div>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="0"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            :placeholder="$t('auth.username')"
            prefix-icon="User"
            size="large"
            class="tech-input"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            :placeholder="$t('auth.password')"
            prefix-icon="Lock"
            size="large"
            show-password
            class="tech-input"
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            {{ $t('auth.login') }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="footer-links">
        <span>{{ $t('auth.noAccount') }}</span>
        <router-link to="/register">{{ $t('auth.goToRegister') }}</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'

const router = useRouter()
const authStore = useAuthStore()
const { t } = useI18n()
const formRef = ref<FormInstance>()
const loading = ref(false)
const particlesRef = ref<HTMLElement>()
const dnaRef = ref<HTMLElement>()

const form = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [{ required: true, message: t('auth.usernameRequired'), trigger: 'blur' }],
  password: [{ required: true, message: t('auth.passwordRequired'), trigger: 'blur' }]
}

async function handleLogin() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.login(form)
        ElMessage.success(t('auth.loginSuccess'))
        await router.push('/')
      } catch (error: any) {
        ElMessage.error(error.response?.data?.detail || t('auth.loginFailed'))
      } finally {
        loading.value = false
      }
    }
  })
}

// 初始化粒子效果
onMounted(() => {
  // 创建粒子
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
.login-container {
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

/* 标题背景容器 */
.title-background {
  position: absolute;
  top: -15px;
  left: -20px;
  right: -20px;
  bottom: -10px;
  pointer-events: none;
  overflow: hidden;
}

/* 发光背景 */
.title-glow {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at top left,
    rgba(0, 255, 255, 0.15) 0%,
    rgba(0, 128, 255, 0.08) 40%,
    transparent 70%);
  filter: blur(20px);
  animation: glowPulse 4s ease-in-out infinite;
}

@keyframes glowPulse {
  0%, 100% { opacity: 0.6; }
  50% { opacity: 1; }
}

/* 网格背景 */
.title-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(0, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 20px 20px;
  mask-image: linear-gradient(135deg, transparent 0%, black 30%, black 100%);
  -webkit-mask-image: linear-gradient(135deg, transparent 0%, black 30%, black 100%);
}

/* 顶部边框线 */
.title-border-top {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(0, 255, 255, 0.8) 20%,
    rgba(0, 255, 255, 0.3) 100%);
}

.title-border-top::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 80px;
  height: 100%;
  background: linear-gradient(90deg, #00ffff, transparent);
  box-shadow: 0 0 10px #00ffff;
  animation: borderScan 3s ease-in-out infinite;
}

@keyframes borderScan {
  0%, 100% { transform: translateX(0); opacity: 1; }
  50% { transform: translateX(100px); opacity: 0.5; }
}

/* 左侧边框线 */
.title-border-left {
  position: absolute;
  top: 0;
  left: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(180deg,
    rgba(0, 255, 255, 0.8) 0%,
    rgba(0, 255, 255, 0.3) 100%);
}

.title-border-left::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 40px;
  background: linear-gradient(180deg, #00ffff, transparent);
  box-shadow: 0 0 10px #00ffff;
  animation: borderScanVertical 2.5s ease-in-out infinite;
}

@keyframes borderScanVertical {
  0%, 100% { transform: translateY(0); opacity: 1; }
  50% { transform: translateY(30px); opacity: 0.5; }
}

/* 角落括号装饰 */
.title-corner-bracket {
  position: absolute;
  width: 20px;
  height: 20px;
  border: 2px solid rgba(0, 255, 255, 0.4);
}

.title-corner-bracket.top-left {
  top: 5px;
  left: 5px;
  border-right: none;
  border-bottom: none;
}

.title-corner-bracket.bottom-right {
  bottom: 5px;
  right: 5px;
  border-left: none;
  border-top: none;
}

/* 标题内容 */
.title-content {
  position: relative;
  z-index: 1;
}

.corner-title h1 {
  font-size: 32px;
  font-weight: 600;
  margin: 0 0 8px 0;
  letter-spacing: 3px;
  background: linear-gradient(135deg, #00ffff 0%, #b0ffff 50%, #00ffff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  filter: drop-shadow(0 0 20px rgba(0, 255, 255, 0.5));
  animation: titleShine 3s linear infinite;
  background-size: 200% auto;
}

@keyframes titleShine {
  0% { background-position: 0% center; }
  100% { background-position: 200% center; }
}

.corner-title .subtitle {
  color: #80f0ff;
  font-size: 13px;
  letter-spacing: 6px;
  font-weight: 500;
  text-shadow: 0 0 10px rgba(0, 255, 255, 0.5);
  opacity: 0.9;
}

/* ========== 登录卡片 ========== */
.login-card {
  position: relative;
  width: 420px;
  border-radius: 20px;
  overflow: hidden;
  background: rgba(10, 20, 50, 0.85);
  border: 1px solid rgba(0, 255, 255, 0.3);
  backdrop-filter: blur(20px);
  box-shadow:
    0 0 40px rgba(0, 255, 255, 0.1),
    inset 0 0 60px rgba(0, 255, 255, 0.05);
  z-index: 10;
}

.login-card::before {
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
  border-bottom: none;
  padding: 30px 30px 15px;
  position: relative;
}

.card-header {
  text-align: center;
  position: relative;
  overflow: hidden;
}

/* 卡片头部背景 */
.card-header-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

/* 头部发光效果 */
.header-glow {
  position: absolute;
  top: -50%;
  left: 50%;
  transform: translateX(-50%);
  width: 200%;
  height: 100%;
  background: radial-gradient(ellipse at center top,
    rgba(0, 255, 255, 0.2) 0%,
    rgba(0, 128, 255, 0.1) 30%,
    transparent 70%);
  filter: blur(30px);
  animation: headerGlowPulse 4s ease-in-out infinite;
}

@keyframes headerGlowPulse {
  0%, 100% { opacity: 0.5; transform: translateX(-50%) scale(1); }
  50% { opacity: 0.8; transform: translateX(-50%) scale(1.1); }
}

/* 头部网格 */
.header-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(0, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 15px 15px;
  mask-image: linear-gradient(180deg, black 50%, transparent 100%);
  -webkit-mask-image: linear-gradient(180deg, black 50%, transparent 100%);
}

/* 头部底部分隔线 */
.header-border-bottom {
  position: absolute;
  bottom: 0;
  left: 10%;
  right: 10%;
  height: 1px;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(0, 255, 255, 0.6) 20%,
    rgba(0, 255, 255, 0.8) 50%,
    rgba(0, 255, 255, 0.6) 80%,
    transparent 100%);
}

.header-border-bottom::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, transparent, #00ffff, transparent);
  box-shadow: 0 0 15px #00ffff;
  animation: headerLinePulse 2s ease-in-out infinite;
}

@keyframes headerLinePulse {
  0%, 100% { width: 60px; opacity: 1; }
  50% { width: 100px; opacity: 0.7; }
}

/* 装饰点阵 */
.header-decorative-dots {
  position: absolute;
  bottom: 8px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  gap: 6px;
}

.header-decorative-dots .dot {
  width: 4px;
  height: 4px;
  background: rgba(0, 255, 255, 0.4);
  border-radius: 50%;
  animation: dotPulse 2s ease-in-out infinite;
}

.header-decorative-dots .dot:nth-child(odd) {
  animation-delay: 0.2s;
}

.header-decorative-dots .dot:nth-child(3n) {
  background: rgba(255, 0, 255, 0.4);
}

@keyframes dotPulse {
  0%, 100% { transform: scale(1); opacity: 0.4; }
  50% { transform: scale(1.3); opacity: 1; }
}

/* 头部内容 */
.header-content {
  position: relative;
  z-index: 1;
}

.language-switcher-wrapper {
  position: absolute;
  top: -8px;
  right: 0;
  z-index: 10;
}

.card-header .title {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 600;
  background: linear-gradient(135deg, #00ffff 0%, #80f0ff 50%, #00ffff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: none;
  filter: drop-shadow(0 0 15px rgba(0, 255, 255, 0.6));
  animation: titleGlow 3s ease-in-out infinite;
  background-size: 200% auto;
}

@keyframes titleGlow {
  0%, 100% { filter: drop-shadow(0 0 15px rgba(0, 255, 255, 0.6)); }
  50% { filter: drop-shadow(0 0 25px rgba(0, 255, 255, 0.9)); }
}

.card-header .subtitle {
  margin: 0;
  color: #b0e0ff;
  font-size: 14px;
  letter-spacing: 2px;
  text-shadow: 0 0 10px rgba(0, 255, 255, 0.5);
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

/* ========== 登录按钮 ========== */
.login-btn {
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

.login-btn:hover {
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
</style>
