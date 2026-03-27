<template>
  <div class="version-history">
    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="handlePublish">
        <el-icon><Upload /></el-icon>
        发布新版本
      </el-button>
      <el-button @click="loadData">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <!-- 版本列表 -->
    <el-table :data="versions" v-loading="loading" stripe>
      <el-table-column prop="version" label="版本号" width="120">
        <template #default="{ row }">
          <div class="version-cell">
            <span class="version-number">v{{ row.version }}</span>
            <el-tag v-if="isCurrentVersion(row.version)" type="success" size="small">当前</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)" size="small">
            {{ getStatusName(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="entryCount" label="条目数量" width="100" align="center" />
      <el-table-column prop="changeLog" label="变更说明" min-width="200">
        <template #default="{ row }">
          {{ row.changeLog || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="publishedBy" label="发布人" width="100">
        <template #default="{ row }">
          {{ row.publishedBy || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="publishedAt" label="发布时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.publishedAt) || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleViewSnapshot(row)">
            查看快照
          </el-button>
          <el-button
            v-if="row.status === 'PUBLISHED' && !isCurrentVersion(row.version)"
            type="warning"
            link
            @click="handleRollback(row)"
          >
            回滚
          </el-button>
          <el-button type="primary" link @click="handleDownload(row)">
            下载
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 发布对话框 -->
    <el-dialog v-model="publishDialogVisible" title="发布新版本" width="500px">
      <el-form :model="publishForm" ref="publishFormRef" label-width="100px">
        <el-form-item label="版本号">
          <el-input v-model="nextVersion" disabled />
        </el-form-item>
        <el-form-item label="变更说明" prop="changeLog">
          <el-input
            v-model="publishForm.changeLog"
            type="textarea"
            :rows="4"
            placeholder="请描述本次版本的变更内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePublishSubmit" :loading="publishLoading">
          确认发布
        </el-button>
      </template>
    </el-dialog>

    <!-- 快照查看对话框 -->
    <el-dialog v-model="snapshotDialogVisible" :title="`版本快照 - v${snapshotVersion}`" width="80%">
      <div class="snapshot-content" v-loading="snapshotLoading">
        <el-table :data="snapshotData" max-height="500" stripe>
          <el-table-column prop="code" label="代码" width="180" />
          <el-table-column prop="name" label="名称" min-width="200" />
          <el-table-column prop="parentCode" label="父级代码" width="150" />
          <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
          <el-table-column prop="isEnabled" label="启用" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.isEnabled ? 'success' : 'info'" size="small">
                {{ row.isEnabled ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="snapshotDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleDownloadSnapshot">下载快照</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { Upload, Refresh } from '@element-plus/icons-vue'
import { dictionaryApi, type DictionaryVersion, type DictionaryEntry } from '@/api/config-center'

const props = defineProps<{
  dictionaryCode: string
}>()

const emit = defineEmits<{
  rollback: [version: string]
}>()

// 状态
const loading = ref(false)
const versions = ref<DictionaryVersion[]>([])

// 发布对话框
const publishDialogVisible = ref(false)
const publishLoading = ref(false)
const publishFormRef = ref<FormInstance>()
const publishForm = reactive({
  changeLog: ''
})

// 快照对话框
const snapshotDialogVisible = ref(false)
const snapshotLoading = ref(false)
const snapshotVersion = ref('')
const snapshotData = ref<DictionaryEntry[]>([])

// 计算下一个版本号
const nextVersion = computed(() => {
  if (versions.value.length === 0) return '1.0.0'
  const latest = versions.value[0].version
  const parts = latest.split('.').map(Number)
  parts[2] += 1
  return parts.join('.')
})

// 当前版本（从 props 或最新已发布版本获取）
const currentVersion = computed(() => {
  const published = versions.value.find(v => v.status === 'PUBLISHED')
  return published?.version
})

function isCurrentVersion(version: string) {
  return version === currentVersion.value
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    versions.value = await dictionaryApi.getVersions(props.dictionaryCode)
  } catch (error) {
    console.error('Failed to load versions:', error)
    ElMessage.error('加载版本历史失败')
  } finally {
    loading.value = false
  }
}

// 发布
function handlePublish() {
  publishForm.changeLog = ''
  publishDialogVisible.value = true
}

async function handlePublishSubmit() {
  publishLoading.value = true
  try {
    await dictionaryApi.publish(props.dictionaryCode, publishForm.changeLog)
    ElMessage.success('发布成功')
    publishDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('Failed to publish:', error)
    ElMessage.error('发布失败')
  } finally {
    publishLoading.value = false
  }
}

// 查看快照
async function handleViewSnapshot(row: DictionaryVersion) {
  snapshotVersion.value = row.version
  snapshotDialogVisible.value = true
  snapshotLoading.value = true
  snapshotData.value = []

  try {
    // 如果有快照URL，下载快照文件
    if (row.snapshotUrl) {
      const response = await fetch(row.snapshotUrl)
      snapshotData.value = await response.json()
    } else {
      // 否则显示空数据
      snapshotData.value = []
      ElMessage.warning('快照数据不可用')
    }
  } catch (error) {
    console.error('Failed to load snapshot:', error)
    ElMessage.error('加载快照失败')
  } finally {
    snapshotLoading.value = false
  }
}

// 回滚
async function handleRollback(row: DictionaryVersion) {
  try {
    await ElMessageBox.confirm(
      `确定要回滚到版本 v${row.version} 吗？当前条目数据将被替换。`,
      '确认回滚',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    emit('rollback', row.version)
  } catch {
    // 用户取消
  }
}

// 下载
async function handleDownload(row: DictionaryVersion) {
  if (row.snapshotUrl) {
    window.open(row.snapshotUrl, '_blank')
  } else {
    ElMessage.warning('快照文件不可用')
  }
}

// 下载快照
function handleDownloadSnapshot() {
  const blob = new Blob([JSON.stringify(snapshotData.value, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${props.dictionaryCode}_v${snapshotVersion.value}.json`
  a.click()
  URL.revokeObjectURL(url)
}

// 工具函数
function getStatusTagType(status: string) {
  const map: Record<string, string> = {
    DRAFT: 'info',
    PUBLISHED: 'success',
    DEPRECATED: 'danger'
  }
  return map[status] || 'info'
}

function getStatusName(status: string) {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    DEPRECATED: '已废弃'
  }
  return map[status] || status
}

function formatDate(dateStr?: string) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.version-history {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toolbar {
  display: flex;
  gap: 12px;
}

.version-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.version-number {
  font-weight: 500;
}

.snapshot-content {
  max-height: 500px;
  overflow: auto;
}
</style>
