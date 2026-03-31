<template>
  <div class="profile-page">
    <PageBar title="个人中心" icon="User" />

    <!-- 用户头像 + 基本信息 -->
    <div class="card profile-card">
      <div class="card-header">
        <h3 class="card-title">个人资料</h3>
      </div>

      <div class="profile-content">
        <!-- 头像区域 -->
        <div class="avatar-section">
          <div class="avatar-wrapper">
            <el-avatar :size="96" :src="form.avatar_url || ''" class="user-avatar">
              {{ form.username?.[0]?.toUpperCase() }}
            </el-avatar>
            <div class="avatar-status" :class="form.is_active ? 'active' : 'inactive'"></div>
          </div>
          <div class="avatar-info">
            <h2 class="user-name">{{ form.username || '用户' }}</h2>
            <span class="status-badge" :class="form.is_active ? 'active' : 'inactive'">
              {{ form.is_active ? '活跃' : '未激活' }}
            </span>
          </div>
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
            <el-button type="primary" size="small" class="upload-btn">更换头像</el-button>
          </el-upload>
        </div>

        <div class="avatar-tip">支持 JPG、PNG、GIF、WEBP 格式，最大 5MB</div>
      </div>
    </div>

    <!-- 基本信息 -->
    <div class="card info-card">
      <div class="card-header">
        <h3 class="card-title">基本信息</h3>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        class="info-form"
      >
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="用户名">
              <el-input v-model="form.username" disabled class="form-input" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱地址" class="form-input" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="注册时间">
              <span class="info-value">{{ formatDate(form.created_at) }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账号状态">
              <span class="status-badge" :class="form.is_active ? 'active' : 'inactive'">
                {{ form.is_active ? '活跃' : '未激活' }}
              </span>
            </el-form-item>
          </el-col>
        </el-row>

        <div class="form-actions">
          <el-button type="primary" @click="handleSubmit" :loading="loading" class="btn-primary">
            保存修改
          </el-button>
          <el-button @click="handleCancel" class="btn-secondary">取消</el-button>
        </div>
      </el-form>
    </div>

    <!-- 安全设置 -->
    <div class="card security-card">
      <div class="card-header">
        <h3 class="card-title">安全设置</h3>
      </div>

      <div class="security-content">
        <div class="security-item">
          <div class="security-info">
            <div class="security-icon">
              <el-icon :size="20"><Key /></el-icon>
            </div>
            <div class="security-detail">
              <span class="security-label">登录密码</span>
              <span class="security-desc">定期修改密码有助于保护账号安全</span>
            </div>
          </div>
          <el-button @click="goToChangePassword" class="btn-outline">
            修改密码
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Key } from '@element-plus/icons-vue'
import { ElMessage, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { userApi, type UserProfile } from '@/api/user'
import PageBar from '@/components/common/PageBar.vue'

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
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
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
    ElMessage.error(error.response?.data?.message || '加载个人资料失败')
  } finally {
    loading.value = false
  }
}

// 头像上传前验证
const beforeAvatarUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const isImage = rawFile.type.startsWith('image/')
  const isLt5M = rawFile.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
    return false
  }
  return true
}

// 头像上传成功
const onAvatarSuccess = (response: any) => {
  if (response.code === 200) {
    form.avatar_url = response.data.url
    ElMessage.success('头像更新成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 头像上传失败
const onAvatarError = () => {
  ElMessage.error('头像上传失败')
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
        ElMessage.success('个人资料更新成功')
        // 更新原始数据
        Object.assign(originalData, form)
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || '更新个人资料失败')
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
.profile-page {
  padding: 24px;
  background: #F5F7FA;
  min-height: calc(100vh - 120px);
  max-width: 900px;
  margin: 0 auto;
}

/* 卡片 */
.card {
  background: #FFFFFF;
  border: none;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.card-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #F3F4F6;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

/* 头像区域 */
.profile-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.user-avatar {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  font-size: 32px;
  color: #FFFFFF;
  font-weight: 600;
}

.avatar-status {
  position: absolute;
  bottom: 4px;
  right: 4px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 2px solid #FFFFFF;
}

.avatar-status.active {
  background: #22C55E;
}

.avatar-status.inactive {
  background: #9CA3AF;
}

.avatar-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.user-name {
  font-size: 20px;
  font-weight: 700;
  color: #1F2937;
  margin: 0;
}

.upload-btn {
  border-radius: 8px;
  flex-shrink: 0;
}

.avatar-tip {
  font-size: 12px;
  color: #9CA3AF;
  padding-left: 116px;
}

/* 状态标签 */
.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.active {
  background: #F0FDF4;
  color: #22C55E;
}

.status-badge.inactive {
  background: #F3F4F6;
  color: #9CA3AF;
}

/* 信息表单 */
.info-form {
  padding-top: 8px;
}

.form-input {
  border-radius: 8px;
}

.info-value {
  font-size: 14px;
  color: #1F2937;
}

/* 表单操作 */
.form-actions {
  display: flex;
  gap: 12px;
  padding-top: 24px;
  border-top: 1px solid #F3F4F6;
  margin-top: 8px;
}

.btn-primary {
  background: #3B82F6;
  border-color: #3B82F6;
  border-radius: 8px;
}

.btn-primary:hover {
  background: #2563EB;
  border-color: #2563EB;
}

.btn-secondary {
  border-radius: 8px;
  border-color: #E5E7EB;
}

.btn-secondary:hover {
  color: #3B82F6;
  border-color: #3B82F6;
}

/* 安全设置 */
.security-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.security-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: #F9FAFB;
  border-radius: 10px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.security-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.security-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background: #FFFBEB;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #F59E0B;
  flex-shrink: 0;
}

.security-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.security-label {
  font-size: 14px;
  font-weight: 600;
  color: #1F2937;
}

.security-desc {
  font-size: 12px;
  color: #6B7280;
}

.btn-outline {
  border-radius: 8px;
  border-color: #E5E7EB;
  color: #1F2937;
}

.btn-outline:hover {
  color: #3B82F6;
  border-color: #3B82F6;
  background: #EFF6FF;
}

/* Element Plus 表单覆盖 */
:deep(.el-form-item__label) {
  color: #6B7280;
  font-weight: 500;
}

:deep(.el-input.is-disabled .el-input__wrapper) {
  background: #F9FAFB;
  color: #9CA3AF;
}
</style>
