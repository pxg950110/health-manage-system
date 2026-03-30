<template>
  <div class="change-password-container">
    <el-card class="change-password-card">
      <template #header>
        <div class="card-header">
          <span>Change Password</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="140px"
        class="password-form"
      >
        <!-- 旧密码 -->
        <el-form-item label="Current Password" prop="oldPassword">
          <el-input
            v-model="form.oldPassword"
            type="password"
            placeholder="Please enter current password"
            show-password
            clearable
          />
        </el-form-item>

        <!-- 新密码 -->
        <el-form-item label="New Password" prop="newPassword">
          <el-input
            v-model="form.newPassword"
            type="password"
            placeholder="Please enter new password (6-50 characters)"
            show-password
            clearable
          />
          <div class="password-strength">
            <span class="strength-label">Password Strength:</span>
            <el-progress
              :percentage="passwordStrength"
              :color="strengthColor"
              :stroke-width="8"
            />
            <span class="strength-text">{{ strengthText }}</span>
          </div>
        </el-form-item>

        <!-- 确认新密码 -->
        <el-form-item label="Confirm Password" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="Please confirm new password"
            show-password
            clearable
          />
        </el-form-item>

        <!-- 密码要求提示 -->
        <el-alert
          title="Password Requirements"
          type="info"
          :closable="false"
          show-icon
          class="password-requirements"
        >
          <ul>
            <li>Must be 6-50 characters long</li>
            <li>Cannot be the same as current password</li>
            <li>Recommended: Use a mix of letters, numbers, and symbols</li>
          </ul>
        </el-alert>

        <!-- 操作按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            Change Password
          </el-button>
          <el-button @click="handleCancel">Cancel</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { authApi, type ChangePasswordRequest } from '@/api/auth'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

// 表单数据
const form = reactive<ChangePasswordRequest>({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码强度计算
const passwordStrength = computed(() => {
  const password = form.newPassword
  if (!password) return 0

  let strength = 0
  if (password.length >= 6) strength += 20
  if (password.length >= 10) strength += 20
  if (/[a-z]/.test(password)) strength += 15
  if (/[A-Z]/.test(password)) strength += 15
  if (/[0-9]/.test(password)) strength += 15
  if (/[^a-zA-Z0-9]/.test(password)) strength += 15

  return Math.min(strength, 100)
})

const strengthColor = computed(() => {
  const strength = passwordStrength.value
  if (strength < 40) return '#f56c6c'
  if (strength < 70) return '#e6a23c'
  return '#3B82F6'
})

const strengthText = computed(() => {
  const strength = passwordStrength.value
  if (strength < 40) return 'Weak'
  if (strength < 70) return 'Medium'
  return 'Strong'
})

// 自定义验证规则
const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('Please confirm your password'))
  } else if (value !== form.newPassword) {
    callback(new Error('The two passwords do not match'))
  } else {
    callback()
  }
}

// 表单验证规则
const rules: FormRules = {
  oldPassword: [
    { required: true, message: 'Please enter current password', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: 'Please enter new password', trigger: 'blur' },
    { min: 6, max: 50, message: 'Password length must be 6-50 characters', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: 'Please confirm new password', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 提交表单
async function handleSubmit() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        await authApi.changePassword({
          oldPassword: form.oldPassword,
          newPassword: form.newPassword,
          confirmPassword: form.confirmPassword
        })

        ElMessage.success({
          message: 'Password changed successfully. Please login again.',
          duration: 3000
        })

        // 清除本地存储的token
        localStorage.removeItem('access_token')
        localStorage.removeItem('refresh_token')

        // 延迟跳转到登录页
        setTimeout(() => {
          router.push('/login')
        }, 1500)
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Failed to change password')
      } finally {
        loading.value = false
      }
    }
  })
}

// 取消操作
function handleCancel() {
  formRef.value?.resetFields()
  router.back()
}
</script>

<style scoped>
.change-password-container {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.change-password-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  font-size: 18px;
  font-weight: 600;
}

.password-form {
  padding: 20px 0;
}

.password-strength {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.strength-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  white-space: nowrap;
  min-width: 120px;
}

.strength-text {
  font-size: 12px;
  font-weight: 600;
  min-width: 50px;
}

.password-requirements {
  margin-bottom: 20px;
}

.password-requirements ul {
  margin: 8px 0 0 0;
  padding-left: 20px;
}

.password-requirements li {
  margin: 4px 0;
  font-size: 13px;
  color: var(--el-text-color-regular);
}
</style>
