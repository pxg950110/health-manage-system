<template>
  <div class="dictionary-settings">
    <el-row :gutter="24">
      <!-- 基本设置 -->
      <el-col :span="12">
        <el-card shadow="never" class="settings-card">
          <template #header>
            <span>基本设置</span>
          </template>

          <el-form :model="settingsForm" label-width="100px">
            <el-form-item label="字典名称">
              <el-input v-model="settingsForm.name" placeholder="请输入字典名称" />
            </el-form-item>
            <el-form-item label="字典描述">
              <el-input
                v-model="settingsForm.description"
                type="textarea"
                :rows="3"
                placeholder="请输入字典描述"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateSettings" :loading="updateLoading">
                保存设置
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 发布操作 -->
      <el-col :span="12">
        <el-card shadow="never" class="settings-card">
          <template #header>
            <span>发布操作</span>
          </template>

          <div class="action-section">
            <div class="action-info">
              <el-icon><InfoFilled /></el-icon>
              <span>当前状态: </span>
              <el-tag :type="getStatusTagType(dictionary?.status)" size="small">
                {{ getStatusName(dictionary?.status) }}
              </el-tag>
              <span class="version">v{{ dictionary?.currentVersion || '0.0.1' }}</span>
            </div>

            <el-form :model="publishForm" label-width="100px" class="publish-form">
              <el-form-item label="变更说明">
                <el-input
                  v-model="publishForm.changeLog"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入本次发布的变更说明"
                />
              </el-form-item>
              <el-form-item>
                <el-button
                  type="success"
                  @click="handlePublish"
                  :loading="publishLoading"
                  :disabled="dictionary?.status === 'PUBLISHED'"
                >
                  <el-icon><Upload /></el-icon>
                  发布新版本
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 危险操作 -->
    <el-card shadow="never" class="danger-card">
      <template #header>
        <div class="danger-header">
          <el-icon><WarningFilled /></el-icon>
          <span>危险操作</span>
        </div>
      </template>

      <div class="danger-content">
        <div class="danger-item">
          <div class="danger-info">
            <h4>废弃字典</h4>
            <p>标记此字典为已废弃状态，废弃后将不能继续使用</p>
          </div>
          <el-button
            type="warning"
            @click="handleDeprecate"
            :disabled="dictionary?.status === 'DEPRECATED'"
          >
            废弃字典
          </el-button>
        </div>

        <el-divider />

        <div class="danger-item">
          <div class="danger-info">
            <h4>删除字典</h4>
            <p>永久删除此字典及其所有条目数据，此操作不可恢复</p>
          </div>
          <el-button type="danger" @click="handleDelete">
            删除字典
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { InfoFilled, Upload, WarningFilled } from '@element-plus/icons-vue'
import { dictionaryApi, type Dictionary } from '@/api/config-center'

const props = defineProps<{
  dictionary: Dictionary | null
}>()

const emit = defineEmits<{
  updated: []
  published: []
  deleted: []
}>()

// 设置表单
const settingsForm = reactive({
  name: '',
  description: ''
})
const updateLoading = ref(false)

// 发布表单
const publishForm = reactive({
  changeLog: ''
})
const publishLoading = ref(false)

// 监听 dictionary 变化，更新表单
watch(
  () => props.dictionary,
  (newVal) => {
    if (newVal) {
      settingsForm.name = newVal.name
      settingsForm.description = newVal.description || ''
    }
  },
  { immediate: true }
)

// 更新设置
async function handleUpdateSettings() {
  updateLoading.value = true
  try {
    await dictionaryApi.update(props.dictionary!.code, {
      name: settingsForm.name,
      description: settingsForm.description
    })
    ElMessage.success('设置已保存')
    emit('updated')
  } catch (error) {
    console.error('Failed to update settings:', error)
    ElMessage.error('保存失败')
  } finally {
    updateLoading.value = false
  }
}

// 发布
async function handlePublish() {
  if (!publishForm.changeLog.trim()) {
    ElMessage.warning('请输入变更说明')
    return
  }

  try {
    await ElMessageBox.confirm(
      '确定要发布新版本吗？发布后当前条目数据将生成快照。',
      '确认发布',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )

    publishLoading.value = true
    await dictionaryApi.publish(props.dictionary!.code, publishForm.changeLog)
    ElMessage.success('发布成功')
    publishForm.changeLog = ''
    emit('published')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to publish:', error)
      ElMessage.error('发布失败')
    }
  } finally {
    publishLoading.value = false
  }
}

// 废弃
async function handleDeprecate() {
  try {
    await ElMessageBox.confirm(
      '确定要废弃此字典吗？废弃后将不能继续使用。',
      '确认废弃',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await dictionaryApi.update(props.dictionary!.code, { status: 'DEPRECATED' })
    ElMessage.success('字典已废弃')
    emit('updated')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to deprecate:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 删除
async function handleDelete() {
  try {
    await ElMessageBox.confirm(
      `确定要删除字典"${props.dictionary?.name}"吗？此操作将同时删除所有条目数据，且不可恢复！`,
      '确认删除',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error',
        confirmButtonClass: 'el-button--danger'
      }
    )

    await dictionaryApi.delete(props.dictionary!.code)
    ElMessage.success('字典已删除')
    emit('deleted')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete:', error)
      ElMessage.error('删除失败')
    }
  }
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
</script>

<style scoped lang="scss">
.dictionary-settings {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.settings-card {
  height: 100%;
}

.action-section {
  .action-info {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;
    color: var(--color-text-secondary);

    .version {
      margin-left: auto;
      background: var(--color-bg-secondary);
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
    }
  }

  .publish-form {
    margin-top: 16px;
  }
}

.danger-card {
  border-color: var(--color-danger-light-5);

  .danger-header {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-danger);
  }
}

.danger-content {
  .danger-item {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .danger-info {
      h4 {
        margin: 0 0 4px 0;
        font-size: 14px;
        color: var(--color-text-primary);
      }

      p {
        margin: 0;
        font-size: 12px;
        color: var(--color-text-secondary);
      }
    }
  }
}
</style>
