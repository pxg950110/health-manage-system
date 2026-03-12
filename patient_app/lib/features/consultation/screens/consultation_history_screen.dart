import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/consultation_history_provider.dart';
import '../widgets/consultation_history_card.dart';

class ConsultationHistoryScreen extends ConsumerStatefulWidget {
  const ConsultationHistoryScreen({super.key});
  
  @override
  ConsumerState<ConsultationHistoryScreen> createState() => _ConsultationHistoryScreenState();
}

class _ConsultationHistoryScreenState extends ConsumerState<ConsultationHistoryScreen> {
  String _selectedFilter = '全部';
  
  @override
  Widget build(BuildContext context) {
    final historyAsync = ref.watch(consultationHistoryProvider);
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('问诊历史'),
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
                _buildFilterChip('进行�?, '进行�?),
                _buildFilterChip('已完�?, '已完�?),
                _buildFilterChip('已取�?, '已取�?),
              ],
            ),
          ),
          
          // 问诊历史列表
          Expanded(
            child: historyAsync.when(
              data: (consultations) {
                final filteredConsultations = _filterConsultations(consultations);
                
                if (filteredConsultations.isEmpty) {
                  return const Center(
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(Icons.history, size: 48, color: Colors.grey),
                        SizedBox(height: 16),
                        Text('暂无问诊记录'),
                      ],
                    ),
                  );
                }
                
                return ListView.builder(
                  padding: const EdgeInsets.all(16),
                  itemCount: filteredConsultations.length,
                  itemBuilder: (context, index) {
                    final consultation = filteredConsultations[index];
                    return ConsultationHistoryCard(
                      consultation: consultation,
                      onTap: () {
                        context.go('/consultation/${consultation.id}');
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
                        ref.invalidate(consultationHistoryProvider);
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
  
  List<dynamic> _filterConsultations(List<dynamic> consultations) {
    // TODO: 根据状态筛�?    return consultations;
  }
  
  void _showFilterDialog() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('筛选问诊记�?),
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
