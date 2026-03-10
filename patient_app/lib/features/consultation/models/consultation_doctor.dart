import 'package:freezed_annotation/freezed_annotation.dart';

part 'consultation_doctor.freezed.dart';
part 'consultation_doctor.g.dart';

@freezed
class ConsultationDoctor with _$ConsultationDoctor {
  const factory ConsultationDoctor({
    required String id,
    required String name,
    String? avatar,
    required String title,
    required String department,
    required String hospital,
    double? rating,
    int? consultationCount,
    double? price,
    bool? isOnline,
    String? specialty,
    String? introduction,
    List<String>? tags,
  }) = _ConsultationDoctor;

  factory ConsultationDoctor.fromJson(Map<String, dynamic> json) =>
      _$ConsultationDoctorFromJson(json);
}
