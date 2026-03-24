<template>
  <div class="allergy-tab">
    <div class="tab-header">
      <el-radio-group v-model="activeType" @change="loadData">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="drug">药物过敏</el-radio-button>
        <el-radio-button label="food">食物过敏</el-radio-button>
        <el-radio-button label="environmental">环境过敏</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加记录
      </el-button>
    </div>

    <!-- 严重过敏提示 -->
    <el-alert v-if="severeAllergies.length > 0" type="warning" :closable="false" class="severe-alert">
      <template #title>
        <span>严重过敏警告：{{ severeAllergies.map(a => a.allergenName).join('、') }}</span>
      </template>
    </el-alert>

    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="allergenName" label="过敏原" min-width="150">
        <template #default="{ row }">
          <div class="allergen-cell">
            <el-tag v-if="row.severity === 'severe'" type="danger" effect="dark" size="small">严重</el-tag>
            <span>{{ row.allergenName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="allergenType" label="类型" width="100">
        <template #default="{ row }">
          {{ getAllergenTypeLabel(row.allergenType) }}
        </template>
      </el-table-column>
      <el-table-column prop="severity" label="严重程度" width="100">
        <template #default="{ row }">
          <el-tag :type="getSeverityType(row.severity)" size="small">
            {{ getSeverityLabel(row.severity) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reactionSymptoms" label="过敏症状" min-width="200" show-overflow-tooltip />
      <el-table-column prop="confirmedMethod" label="确认方式" width="100" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <FormDialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑过敏史' : '添加过敏史'"
      width="600px"
      :confirm-loading="submitting"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="过敏原类型" prop="allergenType">
          <el-select v-model="formData.allergenType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in allergenTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="过敏原名称" prop="allergenName">
          <el-input v-model="formData.allergenName" placeholder="请输入过敏原名称" />
        </el-form-item>
        <el-form-item label="严重程度" prop="severity">
          <el-select v-model="formData.severity" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in severityOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="过敏症状">
          <el-input v-model="formData.reactionSymptoms" type="textarea" :rows="3" placeholder="请输入过敏反应症状" />
        </el-form-item>
        <el-form-item label="确认方式">
          <el-select v-model="formData.confirmedMethod" placeholder="请选择" style="width: 100%">
            <el-option label="皮试" value="skin_test" />
            <el-option label="血检" value="blood_test" />
            <el-option label="临床" value="clinical" />
          </el-select>
        </el-form-item>
        <el-form-item label="首次发生">
          <el-date-picker v-model="formData.firstOccurrenceDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.notes" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import FormDialog from '@/components/common/FormDialog.vue'
import {
  allergyApi,
  allergenTypeOptions,
  severityOptions,
  getAllergenTypeLabel,
  getSeverityLabel,
  getSeverityType,
  type Allergy,
  type AllergyFormData
} from '@/api/patientAllergy'

const props = defineProps<{ patientId: number }>()

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<Allergy[]>([])
const activeType = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | null>(null)

// 计算严重过敏列表
const severeAllergies = computed(() =>
  tableData.value.filter(a => a.severity === 'severe')
)

const formRef = ref()
const formData = ref<AllergyFormData>({
  allergenType: 'drug',
  allergenName: '',
  severity: 'mild'
})

const formRules = {
  allergenType: [{ required: true, message: '请选择过敏原类型', trigger: 'change' }],
  allergenName: [{ required: true, message: '请输入过敏原名称', trigger: 'blur' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const response = await allergyApi.getByPatientId(props.patientId)
    let data = response.data || []
    if (activeType.value) {
      data = data.filter((item: Allergy) => item.allergenType === activeType.value)
    }
    tableData.value = data
  } catch (error) {
    console.error('Failed to load allergies:', error)
    ElMessage.error('加载过敏史数据失败')
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  currentId.value = null
  formData.value = {
    allergenType: 'drug',
    allergenName: '',
    severity: 'mild'
  }
  dialogVisible.value = true
}

function handleEdit(row: Allergy) {
  isEdit.value = true
  currentId.value = row.id
  formData.value = {
    allergenType: row.allergenType,
    allergenName: row.allergenName,
    severity: row.severity,
    reactionSymptoms: row.reactionSymptoms,
    confirmedMethod: row.confirmedMethod,
    firstOccurrenceDate: row.firstOccurrenceDate,
    notes: row.notes
  }
  dialogVisible.value = true
}

async function handleDelete(row: Allergy) {
  try {
    await ElMessageBox.confirm('确定要删除该过敏史记录吗？', '提示', { type: 'warning' })
    await allergyApi.delete(props.patientId, row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true

    if (isEdit.value && currentId.value) {
      await allergyApi.update(props.patientId, currentId.value, formData.value)
      ElMessage.success('更新成功')
    } else {
      await allergyApi.create(props.patientId, formData.value)
      ElMessage.success('添加成功')
    }

    dialogVisible.value = false
    loadData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.allergy-tab {
  .tab-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }

  .severe-alert {
    margin-bottom: 16px;
  }

  .allergen-cell {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}
</style>
