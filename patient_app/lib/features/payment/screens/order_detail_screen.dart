import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../providers/order_provider.dart';
import '../providers/payment_provider.dart';
import '../models/order_status.dart';
import '../../payment/models/payment_method.dart';

class OrderDetailScreen extends ConsumerWidget {
  final String orderId;

  const OrderDetailScreen({
    super.key,
    required this.orderId,
  });

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final orderAsync = ref.watch(orderDetailProvider(orderId));

    return Scaffold(
      appBar: AppBar(
        title: const Text('订单详情'),
        actions: [
          IconButton(
            icon: const Icon(Icons.share),
            onPressed: () {
              _showShareDialog(context);
            },
            tooltip: '分享订单',
          ),
        ],
      ),
      body: orderAsync.when(
        data: (order) => SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _buildStatusCard(context, ref, order),
              const SizedBox(height: 16),
              _buildOrderInfo(order),
              const SizedBox(height: 16),
              _buildProductInfo(context, order),
              if (order.status == OrderStatus.unpaid) ...[
                const SizedBox(height: 24),
                _buildPaymentButtons(context, ref, order),
              ],
              const SizedBox(height: 24),
              _buildOrderActions(context, ref, order),
            ],
          ),
        ),
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (error, stack) => _buildErrorView(context, error),
      ),
    );
  }

  Widget _buildStatusCard(BuildContext context, WidgetRef ref, order) {
    final statusColor = _getStatusColor(order.status);
    final statusIcon = _getStatusIcon(order.status);

    return Card(
      color: statusColor.withOpacity(0.1),
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Row(
          children: [
            Icon(
              statusIcon,
              color: statusColor,
              size: 48,
            ),
            const SizedBox(width: 16),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    order.statusText,
                    style: TextStyle(
                      fontSize: 20,
                      fontWeight: FontWeight.bold,
                      color: statusColor,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    _getStatusDescription(order.status),
                    style: TextStyle(
                      fontSize: 14,
                      color: Colors.grey[600],
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildOrderInfo(order) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Text(
          '订单信息',
          style: TextStyle(
            fontSize: 18,
            fontWeight: FontWeight.bold,
          ),
        ),
        const SizedBox(height: 12),
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              children: [
                _buildInfoRow('订单编号', order.id),
                _buildDivider(),
                _buildInfoRow('下单时间', _formatDateTime(order.createdAt)),
                if (order.paidAt != null) ...[
                  _buildDivider(),
                  _buildInfoRow('支付时间', _formatDateTime(order.paidAt!)),
                ],
                if (order.expiredAt != null) ...[
                  _buildDivider(),
                  _buildInfoRow('过期时间', _formatDateTime(order.expiredAt!)),
                ],
                _buildDivider(),
                _buildInfoRow('支付方式', order.paymentMethodText),
                if (order.transactionId != null) ...[
                  _buildDivider(),
                  _buildInfoRow('交易流水', order.transactionId!),
                ],
              ],
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildProductInfo(BuildContext context, order) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Text(
          '商品信息',
          style: TextStyle(
            fontSize: 18,
            fontWeight: FontWeight.bold,
          ),
        ),
        const SizedBox(height: 12),
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Row(
              children: [
                ClipRRect(
                  borderRadius: BorderRadius.circular(8),
                  child: Image.network(
                    order.productImage,
                    width: 80,
                    height: 80,
                    fit: BoxFit.cover,
                    errorBuilder: (context, error, stackTrace) {
                      return Container(
                        width: 80,
                        height: 80,
                        color: Colors.grey[200],
                        child: const Icon(Icons.image, color: Colors.grey),
                      );
                    },
                  ),
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        order.productName,
                        style: const TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      if (order.productDesc != null) ...[
                        const SizedBox(height: 4),
                        Text(
                          order.productDesc!,
                          style: TextStyle(
                            fontSize: 12,
                            color: Colors.grey[600],
                          ),
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ],
                      const SizedBox(height: 8),
                      Text(
                        order.formattedAmount,
                        style: const TextStyle(
                          fontSize: 18,
                          fontWeight: FontWeight.bold,
                          color: Colors.red,
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildPaymentButtons(BuildContext context, WidgetRef ref, order) {
    final paymentState = ref.watch(paymentProvider);

    return Column(
      children: [
        SizedBox(
          width: double.infinity,
          height: 50,
          child: ElevatedButton(
            onPressed: paymentState.isProcessing
                ? null
                : () async {
                    final success = await ref
                        .read(paymentProvider.notifier)
                        .pay(orderId: order.id, paymentMethod: PaymentMethod.wechat);
                    if (success && context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(content: Text('支付成功')),
                      );
                      // 刷新订单详情
                      ref.invalidate(orderDetailProvider(order.id));
                    } else if (context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(paymentState.error ?? '支付失败'),
                          backgroundColor: Colors.red,
                        ),
                      );
                    }
                  },
            style: ElevatedButton.styleFrom(
              backgroundColor: Colors.green,
              foregroundColor: Colors.white,
            ),
            child: paymentState.isProcessing
                ? const SizedBox(
                    height: 20,
                    width: 20,
                    child: CircularProgressIndicator(strokeWidth: 2),
                  )
                : const Text('微信支付', style: TextStyle(fontSize: 16)),
          ),
        ),
        const SizedBox(height: 12),
        SizedBox(
          width: double.infinity,
          height: 50,
          child: ElevatedButton(
            onPressed: paymentState.isProcessing
                ? null
                : () async {
                    final success = await ref
                        .read(paymentProvider.notifier)
                        .pay(orderId: order.id, paymentMethod: PaymentMethod.alipay);
                    if (success && context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(content: Text('支付成功')),
                      );
                      ref.invalidate(orderDetailProvider(order.id));
                    } else if (context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(paymentState.error ?? '支付失败'),
                          backgroundColor: Colors.red,
                        ),
                      );
                    }
                  },
            style: ElevatedButton.styleFrom(
              backgroundColor: Colors.blue,
              foregroundColor: Colors.white,
            ),
            child: paymentState.isProcessing
                ? const SizedBox(
                    height: 20,
                    width: 20,
                    child: CircularProgressIndicator(strokeWidth: 2),
                  )
                : const Text('支付�?, style: TextStyle(fontSize: 16)),
          ),
        ),
      ],
    );
  }

  Widget _buildOrderActions(BuildContext context, WidgetRef ref, order) {
    if (order.status == OrderStatus.paid) {
      return Column(
        children: [
          SizedBox(
            width: double.infinity,
            height: 50,
            child: OutlinedButton(
              onPressed: () {
                _showRefundDialog(context, ref, order);
              },
              style: OutlinedButton.styleFrom(
                side: BorderSide(color: Colors.orange[700]!),
              ),
              child: Text('申请退�?, style: TextStyle(color: Colors.orange[700])),
            ),
          ),
        ],
      );
    }

    if (order.status == OrderStatus.unpaid) {
      return Column(
        children: [
          SizedBox(
            width: double.infinity,
            height: 50,
            child: OutlinedButton(
              onPressed: () async {
                final confirmed = await showDialog<bool>(
                  context: context,
                  builder: (context) => AlertDialog(
                    title: const Text('确认取消'),
                    content: const Text('确定要取消此订单吗？'),
                    actions: [
                      TextButton(
                        onPressed: () => Navigator.pop(context, false),
                        child: const Text('取消'),
                      ),
                      TextButton(
                        onPressed: () => Navigator.pop(context, true),
                        child: const Text('确定'),
                      ),
                    ],
                  ),
                );

                if (confirmed == true && context.mounted) {
                  final success = await ref
                      .read(orderListProvider.notifier)
                      .cancelOrder(order.id);
                  if (success && context.mounted) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      const SnackBar(content: Text('订单已取�?)),
                    );
                    ref.invalidate(orderDetailProvider(order.id));
                  }
                }
              },
              child: const Text('取消订单'),
            ),
          ),
        ],
      );
    }

    return const SizedBox.shrink();
  }

  Widget _buildInfoRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            label,
            style: TextStyle(fontSize: 14, color: Colors.grey[600]),
          ),
          Expanded(
            child: Text(
              value,
              style: const TextStyle(fontSize: 14, fontWeight: FontWeight.w500),
              textAlign: TextAlign.right,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildDivider() {
    return Divider(height: 1, color: Colors.grey[200]);
  }

  Widget _buildErrorView(BuildContext context, Object error) {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          const Icon(Icons.error_outline, size: 64, color: Colors.red),
          const SizedBox(height: 16),
          Text('加载失败: $error'),
          const SizedBox(height: 16),
          ElevatedButton(
            onPressed: () => ref.invalidate(orderDetailProvider(orderId)),
            child: const Text('重试'),
          ),
        ],
      ),
    );
  }

  Color _getStatusColor(OrderStatus status) {
    switch (status) {
      case OrderStatus.paid:
        return Colors.green;
      case OrderStatus.unpaid:
        return Colors.orange;
      case OrderStatus.cancelled:
        return Colors.grey;
      case OrderStatus.refunded:
        return Colors.purple;
      case OrderStatus.expired:
        return Colors.red;
    }
  }

  IconData _getStatusIcon(OrderStatus status) {
    switch (status) {
      case OrderStatus.paid:
        return Icons.check_circle;
      case OrderStatus.unpaid:
        return Icons.pending;
      case OrderStatus.cancelled:
        return Icons.cancel;
      case OrderStatus.refunded:
        return Icons.currency_exchange;
      case OrderStatus.expired:
        return Icons.access_time;
    }
  }

  String _getStatusDescription(OrderStatus status) {
    switch (status) {
      case OrderStatus.paid:
        return '订单已支付成�?;
      case OrderStatus.unpaid:
        return '订单待支�?;
      case OrderStatus.cancelled:
        return '订单已取�?;
      case OrderStatus.refunded:
        return '订单已退�?;
      case OrderStatus.expired:
        return '订单已过�?;
    }
  }

  String _formatDateTime(DateTime dateTime) {
    return DateFormat('yyyy-MM-dd HH:mm:ss').format(dateTime);
  }

  void _showShareDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('分享订单'),
        content: const Text('分享功能开发中...'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }

  void _showRefundDialog(BuildContext context, WidgetRef ref, order) {
    final reasonController = TextEditingController();
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('申请退�?),
        content: TextField(
          controller: reasonController,
          decoration: const InputDecoration(
            labelText: '退款原�?,
            hintText: '请输入退款原�?,
            border: OutlineInputBorder(),
          ),
          maxLines: 3,
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () async {
              final success = await ref.read(paymentProvider.notifier).requestRefund(
                    orderId: order.id,
                    amount: order.amount,
                    reason: reasonController.text.isNotEmpty
                        ? reasonController.text
                        : null,
                  );
              if (success && context.mounted) {
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('退款申请已提交')),
                );
                ref.invalidate(orderDetailProvider(order.id));
                Navigator.pop(context);
              } else if (context.mounted) {
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(
                    content: Text('申请退款失�?),
                    backgroundColor: Colors.red,
                  ),
                );
              }
            },
            child: const Text('提交'),
          ),
        ],
      ),
    );
  }
}
