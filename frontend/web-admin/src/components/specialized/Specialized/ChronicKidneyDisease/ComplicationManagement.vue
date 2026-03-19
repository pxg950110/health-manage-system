<template>
  <div class="complication-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>并发症管理</span>
          <el-button type="primary" @click="showAddDialog = true">添加记录</el-button>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover" class="complication-card">
            <template #header>
              <span>贫血管理</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="血红蛋白">{{ anemia.hemoglobin }} g/L</el-descriptions-item>
              <el-descriptions-item label="铁蛋白">{{ anemia.ferritin }} μg/L</el-descriptions-item>
              <el-descriptions-item label="EPO使用">
                <el-tag :type="anemia.epoUsed ? 'success' : 'info'">
                  {{ anemia.epoUsed ? '是' : '否' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card shadow="hover" class="complication-card">
            <template #header>
              <span>骨矿物质代谢</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="血钙">{{ boneMetabolism.calcium }} mmol/L</el-descriptions-item>
              <el-descriptions-item label="血磷">{{ boneMetabolism.phosphorus }} mmol/L</el-descriptions-item>
              <el-descriptions-item label="iPTH">{{ boneMetabolism.ipth }} pg/mL</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card shadow="hover" class="complication-card">
            <template #header>
              <span>电解质紊乱</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="血钾">{{ electrolyte.potassium }} mmol/L</el-descriptions-item>
              <el-descriptions-item label="血钠">{{ electrolyte.sodium }} mmol/L</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="electrolyte.normal ? 'success' : 'warning'">
                  {{ electrolyte.normal ? '正常' : '异常' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card shadow="hover" class="complication-card">
            <template #header>
              <span>心血管并发症</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="左心室肥厚">
                <el-tag :type="cardiovascular.lvh ? 'warning' : 'success'">
                  {{ cardiovascular.lvh ? '是' : '否' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="心力衰竭">
                <el-tag :type="cardiovascular.heartFailure ? 'danger' : 'success'">
                  {{ cardiovascular.heartFailure ? '是' : '否' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const anemia = ref({
  hemoglobin: 105,
  ferritin: 180,
  epoUsed: true
})

const boneMetabolism = ref({
  calcium: 2.35,
  phosphorus: 1.45,
  ipth: 180
})

const electrolyte = ref({
  potassium: 5.2,
  sodium: 138,
  normal: true
})

const cardiovascular = ref({
  lvh: false,
  heartFailure: false
})

const showAddDialog = ref(false)

onMounted(() => {
  // 加载并发症数据
})
</script>

<style scoped>
.complication-management {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.complication-card {
  height: 100%;
}
</style>
