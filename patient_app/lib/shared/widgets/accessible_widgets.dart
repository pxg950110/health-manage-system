import 'package:flutter/material.dart';

/// 无障碍按钮组�?/// 
/// 提供完整的屏幕阅读器支持，包括标签和提示
class AccessibleButton extends StatelessWidget {
  /// 无障碍标�?  final String label;
  
  /// 无障碍提示（描述按钮操作结果�?  final String? hint;
  
  /// 点击回调
  final VoidCallback? onPressed;
  
  /// 按钮内容
  final Widget child;
  
  /// 是否启用（用于无障碍状态报告）
  final bool isEnabled;

  const AccessibleButton({
    super.key,
    required this.label,
    this.hint,
    this.onPressed,
    required this.child,
    this.isEnabled = true,
  });

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: true,
      enabled: isEnabled,
      label: label,
      hint: hint,
      child: InkWell(
        onTap: isEnabled ? onPressed : null,
        child: child,
      ),
    );
  }
}

/// 无障碍图片组�?/// 
/// 为图片提供语义化标签，支持屏幕阅读器
class AccessibleImage extends StatelessWidget {
  /// 图片语义标签
  final String semanticLabel;
  
  /// 图片提供�?  final ImageProvider image;
  
  /// 图片适配方式
  final BoxFit fit;
  
  /// 图片宽高
  final double? width;
  final double? height;

  const AccessibleImage({
    super.key,
    required this.semanticLabel,
    required this.image,
    this.fit = BoxFit.cover,
    this.width,
    this.height,
  });

  @override
  Widget build(BuildContext context) {
    return Semantics(
      image: true,
      label: semanticLabel,
      child: Image(
        image: image,
        fit: fit,
        width: width,
        height: height,
      ),
    );
  }
}

/// 无障碍卡片组�?/// 
/// 可点击的卡片，提供完整的无障碍支�?class AccessibleCard extends StatelessWidget {
  /// 卡片标签
  final String label;
  
  /// 卡片提示
  final String? hint;
  
  /// 卡片内容
  final Widget child;
  
  /// 点击回调
  final VoidCallback? onTap;
  
  /// 是否选中（用于列表选择�?  final bool isSelected;

  const AccessibleCard({
    super.key,
    required this.label,
    this.hint,
    required this.child,
    this.onTap,
    this.isSelected = false,
  });

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: onTap != null,
      label: label,
      hint: hint,
      selected: isSelected,
      child: Card(
        child: InkWell(
          onTap: onTap,
          child: child,
        ),
      ),
    );
  }
}

/// 无障碍列表项组件
/// 
/// 用于列表中的可访问项�?class AccessibleListTile extends StatelessWidget {
  /// 标题
  final String title;
  
  /// 副标�?  final String? subtitle;
  
  /// 提示文本
  final String? hint;
  
  /// 前置图标
  final Widget? leading;
  
  /// 后置图标
  final Widget? trailing;
  
  /// 点击回调
  final VoidCallback? onTap;
  
  /// 是否启用
  final bool isEnabled;

  const AccessibleListTile({
    super.key,
    required this.title,
    this.subtitle,
    this.hint,
    this.leading,
    this.trailing,
    this.onTap,
    this.isEnabled = true,
  });

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: onTap != null,
      enabled: isEnabled,
      label: subtitle != null ? '$title, $subtitle' : title,
      hint: hint,
      child: ListTile(
        title: Text(title),
        subtitle: subtitle != null ? Text(subtitle!) : null,
        leading: leading,
        trailing: trailing,
        onTap: isEnabled ? onTap : null,
      ),
    );
  }
}

/// 无障碍文本字�?/// 
/// 提供完整的表单字段无障碍支持
class AccessibleTextField extends StatelessWidget {
  /// 无障碍标�?  final String label;
  
  /// 无障碍提�?  final String? hint;
  
  /// 错误信息
  final String? errorText;
  
  /// 控制�?  final TextEditingController? controller;
  
  /// 输入类型
  final TextInputType? keyboardType;
  
  /// 是否为密码字�?  final bool obscureText;
  
  /// 是否启用
  final bool enabled;
  
  /// 最大行�?  final int? maxLines;
  
  /// 值变化回�?  final ValueChanged<String>? onChanged;
  
  /// 提交回调
  final ValueChanged<String>? onSubmitted;

  const AccessibleTextField({
    super.key,
    required this.label,
    this.hint,
    this.errorText,
    this.controller,
    this.keyboardType,
    this.obscureText = false,
    this.enabled = true,
    this.maxLines = 1,
    this.onChanged,
    this.onSubmitted,
  });

  @override
  Widget build(BuildContext context) {
    return Semantics(
      label: label,
      hint: hint,
      textField: true,
      enabled: enabled,
      value: controller?.text ?? '',
      child: TextField(
        controller: controller,
        keyboardType: keyboardType,
        obscureText: obscureText,
        enabled: enabled,
        maxLines: maxLines,
        decoration: InputDecoration(
          labelText: label,
          hintText: hint,
          errorText: errorText,
          border: const OutlineInputBorder(),
        ),
        onChanged: onChanged,
        onSubmitted: onSubmitted,
      ),
    );
  }
}

/// 无障碍图标按�?/// 
/// 带有语义化标签的图标按钮
class AccessibleIconButton extends StatelessWidget {
  /// 无障碍标�?  final String label;
  
  /// 无障碍提�?  final String? hint;
  
  /// 图标
  final Widget icon;
  
  /// 点击回调
  final VoidCallback? onPressed;
  
  /// 按钮大小
  final double? iconSize;

  const AccessibleIconButton({
    super.key,
    required this.label,
    this.hint,
    required this.icon,
    this.onPressed,
    this.iconSize,
  });

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: true,
      enabled: onPressed != null,
      label: label,
      hint: hint,
      child: IconButton(
        icon: icon,
        iconSize: iconSize,
        onPressed: onPressed,
      ),
    );
  }
}

/// 无障碍开关组�?/// 
/// 带有完整语义支持的开�?class AccessibleSwitch extends StatelessWidget {
  /// 标签
  final String label;
  
  /// 当前�?  final bool value;
  
  /// 值变化回�?  final ValueChanged<bool>? onChanged;
  
  /// 提示文本
  final String? hint;

  const AccessibleSwitch({
    super.key,
    required this.label,
    required this.value,
    this.onChanged,
    this.hint,
  });

  @override
  Widget build(BuildContext context) {
    return Semantics(
      toggled: value,
      label: label,
      hint: hint ?? (value ? '已开启，双击关闭' : '已关闭，双击开�?),
      child: SwitchListTile(
        title: Text(label),
        value: value,
        onChanged: onChanged,
      ),
    );
  }
}

/// 无障碍进度指示器
/// 
/// 提供进度状态的语义化通知
class AccessibleProgressIndicator extends StatelessWidget {
  /// 进度值（0.0-1.0），null表示不确定进�?  final double? value;
  
  /// 无障碍标�?  final String? label;
  
  /// 是否为线性进度条
  final bool isLinear;

  const AccessibleProgressIndicator({
    super.key,
    this.value,
    this.label,
    this.isLinear = false,
  });

  @override
  Widget build(BuildContext context) {
    final progressText = value != null 
        ? '进度�?{(value! * 100).toInt()}%' 
        : '正在加载';
    
    return Semantics(
      label: label ?? progressText,
      value: value != null ? '${(value! * 100).toInt()}%' : null,
      child: isLinear
          ? LinearProgressIndicator(value: value)
          : CircularProgressIndicator(value: value),
    );
  }
}

/// 无障碍标签页
/// 
/// 带有完整语义支持的标签页
class AccessibleTab extends StatelessWidget {
  /// 标签文本
  final String label;
  
  /// 图标
  final Widget? icon;
  
  /// 是否选中
  final bool isSelected;
  
  /// 点击回调
  final VoidCallback? onTap;

  const AccessibleTab({
    super.key,
    required this.label,
    this.icon,
    this.isSelected = false,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: true,
      selected: isSelected,
      label: label,
      hint: isSelected ? '当前页面' : '点击切换到此页面',
      child: InkWell(
        onTap: onTap,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            if (icon != null) icon!,
            Text(label),
          ],
        ),
      ),
    );
  }
}
