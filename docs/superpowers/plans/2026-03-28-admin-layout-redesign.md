# Web管理后台布局改进实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 优化Web管理后台布局，减少侧边栏宽度、Header高度，整合Tab栏，添加6种侧边栏主题色切换

**Architecture:** 修改现有Layout.vue组件结构，扩展theme store支持侧边栏主题，创建ThemeSelector组件

**Tech Stack:** Vue 3, TypeScript, Pinia, SCSS, Element Plus

---

## 文件变更清单

| 文件 | 操作 | 说明 |
|------|------|------|
| `src/stores/theme.ts` | 修改 | 添加侧边栏主题色支持 |
| `src/components/SidebarThemeSelector.vue` | 创建 | 侧边栏主题选择器组件 |
| `src/views/Layout.vue` | 修改 | 调整布局尺寸，整合Tab栏，添加主题切换按钮 |
| `src/styles/variables.scss` | 修改 | 更新布局变量 |
| `src/locales/zh-CN.ts` | 修改 | 添加国际化文本 |
| `src/locales/en-US.ts` | 修改 | 添加国际化文本 |

---

## Task 1: 扩展theme store支持侧边栏主题

**Files:**
- Modify: `src/stores/theme.ts`

- [ ] **Step 1: 添加侧边栏主题类型和配置**

在 `src/stores/theme.ts` 中添加侧边栏主题相关代码：

```typescript
// 在文件顶部添加侧边栏主题类型
export type SidebarTheme = 'dark' | 'light' | 'teal' | 'blue' | 'purple' | 'orange'

// 侧边栏主题配置
export const SIDEBAR_THEMES: Record<SidebarTheme, {
  label: string
  labelEn: string
  primary: string
  secondary: string
}> = {
  dark: {
    label: '深色',
    labelEn: 'Dark',
    primary: '#1e293b',
    secondary: '#0f172a'
  },
  light: {
    label: '浅色',
    labelEn: 'Light',
    primary: '#ffffff',
    secondary: '#f8fafc'
  },
  teal: {
    label: '青绿',
    labelEn: 'Teal',
    primary: '#0d9488',
    secondary: '#0f766e'
  },
  blue: {
    label: '蓝色',
    labelEn: 'Blue',
    primary: '#2563eb',
    secondary: '#1d4ed8'
  },
  purple: {
    label: '紫色',
    labelEn: 'Purple',
    primary: '#7c3aed',
    secondary: '#6d28d9'
  },
  orange: {
    label: '橙色',
    labelEn: 'Orange',
    primary: '#ea580c',
    secondary: '#c2410c'
  }
}
```

- [ ] **Step 2: 在store中添加sidebarTheme状态和方法**

在 `useThemeStore` 函数内部添加：

```typescript
// 在 mode ref 之后添加
const sidebarTheme = ref<SidebarTheme>(
  (localStorage.getItem('sidebar-theme') as SidebarTheme) || 'teal'
)

// 在 applyTheme 函数之后添加
const applySidebarTheme = () => {
  const root = document.documentElement
  const theme = SIDEBAR_THEMES[sidebarTheme.value]
  const isLight = sidebarTheme.value === 'light'

  // 设置侧边栏背景
  if (isLight) {
    root.style.setProperty('--sidebar-bg', theme.primary)
    root.style.setProperty('--sidebar-text', '#1e293b')
    root.style.setProperty('--sidebar-text-muted', '#64748b')
    root.style.setProperty('--sidebar-item-hover', '#f1f5f9')
    root.style.setProperty('--sidebar-border', '#e2e8f0')
    root.style.setProperty('--sidebar-scrollbar-thumb', 'rgba(0, 0, 0, 0.2)')
    root.style.setProperty('--sidebar-scrollbar-thumb-hover', 'rgba(0, 0, 0, 0.3)')
  } else {
    root.style.setProperty('--sidebar-bg', `linear-gradient(180deg, ${theme.primary} 0%, ${theme.secondary} 100%)`)
    root.style.setProperty('--sidebar-text', 'rgba(255, 255, 255, 0.9)')
    root.style.setProperty('--sidebar-text-muted', 'rgba(255, 255, 255, 0.6)')
    root.style.setProperty('--sidebar-item-hover', 'rgba(255, 255, 255, 0.1)')
    root.style.setProperty('--sidebar-border', 'rgba(255, 255, 255, 0.1)')
    root.style.setProperty('--sidebar-scrollbar-thumb', 'rgba(255, 255, 255, 0.2)')
    root.style.setProperty('--sidebar-scrollbar-thumb-hover', 'rgba(255, 255, 255, 0.3)')
  }

  root.setAttribute('data-sidebar-theme', sidebarTheme.value)
}

const setSidebarTheme = (theme: SidebarTheme) => {
  sidebarTheme.value = theme
  localStorage.setItem('sidebar-theme', theme)
  applySidebarTheme()
}
```

- [ ] **Step 3: 更新init函数和return**

修改 `init` 函数：

```typescript
const init = () => {
  // 监听系统主题变化
  const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
  mediaQuery.addEventListener('change', () => {
    if (mode.value === 'auto') {
      updateCurrentTheme()
    }
  })

  // 应用初始主题
  updateCurrentTheme()
  // 应用侧边栏主题
  applySidebarTheme()
}
```

更新 return：

```typescript
return {
  mode,
  currentTheme,
  colors,
  setTheme,
  toggleTheme,
  init,
  // 新增
  sidebarTheme,
  setSidebarTheme,
  SIDEBAR_THEMES
}
```

- [ ] **Step 4: 验证store修改**

运行类型检查确保没有错误：

```bash
cd frontend/web-admin && npm run type-check
```

Expected: 无类型错误

- [ ] **Step 5: 提交store修改**

```bash
git add frontend/web-admin/src/stores/theme.ts
git commit -m "feat(theme): add sidebar theme support with 6 preset colors

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 2: 创建SidebarThemeSelector组件

**Files:**
- Create: `src/components/SidebarThemeSelector.vue`

- [ ] **Step 1: 创建组件文件**

```vue
<template>
  <el-dropdown trigger="click" @command="handleThemeChange">
    <button class="sidebar-theme-btn" :title="$t('common.sidebarTheme')">
      <el-icon><Brush /></el-icon>
    </button>
    <template #dropdown>
      <el-dropdown-menu class="sidebar-theme-menu">
        <el-dropdown-item
          v-for="(config, key) in SIDEBAR_THEMES"
          :key="key"
          :command="key"
          :class="{ active: sidebarTheme === key }"
        >
          <span
            class="theme-color-dot"
            :style="{
              background: key === 'light'
                ? '#ffffff'
                : `linear-gradient(135deg, ${config.primary} 0%, ${config.secondary} 100%)`,
              border: key === 'light' ? '1px solid #e2e8f0' : 'none'
            }"
          ></span>
          <span class="theme-label">{{ $t(`sidebarTheme.${key}`) }}</span>
          <el-icon v-if="sidebarTheme === key" class="check-icon"><Check /></el-icon>
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup lang="ts">
import { Brush, Check } from '@element-plus/icons-vue'
import { useThemeStore, SIDEBAR_THEMES, type SidebarTheme } from '@/stores/theme'
import { computed } from 'vue'

const themeStore = useThemeStore()
const sidebarTheme = computed(() => themeStore.sidebarTheme)

const handleThemeChange = (theme: SidebarTheme) => {
  themeStore.setSidebarTheme(theme)
}
</script>

<style scoped>
.sidebar-theme-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-secondary);
  transition: all 0.2s;
}

.sidebar-theme-btn:hover {
  background: var(--hover-overlay);
  color: var(--color-primary);
}

.theme-color-dot {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  margin-right: 10px;
  flex-shrink: 0;
}

.theme-label {
  flex: 1;
}

.check-icon {
  color: var(--color-primary);
  margin-left: 8px;
}
</style>

<style>
.sidebar-theme-menu .el-dropdown-menu__item {
  display: flex;
  align-items: center;
  padding: 10px 16px;
}

.sidebar-theme-menu .el-dropdown-menu__item.active {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}
</style>
```

- [ ] **Step 2: 验证组件创建**

确保文件创建成功：

```bash
ls -la frontend/web-admin/src/components/SidebarThemeSelector.vue
```

Expected: 文件存在

- [ ] **Step 3: 提交组件**

```bash
git add frontend/web-admin/src/components/SidebarThemeSelector.vue
git commit -m "feat: add SidebarThemeSelector component

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 3: 更新国际化文件

**Files:**
- Modify: `src/locales/zh-CN.ts`
- Modify: `src/locales/en-US.ts`

- [ ] **Step 1: 添加中文翻译**

在 `zh-CN.ts` 的 `common` 对象中添加：

```typescript
sidebarTheme: '侧边栏主题'
```

在文件末尾（或合适位置）添加：

```typescript
sidebarTheme: {
  dark: '深色',
  light: '浅色',
  teal: '青绿',
  blue: '蓝色',
  purple: '紫色',
  orange: '橙色'
}
```

- [ ] **Step 2: 添加英文翻译**

在 `en-US.ts` 的 `common` 对象中添加：

```typescript
sidebarTheme: 'Sidebar Theme'
```

在文件末尾（或合适位置）添加：

```typescript
sidebarTheme: {
  dark: 'Dark',
  light: 'Light',
  teal: 'Teal',
  blue: 'Blue',
  purple: 'Purple',
  orange: 'Orange'
}
```

- [ ] **Step 3: 提交国际化修改**

```bash
git add frontend/web-admin/src/locales/
git commit -m "feat(i18n): add sidebar theme translations

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 4: 修改Layout.vue布局结构

**Files:**
- Modify: `src/views/Layout.vue`

- [ ] **Step 1: 导入SidebarThemeSelector组件**

在 `<script setup>` 部分的导入区域添加：

```typescript
import SidebarThemeSelector from '@/components/SidebarThemeSelector.vue'
```

- [ ] **Step 2: 修改侧边栏宽度**

在 `<style scoped lang="scss">` 部分找到 `.sidebar` 类，修改宽度：

```scss
.sidebar {
  width: 180px;  // 从 260px 改为 180px
  // ... 其他样式保持不变
}
```

- [ ] **Step 3: 修改Header高度和结构**

在 `<style scoped lang="scss">` 部分找到 `.app-header` 类，修改高度：

```scss
.app-header {
  height: 44px;  // 从 56px 改为 44px
  // ... 其他样式保持不变
}
```

- [ ] **Step 4: 将Tab栏整合到Header中**

修改模板部分，将 `.tabs-container` 移入 `.app-header`：

```vue
<header class="app-header">
  <div class="header-left">
    <button class="mobile-menu-btn" @click="sidebarCollapsed = !sidebarCollapsed">
      <el-icon :size="20"><Menu /></el-icon>
    </button>
    <div class="breadcrumb">
      <el-icon class="breadcrumb-icon"><Location /></el-icon>
      <span>{{ $t(pageTitle) }}</span>
    </div>
  </div>

  <!-- Tab页签区域整合到Header -->
  <div class="header-tabs">
    <div class="tabs-wrapper">
      <div
        v-for="tab in tabsStore.tabs"
        :key="tab.path"
        class="tab-item"
        :class="{ active: tab.path === tabsStore.activeTabPath }"
        @click="handleTabClick(tab)"
        @contextmenu.prevent="showContextMenu($event, tab)"
      >
        <el-icon v-if="tab.icon" class="tab-icon"><component :is="tab.icon" /></el-icon>
        <span class="tab-title">{{ $t(tab.title) }}</span>
        <button
          v-if="tab.closable"
          class="tab-close"
          @click.stop="handleTabClose(tab)"
        >
          <el-icon><Close /></el-icon>
        </button>
      </div>
    </div>
    <el-dropdown trigger="click" @command="handleTabsCommand" class="tabs-dropdown">
      <button class="tabs-more-btn">
        <el-icon><ArrowDown /></el-icon>
      </button>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item command="refresh">
            <el-icon><Refresh /></el-icon>
            {{ $t('tabs.refresh') }}
          </el-dropdown-item>
          <el-dropdown-item command="closeOther">
            <el-icon><Close /></el-icon>
            {{ $t('tabs.closeOther') }}
          </el-dropdown-item>
          <el-dropdown-item command="closeRight">
            <el-icon><DArrowRight /></el-icon>
            {{ $t('tabs.closeRight') }}
          </el-dropdown-item>
          <el-dropdown-item divided command="closeAll">
            <el-icon><CircleClose /></el-icon>
            {{ $t('tabs.closeAll') }}
          </el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </div>

  <div class="header-right">
    <SidebarThemeSelector />
    <ThemeToggle />
    <LanguageSwitcher />
    <el-dropdown trigger="click" @command="handleUserCommand">
      <!-- 用户下拉菜单保持不变 -->
    </el-dropdown>
  </div>
</header>
```

- [ ] **Step 5: 删除独立的tabs-container**

删除原来独立的 `<div class="tabs-container">...</div>` 块

- [ ] **Step 6: 添加Header内的Tab样式**

在 `<style scoped lang="scss">` 部分添加：

```scss
.header-tabs {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 16px;
  overflow: hidden;

  .tabs-wrapper {
    display: flex;
    align-items: center;
    gap: 4px;
    flex: 1;
    overflow-x: auto;
    padding: 4px 0;

    &::-webkit-scrollbar {
      height: 4px;
    }

    &::-webkit-scrollbar-thumb {
      background: var(--color-border-light);
      border-radius: 2px;
    }
  }

  .tab-item {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 3px 8px;
    background: var(--color-bg-secondary);
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s;
    white-space: nowrap;
    height: 26px;
    color: var(--color-text-secondary);
    font-size: 13px;

    &:hover {
      background: var(--color-bg-tertiary);
    }

    &.active {
      background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
      color: #fff;
      box-shadow: 0 2px 6px rgba(14, 165, 233, 0.25);
    }
  }

  .tab-icon {
    font-size: 12px;
  }

  .tab-title {
    font-size: 12px;
    font-weight: 500;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .tab-close {
    width: 14px;
    height: 14px;
    border: none;
    background: transparent;
    border-radius: 3px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    color: inherit;
    opacity: 0.6;
    transition: all 0.2s;

    &:hover {
      opacity: 1;
      background: var(--hover-overlay);
    }
  }

  .tab-item.active .tab-close:hover {
    background: rgba(255, 255, 255, 0.2);
  }

  .tabs-dropdown {
    flex-shrink: 0;
  }

  .tabs-more-btn {
    width: 24px;
    height: 24px;
    border: none;
    background: transparent;
    border-radius: 6px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--color-text-secondary);
    transition: all 0.2s;

    &:hover {
      background: var(--color-bg-secondary);
      color: var(--color-text-primary);
    }
  }
}

// 移动端隐藏header-tabs
@media (max-width: 768px) {
  .header-tabs {
    display: none;
  }
}
```

- [ ] **Step 7: 删除原有独立的tabs-container样式**

删除或注释掉原有的 `.tabs-container`, `.tabs-wrapper`, `.tab-item` 等独立样式

- [ ] **Step 8: 验证布局修改**

启动开发服务器验证：

```bash
cd frontend/web-admin && npm run dev
```

Expected: 页面正常显示，侧边栏宽度180px，Header高度44px，Tab在Header内

- [ ] **Step 9: 提交布局修改**

```bash
git add frontend/web-admin/src/views/Layout.vue
git commit -m "feat(layout): optimize layout dimensions and integrate tabs into header

- Reduce sidebar width from 260px to 180px
- Reduce header height from 56px to 44px
- Integrate tab bar into header to save vertical space

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 5: 更新SCSS变量

**Files:**
- Modify: `src/styles/variables.scss`

- [ ] **Step 1: 更新布局变量**

修改 `variables.scss` 中的变量值：

```scss
// Header & Navigation (Compact - with Tabs)
$header-height: 44px;  // 从 56px 改为 44px
$header-height-compact: 40px;  // 从 52px 改为 40px
$tab-height: 26px;  // 从 32px 改为 26px
$tab-padding: 4px;
$header-padding: 16px;  // 从 20px 改为 16px

// Sidebar
$sidebar-width: 180px;  // 从 260px 改为 180px
$sidebar-width-collapsed: 56px;
$sidebar-padding: 12px;
```

- [ ] **Step 2: 提交变量修改**

```bash
git add frontend/web-admin/src/styles/variables.scss
git commit -m "style: update layout variables for optimized dimensions

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Task 6: 最终测试和验证

- [ ] **Step 1: 运行类型检查**

```bash
cd frontend/web-admin && npm run type-check
```

Expected: 无类型错误

- [ ] **Step 2: 运行构建**

```bash
cd frontend/web-admin && npm run build
```

Expected: 构建成功

- [ ] **Step 3: 功能验证清单**

手动验证以下功能：
- [ ] 侧边栏展开宽度为180px
- [ ] 侧边栏收起宽度为56px
- [ ] Header高度为44px
- [ ] Tab页签整合到Header内
- [ ] 主题切换器正常工作
- [ ] 6种主题色均可正常切换（深色、浅色、青绿、蓝色、紫色、橙色）
- [ ] 主题选择保存到localStorage
- [ ] 页面刷新后主题状态保持
- [ ] Tab页签功能正常（关闭、刷新、右键菜单）
- [ ] 响应式布局正常（移动端隐藏Tab栏）

- [ ] **Step 4: 最终提交**

```bash
git add -A
git commit -m "feat(layout): complete admin layout optimization

- Sidebar width: 260px → 180px (saves 80px horizontal space)
- Header height: 56px → 44px (saves 12px vertical space)
- Tab bar integrated into header (saves 32px vertical space)
- 6 preset sidebar themes: dark, light, teal, blue, purple, orange
- Theme selector in header for quick switching

Total vertical space saved: 44px

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## 验收标准

| 标准 | 验证方法 |
|------|----------|
| 侧边栏展开宽度180px | 浏览器开发者工具测量 |
| 侧边栏收起宽度56px | 点击折叠按钮后测量 |
| Header高度44px | 浏览器开发者工具测量 |
| Tab在Header内显示 | 视觉确认 |
| 6种主题色可切换 | 点击主题选择器测试每种颜色 |
| 主题状态持久化 | 刷新页面后验证主题保持 |
| 现有功能无回归 | 测试Tab关闭、右键菜单等功能 |
