import 'package:patient_app/core/network/api/api_client.dart';
import 'package:patient_app/features/payment/models/order.dart';
import 'package:dio/dio.dart';

class OrderApi {
  final Dio _dio = ApiClient.dio;

  /// 获取订单列表
  Future<List<Order>> getOrders({
    int page = 1,
    int pageSize = 20,
    OrderStatus? status,
  }) async {
    try {
      final response = await _dio.get('/orders', queryParameters: {
        'page': page,
        'pageSize': pageSize,
        if (status != null) 'status': status.name,
      });

      final List<dynamic> data = response.data['data'];
      return data.map((json) => Order.fromJson(json)).toList();
    } catch (e) {
      throw Exception('获取订单列表失败: $e');
    }
  }

  /// 获取订单详情
  Future<Order> getOrderDetail(String orderId) async {
    try {
      final response = await _dio.get('/orders/$orderId');
      return Order.fromJson(response.data['data']);
    } catch (e) {
      throw Exception('获取订单详情失败: $e');
    }
  }

  /// 创建订单
  Future<Order> createOrder({
    required String productId,
    required String productName,
    String? productImage,
    String? productDesc,
    required double amount,
    String? remark,
  }) async {
    try {
      final response = await _dio.post('/orders', data: {
        'productId': productId,
        'productName': productName,
        'productImage': productImage,
        'productDesc': productDesc,
        'amount': amount,
        'remark': remark,
      });

      return Order.fromJson(response.data['data']);
    } catch (e) {
      throw Exception('创建订单失败: $e');
    }
  }

  /// 取消订单
  Future<bool> cancelOrder(String orderId) async {
    try {
      await _dio.put('/orders/$orderId/cancel');
      return true;
    } catch (e) {
      throw Exception('取消订单失败: $e');
    }
  }

  /// 删除订单
  Future<bool> deleteOrder(String orderId) async {
    try {
      await _dio.delete('/orders/$orderId');
      return true;
    } catch (e) {
      throw Exception('删除订单失败: $e');
    }
  }
}
