import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/consultation_doctor_provider.dart';
import '../widgets/consultation_doctor_card.dart';

class DoctorSelectScreen extends ConsumerStatefulWidget {
  final String? departmentId;
  
  const DoctorSelectScreen({
    super.key,
    this.departmentId,
  });
  
  @override
  ConsumerState<DoctorSelectScreen> createState() => _DoctorSelectScreenState();
}

class _DoctorSelectScreenState extends ConsumerState<DoctorSelectScreen> {
  String _selectedFilter = '全部';
  
  @override
  Widget build(BuildContext context) {
    final doctorsAsync = ref.watch(consultationDoctorListProvider(widget.departmentId));
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('选择问诊医生'),
        actions: [
          IconButton(
            icon: const Icon(Icons.filter_list),
            onPressed: () {
              _showFilterDialog();
            },
          ),
        ],
      ),
      body: Column(
        children: [
          // 筛选条�?          Container(
            height: 50,
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: ListView(
              scrollDirection: Axis.horizontal,
              children: [
                _buildFilterChip('全部', '全部'),
                _buildFilterChip('在线', '在线'),
                _buildFilterChip('好评优先', '好评优先'),
                _buildFilterChip('价格最�?, '价格最�?),
              ],
            ),
          ),
          
          // 医生列表
          Expanded(
            child: doctorsAsync.when(
              data: (doctors) {
                final filteredDoctors = _filterDoctors(doctors);
                
                if (filteredDoctors.isEmpty) {
                  return const Center(
                    child: Text('暂无符合条件的医�?),
                  );
                }
                
                return ListView.builder(
                  padding: const EdgeInsets.all(16),
                  itemCount: filteredDoctors.length,
                  itemBuilder: (context, index) {
                    final doctor = filteredDoctors[index];
                    return ConsultationDoctorCard(
                      doctor: doctor,
                      onTap: () {
                        context.go('/consultation/doctors/${doctor.id}/chat');
                      },
                    );
                  },
                );
              },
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
                        ref.invalidate(consultationDoctorListProvider(widget.departmentId));
                      },
                      child: const Text('重试'),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
  
  Widget _buildFilterChip(String label, String filter) {
    final isSelected = _selectedFilter == filter;
    
    return Padding(
      padding: const EdgeInsets.only(right: 8),
      child: FilterChip(
        label: Text(label),
        selected: isSelected,
        onSelected: (value) {
          setState(() {
            _selectedFilter = filter;
          });
        },
        selectedColor: Theme.of(context).primaryColor.withOpacity(0.2),
        checkmarkColor: Theme.of(context).primaryColor,
      ),
    );
  }
  
  List<dynamic> _filterDoctors(List<dynamic> doctors) {
    switch (_selectedFilter) {
      case '在线':
        return doctors.where((d) => d.isOnline == true).toList();
      case '好评优先':
        return List.from(doctors)
          ..sort((a, b) => (b.rating ?? 0).compareTo(a.rating ?? 0));
      case '价格最�?:
        return List.from(doctors)
          ..sort((a, b) => (a.price ?? 0).compareTo(b.price ?? 0));
      default:
        return doctors;
    }
  }
  
  void _showFilterDialog() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('筛选医�?),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            // TODO: 添加更多筛选条�?          ],
        ),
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
}
