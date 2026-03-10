import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../models/doctor_schedule.dart';

class ScheduleCalendar extends StatefulWidget {
  final DoctorSchedule schedule;
  final Function(DateTime) onDateSelected;

  const ScheduleCalendar({
    super.key,
    required this.schedule,
    required this.onDateSelected,
  });

  @override
  State<ScheduleCalendar> createState() => _ScheduleCalendarState();
}

class _ScheduleCalendarState extends State<ScheduleCalendar> {
  DateTime _focusedDay = DateTime.now();
  DateTime? _selectedDay;

  @override
  Widget build(BuildContext context) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            _buildHeader(),
            const SizedBox(height: 16),
            _buildCalendar(),
          ],
        ),
      ),
    );
  }

  Widget _buildHeader() {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        IconButton(
          icon: const Icon(Icons.chevron_left),
          onPressed: () {
            setState(() {
              _focusedDay = DateTime(_focusedDay.year, _focusedDay.month - 1);
            });
          },
        ),
        Text(
          DateFormat('yyyy年MM月').format(_focusedDay),
          style: const TextStyle(
            fontSize: 18,
            fontWeight: FontWeight.bold,
          ),
        ),
        IconButton(
          icon: const Icon(Icons.chevron_right),
          onPressed: () {
            setState(() {
              _focusedDay = DateTime(_focusedDay.year, _focusedDay.month + 1);
            });
          },
        ),
      ],
    );
  }

  Widget _buildCalendar() {
    final firstDayOfMonth = DateTime(_focusedDay.year, _focusedDay.month, 1);
    final lastDayOfMonth = DateTime(_focusedDay.year, _focusedDay.month + 1, 0);
    final startWeekday = firstDayOfMonth.weekday % 7;

    return Column(
      children: [
        // 星期标题
        _buildWeekdayHeaders(),
        const SizedBox(height: 8),
        // 日期网格
        _buildDayGrid(firstDayOfMonth, lastDayOfMonth, startWeekday),
      ],
    );
  }

  Widget _buildWeekdayHeaders() {
    const weekdays = ['日', '一', '二', '三', '四', '五', '六'];
    return Row(
      children: weekdays.map((day) {
        return Expanded(
          child: Center(
            child: Text(
              day,
              style: TextStyle(
                fontSize: 14,
                fontWeight: FontWeight.bold,
                color: Colors.grey.shade600,
              ),
            ),
          ),
        );
      }).toList(),
    );
  }

  Widget _buildDayGrid(
    DateTime firstDay,
    DateTime lastDay,
    int startWeekday,
  ) {
    final days = <Widget>[];

    // 填充前面的空白
    for (var i = 0; i < startWeekday; i++) {
      days.add(const Expanded(child: SizedBox()));
    }

    // 填充日期
    for (var day = 1; day <= lastDay.day; day++) {
      final date = DateTime(firstDay.year, firstDay.month, day);
      days.add(Expanded(child: _buildDayCell(date)));
    }

    // 分行显示
    final rows = <Widget>[];
    for (var i = 0; i < days.length; i += 7) {
      final weekDays = days.skip(i).take(7).toList();
      if (weekDays.length < 7) {
        while (weekDays.length < 7) {
          weekDays.add(const Expanded(child: SizedBox()));
        }
      }
      rows.add(Row(children: weekDays));
      rows.add(const SizedBox(height: 8));
    }

    return Column(children: rows);
  }

  Widget _buildDayCell(DateTime date) {
    final isAvailable = _isDayAvailable(date);
    final isSelected = _selectedDay != null &&
        date.year == _selectedDay!.year &&
        date.month == _selectedDay!.month &&
        date.day == _selectedDay!.day;
    final isToday = _isToday(date);
    final isPast = date.isBefore(DateTime.now().subtract(const Duration(days: 1)));

    Color? backgroundColor;
    Color textColor = Colors.black87;

    if (isSelected) {
      backgroundColor = Theme.of(context).primaryColor;
      textColor = Colors.white;
    } else if (isToday) {
      backgroundColor = Theme.of(context).primaryColor.withOpacity(0.1);
    } else if (!isAvailable || isPast) {
      textColor = Colors.grey.shade400;
    }

    return GestureDetector(
      onTap: isAvailable && !isPast
          ? () {
              setState(() {
                _selectedDay = date;
              });
              widget.onDateSelected(date);
            }
          : null,
      child: Container(
        height: 40,
        decoration: BoxDecoration(
          color: backgroundColor,
          borderRadius: BorderRadius.circular(8),
        ),
        child: Center(
          child: Stack(
            alignment: Alignment.center,
            children: [
              Text(
                '${date.day}',
                style: TextStyle(
                  fontSize: 14,
                  fontWeight: isToday ? FontWeight.bold : FontWeight.normal,
                  color: textColor,
                ),
              ),
              if (isAvailable && !isPast && !isSelected)
                Positioned(
                  bottom: 4,
                  child: Container(
                    width: 4,
                    height: 4,
                    decoration: BoxDecoration(
                      color: Theme.of(context).primaryColor,
                      shape: BoxShape.circle,
                    ),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }

  bool _isDayAvailable(DateTime date) {
    return widget.schedule.availableDays.any((scheduleDay) =>
        scheduleDay.date.year == date.year &&
        scheduleDay.date.month == date.month &&
        scheduleDay.date.day == date.day &&
        scheduleDay.isAvailable);
  }

  bool _isToday(DateTime date) {
    final now = DateTime.now();
    return date.year == now.year &&
        date.month == now.month &&
        date.day == now.day;
  }
}
