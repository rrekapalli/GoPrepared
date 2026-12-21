import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/theme/app_colors.dart';
import '../../data/repositories/journey_repository.dart';
import '../../shared/widgets/app_shell.dart';

class TicketDetailScreen extends ConsumerStatefulWidget {
  const TicketDetailScreen({super.key, required this.ticketId});

  final int ticketId;

  @override
  ConsumerState<TicketDetailScreen> createState() => _TicketDetailScreenState();
}

class _TicketDetailScreenState extends ConsumerState<TicketDetailScreen> {
  Map<String, dynamic>? _ticket;
  List<Map<String, dynamic>> _comments = [];
  bool _loading = true;
  final _comment = TextEditingController();

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _comment.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    try {
      await ref.read(sessionProvider.future);
      final repo = ref.read(journeyRepositoryProvider);
      final ticket = await repo.ticket(widget.ticketId);
      final comments = await repo.ticketComments(widget.ticketId);
      if (mounted) {
        setState(() {
          _ticket = ticket;
          _comments = comments;
          _loading = false;
        });
      }
    } catch (_) {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _send() async {
    final body = _comment.text.trim();
    if (body.isEmpty) return;
    try {
      await ref.read(journeyRepositoryProvider).addTicketComment(widget.ticketId, body);
      _comment.clear();
      await _load();
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Could not add comment')));
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final ticket = _ticket;
    return Scaffold(
      appBar: AppBar(
        leading: BackButton(onPressed: () => popOrGo(context, '/me/tickets')),
        title: Text(ticket?['subject'] as String? ?? 'Ticket'),
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : ticket == null
              ? const Center(child: Text('Ticket not found'))
              : Column(
                  children: [
                    Expanded(
                      child: ListView(
                        padding: const EdgeInsets.all(16),
                        children: [
                          Text(ticket['status'] as String? ?? '', style: const TextStyle(color: AppColors.primary, fontWeight: FontWeight.bold)),
                          const SizedBox(height: 8),
                          Text(ticket['description'] as String? ?? ''),
                          const SizedBox(height: 24),
                          const Text('Comments', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                          const SizedBox(height: 8),
                          ..._comments.map((c) => ListTile(
                                contentPadding: EdgeInsets.zero,
                                title: Text(c['authorName'] as String? ?? 'You'),
                                subtitle: Text(c['body'] as String? ?? ''),
                              )),
                        ],
                      ),
                    ),
                    Padding(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                      child: Row(
                        children: [
                          Expanded(
                            child: TextField(
                              controller: _comment,
                              decoration: const InputDecoration(hintText: 'Add a comment', border: OutlineInputBorder()),
                            ),
                          ),
                          IconButton(onPressed: _send, icon: const Icon(Icons.send, color: AppColors.primary)),
                        ],
                      ),
                    ),
                  ],
                ),
    );
  }
}
