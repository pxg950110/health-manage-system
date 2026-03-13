<template>
  <div class="ai-model-config">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="120px"
      v-loading="loading"
    >
      <el-tabs v-model="activeTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="模型名称" prop="modelName">
                <el-input v-model="formData.modelName" placeholder="请输入模型名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="模型标识" prop="modelCode">
                <el-input
                  v-model="formData.modelCode"
                  placeholder="请输入模型标识"
                  :disabled="isEdit"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="模型类型" prop="modelType">
                <el-select v-model="formData.modelType" placeholder="请选择" style="width: 100%">
                  <el-option label="风险评估" value="risk_assessment" />
                  <el-option label="智能问答" value="consultation" />
                  <el-option label="文本分析" value="analysis" />
                  <el-option label="辅助诊断" value="diagnosis" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="提供商" prop="provider">
                <el-select v-model="formData.provider" placeholder="请选择" style="width: 100%">
                  <el-option label="Anthropic" value="anthropic" />
                  <el-option label="OpenAI" value="openai" />
                  <el-option label="Azure OpenAI" value="azure" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="模型版本" prop="modelVersion">
            <el-input v-model="formData.modelVersion" placeholder="例如: claude-3-opus-20240229" />
          </el-form-item>

          <el-form-item label="模型描述" prop="description">
            <el-input
              v-model="formData.description"
              type="textarea"
              :rows="3"
              placeholder="请输入模型描述"
            />
          </el-form-item>
        </el-tab-pane>

        <!-- 参数配置 -->
        <el-tab-pane label="参数配置" name="params">
          <el-form-item label="API端点">
            <el-input v-model="formData.params.apiEndpoint" placeholder="API端点URL" />
          </el-form-item>

          <el-form-item label="API Key">
            <el-input
              v-model="formData.params.apiKey"
              type="password"
              placeholder="请输入API Key"
              show-password
            />
          </el-form-item>

          <el-divider>模型参数</el-divider>

          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="Temperature">
                <el-slider v-model="formData.params.temperature" :min="0" :max="2" :step="0.1" />
                <span>{{ formData.params.temperature }}</span>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="Max Tokens">
                <el-input-number v-model="formData.params.maxTokens" :min="100" :max="100000" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="Top P">
                <el-slider v-model="formData.params.topP" :min="0" :max="1" :step="0.1" />
                <span>{{ formData.params.topP }}</span>
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider>调用配置</el-divider>

          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="超时时间">
                <el-input-number
                  v-model="formData.params.timeout"
                  :min="1000"
                  :max="120000"
                  :step="1000"
                />
                <span style="margin-left: 8px">ms</span>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="重试次数">
                <el-input-number v-model="formData.params.retryCount" :min="0" :max="10" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="限流">
                <el-input-number v-model="formData.params.rateLimit" :min="1" :max="1000" />
                <span style="margin-left: 8px">次/分钟</span>
              </el-form-item>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- Prompt管理 -->
        <el-tab-pane label="Prompt管理" name="prompt">
          <el-form-item label="System Prompt">
            <el-input
              v-model="formData.systemPrompt"
              type="textarea"
              :rows="10"
              placeholder="请输入System Prompt"
            />
          </el-form-item>

          <el-form-item label="User Prompt模板">
            <el-input
              v-model="formData.userPromptTemplate"
              type="textarea"
              :rows="6"
              placeholder="请输入User Prompt模板，支持变量如: {patientName}, {age}"
            />
          </el-form-item>

          <el-form-item label="变量说明">
            <el-alert
              title="支持的变量"
              type="info"
              :closable="false"
            >
              <div>
                <p><strong>患者信息:</strong> {patientName}, {age}, {gender}, {diseases}</p>
                <p><strong>健康数据:</strong> {healthData}, {recentRecords}</p>
                <p><strong>时间:</strong> {currentTime}, {currentDate}</p>
              </div>
            </el-alert>
          </el-form-item>
        </el-tab-pane>
      </el-tabs>

      <!-- 操作按钮 -->
      <div class="form-actions">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          保存
        </el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

interface Props {
  modelId?: number | null
}

interface Emits {
  (e: 'success'): void
  (e: 'cancel'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const activeTab = ref('basic')

const isEdit = computed(() => !!props.modelId)

const formData = reactive({
  modelName: '',
  modelCode: '',
  modelType: '',
  provider: '',
  modelVersion: '',
  description: '',
  params: {
    apiEndpoint: '',
    apiKey: '',
    temperature: 0.7,
    maxTokens: 2000,
    topP: 0.9,
    timeout: 30000,
    retryCount: 3,
    rateLimit: 60
  },
  systemPrompt: '',
  userPromptTemplate: ''
})

const rules = {
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  modelCode: [
    { required: true, message: '请输入模型标识', trigger: 'blur' },
    { pattern: /^[a-z_]+$/, message: '只能包含小写字母和下划线', trigger: 'blur' }
  ],
  modelType: [{ required: true, message: '请选择模型类型', trigger: 'change' }],
  provider: [{ required: true, message: '请选择提供商', trigger: 'change' }],
  modelVersion: [{ required: true, message: '请输入模型版本', trigger: 'blur' }]
}

const loadData = async () => {
  if (!props.modelId) return

  loading.value = true
  try {
    // TODO: 调用API
    const mockData = {
      modelName: '健康风险评估模型',
      modelCode: 'health_risk_assessment',
      modelType: 'risk_assessment',
      provider: 'anthropic',
      modelVersion: 'claude-3-opus-20240229',
      description: '根据患者的健康数据评估健康风险等级',
      params: {
        apiEndpoint: 'https://api.anthropic.com/v1/messages',
        apiKey: 'sk-ant-xxx',
        temperature: 0.7,
        maxTokens: 2000,
        topP: 0.9,
        timeout: 30000,
        retryCount: 3,
        rateLimit: 60
      },
      systemPrompt: `你是一位专业的健康管理师，具有丰富的慢性病管理经验。你的职责是根据患者的健康数据，提供专业的健康风险评估和建议。

## 专业要求
1. 基于循证医学原则
2. 使用专业医学术语
3. 给出具体可执行的建议
4. 必要时建议就医

## 限制条件
- 不做确诊诊断
- 不推荐具体药物
- 不替代医生建议`,
      userPromptTemplate: `患者信息：
- 姓名：{patientName}
- 年龄：{age}
- 性别：{gender}
- 慢病类型：{diseases}

最近健康数据：
{healthData}

请根据以上信息，评估患者的健康风险，并给出建议。`
    }
    Object.assign(formData, mockData)
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    submitting.value = true
    try {
      // TODO: 调用API
      await new Promise(resolve => setTimeout(resolve, 1000))
      ElMessage.success('保存成功')
      emit('success')
    } catch (error) {
      ElMessage.error('保存失败')
    } finally {
      submitting.value = false
    }
  })
}

const handleCancel = () => {
  emit('cancel')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.ai-model-config {
  .form-actions {
    margin-top: 24px;
    padding-top: 24px;
    border-top: 1px solid var(--color-border-light);
    text-align: right;
  }
}
</style>
