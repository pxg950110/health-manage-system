<template>
  <el-dialog v-model="visible" title="批量导入患者" width="600px" :close-on-click-modal="false" @close="handleClose">
    <!-- 步骤条 -->
    <el-steps :active="currentStep" finish-status="success" simple style="margin-bottom: 20px">
      <el-step title="上传文件" :status="currentStep >= 1 ? 'success' : 'process'" />
      <el-step title="数据预览" :status="currentStep >= 2 ? 'success' : 'process'" />
      <el-step title="导入结果" :status="currentStep >= 3 ? 'success' : 'process'" />
    </el-steps>

    <!-- 步骤1: 上传文件 -->
    <div v-show="currentStep === 1" class="upload-section">
      <el-upload
        ref="uploadRef"
        class="upload-area"
        drag
        :auto-upload="false"
        :show-file-list="false"
        :on-change="handleFileChange"
        :limit="1"
        accept=".xlsx,.xls,.csv"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          <em>点击上传</em> 或拖拽文件到此处
        </div>
        <template #tip>
          <div class="el-upload__tip">仅支持 Excel (.xlsx, .xls) 和 CSV 文件</div>
        </template>
      </el-upload>

      <!-- 导入选项 -->
      <el-form v-if="selectedFile" :model="importOptions" label-width="100px" class="import-options">
        <el-form-item label="文件类型">
          <el-radio-group v-model="importOptions.fileType">
            <el-radio value="excel">Excel</el-radio>
            <el-radio value="csv">CSV</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="匹配字段">
          <el-select v-model="importOptions.matchField" placeholder="选择用于识别重复患者的字段">
            <el-option label="身份证号" value="idCard" />
            <el-option label="手机号" value="phone" />
            <el-option label="患者编号" value="patientNo" />
          </el-select>
        </el-form-item>
        <el-form-item label="跳过错误">
          <el-switch v-model="importOptions.skipErrors" />
          <span class="option-hint">跳过验证失败的行继续导入</span>
        </el-form-item>
        <el-form-item label="更新已存在">
          <el-switch v-model="importOptions.updateExisting" />
          <span class="option-hint">如果患者已存在则更新信息</span>
        </el-form-item>
      </el-form>

      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" :disabled="!selectedFile" @click="handleValidate">
          验证数据
        </el-button>
        <el-button type="primary" :disabled="!selectedFile" @click="handleImport">
          直接导入
        </el-button>
      </div>
    </div>

    <!-- 步骤2: 数据预览 -->
    <div v-show="currentStep === 2" class="preview-section">
      <div v-if="validating" class="validating-container">
        <el-icon class="is-loading"><loading /></el-icon>
        <span>正在验证数据...</span>
      </div>
      <div v-else>
        <!-- 验证结果统计 -->
        <el-descriptions :column="3" border class="validation-summary">
          <el-descriptions-item label="总记录数">{{ progress?.total || 0 }}</el-descriptions-item>
          <el-descriptions-item label="验证通过">
            <el-tag type="success">{{ progress?.success || 0 }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="验证失败">
            <el-tag type="danger">{{ progress?.failed || 0 }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 错误列表 -->
        <div v-if="progress?.errors?.length" class="error-list">
          <el-collapse>
            <el-collapse-item title="错误详情">
              <el-table :data="progress.errors" max-height="200">
                <el-table-column prop="rowNum" label="行号" width="80" />
                <el-table-column prop="fieldName" label="字段" width="100" />
                <el-table-column prop="errorMessage" label="错误信息" />
              </el-table>
            </el-collapse-item>
          </el-collapse>
        </div>

        <div class="dialog-footer">
          <el-button @click="currentStep = 1">返回</el-button>
          <el-button type="primary" :disabled="!progress?.success" @click="handleConfirmImport">
            确认导入
          </el-button>
        </div>
      </div>
    </div>

    <!-- 步骤3: 导入进度 -->
    <div v-show="currentStep === 3" class="progress-section">
      <div v-if="importing" class="importing-container">
        <el-progress :percentage="progress?.percentage || 0" :status="progress?.status === 'failed' ? 'exception' : undefined" />
        <p class="progress-text">
          正在导入... {{ progress?.processed || 0 }} / {{ progress?.total || 0 }}
        </p>
      </div>
      <div v-else class="result-container">
        <el-result
          :icon="progress?.status === 'completed' ? 'success' : 'error'"
          :title="progress?.status === 'completed' ? '导入成功' : '导入失败'"
          :sub-title="`成功: ${progress?.success} 条, 失败: ${progress?.failed} 条`"
        />
        <div class="dialog-footer">
          <el-button type="primary" @click="handleClose">完成</el-button>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled, Loading } from '@element-plus/icons-vue'
import patientApi, { type ImportProgress, type ImportOptions } from '@/api/patient'

const props = defineProps<{
  modelValue: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

})

const currentStep = ref(1)
const selectedFile = ref<File | null>()
const validating = ref(false)
const importing = ref(false)
const progress = ref<ImportProgress | null>(null)

const importOptions = ref<ImportOptions>({
  fileType: 'excel',
  skipErrors: true,
  updateExisting: false,
  matchField: 'idCard'
 as const)

const handleClose = () => {
  visible.value = false
  currentStep.value = 1
  selectedFile.value = null
  progress.value = null
  }

}

const handleFileChange = (file: File) => {
  selectedFile.value = file
  if (file) {
    const ext = file.name.split('.').pop()?.toLowerCase()
    importOptions.value.fileType = ext === 'csv' ? 'csv' : 'excel'
  }
  }
}

const handleValidate = async () => {
  if (!selectedFile.value) return

  validating.value = true
  currentStep.value = 2
    try {
      const result = await patientApi.validateOnly(selectedFile.value, importOptions.value)
      progress.value = result.data
 currentStep.value = 2
    } catch (error: any) {
      ElMessage.error('验证失败: ' + (error as Error). message)
 || '未知错误'))
      currentStep.value = 1
    } finally {
      validating.value = false
    }
  }
}

const handleImport = async () => {
  if (!selectedFile.value) return
  importing.value = true
  currentStep.value = 3
    try {
      const result = await patientApi.import(selectedFile.value)
      progress.value = result.data
 currentStep.value = 3
      // 轮询导入进度
      pollProgress(progress.value.taskId)
    } catch (error: any) {
      ElMessage.error('导入失败: ' + (error as Error). message || '未知错误'))
      currentStep.value = 1
    } finally {
      importing.value = false
    }
  }
}

const handleConfirmImport = async () => {
  if (!selectedFile.value || !progress.value?.success) return
  importing.value = true
  currentStep.value = 3
    try {
      const formData = new FormData()
      formData.append('file', selectedFile.value)
      if (importOptions.value.fileType) formData.append('fileType', importOptions.value.fileType)
      }
      importOptions.value.skipErrors !== undefined) formData.append('skipErrors', 'true')
        }

        if (importOptions.value.updateExisting !== undefined) formData.append('updateExisting', 'true')
        }

        formData.append('matchField', importOptions.value.matchField || 'idCard')
        }

        const result = await patientApi.import(selectedFile.value, importOptions.value)
      progress.value = result.data
      // 轮询导入进度
      pollProgress(progress.value.taskId)
    } catch (error: any) {
      ElMessage.error('导入失败')
 + (error as Error). message))
        currentStep.value = 1
      } finally {
        importing.value = false
      }
    }
  }
}

const pollProgress = async (taskId: string) => {
  const interval = setInterval(async () => {
    try {
      const result = await patientApi.getImportProgress(taskId)
      progress.value = result.data
      if (progress.value?.status === 'completed' || progress.value?.status === 'failed') {
        clearInterval(interval)
        if (progress.value?.status === 'completed') {
          ElMessage.success(`导入完成！成功 ${progress.value.success} 条`)
          emit('success')
          visible.value = false
        }
 else if (progress.value?.status === 'failed') {
          ElMessage.error(`导入失败！请查看错误详情`)
        }
      }
    }, 2000)
    }
 catch (error) {
      console.error('轮询进度失败:', error)
    }
  }, 5000)
    }
 catch (error) {
      console.error('获取进度失败:', error)
    }
  }, 5000)
}

 pollProgress = async (taskId: string) => {
  const interval = setInterval(async () => {
    try {
      const result = await patientApi.getImportProgress(taskId)
      progress.value = result.data
      if (progress.value?.status === 'completed' || progress.value?.status === 'failed') {
        clearInterval(interval)
        if (progress.value?.status === 'completed') {
          ElMessage.success(`导入完成！成功 ${progress.value.success} 条`)
          emit('success')          visible.value = false
        } else if (progress.value?.status === 'failed') {
          ElMessage.error(`导入失败！请查看错误详情`)
        }
      }
    }, 2000)
    } catch (error) {
      console.error('轮询进度失败:', error)
    }
  }, 5000)
    }
 catch (error) {
      console.error('获取进度失败:', error)
    }
  }, 5000)
}

 downloadTemplate = async () => {
  try {
    const result = await patientApi.getImportTemplate()
    window.open(result.data, '_blank')
    ElMessage.success('模板下载成功')
  } catch (error) {
    ElMessage.error('下载模板失败')
  }
  }
}
</script>

<style scoped>
.upload-section {
  padding: 20px;
}

 }

.upload-area {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  text-align: center;
    }

}

, upload-list {
 line-height: 150px;
  }
 .el-icon--upload {
 font-size: 67px;
    color: var(--el-color-primary);
    margin-bottom: 8px;
  }
 .el-upload__text {
 color: var(--el-text-color-regular);
  }
 .el-upload__tip {
 color: var(--el-text-color-secondary);
    font-size: 13px;
  }
 }

.import-options {  margin-top: 20px;
    padding: 0 20px;
    background: #f5f7fa9;
    border-radius: 4px;
    }

.option-hint {
 margin-left: 10px;
    color: var(--el-text-color-secondary);
    font-size: 12px;
  }
 }

.preview-section {
  padding: 20px;
    }
 .validating-container {
  display: flex;
  align-items: center;
    justify-content: center;
    padding: 40px;
  }
 .validation-summary {
  margin-bottom: 20px;
  }
 .error-list {  margin-top: 20px;
  }
 .progress-section {
  padding: 20px;
    }
 .importing-container {
  text-align: center;
    padding: 40px;
  }
 .progress-text { margin-top: 10px;    color: var(--el-text-color-secondary);
  }
 .result-container {  padding: 20px;
    }
 .dialog-footer {  display: flex;  justify-content: flex-end;
  gap: 10px;
    margin-top: 20px;
  padding-top: 20px;
    border-top: 1px solid var(--el-border-color);
  }
</style>
