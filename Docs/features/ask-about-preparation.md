# Ask About a Preparation

**Status:** Partial

GoPrepared is built around structured journeys. Follow-up questions are answered in context of a card or a whole journey, so the user can go deeper without leaving the prep kit.

## Card ask (live in the app)

On [card detail](card-detail.md), the query bar **Ask about {card}…** calls `POST /api/v1/cards/{id}/ask` with `{ "question" }`.

The answer appears in a bottom sheet titled **Answer**. Failures show **Could not get an answer**. Demo cards show a **Demo mode** sheet and do not call the API.

`UserQueryWorkflow` answers with journey and template context, prefixed by the card title and category.

## Journey ask (API live, UI unused)

`POST /api/v1/journeys/{id}/ask` answers a question about the whole journey. The Flutter repository exposes `askJourney`; no screen currently calls it.

## How answers are produced

Spring AI `UserQueryWorkflow`, with static template context from RAG. If the model is unavailable, the workflow falls back according to API configuration.

## Not in the product UI

- Multi-turn conversation history
- A global chatbot separate from a journey or card
- The unused client `AiApi` (`/api/v1/ai/chat`, conversations) — see [latent client surfaces](latent-client-surfaces.md)

## Related

- [Card detail](card-detail.md)
- [Journey hub](journey-hub.md)
- [Static content and RAG](static-content-and-rag.md)
