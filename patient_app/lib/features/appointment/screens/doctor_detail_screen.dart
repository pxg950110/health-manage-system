import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:cached_network_image/cached_network_image.dart';
import '../providers/doctor_provider.dart';
import '../widgets/schedule_calendar.dart';
import '../widgets/time_slot_picker.dart';
import '../models/doctor_schedule.dart';

class DoctorDetailScreen extends ConsumerStatefulWidget {
  final String doctorId;

  const DoctorDetailScreen({
    super.key,
    required this.doctorId,
  });

  @override
  ConsumerState<DoctorDetailScreen> createState() => _DoctorDetailScreenState();
}

class _DoctorDetailScreenState extends ConsumerState<DoctorDetailScreen> {
  DateTime? _selectedDate;
  TimeSlot? _selectedTimeSlot;

  @override
  Widget build(BuildContext context) {
    final doctorAsync = ref.watch(doctorDetailProvider(widget.doctorId));
    final scheduleAsync = ref.watch(doctorScheduleProvider(widget.doctorId));

    return Scaffold(
      appBar: AppBar(
        title: const Text('医生详情'),
      ),
      body: doctorAsync.when(
        data: (doctor) => SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // 医生信息卡片
              Card(
                margin: const EdgeInsets.all(16),
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Row(
                    children: [
                      CircleAvatar(
                        radius: 40,
                        backgroundImage: doctor.avatar != null
                            ? CachedNetworkImageProvider(doctor.avatar!)
                            : null,
                        child: doctor.avatar == null
                            ? const Icon(Icons.person, size: 40)
                            : null,
                      ),
                      const SizedBox(width: 16),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              doctor.name,
                              style: const TextStyle(
                                fontSize: 20,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                            const SizedBox(height: 4),
                            Text(
                              doctor.title,
                              style: TextStyle(
                                fontSize: 16,
                                color: Colors.grey.shade600,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Row(
                              children: [
                                const Icon(
                                  Icons.star,
                                  color: Colors.orange,
                                  size: 16,
                                ),
                                const SizedBox(width: 4),
                                Text(
                                  doctor.rating.toStringAsFixed(1),
                                  style: const TextStyle(fontSize: 14),
                                ),
                                const SizedBox(width: 16),
                                Text(
                                  '接诊量: ${doctor.patientCount}',
                                  style: const TextStyle(fontSize: 14),
                                ),
                              ],
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
              ),

              // 擅长领域
              if (doctor.specialties.isNotEmpty)
                Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text(
                        '擅长领域',
                        style: TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      const SizedBox(height: 8),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: doctor.specialties.map((specialty) {
                          return Chip(
                            label: Text(specialty),
                            backgroundColor:
                                Theme.of(context).primaryColor.withOpacity(0.1),
                          );
                        }).toList(),
                      ),
                    ],
                  ),
                ),

              // 医生介绍
              if (doctor.introduction != null)
                Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text(
                        '医生介绍',
                        style: TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      const SizedBox(height: 8),
                      Text(
                        doctor.introduction!,
                        style: TextStyle(
                          fontSize: 14,
                          color: Colors.grey.shade700,
                          height: 1.5,
                        ),
                      ),
                    ],
                  ),
                ),

              // 排班日历
              Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text(
                      '排班日历',
                      style: TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    const SizedBox(height: 8),
                    scheduleAsync.when(
                      data: (schedule) => Column(
                        children: [
                          ScheduleCalendar(
                            schedule: schedule,
                            onDateSelected: (date) {
                              setState(() {
                                _selectedDate = date;
                                _selectedTimeSlot = null;
                              });
                            },
                          ),
                          if (_selectedDate != null) ...[
                            const SizedBox(height: 16),
                            const Text(
                              '选择时间段',
                              style: TextStyle(
                                fontSize: 16,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                            const SizedBox(height: 8),
                            TimeSlotPicker(
                              timeSlots: schedule.timeSlots,
                              selectedSlot: _selectedTimeSlot,
                              onSlotSelected: (slot) {
                                setState(() {
                                  _selectedTimeSlot = slot;
                                });
                              },
                            ),
                          ],
                        ],
                      ),
                      loading: () => const Center(
                        child: Padding(
                          padding: EdgeInsets.all(32),
                          child: CircularProgressIndicator(),
                        ),
                      ),
                      error: (error, stack) => Center(
                        child: Padding(
                          padding: const EdgeInsets.all(32),
                          child: Text('加载排班失败: $error'),
                        ),
                      ),
                    ),
                  ],
                ),
              ),

              const SizedBox(height: 80),
            ],
          ),
        ),
        loading: () => const Center(
          child: CircularProgressIndicator(),
        ),
        error: (error, stack) => Center(
          child: Text('加载失败: $error'),
        ),
      ),
      bottomNavigationBar: _buildBottomBar(),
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
        child: Row(
          children: [
            Expanded(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '挂号费',
                    style: TextStyle(
                      fontSize: 12,
                      color: Colors.grey.shade600,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Consumer(
                    builder: (context, ref, child) {
                      final doctorAsync =
                          ref.watch(doctorDetailProvider(widget.doctorId));
                      return doctorAsync.when(
                        data: (doctor) => Text(
                          '¥${doctor.consultationFee.toStringAsFixed(0)}',
                          style: TextStyle(
                            fontSize: 20,
                            fontWeight: FontWeight.bold,
                            color: Theme.of(context).primaryColor,
                          ),
                        ),
                        loading: () => const Text('¥--'),
                        error: (_, __) => const Text('¥--'),
                      );
                    },
                  ),
                ],
              ),
            ),
            ElevatedButton(
              onPressed: _selectedDate != null && _selectedTimeSlot != null
                  ? _handleAppointment
                  : null,
              style: ElevatedButton.styleFrom(
                padding: const EdgeInsets.symmetric(
                  horizontal: 32,
                  vertical: 16,
                ),
              ),
              child: const Text('立即预约'),
            ),
          ],
        ),
      ),
    );
  }

  void _handleAppointment() {
    if (_selectedDate == null || _selectedTimeSlot == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('请选择就诊日期和时间')),
      );
      return;
    }

    context.go(
      '/appointment/confirm',
      extra: {
        'doctorId': widget.doctorId,
        'appointmentDate': _selectedDate!.toIso8601String(),
        'timeSlot': _selectedTimeSlot!.id,
      },
    );
  }
}
