<template>
  <el-dropdown @command="handleLanguageChange" trigger="click">
    <span class="language-switcher">
      <el-icon><Location /></el-icon>
      <span class="language-text">{{ currentLanguageLabel }}</span>
    </span>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item
          v-for="lang in supportLanguages"
          :key="lang.value"
          :command="lang.value"
          :class="{ 'is-active': lang.value === currentLocale }"
        >
          {{ lang.label }}
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { supportLanguages, setLanguage } from '@/locales'
import { Location } from '@element-plus/icons-vue'

const { locale } = useI18n()

const currentLocale = computed(() => locale.value)

const currentLanguageLabel = computed(() => {
  const lang = supportLanguages.find(l => l.value === currentLocale.value)
  return lang?.label || 'Language'
})

function handleLanguageChange(lang: string) {
  setLanguage(lang)
  ElMessage.success(lang === 'zh-CN' ? '语言已切换为中文' : 'Language switched to English')
}
</script>

<style scoped>
.language-switcher {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
  color: #606266;
}

.language-switcher:hover {
  background-color: #f5f7fa;
}

.language-text {
  font-size: 14px;
}

.is-active {
  color: #409eff;
  font-weight: 500;
}
</style>
