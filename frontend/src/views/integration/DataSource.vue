<template>
  <div class="data-source-page">
    <el-page-header @back="$router.go(-1)" title="数据源管理">
      <template #content>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item to="/">首页</el-breadcrumb-item>
          <el-breadcrumb-item>数据中心</el-breadcrumb-item>
          <el-breadcrumb-item>数据源管理</el-breadcrumb-item>
        </el-breadcrumb>
      </template>
    </el-page-header>

    <div class="content">
      <div class="toolbar">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          添加数据源
        </el-button>
        <el-button @click="loadDataSources">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <el-table :data="dataSources" v-loading="loading" stripe>
        <el-table-column prop="name" label="数据源名称" width="200" />
        <el-table-column prop="source_type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getSourceTypeColor(row.source_type)">
              {{ getSourceTypeName(row.source_type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
              {{ row.status === 'active' ? '正常' : '异常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="last_sync_at" label="最后同步" width="180">
          <template #default="{ row }">
            {{ row.last_sync_at ? formatDate(row.last_sync_at) : '从未同步' }}
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="testConnection(row)" :loading="testing[row.id]">
              测试连接
            </el-button>
            <el-button size="small" type="primary" @click="showEditDialog(row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑数据源' : '添加数据源'"
      width="600px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="数据源名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入数据源名称" />
        </el-form-item>
        <el-form-item label="数据源类型" prop="source_type">
          <el-select v-model="form.source_type" placeholder="请选择类型" @change="onTypeChange">
            <el-option
              v-for="type in adapterTypes"
              :key="type.type"
              :label="type.name"
              :value="type.type"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="连接配置" prop="config">
          <template v-if="form.source_type === 'fhir'">
            <el-input v-model="form.config.baseUrl" placeholder="FHIR服务器URL (如: https://hapi.fhir.org/baseR4)" />
            <el-select v-model="form.config.authType" placeholder="认证方式" style="margin-top: 10px">
              <el-option label="无需认证" value="none" />
              <el-option label="Basic认证" value="basic" />
              <el-option label="Bearer Token" value="bearer" />
              <el-option label="API Key" value="api_key" />
            </el-select>
          </template>
          <template v-else-if="form.source_type === 'database'">
            <el-input v-model="form.config.url" placeholder="数据库URL (如: jdbc:postgresql://...)" style="margin-bottom: 10px" />
            <el-input v-model="form.config.username" placeholder="用户名" style="margin-bottom: 10px" />
            <el-input v-model="form.config.password" type="password" placeholder="密码" show-password />
          </template>
          <template v-else-if="form.source_type === 'file'">
            <el-select v-model="form.config.format" placeholder="文件格式">
              <el-option label="Excel" value="excel" />
              <el-option label="CSV" value="csv" />
            </el-select>
          </template>
          <el-input v-else v-model="form.configJson" type="textarea" :rows="4" placeholder="JSON格式的配置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 任务列表对话框 -->
    <el-dialog v-model="jobDialogVisible" title="集成任务" width="800px">
      <el-table :data="jobs" stripe>
        <el-table-column prop="id" label="任务ID" width="80" />
        <el-table-column prop="job_type" label="类型" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getJobStatusColor(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="records_processed" label="处理记录数" width="100" />
        <el-table-column prop="created_at" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button size="small" @click="viewJobDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import * as integrationApi from '@/api/integration'

const loading = ref(false)
const testing = ref<Record<number, boolean>>({})
const dialogVisible = ref(false)
const jobDialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const dataSources = ref<any[]>([])
const adapterTypes = ref<any[]>([])
const jobs = ref<any[]>([])

const form = reactive({
  name: '',
  source_type: '',
  config: {} as any,
  configJson: ''
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入数据源名称', trigger: 'blur' }],
  source_type: [{ required: true, message: '请选择数据源类型', trigger: 'change' }]
}

let editingId: number | null = null

onMounted(() => {
  loadDataSources()
  loadAdapterTypes()
})

async function loadDataSources() {
  loading.value = true
  try {
    const res = await integrationApi.getDataSources()
    dataSources.value = res.data || []
  } catch (error) {
    ElMessage.error('加载数据源失败')
  } finally {
    loading.value = false
  }
}

async function loadAdapterTypes() {
  try {
    const res = await integrationApi.getAdapterTypes()
    adapterTypes.value = res.data || []
  } catch (error) {
    console.error('加载适配器类型失败', error)
  }
}

function showCreateDialog() {
  isEdit.value = false
  editingId = null
  Object.assign(form, {
    name: '',
    source_type: '',
    config: {},
    configJson: ''
  })
  dialogVisible.value = true
}

function showEditDialog(row: any) {
  isEdit.value = true
  editingId = row.id
  Object.assign(form, {
    name: row.name,
    source_type: row.source_type,
    config: row.config || {},
    configJson: ''
  })
  dialogVisible.value = true
}

function onTypeChange() {
  form.config = {}
}

async function testConnection(row: any) {
  testing.value[row.id] = true
  try {
    const res = await integrationApi.testConnection(row.id)
    if (res.data) {
      ElMessage.success('连接测试成功')
    } else {
      ElMessage.error('连接测试失败')
    }
  } catch (error) {
    ElMessage.error('连接测试失败')
  } finally {
    testing.value[row.id] = false
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      if (isEdit.value && editingId) {
        await integrationApi.updateDataSource(editingId, form)
        ElMessage.success('更新成功')
      } else {
        await integrationApi.createDataSource(form)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadDataSources()
    } catch (error) {
      ElMessage.error('操作失败')
    } finally {
      submitting.value = false
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确定要删除此数据源吗？', '提示', {
      type: 'warning'
    })
    await integrationApi.deleteDataSource(row.id)
    ElMessage.success('删除成功')
    loadDataSources()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

function getSourceTypeName(type: string) {
  const typeMap: Record<string, string> = {
    fhir: 'HL7 FHIR',
    his: 'HIS系统',
    database: '数据库',
    file: '文件导入'
  }
  return typeMap[type] || type
}

function getSourceTypeColor(type: string) {
  const colorMap: Record<string, string> = {
    fhir: 'primary',
    his: 'success',
    database: 'warning',
    file: 'info'
  }
  return colorMap[type] || ''
}

function getJobStatusColor(status: string) {
  const colorMap: Record<string, string> = {
    pending: 'info',
    running: 'warning',
    completed: 'success',
    failed: 'danger'
  }
  return colorMap[status] || ''
}

function formatDate(dateStr: string) {
  return new Date(dateStr).toLocaleString('zh-CN')
}

function viewJobDetail(row: any) {
  // 显示任务详情
  console.log('Job detail:', row)
}
</script>

<style scoped>
.data-source-page {
  padding: 20px;
}

.toolbar {
  margin-bottom: 20px;
}

.content {
  background: white;
  padding: 20px;
  border-radius: 4px;
}
</style>
