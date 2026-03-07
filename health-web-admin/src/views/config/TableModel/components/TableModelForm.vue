<template>
  <div class="table-model-form">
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
              <el-form-item label="所属模块" prop="moduleCode">
                <el-select v-model="formData.moduleCode" placeholder="请选择" style="width: 100%">
                  <el-option label="患者管理" value="patient" />
                  <el-option label="健康档案" value="health" />
                  <el-option label="随访管理" value="followup" />
                  <el-option label="问卷管理" value="questionnaire" />
                  <el-option label="系统管理" value="system" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="数据库表名" prop="tableName">
                <el-input v-model="formData.tableName" placeholder="请输入数据库表名" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="模型描述" prop="description">
            <el-input
              v-model="formData.description"
              type="textarea"
              :rows="3"
              placeholder="请输入模型描述"
            />
          </el-form-item>
        </el-tab-pane>

        <!-- 字段配置 -->
        <el-tab-pane label="字段配置" name="fields">
          <div class="field-toolbar">
            <el-button type="primary" @click="handleAddField">
              <el-icon><Plus /></el-icon>
              添加字段
            </el-button>
            <el-button @click="handleSortFields">
              <el-icon><Sort /></el-icon>
              排序字段
            </el-button>
          </div>

          <el-table :data="formData.fields" border stripe style="width: 100%">
            <el-table-column prop="fieldName" label="字段名称" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.fieldName" placeholder="字段名称" />
              </template>
            </el-table-column>

            <el-table-column prop="fieldCode" label="字段标识" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.fieldCode" placeholder="字段标识" />
              </template>
            </el-table-column>

            <el-table-column prop="fieldType" label="字段类型" width="140">
              <template #default="{ row }">
                <el-select v-model="row.fieldType" placeholder="类型">
                  <el-option label="String" value="String" />
                  <el-option label="Integer" value="Integer" />
                  <el-option label="Decimal" value="Decimal" />
                  <el-option label="DateTime" value="DateTime" />
                  <el-option label="Boolean" value="Boolean" />
                  <el-option label="Text" value="Text" />
                  <el-option label="JSON" value="JSON" />
                </el-select>
              </template>
            </el-table-column>

            <el-table-column prop="fieldLength" label="长度" width="100">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.fieldLength"
                  :min="1"
                  :max="65535"
                  controls-position="right"
                />
              </template>
            </el-table-column>

            <el-table-column prop="isRequired" label="必填" width="80" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isRequired" :active-value="1" :inactive-value="0" />
              </template>
            </el-table-column>

            <el-table-column prop="defaultValue" label="默认值" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.defaultValue" placeholder="默认值" />
              </template>
            </el-table-column>

            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row, $index }">
                <el-button link type="primary" @click="handleEditField(row, $index)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button link type="danger" @click="handleDeleteField($index)">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 索引配置 -->
        <el-tab-pane label="索引配置" name="indexes">
          <div class="field-toolbar">
            <el-button type="primary" @click="handleAddIndex">
              <el-icon><Plus /></el-icon>
              添加索引
            </el-button>
          </div>

          <el-table :data="formData.indexes" border stripe>
            <el-table-column prop="indexName" label="索引名称" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.indexName" placeholder="索引名称" />
              </template>
            </el-table-column>

            <el-table-column prop="indexType" label="索引类型" width="140">
              <template #default="{ row }">
                <el-select v-model="row.indexType" placeholder="类型">
                  <el-option label="普通索引" value="normal" />
                  <el-option label="唯一索引" value="unique" />
                  <el-option label="全文索引" value="fulltext" />
                </el-select>
              </template>
            </el-table-column>

            <el-table-column prop="fields" label="索引字段" min-width="200">
              <template #default="{ row }">
                <el-select
                  v-model="row.fields"
                  multiple
                  placeholder="选择字段"
                  style="width: 100%"
                >
                  <el-option
                    v-for="field in formData.fields"
                    :key="field.fieldCode"
                    :label="field.fieldName"
                    :value="field.fieldCode"
                  />
                </el-select>
              </template>
            </el-table-column>

            <el-table-column label="操作" width="100">
              <template #default="{ $index }">
                <el-button link type="danger" @click="formData.indexes.splice($index, 1)">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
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

    <!-- 字段编辑对话框 -->
    <el-dialog
      v-model="fieldDialogVisible"
      title="编辑字段"
      width="600px"
    >
      <el-form :model="currentField" label-width="100px">
        <el-form-item label="校验规则">
          <el-input
            v-model="currentField.validationRule"
            type="textarea"
            :rows="3"
            placeholder="JSON格式的校验规则"
          />
        </el-form-item>
        <el-form-item label="显示配置">
          <el-checkbox v-model="currentField.showInForm">表单显示</el-checkbox>
          <el-checkbox v-model="currentField.showInList">列表显示</el-checkbox>
          <el-checkbox v-model="currentField.showInDetail">详情显示</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="fieldDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="fieldDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Edit, Delete, Sort } from '@element-plus/icons-vue'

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
const fieldDialogVisible = ref(false)
const currentFieldIndex = ref(-1)

const isEdit = computed(() => !!props.modelId)

const formData = reactive({
  modelName: '',
  modelCode: '',
  moduleCode: '',
  tableName: '',
  description: '',
  fields: [] as any[],
  indexes: [] as any[]
})

const currentField = reactive({
  validationRule: '',
  showInForm: true,
  showInList: false,
  showInDetail: true
})

const rules = {
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  modelCode: [
    { required: true, message: '请输入模型标识', trigger: 'blur' },
    { pattern: /^[a-z_]+$/, message: '只能包含小写字母和下划线', trigger: 'blur' }
  ],
  moduleCode: [{ required: true, message: '请选择所属模块', trigger: 'change' }],
  tableName: [{ required: true, message: '请输入数据库表名', trigger: 'blur' }]
}

// 加载数据
const loadData = async () => {
  if (!props.modelId) return

  loading.value = true
  try {
    // TODO: 调用API
    const mockData = {
      modelName: '健康记录表',
      modelCode: 'health_record',
      moduleCode: 'health',
      tableName: 't_health_record',
      description: '用于记录患者的健康数据',
      fields: [
        { fieldName: '血压值', fieldCode: 'blood_pressure', fieldType: 'Decimal', fieldLength: 5, isRequired: 1 },
        { fieldName: '血糖值', fieldCode: 'blood_sugar', fieldType: 'Decimal', fieldLength: 5, isRequired: 1 },
        { fieldName: '测量时间', fieldCode: 'measure_time', fieldType: 'DateTime', isRequired: 1 }
      ],
      indexes: []
    }
    Object.assign(formData, mockData)
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 添加字段
const handleAddField = () => {
  formData.fields.push({
    fieldName: '',
    fieldCode: '',
    fieldType: 'String',
    fieldLength: 255,
    isRequired: 0,
    defaultValue: '',
    validationRule: '',
    displayConfig: ''
  })
}

// 编辑字段
const handleEditField = (row: any, index: number) => {
  currentFieldIndex.value = index
  Object.assign(currentField, row)
  fieldDialogVisible.value = true
}

// 删除字段
const handleDeleteField = (index: number) => {
  formData.fields.splice(index, 1)
}

// 排序字段
const handleSortFields = () => {
  ElMessage.info('字段排序功能开发中')
}

// 添加索引
const handleAddIndex = () => {
  formData.indexes.push({
    indexName: '',
    indexType: 'normal',
    fields: []
  })
}

// 提交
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

// 取消
const handleCancel = () => {
  emit('cancel')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.table-model-form {
  .field-toolbar {
    margin-bottom: 16px;
  }

  .form-actions {
    margin-top: 24px;
    padding-top: 24px;
    border-top: 1px solid var(--color-border-light);
    text-align: right;
  }
}
</style>
