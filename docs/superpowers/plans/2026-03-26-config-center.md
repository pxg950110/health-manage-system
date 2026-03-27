# 统一配置中心实现计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Use the checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建统一配置平台，整合现有配置模块，新增数据字典管理和指南文件管理功能

**Architecture:** 模块化配置中心，统一入口 + 独立子模块

**Tech Stack:**
- Frontend: Vue 3 + TypeScript + Element Plus + Vue Router
- Backend: Spring Boot + JPA/MyBatis + MySQL
- Storage: 本地文件存储（字典快照、指南附件）

**Spec:** `docs/superpowers/specs/2026-03-26-config-center-design.md`

---

## Phase 1: 配置中心框架

### Task 1.1: 创建前端路由结构

**Files:**
- Create: `frontend/web-admin/src/router/modules/config-center.ts`
- Modify: `frontend/web-admin/src/router/index.ts`

**Steps:**
- [ ] 创建 config-center.ts 路由模块
  - 路径前缀 `/config-center`
  - 包含所有子模块路由（dictionary, guideline, chronic-disease, cdr-model, table-model, ai-model, settings）
- [ ] 在 index.ts 中导入并注册 config-center 路由模块
- [ ] 添加路由守卫（需登录）

**Test:**
```bash
cd frontend/web-admin
npm run dev
# 访问 /config-center 应显示配置中心页面
```

**Commit:** `feat(config-center): add config center routes`

---

### Task 1.2: 创建统一布局组件

**Files:**
- Create: `frontend/web-admin/src/layouts/ConfigCenterLayout.vue`
- Create: `frontend/web-admin/src/components/config-center/SidebarMenu.vue`

**Steps:**
- [ ] 创建 ConfigCenterLayout.vue
  - 左侧固定侧边栏（240px）
  - 右侧主内容区（router-view）
  - 顶部面包屑导航
- [ ] 创建 SidebarMenu.vue
  - 使用 el-menu 组件
  - 分组：基础配置、业务配置、系统
  - 高亮当前激活菜单

**Test:**
- 布局响应式正常
- 菜单导航正常
- 面包屑显示正确

**Commit:** `feat(config-center): add config center layout`

---

### Task 1.3: 创建概览仪表盘页面

**Files:**
- Create: `frontend/web-admin/src/views/config-center/Dashboard.vue`
- Create: `frontend/web-admin/src/api/config-center.ts`

**Steps:**
- [ ] 创建 Dashboard.vue
  - 统计卡片：字典总数、指南文档、专病配置、待审核
  - 最近更新列表
  - 快捷操作按钮
- [ ] 创建 config-center.ts API
  - getDashboardStats() 获取统计数据
  - getRecentChanges() 获取最近变更

**Test:**
- 页面渲染正常
- Mock 数据显示正确

**Commit:** `feat(config-center): add dashboard page`

---

## Phase 2: 数据字典管理（后端）

### Task 2.1: 创建数据库表

**Files:**
- Create: `database/migrations/V2026.03.26__create_dictionary_tables.sql`

**Steps:**
- [ ] 创建 sys_dictionary 表
- [ ] 创建 sys_dictionary_entry 表
- [ ] 创建 sys_dictionary_version 表
- [ ] 添加必要索引

**Test:**
```bash
# 执行迁移脚本后验证
mysql -u root -p health_manager -e "SHOW TABLES LIKE 'sys_dictionary%';"
```

**Commit:** `feat(dictionary): add database tables`

---

### Task 2.2: 创建实体类和 DTO

**Files:**
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/entity/Dictionary.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/entity/DictionaryEntry.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/entity/DictionaryVersion.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/dto/DictionaryDTO.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/dto/DictionaryEntryDTO.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/dto/DictionaryQueryRequest.java`

**Steps:**
- [ ] 创建 Dictionary 实体（映射 sys_dictionary 表）
- [ ] 创建 DictionaryEntry 实体（映射 sys_dictionary_entry 表）
- [ ] 创建 DictionaryVersion 实体（映射 sys_dictionary_version 表）
- [ ] 创建对应 DTO 类
- [ ] 添加 JPA 注解和 Lombok

**Test:**
- 编译通过
- 实体字段与数据库表一致

**Commit:** `feat(dictionary): add entity and dto classes`

---

### Task 2.3: 创建 Repository 层

**Files:**
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/repository/DictionaryRepository.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/repository/DictionaryEntryRepository.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/repository/DictionaryVersionRepository.java`

**Steps:**
- [ ] 创建 DictionaryRepository
  - findByCode(String code)
  - findByType(String type)
  - findByTenantId(Long tenantId)
- [ ] 创建 DictionaryEntryRepository
  - findByDictionaryCodeAndVersion(String code, String version)
  - findByDictionaryCodeAndCode(String dictCode, String entryCode)
  - findByParentCode(String parentCode)
- [ ] 创建 DictionaryVersionRepository
  - findByDictionaryCodeOrderByCreatedAtDesc(String code)
  - findByDictionaryCodeAndVersion(String code, String version)

**Test:**
- 编译通过
- 方法签名正确

**Commit:** `feat(dictionary): add repository layer`

---

### Task 2.4: 创建 Service 层

**Files:**
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/service/DictionaryService.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/service/DictionaryEntryService.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/service/DictionaryVersionService.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/service/impl/DictionaryServiceImpl.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/service/impl/DictionaryEntryServiceImpl.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/service/impl/DictionaryVersionServiceImpl.java`

**Steps:**
- [ ] DictionaryService: 字典 CRUD、发布、复制
- [ ] DictionaryEntryService: 条目 CRUD、批量操作、树形结构
- [ ] DictionaryVersionService: 版本创建、快照生成、版本回滚

**Test:**
- 编写单元测试验证核心逻辑
- 测试条目树形结构构建

**Commit:** `feat(dictionary): add service layer`

---

### Task 2.5: 创建 Controller 层

**Files:**
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/controller/DictionaryController.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/controller/DictionaryEntryController.java`

**Steps:**
- [ ] DictionaryController
  - GET /api/config-center/dictionaries - 列表
  - POST /api/config-center/dictionaries - 创建
  - GET /api/config-center/dictionaries/{code} - 详情
  - PUT /api/config-center/dictionaries/{code} - 更新
  - DELETE /api/config-center/dictionaries/{code} - 删除
  - POST /api/config-center/dictionaries/{code}/publish - 发布
  - GET /api/config-center/dictionaries/{code}/versions - 版本历史
  - POST /api/config-center/dictionaries/{code}/import - 导入
  - GET /api/config-center/dictionaries/{code}/export - 导出
- [ ] DictionaryEntryController
  - GET /api/config-center/dictionaries/{code}/entries - 条目列表
  - POST /api/config-center/dictionaries/{code}/entries - 添加条目
  - PUT /api/config-center/dictionaries/{code}/entries/{id} - 更新条目
  - DELETE /api/config-center/dictionaries/{code}/entries/{id} - 删除条目
  - POST /api/config-center/dictionaries/{code}/entries/batch - 批量操作

**Test:**
- 使用 Postman/curl 测试 API
- 验证请求参数和响应格式

**Commit:** `feat(dictionary): add controller layer`

---

### Task 2.6: 数据迁移 - 导入现有字典数据

**Files:**
- Create: `health-parent/health-support/src/main/java/com/health/support/dictionary/service/DictionaryImportService.java`
- Modify: `data/dictionaries/` 下的 JSON 文件

**Steps:**
- [ ] 创建 DictionaryImportService
  - readIcd10Json() 读取 ICD-10 JSON
  - readSurgeryJson() 读取手术操作 JSON
  - readPatientAttributesJson() 读取患者属性 JSON
  - importToDatabase() 导入到数据库
- [ ] 创建迁移脚本或管理接口触发导入
- [ ] 验证数据完整性

**Test:**
- 执行导入后检查数据库记录数
- 对比原 JSON 文件数据

**Commit:** `feat(dictionary): import existing dictionary data`

---

## Phase 3: 数据字典管理（前端）

### Task 3.1: 创建字典 API 服务

**Files:**
- Create: `frontend/web-admin/src/api/dictionary/types.ts`
- Create: `frontend/web-admin/src/api/dictionary/index.ts`

**Steps:**
- [ ] 创建 types.ts
  - Dictionary 接口
  - DictionaryEntry 接口
  - DictionaryVersion 接口
  - QueryParams 接口
- [ ] 创建 index.ts
  - dictionaryApi.getList()
  - dictionaryApi.getDetail()
  - dictionaryApi.create()
  - dictionaryApi.update()
  - dictionaryApi.delete()
  - dictionaryApi.publish()
  - dictionaryApi.getVersions()
  - dictionaryApi.importEntries()
  - dictionaryApi.exportEntries()
  - entryApi.getList()
  - entryApi.create()
  - entryApi.update()
  - entryApi.delete()
  - entryApi.batchOperation()

**Test:**
- API 类型检查通过
- Mock 数据返回正确

**Commit:** `feat(dictionary): add frontend api`

---

### Task 3.2: 创建字典列表页面

**Files:**
- Create: `frontend/web-admin/src/views/config-center/dictionary/DictionaryList.vue`

**Steps:**
- [ ] 页面布局：搜索栏 + 工具栏 + 表格 + 分页
- [ ] 分类筛选 Tab（标准字典/业务字典/专病字典/自定义）
- [ ] 搜索功能（名称/代码）
- [ ] 表格列：名称、代码、类型、数据量、版本、状态、操作
- [ ] 操作按钮：管理、发布、复制、删除
- [ ] 新建字典对话框

**Test:**
- 页面渲染正常
- 筛选和搜索功能正常
- 分页正常

**Commit:** `feat(dictionary): add dictionary list page`

---

### Task 3.3: 创建字典详情页面

**Files:**
- Create: `frontend/web-admin/src/views/config-center/dictionary/DictionaryDetail.vue`
- Create: `frontend/web-admin/src/views/config-center/dictionary/components/EntryTree.vue`
- Create: `frontend/web-admin/src/views/config-center/dictionary/components/EntryList.vue`
- Create: `frontend/web-admin/src/views/config-center/dictionary/components/EntryForm.vue`

**Steps:**
- [ ] DictionaryDetail.vue
  - Tab 切换：条目管理、版本历史、使用统计、导入导出、设置
  - 左侧分类树 + 右侧条目列表
- [ ] EntryTree.vue
  - el-tree 组件展示条目层级
  - 支持展开/折叠、搜索过滤
- [ ] EntryList.vue
  - el-table 展示条目详情
  - 支持排序、启用/禁用
- [ ] EntryForm.vue
  - 条目编辑表单
  - 支持扩展属性 JSON 编辑

**Test:**
- 树形结构正确显示
- 条目增删改功能正常
- 表单验证正常

**Commit:** `feat(dictionary): add dictionary detail page`

---

### Task 3.4: 创建版本历史组件

**Files:**
- Create: `frontend/web-admin/src/views/config-center/dictionary/components/VersionHistory.vue`

**Steps:**
- [ ] 版本列表（el-timeline 或 el-table）
- [ ] 显示：版本号、状态、发布时间、发布人、变更说明
- [ ] 操作：查看快照、回滚到此版本
- [ ] 版本对比功能（可选）

**Test:**
- 版本列表显示正常
- 快照下载正常

**Commit:** `feat(dictionary): add version history component`

---

### Task 3.5: 创建导入导出功能

**Files:**
- Create: `frontend/web-admin/src/views/config-center/dictionary/components/ImportDialog.vue`
- Create: `frontend/web-admin/src/views/config-center/dictionary/components/ExportDialog.vue`

**Steps:**
- [ ] ImportDialog.vue
  - 上传 JSON/Excel 文件
  - 预览导入数据
  - 选择导入模式（覆盖/合并/增量）
  - 显示导入结果
- [ ] ExportDialog.vue
  - 选择导出格式（JSON/Excel）
  - 选择导出范围（全部/选中）
  - 下载文件

**Test:**
- 上传文件正常解析
- 导出文件格式正确

**Commit:** `feat(dictionary): add import/export feature`

---

## Phase 4: 指南文件管理（后端）

### Task 4.1: 创建数据库表

**Files:**
- Create: `database/migrations/V2026.03.26__create_guideline_tables.sql`

**Steps:**
- [ ] 创建 sys_guideline_document 表
- [ ] 创建 sys_guideline_version 表
- [ ] 创建 sys_guideline_attachment 表（可选）
- [ ] 添加必要索引

**Test:**
```bash
mysql -u root -p health_manager -e "SHOW TABLES LIKE 'sys_guideline%';"
```

**Commit:** `feat(guideline): add database tables`

---

### Task 4.2: 创建实体类和 DTO

**Files:**
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/entity/GuidelineDocument.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/entity/GuidelineVersion.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/dto/GuidelineDocumentDTO.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/dto/GuidelineQueryRequest.java`

**Steps:**
- [ ] 创建 GuidelineDocument 实体
- [ ] 创建 GuidelineVersion 实体
- [ ] 创建对应 DTO 类
- [ ] 添加 JPA 注解和 Lombok

**Commit:** `feat(guideline): add entity and dto classes`

---

### Task 4.3: 创建 Repository、Service、Controller

**Files:**
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/repository/GuidelineDocumentRepository.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/repository/GuidelineVersionRepository.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/service/GuidelineService.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/service/impl/GuidelineServiceImpl.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/guideline/controller/GuidelineController.java`

**Steps:**
- [ ] Repository: 基本 CRUD 方法
- [ ] Service: 文档 CRUD、版本管理、审核流程
- [ ] Controller: REST API
  - GET /api/config-center/guidelines - 列表
  - POST /api/config-center/guidelines - 创建
  - GET /api/config-center/guidelines/{id} - 详情
  - PUT /api/config-center/guidelines/{id} - 更新
  - DELETE /api/config-center/guidelines/{id} - 删除
  - POST /api/config-center/guidelines/{id}/submit-review - 提交审核
  - POST /api/config-center/guidelines/{id}/publish - 发布
  - POST /api/config-center/guidelines/{id}/archive - 归档
  - GET /api/config-center/guidelines/{id}/versions - 版本历史

**Test:**
- API 测试通过
- 审核流程正常

**Commit:** `feat(guideline): add backend api`

---

## Phase 5: 指南文件管理（前端）

### Task 5.1: 创建指南 API 服务

**Files:**
- Create: `frontend/web-admin/src/api/guideline/types.ts`
- Create: `frontend/web-admin/src/api/guideline/index.ts`

**Steps:**
- [ ] 创建 types.ts（GuidelineDocument、GuidelineVersion 等）
- [ ] 创建 index.ts（CRUD API 方法）

**Commit:** `feat(guideline): add frontend api`

---

### Task 5.2: 创建指南列表页面

**Files:**
- Create: `frontend/web-admin/src/views/config-center/guideline/GuidelineList.vue`

**Steps:**
- [ ] 页面布局：筛选栏 + 表格 + 分页
- [ ] 分类筛选（临床指南/操作手册/政策文件）
- [ ] 类型筛选、状态筛选
- [ ] 表格列：标题、类型、分类、版本、状态、更新时间、操作
- [ ] 操作按钮：查看、编辑、提交审核、发布、归档

**Commit:** `feat(guideline): add guideline list page`

---

### Task 5.3: 创建指南编辑器页面

**Files:**
- Create: `frontend/web-admin/src/views/config-center/guideline/GuidelineEditor.vue`
- Create: `frontend/web-admin/src/views/config-center/guideline/components/MdEditor.vue`

**Steps:**
- [ ] GuidelineEditor.vue
  - 基本信息表单（标题、分类、子分类、关联专病）
  - Markdown 编辑器
  - 工具栏（保存草稿、预览、提交审核、发布）
- [ ] MdEditor.vue
  - 集成 Markdown 编辑器（如 v-md-editor 或 md-editor-v3）
  - 工具栏：标题、加粗、斜体、链接、图片、表格、代码
  - 实时预览

**Test:**
- 编辑器功能正常
- 内容保存正常
- 预览功能正常

**Commit:** `feat(guideline): add guideline editor`

---

### Task 5.4: 创建指南详情页面

**Files:**
- Create: `frontend/web-admin/src/views/config-center/guideline/GuidelineDetail.vue`
- Create: `frontend/web-admin/src/views/config-center/guideline/components/VersionHistory.vue`

**Steps:**
- [ ] GuidelineDetail.vue
  - 文档信息展示
  - Markdown 渲染显示
  - 操作按钮：编辑、提交审核、发布、归档
- [ ] VersionHistory.vue
  - 版本列表
  - 查看历史版本内容

**Commit:** `feat(guideline): add guideline detail page`

---

## Phase 6: 现有模块整合

### Task 6.1: 迁移专病配置到配置中心

**Files:**
- Modify: `frontend/web-admin/src/router/modules/config-center.ts`
- Modify: `frontend/web-admin/src/views/config/ChronicDiseaseConfig/index.vue`（可选调整）

**Steps:**
- [ ] 在 config-center 路由中添加专病配置路由
- [ ] 调整面包屑导航
- [ ] 确保侧边栏菜单正确高亮
- [ ] 测试所有功能正常

**Test:**
- 从配置中心进入专病配置正常
- 原路径 /config/chronic-disease 重定向正常

**Commit:** `feat(config-center): integrate chronic disease config`

---

### Task 6.2: 迁移其他配置模块

**Files:**
- Modify: `frontend/web-admin/src/router/modules/config-center.ts`

**Steps:**
- [ ] 迁移 CDR 模型配置
- [ ] 迁移表模型配置
- [ ] 迁移 AI 模型配置
- [ ] 添加路由重定向（旧路径 → 新路径）

**Test:**
- 所有配置模块从配置中心可访问
- 旧路径重定向正常

**Commit:** `feat(config-center): integrate all config modules`

---

### Task 6.3: 创建全局设置页面

**Files:**
- Create: `frontend/web-admin/src/views/config-center/Settings.vue`

**Steps:**
- [ ] 设置页面布局
- [ ] 字典版本策略设置
- [ ] 多租户配置（如果启用）
- [ ] 审计日志查看

**Commit:** `feat(config-center): add settings page`

---

## Phase 7: 业务联动与优化

### Task 7.1: 字典与专病配置联动

**Files:**
- Modify: `frontend/web-admin/src/views/config/ChronicDiseaseConfig/components/CdrBindingEditor.vue`
- Modify: `health-parent/health-data-center/src/main/java/com/health/datacenter/chronic-disease/service/impl/ChronicDiseaseConfigServiceImpl.java`

**Steps:**
- [ ] 专病配置 ICD 范围选择器改为字典引用
- [ ] 添加字典条目使用统计
- [ ] 禁用被引用的字典条目时提示

**Commit:** `feat(config-center): add dictionary-disease linkage`

---

### Task 7.2: 指南与专病配置联动

**Files:**
- Modify: `frontend/web-admin/src/views/config/ChronicDiseaseConfig/components/ChronicDiseaseConfigForm.vue`

**Steps:**
- [ ] 专病配置表单添加关联指南选择
- [ ] 专病详情页显示关联指南入口

**Commit:** `feat(config-center): add guideline-disease linkage`

---

### Task 7.3: 审计日志

**Files:**
- Create: `database/migrations/V2026.03.26__create_config_change_log_table.sql`
- Create: `health-parent/health-support/src/main/java/com/health/support/audit/entity/ConfigChangeLog.java`
- Create: `health-parent/health-support/src/main/java/com/health/support/audit/service/AuditService.java`
- Create: `frontend/web-admin/src/views/config-center/components/ChangeLogDialog.vue`

**Steps:**
- [ ] 创建审计日志表
- [ ] 创建审计服务（AOP 拦截配置变更）
- [ ] 创建日志查看组件

**Commit:** `feat(config-center): add audit logging`

---

## Phase 8: 测试与文档

### Task 8.1: 集成测试

**Steps:**
- [ ] 数据字典完整流程测试
- [ ] 指南文件完整流程测试
- [ ] 模块整合测试
- [ ] 业务联动测试

**Commit:** `test(config-center): add integration tests`

---

### Task 8.2: 更新文档

**Files:**
- Update: `docs/README.md` 或相关文档
- Create: `docs/config-center-user-guide.md`

**Steps:**
- [ ] 更新系统文档
- [ ] 编写用户操作手册

**Commit:** `docs(config-center): update documentation`

---

## 执行顺序

```
Phase 1 (框架) ─────────────────────────────────────────┐
                                                         │
Phase 2 (字典后端) ──────────────────────────────────────┤
Phase 3 (字典前端) ──────────────────────────────────────┤  ← 可并行
Phase 4 (指南后端) ──────────────────────────────────────┤
Phase 5 (指南前端) ──────────────────────────────────────┘
                                                         │
Phase 6 (整合) ──────────────────────────────────────────┤
Phase 7 (联动) ──────────────────────────────────────────┤
Phase 8 (测试文档) ──────────────────────────────────────┘
```

## 验收清单

- [ ] 配置中心统一入口可访问
- [ ] 数据字典支持 CRUD、导入导出、版本管理
- [ ] 指南文件支持编辑、审核、发布流程
- [ ] 现有配置模块可从配置中心访问
- [ ] 字典条目与业务配置联动正常
- [ ] 审计日志记录完整
