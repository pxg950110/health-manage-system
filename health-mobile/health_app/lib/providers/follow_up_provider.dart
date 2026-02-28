import 'package:flutter/foundation.dart';
import '../models/follow_up.dart';
import '../services/api/follow_up_api.dart';

class FollowUpProvider extends ChangeNotifier {
  List<FollowUp> _followUps = [];
  List<FollowUp> _todoList = [];
  bool _isLoading = false;
  String? _error;

  List<FollowUp> get followUps => _followUps;
  List<FollowUp> get todoList => _todoList;
  bool get isLoading => _isLoading;
  String? get error => _error;

  // 加载随访列表
  Future<void> loadFollowUps({String? status}) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _followUps = await FollowUpApi.getFollowUps(status: status);
      _isLoading = false;
      notifyListeners();
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
    }
  }

  // 加载待办随访
  Future<void> loadTodoList() async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _todoList = await FollowUpApi.getTodoList();
      _isLoading = false;
      notifyListeners();
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
    }
  }

  // 完成随访
  Future<bool> completeFollowUp(String id, Map<String, dynamic> data) async {
    _isLoading = true;
    notifyListeners();

    try {
      await FollowUpApi.completeFollowUp(id, data);
      
      // 从待办列表中移除
      _todoList.removeWhere((f) => f.id == id);
      
      _isLoading = false;
      notifyListeners();
      return true;
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  // 清除错误
  void clearError() {
    _error = null;
    notifyListeners();
  }
}
