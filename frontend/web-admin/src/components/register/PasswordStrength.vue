<template>
  <div class="password-strength" v-if="password">
    <div class="strength-bar">
      <div
        class="strength-fill"
        :class="strength.level"
        :style="{ width: strength.percent + '%' }"
      />
    </div>
    <span class="strength-text" :class="strength.level">
      {{ strength.text }}
    </span>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  password: string
}>()

const strength = computed(() => {
  const pwd = props.password
  if (!pwd) return { level: '', text: '', percent: 0 }

  let score = 0
  if (pwd.length >= 8) score += 25
  if (pwd.length >= 12) score += 15
  if (/[a-z]/.test(pwd)) score += 15
  if (/[A-Z]/.test(pwd)) score += 15
  if (/[0-9]/.test(pwd)) score += 15
  if (/[^a-zA-Z0-9]/.test(pwd)) score += 15

  if (score < 40) return { level: 'weak', text: '弱', percent: score }
  if (score < 70) return { level: 'medium', text: '中', percent: score }
  return { level: 'strong', text: '强', percent: Math.min(score, 100) }
})
</script>

<style scoped>
.password-strength {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: -8px 0 16px;
  padding: 0 4px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition: width 0.3s ease, background 0.3s ease;
  border-radius: 2px;
}

.strength-fill.weak {
  background: linear-gradient(90deg, #ef4444, #f87171);
}

.strength-fill.medium {
  background: linear-gradient(90deg, #f59e0b, #fbbf24);
}

.strength-fill.strong {
  background: linear-gradient(90deg, #10b981, #34d399);
}

.strength-text {
  font-size: 12px;
  min-width: 24px;
  text-align: right;
}

.strength-text.weak { color: #ef4444; }
.strength-text.medium { color: #f59e0b; }
.strength-text.strong { color: #10b981; }
</style>
