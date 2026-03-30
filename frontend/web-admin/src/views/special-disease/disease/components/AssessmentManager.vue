<template>
  <div class="assessment-manager">
    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        新增评估
      </el-button>
      <el-button @click="loadAssessments">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <!-- 评估时间线 -->
    <el-card shadow="never" class="timeline-card">
      <template #header>
        <div class="card-header">
          <span>评估记录</span>
          <el-tag type="info" size="small">共 {{ assessments.length }} 条</el-tag>
        </div>
      </template>

      <AssessmentTimeline :assessments="assessments" />

      <el-empty v-if="!assessments.length && !loading" description="暂无评估记录，点击上方按钮新增" />
    </el-card>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 新增评估对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      title="新增评估"
      width="560px"
      destroy-on-close
    >
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="患者记录" required>
          <el-select
            v-model="createForm.recordId"
            placeholder="选择患者记录"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="record in patientRecords"
              :key="record.id"
              :label="`${record.patientName || '患者' + record.patientId} (${record.patientNo || ''})`"
              :value="record.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="评估类型">
          <el-select v-model="createForm.assessmentType" placeholder="选择评估类型" style="width: 100%">
            <el-option
              v-for="tmpl in diseaseConfig.assessmentTemplates"
              :key="tmpl.code"
              :label="tmpl.name"
              :value="tmpl.name"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="评估日期">
          <el-date-picker
            v-model="createForm.assessmentDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="评估评分">
          <el-input-number v-model="createForm.totalScore" :min="0" :max="100" style="width: 100%" />
        </el-form-item>

        <el-form-item label="风险等级">
          <el-select v-model="createForm.riskLevel" style="width: 100%">
            <el-option label="低风险" value="low" />
            <el-option label="中风险" value="medium" />
            <el-option label="高风险" value="high" />
          </el-select>
        </el-form-item>

        <el-form-item label="建议">
          <el-input v-model="createForm.recommendations" type="textarea" :rows="3" placeholder="输入评估建议" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateAssessment" :loading="submitting">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import {
  specialDiseaseApi,
  specialDiseaseAssessmentApi,
  type SpecialDiseaseRecord,
  type SpecialDiseaseAssessment,
} from '@/api/special-disease'
import type { DiseaseConfig } from '../../composables/diseaseConfigs'
import AssessmentTimeline from '../../components/AssessmentTimeline.vue'

const props = defineProps<{
  diseaseCode: string
  diseaseConfig: DiseaseConfig
}>()

const loading = ref(false)
const submitting = ref(false)
const showCreateDialog = ref(false)
const assessments = ref<SpecialDiseaseAssessment[]>([])
const patientRecords = ref<SpecialDiseaseRecord[]>([])

const createForm = reactive({
  recordId: undefined as number | undefined,
  assessmentType: '',
  assessmentDate: new Date().toISOString().slice(0, 10),
  totalScore: 0,
  riskLevel: 'low',
  recommendations: '',
})

async function loadPatientRecords() {
  try {
    const res = await specialDiseaseApi.getRecords({ diseaseCode: props.diseaseCode, size: 100 })
    const data = res.data as any
    patientRecords.value = data?.data || data?.records || data || []
  } catch {
    patientRecords.value = []
  }
}

async function loadAssessments() {
  loading.value = true
  try {
    // 从所有患者记录中收集评估
    const allAssessments: SpecialDiseaseAssessment[] = []

    for (const record of patientRecords.value.slice(0, 20)) {
      try {
        const res = await specialDiseaseAssessmentApi.getAssessments(record.id, { size: 50 })
        const data = res.data as any
        const items: SpecialDiseaseAssessment[] = data?.data || data?.records || data || []
        allAssessments.push(...items)
      } catch {
        // skip
      }
    }

    // 按评估日期降序排序
    assessments.value = allAssessments.sort(
      (a, b) => new Date(b.assessmentDate).getTime() - new Date(a.assessmentDate).getTime()
    )
  } catch (error) {
    console.error('[AssessmentManager] loadAssessments failed:', error)
  } finally {
    loading.value = false
  }
}

async function handleCreateAssessment() {
  if (!createForm.recordId) {
    ElMessage.warning('请选择患者记录')
    return
  }
  submitting.value = true
  try {
    await specialDiseaseAssessmentApi.createAssessment(createForm.recordId, {
      assessmentType: createForm.assessmentType,
      assessmentDate: createForm.assessmentDate,
      totalScore: createForm.totalScore,
      riskLevel: createForm.riskLevel,
      recommendations: createForm.recommendations,
    })
    ElMessage.success('评估创建成功')
    showCreateDialog.value = false
    // 重置表单
    createForm.recordId = undefined
    createForm.assessmentType = ''
    createForm.totalScore = 0
    createForm.riskLevel = 'low'
    createForm.recommendations = ''
    // 刷新
    loadAssessments()
  } catch (error) {
    console.error('[AssessmentManager] createAssessment failed:', error)
    ElMessage.error('创建评估失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadPatientRecords()
  loadAssessments()
})
</script>

<style scoped lang="scss">
.assessment-manager {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.action-bar {
  display: flex;
  gap: 10px;
}

.timeline-card {
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
    color: var(--color-text-primary);
  }
}

.loading-wrapper {
  padding: 20px 0;
}
</style>
