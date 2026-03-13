import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:go_router/go_router.dart';
import '../../providers/follow_up_provider.dart';

class FollowUpExecuteScreen extends StatefulWidget {
  final String followUpId;

  const FollowUpExecuteScreen({super.key, required this.followUpId});

  @override
  State<FollowUpExecuteScreen> createState() => _FollowUpExecuteScreenState();
}

class _FollowUpExecuteScreenState extends State<FollowUpExecuteScreen> {
  final _formKey = GlobalKey<FormState>();
  final _systolicController = TextEditingController();
  final _diastolicController = TextEditingController();
  final _heartRateController = TextEditingController();
  final _notesController = TextEditingController();
  String _medicationCompliance = 'good';

  Future<void> _handleSubmit() async {
    if (!_formKey.currentState!.validate()) return;

    final data = {
      'systolic': int.parse(_systolicController.text),
      'diastolic': int.parse(_diastolicController.text),
      'heartRate': _heartRateController.text.isNotEmpty 
          ? int.parse(_heartRateController.text) 
          : null,
      'medicationCompliance': _medicationCompliance,
      'notes': _notesController.text,
    };

    final success = await context.read<FollowUpProvider>()
        .completeFollowUp(widget.followUpId, data);

    if (success && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('随访已完成')),
      );
      context.go('/follow-ups');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('执行随访'),
        actions: [
          TextButton(
            onPressed: _handleSubmit,
            child: const Text('提交'),
          ),
        ],
      ),
      body: Form(
        key: _formKey,
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const Text(
                '生命体征',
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
                      Row(
                        children: [
                          Expanded(
                            child: TextFormField(
                              controller: _systolicController,
                              decoration: const InputDecoration(
                                labelText: '收缩压 *',
                                suffixText: 'mmHg',
                              ),
                              keyboardType: TextInputType.number,
                              validator: (value) {
                                if (value == null || value.isEmpty) {
                                  return '请输入收缩压';
                                }
                                return null;
                              },
                            ),
                          ),
                          const SizedBox(width: 16),
                          Expanded(
                            child: TextFormField(
                              controller: _diastolicController,
                              decoration: const InputDecoration(
                                labelText: '舒张压 *',
                                suffixText: 'mmHg',
                              ),
                              keyboardType: TextInputType.number,
                              validator: (value) {
                                if (value == null || value.isEmpty) {
                                  return '请输入舒张压';
                                }
                                return null;
                              },
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 16),
                      TextFormField(
                        controller: _heartRateController,
                        decoration: const InputDecoration(
                          labelText: '心率',
                          suffixText: '次/分',
                        ),
                        keyboardType: TextInputType.number,
                      ),
                    ],
                  ),
                ),
              ),
              
              const SizedBox(height: 24),
              
              const Text(
                '服药依从性',
                style: TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 16),
              
              Card(
                child: Column(
                  children: [
                    RadioListTile<String>(
                      title: const Text('规律服药'),
                      value: 'good',
                      groupValue: _medicationCompliance,
                      onChanged: (value) {
                        setState(() {
                          _medicationCompliance = value!;
                        });
                      },
                    ),
                    RadioListTile<String>(
                      title: const Text('偶尔漏服'),
                      value: 'fair',
                      groupValue: _medicationCompliance,
                      onChanged: (value) {
                        setState(() {
                          _medicationCompliance = value!;
                        });
                      },
                    ),
                    RadioListTile<String>(
                      title: const Text('经常漏服'),
                      value: 'poor',
                      groupValue: _medicationCompliance,
                      onChanged: (value) {
                        setState(() {
                          _medicationCompliance = value!;
                        });
                      },
                    ),
                    RadioListTile<String>(
                      title: const Text('未服药'),
                      value: 'none',
                      groupValue: _medicationCompliance,
                      onChanged: (value) {
                        setState(() {
                          _medicationCompliance = value!;
                        });
                      },
                    ),
                  ],
                ),
              ),
              
              const SizedBox(height: 24),
              
              const Text(
                '备注',
                style: TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 16),
              
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: TextFormField(
                    controller: _notesController,
                    decoration: const InputDecoration(
                      hintText: '请输入备注信息',
                      border: InputBorder.none,
                    ),
                    maxLines: 5,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  @override
  void dispose() {
    _systolicController.dispose();
    _diastolicController.dispose();
    _heartRateController.dispose();
    _notesController.dispose();
    super.dispose();
  }
}
