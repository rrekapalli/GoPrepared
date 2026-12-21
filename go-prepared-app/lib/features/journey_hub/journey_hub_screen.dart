import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/config/app_config.dart';
import '../../core/location/map_launcher.dart';
import '../../core/offline/prep_kit_cache.dart';
import '../../core/theme/app_colors.dart';
import '../../data/demo/demo_data.dart';
import '../../data/models/ai_models.dart';
import '../../data/repositories/journey_repository.dart';
import '../community/community_screen.dart';
import '../../shared/widgets/app_shell.dart';
import '../../shared/widgets/preparation_deck_stack.dart';
import '../../shared/widgets/ui_helpers.dart';

class JourneyHubScreen extends ConsumerStatefulWidget {
  const JourneyHubScreen({super.key, required this.journeyId, this.initialTab = 0});

  final int journeyId;
  final int initialTab;

  @override
  ConsumerState<JourneyHubScreen> createState() => _JourneyHubScreenState();
}

class _JourneyHubScreenState extends ConsumerState<JourneyHubScreen> with SingleTickerProviderStateMixin {
  JourneyModel? _journey;
  List<CardModel> _cards = [];
  JourneyStatusModel? _status;
  List<Map<String, dynamic>> _recommendations = [];
  int _deckIndex = 0;
  bool _loading = true;
  bool _asking = false;
  int? _conversationId;
  final List<Map<String, String>> _history = [];
  late final TabController _tabController;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(
      length: AppConfig.enableCommunity ? 2 : 1,
      vsync: this,
      initialIndex: widget.initialTab.clamp(0, 1),
    );
    _tabController.addListener(() {
      if (mounted) setState(() {});
    });
    _load();
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    if (DemoData.isDemoJourney(widget.journeyId)) {
      final journey = DemoData.journeyById(widget.journeyId);
      if (journey == null) {
        if (mounted) setState(() => _loading = false);
        return;
      }
      if (!mounted) return;
      setState(() {
        _journey = journey;
        _cards = DemoData.cardsForJourney(widget.journeyId);
        _status = JourneyStatusModel(
          journeyId: journey.id,
          status: journey.status,
          progressPercent: journey.progressPercent,
          cardsCompleted: _cards.where((c) => c.viewed).length,
          cardsTotal: _cards.length,
          checklistCompleted: 0,
          checklistTotal: 0,
        );
        _loading = false;
      });
      return;
    }

    try {
      await ref.read(sessionProvider.future);
      final repo = ref.read(journeyRepositoryProvider);
      final results = await Future.wait([
        repo.getJourney(widget.journeyId),
        repo.getCards(widget.journeyId),
        repo.getJourneyStatus(widget.journeyId),
      ]);
      List<Map<String, dynamic>> recs = [];
      try {
        recs = await repo.recommendations(widget.journeyId);
      } catch (_) {}
      final journey = results[0] as JourneyModel;
      final cards = results[1] as List<CardModel>;
      await _restoreConversation(repo);
      await PrepKitCache.saveKit(widget.journeyId, {
        'journey': {
          'id': journey.id,
          'title': journey.title,
          'originalQuery': journey.originalQuery,
          'status': journey.status,
          'progressPercent': journey.progressPercent,
          'journeyType': journey.journeyType,
          'journeySubtype': journey.journeySubtype,
          'location': journey.location,
        },
        'cards': cards
            .map((c) => {
                  'id': c.id,
                  'title': c.title,
                  'summary': c.summary,
                  'category': c.category,
                  'icon': c.icon,
                  'displayOrder': c.displayOrder,
                  'viewed': c.viewed,
                  'saved': c.saved,
                })
            .toList(),
      });
      if (!mounted) return;
      setState(() {
        _journey = journey;
        _cards = cards;
        _status = results[2] as JourneyStatusModel;
        _recommendations = recs;
        _loading = false;
      });
    } catch (_) {
      final kit = await PrepKitCache.kit(widget.journeyId);
      if (kit != null && mounted) {
        final journeyJson = kit['journey'] as Map<String, dynamic>?;
        final cardsJson = (kit['cards'] as List?)?.cast<Map<String, dynamic>>() ?? [];
        setState(() {
          _journey = journeyJson == null ? null : JourneyModel.fromJson(journeyJson);
          _cards = cardsJson.map(CardModel.fromJson).toList();
          _loading = false;
        });
        return;
      }
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _restoreConversation(JourneyRepository repo) async {
    try {
      final conversations = await repo.conversations();
      Map<String, dynamic>? match;
      for (final item in conversations) {
        if (item['journeyId'] == widget.journeyId && item['cardId'] == null) {
          match = item;
          break;
        }
      }
      if (match == null) return;
      final detail = await repo.conversation(match['id'] as int);
      _conversationId = match['id'] as int;
      _history
        ..clear()
        ..addAll(((detail['messages'] as List?) ?? []).map((m) {
          final map = m as Map<String, dynamic>;
          return {'role': map['role'] as String? ?? '', 'content': map['content'] as String? ?? ''};
        }));
    } catch (_) {}
  }

  Future<void> _toggleSave(CardModel card) async {
    if (DemoData.isDemoCard(card.id)) return;
    try {
      final repo = ref.read(journeyRepositoryProvider);
      if (card.saved) {
        await repo.unsaveCard(card.id);
      } else {
        await repo.saveCard(card.id);
      }
      if (!mounted) return;
      setState(() {
        _cards = _cards.map((c) => c.id == card.id ? c.copyWith(saved: !c.saved) : c).toList();
      });
    } catch (_) {}
  }

  void _openCard(CardModel card) {
    openJourneyCard(context, card, widget.journeyId);
  }

  Future<void> _ask(String question) async {
    if (question.isEmpty || DemoData.isDemoJourney(widget.journeyId)) return;
    setState(() => _asking = true);
    try {
      final result = await ref.read(journeyRepositoryProvider).chat(
            message: question,
            journeyId: widget.journeyId,
            conversationId: _conversationId,
          );
      final answer = result['answer'] as String? ?? '';
      _conversationId = result['conversationId'] as int? ?? _conversationId;
      _history.add({'role': 'user', 'content': question});
      _history.add({'role': 'assistant', 'content': answer});
      if (!mounted) return;
      showModalBottomSheet(
        context: context,
        isScrollControlled: true,
        builder: (ctx) => Padding(
          padding: EdgeInsets.fromLTRB(20, 20, 20, MediaQuery.of(ctx).viewInsets.bottom + 20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('Conversation', style: Theme.of(ctx).textTheme.titleLarge?.copyWith(color: AppColors.primary)),
              const SizedBox(height: 12),
              ..._history.map((m) => Padding(
                    padding: const EdgeInsets.only(bottom: 8),
                    child: Text('${m['role'] == 'user' ? 'You' : 'GoPrepared'}: ${m['content']}'),
                  )),
            ],
          ),
        ),
      );
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Could not get an answer')));
      }
    } finally {
      if (mounted) setState(() => _asking = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) {
      return const Scaffold(
        body: Center(child: CircularProgressIndicator(color: AppColors.primary)),
        bottomNavigationBar: AppBottomNav(selectedIndex: 1),
      );
    }

    final journey = _journey;
    if (journey == null) {
      return Scaffold(
        appBar: AppBar(leading: BackButton(onPressed: () => context.go('/journeys'))),
        body: const Center(child: Text('Journey not found')),
        bottomNavigationBar: const AppBottomNav(selectedIndex: 1),
      );
    }

    final status = _status;

    return Scaffold(
      backgroundColor: Colors.white,
      body: Column(
        children: [
          AppTopHeader(
            leading: IconButton(
              icon: const Icon(Icons.arrow_back, color: AppColors.primary),
              onPressed: () => context.go('/journeys'),
            ),
          ),
          Material(
            color: Colors.white,
            child: TabBar(
              controller: _tabController,
              labelColor: AppColors.primary,
              unselectedLabelColor: Colors.grey.shade600,
              indicatorColor: AppColors.primary,
              tabs: [
                const Tab(text: 'Journey'),
                if (AppConfig.enableCommunity) const Tab(text: 'Community'),
              ],
            ),
          ),
          Expanded(
            child: TabBarView(
              controller: _tabController,
              children: [
                RefreshIndicator(
                  onRefresh: _load,
                  child: ListView(
                    padding: const EdgeInsets.fromLTRB(20, 8, 20, 96),
                    children: [
                      Wrap(
                        spacing: 8,
                        runSpacing: 4,
                        children: [
                          if (journey.journeyType != null && journey.journeyType!.isNotEmpty)
                            Chip(label: Text(journey.journeyType!), visualDensity: VisualDensity.compact),
                          if (journey.journeySubtype != null && journey.journeySubtype!.isNotEmpty)
                            Chip(label: Text(journey.journeySubtype!), visualDensity: VisualDensity.compact),
                          if (journey.location != null && journey.location!.isNotEmpty)
                            ActionChip(
                              label: Text(journey.location!),
                              visualDensity: VisualDensity.compact,
                              onPressed: () => MapLauncher.openPlace(journey.location!),
                            ),
                        ],
                      ),
                      if (status != null) ...[
                        const SizedBox(height: 12),
                        _DashboardStrip(status: status),
                      ],
                      const SizedBox(height: 8),
                      PreparationDeckStack(
                        journeyTitle: journey.title,
                        location: journey.location,
                        cards: _cards,
                        index: _deckIndex.clamp(0, _cards.isEmpty ? 0 : _cards.length - 1),
                        onIndexChanged: (i) => setState(() => _deckIndex = i),
                        onOpenCard: _openCard,
                        onToggleSave: _toggleSave,
                      ),
                      if (_history.isNotEmpty) ...[
                        const SizedBox(height: 16),
                        const Text('Conversation', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                        const SizedBox(height: 8),
                        ..._history.map((m) => Padding(
                              padding: const EdgeInsets.only(bottom: 6),
                              child: Text('${m['role'] == 'user' ? 'You' : 'GoPrepared'}: ${m['content']}'),
                            )),
                      ],
                      if (_recommendations.isNotEmpty) ...[
                        const SizedBox(height: 16),
                        const Text('Related preparations', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                        const SizedBox(height: 8),
                        ..._recommendations.take(4).map((r) => ListTile(
                              contentPadding: EdgeInsets.zero,
                              title: Text(r['title'] as String? ?? ''),
                              subtitle: Text(r['reason'] as String? ?? ''),
                              trailing: const Icon(Icons.arrow_forward_ios, size: 14),
                              onTap: () {
                                final q = r['query'] as String? ?? r['title'] as String? ?? '';
                                if (q.isNotEmpty) context.go('/home?q=${Uri.encodeComponent(q)}');
                              },
                            )),
                      ],
                    ],
                  ),
                ),
                if (AppConfig.enableCommunity)
                  CommunityScreen(
                    embedded: true,
                    journeyId: widget.journeyId,
                    journey: journey,
                    journeyContext: journey.title,
                  ),
              ],
            ),
          ),
        ],
      ),
      bottomSheet: _tabController.index == 0
          ? Material(
              color: Colors.transparent,
              child: QueryBar(
                hint: 'Ask about ${journey.title}...',
                onSubmit: _ask,
                loading: _asking,
                leadingIcon: Icons.chat_bubble_outline,
                showAiButton: false,
              ),
            )
          : null,
      bottomNavigationBar: const AppBottomNav(selectedIndex: 1),
    );
  }
}

class _DashboardStrip extends StatelessWidget {
  const _DashboardStrip({required this.status});

  final JourneyStatusModel status;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: Colors.grey.shade50,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: Colors.grey.shade200),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Text(
                '${status.progressPercent}% prepared',
                style: const TextStyle(fontWeight: FontWeight.bold, color: AppColors.primary),
              ),
              const Spacer(),
              Text(status.status, style: TextStyle(color: Colors.grey.shade600, fontSize: 12)),
            ],
          ),
          const SizedBox(height: 8),
          ClipRRect(
            borderRadius: BorderRadius.circular(4),
            child: LinearProgressIndicator(
              value: status.progressPercent.clamp(0, 100) / 100,
              minHeight: 8,
              backgroundColor: Colors.grey.shade200,
              color: AppColors.primary,
            ),
          ),
          const SizedBox(height: 12),
          Wrap(
            spacing: 12,
            runSpacing: 8,
            children: [
              _metric('Cards', '${status.cardsCompleted}/${status.cardsTotal}'),
              _metric('Checklist', '${status.checklistCompleted}/${status.checklistTotal}'),
              _metric('Saved', '${status.savedCards}'),
              _metric('Tips', '${status.tipCount}'),
              _metric('Warnings', '${status.warningCount}'),
            ],
          ),
        ],
      ),
    );
  }

  Widget _metric(String label, String value) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(value, style: const TextStyle(fontWeight: FontWeight.bold)),
        Text(label, style: TextStyle(fontSize: 11, color: Colors.grey.shade600)),
      ],
    );
  }
}
