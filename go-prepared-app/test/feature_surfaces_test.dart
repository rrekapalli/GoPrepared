import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:go_prepared_app/data/models/ai_models.dart';
import 'package:go_prepared_app/features/card_detail/card_detail_screen.dart';
import 'package:go_prepared_app/features/journey_hub/journey_hub_screen.dart';
import 'package:go_prepared_app/features/notifications/notifications_screen.dart';
import 'package:go_prepared_app/features/saved/saved_cards_screen.dart';
import 'package:go_prepared_app/features/tickets/tickets_screen.dart';
import 'package:go_prepared_app/shared/widgets/preparation_deck_stack.dart';

void main() {
  testWidgets('saved cards list shows empty state', (tester) async {
    await tester.pumpWidget(const ProviderScope(child: MaterialApp(home: SavedCardsScreen())));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 50));
    expect(find.text('Saved cards'), findsOneWidget);
  });

  testWidgets('notification inbox renders', (tester) async {
    await tester.pumpWidget(const ProviderScope(child: MaterialApp(home: NotificationsScreen())));
    await tester.pump();
    expect(find.text('Notifications'), findsOneWidget);
  });

  testWidgets('tickets screen renders', (tester) async {
    await tester.pumpWidget(const ProviderScope(child: MaterialApp(home: TicketsScreen())));
    await tester.pump();
    expect(find.text('Support tickets'), findsOneWidget);
  });

  testWidgets('demo card detail shows map and bookmark actions', (tester) async {
    await tester.pumpWidget(const ProviderScope(
      child: MaterialApp(home: CardDetailScreen(cardId: -102, journeyId: -1)),
    ));
    await tester.pumpAndSettle();
    expect(find.text('Card not found'), findsNothing);
    await tester.drag(find.byType(Scrollable).first, const Offset(0, -1200));
    await tester.pumpAndSettle();
    expect(find.text('Explore Map'), findsOneWidget);
    expect(find.byIcon(Icons.bookmark_border), findsWidgets);
    expect(find.textContaining('Ask about'), findsOneWidget);
  });

  testWidgets('journey hub dashboard and ask bar render for demo journey', (tester) async {
    await tester.pumpWidget(const ProviderScope(
      child: MaterialApp(home: JourneyHubScreen(journeyId: -1)),
    ));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 50));
    expect(find.textContaining('% prepared'), findsOneWidget);
    expect(find.textContaining('Ask about'), findsOneWidget);
  });

  testWidgets('deck card shows bookmark control', (tester) async {
    final cards = [
      CardModel(
        id: 1,
        title: 'Travel Info',
        summary: 'Customs and transport',
        category: 'Travel Info',
        icon: 'info',
        displayOrder: 0,
        viewed: false,
        saved: true,
      ),
    ];
    await tester.pumpWidget(MaterialApp(
      home: Scaffold(
        body: PreparationDeckStack(
          journeyTitle: 'Bali Vacation',
          cards: cards,
          index: 0,
          onIndexChanged: (_) {},
          onOpenCard: (_) {},
          onToggleSave: (_) {},
        ),
      ),
    ));
    expect(find.byIcon(Icons.bookmark), findsOneWidget);
    expect(find.text('Travel Info'), findsWidgets);
  });

  testWidgets('progress percent label is visible on hub dashboard', (tester) async {
    await tester.pumpWidget(const ProviderScope(
      child: MaterialApp(home: JourneyHubScreen(journeyId: -1)),
    ));
    await tester.pump();
    expect(find.byType(LinearProgressIndicator), findsWidgets);
  });
}
