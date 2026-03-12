import 'package:flutter/material.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:timezone/timezone.dart' as tz;
import 'package:timezone/data/latest.dart' as tzdata;
import '../models/medication.dart';

/// 用药提醒通知服务
class MedicationNotificationService {
  final FlutterLocalNotificationsPlugin _notifications;
  static const String channelId = 'medication_reminders';
  static const String channelName = '用药提醒';
  static const String channelDescription = '用药提醒通知';

  MedicationNotificationService(this._notifications) {
    _initialize();
  }

  /// 初始化通知
  Future<void> _initialize() async {
    tzdata.initializeTimeZones();
    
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
    // 可以在这里处理通知点击事件，比如跳转到用药详情页面
    debugPrint('Notification tapped: ${response.payload}');
  }

  /// 请求通知权限
  Future<bool> requestPermission() async {
    final android = _notifications.resolvePlatformSpecificImplementation<
        AndroidFlutterLocalNotificationsPlugin>();
    final ios = _notifications.resolvePlatformSpecificImplementation<
        IOSFlutterLocalNotificationsPlugin>();
    
    bool? granted;
    
    if (android != null) {
      granted = await android.requestNotificationsPermission();
    }
    
    if (ios != null) {
      granted = await ios.requestPermissions(
        alert: true,
        badge: true,
        sound: true,
      );
    }
    
    return granted ?? false;
  }

  /// 调度用药提醒
  Future<void> scheduleMedicationReminder(Medication medication) async {
    if (!medication.isActive) return;
    
    for (final time in medication.reminderTimes) {
      final scheduledDate = _nextInstanceOfTime(time.hour, time.minute);
      
      // 检查是否在有效期内
      if (medication.endDate != null && scheduledDate.isAfter(medication.endDate!)) {
        continue;
      }
      
      await _notifications.zonedSchedule(
        _generateNotificationId(medication.id, time.hour, time.minute),
        '用药提醒',
        '该服�?${medication.name} 了，剂量�?{medication.dosage}',
        scheduledDate,
        _buildNotificationDetails(),
        androidScheduleMode: AndroidScheduleMode.exactAllowWhileIdle,
        uiLocalNotificationDateInterpretation:
            UILocalNotificationDateInterpretation.absoluteTime,
        payload: medication.id,
      );
    }
  }

  /// 取消用药提醒
  Future<void> cancelMedicationReminder(Medication medication) async {
    for (final time in medication.reminderTimes) {
      await _notifications.cancel(
        _generateNotificationId(medication.id, time.hour, time.minute),
      );
    }
  }

  /// 取消所有用药提�?  Future<void> cancelAllReminders() async {
    await _notifications.cancelAll();
  }

  /// 发送即时通知（测试用�?  Future<void> showInstantNotification({
    required String title,
    required String body,
    String? payload,
  }) async {
    await _notifications.show(
      DateTime.now().millisecondsSinceEpoch ~/ 1000,
      title,
      body,
      _buildNotificationDetails(),
      payload: payload,
    );
  }

  /// 构建通知详情
  NotificationDetails _buildNotificationDetails() {
    return NotificationDetails(
      android: AndroidNotificationDetails(
        channelId,
        channelName,
        channelDescription: channelDescription,
        importance: Importance.high,
        priority: Priority.high,
        showWhen: true,
        enableVibration: true,
        playSound: true,
        icon: '@mipmap/ic_launcher',
      ),
      iOS: const DarwinNotificationDetails(
        presentAlert: true,
        presentBadge: true,
        presentSound: true,
        sound: 'default',
      ),
    );
  }

  /// 获取下一个指定时间的DateTime
  tz.TZDateTime _nextInstanceOfTime(int hour, int minute) {
    final now = tz.TZDateTime.now(tz.local);
    var scheduledDate = tz.TZDateTime(
      tz.local,
      now.year,
      now.month,
      now.day,
      hour,
      minute,
    );
    
    if (scheduledDate.isBefore(now)) {
      scheduledDate = scheduledDate.add(const Duration(days: 1));
    }
    
    return scheduledDate;
  }

  /// 生成通知ID
  int _generateNotificationId(String medicationId, int hour, int minute) {
    return (medicationId.hashCode & 0x7FFFFFFF) + hour * 100 + minute;
  }

  /// 获取待发送的通知列表
  Future<List<PendingNotificationRequest>> getPendingNotifications() async {
    return await _notifications.pendingNotificationRequests();
  }
}
