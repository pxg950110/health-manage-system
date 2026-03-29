# 配置菜单合并实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将主侧边栏"设置"菜单的 11 项内容合并到"配置中心"，消除重复入口，优化菜单为 5 组分类结构

**Architecture:** 路由层面：删除 settings 子路由，在 config-center 路由中新增 8 个子路由指向原组件；菜单层面：更新 menu-config.ts 为 5 组分类；兼容层面：添加 /settings/* → /config-center/* 重定向

**Tech Stack:** Vue 3, Vue Router 4, Element Plus, TypeScript

**Spec Document:** `docs/superpowers/specs/2026-03-29-config-menu-merge-design.md`

---

## File Structure

| 文件 | 职责 | 操作 |
|------|------|------|
| `src/router/modules/config-center.ts` | 配置中心路由定义 | 修改：新增 8 个子路由 |
| `src/router/modules/config.ts` | 旧的 /config 重定向 | 删除 |
| `src/router/index.ts` | 主路由定义 | 修改：删除 settings 块，添加兼容重定向 |
| `src/views/config-center/layout/menu-config.ts` | 配置中心侧边栏菜单 | 修改：更新为 5 组结构 |
| `src/locales/zh-CN.ts` | 中文翻译 | 修改：新增菜单分组 key |
| `src/locales/en-US.ts` | 英文翻译 | 修改：新增菜单分组 key |

---

### Task 1: 更新配置中心菜单配置

**Files:**
- Modify: `frontend/web-admin/src/views/config-center/layout/menu-config.ts`

- [ ] **Step 1: 更新 menu-config.ts 为 5 组结构**

将现有 4 组菜单替换为 5 组：

```typescript
import { DataBoard, Collection, Document, FirstAidKit, DataAnalysis, Grid, Cpu, Setting,
         PriceTag, Reading, OfficeBuilding, Avatar, UserFilled, TrendCharts, Tickets } from '@element-plus/icons-vue'

export interface MenuItem {
  path: string
  title: string
  icon: string
  badge?: string
  children?: MenuItem[]
}

export interface MenuGroup {
  title?: string
  items: MenuItem[]
}

export const menuItems: MenuGroup[] = [
  {
    // 概览 - 无分组标题
    items: [
      {
        path: '/config-center/dashboard',
        title: 'configCenter.nav.dashboard',
        icon: 'DataBoard'
      }
    ]
  },
  {
    title: 'configCenter.groups.basic',
    items: [
      {
        path: '/config-center/dictionary',
        title: 'configCenter.nav.dictionary',
        icon: 'Collection'
      },
      {
        path: '/config-center/terminology',
        title: 'configCenter.nav.terminology',
        icon: 'Reading'
      },
      {
        path: '/config-center/tag-management',
        title: 'configCenter.nav.tagManagement',
        icon: 'PriceTag'
      },
      {
        path: '/config-center/guideline',
        title: 'configCenter.nav.guideline',
        icon: 'Document'
      }
    ]
  },
  {
    title: 'configCenter.groups.business',
    items: [
      {
        path: '/config-center/chronic-disease',
        title: 'configCenter.nav.chronicDisease',
        icon: 'FirstAidKit'
      },
      {
        path: '/config-center/cdr-model',
        title: 'configCenter.nav.cdrModel',
        icon: 'DataAnalysis'
      },
      {
        path: '/config-center/table-model',
        title: 'configCenter.nav.tableModel',
        icon: 'Grid'
      },
      {
        path: '/config-center/ai-model',
        title: 'configCenter.nav.aiModel',
        icon: 'Cpu'
      },
      {
        path: '/config-center/followup-template',
        title: 'configCenter.nav.followupTemplate',
        icon: 'Tickets'
      }
    ]
  },
  {
    title: 'configCenter.groups.organization',
    items: [
      {
        path: '/config-center/department',
        title: 'configCenter.nav.department',
        icon: 'OfficeBuilding'
      },
      {
        path: '/config-center/staff',
        title: 'configCenter.nav.staff',
        icon: 'Avatar'
      }
    ]
  },
  {
    title: 'configCenter.groups.system',
    items: [
      {
        path: '/config-center/empi',
        title: 'configCenter.nav.empi',
        icon: 'UserFilled'
      },
      {
        path: '/config-center/statistics',
        title: 'configCenter.nav.statistics',
        icon: 'TrendCharts'
      },
      {
        path: '/config-center/settings',
        title: 'configCenter.nav.settings',
        icon: 'Setting'
      }
    ]
  }
]
```

- [ ] **Step 2: 验证文件无 TypeScript 错误**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit 2>&1 | head -5`
Expected: No errors related to menu-config.ts

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/config-center/layout/menu-config.ts
git commit -m "refactor(config-center): update menu to 5-group structure

- Add terminology, tag-management, followup-template, department, staff,
  empi, statistics to config center menu
- Split into: overview, basic, business, organization, system groups

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 2: 新增配置中心路由

**Files:**
- Modify: `frontend/web-admin/src/router/modules/config-center.ts`

- [ ] **Step 1: 在 children 数组末尾添加 8 个新路由**

在 `config-center.ts` 的 `children` 数组中，在 settings 路由之后添加：

```typescript
      // 术语管理（从设置迁移）
      {
        path: 'terminology',
        name: 'ConfigCenterTerminology',
        component: () => import('@/views/TerminologyManagement.vue'),
        meta: {
          title: 'configCenter.nav.terminology',
          icon: 'Reading',
          showInMenu: true,
          order: 3
        }
      },
      // 标签管理（从设置迁移）
      {
        path: 'tag-management',
        name: 'ConfigCenterTagManagement',
        component: () => import('@/views/TagManagementPage.vue'),
        meta: {
          title: 'configCenter.nav.tagManagement',
          icon: 'PriceTag',
          showInMenu: true,
          order: 4
        }
      },
      // 随访模板管理（从设置迁移）
      {
        path: 'followup-template',
        name: 'ConfigCenterFollowupTemplate',
        component: () => import('@/views/follow-up/template-list.vue'),
        meta: {
          title: 'configCenter.nav.followupTemplate',
          icon: 'Tickets',
          showInMenu: true,
          order: 8
        }
      },
      // 部门管理（从设置迁移）
      {
        path: 'department',
        name: 'ConfigCenterDepartment',
        component: () => import('@/views/DepartmentManagement.vue'),
        meta: {
          title: 'configCenter.nav.department',
          icon: 'OfficeBuilding',
          showInMenu: true,
          order: 9
        }
      },
      // 员工管理（从设置迁移）
      {
        path: 'staff',
        name: 'ConfigCenterStaff',
        component: () => import('@/views/StaffManagement.vue'),
        meta: {
          title: 'configCenter.nav.staff',
          icon: 'Avatar',
          showInMenu: true,
          order: 10
        }
      },
      // 主索引管理（从设置迁移）
      {
        path: 'empi',
        name: 'ConfigCenterEmpi',
        component: () => import('@/views/EmpiManagement.vue'),
        meta: {
          title: 'configCenter.nav.empi',
          icon: 'UserFilled',
          showInMenu: true,
          order: 11
        }
      },
      // 数据统计（从设置迁移）
      {
        path: 'statistics',
        name: 'ConfigCenterStatistics',
        component: () => import('@/views/StatisticsPage.vue'),
        meta: {
          title: 'configCenter.nav.statistics',
          icon: 'TrendCharts',
          showInMenu: true,
          order: 12
        }
      },
```

注意：settings 路由保留在末尾（order 13），order 值需调整确保排序正确。

- [ ] **Step 2: 验证编译**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit 2>&1 | head -5`
Expected: No errors

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/router/modules/config-center.ts
git commit -m "feat(config-center): add 8 routes migrated from settings

- terminology, tag-management, followup-template, department, staff,
  empi, statistics now route through config-center

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 3: 删除 settings 路由并添加兼容重定向

**Files:**
- Modify: `frontend/web-admin/src/router/index.ts`
- Delete: `frontend/web-admin/src/router/modules/config.ts`

- [ ] **Step 1: 从 router/index.ts 删除 settings 路由块**

删除 `router/index.ts` 中从 `path: 'settings'` 开始的整个 settings 路由对象（约第 196-363 行），包含其全部 11 个 children 子路由。

- [ ] **Step 2: 在 router/index.ts 顶层添加兼容重定向**

在 routes 数组的 `'/'` 路由之后、末尾添加 settings 兼容重定向：

```typescript
  // 旧 /settings/* 兼容重定向 → /config-center/*
  {
    path: '/settings',
    redirect: '/config-center'
  },
  {
    path: '/settings/terminology',
    redirect: '/config-center/terminology'
  },
  {
    path: '/settings/tag-management',
    redirect: '/config-center/tag-management'
  },
  {
    path: '/settings/department-management',
    redirect: '/config-center/department'
  },
  {
    path: '/settings/staff-management',
    redirect: '/config-center/staff'
  },
  {
    path: '/settings/diagnosis-dictionary',
    redirect: '/config-center/dictionary'
  },
  {
    path: '/settings/operation-dictionary',
    redirect: '/config-center/dictionary'
  },
  {
    path: '/settings/empi-management',
    redirect: '/config-center/empi'
  },
  {
    path: '/settings/statistics',
    redirect: '/config-center/statistics'
  },
  {
    path: '/settings/system-settings',
    redirect: '/config-center/settings'
  },
  {
    path: '/settings/table-structure',
    redirect: '/config-center/table-model'
  },
  {
    path: '/settings/followup-templates',
    redirect: '/config-center/followup-template'
  },
```

- [ ] **Step 3: 删除 config.ts 旧重定向文件**

删除 `frontend/web-admin/src/router/modules/config.ts`（已无引用，config-center 已包含所有路由）

检查 config.ts 是否在 index.ts 中被 import：
Run: `grep -n "config'" frontend/web-admin/src/router/index.ts`
如果有 import 行则同时删除。

- [ ] **Step 4: 验证编译**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit 2>&1 | head -10`
Expected: No errors

- [ ] **Step 5: Commit**

```bash
git add -A frontend/web-admin/src/router/
git commit -m "refactor(router): remove settings routes, add redirect to config-center

- Delete settings route block with 11 children
- Delete obsolete config.ts redirect file
- Add /settings/* → /config-center/* backward-compatible redirects

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 4: 更新国际化翻译

**Files:**
- Modify: `frontend/web-admin/src/locales/zh-CN.ts`
- Modify: `frontend/web-admin/src/locales/en-US.ts`

- [ ] **Step 1: 在 zh-CN.ts configCenter 节点添加新 key**

在 `configCenter` 对象中更新 `groups` 和 `nav`：

```typescript
// configCenter.groups 中添加:
groups: {
  basic: '基础配置',
  business: '业务配置',
  organization: '组织管理',
  system: '系统'
},

// configCenter.nav 更新为:
nav: {
  dashboard: '概览',
  dictionary: '数据字典',
  terminology: '术语管理',
  tagManagement: '标签管理',
  guideline: '指南文件',
  chronicDisease: '专病配置',
  cdrModel: 'CDR模型',
  tableModel: '表模型',
  aiModel: 'AI模型',
  followupTemplate: '随访模板',
  department: '科室管理',
  staff: '员工管理',
  empi: '主索引管理',
  statistics: '数据统计',
  settings: '全局设置'
},
```

- [ ] **Step 2: 在 en-US.ts 同步更新**

```typescript
groups: {
  basic: 'Basic Config',
  business: 'Business Config',
  organization: 'Organization',
  system: 'System'
},

nav: {
  dashboard: 'Dashboard',
  dictionary: 'Dictionary',
  terminology: 'Terminology',
  tagManagement: 'Tags',
  guideline: 'Guidelines',
  chronicDisease: 'Chronic Disease',
  cdrModel: 'CDR Model',
  tableModel: 'Table Model',
  aiModel: 'AI Model',
  followupTemplate: 'Follow-up Templates',
  department: 'Departments',
  staff: 'Staff',
  empi: 'EMPI Management',
  statistics: 'Statistics',
  settings: 'Settings'
},
```

- [ ] **Step 3: 同时更新主菜单 nav.settings 的翻译**

将 `nav.settings` 从 `'配置管理'`/`'Settings'` 改为 `'配置中心'`/`'Config Center'`（因为配置中心现在也从主侧边栏显示）

- [ ] **Step 4: 验证编译**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit 2>&1 | head -5`
Expected: No errors

- [ ] **Step 5: Commit**

```bash
git add frontend/web-admin/src/locales/
git commit -m "feat(i18n): add config center menu group translations

- Add 5-group translations (basic, business, organization, system)
- Add nav keys for migrated items
- Rename nav.settings to 配置中心

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 5: 验证与清理

- [ ] **Step 1: 运行类型检查**

Run: `cd frontend/web-admin && npm run build:dev 2>&1 | tail -5`
Expected: BUILD SUCCESS

- [ ] **Step 2: 运行单元测试**

Run: `cd frontend/web-admin && npx vitest run 2>&1 | tail -5`
Expected: All tests pass

- [ ] **Step 3: 检查无残留引用**

Run: `grep -r "settings/terminology\|settings/tag-management\|settings/department\|settings/staff\|settings/diagnosis\|settings/operation\|settings/empi\|settings/statistics\|settings/system-settings\|settings/table-structure\|settings/followup" frontend/web-admin/src/ --include="*.ts" --include="*.vue" -l`
Expected: Empty (no remaining references to old settings paths)

- [ ] **Step 4: 最终提交（如有遗漏文件）**

```bash
git status
# 检查并提交任何遗漏
```

---

## 验收清单

- [ ] 主侧边栏不再显示"设置"菜单
- [ ] 配置中心侧边栏显示 5 组分类（概览、基础配置、业务配置、组织管理、系统）
- [ ] 原 settings 下 11 个页面均可在配置中心内正常访问
- [ ] 旧 URL `/settings/*` 自动重定向到 `/config-center/*`
- [ ] 编译无错误
- [ ] 测试全部通过
