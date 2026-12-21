# GoPrepared Features

GoPrepared is a **Preparation Intelligence Platform**. Users describe what they are preparing for — a trip, a race, a medical procedure, an exam, a visa interview, a life milestone — and the app builds a structured **Preparation Journey**: classification, a deck of preparation cards, a checklist, knowledge topics, community insights, and progress.

Tagline: **Be Ready Anywhere**.

This folder sketches every product functionality. Each file is one feature. Status reflects the current app, API, and product spec:

| Status | Meaning |
|--------|---------|
| **Live** | Usable in the current Flutter app and API |
| **Partial** | Present in UI, API, or spec, with known gaps |
| **Planned** | Documented in the product roadmap; not built yet |

Related docs: [product spec](../GoPrepared-App.md), [architecture](../architecture.md), [UI screen map](../ui-screen-map.md), [API contracts](../api-contracts.md), [AI contracts](../ai-contracts.md), [beta readiness](../beta-readiness.md).

## Primary user loop

1. Browse [Explore](explore-knowledge.md) as a guest, or [sign in](authentication.md).
2. On [Home](discover-and-query.md), type *What are you preparing for?*
3. The system [classifies](journey-classification.md) the query and may offer a [similar journey](similar-journeys.md).
4. A [preparation deck](preparation-deck.md) is generated; open a [card](card-detail.md) and [ask](ask-about-preparation.md) follow-ups.
5. Work the [checklist](checklist.md), track [progress](journey-progress.md), and read [community insights](community-insights.md) on the [journey hub](journey-hub.md).
6. Return later from [My Journeys](my-journeys.md) or the Home resume banner.

## Catalog

### Account and access

| Feature | Status | File |
|---------|--------|------|
| Authentication (Google, Microsoft, session) | Live | [authentication.md](authentication.md) |
| Guest access (Explore without signing in) | Live | [guest-access.md](guest-access.md) |
| Profile and stats | Partial | [profile-and-stats.md](profile-and-stats.md) |
| App navigation and shell | Live | [app-navigation.md](app-navigation.md) |

### Preparation journeys

| Feature | Status | File |
|---------|--------|------|
| Discover and natural-language query | Live | [discover-and-query.md](discover-and-query.md) |
| Journey classification | Live | [journey-classification.md](journey-classification.md) |
| Similar journey search | Live | [similar-journeys.md](similar-journeys.md) |
| Journey hub | Live | [journey-hub.md](journey-hub.md) |
| Preparation deck | Live | [preparation-deck.md](preparation-deck.md) |
| Card detail and expansion | Live | [card-detail.md](card-detail.md) |
| Ask about a preparation | Partial | [ask-about-preparation.md](ask-about-preparation.md) |
| My Journeys | Live | [my-journeys.md](my-journeys.md) |
| Checklist | Live | [checklist.md](checklist.md) |
| Journey progress | Partial | [journey-progress.md](journey-progress.md) |
| Journey domains (travel, health, sports, …) | Partial | [journey-domains.md](journey-domains.md) |

### Knowledge and community

| Feature | Status | File |
|---------|--------|------|
| Explore and knowledge browsing | Live | [explore-knowledge.md](explore-knowledge.md) |
| Knowledge graph | Partial | [knowledge-graph.md](knowledge-graph.md) |
| Community insights, contribute, vote | Live | [community-insights.md](community-insights.md) |
| Reputation, verification, recommendations | Planned | [community-reputation.md](community-reputation.md) |
| Semantic search and embeddings | Planned | [semantic-search.md](semantic-search.md) |

### Platform and content

| Feature | Status | File |
|---------|--------|------|
| Static content seeds and RAG | Live | [static-content-and-rag.md](static-content-and-rag.md) |
| Offline content generation | Live | [offline-content-generation.md](offline-content-generation.md) |
| Multi-platform app (Android, iOS, PWA) | Live | [multi-platform.md](multi-platform.md) |

### Roadmap and placeholders

| Feature | Status | File |
|---------|--------|------|
| Saved cards and offline prep kits | Planned | [saved-cards.md](saved-cards.md) |
| Reminders and notifications | Partial | [reminders-and-notifications.md](reminders-and-notifications.md) |
| Maps and location awareness | Partial | [maps-and-location.md](maps-and-location.md) |
| Preparation API platform | Planned | [preparation-api-platform.md](preparation-api-platform.md) |
| Latent client surfaces (tickets, chat API) | Partial | [latent-client-surfaces.md](latent-client-surfaces.md) |

## What a Journey contains

Every journey is the primary object. It holds:

- Original free-text query
- Classification: type, subtype, activity, location, title
- Preparation cards (summaries, then expanded detail)
- Checklist items (generated and user-added)
- Community contributions scoped to that journey
- Progress: cards viewed, checklist completion

See [journey-hub.md](journey-hub.md) for how those pieces appear together.
