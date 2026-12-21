# Journey Hub

**Status:** Live

The journey hub is the home of a single preparation. It is the object the rest of the product revolves around.

## Screen

Route: `/journeys/:id`. Optional `?tab=community` opens the Community tab.

Tabs: **Journey** | **Community**.

## Journey tab

- Classification chips: type, subtype, location.
- Stacked [preparation deck](preparation-deck.md) for this journey.
- Entry points into cards, the full-screen deck, and the checklist (also available from My Journeys overflow).

## Community tab

Embeds [community insights](community-insights.md) scoped to this journey: tips, warnings, experiences, and updates, with contribute and vote.

## States

- Loading while the journey and cards load.
- **Journey not found** if the id is missing or not owned by the signed-in user.
- Demo journeys (`id < 0`) can render sample content when the API is unreachable.

## Persistence

A journey stores the original query, classification, cards, expanded card detail, checklist, and progress. Ownership is per user; another user’s journey is treated as not found.

## Related

- [Preparation deck](preparation-deck.md)
- [Checklist](checklist.md)
- [Journey progress](journey-progress.md)
- [Community insights](community-insights.md)
