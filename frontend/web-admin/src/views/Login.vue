<template>
  <div class="login-container">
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
        <h1 class="brand-title">智能健康管理系统</h1>
        <p class="brand-subtitle">全面的慢病管理与健康监测平台<br>助力医疗机构实现数字化健康管理</p>
      </div>
    </div>

    <!-- 右侧登录表单区 -->
    <div class="login-section">
      <div class="login-form-wrapper">
        <h2 class="form-title">{{ $t('auth.welcomeLogin') }}</h2>
        <p class="form-subtitle">{{ $t('auth.loginDesc') }}</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="0"
          @submit.prevent="handleLogin"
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
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <!-- 记住我 / 忘记密码 -->
          <div class="options-row">
            <el-checkbox v-model="rememberMe">
              <span class="remember-text">{{ $t('auth.rememberMe') }}</span>
            </el-checkbox>
            <router-link to="/forgot-password" class="forgot-link">
              {{ $t('auth.forgotPassword') }}
            </router-link>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="submit-btn"
              @click="handleLogin"
            >
              {{ $t('auth.login') }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">{{ $t('auth.noAccount') }}</span>
          <router-link to="/register" class="footer-link">{{ $t('auth.goToRegister') }}</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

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

onMounted(() => {
  const savedRememberMe = localStorage.getItem('rememberMe')
  if (savedRememberMe === 'true') {
    rememberMe.value = true
    form.username = localStorage.getItem('rememberedUsername') || ''
  }
})
</script>

<style scoped>
.login-container {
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

/* ========== 右侧登录区 ========== */
.login-section {
  width: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80px;
}

.login-form-wrapper {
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

/* 使标题和副标题间距小 */
.login-form-wrapper > :first-child {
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

/* 选项行 */
.options-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.remember-text {
  color: #6B7280;
  font-size: 13px;
}

.forgot-link {
  color: #3B82F6;
  font-size: 13px;
  text-decoration: none;
  cursor: pointer;
}

.forgot-link:hover {
  color: #2563EB;
}

/* 登录按钮 */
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

.submit-btn:hover {
  background: #2563EB;
}

/* 底部注册链接 */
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

  .brand-title {
    font-size: 24px;
  }

  .brand-logo-text {
    font-size: 22px;
  }

  .login-section {
    width: 100%;
    min-height: 60vh;
    padding: 40px 20px;
  }

  .login-form-wrapper {
    width: 100%;
    max-width: 400px;
  }
}
</style>
