import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/department_provider.dart';
import '../models/department.dart';
import '../../../shared/widgets/cards/department_card.dart';

class DepartmentListScreen extends ConsumerStatefulWidget {
  final String hospitalId;

  const DepartmentListScreen({
    super.key,
    required this.hospitalId,
  });

  @override
  ConsumerState<DepartmentListScreen> createState() =>
      _DepartmentListScreenState();
}

class _DepartmentListScreenState extends ConsumerState<DepartmentListScreen> {
  String _selectedCategory = '全部';

  @override
  Widget build(BuildContext context) {
    final departmentsAsync =
        ref.watch(departmentListProvider(widget.hospitalId));
    final categoriesAsync =
        ref.watch(departmentCategoriesProvider(widget.hospitalId));

    return Scaffold(
      appBar: AppBar(
        title: const Text('选择科室'),
      ),
      body: Column(
        children: [
          // 科室分类标签
          categoriesAsync.when(
            data: (categories) {
              final allCategories = ['全部', ...categories];
              return Container(
                height: 50,
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: ListView.builder(
                  scrollDirection: Axis.horizontal,
                  itemCount: allCategories.length,
                  itemBuilder: (context, index) {
                    final category = allCategories[index];
                    return Padding(
                      padding: const EdgeInsets.only(right: 8),
                      child: FilterChip(
                        label: Text(category),
                        selected: _selectedCategory == category,
                        onSelected: (selected) {
                          setState(() {
                            _selectedCategory = category;
                          });
                        },
                        selectedColor: Theme.of(context).primaryColor.withOpacity(0.2),
                        checkmarkColor: Theme.of(context).primaryColor,
                      ),
                    );
                  },
                ),
              );
            },
            loading: () => const SizedBox(height: 50),
            error: (_, __) => const SizedBox(height: 50),
          ),

          const SizedBox(height: 8),

          // 科室列表
          Expanded(
            child: departmentsAsync.when(
              data: (departments) {
                final filteredDepartments = _selectedCategory == '全部'
                    ? departments
                    : departments
                        .where((d) => d.category == _selectedCategory)
                        .toList();

                if (filteredDepartments.isEmpty) {
                  return Center(
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(
                          Icons.category_outlined,
                          size: 64,
                          color: Colors.grey.shade400,
                        ),
                        const SizedBox(height: 16),
                        Text(
                          '暂无科室',
                          style: TextStyle(
                            fontSize: 16,
                            color: Colors.grey.shade600,
                          ),
                        ),
                      ],
                    ),
                  );
                }

                return ListView.builder(
                  padding: const EdgeInsets.all(16),
                  itemCount: filteredDepartments.length,
                  itemBuilder: (context, index) {
                    final department = filteredDepartments[index];
                    return DepartmentCard(
                      department: department,
                      onTap: () {
                        context.go(
                          '/appointment/departments/${department.id}/doctors',
                        );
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
                      onPressed: () => ref.refresh(
                        departmentListProvider(widget.hospitalId),
                      ),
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
}
