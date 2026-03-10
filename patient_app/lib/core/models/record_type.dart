/// 记录类型（独立文件，避免循环依赖）
enum RecordTypeEnum {
  bloodPressure,  // 血压
  bloodSugar,     // 血糖
  heartRate,      // 心率
  weight,         // 体重
  temperature,    // 体温
  oxygenSaturation, // 血氧
}

extension RecordTypeEnumExtension on RecordTypeEnum {
  String get label {
    switch (this) {
      case RecordTypeEnum.bloodPressure:
        return '血压';
      case RecordTypeEnum.bloodSugar:
        return '血糖';
      case RecordTypeEnum.heartRate:
        return '心率';
      case RecordTypeEnum.weight:
        return '体重';
      case RecordTypeEnum.temperature:
        return '体温';
      case RecordTypeEnum.oxygenSaturation:
        return '血氧';
    }
  }

  String get value {
    return toString().split('.').last;
  }
}
