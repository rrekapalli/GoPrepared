import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/theme/app_colors.dart';
import '../../data/models/ai_models.dart';
import '../../data/repositories/journey_repository.dart';

class KnowledgeScreen extends ConsumerStatefulWidget {
  const KnowledgeScreen({super.key, this.embedded = false});

  final bool embedded;

  @override
  ConsumerState<KnowledgeScreen> createState() => _KnowledgeScreenState();
}

class _KnowledgeScreenState extends ConsumerState<KnowledgeScreen> {
  List<KnowledgeCategoryModel> _categories = [];
  List<KnowledgeEdgeModel> _edges = [];
  List<KnowledgeTemplateModel> _templates = [];
  List<KnowledgeNodeModel> _nodes = [];
  List<Map<String, dynamic>> _searchHits = [];
  String? _selectedCategory;
  String? _selectedNode;
  bool _loading = true;
  final _search = TextEditingController();

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _search.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    try {
      final repo = ref.read(knowledgeRepositoryProvider);
      final categories = await repo.categories();
      final edges = await repo.relationships();
      if (mounted) {
        setState(() {
          _categories = categories;
          _edges = edges;
          _selectedCategory = categories.isNotEmpty ? categories.first.name : null;
          _loading = false;
        });
        if (_selectedCategory != null) {
          _loadTemplates(_selectedCategory!);
          _loadNodes(_selectedCategory!);
        }
      }
    } catch (_) {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _loadTemplates(String category) async {
    try {
      final templates = await ref.read(knowledgeRepositoryProvider).templates(journeyType: category);
      if (mounted) setState(() => _templates = templates);
    } catch (_) {}
  }

  Future<void> _loadNodes(String category) async {
    try {
      final nodes = await ref.read(knowledgeRepositoryProvider).nodes(category: category);
      if (mounted) setState(() => _nodes = nodes);
    } catch (_) {}
  }

  Future<void> _selectCategory(String name) async {
    setState(() {
      _selectedCategory = name;
      _selectedNode = null;
    });
    await _loadTemplates(name);
    await _loadNodes(name);
  }

  Future<void> _runSearch(String query) async {
    if (query.trim().isEmpty) {
      setState(() => _searchHits = []);
      return;
    }
    try {
      final hits = await ref.read(knowledgeRepositoryProvider).knowledgeSearch(query.trim());
      if (mounted) setState(() => _searchHits = hits);
    } catch (_) {
      try {
        final hits = await ref.read(journeyRepositoryProvider).search(query.trim());
        if (mounted) setState(() => _searchHits = hits);
      } catch (_) {}
    }
  }

  List<String> _pathForCategory(String category) {
    final path = <String>[category];
    var current = category;
    for (var depth = 0; depth < 5; depth++) {
      final edge = _edges.where((e) => e.sourceName == current).firstOrNull;
      if (edge == null) break;
      path.add(edge.targetName);
      current = edge.targetName;
    }
    return path;
  }

  IconData _categoryIcon(String name) {
    switch (name.toLowerCase()) {
      case 'travel':
        return Icons.flight;
      case 'sports':
        return Icons.sports_soccer;
      case 'education':
        return Icons.school;
      case 'career':
        return Icons.work_outline;
      case 'finance':
        return Icons.account_balance;
      case 'health':
        return Icons.favorite_border;
      case 'government':
        return Icons.account_balance_outlined;
      case 'events':
        return Icons.event;
      case 'personal':
        return Icons.person_outline;
      default:
        return Icons.category_outlined;
    }
  }

  void _prepareFromTemplate(KnowledgeTemplateModel template) {
    final query = template.suggestedQuery ?? template.title;
    context.go('/home?q=${Uri.encodeComponent(query)}');
  }

  @override
  Widget build(BuildContext context) {
    final path = _selectedCategory != null ? _pathForCategory(_selectedCategory!) : <String>[];

    final body = _loading
        ? const Center(child: CircularProgressIndicator())
        : RefreshIndicator(
            onRefresh: _load,
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                TextField(
                  controller: _search,
                  decoration: InputDecoration(
                    hintText: 'Search preparations and topics',
                    prefixIcon: const Icon(Icons.search),
                    filled: true,
                    fillColor: Colors.grey.shade100,
                    border: OutlineInputBorder(borderRadius: BorderRadius.circular(16), borderSide: BorderSide.none),
                  ),
                  onSubmitted: _runSearch,
                ),
                if (_searchHits.isNotEmpty) ...[
                  const SizedBox(height: 12),
                  ..._searchHits.take(8).map((h) => ListTile(
                        title: Text(h['title'] as String? ?? ''),
                        subtitle: Text(h['snippet'] as String? ?? h['kind'] as String? ?? ''),
                        onTap: () {
                          final title = h['title'] as String? ?? '';
                          if (title.isNotEmpty) context.go('/home?q=${Uri.encodeComponent(title)}');
                        },
                      )),
                ],
                const SizedBox(height: 16),
                Container(
                  padding: const EdgeInsets.all(20),
                  decoration: BoxDecoration(color: Colors.grey.shade100, borderRadius: BorderRadius.circular(20)),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('PREPARATION PATH', style: Theme.of(context).textTheme.labelSmall?.copyWith(color: AppColors.primary, letterSpacing: 1)),
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: path.isEmpty
                            ? [const Chip(label: Text('Select a category below'))]
                            : path.asMap().entries.map((e) {
                                final isLast = e.key == path.length - 1;
                                return Chip(
                                  label: Text(e.value),
                                  backgroundColor: isLast ? AppColors.primary.withValues(alpha: 0.12) : null,
                                  labelStyle: TextStyle(color: isLast ? AppColors.primary : null, fontWeight: isLast ? FontWeight.w600 : null),
                                );
                              }).toList(),
                      ),
                      const SizedBox(height: 12),
                      Text(
                        'Navigate preparation nodes curated from journeys and community insights.',
                        style: TextStyle(color: Colors.grey.shade700),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 24),
                const Text('Categories', style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
                const SizedBox(height: 12),
                GridView.builder(
                  shrinkWrap: true,
                  physics: const NeverScrollableScrollPhysics(),
                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(crossAxisCount: 2, mainAxisExtent: 132, crossAxisSpacing: 12, mainAxisSpacing: 12),
                  itemCount: _categories.length,
                  itemBuilder: (_, i) {
                    final c = _categories[i];
                    final selected = _selectedCategory == c.name;
                    return InkWell(
                      onTap: () => _selectCategory(c.name),
                      borderRadius: BorderRadius.circular(16),
                      child: Container(
                        padding: const EdgeInsets.all(16),
                        decoration: BoxDecoration(
                          color: selected ? AppColors.primary.withValues(alpha: 0.08) : Colors.grey.shade100,
                          borderRadius: BorderRadius.circular(16),
                          border: selected ? Border.all(color: AppColors.primary, width: 2) : null,
                        ),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Icon(_categoryIcon(c.name), color: AppColors.primary),
                            const Spacer(),
                            Text(c.name, style: const TextStyle(fontWeight: FontWeight.bold)),
                            Text('${c.journeyCount}+ journeys', style: const TextStyle(color: Colors.grey, fontSize: 12)),
                          ],
                        ),
                      ),
                    );
                  },
                ),
                if (_nodes.isNotEmpty) ...[
                  const SizedBox(height: 24),
                  Text(_selectedCategory == null ? 'Topics' : '$_selectedCategory topics', style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                  const SizedBox(height: 8),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: _nodes.take(24).map((n) {
                      final selected = _selectedNode == n.name;
                      return ActionChip(
                        label: Text(n.name),
                        backgroundColor: selected ? AppColors.primary.withValues(alpha: 0.12) : null,
                        onPressed: () => setState(() => _selectedNode = n.name),
                      );
                    }).toList(),
                  ),
                ],
                if (_selectedNode != null) ...[
                  const SizedBox(height: 16),
                  Text('Related to $_selectedNode', style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                  const SizedBox(height: 8),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: _edges
                        .where((e) => e.sourceName == _selectedNode || e.targetName == _selectedNode)
                        .map((e) => e.sourceName == _selectedNode ? e.targetName : e.sourceName)
                        .toSet()
                        .map((name) => ActionChip(
                              label: Text(name),
                              onPressed: () => setState(() => _selectedNode = name),
                            ))
                        .toList(),
                  ),
                  const SizedBox(height: 8),
                  FilledButton(
                    onPressed: () => context.go('/home?q=${Uri.encodeComponent(_selectedNode!)}'),
                    child: Text('Prepare for $_selectedNode'),
                  ),
                ],
                if (_templates.isNotEmpty) ...[
                  const SizedBox(height: 24),
                  Text(
                    _selectedNode == null ? 'Trending preparations' : 'Related preparations',
                    style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 8),
                  ..._templates
                      .where((t) =>
                          _selectedNode == null ||
                          [t.title, t.location, t.activity, t.journeySubtype]
                              .whereType<String>()
                              .any((v) => v.toLowerCase().contains(_selectedNode!.toLowerCase())))
                      .take(6)
                      .map((t) => Card(
                        margin: const EdgeInsets.only(bottom: 8),
                        child: ListTile(
                          title: Text(t.title, style: const TextStyle(fontWeight: FontWeight.w600)),
                          subtitle: Text([t.journeyType, t.location].where((s) => s != null && s.isNotEmpty).join(' · ')),
                          trailing: const Icon(Icons.arrow_forward_ios, size: 14),
                          onTap: () => _prepareFromTemplate(t),
                        ),
                      )),
                ],
              ],
            ),
          );

    if (widget.embedded) return body;
    return Scaffold(body: body);
  }
}
