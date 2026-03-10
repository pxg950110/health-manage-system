import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

/// 数据输入表单组件
class DataInputForm extends StatefulWidget {
  final String title;
  final List<DataInputField> fields;
  final String submitButtonText;
  final Future<bool> Function(Map<String, dynamic> data) onSubmit;
  final VoidCallback? onCancel;

  const DataInputForm({
    super.key,
    required this.title,
    required this.fields,
    this.submitButtonText = '保存',
    required this.onSubmit,
    this.onCancel,
  });

  @override
  State<DataInputForm> createState() => _DataInputFormState();
}

class _DataInputFormState extends State<DataInputForm> {
  final _formKey = GlobalKey<FormState>();
  final Map<String, TextEditingController> _controllers = {};
  bool _isSubmitting = false;

  @override
  void initState() {
    super.initState();
    for (final field in widget.fields) {
      _controllers[field.key] = TextEditingController(text: field.initialValue);
    }
  }

  @override
  void dispose() {
    for (final controller in _controllers.values) {
      controller.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      padding: EdgeInsets.only(
        left: 16,
        right: 16,
        top: 16,
        bottom: MediaQuery.of(context).viewInsets.bottom + 16,
      ),
      child: Form(
        key: _formKey,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // 标题
            Text(
              widget.title,
              style: Theme.of(context).textTheme.titleLarge?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
            ),
            const SizedBox(height: 24),
            
            // 字段列表
            ...widget.fields.map(_buildField),
            
            const SizedBox(height: 24),
            
            // 操作按钮
            Row(
              children: [
                if (widget.onCancel != null)
                  Expanded(
                    child: OutlinedButton(
                      onPressed: widget.onCancel,
                      child: const Text('取消'),
                    ),
                  ),
                if (widget.onCancel != null) const SizedBox(width: 16),
                Expanded(
                  flex: widget.onCancel != null ? 1 : 1,
                  child: ElevatedButton(
                    onPressed: _isSubmitting ? null : _handleSubmit,
                    child: _isSubmitting
                        ? const SizedBox(
                            width: 20,
                            height: 20,
                            child: CircularProgressIndicator(
                              strokeWidth: 2,
                              color: Colors.white,
                            ),
                          )
                        : Text(widget.submitButtonText),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildField(DataInputField field) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            field.label,
            style: const TextStyle(
              fontSize: 14,
              fontWeight: FontWeight.w500,
            ),
          ),
          const SizedBox(height: 8),
          _buildInputWidget(field),
        ],
      ),
    );
  }

  Widget _buildInputWidget(DataInputField field) {
    switch (field.type) {
      case DataInputType.number:
        return TextFormField(
          controller: _controllers[field.key],
          keyboardType: TextInputType.numberWithOptions(
            decimal: field.allowDecimal,
            signed: false,
          ),
          inputFormatters: [
            FilteringTextInputFormatter.allow(
              RegExp(field.allowDecimal ? r'[0-9.]' : r'[0-9]'),
            ),
          ],
          decoration: InputDecoration(
            hintText: field.hintText,
            suffixText: field.suffixText,
            border: OutlineInputBorder(
              borderRadius: BorderRadius.circular(12),
            ),
            contentPadding: const EdgeInsets.symmetric(
              horizontal: 16,
              vertical: 12,
            ),
          ),
          validator: field.validator,
        );
      
      case DataInputType.dropdown:
        return DropdownButtonFormField<String>(
          value: _controllers[field.key]?.text.isEmpty == true
              ? null
              : _controllers[field.key]?.text,
          decoration: InputDecoration(
            border: OutlineInputBorder(
              borderRadius: BorderRadius.circular(12),
            ),
            contentPadding: const EdgeInsets.symmetric(
              horizontal: 16,
              vertical: 12,
            ),
          ),
          items: field.options?.map((option) {
            return DropdownMenuItem(
              value: option,
              child: Text(option),
            );
          }).toList(),
          onChanged: (value) {
            _controllers[field.key]?.text = value ?? '';
          },
          validator: field.validator,
        );
      
      case DataInputType.text:
        return TextFormField(
          controller: _controllers[field.key],
          decoration: InputDecoration(
            hintText: field.hintText,
            border: OutlineInputBorder(
              borderRadius: BorderRadius.circular(12),
            ),
            contentPadding: const EdgeInsets.symmetric(
              horizontal: 16,
              vertical: 12,
            ),
          ),
          maxLines: field.maxLines,
          validator: field.validator,
        );
      
      case DataInputType.datetime:
        return TextFormField(
          controller: _controllers[field.key],
          readOnly: true,
          decoration: InputDecoration(
            hintText: field.hintText,
            suffixIcon: const Icon(Icons.calendar_today),
            border: OutlineInputBorder(
              borderRadius: BorderRadius.circular(12),
            ),
            contentPadding: const EdgeInsets.symmetric(
              horizontal: 16,
              vertical: 12,
            ),
          ),
          onTap: () async {
            final date = await showDatePicker(
              context: context,
              initialDate: DateTime.now(),
              firstDate: DateTime(2000),
              lastDate: DateTime.now(),
            );
            if (date != null) {
              final time = await showTimePicker(
                context: context,
                initialTime: TimeOfDay.now(),
              );
              if (time != null) {
                final dateTime = DateTime(
                  date.year,
                  date.month,
                  date.day,
                  time.hour,
                  time.minute,
                );
                _controllers[field.key]?.text = dateTime.toString();
              }
            }
          },
        );
    }
  }

  Future<void> _handleSubmit() async {
    if (!_formKey.currentState!.validate()) return;

    setState(() => _isSubmitting = true);

    try {
      final data = <String, dynamic>{};
      for (final entry in _controllers.entries) {
        data[entry.key] = entry.value.text;
      }

      final success = await widget.onSubmit(data);
      
      if (mounted) {
        if (success) {
          Navigator.of(context).pop(true);
        } else {
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('保存失败，请重试')),
          );
        }
      }
    } finally {
      if (mounted) {
        setState(() => _isSubmitting = false);
      }
    }
  }
}

/// 数据输入字段配置
class DataInputField {
  final String key;
  final String label;
  final DataInputType type;
  final String? hintText;
  final String? suffixText;
  final String? initialValue;
  final List<String>? options;
  final bool allowDecimal;
  final int? maxLines;
  final String? Function(String?)? validator;

  const DataInputField({
    required this.key,
    required this.label,
    this.type = DataInputType.text,
    this.hintText,
    this.suffixText,
    this.initialValue,
    this.options,
    this.allowDecimal = true,
    this.maxLines = 1,
    this.validator,
  });
}

/// 数据输入类型
enum DataInputType {
  text,
  number,
  dropdown,
  datetime,
}
