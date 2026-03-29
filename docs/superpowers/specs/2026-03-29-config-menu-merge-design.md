# 配置菜单合并设计

**日期**: 2026-03-29
**目标**: 将主侧边栏"设置"菜单的 11 项内容合并到"配置中心"，消除重复，优化菜单分组

---

## 背景

当前系统存在两套配置入口：
- **主侧边栏"设置"**（`/settings`）：术语管理、标签管理、部门管理、员工管理、诊断字典、手术字典、主索引管理、数据统计、系统设置、表结构管理、随访模板管理
- **"配置中心"**（`/config-center`）：概览、数据字典、指南文件、专病配置、CDR模型、表模型、AI模型、全局设置

两者存在功能重叠（字典、表模型、设置），且分散的入口增加用户认知负担。

## 新菜单结构

```
配置中心
├─ 概览                    /config-center/dashboard
├─ 基础配置
│  ├─ 数据字典              /config-center/dictionary
│  ├─ 术语管理              /config-center/terminology
│  ├─ 标签管理              /config-center/tag-management
│  └─ 指南文件              /config-center/guideline
├─ 业务配置
│  ├─ 专病配置              /config-center/chronic-disease
│  ├─ CDR模型               /config-center/cdr-model
│  ├─ 表模型                /config-center/table-model
│  ├─ AI模型                /config-center/ai-model
│  └─ 随访模板              /config-center/followup-template
├─ 组织管理
│  ├─ 部门管理              /config-center/department
│  └─ 员工管理              /config-center/staff
└─ 系统
   ├─ 主索引管理            /config-center/empi
   ├─ 数据统计              /config-center/statistics
   └─ 全局设置              /config-center/settings
```

## 合并策略

| 旧位置 | 旧菜单项 | 新位置 | 方式 |
|--------|----------|--------|------|
| 设置 > 术语管理 | terminology | 基础配置 > 术语管理 | 路由指向原组件 |
| 设置 > 标签管理 | tag-management | 基础配置 > 标签管理 | 路由指向原组件 |
| 设置 > 诊断字典 | diagnosis-dictionary | 基础配置 > 数据字典 | 作为字典页签 |
| 设置 > 手术字典 | operation-dictionary | 基础配置 > 数据字典 | 作为字典页签 |
| 设置 > 表结构管理 | table-structure | 业务配置 > 表模型 | 路由指向原组件 |
| 设置 > 随访模板管理 | followup-templates | 业务配置 > 随访模板 | 路由指向原组件 |
| 设置 > 部门管理 | department-management | 组织管理 > 部门管理 | 路由指向原组件 |
| 设置 > 员工管理 | staff-management | 组织管理 > 员工管理 | 路由指向原组件 |
| 设置 > 主索引管理 | empi-management | 系统 > 主索引管理 | 路由指向原组件 |
| 设置 > 数据统计 | statistics | 系统 > 数据统计 | 路由指向原组件 |
| 设置 > 系统设置 | system-settings | 系统 > 全局设置 | 路由指向原组件 |

## 路由变更

### 删除
- `router/index.ts` 中 `settings` 路由块及其 11 个子路由
- `router/modules/config.ts`（旧的 /config 重定向，已无用）

### 新增（config-center.ts）
```
terminology        → @/views/TerminologyManagement.vue
tag-management     → @/views/TagManagementPage.vue
followup-template  → @/views/follow-up/template-list.vue
department         → @/views/DepartmentManagement.vue
staff              → @/views/StaffManagement.vue
empi               → @/views/EmpiManagement.vue
statistics         → @/views/StatisticsPage.vue
```

### 兼容重定向（router/index.ts 顶层）
```
/settings/* → /config-center/*  (旧 URL 兼容)
```

### 不移动文件
所有页面组件保留在原位置，仅通过路由指向调整归属。

## 文件变更清单

| 文件 | 操作 |
|------|------|
| `src/router/modules/config-center.ts` | 新增 8 个子路由 |
| `src/router/modules/config.ts` | 删除 |
| `src/router/index.ts` | 删除 settings 路由块，添加兼容重定向 |
| `src/views/config-center/layout/menu-config.ts` | 更新菜单分组 |
| 国际化文件 | 新增菜单翻译 key |
