import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../providers/appointment_provider.dart';
import '../providers/doctor_provider.dart';
import '../models/create_appointment_request.dart';

class AppointmentConfirmScreen extends ConsumerStatefulWidget {
  final String doctorId;
  final DateTime appointmentDate;
  final String timeSlotId;

  const AppointmentConfirmScreen({
    super.key,
    required this.doctorId,
    required this.appointmentDate,
    required this.timeSlotId,
  });

  @override
  ConsumerState<AppointmentConfirmScreen> createState() =>
      _AppointmentConfirmScreenState();
}

class _AppointmentConfirmScreenState
    extends ConsumerState<AppointmentConfirmScreen> {
  final _formKey = GlobalKey<FormState>();
  final _patientNameController = TextEditingController();
  final _patientPhoneController = TextEditingController();
  final _descriptionController = TextEditingController();
  bool _isLoading = false;

  @override
  void dispose() {
    _patientNameController.dispose();
    _patientPhoneController.dispose();
    _descriptionController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final doctorAsync = ref.watch(doctorDetailProvider(widget.doctorId));

    return Scaffold(
      appBar: AppBar(
        title: const Text('确认预约'),
      ),
      body: doctorAsync.when(
        data: (doctor) => SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Form(
            key: _formKey,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                // 预约信息卡片
                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      children: [
                        _buildInfoRow(
                          '医生',
                          doctor.name,
                          icon: Icons.person,
                        ),
                        const Divider(height: 24),
                        _buildInfoRow(
                          '职称',
                          doctor.title,
                          icon: Icons.work,
                        ),
                        const Divider(height: 24),
                        _buildInfoRow(
                          '日期',
                          DateFormat('yyyy-MM-dd (EEE)', 'zh_CN')
                              .format(widget.appointmentDate),
                          icon: Icons.calendar_today,
                        ),
                        const Divider(height: 24),
                        _buildInfoRow(
                          '时间',
                          widget.timeSlotId,
                          icon: Icons.access_time,
                        ),
                        const Divider(height: 24),
                        _buildInfoRow(
                          '费用',
                          '¥${doctor.consultationFee.toStringAsFixed(0)}',
                          icon: Icons.payment,
                          valueColor: Theme.of(context).primaryColor,
                        ),
                      ],
                    ),
                  ),
                ),

                const SizedBox(height: 24),

                // 患者信�?                const Text(
                  '患者信�?,
                  style: TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(height: 16),
                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      children: [
                        TextFormField(
                          controller: _patientNameController,
                          decoration: const InputDecoration(
                            labelText: '患者姓�?*',
                            border: OutlineInputBorder(),
                            prefixIcon: Icon(Icons.person_outline),
                          ),
                          validator: (value) {
                            if (value == null || value.isEmpty) {
                              return '请输入患者姓�?;
                            }
                            return null;
                          },
                        ),
                        const SizedBox(height: 16),
                        TextFormField(
                          controller: _patientPhoneController,
                          decoration: const InputDecoration(
                            labelText: '联系电话 *',
                            border: OutlineInputBorder(),
                            prefixIcon: Icon(Icons.phone_outlined),
                          ),
                          keyboardType: TextInputType.phone,
                          validator: (value) {
                            if (value == null || value.isEmpty) {
                              return '请输入联系电�?;
                            }
                            if (!RegExp(r'^1[3-9]\d{9}$').hasMatch(value)) {
                              return '请输入有效的手机号码';
                            }
                            return null;
                          },
                        ),
                        const SizedBox(height: 16),
                        TextFormField(
                          controller: _descriptionController,
                          decoration: const InputDecoration(
                            labelText: '病情描述（选填�?,
                            border: OutlineInputBorder(),
                            prefixIcon: Icon(Icons.description_outlined),
                          ),
                          maxLines: 3,
                          maxLength: 200,
                        ),
                      ],
                    ),
                  ),
                ),

                const SizedBox(height: 24),

                // 温馨提示
                Card(
                  color: Colors.blue.shade50,
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Row(
                      children: [
                        Icon(
                          Icons.info_outline,
                          color: Colors.blue.shade700,
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: Text(
                            '请准时就诊，如需取消请提�?4小时操作',
                            style: TextStyle(
                              fontSize: 14,
                              color: Colors.blue.shade700,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),

                const SizedBox(height: 80),
              ],
            ),
          ),
        ),
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (error, stack) => Center(child: Text('加载失败: $error')),
      ),
      bottomNavigationBar: _buildBottomBar(),
    );
  }

  Widget _buildInfoRow(
    String label,
    String value, {
    IconData? icon,
    Color? valueColor,
  }) {
    return Row(
      children: [
        if (icon != null) ...[
          Icon(icon, size: 20, color: Colors.grey.shade600),
          const SizedBox(width: 12),
        ],
        Expanded(
          child: Text(
            label,
            style: TextStyle(
              fontSize: 14,
              color: Colors.grey.shade600,
            ),
          ),
        ),
        Text(
          value,
          style: TextStyle(
            fontSize: 16,
            fontWeight: FontWeight.bold,
            color: valueColor,
          ),
        ),
      ],
    );
  }

  Widget _buildBottomBar() {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        boxShadow: [
          BoxShadow(
            color: Colors.grey.shade300,
            blurRadius: 8,
            offset: const Offset(0, -2),
          ),
        ],
      ),
      child: SafeArea(
        child: ElevatedButton(
          onPressed: _isLoading ? null : _handleConfirm,
          style: ElevatedButton.styleFrom(
            padding: const EdgeInsets.symmetric(vertical: 16),
          ),
          child: _isLoading
              ? const SizedBox(
                  height: 20,
                  width: 20,
                  child: CircularProgressIndicator(
                    strokeWidth: 2,
                    valueColor: AlwaysStoppedAnimation<Color>(Colors.white),
                  ),
                )
              : const Text('确认预约'),
        ),
      ),
    );
  }

  Future<void> _handleConfirm() async {
    if (!_formKey.currentState!.validate()) {
      return;
    }

    setState(() => _isLoading = true);

    try {
      final request = CreateAppointmentRequest(
        doctorId: widget.doctorId,
        appointmentDate: widget.appointmentDate,
        timeSlotId: widget.timeSlotId,
        patientName: _patientNameController.text,
        patientPhone: _patientPhoneController.text,
        description: _descriptionController.text.isEmpty
            ? null
            : _descriptionController.text,
      );

      final success =
          await ref.read(appointmentProvider.notifier).createAppointment(request);

      if (success && mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('预约成功')),
        );
        context.go('/appointment/list');
      }
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('预约失败: $error')),
        );
      }
    } finally {
      if (mounted) {
        setState(() => _isLoading = false);
      }
    }
  }
}
