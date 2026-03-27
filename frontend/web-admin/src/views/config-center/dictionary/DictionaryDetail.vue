<template>
  <div class="dictionary-detail" v-loading="pageLoading">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-button @click="goBack" text>
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
      <h2 class="page-title">{{ dictionary?.name || code }}</h2>
      <div class="header-actions">
        <el-tag :type="getStatusTagType(dictionary?.status)" size="small">
          {{ getStatusName(dictionary?.status) }}
        </el-tag>
        <span class="version">v{{ dictionary?.currentVersion || '0.0.1' }}</span>
      </div>
    </div>

    <!-- 字典基本信息 -->
    <el-card shadow="never" class="info-card" v-if="dictionary">
      <el-descriptions :column="4" border>
        <el-descriptions-item label="字典代码">{{ dictionary.code }}</el-descriptions-item>
        <el-descriptions-item label="字典名称">{{ dictionary.name }}</el-descriptions-item>
        <el-descriptions-item label="字典类型">
          <el-tag :type="getTypeTagType(dictionary.type)" size="small">
            {{ getTypeName(dictionary.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="数据量">{{ dictionary.entryCount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="4">{{ dictionary.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(dictionary.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDate(dictionary.updatedAt) }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ dictionary.createdBy || '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新人">{{ dictionary.updatedBy || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- Tab 页签 -->
    <el-card shadow="never" class="tab-card">
      <el-tabs v-model="activeTab">
        <!-- 条目管理 -->
        <el-tab-pane name="entries" :label="$t('configCenter.entryManagement')">
          <EntryManagement
            :dictionary-code="code"
            :current-version="dictionary?.currentVersion"
            @refresh="loadDictionary"
          />
        </el-tab-pane>

        <!-- 版本历史 -->
        <el-tab-pane name="versions" :label="$t('configCenter.versionHistory')">
          <VersionHistory
            :dictionary-code="code"
            @rollback="handleRollback"
          />
        </el-tab-pane>

        <!-- 导入导出 -->
        <el-tab-pane name="import-export" :label="$t('configCenter.importExport')">
          <ImportExport
            :dictionary-code="code"
            :dictionary-name="dictionary?.name"
            @imported="handleImported"
          />
        </el-tab-pane>

        <!-- 设置 -->
        <el-tab-pane name="settings" :label="$t('configCenter.settings')">
          <DictionarySettings
            :dictionary="dictionary"
            @updated="loadDictionary"
            @published="handlePublished"
            @deleted="handleDeleted"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { dictionaryApi, type Dictionary } from '@/api/config-center'
import EntryManagement from './components/EntryManagement.vue'
import VersionHistory from './components/VersionHistory.vue'
import ImportExport from './components/ImportExport.vue'
import DictionarySettings from './components/DictionarySettings.vue'

const route = useRoute()
const router = useRouter()
const code = route.params.code as string

// 状态
const pageLoading = ref(false)
const dictionary = ref<Dictionary | null>(null)
const activeTab = ref('entries')

// 加载字典信息
async function loadDictionary() {
  pageLoading.value = true
  try {
    dictionary.value = await dictionaryApi.getDetail(code)
  } catch (error) {
    console.error('Failed to load dictionary:', error)
    ElMessage.error('加载字典信息失败')
  } finally {
    pageLoading.value = false
  }
}

// 返回列表
function goBack() {
  router.push('/config-center/dictionary/list')
}

// 回滚版本
async function handleRollback(version: string) {
  try {
    await ElMessageBox.confirm(
      `确定要回滚到版本 ${version} 吗？当前版本将被替换。`,
      '确认回滚',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    // TODO: 调用回滚 API
    ElMessage.success('回滚成功')
    loadDictionary()
  } catch {
    // 用户取消
  }
}

// 导入完成
function handleImported() {
  loadDictionary()
}

// 发布完成
function handlePublished() {
  loadDictionary()
}

// 删除完成
function handleDeleted() {
  router.push('/config-center/dictionary/list')
}

// 工具函数
function getStatusTagType(status?: string) {
  const map: Record<string, string> = {
    DRAFT: 'info',
    PUBLISHED: 'success',
    DEPRECATED: 'danger'
  }
  return map[status || ''] || 'info'
}

function getStatusName(status?: string) {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    DEPRECATED: '已废弃'
  }
  return map[status || ''] || status || '-'
}

function getTypeTagType(type?: string) {
  const map: Record<string, string> = {
    STANDARD: 'primary',
    BUSINESS: 'success',
    DISEASE: 'warning',
    CUSTOM: 'info'
  }
  return map[type || ''] || 'info'
}

function getTypeName(type?: string) {
  const map: Record<string, string> = {
    STANDARD: '标准字典',
    BUSINESS: '业务字典',
    DISEASE: '专病字典',
    CUSTOM: '自定义'
  }
  return map[type || ''] || type || '-'
}

function formatDate(dateStr?: string) {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(loadDictionary)
</script>

<style scoped lang="scss">
.dictionary-detail {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  flex: 1;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.version {
  font-size: 14px;
  color: var(--color-text-secondary);
  background: var(--color-bg-secondary);
  padding: 4px 8px;
  border-radius: 4px;
}

.info-card {
  :deep(.el-descriptions__label) {
    width: 100px;
  }
}

.tab-card {
  :deep(.el-card__body) {
    padding: 0;
  }

  :deep(.el-tabs__header) {
    margin: 0;
    padding: 0 20px;
    border-bottom: 1px solid var(--color-border-light);
  }

  :deep(.el-tabs__content) {
    padding: 20px;
  }
}
</style>
