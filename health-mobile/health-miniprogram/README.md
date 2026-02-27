# 健康管理小程序

## 项目介绍

健康管理小程序是健康管理系统的患者端应用，为患者提供健康档案查看、随访管理、健康数据记录等功能。

## 技术栈

- 微信小程序原生开发
- ES6+
- WXSS样式

## 目录结构

```
health-miniprogram/
├── app.js                 # 小程序入口
├── app.json               # 小程序配置
├── app.wxss               # 全局样式
├── sitemap.json           # 站点地图
├── pages/                 # 页面
│   ├── index/             # 首页
│   ├── health/            # 健康档案
│   ├── followup/          # 随访管理
│   └── profile/           # 我的
├── components/            # 组件
├── services/              # API服务
│   ├── patient.js         # 患者相关API
│   └── followup.js        # 随访相关API
├── utils/                 # 工具函数
│   ├── request.js         # 请求封装
│   └── util.js            # 通用工具
└── assets/                # 静态资源
    ├── icons/             # 图标
    └── images/            # 图片
```

## 功能模块

### 1. 首页
- 用户信息展示
- 健康概览（血压、血糖、心率、体重）
- 待办事项
- 健康提醒
- 快捷功能入口

### 2. 健康档案
- 健康记录（血压、血糖趋势图）
- 检验报告列表
- 检查报告列表
- 诊断记录时间线

### 3. 随访管理
- 待办随访列表
- 随访执行（填写生命体征、症状）
- 历史随访记录

### 4. 我的
- 个人信息
- 健康信息
- 设置功能
- 退出登录

## 开发指南

### 环境准备

1. 下载并安装 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
2. 注册微信小程序账号
3. 获取 AppID

### 配置

修改 `app.js` 中的 API 地址：

```javascript
globalData: {
  baseUrl: 'https://your-api-domain/api'
}
```

### 运行

1. 打开微信开发者工具
2. 导入项目，选择 `health-miniprogram` 目录
3. 输入 AppID
4. 点击编译运行

## API接口

### 认证
- `POST /auth/wx-login` - 微信登录

### 患者
- `GET /patient/profile` - 获取患者信息
- `GET /patient/health-stats` - 获取健康统计
- `POST /patient/record/blood-pressure` - 记录血压
- `POST /patient/record/blood-sugar` - 记录血糖

### CDR
- `GET /cdr/lab/reports` - 检验报告列表
- `GET /cdr/exam/reports` - 检查报告列表
- `GET /cdr/diagnosis` - 诊断记录

### 随访
- `GET /followup/todo` - 待办随访
- `GET /followup/list` - 随访列表
- `POST /followup/{id}/complete` - 完成随访

## 发布

1. 在微信开发者工具中点击「上传」
2. 登录微信公众平台提交审核
3. 审核通过后发布

## 功能清单

### 已完成功能
- ✅ 用户认证（微信登录、手机号登录）
- ✅ 首页健康概览
- ✅ 健康数据记录（血压、血糖）
- ✅ 问卷填写系统
- ✅ 随访执行功能
- ✅ AI健康咨询
- ✅ 报告列表查看
- ✅ 个人中心

### 待完成功能
- ⏳ 图表展示（趋势图）
- ⏳ 报告详情页
- ⏳ 消息推送

## 版本历史

- v1.0.0 - 初始版本（2026-02-27）
  - 首页健康概览
  - 健康档案查看
  - 随访管理
  - 个人中心
  - 血压/血糖记录
  - 问卷填写
  - 健康咨询
  - 报告查看
