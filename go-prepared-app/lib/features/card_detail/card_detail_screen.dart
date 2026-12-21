import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/location/map_launcher.dart';
import '../../core/location/weather_provider.dart';
import '../../core/offline/prep_kit_cache.dart';
import '../../core/theme/app_colors.dart';
import '../../data/demo/demo_data.dart';
import '../../data/models/ai_models.dart';
import '../../data/repositories/journey_repository.dart';
import '../../shared/widgets/app_shell.dart';
import '../../shared/widgets/ui_helpers.dart';

class CardDetailScreen extends ConsumerStatefulWidget {
  const CardDetailScreen({super.key, required this.cardId, this.journeyId});

  final int cardId;
  final int? journeyId;

  @override
  ConsumerState<CardDetailScreen> createState() => _CardDetailScreenState();
}

class _CardDetailScreenState extends ConsumerState<CardDetailScreen> {
  CardModel? _card;
  CardModel? _nextCard;
  bool _loading = true;
  bool _asking = false;
  bool _saved = false;
  int? _conversationId;
  final List<Map<String, String>> _history = [];
  String? _liveWeather;
  final WeatherProvider _weatherProvider = CardDetailWeatherProvider();

  String get _deckFallback {
    if (widget.journeyId != null) return '/journeys/${widget.journeyId}/deck';
    return '/journeys';
  }

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    if (DemoData.isDemoCard(widget.cardId)) {
      final card = DemoData.cardById(widget.cardId);
      if (mounted) {
        setState(() { _card = card; _loading = false; });
        if (widget.journeyId != null && card != null && isChecklistCard(card)) {
          WidgetsBinding.instance.addPostFrameCallback((_) {
            if (!mounted) return;
            openJourneyCard(context, card, widget.journeyId!, replace: true);
          });
        }
      }
      return;
    }

    try {
      await ref.read(sessionProvider.future);
      final repo = ref.read(journeyRepositoryProvider);
      final card = await repo.getCard(widget.cardId);
      CardModel? next;
      if (widget.journeyId != null) {
        final cards = await repo.getCards(widget.journeyId!);
        final idx = cards.indexWhere((c) => c.id == widget.cardId);
        if (idx >= 0 && idx < cards.length - 1) next = cards[idx + 1];
      }
      if (widget.journeyId != null) {
        await PrepKitCache.saveKit(widget.journeyId!, {
          'card': card.detail,
          'cardId': card.id,
          'title': card.title,
        });
      }
      await _restoreConversation(repo, cardId: widget.cardId, journeyId: widget.journeyId);
      final destination = (card.detail ?? {})['destinationLabel'] as String? ?? card.title;
      _liveWeather = await _weatherProvider.weatherFor(destination);
      if (mounted) {
        setState(() { _card = card; _nextCard = next; _saved = card.saved; _loading = false; });
        if (widget.journeyId != null && isChecklistCard(card)) {
          WidgetsBinding.instance.addPostFrameCallback((_) {
            if (!mounted) return;
            openJourneyCard(context, card, widget.journeyId!, replace: true);
          });
        }
      }
    } catch (_) {
      if (widget.journeyId != null) {
        final kit = await PrepKitCache.kit(widget.journeyId!);
        if (kit != null && mounted) {
          setState(() {
            _card = CardModel(
              id: widget.cardId,
              title: kit['title'] as String? ?? 'Cached card',
              summary: '',
              category: '',
              icon: '',
              displayOrder: 0,
              viewed: true,
              detail: kit['card'] as Map<String, dynamic>?,
            );
            _loading = false;
          });
          return;
        }
      }
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _restoreConversation(JourneyRepository repo, {int? cardId, int? journeyId}) async {
    try {
      final conversations = await repo.conversations();
      Map<String, dynamic>? match;
      for (final item in conversations) {
        if (cardId != null && item['cardId'] == cardId) {
          match = item;
          break;
        }
        if (cardId == null && journeyId != null && item['journeyId'] == journeyId && item['cardId'] == null) {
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

  Future<void> _toggleSave() async {
    if (DemoData.isDemoCard(widget.cardId)) return;
    try {
      final repo = ref.read(journeyRepositoryProvider);
      if (_saved) {
        await repo.unsaveCard(widget.cardId);
      } else {
        await repo.saveCard(widget.cardId);
      }
      if (mounted) setState(() => _saved = !_saved);
    } catch (_) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Sign in to save cards')));
    }
  }

  Future<void> _ask(String question) async {
    if (question.isEmpty) return;

    if (DemoData.isDemoCard(widget.cardId)) {
      showModalBottomSheet(
        context: context,
        isScrollControlled: true,
        builder: (ctx) => Padding(
          padding: EdgeInsets.fromLTRB(20, 20, 20, MediaQuery.of(ctx).viewInsets.bottom + 20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('Demo mode', style: Theme.of(ctx).textTheme.titleMedium),
              const SizedBox(height: 8),
              Text(
                'AI answers require a running API. Start the backend to ask questions about this card.',
                style: TextStyle(color: Colors.grey.shade700),
              ),
            ],
          ),
        ),
      );
      return;
    }

    setState(() => _asking = true);
    try {
      final result = await ref.read(journeyRepositoryProvider).chat(
            message: question,
            cardId: widget.cardId,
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
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Could not get an answer')));
    } finally {
      if (mounted) setState(() => _asking = false);
    }
  }

  void _openNextCard() {
    final next = _nextCard;
    if (next == null) {
      popOrGo(context, _deckFallback);
      return;
    }
    final journeyId = widget.journeyId;
    final path = journeyId != null
        ? '/cards/${next.id}?journeyId=$journeyId'
        : '/cards/${next.id}';
    context.pushReplacement(path);
  }

  Widget? get _journeyBottomNav =>
      widget.journeyId != null ? const AppBottomNav(selectedIndex: 1) : null;

  @override
  Widget build(BuildContext context) {
    if (_loading) {
      return Scaffold(
        body: const Center(child: CircularProgressIndicator()),
        bottomNavigationBar: _journeyBottomNav,
      );
    }

    final card = _card;
    if (card == null) {
      return Scaffold(
        appBar: AppBar(leading: BackButton(onPressed: () => popOrGo(context, _deckFallback))),
        body: const Center(child: Text('Card not found')),
        bottomNavigationBar: _journeyBottomNav,
      );
    }

    final detail = card.detail ?? {};
    final destination = detail['destinationLabel'] as String? ?? card.title;
    final emergency = (detail['emergencyContacts'] as List?)?.cast<Map<String, dynamic>>() ?? [];

    return Scaffold(
      appBar: AppBar(
        leading: BackButton(onPressed: () => popOrGo(context, _deckFallback)),
        title: Text(card.category.contains('Travel') || destination.contains(',') ? 'Travel Info' : card.title),
        actions: [
          IconButton(
            onPressed: _toggleSave,
            icon: Icon(_saved ? Icons.bookmark : Icons.bookmark_border),
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.fromLTRB(16, 0, 16, 100),
        children: [
          _hero(destination),
          const SizedBox(height: 16),
          _section('DO\'S', (detail['dos'] as List?)?.cast<String>() ?? [], Colors.blue.shade50, Icons.check_circle, Colors.green.shade700),
          _section('DON\'TS', (detail['donts'] as List?)?.cast<String>() ?? [], Colors.red.shade50, Icons.cancel, Colors.red.shade700),
          if (detail['currency'] != null) _infoCard('CURRENCY', _currencyText(detail['currency'] as Map)),
          if (_liveWeather != null && _liveWeather!.isNotEmpty)
            _infoCard('WEATHER', _liveWeather!)
          else if (detail['weather'] != null)
            _infoCard('WEATHER', detail['weather'] as String),
          if (_history.isNotEmpty) ...[
            const SizedBox(height: 12),
            const Text('Conversation', style: TextStyle(fontWeight: FontWeight.bold)),
            ..._history.map((m) => Padding(
                  padding: const EdgeInsets.only(top: 6),
                  child: Text('${m['role'] == 'user' ? 'You' : 'GoPrepared'}: ${m['content']}'),
                )),
          ],
          if (emergency.isNotEmpty) _emergencyCard(emergency),
          ...((detail['sections'] as List?) ?? []).map((s) {
            final m = s as Map<String, dynamic>;
            return _infoCard((m['title'] as String? ?? '').toUpperCase(), m['body'] as String? ?? '');
          }),
          if (detail.isEmpty) ...[
            Text(card.summary, style: Theme.of(context).textTheme.bodyLarge),
            const SizedBox(height: 8),
            Text('Tap below to ask more about this topic.', style: TextStyle(color: Colors.grey.shade600)),
          ],
          if (_nextCard != null) ...[
            const SizedBox(height: 16),
            FilledButton.icon(
              onPressed: _openNextCard,
              icon: const Icon(Icons.arrow_forward),
              label: Text('Next: ${_nextCard!.title}'),
              style: FilledButton.styleFrom(backgroundColor: AppColors.primary),
            ),
          ] else if (widget.journeyId != null) ...[
            const SizedBox(height: 16),
            OutlinedButton.icon(
              onPressed: () => popOrGo(context, _deckFallback),
              icon: const Icon(Icons.style_outlined),
              label: const Text('Back to prep deck'),
            ),
          ],
          const SizedBox(height: 12),
          OutlinedButton.icon(
            onPressed: () => MapLauncher.openPlace(destination),
            icon: const Icon(Icons.map_outlined),
            label: const Text('Explore Map'),
          ),
        ],
      ),
      bottomSheet: Material(
        color: Colors.transparent,
        child: QueryBar(
          hint: 'Ask about ${card.title}...',
          onSubmit: _ask,
          loading: _asking,
          leadingIcon: Icons.add,
          showAiButton: false,
        ),
      ),
      bottomNavigationBar: _journeyBottomNav,
    );
  }

  String _currencyText(Map currency) {
    final name = currency['name'] as String? ?? '';
    final note = currency['exchangeRateNote'] as String? ?? '';
    return note.isNotEmpty ? '$name — $note' : name;
  }

  Widget _hero(String destination) {
    return Container(
      height: 200,
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(AppColors.cardRadius),
        gradient: const LinearGradient(
          colors: [Color(0xFF1565C0), Color(0xFF42A5F5)],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ),
      ),
      alignment: Alignment.bottomLeft,
      padding: const EdgeInsets.all(20),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.end,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('DESTINATION', style: TextStyle(color: Colors.white.withValues(alpha: 0.8), letterSpacing: 1, fontSize: 11)),
          Text(destination, style: const TextStyle(color: Colors.white, fontSize: 26, fontWeight: FontWeight.bold)),
        ],
      ),
    );
  }

  Widget _section(String title, List<String> items, Color bg, IconData icon, Color iconColor) {
    if (items.isEmpty) return const SizedBox.shrink();
    return Container(
      margin: const EdgeInsets.only(bottom: 12),
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(color: bg, borderRadius: BorderRadius.circular(16)),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(title, style: TextStyle(color: AppColors.primary, fontWeight: FontWeight.bold, letterSpacing: 0.5)),
          const SizedBox(height: 8),
          ...items.map((i) => Padding(
                padding: const EdgeInsets.symmetric(vertical: 4),
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Icon(icon, size: 18, color: iconColor),
                    const SizedBox(width: 8),
                    Expanded(child: Text(i)),
                  ],
                ),
              )),
        ],
      ),
    );
  }

  Widget _infoCard(String title, String body) => Container(
        margin: const EdgeInsets.only(bottom: 12),
        padding: const EdgeInsets.all(16),
        decoration: BoxDecoration(color: Colors.grey.shade100, borderRadius: BorderRadius.circular(16)),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(title, style: const TextStyle(color: AppColors.primary, fontWeight: FontWeight.bold, letterSpacing: 0.5)),
            const SizedBox(height: 6),
            Text(body, style: const TextStyle(fontSize: 15)),
          ],
        ),
      );

  Widget _emergencyCard(List<Map<String, dynamic>> contacts) {
    return Container(
      margin: const EdgeInsets.only(bottom: 12),
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(color: Colors.red.shade50, borderRadius: BorderRadius.circular(16)),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('EMERGENCY CONTACTS', style: TextStyle(color: Colors.red.shade800, fontWeight: FontWeight.bold, letterSpacing: 0.5)),
          const SizedBox(height: 12),
          Wrap(
            spacing: 24,
            runSpacing: 8,
            children: contacts.map((c) {
              return Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(c['label'] as String? ?? '', style: TextStyle(color: Colors.grey.shade700, fontSize: 12)),
                  Text(c['number'] as String? ?? '', style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
                ],
              );
            }).toList(),
          ),
        ],
      ),
    );
  }
}
