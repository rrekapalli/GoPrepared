# Preparation API Platform

**Status:** Planned

The long-term vision is that any external application can send a query such as “Vacation to Bali” and receive a structured preparation package.

## Intended response

- Preparation cards
- Checklists
- Knowledge topics
- Community insights
- Warnings
- Recommendations
- Structured graph data

GoPrepared would evolve from an AI journey generator, to a preparation intelligence platform, to a knowledge graph, to an API that other products can call.

## What exists today

The Spring Boot API already exposes authenticated journey, card, checklist, knowledge, and community endpoints for the Flutter app. See [api-contracts.md](../api-contracts.md).

That surface is the app’s backend. It is not yet packaged as a public Preparation API with partner auth, quotas, or a documented external SDK.

## Related

- [Journey hub](journey-hub.md)
- [Knowledge graph](knowledge-graph.md)
- [Product spec](../GoPrepared-App.md)
