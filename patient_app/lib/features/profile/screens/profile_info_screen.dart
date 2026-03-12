import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/profile_provider.dart';

class ProfileInfoScreen extends ConsumerWidget {
  const ProfileInfoScreen({super.key});
  
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final profileState = ref.watch(profileProvider);
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('个人信息'),
        actions: [
          IconButton(
            icon: const Icon(Icons.edit),
            onPressed: () => context.go('/profile/edit'),
          ),
        ],
      ),
      body: profileState.when(
        data: (state) {
          final profile = state.profile;
          if (profile == null) {
            return const Center(child: Text('暂无个人信息'));
          }
          
          return ListView(
            children: [
              // 头像
              ListTile(
                leading: const Icon(Icons.photo_camera),
                title: const Text('头像'),
                trailing: CircleAvatar(
                  backgroundImage: profile.avatar != null
                      ? NetworkImage(profile.avatar!)
                      : null,
                  child: profile.avatar == null
                      ? const Icon(Icons.person)
                      : null,
                ),
                onTap: () {
                  _showAvatarOptions(context, ref);
                },
              ),
              const Divider(),
              
              // 基本信息
              _buildSection('基本信息'),
              _buildInfoTile('姓名', profile.name),
              _buildInfoTile('性别', profile.gender),
              _buildInfoTile('出生日期', profile.birthDate),
              _buildInfoTile('手机�?, profile.phone),
              _buildInfoTile('身份证号', profile.idCard),
              _buildInfoTile('邮箱', profile.email ?? '未设�?),
              
              const Divider(),
              
              // 健康信息
              _buildSection('健康信息'),
              _buildInfoTile('血�?, profile.bloodType ?? '未设�?),
              _buildInfoTile('身高', '${profile.height ?? '-'} cm'),
              _buildInfoTile('体重', '${profile.weight ?? '-'} kg'),
              _buildInfoTile('过敏�?, profile.allergyHistory ?? '�?),
              _buildInfoTile('既往病史', profile.medicalHistory ?? '�?),
              
              const Divider(),
              
              // 紧急联系人
              _buildSection('紧急联系人'),
              _buildInfoTile('紧急联系人', profile.emergencyContact ?? '未设�?),
              _buildInfoTile('联系电话', profile.emergencyPhone ?? '未设�?),
              
              const SizedBox(height: 20),
            ],
          );
        },
        loading: () => const Center(
          child: CircularProgressIndicator(),
        ),
        error: (error, stack) => Center(
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Text('加载失败: $error'),
              const SizedBox(height: 16),
              ElevatedButton(
                onPressed: () => ref.read(profileProvider.notifier).loadProfile(),
                child: const Text('重试'),
              ),
            ],
          ),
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
  
  Widget _buildInfoTile(String label, String value) {
    return ListTile(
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
          fontWeight: FontWeight.w500,
          color: Colors.black87,
        ),
      ),
    );
  }
  
  void _showAvatarOptions(BuildContext context, WidgetRef ref) {
    showModalBottomSheet(
      context: context,
      builder: (context) => SafeArea(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              leading: const Icon(Icons.camera_alt),
              title: const Text('拍照'),
              onTap: () {
                Navigator.pop(context);
                // TODO: 实现拍照功能
              },
            ),
            ListTile(
              leading: const Icon(Icons.photo_library),
              title: const Text('从相册选择'),
              onTap: () {
                Navigator.pop(context);
                // TODO: 实现从相册选择功能
              },
            ),
          ],
        ),
      ),
    );
  }
}
