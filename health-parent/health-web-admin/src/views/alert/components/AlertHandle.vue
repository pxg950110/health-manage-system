<template>
  <h-dialog v-model="visible" title="处理预警" width="600" @close="handleClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="处理动作" prop="action">
        <el-radio-group v-model="form.action">
          <el-radio label="confirm">确认预警</el-radio>
          <el-radio label="ignore">忽略预警</el-radio>
          <el-radio label="transfer">转交他人</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="处理结果" prop="result">
        <el-radio-group v-model="form.result">
          <el-radio label="normal">已恢复正常</el-radio>
          <el-radio label="following">持续观察</el-radio>
          <el-radio label="intervention">需要干预</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="备注说明" prop="remark">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="4"
          placeholder="请输入处理说明"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="后续随访" prop="followUp">
        <el-checkbox v-model="form.needFollowUp">需要后续随访</el-checkbox>
      </el-form-item>

      <el-form-item v-if="form.needFollowUp" label="随访时间" prop="followUpDate">
        <el-date-picker
          v-model="form.followUpDate"
          type="datetime"
          placeholder="选择随访时间"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DD HH:mm"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        提交
      </el-button>
    </template>
  </h-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import HDialog from '@/components/common/HDialog.vue'
import { handleAlert } from '@/api/alert'
import { ElMessage } from 'element-plus'

interface Props {
  modelValue: boolean
  alertId: string
}

const props = defineProps<Props>()
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  success: []
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const formRef = ref()
const submitting = ref(false)

const form = reactive({
  action: 'confirm',
  result: 'following',
  remark: '',
  needFollowUp: false,
  followUpDate: ''
})

const rules = {
  action: [{ required: true, message: '请选择处理动作', trigger: 'change' }],
  result: [{ required: true, message: '请选择处理结果', trigger: 'change' }],
  remark: [{ required: true, message: '请输入处理说明', trigger: 'blur' }],
  followUpDate: [
    { required: true, message: '请选择随访时间', trigger: 'change' }
  ]
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true

    await handleAlert(props.alertId, form)

    ElMessage.success('预警处理成功')
    emit('success')
    handleClose()
  } catch (error: any) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  } finally {
    submitting.value = false
  }
}

function handleClose() {
  visible.value = false
  formRef.value?.resetFields()
  Object.assign(form, {
    action: 'confirm',
    result: 'following',
    remark: '',
    needFollowUp: false,
    followUpDate: ''
  })
}

watch(() => props.modelValue, (val) => {
  if (!val) {
    formRef.value?.resetFields()
  }
})
</script>

<style lang="scss" scoped>
:deep(.el-form-item__content) {
  align-items: flex-start;
}
</style>
