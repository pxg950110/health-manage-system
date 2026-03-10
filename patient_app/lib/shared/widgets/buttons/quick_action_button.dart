import 'package:flutter/material.dart';

/// 快捷功能按钮组件
class QuickActionButton extends StatelessWidget {
  final IconData icon;
  final String label;
  final VoidCallback onTap;
  final Color? backgroundColor;
  final Color? iconColor;
  final double iconSize;
  final double fontSize;

  const QuickActionButton({
    super.key,
    required this.icon,
    required this.label,
    required this.onTap,
    this.backgroundColor,
    this.iconColor,
    this.iconSize = 28,
    this.fontSize = 12,
  });

  @override
  Widget build(BuildContext context) {
    final primaryColor = Theme.of(context).colorScheme.primary;
    final bgColor = backgroundColor ?? primaryColor.withOpacity(0.1);
    final fgColor = iconColor ?? primaryColor;

    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(12),
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 16),
        decoration: BoxDecoration(
          color: bgColor,
          borderRadius: BorderRadius.circular(12),
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(
              icon,
              color: fgColor,
              size: iconSize,
            ),
            const SizedBox(height: 8),
            Text(
              label,
              style: TextStyle(
                fontSize: fontSize,
                color: fgColor,
                fontWeight: FontWeight.w500,
              ),
              textAlign: TextAlign.center,
            ),
          ],
        ),
      ),
    );
  }
}

/// 快捷功能按钮组（用于展示一组快捷功能）
class QuickActionGrid extends StatelessWidget {
  final List<QuickActionItem> actions;
  final int crossAxisCount;
  final double spacing;

  const QuickActionGrid({
    super.key,
    required this.actions,
    this.crossAxisCount = 4,
    this.spacing = 16,
  });

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceAround,
        children: actions
            .map((action) => Expanded(
                  child: Padding(
                    padding: EdgeInsets.symmetric(horizontal: spacing / 4),
                    child: QuickActionButton(
                      icon: action.icon,
                      label: action.label,
                      onTap: action.onTap,
                      backgroundColor: action.backgroundColor,
                      iconColor: action.iconColor,
                    ),
                  ),
                ))
            .toList(),
      ),
    );
  }
}

/// 快捷功能项数据类
class QuickActionItem {
  final IconData icon;
  final String label;
  final VoidCallback onTap;
  final Color? backgroundColor;
  final Color? iconColor;

  const QuickActionItem({
    required this.icon,
    required this.label,
    required this.onTap,
    this.backgroundColor,
    this.iconColor,
  });
}
