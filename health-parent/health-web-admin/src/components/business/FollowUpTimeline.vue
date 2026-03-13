<template>
  <div class="follow-up-timeline">
    <el-timeline>
      <el-timeline-item
        v-for="record in records"
        :key="record.id"
        :timestamp="record.followUpDate"
        :type="getTimelineType(record.status)"
        placement="top"
      >
        <div class="follow-up-card">
          <div class="follow-up-header">
            <span class="follow-up-type">{{ record.followUpType }}</span>
            <el-tag :type="getStatusTagType(record.status)" size="small">
              {{ getStatusText(record.status) }}
            </el-tag>
          </div>
          <div v-if="record.content" class="follow-up-content">
            {{ record.content }}
          </div>
          <div class="follow-up-meta">
            <span v-if="record.healthStatus">健康状态: {{ record.healthStatus }}</span>
            <span v-if="record.followUpBy">随访人: {{ record.followUpBy }}</span>
          </div>
          <div v-if="record.nextFollowUpDate" class="follow-up-next">
            下次随访: {{ record.nextFollowUpDate }}
          </div>
        </div>
      </el-timeline-item>
    </el-timeline>
    <el-empty v-if="!records.length" description="暂无随访记录" />
  </div>
</template>

<script setup lang="ts">
interface FollowUpRecord {
  id: number
  followUpDate: string
  followUpType: string
  status: string
  content?: string
  healthStatus?: string
  followUpBy?: string
  nextFollowUpDate?: string
}

defineProps<{
  records: FollowUpRecord[]
}>()

const getTimelineType = (status: string) => {
  if (status === 'completed') return 'success'
  if (status === 'pending') return 'warning'
  return 'primary'
}

const getStatusTagType = (status: string) => {
  if (status === 'completed') return 'success'
  if (status === 'pending') return 'warning'
  if (status === 'cancelled') return 'info'
  return 'primary'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    completed: '已完成',
    pending: '待执行',
    in_progress: '进行中',
    cancelled: '已取消'
  }
  return map[status] || status
}
</script>

<style scoped>
.follow-up-timeline {
  padding: 16px;
}

.follow-up-card {
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.follow-up-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.follow-up-type {
  font-weight: 500;
  color: #303133;
}

.follow-up-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 8px;
}

.follow-up-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  gap: 16px;
}

.follow-up-next {
  font-size: 12px;
  color: #409eff;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed #ebeef5;
}
</style>
