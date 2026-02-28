<template>
  <div class="cdr-model-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="CDR类型">
          <el-select v-model="searchForm.cdrType" placeholder="请选择" clearable style="width: 180px">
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
        <el-form-item label="数据来源">
          <el-select v-model="searchForm.dataSource" placeholder="请选择" clearable style="width: 150px">
            <el-option label="HIS" value="HIS" />
            <el-option label="LIS" value="LIS" />
            <el-option label="PACS" value="PACS" />
            <el-option label="EMR" value="EMR" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="草稿" value="draft" />
            <el-option label="已发布" value="published" />
            <el-option label="已归档" value="archived" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="toolbar-card">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新建CDR模型
      </el-button>
      <el-button @click="handleImport">
        <el-icon><Upload /></el-icon>
        导入配置
      </el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="modelName" label="模型名称" min-width="150" />
        <el-table-column prop="modelCode" label="模型标识" min-width="150" />
        <el-table-column prop="cdrTypeName" label="CDR类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getCdrTypeTagType(row.cdrType)">
              {{ row.cdrTypeName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dataSourceName" label="数据来源" width="100" />
        <el-table-column prop="sourceTable" label="源表" min-width="150" />
        <el-table-column prop="targetTable" label="目标表" min-width="150" />
        <el-table-column prop="fhirResourceType" label="FHIR资源" width="150" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastSyncTime" label="最后同步" width="160" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button 
              link 
              type="success" 
              @click="handlePublish(row)"
              v-if="row.status === 'draft'"
            >
              <el-icon><Upload /></el-icon>
              发布
            </el-button>
            <el-button link type="primary" @click="handleGenerateEtl(row)">
              <el-icon><Document /></el-icon>
              ETL
            </el-button>
            <el-button link type="warning" @click="handleSync(row)">
              <el-icon><Refresh /></el-icon>
              同步
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="90%"
      :close-on-click-modal="false"
    >
      <cdr-model-form
        v-if="dialogVisible"
        :model-id="currentModelId"
        @success="handleFormSuccess"
        @cancel="dialogVisible = false"
      />
    </el-dialog>

    <!-- ETL脚本对话框 -->
    <el-dialog
      v-model="etlDialogVisible"
      title="ETL脚本"
      width="70%"
    >
      <el-input
        v-model="etlScript"
        type="textarea"
        :rows="20"
        readonly
      />
      <template #footer>
        <el-button @click="etlDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleCopyEtl">复制脚本</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Upload, Edit, Delete, Document } from '@element-plus/icons-vue'
import CdrModelForm from './components/CdrModelForm.vue'

const searchForm = reactive({
  cdrType: '',
  dataSource: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新建CDR模型')
const currentModelId = ref<number | null>(null)
const etlDialogVisible = ref(false)
const etlScript = ref('')

const loadData = async () => {
  loading.value = true
  try {
    // 模拟数据
    const mockData = [
      {
        id: 1,
        modelName: '患者基本信息',
        modelCode: 'patient_info',
        cdrType: 'PATIENT',
        cdrTypeName: '患者基本信息',
        dataSource: 'HIS',
        dataSourceName: '医院信息系统',
        sourceTable: 'his_patient_info',
        targetTable: 'cdr_patient',
        fhirResourceType: 'Patient',
        status: 'published',
        lastSyncTime: '2026-02-27 22:30:00'
      },
      {
        id: 2,
        modelName: '检验结果',
        modelCode: 'lab_result',
        cdrType: 'LAB_RESULT',
        cdrTypeName: '检验结果',
        dataSource: 'LIS',
        dataSourceName: '实验室信息系统',
        sourceTable: 'lis_result',
        targetTable: 'cdr_lab_result',
        fhirResourceType: 'Observation',
        status: 'published',
        lastSyncTime: '2026-02-27 23:00:00'
      },
      {
        id: 3,
        modelName: '检查报告',
        modelCode: 'exam_report',
        cdrType: 'EXAM_REPORT',
        cdrTypeName: '检查报告',
        dataSource: 'PACS',
        dataSourceName: '影像系统',
        sourceTable: 'pacs_report',
        targetTable: 'cdr_exam_report',
        fhirResourceType: 'DiagnosticReport',
        status: 'published',
        lastSyncTime: '2026-02-27 21:45:00'
      },
      {
        id: 4,
        modelName: '处方信息',
        modelCode: 'prescription',
        cdrType: 'PRESCRIPTION',
        cdrTypeName: '处方信息',
        dataSource: 'HIS',
        dataSourceName: '医院信息系统',
        sourceTable: 'his_prescription',
        targetTable: 'cdr_prescription',
        fhirResourceType: 'MedicationRequest',
        status: 'draft',
        lastSyncTime: null
      }
    ]
    tableData.value = mockData
    pagination.total = 4
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.cdrType = ''
  searchForm.dataSource = ''
  searchForm.status = ''
  handleSearch()
}

const handleCreate = () => {
  currentModelId.value = null
  dialogTitle.value = '新建CDR模型'
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  currentModelId.value = row.id
  dialogTitle.value = '编辑CDR模型'
  dialogVisible.value = true
}

const handlePublish = (row: any) => {
  ElMessageBox.confirm(
    `确定要发布模型"${row.modelName}"吗？`,
    '确认发布',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    ElMessage.success('发布成功')
    loadData()
  })
}

const handleGenerateEtl = async (row: any) => {
  etlScript.value = `-- ETL Script for CDR Model: ${row.modelName}
-- Generated at: ${new Date().toISOString()}

INSERT INTO ${row.targetTable} (
  patient_id, name, gender, birth_date, phone
)
SELECT 
  patient_id, name, gender, birth_date, phone
FROM ${row.sourceTable}
WHERE 1=1;
`
  etlDialogVisible.value = true
}

const handleCopyEtl = () => {
  navigator.clipboard.writeText(etlScript.value)
  ElMessage.success('已复制到剪贴板')
}

const handleSync = (row: any) => {
  ElMessageBox.confirm(
    `确定要同步模型"${row.modelName}"的数据吗？`,
    '确认同步',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    ElMessage.success('同步任务已启动')
    loadData()
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除模型"${row.modelName}"吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    ElMessage.success('删除成功')
    loadData()
  })
}

const handleImport = () => {
  ElMessage.info('导入功能开发中')
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  loadData()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  loadData()
}

const handleFormSuccess = () => {
  dialogVisible.value = false
  loadData()
}

const getCdrTypeTagType = (type: string) => {
  const map: Record<string, any> = {
    PATIENT: '',
    LAB_RESULT: 'success',
    EXAM_REPORT: 'warning',
    PRESCRIPTION: 'info',
    DIAGNOSIS: 'danger'
  }
  return map[type] || ''
}

const getStatusTagType = (status: string) => {
  const map: Record<string, any> = {
    draft: 'info',
    published: 'success',
    archived: 'warning'
  }
  return map[status] || ''
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    draft: '草稿',
    published: '已发布',
    archived: '已归档'
  }
  return map[status] || status
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.cdr-model-container {
  padding: 20px;

  .search-card,
  .toolbar-card,
  .table-card {
    margin-bottom: 16px;
  }
}
</style>
