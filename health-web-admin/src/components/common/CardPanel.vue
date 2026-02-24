<template>
  <div class="card-panel" :class="{ 'is-clickable': clickable }">
    <div v-if="$slots.header || title" class="card-header">
      <slot name="header">
        <span class="card-title">{{ title }}</span>
        <span v-if="extra" class="card-extra">{{ extra }}</span>
      </slot>
    </div>
    <div class="card-body" :class="{ 'no-padding': noPadding }">
      <slot></slot>
    </div>
    <div v-if="$slots.footer" class="card-footer">
      <slot name="footer"></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title?: string
  extra?: string
  clickable?: boolean
  noPadding?: boolean
}>()
</script>

<style scoped>
.card-panel {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-panel.is-clickable {
  cursor: pointer;
  transition: all 0.3s;
}

.card-panel.is-clickable:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.card-extra {
  font-size: 14px;
  color: #909399;
}

.card-body {
  padding: 20px;
}

.card-body.no-padding {
  padding: 0;
}

.card-footer {
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
  background: #fafafa;
}
</style>
