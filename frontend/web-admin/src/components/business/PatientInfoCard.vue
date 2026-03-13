<template>
  <div class="patient-info-card">
    <div class="patient-avatar">
      <el-avatar :size="64" :src="patient.avatar">
        {{ patient.name?.charAt(0) }}
      </el-avatar>
    </div>
    <div class="patient-details">
      <div class="patient-name">
        {{ patient.name }}
        <el-tag :type="genderTagType" size="small">{{ patient.gender }}</el-tag>
        <el-tag v-if="patient.riskLevel" :type="riskTagType" size="small">
          {{ riskLevelText }}
        </el-tag>
      </div>
      <div class="patient-meta">
        <span v-if="patient.patientNo">病历号: {{ patient.patientNo }}</span>
        <span v-if="patient.age">年龄: {{ patient.age }}岁</span>
        <span v-if="patient.phone">电话: {{ patient.phone }}</span>
      </div>
      <div v-if="patient.chronicDiseases?.length" class="patient-chronic">
        <el-tag
          v-for="disease in patient.chronicDiseases"
          :key="disease"
          type="warning"
          size="small"
          class="mr-1"
        >
          {{ disease }}
        </el-tag>
      </div>
    </div>
    <div class="patient-actions">
      <slot name="actions"></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Patient {
  name: string
  gender?: string
  age?: number
  patientNo?: string
  phone?: string
  avatar?: string
  riskLevel?: string
  chronicDiseases?: string[]
}

const props = defineProps<{
  patient: Patient
}>()

const genderTagType = computed(() => {
  return props.patient.gender === '男' ? 'primary' : 'danger'
})

const riskTagType = computed(() => {
  const level = props.patient.riskLevel
  if (level === 'high') return 'danger'
  if (level === 'medium') return 'warning'
  return 'success'
})

const riskLevelText = computed(() => {
  const level = props.patient.riskLevel
  if (level === 'high') return '高风险'
  if (level === 'medium') return '中风险'
  return '低风险'
})
</script>

<style scoped>
.patient-info-card {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.patient-avatar {
  margin-right: 16px;
}

.patient-details {
  flex: 1;
}

.patient-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.patient-meta {
  margin-top: 8px;
  font-size: 14px;
  color: #909399;
  display: flex;
  gap: 16px;
}

.patient-chronic {
  margin-top: 8px;
}

.patient-actions {
  margin-left: 16px;
}

.mr-1 {
  margin-right: 4px;
}
</style>
