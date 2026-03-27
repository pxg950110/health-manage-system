# Web管理后台布局改进设计文档

> 版本：v1.0
> 创建日期：2026-03-28
> 状态：待审核

---

## 1. 概述

### 1.1 背景

当前Web管理后台存在以下问题：
- 侧边栏（260px）占用过多空间，影响内容展示区域
- Header（56px）和Tab栏占用较多垂直空间，页面信息密度低
- 视觉效果需要更现代化

### 1.2 目标

- 优化侧边栏宽度，增加内容展示区域
- 减少Header和Tab栏高度，提升信息密度
- 提供现代化视觉风格，支持多种主题色切换

### 1.3 范围

- `frontend/web-admin/src/views/Layout.vue` - 主布局组件
- `frontend/web-admin/src/styles/` - 样式文件
- `frontend/web-admin/src/stores/` - 状态管理（主题配置）

---

## 2. 设计方案

### 2.1 布局结构

采用**混合型布局**，整体结构如下：

```
┌─────────────────────────────────────────────────────────────┐
│  Header (44px)                                               │
│  ┌─────────┬───────────────────────────────┬──────────────┐ │
│  │ 面包屑   │         Tab页签区域            │ 用户/主题切换 │ │
│  └─────────┴───────────────────────────────┴──────────────┘ │
├────────────┬────────────────────────────────────────────────┤
│            │                                                 │
│  侧边栏     │              主内容区域                          │
│  (180px)   │                                                 │
│            │                                                 │
│  可收起     │                                                 │
│  (56px)    │                                                 │
│            │                                                 │
├────────────┴────────────────────────────────────────────────┤
│  折叠按钮                                                    │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 尺寸规格

| 组件 | 当前尺寸 | 新尺寸 | 变化 |
|------|----------|--------|------|
| 侧边栏（展开） | 260px | 180px | -80px |
| 侧边栏（收起） | 56px | 56px | 不变 |
| Header | 56px | 44px | -12px |
| Tab栏 | 独立行 | 整合到Header | 节省32px |

**垂直空间节省**：56px（Header减少） + 32px（Tab栏整合） = 88px

### 2.3 侧边栏交互

- **展开状态**：180px宽度，显示图标+文字
- **收起状态**：56px宽度，仅显示图标
- **切换方式**：点击侧边栏底部折叠按钮手动切换
- **收起时子菜单**：悬停显示Popover弹出菜单

### 2.4 Tab页签处理

Tab页签整合到Header区域：

```
┌──────────────────────────────────────────────────────────────┐
│ 🏠 首页  │ [Dashboard ×] [患者管理 ×] [随访管理 ×]  │ 🌙 👤 │
└──────────────────────────────────────────────────────────────┘
```

- Tab高度：28px（在Header 44px内）
- 位置：Header左侧面包屑与右侧用户菜单之间
- 功能保留：关闭、刷新、关闭其他、关闭右侧

### 2.5 主题颜色方案

Header右侧提供快捷切换按钮，支持6种预设主题色：

| 名称 | 主色 | 渐变色 | CSS变量 |
|------|------|--------|---------|
| 深色 | `#1e293b` | `#0f172a` | `--sidebar-dark` |
| 浅色 | `#ffffff` | `#f8fafc` | `--sidebar-light` |
| 青绿（默认） | `#0d9488` | `#0f766e` | `--sidebar-teal` |
| 蓝色 | `#2563eb` | `#1d4ed8` | `--sidebar-blue` |
| 紫色 | `#7c3aed` | `#6d28d9` | `--sidebar-purple` |
| 橙色 | `#ea580c` | `#c2410c` | `--sidebar-orange` |

**切换交互**：
- 点击Header右侧的主题图标
- 弹出下拉菜单显示6种颜色选项
- 选择后立即生效，保存到localStorage

---

## 3. 技术设计

### 3.1 文件结构

```
frontend/web-admin/src/
├── views/
│   └── Layout.vue              # 主布局组件（修改）
├── components/
│   └── ThemeSelector.vue       # 新增：主题选择器组件
├── stores/
│   └── theme.ts               # 新增：主题状态管理
├── styles/
│   ├── variables.scss         # 修改：添加主题变量
│   └── themes/
│       ├── dark.scss          # 深色主题
│       ├── light.scss         # 浅色主题
│       ├── teal.scss          # 青绿主题
│       ├── blue.scss          # 蓝色主题
│       ├── purple.scss        # 紫色主题
│       └── orange.scss        # 橙色主题
└── types/
    └── theme.ts               # 新增：主题类型定义
```

### 3.2 状态管理

```typescript
// stores/theme.ts
import { defineStore } from 'pinia'

export type SidebarTheme = 'dark' | 'light' | 'teal' | 'blue' | 'purple' | 'orange'

interface ThemeState {
  sidebarTheme: SidebarTheme
  sidebarCollapsed: boolean
}

export const useThemeStore = defineStore('theme', {
  state: (): ThemeState => ({
    sidebarTheme: (localStorage.getItem('sidebar-theme') as SidebarTheme) || 'teal',
    sidebarCollapsed: localStorage.getItem('sidebar-collapsed') === 'true'
  }),

  actions: {
    setSidebarTheme(theme: SidebarTheme) {
      this.sidebarTheme = theme
      localStorage.setItem('sidebar-theme', theme)
      document.documentElement.setAttribute('data-sidebar-theme', theme)
    },

    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
      localStorage.setItem('sidebar-collapsed', String(this.sidebarCollapsed))
    }
  }
})
```

### 3.3 CSS变量设计

```scss
// styles/variables.scss

// 侧边栏主题变量
:root {
  // 默认青绿主题
  --sidebar-bg: linear-gradient(180deg, #0d9488 0%, #0f766e 100%);
  --sidebar-text: rgba(255, 255, 255, 0.9);
  --sidebar-text-muted: rgba(255, 255, 255, 0.6);
  --sidebar-item-hover: rgba(255, 255, 255, 0.1);
  --sidebar-border: rgba(255, 255, 255, 0.1);
  --sidebar-active: rgba(255, 255, 255, 0.95);
}

// 深色主题
[data-sidebar-theme="dark"] {
  --sidebar-bg: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
}

// 浅色主题
[data-sidebar-theme="light"] {
  --sidebar-bg: #ffffff;
  --sidebar-text: #1e293b;
  --sidebar-text-muted: #64748b;
  --sidebar-item-hover: #f1f5f9;
  --sidebar-border: #e2e8f0;
  --sidebar-active: #00d4aa;
}

// 蓝色主题
[data-sidebar-theme="blue"] {
  --sidebar-bg: linear-gradient(180deg, #2563eb 0%, #1d4ed8 100%);
}

// 紫色主题
[data-sidebar-theme="purple"] {
  --sidebar-bg: linear-gradient(180deg, #7c3aed 0%, #6d28d9 100%);
}

// 橙色主题
[data-sidebar-theme="orange"] {
  --sidebar-bg: linear-gradient(180deg, #ea580c 0%, #c2410c 100%);
}
```

### 3.4 Layout.vue 改造要点

1. **侧边栏宽度调整**
   ```scss
   .sidebar {
     width: 180px;
     &.collapsed {
       width: 56px;
     }
   }
   ```

2. **Header高度调整**
   ```scss
   .app-header {
     height: 44px;
   }
   ```

3. **Tab栏整合到Header**
   - 移除独立的 `.tabs-container`
   - 将Tab组件移入 `.app-header` 内部

4. **主题切换按钮**
   - 在Header右侧添加 `<ThemeSelector />` 组件

---

## 4. 组件设计

### 4.1 ThemeSelector 组件

```vue
<template>
  <el-dropdown trigger="click" @command="handleThemeChange">
    <button class="theme-btn">
      <el-icon><Brush /></el-icon>
    </button>
    <template #dropdown>
      <el-dropdown-menu class="theme-menu">
        <el-dropdown-item
          v-for="theme in themes"
          :key="theme.value"
          :command="theme.value"
          :class="{ active: currentTheme === theme.value }"
        >
          <span class="color-dot" :style="{ background: theme.color }"></span>
          {{ theme.label }}
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>
```

---

## 5. 兼容性考虑

### 5.1 响应式适配

- **屏幕宽度 < 768px**：侧边栏自动收起为56px
- **屏幕宽度 < 576px**：侧边栏隐藏，通过汉堡菜单唤出

### 5.2 现有功能保持

- Tab页签所有功能保持不变（关闭、刷新、右键菜单）
- 菜单展开/收起逻辑保持不变
- 路由和权限控制保持不变

---

## 6. 验收标准

- [ ] 侧边栏展开宽度为180px
- [ ] 侧边栏收起宽度为56px
- [ ] Header高度为44px
- [ ] Tab页签整合到Header内
- [ ] 主题切换器正常工作
- [ ] 6种主题色均可正常切换
- [ ] 主题选择保存到localStorage
- [ ] 页面刷新后主题状态保持
- [ ] 响应式布局正常工作
- [ ] 现有功能无回归

---

## 7. 实施计划

| 阶段 | 任务 | 预估时间 |
|------|------|----------|
| 1 | 创建主题状态管理和CSS变量 | 0.5h |
| 2 | 改造Layout.vue布局结构 | 1h |
| 3 | 开发ThemeSelector组件 | 0.5h |
| 4 | Tab栏整合到Header | 1h |
| 5 | 测试和调优 | 0.5h |

**总计**：约3.5小时
