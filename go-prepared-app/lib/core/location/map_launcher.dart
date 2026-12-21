import 'package:url_launcher/url_launcher.dart';

/// Opens the platform maps app/site. A Google Maps SDK can replace this later.
class MapLauncher {
  static Future<bool> openPlace(String query) async {
    final trimmed = query.trim();
    if (trimmed.isEmpty) return false;
    final uri = Uri.parse('https://www.google.com/maps/search/?api=1&query=${Uri.encodeComponent(trimmed)}');
    return launchUrl(uri, mode: LaunchMode.externalApplication);
  }
}
