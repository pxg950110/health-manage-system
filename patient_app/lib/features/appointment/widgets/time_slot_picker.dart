import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../models/doctor_schedule.dart';

class TimeSlotPicker extends StatefulWidget {
  final List<TimeSlot> timeSlots;
  final Function(TimeSlot) onSlotSelected;
  final TimeSlot? selectedSlot;

  const TimeSlotPicker({
    super.key,
    required this.timeSlots,
    required this.onSlotSelected,
    this.selectedSlot,
  });

  @override
  State<TimeSlotPicker> createState() => _TimeSlotPickerState();
}

class _TimeSlotPickerState extends State<TimeSlotPicker> {
  @override
  Widget build(BuildContext context) {
    if (widget.timeSlots.isEmpty) {
      return const Center(
        child: Padding(
          padding: EdgeInsets.all(16),
          child: Text(
            '暂无可用时间段',
            style: TextStyle(
              fontSize: 14,
              color: Colors.grey,
            ),
          ),
        ),
      );
    }

    final morningSlots = widget.timeSlots
        .where((slot) => slot.startTime.hour < 12)
        .toList();
    final afternoonSlots = widget.timeSlots
        .where((slot) => slot.startTime.hour >= 12)
        .toList();

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        if (morningSlots.isNotEmpty) ...[
          const Padding(
            padding: EdgeInsets.symmetric(vertical: 8),
            child: Text(
              '上午',
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.bold,
              ),
            ),
          ),
          _buildSlotGrid(morningSlots),
        ],
        if (afternoonSlots.isNotEmpty) ...[
          const SizedBox(height: 16),
          const Padding(
            padding: EdgeInsets.symmetric(vertical: 8),
            child: Text(
              '下午',
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.bold,
              ),
            ),
          ),
          _buildSlotGrid(afternoonSlots),
        ],
      ],
    );
  }

  Widget _buildSlotGrid(List<TimeSlot> slots) {
    return Wrap(
      spacing: 12,
      runSpacing: 12,
      children: slots.map((slot) => _buildSlotCard(slot)).toList(),
    );
  }

  Widget _buildSlotCard(TimeSlot slot) {
    final isSelected = widget.selectedSlot?.id == slot.id;
    final isAvailable = slot.isAvailable && slot.bookedPatients < slot.maxPatients;

    return GestureDetector(
      onTap: isAvailable
          ? () {
              widget.onSlotSelected(slot);
            }
          : null,
      child: Container(
        width: 100,
        padding: const EdgeInsets.symmetric(
          horizontal: 12,
          vertical: 8,
        ),
        decoration: BoxDecoration(
          color: isSelected
              ? Theme.of(context).primaryColor
              : isAvailable
                  ? Theme.of(context).primaryColor.withOpacity(0.1)
                  : Colors.grey.shade200,
          borderRadius: BorderRadius.circular(8),
          border: Border.all(
            color: isSelected
                ? Theme.of(context).primaryColor
                : Colors.transparent,
          ),
        ),
        child: Column(
          children: [
            Text(
              _formatTime(slot.startTime),
              style: TextStyle(
                fontSize: 14,
                fontWeight: FontWeight.bold,
                color: isSelected
                    ? Colors.white
                    : isAvailable
                        ? Colors.black87
                        : Colors.grey.shade400,
              ),
            ),
            const SizedBox(height: 4),
            Text(
              '${slot.maxPatients - slot.bookedPatients}/${slot.maxPatients}',
              style: TextStyle(
                fontSize: 12,
                color: isSelected
                    ? Colors.white70
                    : isAvailable
                        ? Colors.grey.shade600
                        : Colors.grey.shade400,
              ),
            ),
          ],
        ),
      ),
    );
  }

  String _formatTime(DateTime time) {
    return DateFormat('HH:mm').format(time);
  }
}
