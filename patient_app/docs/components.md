# 组件库说明

## 概述

本项目封装了一套通用的 UI 组件库，遵循以下设计原则：

- 统一的设计风格
- 可复用性
- 易于定制
- 类型安全

## 组件分类

```
lib/shared/widgets/
├── buttons/     # 按钮组件
├── inputs/      # 输入组件
└── cards/       # 卡片组件
```

## 按钮组件

### PrimaryButton - 主按钮

用于主要操作，如登录、提交等。

```dart
PrimaryButton(
  text: '登录',
  onPressed: () => handleLogin(),
  isLoading: _isLoading,
  icon: Icons.login,
)
```

属性：
- `text`: 按钮文字
- `onPressed`: 点击回调
- `isLoading`: 显示加载状态
- `isDisabled`: 禁用状态
- `width` / `height`: 尺寸
- `icon`: 图标
- `backgroundColor`: 背景色
- `textColor`: 文字颜色

### SecondaryButton - 次级按钮

用于次要操作。

```dart
SecondaryButton(
  text: '取消',
  onPressed: () => Navigator.pop(context),
)
```

### TextButtonWidget - 文字按钮

用于链接、文字操作。

```dart
TextButtonWidget(
  text: '忘记密码？',
  onPressed: () => showResetPassword(),
)
```

### IconButtonWidget - 图标按钮

用于图标操作。

```dart
IconButtonWidget(
  icon: Icons.settings,
  onPressed: () => openSettings(),
  backgroundColor: Colors.grey[200],
)
```

## 输入组件

### AppTextField - 通用输入框

基础输入组件，支持各种配置。

```dart
AppTextField(
  label: '用户名',
  hint: '请输入用户名',
  controller: _controller,
  validator: (value) {
    if (value?.isEmpty ?? true) return '请输入用户名';
    return null;
  },
)
```

### PhoneTextField - 手机号输入框

自动添加 +86 前缀，内置验证。

```dart
PhoneTextField(
  controller: _phoneController,
  label: '手机号',
)
```

### PasswordTextField - 密码输入框

自动切换密码可见性。

```dart
PasswordTextField(
  controller: _passwordController,
  label: '密码',
  onSubmitted: (value) => handleLogin(),
)
```

### VerifyCodeTextField - 验证码输入框

集成发送验证码功能。

```dart
VerifyCodeTextField(
  controller: _codeController,
  onSendCode: () => sendCode(),
  isCounting: _isCounting,
  countdown: _countdown,
)
```

### SearchTextField - 搜索输入框

带搜索图标和清除按钮。

```dart
SearchTextField(
  hint: '搜索医院、医生',
  onChanged: (value) => search(value),
)
```

## 卡片组件

### InfoCard - 信息卡片

基础卡片组件。

```dart
InfoCard(
  title: '内科门诊',
  subtitle: '张医生 · 上午',
  leading: Icon(Icons.local_hospital),
  trailing: Icon(Icons.chevron_right),
  onTap: () => navigateToDetail(),
)
```

### ListItemCard - 列表项卡片

用于列表中的每一项。

```dart
ListItemCard(
  title: '设置',
  leading: Icon(Icons.settings),
  trailing: Icon(Icons.chevron_right),
  onTap: () => openSettings(),
)
```

### StatCard - 统计卡片

展示统计数据。

```dart
StatCard(
  title: '今日步数',
  value: '8,542',
  unit: '步',
  icon: Icons.directions_walk,
  subtitle: '目标 10,000 步',
)
```

### StatusCard - 状态卡片

展示状态信息。

```dart
StatusCard(
  title: '预约状态',
  status: '待就诊',
  statusColor: Colors.orange,
  description: '请于 2026-03-15 上午就诊',
  action: TextButton(child: Text('查看详情')),
)
```

### EmptyStateCard - 空状态卡片

展示空状态或错误状态。

```dart
EmptyStateCard(
  title: '暂无数据',
  subtitle: '点击下方按钮添加',
  icon: Icons.inbox,
  actionText: '添加数据',
  onAction: () => addData(),
)
```

## 主题配置

组件遵循 AppTheme 中的配置：

```dart
// 颜色
AppTheme.primaryColor
AppTheme.successColor
AppTheme.warningColor
AppTheme.errorColor

// 圆角
AppTheme.borderRadiusSmall   // 4.0
AppTheme.borderRadiusMedium  // 8.0
AppTheme.borderRadiusLarge   // 12.0

// 间距
AppTheme.spacingSmall   // 8.0
AppTheme.spacingMedium  // 16.0
AppTheme.spacingLarge   // 24.0

// 字体
AppTheme.fontSmall   // 12.0
AppTheme.fontMedium  // 14.0
AppTheme.fontLarge   // 16.0
```

## 使用示例

### 登录表单

```dart
Form(
  child: Column(
    children: [
      PhoneTextField(controller: _phoneController),
      SizedBox(height: 16),
      PasswordTextField(controller: _passwordController),
      SizedBox(height: 24),
      PrimaryButton(
        text: '登录',
        isLoading: _isLoading,
        onPressed: handleLogin,
      ),
    ],
  ),
)
```

### 列表页面

```dart
ListView(
  children: [
    InfoCard(
      title: '内科门诊',
      subtitle: '张医生 · 2026-03-15',
      onTap: () => navigateToDetail(),
    ),
    InfoCard(
      title: '外科门诊',
      subtitle: '李医生 · 2026-03-16',
      onTap: () => navigateToDetail(),
    ),
  ],
)
```

### 空状态

```dart
if (appointments.isEmpty)
  EmptyStateCard(
    title: '暂无预约',
    subtitle: '点击下方按钮预约挂号',
    icon: Icons.calendar_today,
    actionText: '立即预约',
    onAction: () => navigateToAppointment(),
  )
else
  AppointmentList(appointments),
```

## 扩展组件

### 创建新组件

1. 在对应目录创建文件
2. 继承 StatelessWidget 或 StatefulWidget
3. 使用 Theme.of(context) 获取主题
4. 导出在 widgets.dart 中

```dart
// lib/shared/widgets/buttons/custom_button.dart
class CustomButton extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Container(/* ... */);
  }
}
```

## 最佳实践

1. **使用 Theme**：从 Theme.of(context) 获取颜色、字体等
2. **可配置性**：提供足够的属性供定制
3. **默认值**：提供合理的默认值
4. **文档注释**：添加 dartdoc 注释
5. **示例**：在文档中提供使用示例
