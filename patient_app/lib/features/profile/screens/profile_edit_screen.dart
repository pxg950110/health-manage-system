import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../providers/profile_provider.dart';
import '../models/profile.dart';

class ProfileEditScreen extends ConsumerStatefulWidget {
  const ProfileEditScreen({super.key});

  @override
  ConsumerState<ProfileEditScreen> createState() => _ProfileEditScreenState();
}

class _ProfileEditScreenState extends ConsumerState<ProfileEditScreen> {
  final _formKey = GlobalKey<FormState>();
  late TextEditingController _nameController;
  late TextEditingController _phoneController;
  late TextEditingController _emailController;
  late TextEditingController _idCardController;
  late TextEditingController _birthDateController;
  String? _selectedGender;
  String? _selectedBloodType;
  late TextEditingController _heightController;
  late TextEditingController _weightController;
  late TextEditingController _allergyController;
  late TextEditingController _medicalController;
  late TextEditingController _emergencyContactController;
  late TextEditingController _emergencyPhoneController;
  
  bool _isLoading = false;

  @override
  void initState() {
    super.initState();
    _nameController = TextEditingController();
    _phoneController = TextEditingController();
    _emailController = TextEditingController();
    _idCardController = TextEditingController();
    _birthDateController = TextEditingController();
    _heightController = TextEditingController();
    _weightController = TextEditingController();
    _allergyController = TextEditingController();
    _medicalController = TextEditingController();
    _emergencyContactController = TextEditingController();
    _emergencyPhoneController = TextEditingController();
    
    // 延迟加载现有数据
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _loadProfileData();
    });
  }
  
  void _loadProfileData() {
    final profileState = ref.read(profileProvider);
    profileState.when(
      data: (state) {
        final profile = state.profile;
        if (profile != null) {
          _nameController.text = profile.name;
          _phoneController.text = profile.phone;
          _emailController.text = profile.email ?? '';
          _idCardController.text = profile.idCard;
          _birthDateController.text = profile.birthDate;
          _selectedGender = profile.gender;
          _selectedBloodType = profile.bloodType;
          _heightController.text = profile.height?.toString() ?? '';
          _weightController.text = profile.weight?.toString() ?? '';
          _allergyController.text = profile.allergyHistory ?? '';
          _medicalController.text = profile.medicalHistory ?? '';
          _emergencyContactController.text = profile.emergencyContact ?? '';
          _emergencyPhoneController.text = profile.emergencyPhone ?? '';
          setState(() {});
        }
      },
      loading: () {},
      error: (error, stack) {},
    );
  }

  @override
  void dispose() {
    _nameController.dispose();
    _phoneController.dispose();
    _emailController.dispose();
    _idCardController.dispose();
    _birthDateController.dispose();
    _heightController.dispose();
    _weightController.dispose();
    _allergyController.dispose();
    _medicalController.dispose();
    _emergencyContactController.dispose();
    _emergencyPhoneController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('编辑个人信息'),
        actions: [
          TextButton(
            onPressed: _isLoading ? null : _handleSave,
            child: const Text('保存'),
          ),
        ],
      ),
      body: Form(
        key: _formKey,
        child: ListView(
          children: [
            // 基本信息
            _buildSection('基本信息'),
            _buildTextField(
              controller: _nameController,
              label: '姓名',
              icon: Icons.person,
              validator: (value) {
                if (value == null || value.isEmpty) {
                  return '请输入姓�?;
                }
                return null;
              },
            ),
            _buildDropdownField(
              value: _selectedGender,
              label: '性别',
              icon: Icons.wc,
              items: ['�?, '�?],
              onChanged: (value) {
                setState(() {
                  _selectedGender = value;
                });
              },
            ),
            _buildTextField(
              controller: _birthDateController,
              label: '出生日期',
              icon: Icons.calendar_today,
              readOnly: true,
              onTap: () => _selectBirthDate(context),
            ),
            _buildTextField(
              controller: _phoneController,
              label: '手机�?,
              icon: Icons.phone,
              keyboardType: TextInputType.phone,
              validator: (value) {
                if (value == null || value.isEmpty) {
                  return '请输入手机号';
                }
                if (!RegExp(r'^1[3-9]\d{9}$').hasMatch(value)) {
                  return '请输入正确的手机�?;
                }
                return null;
              },
            ),
            _buildTextField(
              controller: _idCardController,
              label: '身份证号',
              icon: Icons.badge,
              validator: (value) {
                if (value == null || value.isEmpty) {
                  return '请输入身份证�?;
                }
                if (!RegExp(r'^\d{17}[\dXx]$').hasMatch(value)) {
                  return '请输入正确的身份证号';
                }
                return null;
              },
            ),
            _buildTextField(
              controller: _emailController,
              label: '邮箱',
              icon: Icons.email,
              keyboardType: TextInputType.emailAddress,
              validator: (value) {
                if (value != null && value.isNotEmpty) {
                  if (!RegExp(r'^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$').hasMatch(value)) {
                    return '请输入正确的邮箱地址';
                  }
                }
                return null;
              },
            ),
            
            const Divider(),
            
            // 健康信息
            _buildSection('健康信息'),
            _buildDropdownField(
              value: _selectedBloodType,
              label: '血�?,
              icon: Icons.bloodtype,
              items: ['A�?, 'B�?, 'AB�?, 'O�?],
              onChanged: (value) {
                setState(() {
                  _selectedBloodType = value;
                });
              },
            ),
            _buildTextField(
              controller: _heightController,
              label: '身高 (cm)',
              icon: Icons.height,
              keyboardType: TextInputType.number,
            ),
            _buildTextField(
              controller: _weightController,
              label: '体重 (kg)',
              icon: Icons.monitor_weight,
              keyboardType: TextInputType.number,
            ),
            _buildTextField(
              controller: _allergyController,
              label: '过敏�?,
              icon: Icons.warning_amber,
              maxLines: 2,
            ),
            _buildTextField(
              controller: _medicalController,
              label: '既往病史',
              icon: Icons.history,
              maxLines: 2,
            ),
            
            const Divider(),
            
            // 紧急联系人
            _buildSection('紧急联系人'),
            _buildTextField(
              controller: _emergencyContactController,
              label: '紧急联系人',
              icon: Icons.contact_phone,
            ),
            _buildTextField(
              controller: _emergencyPhoneController,
              label: '联系电话',
              icon: Icons.phone,
              keyboardType: TextInputType.phone,
            ),
            
            const SizedBox(height: 32),
          ],
        ),
      ),
    );
  }

  Widget _buildSection(String title) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
      child: Text(
        title,
        style: const TextStyle(
          fontSize: 14,
          color: Colors.grey,
          fontWeight: FontWeight.bold,
        ),
      ),
    );
  }

  Widget _buildTextField({
    required TextEditingController controller,
    required String label,
    required IconData icon,
    TextInputType keyboardType = TextInputType.text,
    bool readOnly = false,
    int maxLines = 1,
    VoidCallback? onTap,
    String? Function(String?)? validator,
  }) {
    return ListTile(
      leading: Icon(icon, color: Colors.grey),
      title: TextFormField(
        controller: controller,
        keyboardType: keyboardType,
        readOnly: readOnly,
        maxLines: maxLines,
        decoration: InputDecoration(
          labelText: label,
          border: InputBorder.none,
        ),
        validator: validator,
        onTap: onTap,
      ),
    );
  }

  Widget _buildDropdownField({
    required String? value,
    required String label,
    required IconData icon,
    required List<String> items,
    required ValueChanged<String?> onChanged,
  }) {
    return ListTile(
      leading: Icon(icon, color: Colors.grey),
      title: DropdownButtonFormField<String>(
        value: value,
        decoration: InputDecoration(
          labelText: label,
          border: InputBorder.none,
        ),
        items: items.map((item) {
          return DropdownMenuItem(
            value: item,
            child: Text(item),
          );
        }).toList(),
        onChanged: onChanged,
      ),
    );
  }

  Future<void> _selectBirthDate(BuildContext context) async {
    final picked = await showDatePicker(
      context: context,
      initialDate: DateTime.now().subtract(const Duration(days: 365 * 20)),
      firstDate: DateTime(1900),
      lastDate: DateTime.now(),
    );
    if (picked != null) {
      setState(() {
        _birthDateController.text = '${picked.year}-${picked.month.toString().padLeft(2, '0')}-${picked.day.toString().padLeft(2, '0')}';
      });
    }
  }

  Future<void> _handleSave() async {
    if (!_formKey.currentState!.validate()) {
      return;
    }

    setState(() {
      _isLoading = true;
    });

    try {
      final profileState = ref.read(profileProvider);
      await profileState.when(
        data: (state) async {
          final currentProfile = state.profile;
          if (currentProfile == null) return;

          final updatedProfile = Profile(
            id: currentProfile.id,
            name: _nameController.text,
            phone: _phoneController.text,
            email: _emailController.text.isEmpty ? null : _emailController.text,
            idCard: _idCardController.text,
            birthDate: _birthDateController.text,
            gender: _selectedGender ?? currentProfile.gender,
            avatar: currentProfile.avatar,
            bloodType: _selectedBloodType,
            height: _heightController.text.isEmpty ? null : double.tryParse(_heightController.text),
            weight: _weightController.text.isEmpty ? null : double.tryParse(_weightController.text),
            allergyHistory: _allergyController.text.isEmpty ? null : _allergyController.text,
            medicalHistory: _medicalController.text.isEmpty ? null : _medicalController.text,
            emergencyContact: _emergencyContactController.text.isEmpty ? null : _emergencyContactController.text,
            emergencyPhone: _emergencyPhoneController.text.isEmpty ? null : _emergencyPhoneController.text,
            createdAt: currentProfile.createdAt,
            updatedAt: DateTime.now(),
          );

          final success = await ref.read(profileProvider.notifier).updateProfile(updatedProfile);
          
          if (mounted) {
            if (success) {
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('保存成功')),
              );
              Navigator.pop(context);
            } else {
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('保存失败')),
              );
            }
          }
        },
        loading: () {},
        error: (error, stack) {},
      );
    } finally {
      if (mounted) {
        setState(() {
          _isLoading = false;
        });
      }
    }
  }
}
