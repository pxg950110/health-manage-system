<template>
  <div class="login-container">
    <!-- 左侧品牌展示区 -->
    <div class="brand-section">
      <!-- 背景装饰圆环 -->
      <div class="bg-ring ring-1"></div>
      <div class="bg-ring ring-2"></div>

      <!-- DNA螺旋装饰 -->
      <div class="dna-decoration">
        <div class="dna-dot" v-for="i in 8" :key="i" :style="{ animationDelay: (i * 0.2) + 's' }"></div>
      </div>

      <!-- 心电图装饰 -->
      <div class="ecg-decoration">
        <svg viewBox="0 0 200 60">
          <path class="ecg-path" d="M0,30 L40,30 L50,30 L60,10 L70,50 L80,5 L90,55 L100,30 L140,30 L150,30 L160,15 L170,45 L180,30 L200,30"/>
        </svg>
      </div>

      <!-- 品牌内容 -->
      <div class="brand-content">
        <div class="brand-logo">
          <svg viewBox="0 0 24 24">
            <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 3c1.93 0 3.5 1.57 3.5 3.5S13.93 13 12 13s-3.5-1.57-3.5-3.5S10.07 6 12 6zm7 13H5v-.23c0-.62.28-1.2.76-1.58C7.47 15.82 9.64 15 12 15s4.53.82 6.24 2.19c.48.38.76.97.76 1.58V19z"/>
          </svg>
        </div>
        <h1 class="brand-title">智慧健康管理平台</h1>
        <p class="brand-subtitle">SMART HEALTH MANAGEMENT PLATFORM</p>
      </div>
    </div>

    <!-- 右侧登录表单区 -->
    <div class="login-section">
      <el-card class="login-card">
        <div class="login-header">
          <h2>{{ $t('auth.welcomeLogin') }}</h2>
          <p>{{ $t('auth.loginDesc') }}</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="0"
          @submit.prevent="handleLogin"
        >
          <el-form-item prop="username" class="form-item-with-gap">
            <label class="form-label">{{ $t('auth.username') }}</label>
            <el-input
              v-model="form.username"
              :placeholder="$t('auth.usernamePlaceholder')"
              prefix-icon="User"
              size="large"
              class="form-input"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password" class="form-item-with-gap">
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
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <!-- 选项行：记住密码 / 忘记密码 -->
          <div class="options-row">
            <el-checkbox v-model="rememberMe" :label="$t('auth.rememberMe')" />
            <router-link to="/forgot-password" class="forgot-link">
              {{ $t('auth.forgotPassword') }}
            </router-link>
          </div>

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

        <div class="login-footer">
          <span>{{ $t('auth.noAccount') }}</span>
          <router-link to="/register">{{ $t('auth.goToRegister') }}</router-link>
        </div>

        <div class="language-switcher">
          <LanguageSwitcher />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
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
const rememberMe = ref(false)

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

        // 处理记住密码功能
        if (rememberMe.value) {
          localStorage.setItem('rememberedUsername', form.username)
          localStorage.setItem('rememberMe', 'true')
        } else {
          localStorage.removeItem('rememberedUsername')
          localStorage.removeItem('rememberMe')
        }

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

// 恢复记住的用户名
onMounted(() => {
  const savedRememberMe = localStorage.getItem('rememberMe')
  if (savedRememberMe === 'true') {
    rememberMe.value = true
    form.username = localStorage.getItem('rememberedUsername') || ''
  }
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.login-container {
  min-height: 100vh;
  display: flex;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* ========== 左侧品牌区 ========== */
.brand-section {
  width: 50%;
  background: linear-gradient(135deg, #0F172A 0%, #0C4A6E 50%, #164E63 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

/* 背景装饰圆环 */
.bg-ring {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(14, 165, 233, 0.1);
}

.ring-1 {
  width: 600px;
  height: 600px;
  top: -100px;
  right: -200px;
}

.ring-2 {
  width: 400px;
  height: 400px;
  bottom: -100px;
  left: -100px;
  border-color: rgba(6, 182, 212, 0.1);
}

/* DNA螺旋装饰 */
.dna-decoration {
  position: absolute;
  right: 10%;
  top: 25%;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.dna-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #0EA5E9;
  box-shadow: 0 0 20px rgba(14, 165, 233, 0.6);
  animation: dnaFloat 4s ease-in-out infinite;
}

.dna-dot:nth-child(even) {
  background: #06B6D4;
  box-shadow: 0 0 20px rgba(6, 182, 212, 0.6);
  margin-left: 40px;
}

@keyframes dnaFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

/* 心电图装饰 */
.ecg-decoration {
  position: absolute;
  bottom: 15%;
  left: 5%;
  width: 200px;
  height: 60px;
}

.ecg-decoration svg {
  width: 100%;
  height: 100%;
}

.ecg-path {
  stroke: #0EA5E9;
  stroke-width: 2;
  fill: none;
  filter: drop-shadow(0 0 8px rgba(14, 165, 233, 0.6));
  stroke-dasharray: 500;
  animation: ecgDraw 2s linear infinite;
}

@keyframes ecgDraw {
  0% { stroke-dashoffset: 500; }
  100% { stroke-dashoffset: 0; }
}

/* 品牌内容 */
.brand-content {
  text-align: center;
  z-index: 10;
  padding: 40px;
}

.brand-logo {
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #0EA5E9 0%, #06B6D4 100%);
  border-radius: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 30px;
  box-shadow: 0 20px 60px rgba(14, 165, 233, 0.3);
}

.brand-logo svg {
  width: 60px;
  height: 60px;
  fill: white;
}

.brand-title {
  font-size: 42px;
  font-weight: 700;
  color: white;
  margin-bottom: 12px;
  letter-spacing: 4px;
}

.brand-subtitle {
  font-size: 16px;
  color: #7DD3FC;
  letter-spacing: 8px;
  text-transform: uppercase;
}

/* ========== 右侧登录区 ========== */
.login-section {
  width: 50%;
  background: #F0F9FF;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 24px;
  padding: 48px;
  box-shadow: 0 25px 50px rgba(14, 165, 233, 0.1);
  border: none;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 600;
  color: #0F172A;
  margin-bottom: 8px;
}

.login-header p {
  color: #64748B;
  font-size: 15px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #475569;
  margin-bottom: 8px;
}

/* 表单项间距 - 防止验证错误提示重叠 */
.form-item-with-gap {
  margin-bottom: 24px;
}

:deep(.el-form-item__error) {
  padding-top: 4px;
  font-size: 12px;
}

:deep(.form-input .el-input__wrapper) {
  height: 52px;
  padding: 0 16px;
  border: 2px solid #E2E8F0;
  border-radius: 12px;
  font-size: 15px;
  background: #F8FAFC;
  box-shadow: none;
  transition: all 0.3s;
}

:deep(.form-input .el-input__wrapper:hover) {
  border-color: #CBD5E1;
}

:deep(.form-input .el-input__wrapper.is-focus) {
  border-color: #0EA5E9;
  background: white;
  box-shadow: 0 0 0 4px rgba(14, 165, 233, 0.1);
}

:deep(.form-input .el-input__inner) {
  color: #0F172A;
}

:deep(.form-input .el-input__inner::placeholder) {
  color: #94A3B8;
}

/* 输入框前缀图标样式 */
:deep(.form-input .el-input__prefix) {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94A3B8;
  font-size: 20px;
  margin-right: 12px;
  height: 100%;
}

:deep(.form-input .el-input__prefix-inner) {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94A3B8;
}

:deep(.form-input .el-input__prefix-inner .el-icon) {
  font-size: 20px;
  color: #94A3B8;
  width: 20px;
  height: 20px;
}

:deep(.form-input .el-input__prefix svg) {
  width: 20px;
  height: 20px;
  color: #94A3B8;
}

/* 选项行：记住密码 / 忘记密码 */
.options-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.options-row :deep(.el-checkbox__label) {
  color: #64748B;
  font-size: 14px;
}

.forgot-link {
  color: #0EA5E9;
  font-size: 14px;
  text-decoration: none;
  cursor: pointer;
}

.forgot-link:hover {
  color: #06B6D4;
}

.login-btn {
  width: 100%;
  height: 52px;
  background: linear-gradient(135deg, #0EA5E9 0%, #06B6D4 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 16px;
  font-weight: 600;
  margin-top: 8px;
  transition: all 0.3s;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(14, 165, 233, 0.4);
}

.login-footer {
  text-align: center;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #E2E8F0;
  color: #64748B;
  font-size: 14px;
}

.login-footer a {
  color: #0EA5E9;
  text-decoration: none;
  font-weight: 500;
  margin-left: 4px;
}

.login-footer a:hover {
  color: #06B6D4;
}

.language-switcher {
  position: absolute;
  top: 16px;
  right: 16px;
}

/* ========== 响应式布局 ========== */
@media (max-width: 1024px) {
  .brand-title {
    font-size: 32px;
  }

  .brand-subtitle {
    font-size: 14px;
    letter-spacing: 6px;
  }

  .brand-logo {
    width: 100px;
    height: 100px;
  }

  .brand-logo svg {
    width: 50px;
    height: 50px;
  }
}

@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
  }

  .brand-section {
    width: 100%;
    min-height: 40vh;
    padding: 40px 20px;
  }

  .dna-decoration,
  .ecg-decoration {
    display: none;
  }

  .brand-title {
    font-size: 28px;
    letter-spacing: 2px;
  }

  .brand-subtitle {
    font-size: 12px;
    letter-spacing: 4px;
  }

  .brand-logo {
    width: 80px;
    height: 80px;
    border-radius: 20px;
    margin-bottom: 20px;
  }

  .brand-logo svg {
    width: 40px;
    height: 40px;
  }

  .login-section {
    width: 100%;
    min-height: 60vh;
    padding: 20px;
  }

  .login-card {
    padding: 32px 24px;
    border-radius: 20px;
  }

  .login-header h2 {
    font-size: 24px;
  }
}
</style>
