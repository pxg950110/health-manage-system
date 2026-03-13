# 健康管理 App

基于 UniApp 开发的跨平台健康管理应用，支持 iOS、Android、H5 和微信小程序。

## 技术栈

- **框架**: UniApp + Vue 3
- **状态管理**: Pinia
- **UI 组件**: uView UI
- **样式**: SCSS
- **图表**: qiun-ucharts

## 项目结构

```
health-app/
├── api/                 # API 接口
├── components/          # 公共组件
├── pages/               # 页面
│   ├── index/           # 首页
│   ├── login/           # 登录
│   ├── health/          # 健康档案
│   ├── followup/        # 随访管理
│   ├── questionnaire/   # 问卷
│   ├── profile/         # 个人中心
│   ├── record/          # 健康记录
│   ├── consult/         # AI 咨询
│   └── report/          # 检查报告
├── services/            # API 服务
├── store/               # 状态管理
├── utils/               # 工具函数
├── static/              # 静态资源
├── App.vue              # 应用入口
├── main.js              # 主文件
├── manifest.json        # 应用配置
└── pages.json           # 页面配置
```

## 功能模块

### 1. 用户认证
- 手机号验证码登录
- 微信一键登录
- 自动登录

### 2. 首页
- 健康数据概览（血压、血糖、体重）
- 待办事项提醒
- 快捷功能入口
- 健康资讯推送

### 3. 健康档案
- 健康指标趋势图
- 检查报告列表
- 诊断记录时间线
- 健康数据统计

### 4. 健康记录
- 血压记录
- 血糖记录
- 体重记录
- 心率记录
- 数据趋势分析

### 5. 随访管理
- 待办随访列表
- 随访详情查看
- 随访表单填写
- 随访历史记录

### 6. 问卷系统
- 问卷列表
- 问卷填写
- 多种题型支持（单选、多选、填空、评分）
- 问卷提交与保存

### 7. AI 咨询
- 智能健康问答
- 快捷问题推荐
- 对话历史记录

### 8. 检查报告
- 检验报告查看
- 检查报告查看
- 报告详情展示
- 报告搜索筛选

### 9. 个人中心
- 个人信息管理
- 健康信息编辑
- 健康标签管理
- 设备绑定
- 设置

## 开发指南

### 环境要求

- Node.js >= 16
- HBuilderX 或 Vue CLI

### 安装依赖

```bash
npm install
```

### 运行项目

```bash
# H5
npm run dev

# 微信小程序
npm run dev:mp-weixin

# App
npm run dev:app
```

### 构建发布

```bash
# H5
npm run build:h5

# 微信小程序
npm run build:mp-weixin

# App
npm run build:app
```

## 配置说明

### API 地址

修改 `utils/request.js` 中的 `BASE_URL_CONFIG`：

```javascript
const BASE_URL_CONFIG = 'https://your-api-domain/api'
```

### 页面配置

在 `pages.json` 中配置页面路由和导航栏样式。

### Tab Bar

在 `pages.json` 中配置底部导航栏。

## API 服务

### 认证服务
- `loginWithPhone()` - 手机号登录
- `loginWithWechat()` - 微信登录
- `sendSmsCode()` - 发送验证码

### 患者服务
- `getProfile()` - 获取患者信息
- `getHealthStats()` - 获取健康统计
- `recordBloodPressure()` - 记录血压
- `recordBloodSugar()` - 记录血糖
- `recordWeight()` - 记录体重

### 随访服务
- `getTodoList()` - 获取待办随访
- `getList()` - 获取随访列表
- `complete()` - 完成随访

### 问卷服务
- `getTemplates()` - 获取问卷模板
- `fillQuestionnaire()` - 填写问卷
- `submitQuestionnaire()` - 提交问卷

### CDR 服务
- `getLabReports()` - 获取检验报告
- `getExamReports()` - 获取检查报告
- `getDiagnoses()` - 获取诊断记录

### AI 服务
- `chat()` - AI 对话
- `getChatHistory()` - 获取对话历史

## 状态管理

### 用户状态 (store/user.js)
- `token` - 登录令牌
- `userInfo` - 用户信息
- `hasLogin` - 登录状态

### 健康状态 (store/health.js)
- `healthStats` - 健康统计
- `bloodPressureRecords` - 血压记录
- `bloodSugarRecords` - 血糖记录
- `weightRecords` - 体重记录

## 样式规范

项目使用 SCSS 编写样式，遵循以下规范：

- 使用 BEM 命名规范
- 颜色使用 CSS 变量
- 间距使用统一变量
- 响应式单位使用 rpx

## 发布流程

### H5

1. 运行构建命令
2. 将 `dist/build/h5` 目录部署到服务器

### 微信小程序

1. 运行构建命令
2. 使用微信开发者工具打开 `dist/build/mp-weixin`
3. 上传代码
4. 提交审核

### App

1. 运行构建命令
2. 使用 HBuilderX 云打包或本地打包
3. 提交到应用商店

## 版本历史

- v1.0.0 (2024-02-27)
  - 初始版本发布
  - 完成所有核心功能

## 许可证

MIT License
