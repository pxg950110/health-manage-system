<template>
  <el-config-provider :locale="elementLocale">
    <router-view />
  </el-config-provider>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import en from 'element-plus/dist/locale/en.mjs'

const { locale } = useI18n()

const elementLocale = computed(() => {
  return locale.value === 'zh-CN' ? zhCn : en
})
</script>

<style>
@import url('https://fonts.googleapis.com/css2?family=DM+Sans:opsz,wght@9..40,300;9..40,400;9..40,500;9..40,600;9..40,700&family=Outfit:wght@400;500;600;700&display=swap');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html {
  font-size: 14px;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

body {
  font-family: 'DM Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  background-color: var(--color-bg-page);
  background-image: var(--bg-gradient, linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%));
  min-height: 100vh;
  color: var(--color-text-primary);
  line-height: 1.6;
  transition: background-color var(--transition-base), color var(--transition-base);
}

[data-theme='dark'] body {
  --bg-gradient: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
}

#app {
  min-height: 100vh;
}

::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: var(--color-bg-secondary);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: var(--color-border-medium);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: var(--color-text-tertiary);
}

::selection {
  background: var(--color-primary);
  color: #fff;
}

a {
  color: var(--color-primary);
  text-decoration: none;
  transition: color 0.2s;
}

a:hover {
  color: var(--color-primary-dark);
}

button {
  font-family: inherit;
}

input, textarea, select {
  font-family: inherit;
}

.el-button--primary {
  --el-button-bg-color: var(--color-primary);
  --el-button-border-color: var(--color-primary);
  --el-button-hover-bg-color: var(--color-primary-light);
  --el-button-hover-border-color: var(--color-primary-light);
  --el-button-active-bg-color: var(--color-primary-dark);
  --el-button-active-border-color: var(--color-primary-dark);
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  border: none;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, var(--color-primary-light) 0%, var(--color-primary) 100%);
}

.el-button--primary:active {
  background: linear-gradient(135deg, var(--color-primary-dark) 0%, var(--color-primary-dark) 100%);
}

.el-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.el-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.el-input__wrapper {
  border-radius: 8px;
  transition: all 0.2s;
}

.el-input__wrapper:focus-within {
  box-shadow: 0 0 0 2px rgba(0, 212, 170, 0.2);
}

.el-select .el-input.is-focus .el-input__wrapper {
  box-shadow: 0 0 0 2px rgba(0, 212, 170, 0.2) !important;
}

/* 搜索表单中的下拉框和输入框宽度统一 */
.el-form--inline .el-form-item .el-input {
  width: 180px;
}

.el-form--inline .el-form-item .el-select {
  width: 160px;
}

/* 日期范围选择器宽度 */
.el-form--inline .el-form-item .el-date-editor--daterange {
  width: 260px;
}

/* 日期选择器宽度 */
.el-form--inline .el-form-item .el-date-editor--date {
  width: 180px;
}

.el-button {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.2s;
}

/* 按钮内图标与文字间距 */
.el-button .el-icon {
  margin-right: 6px;
  margin-left: 0;
}

.el-button .el-icon:last-child,
.el-button .el-icon:only-child {
  margin-right: 0;
}

.el-table {
  border-radius: 12px;
  overflow: hidden;
}

.el-table th.el-table__cell {
  background-color: var(--color-bg-tertiary) !important;
  font-weight: 600;
  color: var(--color-text-primary);
}

.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell {
  background: var(--color-bg-secondary);
}

.el-dialog {
  border-radius: 16px;
  overflow: hidden;
}

.el-dialog__header {
  padding: 20px 24px;
  border-bottom: 1px solid var(--color-border-light);
}

.el-dialog__body {
  padding: 24px;
}

.el-dialog__footer {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border-light);
}

.el-message-box {
  border-radius: 12px;
}

.el-notification {
  border-radius: 10px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.2s cubic-bezier(1, 0.5, 0.8, 1);
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateX(20px);
  opacity: 0;
}
</style>
