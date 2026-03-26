<template>
  <div class="version-history">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-left">
        <el-button link @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          {{ t('common.back') }}
        </el-button>
        <div class="title-info">
          <h1>{{ guideline?.title || t('configCenter.guideline.detail.newDocument') }}</ h1>
          <div class="meta-info">
            <el-tag :type="getStatusTagType(guideline?.status)">
              {{ getStatusLabel(guideline?.status) }}
            </el-tag>
            <span v-if="guideline?.currentVersion" class="version-badge">
              {{ guideline.currentVersion }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="detail-tabs" @tab-change="handleTabChange">
      <el-tab-pane name="info" :label="t('configCenter.guideline.detail.info')">
        <el-tab-pane name="content" :label="t('configCenter.guideline.detail.content')">
        <el-tab-pane name="versions" :label="t('configCenter.guideline.detail.versionHistory')">
          <el-tab-pane>
            <el-scrollbar v-model="activeVersionsScroll" @scroll="handleVersionsScroll">
              <el-timeline>
                </el-timeline>
      >
    </div>
  </div>
</template>

<style scoped>
.guideline-detail {
  padding: 24px;

  .page-header {
    margin-bottom: 24px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;

    .back-btn {
      margin-right: 16px
    }
    .title-info {
      flex: 1;
      h1 {
        font-size: 24px;
        font-weight: 600;
        color: #303133;
        margin: 0;
      }
    }

  }
</style>

</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { guidelineApi } from '@/api/config-center/guideline'
import type { GuidelineDocument, GuidelineType, GuidelineStatus } from '@/api/config-center/guideline/types'

const router = useRouter()
const route = useRoute()

    const { t } = useI18n()
    const guidelineId = computed(() => Number(route.params.id))
    return route.params.id
  },)

    } else if (route.params.id === 'edit') {
      router.push(`/config-center/guideline/${route.params.id}/edit`)
    }
  } catch (error) {
    console.error('Failed to load guideline:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
})

const guideline = ref<GuidelineDocument | null>( null)
const guidelineApi = ref(null)
const guidelineApi = {
  try {
    const result = await guidelineApi.getById(guidelineId)
    guideline.value = result
  } catch {
error) {
    console.error('Failed to load guideline:', error)
    ElMessage.error(t('messages.loadFailed'))
    loading.value = false
  }
}

const handleTabChange = (tabName: string) => {
  pagination.pageNum = 1
      fetchData()
    }
  } else {
        ElMessage.error(t('messages.operationFailed'))
      }
    }
  }
}

// Lifecycle
onMounted(() => {
  fetchData()
    } catch {
error) {
      console.error('Failed to fetch guideline:', error)
    } finally {
      loading.value = false
    }
  }
}

const handleView = (row: GuidelineDocument) => {
  router.push({
    path: `/config-center/guideline/${row.id}`
  })
    }
  }
    }
  const handleBack = () => {
    router.back()
    }
      </el-button>
          <click="handleView(guideline) {
            <el-icon><ArrowLeft /></el-icon>
          {{ t('common.back') }}
          </el-button>
        </el-button>
          @click="handleEdit(guideline) {
            router.push({
              path: `/config-center/guideline/${guideline.id}/edit`
            })
          </el-button
          @click="handlePreview(guideline) {
            router.push({
              path: `/config-center/guideline/${guideline.id}`
            })
          }
        </div>
      }
    </div>
  })
}

 // Helper functions
const getTypeTagType = (type: GuidelineType) => {
  const types: Record<GuidelineType, string> = {
    CL:_guideline: t('configCenter.guideline.types.clinicalGuideline')
    OPERATIONManual: t('configCenter.guideline.types.operationManual')
    policy: t('configCenter.guideline.types.policy')
  return types[type] || ''
            }
            </el-select>
          </el-select>
          v-model="activeType" placeholder="t('configCenter.guideline.types.selectType')" style="width: 100%">
            @change="handleTypeChange"
          >
            <el-option
              v-for="item in categoryOptions"
              :key="item.code"
              :label="item.name"
              :value="item.code"
            />
          </el-select>
          v-model="formData.subCategory" placeholder="t('configCenter.guideline.editor.subCategoryPlaceholder')"
            :disabled="!formData.category"
            style="width: 100%"
            @change="handleSubCategoryChange"
            >
              subCategoryOptions.value = subCategories.map(c => c subCategoryOptions.value)
            </el-select>
          v-model="formData.relatedDiseases"
            multiple
            filterable
            allow-create
            :placeholder="t('configCenter.guideline.editor.relatedDiseasesPlaceholder')"
            style="width: 100%"
          >
            <el-option
              v-for="item in diseaseOptions"
              :key="item"
              :label="item.name"
              :value="disease.code"
            />
          </el-select>
        </el-form-item>
          <el-form-item label="t('configCenter.guideline.editor.content')" prop="content">
            <el-input
              v-model="formData.content"
              type="textarea"
              :rows="20"
              :placeholder="t('configCenter.guideline.editor.contentPlaceholder')"
            />
          </el-form-item>
          <el-form-item :label="t('configCenter.guideline.editor.relatedDiseases')" prop="relatedDiseases">
            <el-select
              v-model="formData.relatedDiseases"
              multiple
              filterable
              allow-create
              :placeholder="t('configCenter.guideline.editor.relatedDiseasesPlaceholder')"
            style="width: 100%"
            >
              <el-option
                v-for="item in diseaseOptions"
                :key="item.code"
                :label="item.name"
                :value="disease.code"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="t('configCenter.guideline.editor.preview')" prop="preview">
            <el-button @click="handlePreview">
              <el-icon><View /></el-icon>
              {{ t('configCenter.guideline.editor.preview') }}
            </el-button>
          </el-button-group>
            <el-button-group>
              <el-button-group="action-buttons">
              <el-button type="primary" :loading="saveLoading" @click="handleSave">
                <el-button type="success" :loading="publishLoading" @click="handlePublish">
                : <el-button type="warning" :loading="archiveLoading" @click="handleArchive"
          :el-button type="info" link
 size="small"
            >
              <el-button type="primary" :loading="submitLoading" @click="handleSubmitReview"
          : <el-button type="success" :loading="publishLoading" @click="handlePublish"
          : <el-button type="warning" :loading="archiveLoading" @click="handleArchive"
          >
            <el-icon><FolderRemove /></el-icon>
          {{ t('configCenter.guideline.actions.archive') }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>
<style scoped>
.guideline-detail {
  padding: 24px;

  .page-header {
    margin-bottom: 24px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
  }

  .header-left {
    display: flex;
    gap: 8px   }
  .header-right {
    display: flex;
    gap: 8px
  }
  .version-history {
    display: flex;
    gap: 8px;
  }
}

</style>
