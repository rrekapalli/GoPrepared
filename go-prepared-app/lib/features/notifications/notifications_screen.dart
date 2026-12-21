import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/notifications/local_reminder_scheduler.dart';
import '../../core/theme/app_colors.dart';
import '../../data/repositories/journey_repository.dart';
import '../../shared/widgets/app_shell.dart';

class NotificationsScreen extends ConsumerStatefulWidget {
  const NotificationsScreen({super.key});

  @override
  ConsumerState<NotificationsScreen> createState() => _NotificationsScreenState();
}

class _NotificationsScreenState extends ConsumerState<NotificationsScreen> {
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
      final items = await ref.read(journeyRepositoryProvider).notifications();
      if (mounted) setState(() { _items = items; _loading = false; });
      for (final item in items.where((n) => n['read'] != true).take(3)) {
        await LocalReminderScheduler.show(
          id: item['id'] as int? ?? 0,
          title: item['title'] as String? ?? 'GoPrepared',
          body: item['body'] as String? ?? '',
        );
      }
    } catch (_) {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _open(Map<String, dynamic> item) async {
    final id = item['id'] as int?;
    if (id != null) {
      try {
        await ref.read(journeyRepositoryProvider).markNotificationRead(id);
      } catch (_) {}
    }
    final journeyId = item['journeyId'] as int?;
    if (!mounted) return;
    if (journeyId != null) {
      context.push('/journeys/$journeyId');
    } else {
      _load();
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        leading: BackButton(onPressed: () => popOrGo(context, '/home')),
        title: const Text('Notifications'),
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : RefreshIndicator(
              onRefresh: _load,
              child: _items.isEmpty
                  ? ListView(
                      children: const [
                        SizedBox(height: 80),
                        Center(child: Text('No notifications yet.')),
                      ],
                    )
                  : ListView.builder(
                      padding: const EdgeInsets.all(16),
                      itemCount: _items.length,
                      itemBuilder: (_, i) {
                        final item = _items[i];
                        final unread = item['read'] != true;
                        return Card(
                          color: unread ? AppColors.primary.withValues(alpha: 0.06) : null,
                          child: ListTile(
                            leading: Icon(
                              unread ? Icons.notifications_active : Icons.notifications_none,
                              color: AppColors.primary,
                            ),
                            title: Text(item['title'] as String? ?? ''),
                            subtitle: Text(item['body'] as String? ?? ''),
                            onTap: () => _open(item),
                          ),
                        );
                      },
                    ),
            ),
    );
  }
}
