import 'package:equatable/equatable.dart';
import 'order_status.dart';
import 'payment_method.dart';

/// 订单模型
class Order extends Equatable {
  final String id;                // 订单ID
  final String productId;          // 商品ID
  final String productName;        // 商品名称
  final String productImage;       // 商品图片
  final String? productDesc;       // 商品描述
  final double amount;             // 订单金额
  final OrderStatus status;        // 订单状态
  final PaymentMethod? paymentMethod;  // 支付方式
  final DateTime createdAt;        // 创建时间
  final DateTime? paidAt;         // 支付时间
  final DateTime? expiredAt;      // 过期时间
  final String? remark;            // 备注
  final String? transactionId;    // 交易流水号

  const Order({
    required this.id,
    required this.productId,
    required this.productName,
    required this.productImage,
    this.productDesc,
    required this.amount,
    required this.status,
    this.paymentMethod,
    required this.createdAt,
    this.paidAt,
    this.expiredAt,
    this.remark,
    this.transactionId,
  });

  /// 获取状态文本
  String get statusText => status.text;

  /// 获取支付方式文本
  String get paymentMethodText =>
      paymentMethod?.text ?? '未选择';

  /// 格式化的创建时间
  String get formattedCreatedAt =>
      '${createdAt.year}-${createdAt.month.toString().padLeft(2, '0')}-${createdAt.day.toString().padLeft(2, '0')} ${createdAt.hour.toString().padLeft(2, '0')}:${createdAt.minute.toString().padLeft(2, '0')}';

  /// 格式化的金额
  String get formattedAmount => '¥${amount.toStringAsFixed(2)}';

  Order copyWith({
    String? id,
    String? productId,
    String? productName,
    String? productImage,
    String? productDesc,
    double? amount,
    OrderStatus? status,
    PaymentMethod? paymentMethod,
    DateTime? createdAt,
    DateTime? paidAt,
    DateTime? expiredAt,
    String? remark,
    String? transactionId,
  }) {
    return Order(
      id: id ?? this.id,
      productId: productId ?? this.productId,
      productName: productName ?? this.productName,
      productImage: productImage ?? this.productImage,
      productDesc: productDesc ?? this.productDesc,
      amount: amount ?? this.amount,
      status: status ?? this.status,
      paymentMethod: paymentMethod ?? this.paymentMethod,
      createdAt: createdAt ?? this.createdAt,
      paidAt: paidAt ?? this.paidAt,
      expiredAt: expiredAt ?? this.expiredAt,
      remark: remark ?? this.remark,
      transactionId: transactionId ?? this.transactionId,
    );
  }

  factory Order.fromJson(Map<String, dynamic> json) {
    return Order(
      id: json['id'] as String,
      productId: json['productId'] as String,
      productName: json['productName'] as String,
      productImage: json['productImage'] as String,
      productDesc: json['productDesc'] as String?,
      amount: (json['amount'] as num).toDouble(),
      status: OrderStatus.values.firstWhere(
        (e) => e.name == json['status'],
        orElse: () => OrderStatus.unpaid,
      ),
      paymentMethod: json['paymentMethod'] != null
          ? PaymentMethod.values.firstWhere(
              (e) => e.name == json['paymentMethod'],
              orElse: () => PaymentMethod.wechat,
            )
          : null,
      createdAt: DateTime.parse(json['createdAt'] as String),
      paidAt: json['paidAt'] != null
          ? DateTime.parse(json['paidAt'] as String)
          : null,
      expiredAt: json['expiredAt'] != null
          ? DateTime.parse(json['expiredAt'] as String)
          : null,
      remark: json['remark'] as String?,
      transactionId: json['transactionId'] as String?,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'productId': productId,
      'productName': productName,
      'productImage': productImage,
      'productDesc': productDesc,
      'amount': amount,
      'status': status.name,
      'paymentMethod': paymentMethod?.name,
      'createdAt': createdAt.toIso8601String(),
      'paidAt': paidAt?.toIso8601String(),
      'expiredAt': expiredAt?.toIso8601String(),
      'remark': remark,
      'transactionId': transactionId,
    };
  }

  @override
  List<Object?> get props => [
        id,
        productId,
        productName,
        productImage,
        productDesc,
        amount,
        status,
        paymentMethod,
        createdAt,
        paidAt,
        expiredAt,
        remark,
        transactionId,
      ];
}
