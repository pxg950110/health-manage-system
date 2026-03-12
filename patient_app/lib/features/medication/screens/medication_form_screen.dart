import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/medication.dart';
import '../models/create_medication_request.dart';
import '../models/check_in_request.dart';
import '../providers/medication_provider.dart';

/// 用药提醒表单屏幕
class MedicationFormScreen extends ConsumerStatefulWidget {
  final String? medicationId;

  const MedicationFormScreen({super.key, this.medicationId});

  @override
  ConsumerState<MedicationFormScreen> createState() =>
      _MedicationFormScreenState();
}

class _MedicationFormScreenState extends ConsumerState<MedicationFormScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameController = TextEditingController();
  final _dosageController = TextEditingController();
  final _notesController = TextEditingController();

  MedicationFrequency _frequency = MedicationFrequency.once;
  List<ReminderTimeInput> _reminderTimes = [];
  DateTime _startDate = DateTime.now();
  DateTime? _endDate;
  bool _isLoading = false;

  @override
  void initState() {
    super.initState();
    if (widget.medicationId != null) {
      _loadMedication();
    } else {
      _reminderTimes = [
        const ReminderTimeInput(hour: 8, minute: 0),
      ];
    }
  }

  Future<void> _loadMedication() async {
    final medication =
        await ref.read(medicationDetailProvider(widget.medicationId!).future);
    if (medication != null) {
      setState(() {
        _nameController.text = medication.name;
        _dosageController.text = medication.dosage;
        _frequency = medication.frequency;
        _reminderTimes = medication.reminderTimes
            .map((e) => ReminderTimeInput(hour: e.hour, minute: e.minute))
            .toList();
        _startDate = medication.startDate;
        _endDate = medication.endDate;
        _notesController.text = medication.notes ?? '';
      });
    }
  }

  @override
  void dispose() {
    _nameController.dispose();
    _dosageController.dispose();
    _notesController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(widget.medicationId == null ? '添加用药提醒' : '编辑用药提醒'),
        elevation: 0,
      ),
      body: _isLoading
          ? const Center(child: CircularProgressIndicator())
          : SingleChildScrollView(
              padding: const EdgeInsets.all(16),
              child: Form(
                key: _formKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _buildSectionTitle('基本信息'),
                    const SizedBox(height: 16),
                    _buildNameField(),
                    const SizedBox(height: 16),
                    _buildDosageField(),
                    const SizedBox(height: 16),
                    _buildFrequencyField(),
                    const SizedBox(height: 24),
                    _buildSectionTitle('提醒设置'),
                    const SizedBox(height: 16),
                    _buildReminderTimesSection(),
                    const SizedBox(height: 16),
                    _buildDateFields(),
                    const SizedBox(height: 24),
                    _buildSectionTitle('其他'),
                    const SizedBox(height: 16),
                    _buildNotesField(),
                    const SizedBox(height: 32),
                    _buildSaveButton(),
                  ],
                ),
              ),
            ),
    );
  }

  Widget _buildSectionTitle(String title) {
    return Text(
      title,
      style: const TextStyle(
        fontSize: 18,
        fontWeight: FontWeight.bold,
      ),
    );
  }

  Widget _buildNameField() {
    return TextFormField(
      controller: _nameController,
      decoration: const InputDecoration(
        labelText: '药品名称 *',
        hintText: '例如：阿司匹�?,
        border: OutlineInputBorder(),
        prefixIcon: Icon(Icons.medication),
      ),
      validator: (value) {
        if (value == null || value.trim().isEmpty) {
          return '请输入药品名�?;
        }
        return null;
      },
    );
  }

  Widget _buildDosageField() {
    return TextFormField(
      controller: _dosageController,
      decoration: const InputDecoration(
        labelText: '剂量 *',
        hintText: '例如：每�?�?,
        border: OutlineInputBorder(),
        prefixIcon: Icon(Icons.science),
      ),
      validator: (value) {
        if (value == null || value.trim().isEmpty) {
          return '请输入剂�?;
        }
        return null;
      },
    );
  }

  Widget _buildFrequencyField() {
    return DropdownButtonFormField<MedicationFrequency>(
      value: _frequency,
      decoration: const InputDecoration(
        labelText: '用药频率 *',
        border: OutlineInputBorder(),
        prefixIcon: Icon(Icons.repeat),
      ),
      items: const [
        DropdownMenuItem(
          value: MedicationFrequency.once,
          child: Text('每天一�?),
        ),
        DropdownMenuItem(
          value: MedicationFrequency.twice,
          child: Text('每天两次'),
        ),
        DropdownMenuItem(
          value: MedicationFrequency.threeTimes,
          child: Text('每天三次'),
        ),
        DropdownMenuItem(
          value: MedicationFrequency.custom,
          child: Text('自定�?),
        ),
      ],
      onChanged: (value) {
        if (value != null) {
          setState(() {
            _frequency = value;
            _adjustReminderTimes();
          });
        }
      },
      validator: (value) {
        if (value == null) {
          return '请选择用药频率';
        }
        return null;
      },
    );
  }

  void _adjustReminderTimes() {
    switch (_frequency) {
      case MedicationFrequency.once:
        _reminderTimes = [const ReminderTimeInput(hour: 8, minute: 0)];
        break;
      case MedicationFrequency.twice:
        _reminderTimes = [
          const ReminderTimeInput(hour: 8, minute: 0),
          const ReminderTimeInput(hour: 20, minute: 0),
        ];
        break;
      case MedicationFrequency.threeTimes:
        _reminderTimes = [
          const ReminderTimeInput(hour: 8, minute: 0),
          const ReminderTimeInput(hour: 12, minute: 0),
          const ReminderTimeInput(hour: 20, minute: 0),
        ];
        break;
      case MedicationFrequency.custom:
        // 保持当前的提醒时�?        break;
    }
  }

  Widget _buildReminderTimesSection() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          '提醒时间',
          style: TextStyle(
            fontSize: 14,
            color: Colors.grey.shade600,
          ),
        ),
        const SizedBox(height: 8),
        ..._reminderTimes.asMap().entries.map((entry) {
          final index = entry.key;
          final time = entry.value;
          return Padding(
            padding: const EdgeInsets.only(bottom: 8),
            child: Row(
              children: [
                Expanded(
                  child: ListTile(
                    title: Text(time.formatted),
                    leading: const Icon(Icons.access_time),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                      side: BorderSide(color: Colors.grey.shade300),
                    ),
                    onTap: () => _pickTime(index),
                  ),
                ),
                if (_frequency == MedicationFrequency.custom &&
                    _reminderTimes.length > 1)
                  IconButton(
                    icon: const Icon(Icons.remove_circle, color: Colors.red),
                    onPressed: () {
                      setState(() {
                        _reminderTimes.removeAt(index);
                      });
                    },
                  ),
              ],
            ),
          );
        }).toList(),
        if (_frequency == MedicationFrequency.custom)
          TextButton.icon(
            onPressed: () {
              setState(() {
                _reminderTimes.add(const ReminderTimeInput(hour: 9, minute: 0));
              });
            },
            icon: const Icon(Icons.add),
            label: const Text('添加提醒时间'),
          ),
      ],
    );
  }

  Future<void> _pickTime(int index) async {
    final pickedTime = await showTimePicker(
      context: context,
      initialTime: TimeOfDay(
        hour: _reminderTimes[index].hour,
        minute: _reminderTimes[index].minute,
      ),
    );
    if (pickedTime != null) {
      setState(() {
        _reminderTimes[index] = ReminderTimeInput(
          hour: pickedTime.hour,
          minute: pickedTime.minute,
        );
      });
    }
  }

  Widget _buildDateFields() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        ListTile(
          title: const Text('开始日�?),
          subtitle: Text(
            '${_startDate.year}-${_startDate.month.toString().padLeft(2, '0')}-${_startDate.day.toString().padLeft(2, '0')}',
          ),
          leading: const Icon(Icons.calendar_today),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(8),
            side: BorderSide(color: Colors.grey.shade300),
          ),
          onTap: () => _pickStartDate(),
        ),
        const SizedBox(height: 8),
        ListTile(
          title: const Text('结束日期（可选）'),
          subtitle: Text(
            _endDate != null
                ? '${_endDate!.year}-${_endDate!.month.toString().padLeft(2, '0')}-${_endDate!.day.toString().padLeft(2, '0')}'
                : '不设�?,
          ),
          leading: const Icon(Icons.event),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(8),
            side: BorderSide(color: Colors.grey.shade300),
          ),
          onTap: () => _pickEndDate(),
          trailing: _endDate != null
              ? IconButton(
                  icon: const Icon(Icons.clear, color: Colors.red),
                  onPressed: () {
                    setState(() {
                      _endDate = null;
                    });
                  },
                )
              : null,
        ),
      ],
    );
  }

  Future<void> _pickStartDate() async {
    final pickedDate = await showDatePicker(
      context: context,
      initialDate: _startDate,
      firstDate: DateTime.now().subtract(const Duration(days: 365)),
      lastDate: DateTime.now().add(const Duration(days: 365 * 5)),
    );
    if (pickedDate != null) {
      setState(() {
        _startDate = pickedDate;
      });
    }
  }

  Future<void> _pickEndDate() async {
    final pickedDate = await showDatePicker(
      context: context,
      initialDate: _endDate?.add(const Duration(days: 30)) ??
          DateTime.now().add(const Duration(days: 30)),
      firstDate: _startDate,
      lastDate: DateTime.now().add(const Duration(days: 365 * 5)),
    );
    if (pickedDate != null) {
      setState(() {
        _endDate = pickedDate;
      });
    }
  }

  Widget _buildNotesField() {
    return TextFormField(
      controller: _notesController,
      decoration: const InputDecoration(
        labelText: '备注（可选）',
        hintText: '例如：饭后服�?,
        border: OutlineInputBorder(),
        prefixIcon: Icon(Icons.note),
      ),
      maxLines: 3,
    );
  }

  Widget _buildSaveButton() {
    return SizedBox(
      width: double.infinity,
      child: ElevatedButton(
        onPressed: _isLoading ? null : _saveMedication,
        style: ElevatedButton.styleFrom(
          padding: const EdgeInsets.symmetric(vertical: 16),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(8),
          ),
        ),
        child: _isLoading
            ? const SizedBox(
                height: 20,
                width: 20,
                child: CircularProgressIndicator(strokeWidth: 2),
              )
            : Text(
                widget.medicationId == null ? '创建提醒' : '保存修改',
                style: const TextStyle(fontSize: 16),
              ),
      ),
    );
  }

  Future<void> _saveMedication() async {
    if (!_formKey.currentState!.validate()) {
      return;
    }

    if (_reminderTimes.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('请至少设置一个提醒时�?)),
      );
      return;
    }

    setState(() {
      _isLoading = true;
    });

    try {
      final notifier = ref.read(medicationActionProvider.notifier);
      Medication? savedMedication;

      if (widget.medicationId == null) {
        savedMedication = await notifier.createMedication(
          CreateMedicationRequest(
            name: _nameController.text.trim(),
            dosage: _dosageController.text.trim(),
            frequency: _frequency,
            reminderTimes: _reminderTimes,
            startDate: _startDate,
            endDate: _endDate,
            notes: _notesController.text.trim().isEmpty
                ? null
                : _notesController.text.trim(),
          ),
        );
      } else {
        savedMedication = await notifier.updateMedication(
          widget.medicationId!,
          UpdateMedicationRequest(
            name: _nameController.text.trim(),
            dosage: _dosageController.text.trim(),
            frequency: _frequency,
            reminderTimes: _reminderTimes,
            startDate: _startDate,
            endDate: _endDate,
            notes: _notesController.text.trim().isEmpty
                ? null
                : _notesController.text.trim(),
          ),
        );
      }

      if (mounted) {
        if (savedMedication != null) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text(
                  widget.medicationId == null ? '创建成功' : '保存成功'),
              backgroundColor: Colors.green,
            ),
          );
          Navigator.of(context).pop(true);
        } else {
          setState(() {
            _isLoading = false;
          });
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('操作失败，请重试')),
          );
        }
      }
    } catch (e) {
      setState(() {
        _isLoading = false;
      });
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('错误: $e')),
        );
      }
    }
  }
}
