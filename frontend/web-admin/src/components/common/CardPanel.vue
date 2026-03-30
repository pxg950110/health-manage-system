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
  background: var(--color-bg-elevated);
  border-radius: 12px;
  border: 1px solid #E5E7EB;
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.card-panel.is-clickable {
  cursor: pointer;
  transition: box-shadow var(--transition-base), transform var(--transition-base);
}

.card-panel.is-clickable:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border-light);
}

.card-title {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.card-extra {
  font-size: 14px;
  color: var(--color-text-tertiary);
}

.card-body {
  padding: 20px;
}

.card-body.no-padding {
  padding: 0;
}

.card-footer {
  padding: 12px 20px;
  border-top: 1px solid var(--color-border-light);
  background: var(--color-bg-secondary);
}
</style>
