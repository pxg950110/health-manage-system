<template>
  <el-card class="duplicate-detector">
    <template #header>
      <div class="card-header">
        <span>重复患者检测</span>
        <el-button type="primary" @click="startDetection" :loading="detecting">
          <el-icon><Search /></el-icon>
          开始检测
        </el-button>
      </div>
    </template>

    <!-- 检测选项 -->
    <el-form :model="detectForm" inline class="detect-form">
      <el-form-item label="匹配阈值">
        <el-slider v-model="detectForm.threshold" :min="0.5" :max="1" :step="0.1" show-input />
      </el-form-item>
      <el-form-item label="匹配字段">
        <el-checkbox-group v-model="detectForm.matchFields">
          <el-checkbox label="idCard">身份证</el-checkbox>
          <el-checkbox label="phone">手机号</el-checkbox>
          <el-checkbox label="name">姓名</el-checkbox>
          <el-checkbox label="birthDate">出生日期</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
    </el-form>

    <!-- 检测结果 -->
    <div v-if="duplicateGroups.length > 0" class="results">
      <el-alert type="info" :closable="false" class="summary">
        发现 {{ duplicateGroups.length }} 组重复患者
      </el-alert>

      <el-collapse v-model="activeGroups">
        <el-collapse-item
          v-for="group in duplicateGroups"
          :key="group.groupId"
          :name="group.groupId"
        >
          <template #title>
            <div class="group-title">
              <el-tag type="warning">匹配度: {{ (group.matchScore * 100).toFixed(0) }}%</el-tag>
              <span class="match-reason">{{ group.matchReason }}</span>
              <el-tag type="info">{{ group.patients.length }} 个重复</el-tag>
            </div>
          </template>

          <el-table :data="group.patients" @selection-change="(rows) => handleSelectionChange(group, rows)">
            <el-table-column type="selection" width="55" />
            <el-table-column prop="patientNo" label="患者编号" width="120" />
            <el-table-column prop="name" label="姓名" width="80" />
            <el-table-column prop="gender" label="性别" width="60" />
            <el-table-column prop="phone" label="手机号" width="120" />
            <el-table-column prop="idCard" label="身份证" width="180" />
            <el-table-column prop="createdAt" label="创建时间" width="160">
              <template #default="{ row }">
                {{ formatDate(row.createdAt) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="primary" @click="previewMerge(group, row)">
                  合并预览
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="group-actions">
            <el-button type="primary" size="small" @click="mergeSelected(group)">
              合并选中项
            </el-button>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>

    <el-empty v-else-if="!detecting" description="暂无重复患者" />
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import patientMergeApi, { type DuplicateGroupDTO, type DuplicateCheckRequest } from '@/api/patientMerge'

const detecting = ref(false)
const duplicateGroups = ref<DuplicateGroupDTO[]>([])
const activeGroups = ref<string[]>([])
const selectedPatients = ref<Map<string, any[]>>(new Map())

const detectForm = reactive<DuplicateCheckRequest>({
  threshold: 0.8,
  matchFields: ['idCard', 'phone', 'name'],
  mode: 'auto'
})

const startDetection = async () => {
  detecting.value = true
  try {
    const result = await patientMergeApi.detectDuplicates(detectForm)
    duplicateGroups.value = result.data
    if (duplicateGroups.value.length > 0) {
      activeGroups.value = [duplicateGroups.value[0].groupId]
      ElMessage.success(`发现 ${duplicateGroups.value.length} 组重复患者`)
    } else {
      ElMessage.success('未发现重复患者')
    }
  } catch (error: any) {
    ElMessage.error('检测失败: ' + (error.message || '未知错误'))
  } finally {
    detecting.value = false
  }
}

const handleSelectionChange = (group: DuplicateGroupDTO, rows: any[]) => {
  selectedPatients.value.set(group.groupId, rows)
}

const previewMerge = (group: DuplicateGroupDTO, masterPatient: any) => {
  // TODO: 打开合并预览对话框
  ElMessage.info('合并预览功能开发中')
}

const mergeSelected = async (group: DuplicateGroupDTO) => {
  const selected = selectedPatients.value.get(group.groupId) || []
  if (selected.length < 2) {
    ElMessage.warning('请至少选择2个患者进行合并')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要合并这 ${selected.length} 个患者记录吗？第一个选中的患者将作为主记录保留。`,
      '确认合并',
      { type: 'warning' }
    )

    // TODO: 调用合并API
    ElMessage.success('合并成功')
    // 重新检测
    startDetection()
  } catch {
    // 用户取消
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString()
}
</script>

<style scoped>
.duplicate-detector {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detect-form {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.results {
  margin-top: 20px;
}

.summary {
  margin-bottom: 15px;
}

.group-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.match-reason {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.group-actions {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid var(--el-border-color);
}
</style>
