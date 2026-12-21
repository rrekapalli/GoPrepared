# Latent Client Surfaces

**Status:** Partial

The Flutter data layer includes REST clients that are not part of the current product UI and have no matching controllers in `go-prepared-api`. They are recorded here so the feature map stays complete.

## Support tickets

Client: `TicketsApi` — list, get, create, comment, update status under `/api/v1/tickets`.

Models cover subject, description, category, priority, status, and comments.

No ticket screens exist, and the API has no ticket endpoints. This is not a documented GoPrepared product feature.

## AI chat conversations

Client: `AiApi` — `POST /api/v1/ai/chat`, list conversations, get a conversation.

Live Q&A in the app uses card ask (`POST /api/v1/cards/{id}/ask`). Journey ask exists on the API but is unused in the UI. See [ask about a preparation](ask-about-preparation.md).

## Unused app wiring

- A second REST facade (`GoPreparedApi`) mirrors many endpoints; feature screens use `JourneyRepository` and Dio instead.
- Feature flags `enableChecklist`, `enableKnowledge`, and `enableCommunity` are defined and unread.
- `KnowledgeRepository.nodes()` is unused by Explore.

These are implementation leftovers, not user-facing features.

## Related

- [Ask about a preparation](ask-about-preparation.md)
- [API contracts](../api-contracts.md)
