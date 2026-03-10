import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/network/api/order_api.dart';
import 'package:patient_app/features/payment/models/order.dart';
import 'package:patient_app/features/payment/models/order_status.dart';

/// 订单API提供者
final orderApiProvider = Provider<OrderApi>((ref) {
  return OrderApi();
});

/// 订单列表状态
class OrderListState {
  final List<Order> orders;
  final bool isLoading;
  final String? error;
  final int currentPage;
  final bool hasMore;

  const OrderListState({
    this.orders = const [],
    this.isLoading = false,
    this.error,
    this.currentPage = 1,
    this.hasMore = true,
  });

  OrderListState copyWith({
    List<Order>? orders,
    bool? isLoading,
    String? error,
    int? currentPage,
    bool? hasMore,
  }) {
    return OrderListState(
      orders: orders ?? this.orders,
      isLoading: isLoading ?? this.isLoading,
      error: error,
      currentPage: currentPage ?? this.currentPage,
      hasMore: hasMore ?? this.hasMore,
    );
  }
}

/// 订单列表Notifier
class OrderListNotifier extends StateNotifier<OrderListState> {
  final OrderApi _api;

  OrderListNotifier(this._api) : super(const OrderListState());

  /// 加载订单列表
  Future<void> loadOrders({
    int page = 1,
    int pageSize = 20,
    OrderStatus? status,
    bool refresh = false,
  }) async {
    if (refresh) {
      state = state.copyWith(
        orders: [],
        currentPage: 1,
        hasMore: true,
        isLoading: true,
        error: null,
      );
    } else if (state.isLoading) {
      return;
    }

    try {
      final orders = await _api.getOrders(
        page: page,
        pageSize: pageSize,
        status: status,
      );

      state = state.copyWith(
        orders: refresh ? orders : [...state.orders, ...orders],
        isLoading: false,
        currentPage: page,
        hasMore: orders.length == pageSize,
        error: null,
      );
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
    }
  }

  /// 刷新订单列表
  Future<void> refresh({OrderStatus? status}) async {
    await loadOrders(page: 1, status: status, refresh: true);
  }

  /// 加载更多订单
  Future<void> loadMore({OrderStatus? status}) async {
    if (!state.hasMore || state.isLoading) return;

    await loadOrders(
      page: state.currentPage + 1,
      status: status,
    );
  }

  /// 删除订单
  Future<bool> deleteOrder(String orderId) async {
    try {
      await _api.deleteOrder(orderId);
      state = state.copyWith(
        orders: state.orders.where((order) => order.id != orderId).toList(),
      );
      return true;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return false;
    }
  }

  /// 取消订单
  Future<bool> cancelOrder(String orderId) async {
    try {
      await _api.cancelOrder(orderId);
      
      // 更新订单状态
      state = state.copyWith(
        orders: state.orders.map((order) {
          if (order.id == orderId) {
            return order.copyWith(status: OrderStatus.cancelled);
          }
          return order;
        }).toList(),
      );
      
      return true;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return false;
    }
  }

  /// 清空错误信息
  void clearError() {
    state = state.copyWith(error: null);
  }
}

/// 订单列表Provider
final orderListProvider =
    StateNotifierProvider<OrderListNotifier, OrderListState>((ref) {
  final api = ref.watch(orderApiProvider);
  return OrderListNotifier(api);
});

/// 订单详情Provider
final orderDetailProvider =
    FutureProvider.family<Order, String>((ref, orderId) async {
  final api = ref.watch(orderApiProvider);
  return api.getOrderDetail(orderId);
});

/// 订单操作Notifier
class OrderActionNotifier extends StateNotifier<AsyncValue<void>> {
  final OrderApi _api;

  OrderActionNotifier(this._api) : super(const AsyncValue.data(null));

  /// 创建订单
  Future<Order?> createOrder({
    required String productId,
    required String productName,
    String? productImage,
    String? productDesc,
    required double amount,
    String? remark,
  }) async {
    state = const AsyncValue.loading();
    try {
      final order = await _api.createOrder(
        productId: productId,
        productName: productName,
        productImage: productImage,
        productDesc: productDesc,
        amount: amount,
        remark: remark,
      );

      state = const AsyncValue.data(null);
      return order;
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      return null;
    }
  }

  /// 清空状态
  void clear() {
    state = const AsyncValue.data(null);
  }
}

/// 订单操作Provider
final orderActionProvider =
    StateNotifierProvider<OrderActionNotifier, AsyncValue<void>>((ref) {
  final api = ref.watch(orderApiProvider);
  return OrderActionNotifier(api);
});
