<template>
  <div class="medical-history-tab">
    <div class="tab-header">
      <el-radio-group v-model="activeType" @change="loadData">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="past_disease">既往病史</el-radio-button>
        <el-radio-button label="surgery">手术史</el-radio-button>
        <el-radio-button label="hospitalization">住院史</el-radio-button>
        <el-radio-button label="trauma">外伤史</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加记录
      </el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="diseaseName" label="疾病名称" min-width="150" />
      <el-table-column prop="icdCode" label="ICD编码" width="120" />
      <el-table-column prop="diagnosisDate" label="诊断日期" width="120" />
      <el-table-column prop="treatmentHospital" label="治疗医院" min-width="150" />
      <el-table-column prop="recoveryStatus" label="康复状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getRecoveryStatusType(row.recoveryStatus)" size="small">
            {{ getRecoveryStatusLabel(row.recoveryStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <FormDialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑病史' : '添加病史'"
      width="600px"
      :confirm-loading="submitting"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="病史类型" prop="historyType">
          <el-select v-model="formData.historyType" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in historyTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="疾病名称" prop="diseaseName">
          <el-input v-model="formData.diseaseName" placeholder="请输入疾病名称" />
        </el-form-item>
        <el-form-item label="ICD编码">
          <el-input v-model="formData.icdCode" placeholder="请输入ICD编码" />
        </el-form-item>
        <el-form-item label="诊断日期">
          <el-date-picker v-model="formData.diagnosisDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="治疗医院">
          <el-input v-model="formData.treatmentHospital" placeholder="请输入治疗医院" />
        </el-form-item>
        <el-form-item label="康复状态">
          <el-select v-model="formData.recoveryStatus" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in recoveryStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="治疗摘要">
          <el-input v-model="formData.treatmentSummary" type="textarea" :rows="3" placeholder="请输入治疗摘要" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.notes" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import FormDialog from '@/components/common/FormDialog.vue'
import {
  medicalHistoryApi,
  historyTypeOptions,
  recoveryStatusOptions,
  getRecoveryStatusLabel,
  getRecoveryStatusType,
  type MedicalHistory,
  type MedicalHistoryFormData
} from '@/api/patientMedicalHistory'

const props = defineProps<{ patientId: number }>()

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<MedicalHistory[]>([])
const activeType = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | null>(null)

const formRef = ref()
const formData = ref<MedicalHistoryFormData>({
  historyType: 'past_disease',
  diseaseName: '',
  recoveryStatus: 'stable'
})

const formRules = {
  historyType: [{ required: true, message: '请选择病史类型', trigger: 'change' }],
  diseaseName: [{ required: true, message: '请输入疾病名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const response = await medicalHistoryApi.getByPatientId(props.patientId)
    let data = response.data || []
    if (activeType.value) {
      data = data.filter((item: MedicalHistory) => item.historyType === activeType.value)
    }
    tableData.value = data
  } catch (error) {
    console.error('Failed to load medical history:', error)
    ElMessage.error('加载病史数据失败')
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  currentId.value = null
  formData.value = {
    historyType: 'past_disease',
    diseaseName: '',
    recoveryStatus: 'stable'
  }
  dialogVisible.value = true
}

function handleEdit(row: MedicalHistory) {
  isEdit.value = true
  currentId.value = row.id
  formData.value = {
    historyType: row.historyType,
    diseaseName: row.diseaseName,
    icdCode: row.icdCode,
    diagnosisDate: row.diagnosisDate,
    treatmentHospital: row.treatmentHospital,
    treatmentSummary: row.treatmentSummary,
    recoveryStatus: row.recoveryStatus,
    complications: row.complications,
    notes: row.notes
  }
  dialogVisible.value = true
}

async function handleDelete(row: MedicalHistory) {
  try {
    await ElMessageBox.confirm('确定要删除该病史记录吗？', '提示', { type: 'warning' })
    await medicalHistoryApi.delete(props.patientId, row.id)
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
      await medicalHistoryApi.update(props.patientId, currentId.value, formData.value)
      ElMessage.success('更新成功')
    } else {
      await medicalHistoryApi.create(props.patientId, formData.value)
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
.medical-history-tab {
  .tab-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }
}
</style>
