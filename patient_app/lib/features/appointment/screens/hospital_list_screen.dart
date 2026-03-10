import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/hospital_provider.dart';
import '../../../shared/widgets/cards/hospital_card.dart';
import '../../../shared/widgets/inputs/search_bar.dart';

class HospitalListScreen extends ConsumerStatefulWidget {
  const HospitalListScreen({super.key});

  @override
  ConsumerState<HospitalListScreen> createState() => _HospitalListScreenState();
}

class _HospitalListScreenState extends ConsumerState<HospitalListScreen> {
  String _searchQuery = '';

  @override
  Widget build(BuildContext context) {
    final hospitalsAsync = ref.watch(hospitalListProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('选择医院'),
        actions: [
          IconButton(
            icon: const Icon(Icons.my_location),
            onPressed: _handleLocationTap,
            tooltip: '附近医院',
          ),
        ],
      ),
      body: Column(
        children: [
          // 搜索栏
          Padding(
            padding: const EdgeInsets.all(16),
            child: SearchBar(
              hint: '搜索医院名称、地址',
              onSearch: (query) {
                setState(() => _searchQuery = query);
                ref.read(hospitalListProvider.notifier).searchHospitals(query);
              },
              onChanged: (query) {
                setState(() => _searchQuery = query);
              },
            ),
          ),

          // 医院列表
          Expanded(
            child: hospitalsAsync.when(
              data: (hospitals) {
                if (hospitals.isEmpty) {
                  return Center(
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(
                          Icons.search_off,
                          size: 64,
                          color: Colors.grey.shade400,
                        ),
                        const SizedBox(height: 16),
                        Text(
                          _searchQuery.isEmpty ? '暂无医院数据' : '未找到匹配的医院',
                          style: TextStyle(
                            fontSize: 16,
                            color: Colors.grey.shade600,
                          ),
                        ),
                      ],
                    ),
                  );
                }

                return RefreshIndicator(
                  onRefresh: () =>
                      ref.read(hospitalListProvider.notifier).loadHospitals(),
                  child: ListView.builder(
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    itemCount: hospitals.length,
                    itemBuilder: (context, index) {
                      final hospital = hospitals[index];
                      return HospitalCard(
                        hospital: hospital,
                        onTap: () {
                          context.go(
                            '/appointment/hospitals/${hospital.id}/departments',
                          );
                        },
                      );
                    },
                  ),
                );
              },
              loading: () => const Center(
                child: CircularProgressIndicator(),
              ),
              error: (error, stack) => Center(
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(
                      Icons.error_outline,
                      size: 64,
                      color: Colors.grey.shade400,
                    ),
                    const SizedBox(height: 16),
                    Text(
                      '加载失败',
                      style: TextStyle(
                        fontSize: 16,
                        color: Colors.grey.shade600,
                      ),
                    ),
                    const SizedBox(height: 8),
                    TextButton(
                      onPressed: () =>
                          ref.read(hospitalListProvider.notifier).loadHospitals(),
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

  void _handleLocationTap() {
    // TODO: 获取当前位置并加载附近医院
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('正在定位附近医院...'),
        duration: Duration(seconds: 2),
      ),
    );
  }
}
