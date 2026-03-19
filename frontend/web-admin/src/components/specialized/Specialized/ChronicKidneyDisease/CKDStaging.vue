<template>
  <div class="ckd-staging">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>CKD分期评估</span>
          <el-button type="primary" @click="calculateStage">重新评估</el-button>
        </div>
      </template>

      <el-form :model="formData" label-width="120px">
        <el-form-item label="血肌酐">
          <el-input-number v-model="formData.creatinine" :min="0" :max="2000" />
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="formData.age" :min="1" :max="120" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="formData.gender">
            <el-radio label="male">男</el-radio>
            <el-radio label="female">女</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <el-card class="result-card" v-if="result">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="eGFR">{{ result.eGFR }} ml/min/1.73m²</el-descriptions-item>
          <el-descriptions-item label="CKD分期">
            <el-tag :type="getStageType(result.stage)" size="large">
              {{ result.stage }}期
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="肾功能描述" :span="2">{{ result.description }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const formData = ref({
  creatinine: 120,
  age: 60,
  gender: 'male'
})

const result = ref<any>(null)

const calculateStage = () => {
  const { creatinine, age, gender } = formData.value

  // CKD-EPI公式简化计算
  const kappa = gender === 'female' ? 0.7 : 0.9
  const alpha = gender === 'female' ? -0.329 : -0.411
  const minVal = Math.min(creatinine / kappa, 1)
  const maxVal = Math.max(creatinine / kappa, 1)

  const eGFR = 141 * Math.pow(minVal, alpha) * Math.pow(maxVal, -1.209) * Math.pow(0.993, age)

  let stage = 1
  let description = ''

  if (eGFR >= 90) {
    stage = 1
    description = '肾功能正常或升高'
  } else if (eGFR >= 60) {
    stage = 2
    description = '肾功能轻度下降'
  } else if (eGFR >= 45) {
    stage = 3
    description = '肾功能中度下降'
  } else if (eGFR >= 30) {
    stage = 4
    description = '肾功能重度下降'
  } else {
    stage = 5
    description = '肾衰竭'
  }

  result.value = { eGFR: Math.round(eGFR), stage, description }
  ElMessage.success('评估完成')
}

const getStageType = (stage: number) => {
  const map = { 1: 'success', 2: 'info', 3: 'warning', 4: 'danger', 5: 'danger' }
  return map[stage] || 'info'
}
</script>

<style scoped>
.ckd-staging {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.result-card {
  margin-top: 20px;
}
</style>
