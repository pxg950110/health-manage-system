import 'package:flutter/foundation.dart';
import '../models/patient.dart';
import '../services/api/patient_api.dart';

class PatientProvider extends ChangeNotifier {
  List<Patient> _patients = [];
  Patient? _selectedPatient;
  bool _isLoading = false;
  String? _error;
  int _currentPage = 0;
  bool _hasMore = true;

  List<Patient> get patients => _patients;
  Patient? get selectedPatient => _selectedPatient;
  bool get isLoading => _isLoading;
  String? get error => _error;
  bool get hasMore => _hasMore;

  // 加载患者列表
  Future<void> loadPatients({bool refresh = false}) async {
    if (_isLoading) return;

    if (refresh) {
      _currentPage = 0;
      _hasMore = true;
      _patients = [];
    }

    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      final newPatients = await PatientApi.getPatients(
        page: _currentPage,
        size: 20,
      );

      if (refresh) {
        _patients = newPatients;
      } else {
        _patients.addAll(newPatients);
      }

      _hasMore = newPatients.length >= 20;
      _currentPage++;
      _isLoading = false;
      notifyListeners();
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
    }
  }

  // 选择患者
  Future<void> selectPatient(String id) async {
    _isLoading = true;
    notifyListeners();

    try {
      _selectedPatient = await PatientApi.getPatient(id);
      _isLoading = false;
      notifyListeners();
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
    }
  }

  // 搜索患者
  Future<void> searchPatients(String keyword) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _patients = await PatientApi.getPatients(keyword: keyword);
      _isLoading = false;
      notifyListeners();
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
    }
  }

  // AI搜索
  Future<void> aiSearch(String query) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _patients = await PatientApi.aiSearch(query);
      _isLoading = false;
      notifyListeners();
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
    }
  }

  // 清除错误
  void clearError() {
    _error = null;
    notifyListeners();
  }
}
