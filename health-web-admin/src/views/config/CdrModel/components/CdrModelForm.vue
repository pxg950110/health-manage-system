<template>
  <div class="cdr-model-form">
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
              <el-form-item label="CDR类型" prop="cdrType">
                <el-select v-model="formData.cdrType" placeholder="请选择" style="width: 100%">
                  <el-option label="患者基本信息" value="PATIENT" />
                  <el-option label="检验结果" value="LAB_RESULT" />
                  <el-option label="检查报告" value="EXAM_REPORT" />
                  <el-option label="处方信息" value="PRESCRIPTION" />
                  <el-option label="诊断信息" value="DIAGNOSIS" />
                  <el-option label="手术/操作" value="PROCEDURE" />
                  <el-option label="过敏信息" value="ALLERGY" />
                  <el-option label="免疫接种" value="IMMUNIZATION" />
                  <el-option label="生命体征" value="VITAL_SIGN" />
                  <el-option label="用药记录" value="MEDICATION" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="数据来源" prop="dataSource">
                <el-select v-model="formData.dataSource" placeholder="请选择" style="width: 100%">
                  <el-option label="HIS - 医院信息系统" value="HIS" />
                  <el-option label="LIS - 实验室信息系统" value="LIS" />
                  <el-option label="PACS - 影像系统" value="PACS" />
                  <el-option label="EMR - 电子病历" value="EMR" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="源表名" prop="sourceTable">
                <el-input v-model="formData.sourceTable" placeholder="例如: his_patient_info" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="目标表名" prop="targetTable">
                <el-input v-model="formData.targetTable" placeholder="例如: cdr_patient" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="FHIR资源类型" prop="fhirResourceType">
            <el-select v-model="formData.fhirResourceType" placeholder="请选择" style="width: 100%">
              <el-option label="Patient - 患者" value="Patient" />
              <el-option label="Observation - 观察结果" value="Observation" />
              <el-option label="DiagnosticReport - 诊断报告" value="DiagnosticReport" />
              <el-option label="MedicationRequest - 用药请求" value="MedicationRequest" />
              <el-option label="Condition - 病情/诊断" value="Condition" />
              <el-option label="Procedure - 操作" value="Procedure" />
              <el-option label="AllergyIntolerance - 过敏" value="AllergyIntolerance" />
              <el-option label="Immunization - 免疫接种" value="Immunization" />
            </el-select>
          </el-form-item>

          <el-form-item label="模型描述" prop="description">
            <el-input
              v-model="formData.description"
              type="textarea"
              :rows="3"
              placeholder="请输入模型描述"
            />
          </el-form-item>

          <el-form-item label="同步频率">
            <el-input-number v-model="formData.syncFrequency" :min="1" :max="1440" />
            <span style="margin-left: 8px">分钟</span>
          </el-form-item>
        </el-tab-pane>

        <!-- 字段映射 -->
        <el-tab-pane label="字段映射" name="fields">
          <div class="field-toolbar">
            <el-button type="primary" @click="handleAddField">
              <el-icon><Plus /></el-icon>
              添加字段
            </el-button>
            <el-button @click="handleAutoMapping">
              <el-icon><MagicStick /></el-icon>
              自动映射
            </el-button>
          </div>

          <el-table :data="formData.fields" border stripe>
            <el-table-column prop="sourceField" label="源字段" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.sourceField" placeholder="源字段名" />
              </template>
            </el-table-column>
            <el-table-column prop="sourceType" label="源类型" width="120">
              <template #default="{ row }">
                <el-select v-model="row.sourceType" placeholder="类型">
                  <el-option label="VARCHAR" value="VARCHAR" />
                  <el-option label="INT" value="INT" />
                  <el-option label="BIGINT" value="BIGINT" />
                  <el-option label="DECIMAL" value="DECIMAL" />
                  <el-option label="DATE" value="DATE" />
                  <el-option label="DATETIME" value="DATETIME" />
                  <el-option label="TEXT" value="TEXT" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="targetField" label="目标字段" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.targetField" placeholder="目标字段名" />
              </template>
            </el-table-column>
            <el-table-column prop="targetType" label="目标类型" width="120">
              <template #default="{ row }">
                <el-select v-model="row.targetType" placeholder="类型">
                  <el-option label="VARCHAR" value="VARCHAR" />
                  <el-option label="INT" value="INT" />
                  <el-option label="BIGINT" value="BIGINT" />
                  <el-option label="DECIMAL" value="DECIMAL" />
                  <el-option label="DATE" value="DATE" />
                  <el-option label="DATETIME" value="DATETIME" />
                  <el-option label="TEXT" value="TEXT" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="fhirPath" label="FHIR路径" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.fhirPath" placeholder="FHIR路径" />
              </template>
            </el-table-column>
            <el-table-column prop="isPrimaryKey" label="主键" width="70" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isPrimaryKey" :active-value="1" :inactive-value="0" />
              </template>
            </el-table-column>
            <el-table-column prop="isRequired" label="必填" width="70" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isRequired" :active-value="1" :inactive-value="0" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ $index }">
                <el-button link type="danger" @click="formData.fields.splice($index, 1)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 高级配置 -->
        <el-tab-pane label="高级配置" name="advanced">
          <el-form-item label="转换规则">
            <el-input
              v-model="formData.etlConfig"
              type="textarea"
              :rows="6"
              placeholder="ETL转换配置（JSON格式）"
            />
          </el-form-item>
          <el-form-item label="校验规则">
            <el-input
              v-model="formData.validationRules"
              type="textarea"
              :rows="6"
              placeholder="数据校验规则（JSON格式）"
            />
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
import { Plus, MagicStick } from '@element-plus/icons-vue'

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
  cdrType: '',
  dataSource: '',
  sourceTable: '',
  targetTable: '',
  fhirResourceType: '',
  description: '',
  syncFrequency: 60,
  etlConfig: '',
  validationRules: '',
  fields: [] as any[]
})

const rules = {
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  modelCode: [
    { required: true, message: '请输入模型标识', trigger: 'blur' },
    { pattern: /^[a-z_]+$/, message: '只能包含小写字母和下划线', trigger: 'blur' }
  ],
  cdrType: [{ required: true, message: '请选择CDR类型', trigger: 'change' }],
  dataSource: [{ required: true, message: '请选择数据来源', trigger: 'change' }],
  sourceTable: [{ required: true, message: '请输入源表名', trigger: 'blur' }],
  targetTable: [{ required: true, message: '请输入目标表名', trigger: 'blur' }]
}

const handleAddField = () => {
  formData.fields.push({
    sourceField: '',
    sourceType: 'VARCHAR',
    targetField: '',
    targetType: 'VARCHAR',
    fhirPath: '',
    isPrimaryKey: 0,
    isRequired: 0,
    transformRule: '',
    defaultValue: ''
  })
}

const handleAutoMapping = () => {
  ElMessage.info('自动映射功能开发中')
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    submitting.value = true
    try {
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
  if (props.modelId) {
    // TODO: 加载数据
  }
})
</script>

<style scoped lang="scss">
.cdr-model-form {
  .field-toolbar {
    margin-bottom: 16px;
  }

  .form-actions {
    margin-top: 24px;
    padding-top: 24px;
    border-top: 1px solid #ebeef5;
    text-align: right;
  }
}
</style>
