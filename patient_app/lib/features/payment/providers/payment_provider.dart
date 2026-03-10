import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/network/api/payment_api.dart';
import 'package:patient_app/features/payment/models/payment_method.dart';
import 'package:patient_app/features/payment/services/alipay_service.dart';
import 'package:patient_app/features/payment/services/wechat_payment_service.dart';

/// 支付API提供者
final paymentApiProvider = Provider<PaymentApi>((ref) {
  return PaymentApi();
});

/// 微信支付服务提供者
final weChatPaymentServiceProvider = Provider<WeChatPaymentService>((ref) {
  return WeChatPaymentService();
});

/// 支付宝服务提供者
final alipayServiceProvider = Provider<AlipayService>((ref) {
  return AlipayService();
});

/// 支付状态
class PaymentState {
  final bool isProcessing;
  final String? error;
  final String? transactionId;

  const PaymentState({
    this.isProcessing = false,
    this.error,
    this.transactionId,
  });

  PaymentState copyWith({
    bool? isProcessing,
    String? error,
    String? transactionId,
  }) {
    return PaymentState(
      isProcessing: isProcessing ?? this.isProcessing,
      error: error,
      transactionId: transactionId,
    );
  }
}

/// 支付Notifier
class PaymentNotifier extends StateNotifier<PaymentState> {
  final PaymentApi _api;
  final WeChatPaymentService _wechatService;
  final AlipayService _alipayService;

  PaymentNotifier(this._api, this._wechatService, this._alipayService)
      : super(const PaymentState());

  /// 发起支付
  Future<bool> pay({
    required String orderId,
    required PaymentMethod paymentMethod,
  }) async {
    state = state.copyWith(
      isProcessing: true,
      error: null,
    );

    try {
      // 1. 调用后端API获取支付参数
      final result = await _api.initiatePayment(
        orderId: orderId,
        paymentMethod: paymentMethod,
      );

      if (!result['success']) {
        throw Exception(result['message']);
      }

      final paymentData = result['paymentData'] as Map<String, dynamic>;

      // 2. 根据支付方式调用对应的支付SDK
      bool paymentSuccess = false;

      switch (paymentMethod) {
        case PaymentMethod.wechat:
          paymentSuccess = await _payWithWeChat(paymentData);
          break;
        case PaymentMethod.alipay:
          paymentSuccess = await _payWithAlipay(paymentData);
          break;
        case PaymentMethod.balance:
          paymentSuccess = await _payWithBalance(orderId);
          break;
      }

      if (paymentSuccess) {
        // 3. 查询支付状态确认
        final queryResult = await _api.queryPaymentStatus(orderId);
        
        state = state.copyWith(
          isProcessing: false,
          transactionId: queryResult.transactionId,
        );
        
        return queryResult.success;
      } else {
        state = state.copyWith(
          isProcessing: false,
          error: '支付失败',
        );
        return false;
      }
    } catch (e) {
      state = state.copyWith(
        isProcessing: false,
        error: e.toString(),
      );
      return false;
    }
  }

  /// 微信支付
  Future<bool> _payWithWeChat(Map<String, dynamic> paymentData) async {
    try {
      final success = await _wechatService.pay(
        appId: paymentData['appId'],
        partnerId: paymentData['partnerId'],
        prepayId: paymentData['prepayId'],
        package: paymentData['package'],
        nonceStr: paymentData['nonceStr'],
        timeStamp: paymentData['timeStamp'],
        sign: paymentData['sign'],
      );

      return success;
    } catch (e) {
      state = state.copyWith(error: '微信支付失败: $e');
      return false;
    }
  }

  /// 支付宝支付
  Future<bool> _payWithAlipay(Map<String, dynamic> paymentData) async {
    try {
      final orderInfo = paymentData['orderInfo'] as String;
      final success = await _alipayService.pay(orderInfo: orderInfo);

      return success;
    } catch (e) {
      state = state.copyWith(error: '支付宝支付失败: $e');
      return false;
    }
  }

  /// 余额支付
  Future<bool> _payWithBalance(String orderId) async {
    try {
      // 余额支付直接调用后端API，不需要第三方支付SDK
      final response = await _api.initiatePayment(
        orderId: orderId,
        paymentMethod: PaymentMethod.balance,
      );

      return response['success'] == true;
    } catch (e) {
      state = state.copyWith(error: '余额支付失败: $e');
      return false;
    }
  }

  /// 取消支付
  Future<bool> cancelPayment(String orderId) async {
    try {
      await _api.cancelPayment(orderId);
      state = const PaymentState();
      return true;
    } catch (e) {
      state = state.copyWith(error: '取消支付失败: $e');
      return false;
    }
  }

  /// 申请退款
  Future<bool> requestRefund({
    required String orderId,
    required double amount,
    String? reason,
  }) async {
    try {
      await _api.requestRefund(
        orderId: orderId,
        amount: amount,
        reason: reason,
      );
      return true;
    } catch (e) {
      state = state.copyWith(error: '申请退款失败: $e');
      return false;
    }
  }

  /// 清空状态
  void clearState() {
    state = const PaymentState();
  }

  /// 清空错误
  void clearError() {
    state = state.copyWith(error: null);
  }
}

/// 支付Provider
final paymentProvider =
    StateNotifierProvider<PaymentNotifier, PaymentState>((ref) {
  final api = ref.watch(paymentApiProvider);
  final wechatService = ref.watch(weChatPaymentServiceProvider);
  final alipayService = ref.watch(alipayServiceProvider);
  return PaymentNotifier(api, wechatService, alipayService);
});
