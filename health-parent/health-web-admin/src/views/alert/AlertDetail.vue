<template>
  <div class="alert-detail">
    <el-page-header @back="goBack" :content="$t('navigation.alertDetail')" />
    <el-divider />
    <el-card>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="预警ID">{{ route.params.id }}</el-descriptions-item>
        <el-descriptions-item label="预警类型">血压异常</el-descriptions-item>
        <el-descriptions-item label="预警级别">
          <el-tag type="danger">高危</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="warning">待处理</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警时间">2024-01-15 14:30:00</el-descriptions-item>
        <el-descriptions-item label="患者姓名">张三</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

function goBack() {
  router.back()
}
</script>

<style lang="scss" scoped>
.alert-detail {
  padding: 20px;
}
</style>
