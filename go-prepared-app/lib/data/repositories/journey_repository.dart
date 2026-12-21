import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/ai_models.dart';
import '../../core/network/api_client.dart';

export 'auth_repository.dart';
export '../../features/auth/auth_providers.dart';

final journeyRepositoryProvider = Provider<JourneyRepository>((ref) {
  return JourneyRepository(ref.watch(dioProvider));
});

class JourneyRepository {
  JourneyRepository(this._dio);
  final Dio _dio;

  Future<JourneyModel> createJourney(String query) async {
    final res = await _dio.post('/journeys', data: {'query': query});
    return JourneyModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<int> generateCards(int journeyId) async {
    final res = await _dio.post('/journeys/$journeyId/generate');
    return res.data['cardCount'] as int? ?? 0;
  }

  Future<List<JourneyModel>> listJourneys() async {
    final res = await _dio.get('/journeys');
    return (res.data as List).map((e) => JourneyModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<JourneyModel> getJourney(int journeyId) async {
    final res = await _dio.get('/journeys/$journeyId');
    return JourneyModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<JourneyStatusModel> getJourneyStatus(int journeyId) async {
    final res = await _dio.get('/journeys/$journeyId/status');
    return JourneyStatusModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<List<CardModel>> getCards(int journeyId) async {
    final res = await _dio.get('/journeys/$journeyId/cards');
    return (res.data as List).map((e) => CardModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<CardModel> getCard(int cardId) async {
    final res = await _dio.get('/cards/$cardId');
    return CardModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<String> askJourney(int journeyId, String question) async {
    final res = await _dio.post('/journeys/$journeyId/ask', data: {'question': question});
    return res.data['answer'] as String? ?? '';
  }

  Future<String> askCard(int cardId, String question) async {
    final res = await _dio.post('/cards/$cardId/ask', data: {'question': question});
    return res.data['answer'] as String? ?? '';
  }

  Future<ChecklistModel> getChecklist(int journeyId) async {
    final res = await _dio.get('/journeys/$journeyId/checklist');
    return ChecklistModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<ChecklistItemModel> toggleChecklistItem(int itemId) async {
    final res = await _dio.post('/checklist/$itemId/complete');
    return ChecklistItemModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<ChecklistItemModel> addChecklistItem(
    int journeyId, {
    required String title,
    String description = '',
    String? category,
  }) async {
    final res = await _dio.post('/journeys/$journeyId/checklist/items', data: {
      'title': title,
      if (description.isNotEmpty) 'description': description,
      if (category != null && category.isNotEmpty) 'category': category,
    });
    return ChecklistItemModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<void> deleteChecklistItem(int itemId) async {
    await _dio.delete('/checklist/$itemId');
  }

  Future<List<SimilarJourneyModel>> findSimilarJourneys(String query) async {
    final res = await _dio.get('/journeys/similar', queryParameters: {'query': query});
    return (res.data as List).map((e) => SimilarJourneyModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<ProfileStatsModel> profileStats() async {
    final res = await _dio.get('/users/me/stats');
    return ProfileStatsModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<void> saveCard(int cardId) async {
    await _dio.post('/cards/$cardId/save');
  }

  Future<void> unsaveCard(int cardId) async {
    await _dio.delete('/cards/$cardId/save');
  }

  Future<List<Map<String, dynamic>>> savedCards() async {
    final res = await _dio.get('/saved-cards');
    return (res.data as List).cast<Map<String, dynamic>>();
  }

  Future<Map<String, dynamic>> preferences() async {
    final res = await _dio.get('/users/me/preferences');
    return res.data as Map<String, dynamic>;
  }

  Future<void> updatePreferences({bool? reminders, bool? checklistUpdates, bool? communityAlerts}) async {
    await _dio.put('/users/me/preferences', data: {
      if (reminders != null) 'reminders': reminders,
      if (checklistUpdates != null) 'checklistUpdates': checklistUpdates,
      if (communityAlerts != null) 'communityAlerts': communityAlerts,
    });
  }

  Future<List<Map<String, dynamic>>> notifications() async {
    final res = await _dio.get('/notifications');
    return (res.data as List).cast<Map<String, dynamic>>();
  }

  Future<void> markNotificationRead(int id) async {
    await _dio.post('/notifications/$id/read');
  }

  Future<List<Map<String, dynamic>>> search(String query) async {
    final res = await _dio.get('/search', queryParameters: {'q': query});
    return (res.data as List).cast<Map<String, dynamic>>();
  }

  Future<List<Map<String, dynamic>>> recommendations(int journeyId) async {
    final res = await _dio.get('/journeys/$journeyId/recommendations');
    return (res.data as List).cast<Map<String, dynamic>>();
  }

  Future<Map<String, dynamic>> chat({
    required String message,
    int? journeyId,
    int? cardId,
    int? conversationId,
  }) async {
    final res = await _dio.post('/ai/chat', data: {
      'message': message,
      if (journeyId != null) 'journeyId': journeyId,
      if (cardId != null) 'cardId': cardId,
      if (conversationId != null) 'conversationId': conversationId,
    });
    return res.data as Map<String, dynamic>;
  }

  Future<List<Map<String, dynamic>>> conversations() async {
    final res = await _dio.get('/ai/conversations');
    return (res.data as List).cast<Map<String, dynamic>>();
  }

  Future<Map<String, dynamic>> conversation(int id) async {
    final res = await _dio.get('/ai/conversations/$id');
    return res.data as Map<String, dynamic>;
  }

  Future<List<Map<String, dynamic>>> tickets() async {
    final res = await _dio.get('/tickets');
    final data = res.data;
    if (data is Map && data['items'] is List) {
      return (data['items'] as List).cast<Map<String, dynamic>>();
    }
    return (data as List).cast<Map<String, dynamic>>();
  }

  Future<Map<String, dynamic>> createTicket({
    required String subject,
    required String description,
    String? category,
    String? priority,
  }) async {
    final res = await _dio.post('/tickets', data: {
      'subject': subject,
      'description': description,
      if (category != null) 'category': category,
      if (priority != null) 'priority': priority,
    });
    return res.data as Map<String, dynamic>;
  }

  Future<Map<String, dynamic>> ticket(int id) async {
    final res = await _dio.get('/tickets/$id');
    return res.data as Map<String, dynamic>;
  }

  Future<List<Map<String, dynamic>>> ticketComments(int id) async {
    final res = await _dio.get('/tickets/$id/comments');
    final data = res.data;
    if (data is Map && data['items'] is List) {
      return (data['items'] as List).cast<Map<String, dynamic>>();
    }
    return (data as List).cast<Map<String, dynamic>>();
  }

  Future<void> addTicketComment(int id, String body) async {
    await _dio.post('/tickets/$id/comments', data: {'body': body});
  }
}

final knowledgeRepositoryProvider = Provider<KnowledgeRepository>((ref) {
  return KnowledgeRepository(ref.watch(dioProvider));
});

class KnowledgeRepository {
  KnowledgeRepository(this._dio);
  final Dio _dio;

  Future<List<KnowledgeCategoryModel>> categories() async {
    final res = await _dio.get('/knowledge/categories');
    return (res.data as List).map((e) => KnowledgeCategoryModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<List<KnowledgeNodeModel>> nodes({String? category}) async {
    final res = await _dio.get('/knowledge/nodes', queryParameters: {
      if (category != null && category.isNotEmpty) 'category': category,
    });
    return (res.data as List).map((e) => KnowledgeNodeModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<List<KnowledgeTemplateModel>> templates({String? journeyType}) async {
    final res = await _dio.get('/knowledge/templates', queryParameters: {
      if (journeyType != null && journeyType.isNotEmpty) 'journeyType': journeyType,
    });
    return (res.data as List).map((e) => KnowledgeTemplateModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<List<KnowledgeEdgeModel>> relationships() async {
    final res = await _dio.get('/knowledge/relationships');
    return (res.data as List).map((e) => KnowledgeEdgeModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<List<CommunityInsightModel>> community({int? journeyId}) async {
    final res = await _dio.get('/community', queryParameters: {
      if (journeyId != null) 'journeyId': journeyId,
    });
    return (res.data as List).map((e) => CommunityInsightModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<List<CommunityInsightModel>> communityForJourney(int journeyId) => community(journeyId: journeyId);

  Future<CommunityInsightModel> contribute({
    required String insightType,
    required String title,
    required String content,
    String? journeyContext,
    String? severity,
    int? journeyId,
  }) async {
    final res = await _dio.post('/community/contribute', data: {
      'insightType': insightType,
      'title': title,
      'content': content,
      if (journeyContext != null) 'journeyContext': journeyContext,
      if (severity != null) 'severity': severity,
      if (journeyId != null) 'journeyId': journeyId,
    });
    return CommunityInsightModel.fromJson(res.data as Map<String, dynamic>);
  }

  Future<int> voteInsight(int insightId, {required bool helpful}) async {
    final res = await _dio.post('/community/vote', data: {'insightId': insightId, 'helpful': helpful});
    return res.data['votes'] as int? ?? 0;
  }

  Future<int> confirmInsight(int insightId) async {
    final res = await _dio.post('/community/$insightId/confirm');
    return res.data['confirmationCount'] as int? ?? 0;
  }

  Future<List<Map<String, dynamic>>> knowledgeSearch(String query) async {
    final res = await _dio.get('/knowledge/search', queryParameters: {'q': query});
    return (res.data as List).cast<Map<String, dynamic>>();
  }
}
