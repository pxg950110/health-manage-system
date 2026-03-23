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

    <!-- 合并预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="合并预览"
      width="800px"
      destroy-on-close
    >
      <div v-if="previewLoading" class="preview-loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>正在加载预览数据...</span>
      </div>

      <div v-else-if="previewData" class="preview-content">
        <!-- 合并策略选择 -->
        <el-form-item label="合并策略">
          <el-radio-group v-model="mergeStrategy">
            <el-radio label="MASTER_WINS">主记录优先</el-radio>
            <el-radio label="NEWEST_WINS">最新数据优先</el-radio>
            <el-radio label="MOST_COMPLETE">最完整数据优先</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 冲突信息 -->
        <div v-if="previewData.conflicts && previewData.conflicts.length > 0" class="conflicts-section">
          <h4>数据冲突</h4>
          <el-table :data="previewData.conflicts" size="small">
            <el-table-column prop="fieldLabel" label="字段" width="100" />
            <el-table-column label="主记录值" width="200">
              <template #default="{ row }">
                <span class="master-value">{{ row.masterValue || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="被合并值" width="200">
              <template #default="{ row }">
                <span class="merged-value">{{ row.mergedValue || '-' }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 受影响的关联记录 -->
        <div v-if="previewData.affectedRecords && previewData.affectedRecords.length > 0" class="affected-section">
          <h4>受影响的关联记录 (共 {{ previewData.totalAffectedCount }} 条)</h4>
          <el-table :data="previewData.affectedRecords" size="small" max-height="300">
            <el-table-column prop="recordTypeName" label="类型" width="100" />
            <el-table-column prop="recordSummary" label="摘要" />
            <el-table-column prop="recordDate" label="日期" width="160">
              <template #default="{ row }">
                {{ formatDate(row.recordDate) }}
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 合并原因 -->
        <el-form-item label="合并原因" style="margin-top: 20px;">
          <el-input
            v-model="mergeReason"
            type="textarea"
            :rows="2"
            placeholder="请输入合并原因（可选）"
          />
        </el-form-item>
      </div>

      <template #footer>
        <el-button @click="previewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="executeMerge" :loading="mergeExecuting">
          确认合并
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Loading } from '@element-plus/icons-vue'
import patientMergeApi, {
  type DuplicateGroupDTO,
  type DuplicateCheckRequest,
  type MergePreviewDTO,
  type MergeRequest,
  type PatientMatchDTO
} from '@/api/patientMerge'

const detecting = ref(false)
const duplicateGroups = ref<DuplicateGroupDTO[]>([])
const activeGroups = ref<string[]>([])
const selectedPatients = ref<Map<string, PatientMatchDTO[]>>(new Map())

const detectForm = reactive<DuplicateCheckRequest>({
  threshold: 0.8,
  matchFields: ['idCard', 'phone', 'name'],
  mode: 'auto'
})

// 合并预览相关
const previewDialogVisible = ref(false)
const previewLoading = ref(false)
const previewData = ref<MergePreviewDTO | null>(null)
const mergeExecuting = ref(false)
const mergeStrategy = ref<'MASTER_WINS' | 'NEWEST_WINS' | 'MOST_COMPLETE'>('MASTER_WINS')
const mergeReason = ref('')

// 当前预览的患者信息
const currentMasterPatient = ref<PatientMatchDTO | null>(null)
const currentMergedPatients = ref<PatientMatchDTO[]>([])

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

const handleSelectionChange = (group: DuplicateGroupDTO, rows: PatientMatchDTO[]) => {
  selectedPatients.value.set(group.groupId, rows)
}

const previewMerge = async (group: DuplicateGroupDTO, masterPatient: PatientMatchDTO) => {
  // 获取其他患者作为被合并对象
  const mergedPatients = group.patients.filter(p => p.id !== masterPatient.id)

  if (mergedPatients.length === 0) {
    ElMessage.warning('没有可合并的患者')
    return
  }

  currentMasterPatient.value = masterPatient
  currentMergedPatients.value = mergedPatients

  previewDialogVisible.value = true
  previewLoading.value = true
  previewData.value = null
  mergeReason.value = ''
  mergeStrategy.value = 'MASTER_WINS'

  try {
    const request: MergeRequest = {
      masterPatientId: masterPatient.id,
      mergedPatientIds: mergedPatients.map(p => p.id),
      strategy: mergeStrategy.value
    }
    const result = await patientMergeApi.previewMerge(request)
    previewData.value = result.data
  } catch (error: any) {
    ElMessage.error('预览失败: ' + (error.message || '未知错误'))
    previewDialogVisible.value = false
  } finally {
    previewLoading.value = false
  }
}

const executeMerge = async () => {
  if (!currentMasterPatient.value || currentMergedPatients.value.length === 0) {
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要将 ${currentMergedPatients.value.length} 个患者合并到 "${currentMasterPatient.value.name}" 吗？此操作将影响 ${previewData.value?.totalAffectedCount || 0} 条关联记录。`,
      '确认合并',
      { type: 'warning' }
    )

    mergeExecuting.value = true

    const request: MergeRequest = {
      masterPatientId: currentMasterPatient.value.id,
      mergedPatientIds: currentMergedPatients.value.map(p => p.id),
      mergeReason: mergeReason.value,
      strategy: mergeStrategy.value
    }

    await patientMergeApi.executeMerge(request)
    ElMessage.success('合并成功')
    previewDialogVisible.value = false

    // 重新检测
    startDetection()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('合并失败: ' + (error.message || '未知错误'))
    }
  } finally {
    mergeExecuting.value = false
  }
}

const mergeSelected = async (group: DuplicateGroupDTO) => {
  const selected = selectedPatients.value.get(group.groupId) || []
  if (selected.length < 2) {
    ElMessage.warning('请至少选择2个患者进行合并')
    return
  }

  // 第一个选中的作为主记录
  const masterPatient = selected[0]
  const mergedPatients = selected.slice(1)

  // 打开预览对话框
  await previewMerge(
    { ...group, patients: selected },
    masterPatient
  )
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

/* 预览对话框样式 */
.preview-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 40px;
  color: var(--el-text-color-secondary);
}

.preview-content {
  padding: 10px 0;
}

.conflicts-section,
.affected-section {
  margin-bottom: 20px;
}

.conflicts-section h4,
.affected-section h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.master-value {
  color: var(--el-color-primary);
  font-weight: 500;
}

.merged-value {
  color: var(--el-color-warning);
}
</style>
