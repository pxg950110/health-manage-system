import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:go_router/go_router.dart';
import '../../providers/patient_provider.dart';
import '../../widgets/patient_card.dart';

class PatientListScreen extends StatefulWidget {
  const PatientListScreen({super.key});

  @override
  State<PatientListScreen> createState() => _PatientListScreenState();
}

class _PatientListScreenState extends State<PatientListScreen> {
  final _searchController = TextEditingController();
  bool _isAiSearch = false;

  @override
  void initState() {
    super.initState();
    context.read<PatientProvider>().loadPatients(refresh: true);
  }

  Future<void> _handleSearch(String query) async {
    if (query.isEmpty) {
      context.read<PatientProvider>().loadPatients(refresh: true);
    } else {
      if (_isAiSearch) {
        context.read<PatientProvider>().aiSearch(query);
      } else {
        context.read<PatientProvider>().searchPatients(query);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('患者管理'),
        actions: [
          IconButton(
            icon: const Icon(Icons.filter_list),
            onPressed: () {
              // TODO: 筛选功能
            },
          ),
        ],
      ),
      body: Column(
        children: [
          // 搜索栏
          Container(
            padding: const EdgeInsets.all(16),
            child: Column(
              children: [
                TextField(
                  controller: _searchController,
                  decoration: InputDecoration(
                    hintText: _isAiSearch 
                      ? 'AI智能检索：例如"65岁以上高血压患者"'
                      : '搜索患者姓名、病历号、手机号',
                    prefixIcon: const Icon(Icons.search),
                    suffixIcon: IconButton(
                      icon: const Icon(Icons.clear),
                      onPressed: () {
                        _searchController.clear();
                        _handleSearch('');
                      },
                    ),
                  ),
                  onSubmitted: _handleSearch,
                ),
                const SizedBox(height: 8),
                Row(
                  children: [
                    const Text('AI智能检索'),
                    Switch(
                      value: _isAiSearch,
                      onChanged: (value) {
                        setState(() {
                          _isAiSearch = value;
                        });
                      },
                    ),
                  ],
                ),
              ],
            ),
          ),
          
          // 患者列表
          Expanded(
            child: Consumer<PatientProvider>(
              builder: (context, provider, child) {
                if (provider.isLoading && provider.patients.isEmpty) {
                  return const Center(child: CircularProgressIndicator());
                }

                if (provider.patients.isEmpty) {
                  return const Center(child: Text('暂无患者数据'));
                }

                return RefreshIndicator(
                  onRefresh: () => provider.loadPatients(refresh: true),
                  child: ListView.builder(
                    padding: const EdgeInsets.all(16),
                    itemCount: provider.patients.length,
                    itemBuilder: (context, index) {
                      final patient = provider.patients[index];
                      return Padding(
                        padding: const EdgeInsets.only(bottom: 12),
                        child: PatientCard(
                          patient: patient,
                          onTap: () {
                            context.go('/patients/${patient.id}');
                          },
                        ),
                      );
                    },
                  ),
                );
              },
            ),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          // TODO: 新增患者
        },
        child: const Icon(Icons.add),
      ),
    );
  }

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }
}
