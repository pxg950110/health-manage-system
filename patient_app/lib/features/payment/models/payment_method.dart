/// 支付方式枚举
enum PaymentMethod {
  wechat,  // 微信支付
  alipay,  // 支付宝
  balance, // 余额支付
}

extension PaymentMethodExtension on PaymentMethod {
  /// 获取支付方式文本
  String get text {
    switch (this) {
      case PaymentMethod.wechat:
        return '微信支付';
      case PaymentMethod.alipay:
        return '支付宝';
      case PaymentMethod.balance:
        return '余额支付';
    }
  }
}
