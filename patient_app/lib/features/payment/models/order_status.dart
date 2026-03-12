/// 订单状态枚�?enum OrderStatus {
  unpaid,    // 待支�?  paid,      // 已支�?  cancelled, // 已取�?  refunded,  // 已退�?  expired,   // 已过�?}

extension OrderStatusExtension on OrderStatus {
  /// 获取状态文�?  String get text {
    switch (this) {
      case OrderStatus.unpaid:
        return '待支�?;
      case OrderStatus.paid:
        return '已支�?;
      case OrderStatus.cancelled:
        return '已取�?;
      case OrderStatus.refunded:
        return '已退�?;
      case OrderStatus.expired:
        return '已过�?;
    }
  }

  /// 是否可以支付
  bool get canPay => this == OrderStatus.unpaid;
}
