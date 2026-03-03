<template>
  <h-card class="alert-card" :class="[`alert-card--${level}`, { 'is-clickable': clickable }]" @click="handleClick">
    <div class="alert-card__header">
      <div class="alert-card__level">
        <el-icon><component :is="levelIcon" /></el-icon>
        <span>{{ levelText }}</span>
      </div>
      <div class="alert-card__time">{{ alert.createdAt }}</div>
    </div>
    <div class="alert-card__body">
      <div class="alert-card__title">{{ alert.alertType }}</div>
      <div class="alert-card__value">{{ alert.alertValue }}</div>
      <div class="alert-card__patient">
        <el-icon><User /></el-icon>
        <span>{{ alert.patientName }}</span>
        <span class="patient-id">({{ alert.patientId }})</span>
      </div>
    </div>
    <div v-if="showAction" class="alert-card__footer">
      <el-button size="small" @click.stop="handleView">查看</el-button>
      <el-button v-if="alert.status === 'pending'" size="small" type="primary" @click.stop="handleProcess">
        处理
      </el-button>
    </div>
  </h-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import HCard from '@/components/common/HCard.vue'
import { User, Warning, InfoFilled, CircleClose } from '@element-plus/icons-vue'

interface Alert {
  alertId: string
  patientId: string
  patientName: string
  alertType: string
  level: string
  alertValue: string
  status: string
  createdAt: string
}

interface Props {
  alert: Alert
  clickable?: boolean
  showAction?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  clickable: true,
  showAction: true
})

const emit = defineEmits<{
  click: [alert: Alert]
  view: [alert: Alert]
  process: [alert: Alert]
}>()

const levelIcon = computed(() => {
  const iconMap: Record<string, any> = {
    critical: CircleClose,
    high: Warning,
    medium: InfoFilled,
    low: InfoFilled
  }
  return iconMap[props.alert.level] || Warning
})

const levelText = computed(() => {
  const textMap: Record<string, string> = {
    critical: '严重',
    high: '高级',
    medium: '中级',
    low: '低级'
  }
  return textMap[props.alert.level] || props.alert.level
})

function handleClick() {
  if (props.clickable) {
    emit('click', props.alert)
  }
}

function handleView() {
  emit('view', props.alert)
}

function handleProcess() {
  emit('process', props.alert)
}
</script>

<style lang="scss" scoped>
.alert-card {
  transition: all 0.3s;

  &.is-clickable {
    cursor: pointer;

    &:hover {
      transform: translateY(-2px);
      box-shadow: $box-shadow-light;
    }
  }

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }

  &__level {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    font-weight: 500;
  }

  &--critical {
    border-left: 4px solid $danger-color;
    .alert-card__level {
      color: $danger-color;
    }
  }

  &--high {
    border-left: 4px solid $warning-color;
    .alert-card__level {
      color: $warning-color;
    }
  }

  &--medium {
    border-left: 4px solid $primary-color;
    .alert-card__level {
      color: $primary-color;
    }
  }

  &--low {
    border-left: 4px solid $info-color;
    .alert-card__level {
      color: $info-color;
    }
  }

  &__time {
    font-size: 12px;
    color: $text-secondary;
  }

  &__body {
    margin-bottom: 12px;
  }

  &__title {
    font-size: 16px;
    font-weight: 500;
    color: $text-primary;
    margin-bottom: 8px;
  }

  &__value {
    font-size: 20px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 8px;
  }

  &__patient {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 14px;
    color: $text-secondary;

    .patient-id {
      color: $text-placeholder;
    }
  }

  &__footer {
    display: flex;
    gap: 8px;
    padding-top: 12px;
    border-top: 1px solid $border-lighter;
  }
}
</style>
