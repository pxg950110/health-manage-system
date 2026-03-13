<template>
  <el-tag
    :type="tagType"
    :size="size"
    :effect="effect"
    class="status-tag"
  >
    {{ displayText }}
  </el-tag>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  status: string
  size?: 'large' | 'default' | 'small'
  effect?: 'dark' | 'light' | 'plain'
  statusMap?: Record<string, { text?: string; type?: 'success' | 'warning' | 'danger' | 'info' }>
}

const props = withDefaults(defineProps<Props>(), {
  size: 'default',
  effect: 'light'
})

// 默认状态映射
const defaultStatusMap: Record<string, { text: string; type: 'success' | 'warning' | 'danger' | 'info' }> = {
  // 通用状态
  active: { text: '激活', type: 'success' },
  inactive: { text: '未激活', type: 'info' },
  enabled: { text: '启用', type: 'success' },
  disabled: { text: '禁用', type: 'danger' },
  pending: { text: '待处理', type: 'warning' },
  processing: { text: '处理中', type: 'warning' },
  completed: { text: '已完成', type: 'success' },
  failed: { text: '失败', type: 'danger' },
  cancelled: { text: '已取消', type: 'info' },

  // 患者状态
  hospitalized: { text: '住院', type: 'warning' },
  outpatient: { text: '门诊', type: 'info' },
  following: { text: '随访中', type: 'success' },
  discharged: { text: '已出院', type: 'info' },

  // 随访状态
  pending_followup: { text: '待随访', type: 'warning' },
  followed: { text: '已随访', type: 'success' },
  missed: { text: '失访', type: 'danger' },

  // 风险等级
  high_risk: { text: '高危', type: 'danger' },
  medium_risk: { text: '中危', type: 'warning' },
  low_risk: { text: '低危', type: 'success' },

  // 预警状态
  alert_unhandled: { text: '未处理', type: 'danger' },
  alert_handled: { text: '已处理', type: 'success' },
  alert_false_positive: { text: '误报', type: 'info' },

  // 审核状态
  draft: { text: '草稿', type: 'info' },
  submitted: { text: '已提交', type: 'warning' },
  approved: { text: '已通过', type: 'success' },
  rejected: { text: '已拒绝', type: 'danger' }
}

const displayText = computed(() => {
  const customMapping = props.statusMap?.[props.status]
  if (customMapping?.text) {
    return customMapping.text
  }
  return defaultStatusMap[props.status]?.text || props.status
})

const tagType = computed(() => {
  const customMapping = props.statusMap?.[props.status]
  if (customMapping?.type) {
    return customMapping.type
  }
  return defaultStatusMap[props.status]?.type || 'info'
})
</script>

<style scoped>
.status-tag {
  font-weight: 500;
}
</style>
