# 健康管理系统设计系统规范

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档版本 | v1.0 |
| 创建日期 | 2024-01-01 |
| 作者 | UI设计师A |
| 最后更新 | 2024-01-01 |

## 1. 设计原则

### 1.1 核心原则

| 原则 | 说明 | 应用场景 |
|------|------|----------|
| 清晰优先 | 健康数据需要清晰易读 | 数据展示、数值显示 |
| 简洁高效 | 减少认知负担，快速定位信息 | 列表、详情页 |
| 专业可信 | 医疗系统需要传递专业感 | 整体风格 |
| 温暖关怀 | 关爱患者的情感温度 | 提示语、空状态 |
| 一致性 | 跨页面交互和视觉一致 | 所有界面 |

### 1.2 设计决策

- **布局**: 使用模块化卡片布局，便于信息组织
- **导航**: 侧边栏主导航 + 顶部辅助导航
- **反馈**: 及时响应用户操作，提供明确反馈
- **容错**: 重要操作需二次确认，支持撤销

## 2. 色彩系统

### 2.1 主色调（Primary）

健康系统主色调采用医疗蓝与生命绿结合：

```css
/* 主色 Primary */
--primary-50: #E3F2FF;
--primary-100: #BAE7FF;
--primary-200: #91D5FF;
--primary-300: #69C2FF;
--primary-400: #40AFFf;
--primary-500: #1890FF;  /* 主色 */
--primary-600: #096DD9;
--primary-700: #0050B3;
--primary-800: #003A8C;
--primary-900: #002766;

/* 成功色 Success */
--success-50: #D9F7BE;
--success-500: #52C41A;
--success-700: #389E0D;

/* 警告色 Warning */
--warning-50: #FFE7BA;
--warning-500: #FAAD14;
--warning-700: #D48806;

/* 错误色 Error */
--error-50: #FFCCC7;
--error-500: #FF4D4F;
--error-700: #CF1322;

/* 信息色 Info */
--info-50: #BAE7FF;
--info-500: #1890FF;
--info-700: #0050B3;
```

### 2.2 预警等级色彩

| 等级 | 色值 | CSS变量 | 使用场景 |
|------|------|---------|----------|
| P0 紧急 | #FF4D4F | `--alert-p0` | 重度异常预警 |
| P1 重要 | #FAAD14 | `--alert-p1` | 中度异常预警 |
| P2 一般 | #1890FF | `--alert-p2` | 轻度异常预警 |
| P3 提示 | #52C41A | `--alert-p3` | 信息提示预警 |

### 2.3 中性色（Neutral）

```css
/* 文字颜色 */
--text-primary: #262626;     /* 主要文字 */
--text-secondary: #595959;   /* 次要文字 */
--text-tertiary: #8C8C8C;    /* 辅助文字 */
--text-placeholder: #BFBFBF; /* 占位文字 */
--text-disabled: #D9D9D9;    /* 禁用文字 */

/* 背景颜色 */
--bg-primary: #FFFFFF;       /* 主背景 */
--bg-secondary: #FAFAFA;     /* 次级背景 */
--bg-tertiary: #F5F5F5;      /* 三级背景 */
--bg-hover: #F0F0F0;         /* 悬停背景 */

/* 边框颜色 */
--border-primary: #D9D9D9;   /* 主边框 */
--border-secondary: #F0F0F0; /* 次边框 */
--border-split: #F0F0F0;     /* 分割线 */
```

### 2.4 特殊色彩

```css
/* 健康状态色 */
--health-excellent: #52C41A; /* 优秀 */
--health-good: #1890FF;      /* 良好 */
--health-fair: #FAAD14;      /* 一般 */
--health-poor: #FF4D4F;      /* 较差 */

/* 数据可视化色板 */
--chart-color-1: #1890FF;
--chart-color-2: #13C2C2;
--chart-color-3: #2FC25B;
--chart-color-4: #FACC14;
--chart-color-5: #F04864;
--chart-color-6: #8543E0;
```

## 3. 字体系统

### 3.1 字体家族

```css
/* 字体家族 */
--font-family-base: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto,
                   'Helvetica Neue', Arial, 'PingFang SC', 'Hiragino Sans GB',
                   'Microsoft YaHei', sans-serif;

--font-family-code: 'SF Mono', Monaco, 'Cascadia Code', 'Roboto Mono',
                   Consolas, 'Courier New', monospace;
```

### 3.2 字体大小

| 级别 | 大小 | 行高 | 用途 |
|------|------|------|------|
| H1 | 32px | 1.3 | 页面标题 |
| H2 | 24px | 1.35 | 区块标题 |
| H3 | 18px | 1.4 | 卡片标题 |
| H4 | 16px | 1.5 | 小标题 |
| Body Large | 16px | 1.5 | 重要正文 |
| Body | 14px | 1.5 | 常规正文 |
| Body Small | 12px | 1.5 | 辅助文字 |
| Caption | 12px | 1.4 | 说明文字 |

### 3.3 字重

```css
--font-weight-light: 300;
--font-weight-normal: 400;
--font-weight-medium: 500;
--font-weight-semibold: 600;
--font-weight-bold: 700;
```

### 3.4 字体样式

```css
/* 标题样式 */
.text-h1 { font-size: 32px; line-height: 1.3; font-weight: 600; }
.text-h2 { font-size: 24px; line-height: 1.35; font-weight: 600; }
.text-h3 { font-size: 18px; line-height: 1.4; font-weight: 600; }
.text-h4 { font-size: 16px; line-height: 1.5; font-weight: 600; }

/* 正文样式 */
.text-body-large { font-size: 16px; line-height: 1.5; font-weight: 400; }
.text-body { font-size: 14px; line-height: 1.5; font-weight: 400; }
.text-body-small { font-size: 12px; line-height: 1.5; font-weight: 400; }

/* 辅助样式 */
.text-caption { font-size: 12px; line-height: 1.4; font-weight: 400; }
```

## 4. 间距系统

### 4.1 基础间距

采用 4px 基准间距系统：

```css
--space-0: 0;
--space-1: 4px;
--space-2: 8px;
--space-3: 12px;
--space-4: 16px;
--space-5: 20px;
--space-6: 24px;
--space-7: 28px;
--space-8: 32px;
--space-10: 40px;
--space-12: 48px;
--space-16: 64px;
--space-20: 80px;
--space-24: 96px;
```

### 4.2 间距应用

| 场景 | 间距值 | 说明 |
|------|--------|------|
| 组件内部间距 | 12px-16px | padding: var(--space-3) |
| 组件间间距 | 16px-24px | margin: var(--space-4) |
| 页面边距 | 24px | page padding |
| 区块间距 | 32px-48px | section gap |
| 卡片内边距 | 16px-20px | card padding |

## 5. 圆角和阴影

### 5.1 圆角

```css
--radius-none: 0;
--radius-sm: 2px;
--radius-base: 4px;
--radius-md: 8px;
--radius-lg: 12px;
--radius-xl: 16px;
--radius-full: 50%;
```

| 组件 | 圆角值 |
|------|--------|
| Button | 4px |
| Input | 4px |
| Card | 8px |
| Modal | 12px |
| Avatar | 50% |

### 5.2 阴影

```css
--shadow-1: 0 1px 2px 0 rgba(0, 0, 0, 0.03);
--shadow-2: 0 1px 3px 0 rgba(0, 0, 0, 0.1), 0 1px 2px 0 rgba(0, 0, 0, 0.06);
--shadow-3: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
--shadow-4: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
--shadow-5: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
```

| 场景 | 阴影值 |
|------|--------|
| Button hover | --shadow-2 |
| Card | --shadow-2 |
| Dropdown | --shadow-3 |
| Modal | --shadow-4 |
| Tooltip | --shadow-3 |

## 6. 图标系统

### 6.1 图标规范

| 属性 | 规范 |
|------|------|
| 图标源 | Remix Icon / 自定义 |
| 网格 | 24x24 px |
| 线宽 | 2px |
| 圆角 | 2px |

### 6.2 常用图标

| 类别 | 图标 |
|------|------|
| 导航 | home, dashboard, user, settings |
| 操作 | search, add, edit, delete, download |
| 状态 | check, close, warning, error, info |
| 医疗 | heartbeat, activity, medicine, stethoscope |
| 健康 | blood-pressure, blood-glucose, weight, height |

## 7. 组件样式指南

### 7.1 按钮（Button）

```css
/* 尺寸 */
.btn--sm { height: 28px; padding: 0 12px; font-size: 12px; }
.btn--md { height: 32px; padding: 0 16px; font-size: 14px; }
.btn--lg { height: 40px; padding: 0 24px; font-size: 16px; }

/* 类型 */
.btn--primary { background: var(--primary-500); color: #fff; }
.btn--default { background: #fff; border: 1px solid var(--border-primary); }
.btn--danger { background: var(--error-500); color: #fff; }
.btn--link { background: transparent; color: var(--primary-500); }

/* 状态 */
.btn:hover { opacity: 0.85; }
.btn:active { opacity: 0.95; }
.btn:disabled { opacity: 0.5; cursor: not-allowed; }
```

### 7.2 输入框（Input）

```css
.input {
  height: 32px;
  padding: 0 12px;
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-base);
  font-size: 14px;
}

.input:focus {
  border-color: var(--primary-500);
  outline: none;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.input--error {
  border-color: var(--error-500);
}
```

### 7.3 卡片（Card）

```css
.card {
  background: #fff;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-2);
  padding: 20px;
}

.card--hover:hover {
  box-shadow: var(--shadow-3);
}
```

### 7.4 标签（Tag）

```css
.tag {
  display: inline-flex;
  align-items: center;
  height: 24px;
  padding: 0 8px;
  border-radius: 2px;
  font-size: 12px;
}

.tag--p0 { background: rgba(255, 77, 79, 0.1); color: var(--error-500); }
.tag--p1 { background: rgba(250, 173, 20, 0.1); color: var(--warning-500); }
.tag--p2 { background: rgba(24, 144, 255, 0.1); color: var(--primary-500); }
.tag--p3 { background: rgba(82, 196, 26, 0.1); color: var(--success-500); }
```

### 7.5 预警卡片（AlertCard）

```css
.alert-card {
  background: #fff;
  border-left: 4px solid;
  border-radius: var(--radius-base);
  padding: 16px;
  box-shadow: var(--shadow-2);
}

.alert-card--p0 { border-left-color: var(--alert-p0); }
.alert-card--p1 { border-left-color: var(--alert-p1); }
.alert-card--p2 { border-left-color: var(--alert-p2); }
.alert-card--p3 { border-left-color: var(--alert-p3); }

.alert-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.alert-card__level {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 12px;
  font-weight: 500;
}

.alert-card__level--p0 { background: var(--alert-p0); color: #fff; }
.alert-card__level--p1 { background: var(--alert-p1); color: #fff; }
.alert-card__level--p2 { background: var(--alert-p2); color: #fff; }
.alert-card__level--p3 { background: var(--alert-p3); color: #fff; }
```

## 8. 布局系统

### 8.1 网格系统

```css
.container {
  width: 100%;
  max-width: 1440px;
  margin: 0 auto;
  padding: 0 24px;
}

.row {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -12px;
}

.col {
  flex: 1;
  padding: 0 12px;
}

/* 响应式断点 */
--breakpoint-sm: 576px;
--breakpoint-md: 768px;
--breakpoint-lg: 992px;
--breakpoint-xl: 1200px;
--breakpoint-xxl: 1600px;
```

### 8.2 页面布局

```
┌─────────────────────────────────────────────────────────────┐
│                        Header (60px)                        │
├─────────┬───────────────────────────────────────────────────┤
│         │                                                   │
│ Sidebar │                Main Content                       │
│ (240px) │                                                   │
│         │                                                   │
│         │                                                   │
└─────────┴───────────────────────────────────────────────────┘
```

### 8.3 卡片布局

```css
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}
```

## 9. 响应式设计

### 9.1 断点

| 断点 | 屏幕宽度 | 设备 |
|------|----------|------|
| sm | < 576px | 手机竖屏 |
| md | ≥ 576px | 手机横屏 |
| lg | ≥ 768px | 平板 |
| xl | ≥ 992px | 桌面 |
| xxl | ≥ 1200px | 大屏 |

### 9.2 响应式适配

```css
/* 移动端优先 */
.component {
  /* 移动端样式 */
}

@media (min-width: 768px) {
  .component {
    /* 平板及以上样式 */
  }
}

@media (min-width: 992px) {
  .component {
    /* 桌面及以上样式 */
  }
}
```

## 10. 动画

### 10.1 缓动函数

```css
--ease-in-out: cubic-bezier(0.645, 0.045, 0.355, 1);
--ease-out: cubic-bezier(0.215, 0.61, 0.355, 1);
--ease-in: cubic-bezier(0.55, 0.055, 0.675, 0.19);
--ease-out-back: cubic-bezier(0.12, 0.4, 0.29, 1.46);
```

### 10.2 动画时长

```css
--duration-fast: 150ms;
--duration-base: 200ms;
--duration-slow: 300ms;
```

### 10.3 常用动画

```css
/* 淡入淡出 */
.fade-enter-active, .fade-leave-active {
  transition: opacity var(--duration-base);
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

/* 滑动 */
.slide-enter-active, .slide-leave-active {
  transition: transform var(--duration-base);
}
.slide-enter-from {
  transform: translateY(-100%);
}
.slide-leave-to {
  transform: translateY(100%);
}
```

## 11. 无障碍

### 11.1 颜色对比度

所有文字与背景的对比度需符合 WCAG 2.1 AA 标准：
- 正常文字：对比度 ≥ 4.5:1
- 大文字（18px+）：对比度 ≥ 3:1

### 11.2 键盘导航

- 所有交互元素需支持键盘操作
- Tab 顺序符合视觉顺序
- 焦点状态清晰可见

### 11.3 屏幕阅读器

- 图片需提供 alt 文本
- 表单元素需关联 label
- 语义化 HTML 结构

## 12. 版本历史

| 版本 | 日期 | 作者 | 变更说明 |
|------|------|------|----------|
| v1.0 | 2024-01-01 | UI设计师A | 初始版本 |
