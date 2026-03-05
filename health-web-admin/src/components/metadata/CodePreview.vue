<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'

export type CodeLanguage = 'entity' | 'repository' | 'service' | 'controller' | 'api' | 'vue'

export interface CodeFile {
  language: CodeLanguage
  fileName: string
  content: string
}

const props = defineProps<{
  tableCode?: string
  readonly?: boolean
}>()

const emit = defineEmits<{
  generate: [language: CodeLanguage]
  download: [language: CodeLanguage]
  downloadAll: []
}>()

const { t } = useI18n()

const activeLanguage = ref<CodeLanguage>('entity')
const codeContents = ref<Record<CodeLanguage, CodeFile>>({
  entity: { language: 'entity', fileName: '', content: '' },
  repository: { language: 'repository', fileName: '', content: '' },
  service: { language: 'service', fileName: '', content: '' },
  controller: { language: 'controller', fileName: '', content: '' },
  api: { language: 'api', fileName: '', content: '' },
  vue: { language: 'vue', fileName: '', content: '' }
})

const languageOptions: Array<{ key: CodeLanguage; label: string; icon: string }> = [
  { key: 'entity', label: 'Entity', icon: '📦' },
  { key: 'repository', label: 'Repository', icon: '🗄️' },
  { key: 'service', label: 'Service', icon: '⚙️' },
  { key: 'controller', label: 'Controller', icon: '🎮' },
  { key: 'api', label: 'TypeScript API', icon: '📝' },
  { key: 'vue', label: 'Vue Page', icon: '🖼️' }
]

const currentCode = computed(() => {
  return codeContents.value[activeLanguage.value]?.content || ''
})

const currentFileName = computed(() => {
  return codeContents.value[activeLanguage.value]?.fileName || ''
})

const handleGenerate = () => {
  emit('generate', activeLanguage.value)
}

const handleDownload = () => {
  emit('download', activeLanguage.value)
}

const handleDownloadAll = () => {
  emit('downloadAll')
}

const handleCopy = async () => {
  try {
    await navigator.clipboard.writeText(currentCode.value)
    ElMessage.success(t('common.copySuccess'))
  } catch (err) {
    ElMessage.error(t('common.copyFailed'))
  }
}

// Update code content (called by parent)
const updateCode = (language: CodeLanguage, code: string, fileName?: string) => {
  codeContents.value[language] = {
    language,
    fileName: fileName || `${props.tableCode || 'Example'}.${getFileExtension(language)}`,
    content: code
  }
}

const getFileExtension = (lang: CodeLanguage): string => {
  const extensions: Record<CodeLanguage, string> = {
    entity: 'java',
    repository: 'java',
    service: 'java',
    controller: 'java',
    api: 'ts',
    vue: 'vue'
  }
  return extensions[lang] || 'txt'
}

defineExpose({
  updateCode
})
</script>

<template>
  <div class="code-preview">
    <div class="preview-header">
      <div class="language-tabs">
        <div
          v-for="lang in languageOptions"
          :key="lang.key"
          :class="['language-tab', { active: activeLanguage === lang.key }]"
          @click="activeLanguage = lang.key"
        >
          <span class="tab-icon">{{ lang.icon }}</span>
          <span class="tab-label">{{ lang.label }}</span>
        </div>
      </div>
      <div class="preview-actions">
        <el-button
          type="primary"
          :icon="Refresh"
          @click="handleGenerate"
          v-if="!readonly"
        >
          {{ t('tableStructure.generateCode') }}
        </el-button>
        <el-button
          :icon="Download"
          @click="handleDownload"
        >
          {{ t('tableStructure.downloadFile') }}
        </el-button>
        <el-button
          :icon="Download"
          @click="handleDownloadAll"
        >
          {{ t('tableStructure.downloadAll') }}
        </el-button>
        <el-button
          :icon="DocumentCopy"
          @click="handleCopy"
        >
          {{ t('common.copy') }}
        </el-button>
      </div>
    </div>

    <div class="preview-content">
      <div class="file-info">
        <el-icon><Document /></el-icon>
        <span class="file-name">{{ currentFileName }}</span>
      </div>

      <div class="code-display">
        <pre v-if="currentCode"><code>{{ currentCode }}</code></pre>
        <el-empty
          v-else
          :description="t('tableStructure.noCodeGenerated')"
          :image-size="120"
        />
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { Refresh, Download, DocumentCopy, Document } from '@element-plus/icons-vue'
export default {
  components: { Refresh, Download, DocumentCopy, Document }
}
</script>

<style scoped lang="scss">
.code-preview {
  display: flex;
  flex-direction: column;
  height: 100%;

  .preview-header {
    padding: 16px;
    background-color: #f5f7fa;
    border-radius: 8px 8px 0 0;

    .language-tabs {
      display: flex;
      gap: 8px;
      margin-bottom: 16px;
      flex-wrap: wrap;

      .language-tab {
        display: flex;
        align-items: center;
        gap: 6px;
        padding: 8px 16px;
        background-color: #fff;
        border: 1px solid #dcdfe6;
        border-radius: 6px;
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          border-color: #409eff;
          color: #409eff;
        }

        &.active {
          background-color: #409eff;
          border-color: #409eff;
          color: #fff;
        }

        .tab-icon {
          font-size: 16px;
        }

        .tab-label {
          font-size: 14px;
        }
      }
    }

    .preview-actions {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
    }
  }

  .preview-content {
    flex: 1;
    border: 1px solid #dcdfe6;
    border-top: none;
    border-radius: 0 0 8px 8px;
    background-color: #282c34;
    overflow: hidden;

    .file-info {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px 16px;
      background-color: #21252b;
      color: #abb2bf;
      border-bottom: 1px solid #181a1f;

      .file-name {
        font-family: 'Consolas', 'Monaco', monospace;
        font-size: 14px;
      }
    }

    .code-display {
      padding: 16px;
      max-height: 500px;
      overflow: auto;

      pre {
        margin: 0;
        font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
        font-size: 13px;
        line-height: 1.6;
        color: #abb2bf;

        code {
          color: inherit;
        }
      }
    }
  }
}
</style>
