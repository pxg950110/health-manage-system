<template>
  <div class="import-export">
    <el-row :gutter="24">
      <!-- 导入区域 -->
      <el-col :span="12">
        <el-card shadow="never" class="section-card">
          <template #header>
            <div class="card-header">
              <el-icon><Upload /></el-icon>
              <span>导入条目</span>
            </div>
          </template>

          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-exceed="handleExceed"
            accept=".json,.xlsx,.xls,.csv"
            drag
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 JSON、Excel (.xlsx/.xls)、CSV 格式，文件大小不超过 10MB
              </div>
            </template>
          </el-upload>

          <div class="import-options" v-if="previewData.length">
            <el-divider />

            <div class="preview-info">
              <span>共解析出 {{ previewData.length }} 条数据</span>
              <el-button type="primary" link @click="showPreviewDialog = true">
                查看预览
              </el-button>
            </div>

            <el-form :model="importForm" label-width="100px" class="import-form">
              <el-form-item label="导入模式">
                <el-radio-group v-model="importForm.mode">
                  <el-radio value="MERGE">合并（保留原有，更新相同）</el-radio>
                  <el-radio value="REPLACE">覆盖（删除原有，导入新数据）</el-radio>
                  <el-radio value="INCREMENT">增量（仅添加新数据）</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-form>

            <div class="import-actions">
              <el-button @click="handleClearFile">清除文件</el-button>
              <el-button type="primary" @click="handleImport" :loading="importLoading">
                开始导入
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 导出区域 -->
      <el-col :span="12">
        <el-card shadow="never" class="section-card">
          <template #header>
            <div class="card-header">
              <el-icon><Download /></el-icon>
              <span>导出条目</span>
            </div>
          </template>

          <el-form :model="exportForm" label-width="100px">
            <el-form-item label="导出格式">
              <el-radio-group v-model="exportForm.format">
                <el-radio value="JSON">JSON</el-radio>
                <el-radio value="EXCEL">Excel</el-radio>
                <el-radio value="CSV">CSV</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="导出范围">
              <el-radio-group v-model="exportForm.scope">
                <el-radio value="ALL">全部条目</el-radio>
                <el-radio value="ENABLED">仅启用的条目</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="包含字段">
              <el-checkbox-group v-model="exportForm.fields">
                <el-checkbox value="code">代码</el-checkbox>
                <el-checkbox value="name">名称</el-checkbox>
                <el-checkbox value="parentCode">父级代码</el-checkbox>
                <el-checkbox value="sortOrder">排序</el-checkbox>
                <el-checkbox value="isEnabled">启用状态</el-checkbox>
                <el-checkbox value="attributes">扩展属性</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-form>

          <div class="export-actions">
            <el-button type="primary" @click="handleExport" :loading="exportLoading">
              <el-icon><Download /></el-icon>
              导出文件
            </el-button>
          </div>

          <el-divider />

          <div class="export-templates">
            <h4>模板下载</h4>
            <div class="template-list">
              <el-button link @click="downloadTemplate('json')">
                <el-icon><Document /></el-icon>
                JSON 模板
              </el-button>
              <el-button link @click="downloadTemplate('excel')">
                <el-icon><Document /></el-icon>
                Excel 模板
              </el-button>
              <el-button link @click="downloadTemplate('csv')">
                <el-icon><Document /></el-icon>
                CSV 模板
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 预览对话框 -->
    <el-dialog v-model="showPreviewDialog" title="导入数据预览" width="80%">
      <el-table :data="previewData" max-height="400" stripe>
        <el-table-column prop="code" label="代码" width="180" />
        <el-table-column prop="name" label="名称" min-width="200" />
        <el-table-column prop="parentCode" label="父级代码" width="150">
          <template #default="{ row }">
            {{ row.parentCode || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="isEnabled" label="启用" width="80" align="center">
          <template #default="{ row }">
            {{ row.isEnabled !== false ? '是' : '否' }}
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="showPreviewDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type UploadInstance, type UploadProps, type UploadUserFile } from 'element-plus'
import { Upload, Download, UploadFilled, Document } from '@element-plus/icons-vue'
import { dictionaryApi } from '@/api/config-center'

const props = defineProps<{
  dictionaryCode: string
  dictionaryName?: string
}>()

const emit = defineEmits<{
  imported: []
}>()

// 上传
const uploadRef = ref<UploadInstance>()
const selectedFile = ref<File | null>(null)
const previewData = ref<Record<string, unknown>[]>([])
const showPreviewDialog = ref(false)

// 导入表单
const importForm = reactive({
  mode: 'MERGE' as 'MERGE' | 'REPLACE' | 'INCREMENT'
})
const importLoading = ref(false)

// 导出表单
const exportForm = reactive({
  format: 'JSON' as 'JSON' | 'EXCEL' | 'CSV',
  scope: 'ALL' as 'ALL' | 'ENABLED',
  fields: ['code', 'name', 'parentCode', 'sortOrder', 'isEnabled']
})
const exportLoading = ref(false)

// 文件选择
const handleFileChange: UploadProps['onChange'] = (uploadFile) => {
  selectedFile.value = uploadFile.raw || null
  if (selectedFile.value) {
    parseFile(selectedFile.value)
  }
}

const handleExceed: UploadProps['onExceed'] = () => {
  ElMessage.warning('只能上传一个文件')
}

// 解析文件
async function parseFile(file: File) {
  const extension = file.name.split('.').pop()?.toLowerCase()

  try {
    if (extension === 'json') {
      const text = await file.text()
      const data = JSON.parse(text)
      previewData.value = Array.isArray(data) ? data : [data]
    } else {
      // 对于 Excel/CSV，显示提示，实际解析在后端
      ElMessage.info('Excel/CSV 文件将在导入时由服务器解析')
      previewData.value = [{ code: '...', name: '等待服务器解析' }]
    }
  } catch (error) {
    console.error('Failed to parse file:', error)
    ElMessage.error('文件解析失败，请检查文件格式')
    previewData.value = []
  }
}

// 清除文件
function handleClearFile() {
  uploadRef.value?.clearFiles()
  selectedFile.value = null
  previewData.value = []
}

// 导入
async function handleImport() {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }

  importLoading.value = true
  try {
    const result = await dictionaryApi.importEntries(
      props.dictionaryCode,
      selectedFile.value,
      importForm.mode
    )
    ElMessage.success(`导入成功，共导入 ${result.count} 条数据`)
    handleClearFile()
    emit('imported')
  } catch (error) {
    console.error('Failed to import:', error)
    ElMessage.error('导入失败')
  } finally {
    importLoading.value = false
  }
}

// 导出
async function handleExport() {
  if (exportForm.fields.length === 0) {
    ElMessage.warning('请至少选择一个导出字段')
    return
  }

  exportLoading.value = true
  try {
    const blob = await dictionaryApi.exportEntries(props.dictionaryCode, exportForm.format)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    const ext = exportForm.format.toLowerCase()
    a.download = `${props.dictionaryCode}_${props.dictionaryName || 'dictionary'}.${ext === 'excel' ? 'xlsx' : ext}`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('Failed to export:', error)
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

// 下载模板
function downloadTemplate(type: string) {
  let content = ''
  let filename = ''
  let mimeType = ''

  const sampleData = [
    { code: 'ITEM_001', name: '示例条目1', parentCode: '', sortOrder: 1, isEnabled: true },
    { code: 'ITEM_002', name: '示例条目2', parentCode: 'ITEM_001', sortOrder: 1, isEnabled: true }
  ]

  if (type === 'json') {
    content = JSON.stringify(sampleData, null, 2)
    filename = 'dictionary_template.json'
    mimeType = 'application/json'
  } else if (type === 'csv') {
    const header = 'code,name,parentCode,sortOrder,isEnabled'
    const rows = sampleData.map(d =>
      `${d.code},${d.name},${d.parentCode},${d.sortOrder},${d.isEnabled}`
    )
    content = [header, ...rows].join('\n')
    filename = 'dictionary_template.csv'
    mimeType = 'text/csv'
  } else if (type === 'excel') {
    // Excel 模板需要更复杂的处理，这里只提供 CSV 格式
    const header = 'code,name,parentCode,sortOrder,isEnabled'
    const rows = sampleData.map(d =>
      `${d.code},${d.name},${d.parentCode},${d.sortOrder},${d.isEnabled}`
    )
    content = [header, ...rows].join('\n')
    filename = 'dictionary_template.csv'
    mimeType = 'text/csv'
    ElMessage.info('Excel 模板以 CSV 格式提供，可用 Excel 打开')
  }

  const blob = new Blob([content], { type: mimeType })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
}
</script>

<style scoped lang="scss">
.import-export {
  .section-card {
    height: 100%;
  }

  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: 500;
  }

  .import-options {
    margin-top: 16px;
  }

  .preview-info {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
    color: var(--color-text-secondary);
  }

  .import-form,
  .export-form {
    margin-top: 16px;
  }

  .import-actions,
  .export-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 16px;
  }

  .export-templates {
    h4 {
      margin: 0 0 12px 0;
      font-size: 14px;
      color: var(--color-text-secondary);
    }

    .template-list {
      display: flex;
      gap: 16px;
    }
  }
}
</style>
