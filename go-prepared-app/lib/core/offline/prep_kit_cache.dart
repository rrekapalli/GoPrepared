import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

class PrepKitCache {
  static const _journeysKey = 'prepkit.journeys';
  static String _kitKey(int id) => 'prepkit.journey.$id';

  static Future<void> saveJourneys(List<Map<String, dynamic>> journeys) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_journeysKey, jsonEncode(journeys));
  }

  static Future<List<Map<String, dynamic>>> journeys() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(_journeysKey);
    if (raw == null) return [];
    return (jsonDecode(raw) as List).cast<Map<String, dynamic>>();
  }

  static Future<void> saveKit(int journeyId, Map<String, dynamic> kit) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_kitKey(journeyId), jsonEncode(kit));
  }

  static Future<Map<String, dynamic>?> kit(int journeyId) async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(_kitKey(journeyId));
    if (raw == null) return null;
    return jsonDecode(raw) as Map<String, dynamic>;
  }
}
