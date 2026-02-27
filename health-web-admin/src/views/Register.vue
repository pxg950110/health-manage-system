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

      <!-- 扫描线效果 -->
      <div class="scan-line"></div>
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
          <h2 class="title">{{ $t('auth.register') || '用户注册' }}</h2>
          <p class="subtitle">{{ $t('auth.createAccount') || '创建您的健康管理账户' }}</p>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="0"
        @submit.prevent="handleRegister"
      >
        <!-- 步骤指示器 -->
        <div class="step-indicator">
          <div class="step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
            <div class="step-number">1</div>
            <div class="step-label">基本信息</div>
          </div>
          <div class="step-line" :class="{ active: currentStep > 1 }"></div>
          <div class="step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
            <div class="step-number">2</div>
            <div class="step-label">安全设置</div>
          </div>
          <div class="step-line" :class="{ active: currentStep > 2 }"></div>
          <div class="step" :class="{ active: currentStep >= 3 }">
            <div class="step-number">3</div>
            <div class="step-label">完成注册</div>
          </div>
        </div>

        <!-- 步骤1：基本信息 -->
        <div v-show="currentStep === 1" class="form-step">
          <el-form-item prop="realName">
            <el-input
              v-model="form.realName"
              placeholder="真实姓名"
              prefix-icon="User"
              size="large"
              class="tech-input"
            />
          </el-form-item>

          <el-form-item prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="手机号码"
              prefix-icon="Phone"
              size="large"
              class="tech-input"
            />
          </el-form-item>

          <el-form-item prop="verificationCode">
            <div class="code-input-group">
              <el-input
                v-model="form.verificationCode"
                placeholder="验证码"
                prefix-icon="Key"
                size="large"
                class="tech-input"
                maxlength="6"
              />
              <el-button 
                type="primary" 
                class="code-btn"
                :disabled="countdown > 0"
                @click="sendCode"
              >
                {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>

          <el-form-item prop="idCard">
            <el-input
              v-model="form.idCard"
              placeholder="身份证号（选填）"
              prefix-icon="Postcard"
              size="large"
              class="tech-input"
            />
          </el-form-item>
        </div>

        <!-- 步骤2：安全设置 -->
        <div v-show="currentStep === 2" class="form-step">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="登录用户名"
              prefix-icon="User"
              size="large"
              class="tech-input"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="设置密码"
              prefix-icon="Lock"
              size="large"
              show-password
              class="tech-input"
            />
          </el-form-item>

          <!-- 密码强度指示器 -->
          <div class="password-strength">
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
              placeholder="确认密码"
              prefix-icon="Lock"
              size="large"
              show-password
              class="tech-input"
            />
          </el-form-item>
        </div>

        <!-- 步骤3：完成注册 -->
        <div v-show="currentStep === 3" class="form-step">
          <div class="success-preview">
            <div class="success-icon">
              <el-icon :size="60" color="#00ffff"><CircleCheck /></el-icon>
            </div>
            <h3>注册信息确认</h3>
            <div class="info-list">
              <div class="info-item">
                <span class="label">姓名：</span>
                <span class="value">{{ form.realName }}</span>
              </div>
              <div class="info-item">
                <span class="label">手机：</span>
                <span class="value">{{ maskPhone(form.phone) }}</span>
              </div>
              <div class="info-item">
                <span class="label">用户名：</span>
                <span class="value">{{ form.username }}</span>
              </div>
            </div>
            <el-checkbox v-model="agreement" class="agreement-checkbox">
              我已阅读并同意
              <a href="javascript:;" @click.stop="showAgreement('user')">《用户协议》</a>
              和
              <a href="javascript:;" @click.stop="showAgreement('privacy')">《隐私政策》</a>
            </el-checkbox>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button
            v-if="currentStep > 1"
            size="large"
            class="prev-btn"
            @click="prevStep"
          >
            上一步
          </el-button>
          
          <el-button
            v-if="currentStep < 3"
            type="primary"
            size="large"
            class="next-btn"
            @click="nextStep"
          >
            下一步
          </el-button>

          <el-button
            v-if="currentStep === 3"
            type="primary"
            size="large"
            :loading="loading"
            :disabled="!agreement"
            class="register-btn"
            @click="handleRegister"
          >
            立即注册
          </el-button>
        </div>
      </el-form>

      <div class="footer-links">
        <span>已有账号？</span>
        <router-link to="/login">立即登录</router-link>
      </div>
    </el-card>

    <!-- 协议对话框 -->
    <el-dialog
      v-model="agreementVisible"
      :title="agreementType === 'user' ? '用户协议' : '隐私政策'"
      width="600px"
      class="agreement-dialog"
    >
      <div class="agreement-content" v-html="agreementContent"></div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'

const router = useRouter()
const { t } = useI18n()
const formRef = ref<FormInstance>()
const loading = ref(false)
const particlesRef = ref<HTMLElement>()
const dnaRef = ref<HTMLElement>()
const currentStep = ref(1)
const countdown = ref(0)
const agreement = ref(false)
const agreementVisible = ref(false)
const agreementType = ref('user')

const form = reactive({
  realName: '',
  phone: '',
  verificationCode: '',
  idCard: '',
  username: '',
  password: '',
  confirmPassword: ''
})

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
  } else if (value.length < 8) {
    callback(new Error('密码长度不能少于8位'))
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

const rules: FormRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在2-20个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  verificationCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度在4-20个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/, message: '用户名必须以字母开头，只能包含字母、数字、下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, validator: validatePass, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validatePass2, trigger: 'blur' }
  ]
}

const agreementContent = computed(() => {
  if (agreementType.value === 'user') {
    return `
      <h4>用户协议</h4>
      <p>欢迎使用智慧健康管理平台！</p>
      <p>在使用本平台前，请您仔细阅读以下条款：</p>
      <ol>
        <li>您应当对通过本平台提交的所有信息的真实性、准确性负责。</li>
        <li>您应当妥善保管账号和密码，因账号密码泄露造成的损失由您自行承担。</li>
        <li>本平台提供的健康建议仅供参考，不作为医疗诊断依据。</li>
        <li>如有身体不适，请及时就医。</li>
      </ol>
    `
  } else {
    return `
      <h4>隐私政策</h4>
      <p>我们重视您的隐私保护，本政策说明我们如何收集、使用和保护您的个人信息：</p>
      <ol>
        <li>我们收集您的个人信息用于提供健康管理服务。</li>
        <li>未经您的同意，我们不会向第三方披露您的个人信息。</li>
        <li>我们采用业界标准的安全措施保护您的个人信息。</li>
        <li>您有权查询、更正、删除您的个人信息。</li>
      </ol>
    `
  }
})

// 发送验证码
async function sendCode() {
  if (!form.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  
  try {
    // TODO: 调用发送验证码API
    ElMessage.success('验证码已发送')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    ElMessage.error('验证码发送失败')
  }
}

// 下一步
async function nextStep() {
  if (!formRef.value) return
  
  const fieldsToValidate: string[][] = {
    1: ['realName', 'phone', 'verificationCode'],
    2: ['username', 'password', 'confirmPassword']
  }
  
  try {
    await formRef.value.validateField(fieldsToValidate[currentStep.value])
    currentStep.value++
  } catch (error) {
    // 验证失败
  }
}

// 上一步
function prevStep() {
  if (currentStep.value > 1) {
    currentStep.value--
  }
}

// 手机号脱敏
function maskPhone(phone: string) {
  if (!phone || phone.length !== 11) return phone
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 显示协议
function showAgreement(type: string) {
  agreementType.value = type
  agreementVisible.value = true
}

// 注册
async function handleRegister() {
  if (!agreement.value) {
    ElMessage.warning('请先同意用户协议和隐私政策')
    return
  }

  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // TODO: 调用注册API
        await new Promise(resolve => setTimeout(resolve, 1500))
        ElMessage.success('注册成功！')
        router.push('/login')
      } catch (error: any) {
        ElMessage.error(error.response?.data?.detail || '注册失败')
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
  padding: 20px 0;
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

/* 扫描线效果 */
.scan-line {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background: linear-gradient(90deg, transparent, #00ffff, transparent);
  animation: scanMove 4s linear infinite;
}

@keyframes scanMove {
  0% { top: 0; opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { top: 100%; opacity: 0; }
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
  width: 480px;
  max-height: 90vh;
  overflow-y: auto;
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
  padding: 25px 30px 10px;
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

/* ========== 步骤指示器 ========== */
.step-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 30px;
  padding: 0 20px;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.step-number {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(0, 255, 255, 0.1);
  border: 2px solid rgba(0, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(0, 255, 255, 0.5);
  font-size: 16px;
  font-weight: bold;
  transition: all 0.3s;
}

.step.active .step-number {
  background: rgba(0, 255, 255, 0.2);
  border-color: #00ffff;
  color: #00ffff;
  box-shadow: 0 0 15px rgba(0, 255, 255, 0.5);
}

.step.completed .step-number {
  background: linear-gradient(135deg, #00ffff, #0080ff);
  border-color: #00ffff;
  color: #000;
}

.step-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.step.active .step-label {
  color: #00ffff;
}

.step-line {
  width: 60px;
  height: 2px;
  background: rgba(0, 255, 255, 0.2);
  margin: 0 10px;
  margin-bottom: 24px;
  transition: all 0.3s;
}

.step-line.active {
  background: linear-gradient(90deg, #00ffff, #0080ff);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.5);
}

/* ========== 表单样式 ========== */
.form-step {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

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

/* 验证码输入组 */
.code-input-group {
  display: flex;
  gap: 12px;
}

.code-input-group .tech-input {
  flex: 1;
}

.code-btn {
  width: 120px;
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.2), rgba(0, 128, 255, 0.2));
  border: 1px solid rgba(0, 255, 255, 0.5);
  color: #00ffff;
  border-radius: 10px;
}

.code-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.3), rgba(0, 128, 255, 0.3));
}

.code-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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

/* ========== 成功预览 ========== */
.success-preview {
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  margin-bottom: 20px;
  animation: successPulse 2s ease-in-out infinite;
}

@keyframes successPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.success-preview h3 {
  color: #00ffff;
  margin: 0 0 20px;
  font-size: 20px;
}

.info-list {
  background: rgba(0, 255, 255, 0.05);
  border-radius: 10px;
  padding: 15px;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  justify-content: center;
  padding: 8px 0;
  border-bottom: 1px solid rgba(0, 255, 255, 0.1);
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  color: #888;
  margin-right: 10px;
}

.info-item .value {
  color: #fff;
}

/* 协议复选框 */
.agreement-checkbox {
  color: #888;
}

:deep(.agreement-checkbox .el-checkbox__label) {
  color: #888;
  font-size: 13px;
}

:deep(.agreement-checkbox .el-checkbox__inner) {
  background: rgba(0, 20, 40, 0.8);
  border-color: rgba(0, 255, 255, 0.3);
}

:deep(.agreement-checkbox .el-checkbox__input.is-checked .el-checkbox__inner) {
  background: #00ffff;
  border-color: #00ffff;
}

.agreement-checkbox a {
  color: #00ffff;
  text-decoration: none;
}

.agreement-checkbox a:hover {
  text-decoration: underline;
}

/* ========== 操作按钮 ========== */
.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 10px;
}

.prev-btn {
  flex: 1;
  height: 48px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(0, 255, 255, 0.3);
  border-radius: 10px;
  color: #00ffff;
  font-size: 16px;
  transition: all 0.3s;
}

.prev-btn:hover {
  background: rgba(0, 255, 255, 0.1);
  border-color: #00ffff;
}

.next-btn,
.register-btn {
  flex: 2;
  height: 48px;
  background: linear-gradient(135deg, #00ffff 0%, #0080ff 100%);
  border: none;
  border-radius: 10px;
  color: #000;
  font-size: 16px;
  font-weight: bold;
  letter-spacing: 1px;
  transition: all 0.3s;
}

.next-btn:hover,
.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(0, 255, 255, 0.4);
}

.register-btn:disabled {
  opacity: 0.5;
  transform: none;
  box-shadow: none;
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

/* ========== 协议对话框 ========== */
.agreement-dialog :deep(.el-dialog) {
  background: rgba(10, 20, 50, 0.95);
  border: 1px solid rgba(0, 255, 255, 0.3);
  border-radius: 15px;
}

.agreement-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(0, 255, 255, 0.2);
}

.agreement-dialog :deep(.el-dialog__title) {
  color: #00ffff;
}

.agreement-content {
  color: #ccc;
  line-height: 1.8;
  max-height: 400px;
  overflow-y: auto;
}

.agreement-content h4 {
  color: #00ffff;
  margin-bottom: 15px;
}

.agreement-content ol {
  padding-left: 20px;
}

.agreement-content li {
  margin-bottom: 10px;
}

/* ========== 滚动条美化 ========== */
.register-card::-webkit-scrollbar,
.agreement-content::-webkit-scrollbar {
  width: 6px;
}

.register-card::-webkit-scrollbar-track,
.agreement-content::-webkit-scrollbar-track {
  background: rgba(0, 255, 255, 0.1);
  border-radius: 3px;
}

.register-card::-webkit-scrollbar-thumb,
.agreement-content::-webkit-scrollbar-thumb {
  background: rgba(0, 255, 255, 0.3);
  border-radius: 3px;
}

.register-card::-webkit-scrollbar-thumb:hover,
.agreement-content::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 255, 255, 0.5);
}
</style>
