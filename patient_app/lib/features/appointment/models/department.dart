import 'package:freezed_annotation/freezed_annotation.dart';

part 'department.freezed.dart';
part 'department.g.dart';

@freezed
class Department with _$Department {
  const factory Department({
    required String id,
    required String name,
    required String hospitalId,
    String? description,
    String? icon,
    @Default(0) int doctorCount,
    String? category,
    @Default([]) List<String> specialties,
  }) = _Department;

  factory Department.fromJson(Map<String, dynamic> json) =>
      _$DepartmentFromJson(json);
}

enum DepartmentCategory {
  internal('内科', 'internal'),
  surgery('外科', 'surgery'),
  obstetrics('妇产科', 'obstetrics'),
  pediatrics('儿科', 'pediatrics'),
  other('其他', 'other');

  final String label;
  final String value;

  const DepartmentCategory(this.label, this.value);
}
