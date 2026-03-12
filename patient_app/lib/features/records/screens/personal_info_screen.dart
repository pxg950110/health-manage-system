import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../providers/personal_info_provider.dart';
import '../../../../shared/widgets/buttons/quick_action_button.dart';

/// 个人基本信息页面
class PersonalInfoScreen extends ConsumerWidget {
  const PersonalInfoScreen({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final infoAsync = ref.watch(personalInfoProvider);
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('个人信息'),
        actions: [
          IconButton(
            icon: const Icon(Icons.edit),
            onPressed: () {
              // 编辑个人信息
              _showEditDialog(context, ref);
            },
          ),
        ],
      ),
      body: infoAsync.when(
        data: (info) => SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            children: [
              // 头像
              Center(
                child: Stack(
                  children: [
                    CircleAvatar(
                      radius: 50,
                      backgroundImage: info.avatar != null
                          ? NetworkImage(info.avatar!)
                          : null,
                      child: info.avatar == null
                          ? Text(
                              info.name.isNotEmpty ? info.name[0] : '?',
                              style: const TextStyle(fontSize: 40),
                            )
                          : null,
                    ),
                    Positioned(
                      bottom: 0,
                      right: 0,
                      child: Container(
                        decoration: BoxDecoration(
                          color: Theme.of(context).primaryColor,
                          shape: BoxShape.circle,
                        ),
                        child: IconButton(
                          icon: const Icon(
                            Icons.camera_alt,
                            color: Colors.white,
                            size: 20,
                          ),
                          onPressed: () {
                            // 修改头像
                            _showAvatarOptions(context, ref);
                          },
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              
              const SizedBox(height: 24),
              
              // 基本信息
              Card(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Padding(
                      padding: const EdgeInsets.all(16),
                      child: Text(
                        '基本信息',
                        style: Theme.of(context).textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.bold,
                            ),
                      ),
                    ),
                    const Divider(height: 1),
                    _buildInfoTile(context, '姓名', info.name, icon: Icons.person),
                    _buildInfoTile(context, '性别', info.gender, icon: Icons.wc),
                    _buildInfoTile(context, '出生日期', info.birthDate, icon: Icons.cake),
                    _buildInfoTile(context, '身份证号', info.idCard, icon: Icons.badge),
                    _buildInfoTile(context, '联系电话', info.phone, icon: Icons.phone),
                    if (info.address != null)
                      _buildInfoTile(context, '家庭住址', info.address!, icon: Icons.home),
                  ],
                ),
              ),
              
              const SizedBox(height: 16),
              
              // 健康信息
              Card(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Padding(
                      padding: const EdgeInsets.all(16),
                      child: Text(
                        '健康信息',
                        style: Theme.of(context).textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.bold,
                            ),
                      ),
                    ),
                    const Divider(height: 1),
                    if (info.bloodType != null)
                      _buildInfoTile(context, '血�?, info.bloodType!, icon: Icons.bloodtype),
                    if (info.height != null)
                      _buildInfoTile(context, '身高', '${info.height!.toStringAsFixed(1)} cm', icon: Icons.height),
                    if (info.weight != null)
                      _buildInfoTile(context, '体重', '${info.weight!.toStringAsFixed(1)} kg', icon: Icons.monitor_weight),
                    if (info.allergyHistory != null && info.allergyHistory!.isNotEmpty)
                      _buildInfoTile(context, '过敏�?, info.allergyHistory!, icon: Icons.warning),
                    if (info.medicalHistory != null && info.medicalHistory!.isNotEmpty)
                      _buildInfoTile(context, '既往病史', info.medicalHistory!, icon: Icons.history),
                  ],
                ),
              ),
              
              const SizedBox(height: 16),
              
              // 紧急联系人
              Card(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Padding(
                      padding: const EdgeInsets.all(16),
                      child: Text(
                        '紧急联系人',
                        style: Theme.of(context).textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.bold,
                            ),
                      ),
                    ),
                    const Divider(height: 1),
                    if (info.emergencyContact != null && info.emergencyContact!.isNotEmpty)
                      _buildInfoTile(context, '紧急联系人', info.emergencyContact!, icon: Icons.contact_phone),
                    if (info.emergencyPhone != null && info.emergencyPhone!.isNotEmpty)
                      _buildInfoTile(context, '联系电话', info.emergencyPhone!, icon: Icons.phone_in_talk),
                    if (info.emergencyContact == null && info.emergencyPhone == null)
                      const Padding(
                        padding: EdgeInsets.all(16),
                        child: Center(
                          child: Text(
                            '暂无紧急联系人信息',
                            style: TextStyle(color: Colors.grey),
                          ),
                        ),
                      ),
                  ],
                ),
              ),
              
              const SizedBox(height: 24),
            ],
          ),
        ),
        loading: () => const Center(
          child: CircularProgressIndicator(),
        ),
        error: (error, stack) => Center(
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              const Icon(Icons.error_outline, size: 48, color: Colors.grey),
              const SizedBox(height: 16),
              Text('加载失败: $error'),
              const SizedBox(height: 16),
              ElevatedButton(
                onPressed: () {
                  ref.invalidate(personalInfoProvider);
                },
                child: const Text('重试'),
              ),
            ],
          ),
        ),
      ),
    );
  }
  
  /// 构建信息�?  Widget _buildInfoTile(
    BuildContext context,
    String label,
    String value, {
    IconData? icon,
  }) {
    return ListTile(
      leading: icon != null ? Icon(icon, color: Colors.grey.shade600) : null,
      title: Text(
        label,
        style: TextStyle(
          fontSize: 14,
          color: Colors.grey.shade600,
        ),
      ),
      subtitle: Text(
        value,
        style: const TextStyle(
          fontSize: 16,
          color: Colors.black87,
        ),
      ),
    );
  }
  
  /// 显示编辑对话�?  void _showEditDialog(BuildContext context, WidgetRef ref) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('编辑个人信息'),
        content: const Text('编辑功能开发中...'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('取消'),
          ),
          ElevatedButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('确定'),
          ),
        ],
      ),
    );
  }
  
  /// 显示头像选项
  void _showAvatarOptions(BuildContext context, WidgetRef ref) {
    showModalBottomSheet(
      context: context,
      builder: (context) => SafeArea(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              leading: const Icon(Icons.photo_camera),
              title: const Text('拍照'),
              onTap: () {
                Navigator.pop(context);
                // 拍照
              },
            ),
            ListTile(
              leading: const Icon(Icons.photo_library),
              title: const Text('从相册选择'),
              onTap: () {
                Navigator.pop(context);
                // 从相册选择
              },
            ),
          ],
        ),
      ),
    );
  }
}
