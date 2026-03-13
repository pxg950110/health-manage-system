<template>
  <div class="version-history">
    <el-timeline v-if="versions.length > 0">
      <el-timeline-item
        v-for="version in versions"
        :key="version.id"
        :timestamp="version.createdTime"
        placement="top"
      >
        <el-card>
          <div class="version-header">
            <el-tag type="primary">{{ version.version }}</el-tag>
            <span class="version-creator">创建人: {{ version.createdBy }}</span>
          </div>
          <div class="version-content">
            {{ version.changeLog || '无变更日志' }}
          </div>
          <div class="version-actions">
            <el-button link type="primary" @click="handleViewConfig(version)">
              查看配置
            </el-button>
            <el-button link type="primary" @click="handleCompare(version)">
              版本对比
            </el-button>
            <el-button 
              link 
              type="warning" 
              @click="handleRollback(version)"
              v-if="!isCurrentVersion(version.version)"
            >
              回滚到此版本
            </el-button>
          </div>
        </el-card>
      </el-timeline-item>
    </el-timeline>

    <el-empty v-else description="暂无版本历史" />

    <!-- 配置查看对话框 -->
    <el-dialog
      v-model="configDialogVisible"
      title="模型配置"
      width="70%"
    >
      <el-input
        v-model="currentConfig"
        type="textarea"
        :rows="20"
        readonly
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

interface Props {
  modelId: number
}

const props = defineProps<Props>()

const versions = ref<any[]>([])
const configDialogVisible = ref(false)
const currentConfig = ref('')
const currentVersion = ref('1.2.0')

const loadVersions = async () => {
  // TODO: 调用API
  versions.value = [
    {
      id: 1,
      version: '1.2.0',
      changeLog: '新增血氧饱和度字段',
      createdBy: 'admin',
      createdTime: '2026-02-27 18:30:00'
    },
    {
      id: 2,
      version: '1.1.0',
      changeLog: '优化字段校验规则',
      createdBy: 'admin',
      createdTime: '2026-02-26 14:20:00'
    },
    {
      id: 3,
      version: '1.0.0',
      changeLog: '初始版本',
      createdBy: 'system',
      createdTime: '2026-02-20 10:00:00'
    }
  ]
}

const isCurrentVersion = (version: string) => {
  return version === currentVersion.value
}

const handleViewConfig = (version: any) => {
  currentConfig.value = JSON.stringify(
    {
      version: version.version,
      modelName: '健康记录表',
      fields: ['blood_pressure', 'blood_sugar', 'heart_rate']
    },
    null,
    2
  )
  configDialogVisible.value = true
}

const handleCompare = (version: any) => {
  ElMessage.info('版本对比功能开发中')
}

const handleRollback = (version: any) => {
  ElMessageBox.confirm(
    `确定要回滚到版本 ${version.version} 吗？`,
    '确认回滚',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    ElMessage.success('回滚成功')
    loadVersions()
  })
}

onMounted(() => {
  loadVersions()
})
</script>

<style scoped lang="scss">
.version-history {
  .version-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;

    .version-creator {
      color: var(--color-text-tertiary);
      font-size: 14px;
    }
  }

  .version-content {
    color: var(--color-text-secondary);
    margin-bottom: 12px;
  }

  .version-actions {
    display: flex;
    gap: 16px;
  }
}
</style>
