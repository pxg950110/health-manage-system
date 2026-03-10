/// 订单状态枚举
enum OrderStatus {
  unpaid,    // 待支付
  paid,      // 已支付
  cancelled, // 已取消
  refunded,  // 已退款
  expired,   // 已过期
}

extension OrderStatusExtension on OrderStatus {
  /// 获取状态文本
  String get text {
    switch (this) {
      case OrderStatus.unpaid:
        return '待支付';
      case OrderStatus.paid:
        return '已支付';
      case OrderStatus.cancelled:
        return '已取消';
      case OrderStatus.refunded:
        return '已退款';
      case OrderStatus.expired:
        return '已过期';
    }
  }

  /// 是否可以支付
  bool get canPay => this == OrderStatus.unpaid;
}
