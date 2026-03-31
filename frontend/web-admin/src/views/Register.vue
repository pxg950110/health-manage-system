<template>
  <div class="register-container">
    <!-- 左侧品牌展示区 -->
    <div class="brand-section">
      <div class="brand-content">
        <!-- Logo -->
        <div class="brand-logo">
          <div class="brand-logo-icon">
            <svg viewBox="0 0 24 24" fill="currentColor"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 3c1.93 0 3.5 1.57 3.5 3.5S13.93 13 12 13s-3.5-1.57-3.5-3.5S10.07 6 12 6zm7 13H5v-.23c0-.62.28-1.2.76-1.58C7.47 15.82 9.64 15 12 15s4.53.82 6.24 2.19c.48.38.76.97.76 1.58V19z"/></svg>
          </div>
          <span class="brand-logo-text">HealthManager</span>
        </div>
        <!-- 标题 -->
        <h1 class="brand-title">创建您的账户</h1>
        <p class="brand-subtitle">加入我们，开启智能健康管理之旅<br>安全可靠的医疗数据管理平台</p>
      </div>
    </div>

    <!-- 右侧注册表单区 -->
    <div class="register-section">
      <div class="register-form-wrapper">
        <h2 class="form-title">{{ $t('auth.createAccount') }}</h2>
        <p class="form-subtitle">请填写以下信息创建您的账号</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="0"
          @submit.prevent="handleRegister"
        >
          <el-form-item prop="username">
            <label class="form-label">{{ $t('auth.username') }}</label>
            <el-input
              v-model="form.username"
              :placeholder="$t('auth.usernamePlaceholder')"
              prefix-icon="User"
              size="large"
              class="form-input"
              clearable
              @blur="checkUsername"
            >
              <template #suffix>
                <el-icon v-if="usernameStatus.checking" class="is-loading"><Loading /></el-icon>
                <el-icon v-else-if="usernameStatus.exists" style="color: #EF4444"><CircleClose /></el-icon>
                <el-icon v-else-if="usernameStatus.available" style="color: #22C55E"><CircleCheck /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="email">
            <label class="form-label">{{ $t('auth.email') }}</label>
            <el-input
              v-model="form.email"
              :placeholder="$t('auth.emailPlaceholder')"
              prefix-icon="Message"
              size="large"
              class="form-input"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <label class="form-label">{{ $t('auth.password') }}</label>
            <el-input
              v-model="form.password"
              type="password"
              :placeholder="$t('auth.passwordPlaceholder')"
              prefix-icon="Lock"
              size="large"
              show-password
              class="form-input"
              clearable
            />
          </el-form-item>

          <!-- 密码强度 -->
          <div class="password-strength" v-if="form.password">
            <div class="strength-bar">
              <div class="strength-fill" :style="{ width: passwordStrength.percent + '%' }" :class="passwordStrength.level"></div>
            </div>
            <span class="strength-text" :class="passwordStrength.level">{{ passwordStrength.text }}</span>
          </div>

          <el-form-item prop="confirmPassword">
            <label class="form-label">{{ $t('auth.confirmPassword') }}</label>
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
              class="form-input"
              clearable
              @keyup.enter="handleRegister"
            />
          </el-form-item>

          <!-- 条款协议 -->
          <div class="terms-row">
            <el-checkbox v-model="agreedTerms">
              <span class="terms-text">
                我已阅读并同意
                <a href="javascript:void(0)" class="terms-link">《用户协议》</a>
                和
                <a href="javascript:void(0)" class="terms-link">《隐私政策》</a>
              </span>
            </el-checkbox>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              :disabled="!agreedTerms"
              class="submit-btn"
              @click="handleRegister"
            >
              {{ $t('auth.register') }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">{{ $t('auth.hasAccount') }}</span>
          <router-link to="/login" class="footer-link">{{ $t('auth.goToLogin') }}</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { authApi } from '@/api/auth'

const router = useRouter()
const { t } = useI18n()
const formRef = ref<FormInstance>()
const loading = ref(false)
const agreedTerms = ref(false)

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

let checkTimer: ReturnType<typeof setTimeout> | null = null

async function checkUsername() {
  if (checkTimer) clearTimeout(checkTimer)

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

// 密码强度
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
const validateEmail = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error(t('auth.emailRequired')))
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
    callback(new Error(t('auth.emailInvalid')))
  } else {
    callback()
  }
}

const validatePass = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error(t('auth.passwordRequired')))
  } else if (value.length < 6) {
    callback(new Error(t('auth.passwordLengthError')))
  } else {
    if (form.confirmPassword) formRef.value?.validateField('confirmPassword')
    callback()
  }
}

const validatePass2 = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error(t('auth.passwordMismatch')))
  } else {
    callback()
  }
}

const validateUsername = (_rule: any, _value: string, callback: any) => {
  if (usernameStatus.exists) {
    callback(new Error(t('auth.usernameExists')))
  } else {
    callback()
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: t('auth.usernameRequired'), trigger: 'blur' },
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

async function handleRegister() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!agreedTerms.value) {
        ElMessage.warning('请先同意用户协议和隐私政策')
        return
      }

      loading.value = true
      try {
        await authApi.register({
          username: form.username,
          email: form.email,
          password: form.password,
          confirmPassword: form.confirmPassword
        })

        ElMessage.success(t('auth.registerSuccess'))
        router.push('/login')
      } catch (error: any) {
        const msg = error.response?.data?.message || error.response?.data?.detail || t('auth.registerFailed')
        ElMessage.error(msg)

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
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  font-family: 'Space Grotesk', 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
}

/* ========== 左侧品牌区 ========== */
.brand-section {
  width: 50%;
  background: #3B82F6;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 80px;
}

.brand-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 32px;
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-logo-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.brand-logo-icon svg {
  width: 100%;
  height: 100%;
}

.brand-logo-text {
  font-family: 'Space Grotesk', sans-serif;
  font-size: 28px;
  font-weight: 600;
  color: #fff;
}

.brand-title {
  font-family: 'Space Grotesk', sans-serif;
  font-size: 36px;
  font-weight: 600;
  color: #fff;
  letter-spacing: -1px;
  text-align: center;
  margin: 0;
}

.brand-subtitle {
  font-family: 'Inter', sans-serif;
  font-size: 16px;
  font-weight: normal;
  color: rgba(255, 255, 255, 0.8);
  text-align: center;
  line-height: 1.6;
  max-width: 400px;
  margin: 0;
}

/* ========== 右侧注册区 ========== */
.register-section {
  width: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 80px;
}

.register-form-wrapper {
  width: 400px;
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.form-title {
  font-family: 'Space Grotesk', sans-serif;
  font-size: 28px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.form-subtitle {
  font-family: 'Inter', sans-serif;
  font-size: 14px;
  font-weight: normal;
  color: #6B7280;
  margin: 0;
}

.register-form-wrapper > :first-child {
  margin-bottom: -20px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #1F2937;
  margin-bottom: 8px;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-form-item__error) {
  padding-top: 4px;
  font-size: 12px;
}

:deep(.form-input .el-input__wrapper) {
  height: 44px;
  padding: 10px 16px;
  border: 1px solid #E5E7EB;
  border-radius: 8px;
  font-size: 14px;
  background: #fff;
  box-shadow: none;
  transition: all 0.2s;
}

:deep(.form-input .el-input__wrapper:hover) {
  border-color: #D1D5DB;
}

:deep(.form-input .el-input__wrapper.is-focus) {
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

:deep(.form-input .el-input__inner) {
  color: #1F2937;
}

:deep(.form-input .el-input__inner::placeholder) {
  color: #9CA3AF;
}

:deep(.form-input .el-input__prefix) {
  color: #9CA3AF;
}

/* 密码强度 */
.password-strength {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: -12px 0 16px;
  padding: 0 2px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: #F3F4F6;
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition: all 0.3s;
  border-radius: 2px;
}

.strength-fill.weak { background: #EF4444; }
.strength-fill.medium { background: #F59E0B; }
.strength-fill.strong { background: #22C55E; }

.strength-text { font-size: 12px; }
.strength-text.weak { color: #EF4444; }
.strength-text.medium { color: #F59E0B; }
.strength-text.strong { color: #22C55E; }

/* 条款协议 */
.terms-row {
  margin-bottom: 32px;
}

.terms-text {
  color: #6B7280;
  font-size: 13px;
}

.terms-link {
  color: #3B82F6;
  font-weight: 500;
  text-decoration: none;
}

.terms-link:hover {
  color: #2563EB;
}

/* 注册按钮 */
.submit-btn {
  width: 100%;
  height: 48px;
  background: #3B82F6;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-family: 'Space Grotesk', sans-serif;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.2s;
}

.submit-btn:hover:not(:disabled) {
  background: #2563EB;
}

.submit-btn:disabled {
  background: #93C5FD;
  cursor: not-allowed;
}

/* 底部登录链接 */
.form-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 4px;
}

.footer-text {
  color: #6B7280;
  font-size: 13px;
}

.footer-link {
  color: #3B82F6;
  font-size: 13px;
  font-weight: 500;
  text-decoration: none;
}

.footer-link:hover {
  color: #2563EB;
}

/* ========== 响应式布局 ========== */
@media (max-width: 1024px) {
  .brand-section {
    padding: 60px 40px;
  }

  .brand-title {
    font-size: 28px;
  }

  .brand-subtitle {
    font-size: 14px;
  }

  .register-section {
    padding: 40px;
  }
}

@media (max-width: 768px) {
  .register-container {
    flex-direction: column;
  }

  .brand-section {
    width: 100%;
    min-height: 35vh;
    padding: 40px 20px;
  }

  .brand-title {
    font-size: 24px;
  }

  .brand-logo-text {
    font-size: 22px;
  }

  .register-section {
    width: 100%;
    min-height: 65vh;
    padding: 30px 20px;
  }

  .register-form-wrapper {
    width: 100%;
    max-width: 400px;
  }
}
</style>
