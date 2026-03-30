<template>
  <div class="follow-up-template-generate">
    <div class="page-header">
      <div class="header-content">
        <div class="title">
          <el-icon :size="24"><MagicStick /></el-icon>
          <span>{{ t('template.aiGenerate') }}</span>
        </div>
        <div class="desc">{{ t('template.generateDesc') }}</div>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="form-card">
          <template #header>
            <span>{{ t('template.fillInfo') }}</span>
          </template>

          <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
            <el-divider content-position="left">{{ t('template.diseaseInfo') }}</el-divider>

            <el-form-item :label="t('template.diseaseName')" prop="diseaseName">
              <el-input v-model="form.diseaseName" :placeholder="t('template.diseaseNamePlaceholder')" />
            </el-form-item>

            <el-form-item :label="t('template.diseaseCategory')" prop="diseaseCategory">
              <el-select v-model="form.diseaseCategory" :placeholder="t('template.selectDiseaseCategory')" style="width: 100%">
                <el-option
                  v-for="item in categories"
                  :key="item.value"
                  :label="item.label"
                  :value="item.label"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="患者群体" prop="patientGroup">
              <el-select v-model="form.patientGroup" placeholder="请选择患者群体" style="width: 100%">
                <el-option label="儿童" value="儿童" />
                <el-option label="青少年" value="青少年" />
                <el-option label="中年" value="中年" />
                <el-option label="中老年" value="中老年" />
                <el-option label="老年" value="老年" />
                <el-option label="全年龄段" value="全年龄段" />
              </el-select>
            </el-form-item>
            
            <el-divider content-position="left">随访设置</el-divider>
            
            <el-form-item label="随访目的" prop="followUpPurpose">
              <el-checkbox-group v-model="form.followUpPurpose">
                <el-checkbox
                  v-for="item in purposes"
                  :key="item.value"
                  :label="item.label"
                />
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item label="随访频率" prop="followUpFrequency">
              <el-select v-model="form.followUpFrequency" placeholder="请选择随访频率" style="width: 100%">
                <el-option
                  v-for="item in frequencies"
                  :key="item.value"
                  :label="item.label"
                  :value="item.label"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="随访方式" prop="followUpMethod">
              <el-select v-model="form.followUpMethod" placeholder="请选择随访方式" style="width: 100%">
                <el-option
                  v-for="item in methods"
                  :key="item.value"
                  :label="item.label"
                  :value="item.label"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="特殊要求">
              <el-input
                v-model="form.specialRequirements"
                type="textarea"
                :rows="3"
                placeholder="请输入特殊要求（可选）"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleGenerate" :loading="generating">
                <el-icon><MagicStick /></el-icon>
                生成模板
              </el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="preview-card" v-loading="generating">
          <template #header>
            <div class="preview-header">
              <span>模板预览</span>
              <div v-if="template">
                <el-button type="primary" size="small" @click="handleSave">
                  保存模板
                </el-button>
                <el-button size="small" @click="handleExport">
                  导出
                </el-button>
              </div>
            </div>
          </template>
          
          <div v-if="template" class="template-preview">
            <div class="template-info">
              <h3>{{ template.templateName }}</h3>
              <p>{{ template.templateDescription }}</p>
              <el-tag>预计时长: {{ template.estimatedDuration }}分钟</el-tag>
              <el-tag type="info">问题数: {{ template.questions?.length || 0 }}</el-tag>
            </div>
            
            <el-divider />
            
            <div class="questions-preview">
              <h4>问题列表</h4>
              <div
                v-for="(question, index) in template.questions"
                :key="question.id"
                class="question-item"
              >
                <div class="question-header">
                  <el-tag size="small" type="primary">{{ question.category }}</el-tag>
                  <span class="question-type">{{ getQuestionTypeText(question.questionType) }}</span>
                  <span class="question-score" v-if="question.score">{{ question.score }}分</span>
                </div>
                <div class="question-text">
                  {{ index + 1 }}. {{ question.questionText }}
                </div>
                <div v-if="question.options" class="question-options">
                  <div
                    v-for="option in question.options"
                    :key="option.value"
                    class="option-item"
                  >
                    <span>{{ option.label }}</span>
                    <span class="option-score" v-if="option.score">({{ option.score }}分)</span>
                  </div>
                </div>
              </div>
            </div>
            
            <el-divider />
            
            <div class="scoring-preview" v-if="template.scoringRule">
              <h4>评分规则</h4>
              <div class="score-levels">
                <div
                  v-for="level in template.scoringRule.levels"
                  :key="level.name"
                  class="level-item"
                >
                  <div class="level-header">
                    <span class="level-name">{{ level.name }}</span>
                    <span class="level-range">{{ level.minScore }}-{{ level.maxScore }}分</span>
                  </div>
                  <div class="level-desc">{{ level.description }}</div>
                  <div class="level-recommendation">{{ level.recommendation }}</div>
                </div>
              </div>
            </div>
          </div>
          
          <el-empty v-else description="请填写信息并点击生成模板" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'
import { generateFollowUpTemplate, getOptions, saveFollowUpTemplate } from '@/api/follow-up'

const { t } = useI18n()
const router = useRouter()

const formRef = ref()
const generating = ref(false)
const template = ref(null)

const categories = ref([])
const purposes = ref([])
const frequencies = ref([])
const methods = ref([])

const form = reactive({
  diseaseName: '',
  diseaseCategory: '',
  patientGroup: '',
  followUpPurpose: [],
  followUpFrequency: '',
  followUpMethod: '',
  specialRequirements: ''
})

const rules = {
  diseaseName: [{ required: true, message: t('template.diseaseNamePlaceholder'), trigger: 'blur' }],
  diseaseCategory: [{ required: true, message: t('template.selectDiseaseCategory'), trigger: 'change' }],
  patientGroup: [{ required: true, message: t('template.selectPatientGroup'), trigger: 'change' }],
  followUpPurpose: [{ required: true, message: t('template.selectDiseaseCategory'), trigger: 'change', type: 'array' }],
  followUpFrequency: [{ required: true, message: t('template.selectFrequency'), trigger: 'change' }],
  followUpMethod: [{ required: true, message: t('template.selectMethod'), trigger: 'change' }]
}

onMounted(() => {
  loadOptions()
})

const loadOptions = async () => {
  try {
    const [catRes, purRes, freqRes, methodRes] = await Promise.all([
      getOptions('categories'),
      getOptions('purposes'),
      getOptions('frequencies'),
      getOptions('methods')
    ])
    categories.value = catRes.data || []
    purposes.value = purRes.data || []
    frequencies.value = freqRes.data || []
    methods.value = methodRes.data || []
  } catch (error) {
    console.error('加载选项失败:', error)
  }
}

const handleGenerate = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      generating.value = true
      try {
        const res = await generateFollowUpTemplate({
          disease_name: form.diseaseName,
          disease_category: form.diseaseCategory,
          patient_group: form.patientGroup,
          follow_up_purpose: form.followUpPurpose,
          follow_up_frequency: form.followUpFrequency,
          follow_up_method: form.followUpMethod,
          special_requirements: form.specialRequirements || undefined
        })
        template.value = res
        ElMessage.success(t('template.generateSuccess'))
      } catch (error: any) {
        ElMessage.error(error.message || t('template.generateFailed'))
      } finally {
        generating.value = false
      }
    }
  })
}

const handleReset = () => {
  formRef.value?.resetFields()
  template.value = null
}

const handleSave = async () => {
  try {
    await saveFollowUpTemplate(template.value)
    ElMessage.success(t('template.saveSuccess'))
  } catch (error: any) {
    ElMessage.error(error.message || t('common.operationFailed'))
  }
}

const handleExport = () => {
  if (!template.value) return

  const data = JSON.stringify(template.value, null, 2)
  const blob = new Blob([data], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${template.value.template_name || '随访模板'}.json`
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success(t('template.exportSuccess'))
}

const getQuestionTypeText = (type: string) => {
  const map: Record<string, string> = {
    single: t('template.typeSingle'),
    multiple: t('template.typeMultiple'),
    text: t('template.typeText'),
    scale: t('template.typeScale'),
    number: t('template.typeNumber')
  }
  return map[type] || type
}
</script>

<style scoped lang="scss">
.follow-up-template-generate {
  padding: 0;

  .page-header {
    margin-bottom: 20px;
    background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
    border-radius: 12px;
    padding: 24px;
    color: #fff;

    .header-content {
      .title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 20px;
        font-weight: 600;
        margin-bottom: 8px;
        font-family: 'Space Grotesk', 'Inter', sans-serif;
      }

      .desc {
        font-size: 14px;
        opacity: 0.9;
      }
    }
  }

  .form-card, .preview-card {
    height: calc(100vh - 250px);
    overflow-y: auto;
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  }

  .preview-card {
    .preview-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .template-preview {
    .template-info {
      h3 {
        margin: 0 0 10px 0;
        color: var(--color-text-primary);
        font-family: 'Space Grotesk', 'Inter', sans-serif;
      }

      p {
        color: var(--color-text-secondary);
        margin-bottom: 15px;
      }

      .el-tag {
        margin-right: 10px;
      }
    }

    .questions-preview {
      h4 {
        margin: 0 0 15px 0;
        color: var(--color-text-primary);
        font-family: 'Space Grotesk', 'Inter', sans-serif;
      }

      .question-item {
        padding: 15px;
        margin-bottom: 15px;
        background: var(--color-bg-page);
        border-radius: 8px;
        border: none;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
        transition: all 0.2s ease;

        &:hover {
          box-shadow: 0 4px 12px rgba(59, 130, 246, 0.12);
        }

        .question-header {
          display: flex;
          align-items: center;
          gap: 10px;
          margin-bottom: 10px;

          .question-type {
            font-size: 12px;
            color: var(--color-text-tertiary);
          }

          .question-score {
            font-size: 12px;
            color: #F59E0B;
            font-weight: 500;
          }
        }

        .question-text {
          font-size: 15px;
          color: var(--color-text-primary);
          margin-bottom: 10px;
        }

        .question-options {
          .option-item {
            padding: 5px 0;
            font-size: 14px;
            color: var(--color-text-secondary);

            .option-score {
              color: var(--color-text-tertiary);
              font-size: 12px;
              margin-left: 5px;
            }
          }
        }
      }
    }

    .scoring-preview {
      h4 {
        margin: 0 0 15px 0;
        color: var(--color-text-primary);
        font-family: 'Space Grotesk', 'Inter', sans-serif;
      }

      .score-levels {
        .level-item {
          padding: 15px;
          margin-bottom: 10px;
          background: var(--color-bg-page);
          border-radius: 8px;
          border: none;
          border-left: 4px solid #3B82F6;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

          .level-header {
            display: flex;
            justify-content: space-between;
            margin-bottom: 8px;

            .level-name {
              font-weight: 600;
              color: var(--color-text-primary);
            }

            .level-range {
              color: #3B82F6;
              font-weight: 500;
            }
          }

          .level-desc {
            font-size: 13px;
            color: var(--color-text-secondary);
            margin-bottom: 5px;
          }

          .level-recommendation {
            font-size: 13px;
            color: var(--color-text-tertiary);
          }
        }
      }
    }
  }
}
</style>
