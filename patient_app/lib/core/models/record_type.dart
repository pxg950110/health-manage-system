/// 记录类型（独立文件，避免循环依赖�?enum RecordTypeEnum {
  bloodPressure,  // 血�?  bloodSugar,     // 血�?  heartRate,      // 心率
  weight,         // 体重
  temperature,    // 体温
  oxygenSaturation, // 血�?}

extension RecordTypeEnumExtension on RecordTypeEnum {
  String get label {
    switch (this) {
      case RecordTypeEnum.bloodPressure:
        return '血�?;
      case RecordTypeEnum.bloodSugar:
        return '血�?;
      case RecordTypeEnum.heartRate:
        return '心率';
      case RecordTypeEnum.weight:
        return '体重';
      case RecordTypeEnum.temperature:
        return '体温';
      case RecordTypeEnum.oxygenSaturation:
        return '血�?;
    }
  }

  String get value {
    return toString().split('.').last;
  }
}
