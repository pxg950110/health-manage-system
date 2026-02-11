<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>Personal Profile</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="profile-form"
      >
        <!-- 头像上传 -->
        <el-form-item label="Avatar">
          <div class="avatar-upload-container">
            <el-avatar :size="100" :src="form.avatar_url || ''">
              {{ form.username?.[0]?.toUpperCase() }}
            </el-avatar>
            <div class="avatar-upload-actions">
              <el-upload
                :action="uploadUrl"
                :headers="uploadHeaders"
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :on-success="onAvatarSuccess"
                :on-error="onAvatarError"
                accept="image/*"
                name="file"
              >
                <el-button type="primary" size="small">Change Avatar</el-button>
              </el-upload>
              <div class="upload-tip">Supports JPG, PNG, GIF, WEBP (max 5MB)</div>
            </div>
          </div>
        </el-form-item>

        <!-- 用户名（只读） -->
        <el-form-item label="Username">
          <el-input v-model="form.username" disabled />
        </el-form-item>

        <!-- 邮箱 -->
        <el-form-item label="Email" prop="email">
          <el-input v-model="form.email" placeholder="Please enter email" />
        </el-form-item>

        <!-- 账号状态 -->
        <el-form-item label="Status">
          <el-tag :type="form.is_active ? 'success' : 'danger'">
            {{ form.is_active ? 'Active' : 'Inactive' }}
          </el-tag>
        </el-form-item>

        <!-- 注册时间 -->
        <el-form-item label="Registered At">
          <span>{{ formatDate(form.created_at) }}</span>
        </el-form-item>

        <!-- 操作按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            Save Changes
          </el-button>
          <el-button @click="handleCancel">Cancel</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 密码修改卡片 -->
    <el-card class="password-card">
      <template #header>
        <div class="card-header">
          <span>Security Settings</span>
        </div>
      </template>
      <div class="security-actions">
        <el-button type="warning" @click="goToChangePassword" :icon="Key">
          Change Password
        </el-button>
        <p class="security-tip">Regularly changing your password helps protect your account security.</p>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Key } from '@element-plus/icons-vue'
import { ElMessage, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { userApi, type UserProfile } from '@/api/user'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)
const uploadUrl = import.meta.env.VITE_API_BASE_URL + '/file/upload-avatar'
const uploadHeaders = ref<Record<string, string>>({})

// 表单数据
const form = reactive<Partial<UserProfile>>({
  username: '',
  email: '',
  is_active: false,
  avatar_url: '',
  created_at: ''
})

// 原始数据（用于取消操作）
const originalData = reactive<Partial<UserProfile>>({})

// 表单验证规则
const rules: FormRules = {
  email: [
    { required: true, message: 'Please enter email', trigger: 'blur' },
    { type: 'email', message: 'Please enter a valid email address', trigger: 'blur' }
  ]
}

// 格式化日期
function formatDate(dateStr?: string) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

// 获取用户资料
async function fetchProfile() {
  try {
    loading.value = true
    const response = await userApi.getProfile()
    const data = response.data

    Object.assign(form, data)
    Object.assign(originalData, data)

    // 设置上传请求头
    const token = localStorage.getItem('access_token')
    if (token) {
      uploadHeaders.value = { Authorization: `Bearer ${token}` }
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Failed to load profile')
  } finally {
    loading.value = false
  }
}

// 头像上传前验证
const beforeAvatarUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const isImage = rawFile.type.startsWith('image/')
  const isLt5M = rawFile.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('You can only upload image files!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('Image size must be smaller than 5MB!')
    return false
  }
  return true
}

// 头像上传成功
const onAvatarSuccess = (response: any) => {
  if (response.code === 200) {
    form.avatar_url = response.data.url
    ElMessage.success('Avatar updated successfully')
  } else {
    ElMessage.error(response.message || 'Upload failed')
  }
}

// 头像上传失败
const onAvatarError = () => {
  ElMessage.error('Avatar upload failed')
}

// 提交表单
async function handleSubmit() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        await userApi.updateProfile({
          email: form.email,
          preferences: form.preferences
        })
        ElMessage.success('Profile updated successfully')
        // 更新原始数据
        Object.assign(originalData, form)
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Failed to update profile')
      } finally {
        loading.value = false
      }
    }
  })
}

// 取消操作
function handleCancel() {
  Object.assign(form, originalData)
  formRef.value?.clearValidate()
}

// 跳转到修改密码页面
function goToChangePassword() {
  router.push('/change-password')
}

onMounted(() => {
  fetchProfile()
})
</script>

<style scoped>
.profile-container {
  max-width: 800px;
  margin: 0 auto;
}

.profile-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  font-size: 18px;
  font-weight: 600;
}

.profile-form {
  padding: 20px 0;
}

.avatar-upload-container {
  display: flex;
  align-items: center;
  gap: 24px;
}

.avatar-upload-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.upload-tip {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.password-card {
  margin-top: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.security-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.security-tip {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin: 0;
}
</style>
