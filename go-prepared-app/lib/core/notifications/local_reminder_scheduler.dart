import 'package:flutter/foundation.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';

/// Local reminders now; FCM/APNs can register through the same preference flow later.
class LocalReminderScheduler {
  static final _plugin = FlutterLocalNotificationsPlugin();
  static bool _ready = false;

  static Future<void> init() async {
    if (kIsWeb) return;
    const android = AndroidInitializationSettings('@mipmap/ic_launcher');
    const ios = DarwinInitializationSettings();
    await _plugin.initialize(const InitializationSettings(android: android, iOS: ios));
    _ready = true;
  }

  static Future<void> show({required int id, required String title, required String body}) async {
    if (!_ready || kIsWeb) return;
    const details = NotificationDetails(
      android: AndroidNotificationDetails('goprepared', 'GoPrepared', importance: Importance.defaultImportance),
      iOS: DarwinNotificationDetails(),
    );
    await _plugin.show(id, title, body, details);
  }
}

class PushTokenRegistrar {
  Future<void> register() async {
    // Hook for FCM/APNs token upload to POST /users/me/push-token.
  }
}
