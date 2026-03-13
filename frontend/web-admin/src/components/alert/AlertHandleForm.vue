<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="600px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="预警ID" prop="alertId">
        <el-input v-model="formData.alertId" disabled />
      </el-form-item>

      <el-form-item label="患者信息" prop="patientInfo">
        <div class="patient-info">
          <el-tag type="info">{{ patientInfo?.name || '未知' }}</el-tag>
          <span class="patient-id">{{ patientInfo?.id || '-' }}</span>
        </div>
      </el-form-item>

      <el-form-item label="处理状态" prop="status">
        <el-select v-model="formData.status" placeholder="请选择处理状态" style="width: 100%">
          <el-option label="待处理" value="pending" />
          <el-option label="处理中" value="processing" />
          <el-option label="已解决" value="resolved" />
          <el-option label="已忽略" value="ignored" />
          <el-option label="已转诊" value="referred" />
        </el-select>
      </el-form-item>

      <el-form-item label="处理方式" prop="handlingType">
        <el-select v-model="formData.handlingType" placeholder="请选择处理方式" style="width: 100%">
          <el-option label="电话联系" value="phone" />
          <el-option label="短信通知" value="sms" />
          <el-option label="APP推送" value="push" />
          <el-option label="线下随访" value="visit" />
          <el-option label="转诊处理" value="referral" />
          <el-option label="其他" value="other" />
        </el-select>
      </el-form-item>

      <el-form-item label="处理结果" prop="result">
        <el-select v-model="formData.result" placeholder="请选择处理结果" style="width: 100%">
          <el-option label="病情稳定" value="stable" />
          <el-option label="需进一步观察" value="observe" />
          <el-option label="需要就医" value="medical" />
          <el-option label="紧急送医" value="emergency" />
          <el-option label="误报" value="false_alarm" />
        </el-select>
      </el-form-item>

      <el-form-item label="处理说明" prop="notes">
        <el-input
          v-model="formData.notes"
          type="textarea"
          :rows="4"
          placeholder="请输入处理说明、患者反馈等信息"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="下次跟进" prop="followUpDate">
        <el-date-picker
          v-model="formData.followUpDate"
          type="datetime"
          placeholder="选择下次跟进时间"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="添加提醒">
        <el-switch v-model="formData.setReminder" />
        <span v-if="formData.setReminder" class="reminder-text">
          提前 {{ formData.reminderMinutes }} 分钟提醒
        </span>
      </el-form-item>

      <el-form-item v-if="formData.setReminder" label="提醒时间" prop="reminderMinutes">
        <el-slider
          v-model="formData.reminderMinutes"
          :min="5"
          :max="120"
          :step="5"
          :marks="{ 5: '5分钟', 30: '30分钟', 60: '1小时', 120: '2小时' }"
          style="width: calc(100% - 40px); margin-left: 40px"
        />
      </el-form-item>

      <el-form-item label="相关附件">
        <el-upload
          v-model:file-list="formData.attachments"
          action="/api/upload"
          multiple
          :limit="5"
          :on-preview="handlePreview"
          :on-remove="handleRemove"
          :on-success="handleSuccess"
          :before-upload="beforeUpload"
        >
          <el-button size="small" type="primary" icon="Upload">点击上传</el-button>
          <template #tip>
            <div class="upload-tip">支持jpg/png/pdf文件，单个文件不超过5MB</div>
          </template>
        </el-upload>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          提交
        </el-button>
        <el-button type="success" :loading="submitting" @click="handleSubmitAndNext">
          提交并处理下一条
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules, type UploadUserFile, type UploadProps } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'

interface PatientInfo {
  id: string
  name: string
}

interface AlertHandleData {
  alertId: string
  status: string
  handlingType: string
  result: string
  notes: string
  followUpDate?: string
  setReminder: boolean
  reminderMinutes: number
  attachments: UploadUserFile[]
}

interface Props {
  modelValue: boolean
  alertId?: string
  patientInfo?: PatientInfo
  initialData?: Partial<AlertHandleData>
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: false,
  alertId: '',
  patientInfo: undefined,
  initialData: undefined
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  submit: [data: AlertHandleData]
  submitAndNext: []
}>()

const formRef = ref<FormInstance>()
const submitting = ref(false)

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const title = computed(() => {
  return props.alertId ? '处理预警' : '添加处理记录'
})

const defaultFormData: AlertHandleData = {
  alertId: '',
  status: 'processing',
  handlingType: 'phone',
  result: 'stable',
  notes: '',
  followUpDate: '',
  setReminder: false,
  reminderMinutes: 30,
  attachments: []
}

const formData = ref<AlertHandleData>({ ...defaultFormData })

const rules: FormRules = {
  status: [
    { required: true, message: '请选择处理状态', trigger: 'change' }
  ],
  handlingType: [
    { required: true, message: '请选择处理方式', trigger: 'change' }
  ],
  result: [
    { required: true, message: '请选择处理结果', trigger: 'change' }
  ],
  notes: [
    { required: true, message: '请输入处理说明', trigger: 'blur' },
    { min: 5, message: '处理说明至少5个字符', trigger: 'blur' }
  ]
}

watch(() => props.alertId, (newId) => {
  if (newId) {
    formData.value.alertId = newId
  }
}, { immediate: true })

watch(() => props.initialData, (newData) => {
  if (newData) {
    formData.value = { ...defaultFormData, ...newData }
  }
}, { deep: true, immediate: true })

watch(visible, (val) => {
  if (val) {
    resetForm()
  }
})

function resetForm() {
  formData.value = {
    ...defaultFormData,
    alertId: props.alertId
  }
  formRef.value?.clearValidate()
}

function handleClose() {
  visible.value = false
  resetForm()
}

async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitting.value = true

    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 500))

    emit('submit', { ...formData.value })
    ElMessage.success('提交成功')
    visible.value = false
  } catch (error) {
    console.error('Form validation failed:', error)
  } finally {
    submitting.value = false
  }
}

async function handleSubmitAndNext() {
  await handleSubmit()
  if (!submitting.value) {
    emit('submitAndNext')
  }
}

const handlePreview: UploadProps['onPreview'] = (file) => {
  console.log('Preview file:', file)
}

const handleRemove: UploadProps['onRemove'] = (file) => {
  console.log('Remove file:', file)
}

const handleSuccess: UploadProps['onSuccess'] = (response, file) => {
  console.log('Upload success:', response, file)
}

const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    ElMessage.error('文件大小不能超过5MB')
  }
  return isLt5M
}

defineExpose({
  resetForm
})
</script>

<style scoped>
.patient-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.patient-id {
  font-size: 12px;
  color: #909399;
}

.reminder-text {
  margin-left: 12px;
  font-size: 13px;
  color: #606266;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

:deep(.el-slider__marks-text) {
  font-size: 11px;
}
</style>
