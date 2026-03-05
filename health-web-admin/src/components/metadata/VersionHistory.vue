<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'

export interface MetadataVersion {
  id: number
  version: string
  status: 'draft' | 'published' | 'archived'
  changeLog: string
  createdAt: string
  createdBy: string
}

const props = defineProps<{
  versions: MetadataVersion[]
  currentVersionId?: number
  readonly?: boolean
}>()

const emit = defineEmits<{
  compare: [versionId: number]
  restore: [versionId: number]
  view: [versionId: number]
}>()

const { t } = useI18n()

const compareDialogVisible = ref(false)
const selectedVersions = ref<number[]>([])

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    draft: 'info',
    published: 'success',
    archived: 'warning'
  }
  return map[status] || ''
}

const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    draft: t('tableStructure.statusDraft'),
    published: t('tableStructure.statusPublished'),
    archived: t('tableStructure.statusArchived')
  }
  return map[status] || status
}

const isCurrentVersion = (version: MetadataVersion) => {
  return version.id === props.currentVersionId
}

const handleCompare = () => {
  if (selectedVersions.value.length !== 2) {
    ElMessage.warning(t('tableStructure.selectTwoVersions'))
    return
  }
  emit('compare', selectedVersions.value[1])
}

const handleRestore = (version: MetadataVersion) => {
  emit('restore', version.id)
}

const handleView = (version: MetadataVersion) => {
  emit('view', version.id)
}

const toggleVersionSelection = (versionId: number) => {
  const index = selectedVersions.value.indexOf(versionId)
  if (index > -1) {
    selectedVersions.value.splice(index, 1)
  } else if (selectedVersions.value.length < 2) {
    selectedVersions.value.push(versionId)
  } else {
    selectedVersions.value.shift()
    selectedVersions.value.push(versionId)
  }
}

const isSelected = (versionId: number) => {
  return selectedVersions.value.includes(versionId)
}
</script>

<template>
  <div class="version-history">
    <div class="version-header">
      <div class="version-actions">
        <el-button
          type="primary"
          :icon="DocumentCopy"
          @click="compareDialogVisible = true"
          :disabled="selectedVersions.length !== 2"
        >
          {{ t('tableStructure.compareVersions') }}
        </el-button>
        <el-tag v-if="selectedVersions.length > 0" type="info" size="large">
          {{ selectedVersions.length }} / 2 {{ t('tableStructure.selected') }}
        </el-tag>
      </div>
    </div>

    <el-timeline>
      <el-timeline-item
        v-for="version in versions"
        :key="version.id"
        :timestamp="version.createdAt"
        placement="top"
        :type="isCurrentVersion(version) ? 'primary' : undefined"
        :hollow="!isCurrentVersion(version)"
      >
        <el-card
          :class="{ 'current-version': isCurrentVersion(version) }"
          shadow="hover"
        >
          <div class="version-item">
            <div class="version-header-row">
              <div class="version-info">
                <el-tag
                  v-if="isCurrentVersion(version)"
                  type="primary"
                  size="small"
                >
                  {{ t('tableStructure.currentVersion') }}
                </el-tag>
                <span class="version-number">{{ version.version }}</span>
                <el-tag :type="getStatusType(version.status)" size="small">
                  {{ getStatusLabel(version.status) }}
                </el-tag>
              </div>
              <div class="version-check" v-if="!readonly">
                <el-checkbox
                  :model-value="isSelected(version.id)"
                  @change="toggleVersionSelection(version.id)"
                >
                  {{ t('tableStructure.selectForCompare') }}
                </el-checkbox>
              </div>
            </div>

            <div class="version-details">
              <div class="version-field">
                <span class="label">{{ t('tableStructure.changeLog') }}:</span>
                <span class="value">{{ version.changeLog || '-' }}</span>
              </div>
              <div class="version-field">
                <span class="label">{{ t('tableStructure.createdBy') }}:</span>
                <span class="value">{{ version.createdBy }}</span>
              </div>
            </div>

            <div class="version-actions" v-if="!readonly">
              <el-button
                link
                type="primary"
                :icon="View"
                @click="handleView(version)"
              >
                {{ t('common.view') }}
              </el-button>
              <el-button
                link
                type="warning"
                :icon="RefreshLeft"
                @click="handleRestore(version)"
                :disabled="isCurrentVersion(version)"
              >
                {{ t('tableStructure.restoreVersion') }}
              </el-button>
            </div>
          </div>
        </el-card>
      </el-timeline-item>
    </el-timeline>

    <el-empty
      v-if="versions.length === 0"
      :description="t('tableStructure.noVersions')"
    />
  </div>
</template>

<script lang="ts">
import { DocumentCopy, View, RefreshLeft } from '@element-plus/icons-vue'
export default {
  components: { DocumentCopy, View, RefreshLeft }
}
</script>

<style scoped lang="scss">
.version-history {
  .version-header {
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;

    .version-actions {
      display: flex;
      gap: 12px;
      align-items: center;
    }
  }

  .version-item {
    .version-header-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;

      .version-info {
        display: flex;
        align-items: center;
        gap: 8px;

        .version-number {
          font-weight: 600;
          font-size: 16px;
        }
      }
    }

    .version-details {
      margin-bottom: 12px;

      .version-field {
        display: flex;
        margin-bottom: 6px;

        .label {
          color: #909399;
          margin-right: 8px;
          min-width: 80px;
        }

        .value {
          color: #303133;
        }
      }
    }

    .version-actions {
      display: flex;
      gap: 8px;
    }
  }

  .current-version {
    border-color: #409eff;
    background-color: #ecf5ff;
  }
}
</style>
