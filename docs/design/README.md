# 智慧健康管理平台 - UI 设计稿索引

> 本文档索引了平台所有页面的 UI 设计稿，用于评审和开发参考。

## 设计规范

### 配色方案

| 类型 | 色值 | 用途 |
|------|------|------|
| 主色 | #0EA5E9 | 主按钮、链接、强调元素 |
| 主色渐变 | #0EA5E9 → #06B6D4 | 渐变按钮、装饰 |
| 品牌背景 | #0F172A → #0C4A6E → #164E63 | 品牌区域渐变背景 |
| 成功色 | #52C41A | 成功提示、达标状态 |
| 警告色 | #FAAD14 | 警告提示、中等风险 |
| 错误色 | #F5222D | 错误提示、高风险 |
| 文字主色 | #0F172A | 标题、正文 |
| 文字辅色 | #64748B | 次要文字、占位符 |
| 边框色 | #E2E8F0 | 分割线、边框 |
| 背景色 | #F5F5F5 | 页面背景 |
| 卡片背景 | #FFFFFF | 卡片、表单背景 |

### 字体系统

| 级别 | 大小 | 字重 | 使用场景 |
|------|------|------|----------|
| H1 | 24px | 600 | 页面主标题 |
| H2 | 20px | 600 | 二级标题 |
| H3 | 16px | 600 | 三级标题 |
| Body | 14px | 400 | 正文 |
| Caption | 12px | 400 | 说明文字 |

### 间距系统

| Token | 值 | 用途 |
|-------|---|------|
| space-2 | 8px | 紧凑间距 |
| space-3 | 12px | 小间距 |
| space-4 | 16px | 默认间距 |
| space-6 | 24px | 大间距 |
| space-8 | 32px | 超大间距 |

### 圆角规范

| Token | 值 | 用途 |
|-------|---|------|
| radius-sm | 4px | 小元素 |
| radius-base | 8px | 按钮、输入框 |
| radius-md | 12px | 卡片 |
| radius-lg | 24px | 大卡片 |

---

## 设计稿列表

### 1. 登录模块

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| 登录页 | `frontend/web-admin/public/login-design-final.html` | ✅ 已完成 |
| 登录页规格 | `frontend/web-admin/public/login-design-specification.md` | ✅ 已完成 |
| 注册页 | `frontend/web-admin/public/login-design-1.html` | ✅ 已完成 |

### 2. 患者管理模块

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| 患者列表 | `frontend/web-admin/public/patient-list-design.html` | ✅ 已完成 |
| 患者列表规格 | `frontend/web-admin/public/patient-list-design-spec.html` | ✅ 已完成 |
| 患者详情 | `frontend/web-admin/public/patient-detail-design.html` | ✅ 已完成 |
| 患者详情规格 | `frontend/web-admin/public/patient-detail-design-spec.md` | ✅ 已完成 |

### 3. 慢性病管理模块

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| 慢病列表 | `frontend/web-admin/public/chronic-disease-management-design.html` | ✅ 已完成 |
| 慢病列表规格 | `frontend/web-admin/public/chronic-disease-management-design-spec.html` | ✅ 已完成 |
| 慢病详情 | `frontend/web-admin/public/chronic-disease-detail-design.html` | ✅ 已完成 |

### 4. 随访管理模块

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| 随访列表 | `frontend/web-admin/public/followup-list-design.html` | ✅ 已完成 |
| 随访列表规格 | `frontend/web-admin/public/followup-list-design-spec.html` | ✅ 已完成 |
| 随访执行 | `frontend/web-admin/public/followup-execution-design.html` | ✅ 已完成 |
| 随访执行规格 | `frontend/web-admin/public/followup-execution-design-spec.md` | ✅ 已完成 |

### 5. 问卷管理模块

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| 问卷列表 | `frontend/web-admin/public/questionnaire-list-design.html` | ✅ 已完成 |
| 问卷列表规格 | `frontend/web-admin/public/questionnaire-list-design-spec.html` | ✅ 已完成 |
| 问卷创建 | `frontend/web-admin/public/questionnaire-create-design.html` | ✅ 已完成 |
| 问卷创建规格 | `frontend/web-admin/public/questionnaire-create-design-spec.md` | ✅ 已完成 |

### 6. 健康管理模块

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| 健康预警中心 | `frontend/web-admin/public/health-alert-design.html` | ✅ 已完成 |

### 7. CDR 模块（临床数据中心）

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| CDR 首页 | `frontend/web-admin/public/cdr-homepage-design.html` | ✅ 已完成 |

### 8. 系统设置模块

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| 系统设置（方案1） | `frontend/web-admin/public/settings-designs/settings-design-1.html` | ✅ 已完成 |
| 系统设置（方案2） | `frontend/web-admin/public/settings-designs/settings-design-2.html` | ✅ 已完成 |
| 系统设置（方案3） | `frontend/web-admin/public/settings-designs/settings-design-3.html` | ✅ 已完成 |
| 设计预览索引 | `frontend/web-admin/public/settings-designs/index.html` | ✅ 已完成 |

### 9. 其他功能模块

| 页面 | 文件路径 | 状态 |
|------|----------|------|
| AI 智能分析 | `frontend/web-admin/public/ai-analysis-design.html` | ✅ 已完成 |
| 权限管理 | `frontend/web-admin/public/permission-management-design.html` | ✅ 已完成 |
| 成就中心 | `frontend/web-admin/public/achievement-center-design.html` | ✅ 已完成 |
| 个人中心 | `frontend/web-admin/public/personal-center-design.html` | ✅ 已完成 |

---

## 现有设计文档

以下设计文档在项目初期已创建：

| 文档 | 路径 | 说明 |
|------|------|------|
| 设计系统规范 | `docs/design/design-system.md` | 完整的设计规范 |
| 组件库文档 | `docs/design/component-library.md` | UI 组件定义 |
| 预警中心设计 | `docs/design/alert-center-design.md` | 预警中心详细设计 |
| 健康仪表板设计 | `docs/design/health-dashboard-design.md` | 仪表板设计 |
| AI 聊天设计 | `docs/design/ai-chat-design.md` | AI 聊天界面设计 |
| 游戏化设计 | `docs/design/gamification-design.md` | 激励系统设计 |
| 设计交付文档 | `docs/design/design-handover-package.md` | 设计评审与交付 |

---

## 设计工具

### Pencil MCP 配置

项目已配置 Pencil MCP 服务器，可通过以下配置使用：

```json
{
  "mcpServers": {
    "pencil": {
      "command": "C:\\Users\\Administrator\\.vscode\\extensions\\highagency.pencildev-0.6.35\\out\\mcp-server-windows-x64.exe",
      "args": ["--app", "visual_studio_code"],
      "env": {},
      "type": "stdio"
    }
  }
}
```

### 使用方式

1. **查看设计稿**：直接在浏览器中打开对应的 HTML 文件
2. **开发参考**：参考设计规格文档中的尺寸、颜色、组件定义
3. **Pencil 编辑**：使用 Pencil 桌面应用打开 .pen 文件进行编辑

---

## 设计统计

| 模块 | 设计稿数量 |
|------|-----------|
| 登录模块 | 3 |
| 患者管理 | 4 |
| 慢性病管理 | 3 |
| 随访管理 | 4 |
| 问卷管理 | 4 |
| 健康管理 | 1 |
| CDR 模块 | 1 |
| 系统设置 | 4 |
| 其他功能 | 4 |
| **总计** | **28** |

---

## 更新日志

| 日期 | 更新内容 |
|------|----------|
| 2026-03-24 | 创建所有模块的 UI 设计稿 |
| 2026-03-24 | 配置 Pencil MCP 服务器 |
| 2026-03-24 | 创建设计索引文档 |

---

## 联系方式

如有设计相关问题，请联系项目负责人。
