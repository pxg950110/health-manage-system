import 'package:freezed_annotation/freezed_annotation.dart';

part 'hospital.freezed.dart';
part 'hospital.g.dart';

@freezed
class Hospital with _$Hospital {
  const factory Hospital({
    required String id,
    required String name,
    required String address,
    required double rating,
    required double distance,
    String? phone,
    String? logo,
    String? description,
    @Default([]) List<String> departments,
    @Default(0) int doctorCount,
    double? latitude,
    double? longitude,
  }) = _Hospital;

  factory Hospital.fromJson(Map<String, dynamic> json) =>
      _$HospitalFromJson(json);
}
