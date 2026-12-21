# Community Insights

**Status:** Live

Community intelligence sits on top of a journey: people who have done the same preparation share tips, warnings, experiences, and updates.

## Where it lives

The Community tab on the [journey hub](journey-hub.md) (`/journeys/:id?tab=community`). The old global `/community` route redirects to Journeys.

## Insight types

| Type | Example |
|------|---------|
| Tip | Buy a SIM card outside the airport |
| Warning | Temple dress code is enforced |
| Experience | What the procedure day felt like |
| Update | A rule or schedule that changed |

Optional `severity`: LOW, MEDIUM, HIGH, SEVERE. Contract: [CommunityInsight](../../contracts/ai/CommunityInsight.schema.json).

## User actions

- Read **Tips for {journey title}**, ranked for that journey.
- **Share a tip for this journey** / **Share your wisdom**.
- Contribute: type, title, **What do you wish you had known?**
- Vote **Helpful** or **Not really**. Guests who try to vote see **Sign in to vote**.

## API

| Endpoint | Auth | Role |
|----------|------|------|
| `GET /api/v1/community` | Public | List insights; optional `journeyId` for journey-scoped ranking |
| `POST /api/v1/community/contribute` | JWT | Submit an insight, optionally tied to an owned journey |
| `POST /api/v1/community/vote` | JWT | One vote per user; flipping a vote adjusts the score |

Journey matching uses the insight’s journey link, `journeyContext` tokens, and location / subtype / type overlap.

## Seeds

Featured insights are imported from offline `community/featured.json` and from Flyway seed rows (for example Vizag 10K and angiogram). Runtime community generation is not an AI workflow today.

## Related

- [Journey hub](journey-hub.md)
- [Community reputation](community-reputation.md)
