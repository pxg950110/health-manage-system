import 'package:patient_app/core/network/api/api_client.dart';
import 'package:patient_app/features/payment/models/payment_method.dart';
import 'package:dio/dio.dart';

/// 支付结果
class PaymentResult {
  final bool success;
  final String? message;
  final String? transactionId;

  PaymentResult({
    required this.success,
    this.message,
    this.transactionId,
  });
}

class PaymentApi {
  final Dio _dio = ApiClient.dio;

  /// 发起支付
  Future<Map<String, dynamic>> initiatePayment({
    required String orderId,
    required PaymentMethod paymentMethod,
  }) async {
    try {
      final response = await _dio.post('/payments', data: {
        'orderId': orderId,
        'paymentMethod': paymentMethod.name,
      });

      return {
        'success': true,
        'paymentData': response.data['data'],
      };
    } catch (e) {
      return {
        'success': false,
        'message': '发起支付失败: $e',
      };
    }
  }

  /// 查询支付状�?  Future<PaymentResult> queryPaymentStatus(String orderId) async {
    try {
      final response = await _dio.get('/payments/$orderId/status');
      final data = response.data['data'];

      return PaymentResult(
        success: data['status'] == 'paid',
        message: data['message'],
        transactionId: data['transactionId'],
      );
    } catch (e) {
      return PaymentResult(
        success: false,
        message: '查询支付状态失�? $e',
      );
    }
  }

  /// 申请退�?  Future<bool> requestRefund({
    required String orderId,
    required double amount,
    String? reason,
  }) async {
    try {
      await _dio.post('/payments/$orderId/refund', data: {
        'amount': amount,
        'reason': reason,
      });
      return true;
    } catch (e) {
      throw Exception('申请退款失�? $e');
    }
  }

  /// 取消支付
  Future<bool> cancelPayment(String orderId) async {
    try {
      await _dio.post('/payments/$orderId/cancel');
      return true;
    } catch (e) {
      throw Exception('取消支付失败: $e');
    }
  }
}
