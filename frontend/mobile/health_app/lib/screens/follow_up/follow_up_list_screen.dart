import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:go_router/go_router.dart';
import '../../providers/follow_up_provider.dart';
import '../../widgets/follow_up_card.dart';

class FollowUpListScreen extends StatefulWidget {
  const FollowUpListScreen({super.key});

  @override
  State<FollowUpListScreen> createState() => _FollowUpListScreenState();
}

class _FollowUpListScreenState extends State<FollowUpListScreen> 
    with SingleTickerProviderStateMixin {
  late TabController _tabController;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 3, vsync: this);
    _tabController.addListener(_handleTabChange);
    _loadData();
  }

  void _handleTabChange() {
    if (!_tabController.indexIsChanging) {
      _loadData();
    }
  }

  Future<void> _loadData() async {
    String? status;
    switch (_tabController.index) {
      case 0:
        status = 'pending';
        break;
      case 1:
        status = 'completed';
        break;
      case 2:
        status = 'missed';
        break;
    }
    
    await context.read<FollowUpProvider>().loadFollowUps(status: status);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('随访管理'),
        bottom: TabBar(
          controller: _tabController,
          tabs: const [
            Tab(text: '待执行'),
            Tab(text: '已完成'),
            Tab(text: '已逾期'),
          ],
        ),
      ),
      body: TabBarView(
        controller: _tabController,
        children: [
          _buildFollowUpList('pending'),
          _buildFollowUpList('completed'),
          _buildFollowUpList('missed'),
        ],
      ),
    );
  }

  Widget _buildFollowUpList(String status) {
    return Consumer<FollowUpProvider>(
      builder: (context, provider, child) {
        if (provider.isLoading) {
          return const Center(child: CircularProgressIndicator());
        }

        final followUps = provider.followUps;

        if (followUps.isEmpty) {
          return Center(
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Icon(
                  Icons.inbox_outlined,
                  size: 64,
                  color: Colors.grey[400],
                ),
                const SizedBox(height: 16),
                Text(
                  '暂无${_getStatusText(status)}随访',
                  style: TextStyle(color: Colors.grey[600]),
                ),
              ],
            ),
          );
        }

        return RefreshIndicator(
          onRefresh: _loadData,
          child: ListView.builder(
            padding: const EdgeInsets.all(16),
            itemCount: followUps.length,
            itemBuilder: (context, index) {
              final followUp = followUps[index];
              return Padding(
                padding: const EdgeInsets.only(bottom: 12),
                child: FollowUpCard(
                  followUp: followUp,
                  onTap: () {
                    if (status == 'pending') {
                      context.go('/follow-ups/execute/${followUp.id}');
                    }
                  },
                ),
              );
            },
          ),
        );
      },
    );
  }

  String _getStatusText(String status) {
    switch (status) {
      case 'pending':
        return '待执行';
      case 'completed':
        return '已完成';
      case 'missed':
        return '已逾期';
      default:
        return '';
    }
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }
}
