import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/order_provider.dart';
import '../providers/payment_provider.dart';
import '../../payment/models/payment_method.dart';

class PaymentScreen extends ConsumerWidget {
  final String orderId;

  const PaymentScreen({
    super.key,
    required this.orderId,
  });

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final orderAsync = ref.watch(orderDetailProvider(orderId));
    final paymentState = ref.watch(paymentProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('选择支付方式'),
      ),
      body: orderAsync.when(
        data: (order) => SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _buildAmountCard(context, order),
              const SizedBox(height: 24),
              _buildPaymentMethodTitle(),
              const SizedBox(height: 16),
              _buildPaymentMethods(context, ref, order, paymentState),
              if (paymentState.error != null) ...[
                const SizedBox(height: 16),
                _buildErrorMessage(context, ref, paymentState.error!),
              ],
              const SizedBox(height: 24),
              _buildOrderInfo(order),
            ],
          ),
        ),
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (error, stack) => _buildErrorView(context, error),
      ),
    );
  }

  Widget _buildAmountCard(BuildContext context, order) {
    return Card(
      elevation: 2,
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              '支付金额',
              style: TextStyle(
                fontSize: 14,
                color: Colors.grey[600],
              ),
            ),
            const SizedBox(height: 12),
            Text(
              order.formattedAmount,
              style: const TextStyle(
                fontSize: 36,
                fontWeight: FontWeight.bold,
                color: Colors.red,
              ),
            ),
            const SizedBox(height: 8),
            Text(
              '订单: ${order.productName}',
              style: TextStyle(
                fontSize: 14,
                color: Colors.grey[600],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildPaymentMethodTitle() {
    return const Text(
      '选择支付方式',
      style: TextStyle(
        fontSize: 18,
        fontWeight: FontWeight.bold,
      ),
    );
  }

  Widget _buildPaymentMethods(
    BuildContext context,
    WidgetRef ref,
    order,
    paymentState,
  ) {
    return Column(
      children: [
        _buildPaymentOption(
          context,
          ref,
          order,
          paymentState,
          icon: Icons.wechat,
          iconColor: Colors.green[700]!,
          title: '微信支付',
          subtitle: '推荐使用微信支付',
          paymentMethod: PaymentMethod.wechat,
        ),
        const SizedBox(height: 12),
        _buildPaymentOption(
          context,
          ref,
          order,
          paymentState,
          icon: Icons.account_balance_wallet,
          iconColor: Colors.blue[700]!,
          title: '支付�?,
          subtitle: '使用支付宝支�?,
          paymentMethod: PaymentMethod.alipay,
        ),
        const SizedBox(height: 12),
        _buildPaymentOption(
          context,
          ref,
          order,
          paymentState,
          icon: Icons.account_balance,
          iconColor: Colors.orange[700]!,
          title: '余额支付',
          subtitle: '使用账户余额支付',
          paymentMethod: PaymentMethod.balance,
        ),
      ],
    );
  }

  Widget _buildPaymentOption(
    BuildContext context,
    WidgetRef ref,
    order,
    paymentState, {
    required IconData icon,
    required Color iconColor,
    required String title,
    required String subtitle,
    required PaymentMethod paymentMethod,
  }) {
    final isProcessing = paymentState.isProcessing;

    return Card(
      elevation: isProcessing ? 2 : 1,
      child: InkWell(
        onTap: isProcessing
            ? null
            : () => _handlePayment(context, ref, order, paymentMethod),
        borderRadius: BorderRadius.circular(8),
        child: Opacity(
          opacity: isProcessing ? 0.6 : 1.0,
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Row(
              children: [
                Container(
                  width: 48,
                  height: 48,
                  decoration: BoxDecoration(
                    color: iconColor.withOpacity(0.1),
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Icon(icon, color: iconColor, size: 28),
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        title,
                        style: const TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        subtitle,
                        style: TextStyle(
                          fontSize: 12,
                          color: Colors.grey[600],
                        ),
                      ),
                    ],
                  ),
                ),
                if (isProcessing)
                  const SizedBox(
                    width: 20,
                    height: 20,
                    child: CircularProgressIndicator(strokeWidth: 2),
                  )
                else
                  const Icon(Icons.chevron_right, color: Colors.grey),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Future<void> _handlePayment(
    BuildContext context,
    WidgetRef ref,
    order,
    PaymentMethod paymentMethod,
  ) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('确认支付'),
        content: Text('确认使用${paymentMethod.text}支付 ${order.formattedAmount} 吗？'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(context, true),
            style: TextButton.styleFrom(
              foregroundColor: Colors.red,
            ),
            child: const Text('确认支付'),
          ),
        ],
      ),
    );

    if (confirmed != true || !context.mounted) return;

    final success = await ref.read(paymentProvider.notifier).pay(
          orderId: orderId,
          paymentMethod: paymentMethod,
        );

    if (success && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('支付成功'),
          backgroundColor: Colors.green,
        ),
      );
      
      // 导航到订单详情页
      context.go('/payment/orders/$orderId');
    } else if (context.mounted) {
      final paymentState = ref.read(paymentProvider);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(paymentState.error ?? '支付失败，请重试'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }

  Widget _buildErrorMessage(BuildContext context, WidgetRef ref, String error) {
    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: Colors.red[50],
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Colors.red[200]!),
      ),
      child: Row(
        children: [
          Icon(Icons.error_outline, color: Colors.red[700], size: 20),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              error,
              style: TextStyle(color: Colors.red[700], fontSize: 14),
            ),
          ),
          IconButton(
            icon: const Icon(Icons.close, size: 20),
            onPressed: () {
              ref.read(paymentProvider.notifier).clearError();
            },
          ),
        ],
      ),
    );
  }

  Widget _buildOrderInfo(order) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              '订单信息',
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 12),
            _buildOrderInfoRow('订单编号', order.id),
            const SizedBox(height: 8),
            _buildOrderInfoRow('商品名称', order.productName),
            const SizedBox(height: 8),
            _buildOrderInfoRow('下单时间', order.formattedCreatedAt),
          ],
        ),
      ),
    );
  }

  Widget _buildOrderInfoRow(String label, String value) {
    return Row(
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
    );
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
}
