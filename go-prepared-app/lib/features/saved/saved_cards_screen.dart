import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/theme/app_colors.dart';
import '../../data/repositories/journey_repository.dart';
import '../../shared/widgets/app_shell.dart';

class SavedCardsScreen extends ConsumerStatefulWidget {
  const SavedCardsScreen({super.key});

  @override
  ConsumerState<SavedCardsScreen> createState() => _SavedCardsScreenState();
}

class _SavedCardsScreenState extends ConsumerState<SavedCardsScreen> {
  List<Map<String, dynamic>> _items = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    try {
      await ref.read(sessionProvider.future);
      final items = await ref.read(journeyRepositoryProvider).savedCards();
      if (mounted) setState(() { _items = items; _loading = false; });
    } catch (_) {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        leading: BackButton(onPressed: () => popOrGo(context, '/home')),
        title: const Text('Saved cards'),
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : RefreshIndicator(
              onRefresh: _load,
              child: _items.isEmpty
                  ? ListView(
                      children: const [
                        SizedBox(height: 80),
                        Center(child: Text('No saved cards yet. Bookmark a card from a prep deck.')),
                      ],
                    )
                  : ListView.builder(
                      padding: const EdgeInsets.all(16),
                      itemCount: _items.length,
                      itemBuilder: (_, i) {
                        final item = _items[i];
                        final cardId = item['cardId'] as int;
                        final journeyId = item['journeyId'] as int?;
                        return Card(
                          child: ListTile(
                            leading: const Icon(Icons.bookmark, color: AppColors.primary),
                            title: Text(item['title'] as String? ?? 'Saved card'),
                            subtitle: Text(
                              [item['journeyTitle'], item['category'], item['summary']]
                                  .whereType<String>()
                                  .where((s) => s.isNotEmpty)
                                  .join(' · '),
                            ),
                            onTap: () {
                              final q = journeyId != null ? '?journeyId=$journeyId' : '';
                              context.push('/cards/$cardId$q');
                            },
                          ),
                        );
                      },
                    ),
            ),
    );
  }
}
