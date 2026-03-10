import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/appointment_provider.dart';
import '../models/appointment.dart';
import '../models/appointment_state.dart';
import '../../../shared/widgets/cards/appointment_card.dart';

class AppointmentListScreen extends ConsumerStatefulWidget {
  const AppointmentListScreen({super.key});

  @override
  ConsumerState<AppointmentListScreen> createState() =>
      _AppointmentListScreenState();
}

class _AppointmentListScreenState extends ConsumerState<AppointmentListScreen> {
  @override
  Widget build(BuildContext context) {
    final state = ref.watch(appointmentProvider);
    final filteredAppointments = ref.watch(filteredAppointmentsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('我的预约'),
        actions: [
          IconButton(
            icon: const Icon(Icons.filter_list),
            onPressed: _showFilterDialog,
            tooltip: '筛选',
          ),
        ],
      ),
      body: Column(
        children: [
          // 状态筛选标签
          Container(
            height: 50,
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Row(
              children: [
                _buildFilterChip('全部', AppointmentFilter.all),
                const SizedBox(width: 8),
                _buildFilterChip('待就诊', AppointmentFilter.pending),
                const SizedBox(width: 8),
                _buildFilterChip('已完成', AppointmentFilter.completed),
                const SizedBox(width: 8),
                _buildFilterChip('已取消', AppointmentFilter.cancelled),
              ],
            ),
          ),

          const SizedBox(height: 8),

          // 预约列表
          Expanded(
            child: state.isLoading
                ? const Center(child: CircularProgressIndicator())
                : state.errorMessage != null
                    ? Center(
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Icon(
                              Icons.error_outline,
                              size: 64,
                              color: Colors.grey.shade400,
                            ),
                            const SizedBox(height: 16),
                            Text(
                              '加载失败',
                              style: TextStyle(
                                fontSize: 16,
                                color: Colors.grey.shade600,
                              ),
                            ),
                            const SizedBox(height: 8),
                            TextButton(
                              onPressed: () => ref
                                  .read(appointmentProvider.notifier)
                                  .loadAppointments(),
                              child: const Text('重试'),
                            ),
                          ],
                        ),
                      )
                    : filteredAppointments.isEmpty
                        ? Center(
                            child: Column(
                              mainAxisAlignment: MainAxisAlignment.center,
                              children: [
                                Icon(
                                  Icons.event_busy,
                                  size: 64,
                                  color: Colors.grey.shade400,
                                ),
                                const SizedBox(height: 16),
                                Text(
                                  _getEmptyMessage(state.currentFilter),
                                  style: TextStyle(
                                    fontSize: 16,
                                    color: Colors.grey.shade600,
                                  ),
                                ),
                              ],
                            ),
                          )
                        : RefreshIndicator(
                            onRefresh: () => ref
                                .read(appointmentProvider.notifier)
                                .loadAppointments(),
                            child: ListView.builder(
                              padding: const EdgeInsets.all(16),
                              itemCount: filteredAppointments.length,
                              itemBuilder: (context, index) {
                                final appointment = filteredAppointments[index];
                                return AppointmentCard(
                                  appointment: appointment,
                                  onTap: () {
                                    context.go(
                                      '/appointment/detail/${appointment.id}',
                                    );
                                  },
                                  onCancel: appointment.status ==
                                          AppointmentStatus.pending
                                      ? () => _handleCancel(appointment)
                                      : null,
                                );
                              },
                            ),
                          ),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          context.go('/appointment/hospitals');
        },
        child: const Icon(Icons.add),
      ),
    );
  }

  Widget _buildFilterChip(String label, AppointmentFilter filter) {
    final state = ref.watch(appointmentProvider);
    final isSelected = state.currentFilter == filter;

    return Expanded(
      child: FilterChip(
        label: Text(label),
        selected: isSelected,
        onSelected: (selected) {
          ref.read(appointmentProvider.notifier).filterAppointments(filter);
        },
        selectedColor: Theme.of(context).primaryColor.withOpacity(0.2),
        checkmarkColor: Theme.of(context).primaryColor,
        labelStyle: TextStyle(
          fontSize: 12,
          color: isSelected ? Theme.of(context).primaryColor : null,
        ),
      ),
    );
  }

  String _getEmptyMessage(AppointmentFilter filter) {
    switch (filter) {
      case AppointmentFilter.pending:
        return '暂无待就诊预约';
      case AppointmentFilter.completed:
        return '暂无已完成预约';
      case AppointmentFilter.cancelled:
        return '暂无已取消预约';
      case AppointmentFilter.all:
        return '暂无预约记录';
    }
  }

  void _showFilterDialog() {
    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('筛选预约'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: AppointmentFilter.values.map((filter) {
              return RadioListTile<AppointmentFilter>(
                title: Text(_getFilterLabel(filter)),
                value: filter,
                groupValue: ref.read(appointmentProvider).currentFilter,
                onChanged: (value) {
                  if (value != null) {
                    ref
                        .read(appointmentProvider.notifier)
                        .filterAppointments(value);
                    Navigator.of(context).pop();
                  }
                },
              );
            }).toList(),
          ),
        );
      },
    );
  }

  String _getFilterLabel(AppointmentFilter filter) {
    switch (filter) {
      case AppointmentFilter.all:
        return '全部';
      case AppointmentFilter.pending:
        return '待就诊';
      case AppointmentFilter.completed:
        return '已完成';
      case AppointmentFilter.cancelled:
        return '已取消';
    }
  }

  Future<void> _handleCancel(Appointment appointment) async {
    final confirm = await showDialog<bool>(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('取消预约'),
          content: const Text('确定要取消此预约吗？'),
          actions: [
            TextButton(
              onPressed: () => Navigator.of(context).pop(false),
              child: const Text('取消'),
            ),
            TextButton(
              onPressed: () => Navigator.of(context).pop(true),
              child: const Text('确定'),
            ),
          ],
        );
      },
    );

    if (confirm == true && mounted) {
      final success = await ref
          .read(appointmentProvider.notifier)
          .cancelAppointment(appointment.id);

      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(success ? '取消成功' : '取消失败'),
          ),
        );
      }
    }
  }
}
