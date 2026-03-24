<template>
  <div class="family-history-tab">
    <div class="tab-header">
      <el-input v-model="searchKeyword" placeholder="搜索疾病名称" clearable style="width: 200px" @input="handleSearch">
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加记录
      </el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="relationship" label="亲属关系" width="120">
        <template #default="{ row }">
          {{ getRelationshipLabel(row.relationship) }}
        </template>
      </el-table-column>
      <el-table-column prop="relativeName" label="亲属姓名" width="100" />
      <el-table-column prop="diseaseName" label="疾病名称" min-width="150" />
      <el-table-column prop="diagnosisAge" label="诊断年龄" width="100">
        <template #default="{ row }">
          {{ row.diagnosisAge ? `${row.diagnosisAge}岁` : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="isDeceased" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.isDeceased ? 'danger' : 'success'" size="small">
            {{ row.isDeceased ? '已故' : '在世' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="notes" label="备注" min-width="150" show-overflow-tooltip />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <FormDialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑家族史' : '添加家族史'"
      width="600px"
      :confirm-loading="submitting"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="亲属关系" prop="relationship">
          <el-select v-model="formData.relationship" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in relationshipOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="亲属姓名">
          <el-input v-model="formData.relativeName" placeholder="请输入亲属姓名" />
        </el-form-item>
        <el-form-item label="疾病名称" prop="diseaseName">
          <el-input v-model="formData.diseaseName" placeholder="请输入疾病名称" />
        </el-form-item>
        <el-form-item label="ICD编码">
          <el-input v-model="formData.icdCode" placeholder="请输入ICD编码" />
        </el-form-item>
        <el-form-item label="诊断年龄">
          <el-input-number v-model="formData.diagnosisAge" :min="0" :max="120" style="width: 100%" />
        </el-form-item>
        <el-form-item label="是否在世">
          <el-switch v-model="isAlive" active-text="在世" inactive-text="已故" />
        </el-form-item>
        <el-form-item v-if="!isAlive" label="去世年龄">
          <el-input-number v-model="formData.deathAge" :min="0" :max="120" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="!isAlive" label="死因">
          <el-input v-model="formData.deathCause" placeholder="请输入死因" />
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
import { Plus, Search } from '@element-plus/icons-vue'
import FormDialog from '@/components/common/FormDialog.vue'
import {
  familyHistoryApi,
  relationshipOptions,
  getRelationshipLabel,
  type FamilyHistory,
  type FamilyHistoryFormData
} from '@/api/patientFamilyHistory'

const props = defineProps<{ patientId: number }>()

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<FamilyHistory[]>([])
const searchKeyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | null>(null)

const formRef = ref()
const formData = ref<FamilyHistoryFormData>({
  relationship: 'father',
  diseaseName: '',
  isDeceased: false
})

// 计算属性：是否在世（用于 switch 组件）
const isAlive = computed({
  get: () => !formData.value.isDeceased,
  set: (val) => { formData.value.isDeceased = !val }
})

const formRules = {
  relationship: [{ required: true, message: '请选择亲属关系', trigger: 'change' }],
  diseaseName: [{ required: true, message: '请输入疾病名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const response = await familyHistoryApi.getByPatientId(props.patientId)
    tableData.value = response.data || []
  } catch (error) {
    console.error('Failed to load family history:', error)
    ElMessage.error('加载家族史数据失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  // 客户端搜索过滤
}

function handleAdd() {
  isEdit.value = false
  currentId.value = null
  formData.value = {
    relationship: 'father',
    diseaseName: '',
    isDeceased: false
  }
  dialogVisible.value = true
}

function handleEdit(row: FamilyHistory) {
  isEdit.value = true
  currentId.value = row.id
  formData.value = {
    relationship: row.relationship,
    relativeName: row.relativeName,
    diseaseName: row.diseaseName,
    icdCode: row.icdCode,
    diagnosisAge: row.diagnosisAge,
    isDeceased: row.isDeceased,
    deathAge: row.deathAge,
    deathCause: row.deathCause,
    notes: row.notes
  }
  dialogVisible.value = true
}

async function handleDelete(row: FamilyHistory) {
  try {
    await ElMessageBox.confirm('确定要删除该家族史记录吗？', '提示', { type: 'warning' })
    await familyHistoryApi.delete(props.patientId, row.id)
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
      await familyHistoryApi.update(props.patientId, currentId.value, formData.value)
      ElMessage.success('更新成功')
    } else {
      await familyHistoryApi.create(props.patientId, formData.value)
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
.family-history-tab {
  .tab-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }
}
</style>
