import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:patient_app/features/monitoring/models/blood_pressure_data.dart';
import 'package:patient_app/features/monitoring/models/blood_glucose_data.dart';
import 'package:patient_app/features/monitoring/models/heart_rate_data.dart';
import 'package:patient_app/features/monitoring/models/health_data.dart';

/// 健康异常提醒服务
class HealthAlertService {
  final FlutterLocalNotificationsPlugin _notifications;
  
  HealthAlertService(this._notifications);
  
  /// 初始化通知
  Future<void> initialize() async {
    const androidSettings = AndroidInitializationSettings('@mipmap/ic_launcher');
    const iosSettings = DarwinInitializationSettings(
      requestAlertPermission: true,
      requestBadgePermission: true,
      requestSoundPermission: true,
    );
    
    const initSettings = InitializationSettings(
      android: androidSettings,
      iOS: iosSettings,
    );
    
    await _notifications.initialize(
      initSettings,
      onDidReceiveNotificationResponse: _onNotificationTapped,
    );
  }
  
  /// 通知点击回调
  void _onNotificationTapped(NotificationResponse response) {
    // 处理通知点击事件
    // 可以导航到相关页�?  }
  
  /// 检查并提醒异常数据
  Future<void> checkAndAlert(HealthData data) async {
    // 检查血�?    if (data.bloodPressure != null) {
      await _checkBloodPressure(data.bloodPressure!);
    }
    
    // 检查血�?    if (data.bloodGlucose != null) {
      await _checkBloodGlucose(data.bloodGlucose!);
    }
    
    // 检查心�?    if (data.heartRate != null) {
      await _checkHeartRate(data.heartRate!);
    }
  }
  
  /// 检查血�?  Future<void> _checkBloodPressure(BloodPressureData data) async {
    if (_isBloodPressureAbnormal(data)) {
      await _showAlert(
        '血压异常提�?,
        '您的血压�?${data.displayValue} mmHg ${data.statusDescription}，请及时关注',
        payload: 'blood_pressure',
      );
    }
  }
  
  /// 检查血�?  Future<void> _checkBloodGlucose(BloodGlucoseData data) async {
    if (_isBloodGlucoseAbnormal(data)) {
      await _showAlert(
        '血糖异常提�?,
        '您的血糖�?${data.displayValue} mmol/L ${data.statusDescription}，请及时关注',
        payload: 'blood_glucose',
      );
    }
  }
  
  /// 检查心�?  Future<void> _checkHeartRate(HeartRateData data) async {
    if (_isHeartRateAbnormal(data)) {
      await _showAlert(
        '心率异常提醒',
        '您的心率�?${data.displayValue} bpm ${data.statusDescription}，请及时关注',
        payload: 'heart_rate',
      );
    }
  }
  
  /// 血压是否异�?  bool _isBloodPressureAbnormal(BloodPressureData data) {
    return data.isHigh || data.isLow;
  }
  
  /// 血糖是否异�?  bool _isBloodGlucoseAbnormal(BloodGlucoseData data) {
    return data.isHigh || data.isLow;
  }
  
  /// 心率是否异常
  bool _isHeartRateAbnormal(HeartRateData data) {
    return data.isHigh || data.isLow;
  }
  
  /// 显示提醒
  Future<void> _showAlert(
    String title,
    String body, {
    String? payload,
  }) async {
    const androidDetails = AndroidNotificationDetails(
      'health_alerts',
      '健康提醒',
      channelDescription: '健康数据异常提醒',
      importance: Importance.high,
      priority: Priority.high,
      showWhen: true,
      icon: '@mipmap/ic_launcher',
    );
    
    const iosDetails = DarwinNotificationDetails(
      presentAlert: true,
      presentBadge: true,
      presentSound: true,
    );
    
    const details = NotificationDetails(
      android: androidDetails,
      iOS: iosDetails,
    );
    
    await _notifications.show(
      DateTime.now().millisecond,
      title,
      body,
      details,
      payload: payload,
    );
  }
  
  /// 显示定时提醒（如该测血糖了�?  Future<void> showScheduledAlert(
    String title,
    String body,
    DateTime scheduledTime, {
    String? payload,
  }) async {
    const androidDetails = AndroidNotificationDetails(
      'health_reminders',
      '健康提醒',
      channelDescription: '定时健康提醒',
      importance: Importance.defaultImportance,
      priority: Priority.defaultPriority,
    );
    
    const iosDetails = DarwinNotificationDetails();
    const details = NotificationDetails(
      android: androidDetails,
      iOS: iosDetails,
    );
    
    await _notifications.zonedSchedule(
      scheduledTime.millisecond,
      title,
      body,
      TZDateTime.from(scheduledTime, local),
      details,
      androidScheduleMode: AndroidScheduleMode.exactAllowWhileIdle,
      uiLocalNotificationDateInterpretation:
          UILocalNotificationDateInterpretation.absoluteTime,
      payload: payload,
    );
  }
  
  /// 取消所有提�?  Future<void> cancelAllAlerts() async {
    await _notifications.cancelAll();
  }
  
  /// 取消特定提醒
  Future<void> cancelAlert(int id) async {
    await _notifications.cancel(id);
  }
}
