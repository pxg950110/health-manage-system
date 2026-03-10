import 'package:equatable/equatable.dart';

/// 打卡请求
class CheckInRequest extends Equatable {
  final String medicationId;
  final String? notes;

  const CheckInRequest({
    required this.medicationId,
    this.notes,
  });

  Map<String, dynamic> toJson() {
    return {
      'medicationId': medicationId,
      if (notes != null) 'notes': notes,
    };
  }

  @override
  List<Object?> get props => [medicationId, notes];
}
