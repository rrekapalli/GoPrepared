# My Journeys

**Status:** Live

My Journeys is the library of preparations the signed-in user has created. It is how they resume work days or weeks later.

## Screen

Route: `/journeys`. Guests see the sign-in prompt.

## List

Each row shows thumbnail, title, date, query snippet, and **OPEN →**. Pull to refresh. FAB **+** goes to Home to start a new preparation.

Overflow menu:

- **Open hub**
- **Open deck**
- **Checklist**

## Search and filters

- Search: **Search your preparations...**
- Filters: **Recent**, **Upcoming** (not complete), **Archived** (complete)

Empty states: **No journeys yet. Start from Home.** and **No journeys match your search.**

If the API is unreachable, an offline banner explains how to reconnect.

## API

- `GET /api/v1/journeys` — user’s journeys, newest first
- `GET /api/v1/journeys/{id}` — detail
- `GET /api/v1/journeys/{id}/status` — progress counts

Journeys are private to the owner.

## Related

- [Discover and query](discover-and-query.md)
- [Journey hub](journey-hub.md)
- [Journey progress](journey-progress.md)
- [Similar journeys](similar-journeys.md)
