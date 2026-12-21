# GoPrepared REST API

Base URL: `http://localhost:8080/api/v1`

OpenAPI: `http://localhost:8080/swagger-ui.html`

## Auth

| Method | Path | Auth | Body |
|--------|------|------|------|
| POST | `/auth/dev` | — | `{ "email", "name?" }` — disabled when `GOPREPARED_AUTH_DEV_ENABLED=false` |
| POST | `/auth/google` | — | `{ "idToken" }` |
| POST | `/auth/microsoft` | — | `{ "idToken" }` |
| GET | `/auth/config` | — | `{ googleClientId, microsoftClientId, microsoftTenantId, microsoftRedirectUri }` |
| GET | `/users/me` | Bearer JWT | — |
| GET | `/users/me/stats` | Bearer JWT | journeys, cards, checklist, saved, contribution, impact |

**Response (auth):** `{ "accessToken", "user": { "id", "name", "email", "profilePicture" } }`

## Journeys

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/journeys` | JWT | Create journey from natural-language query (classifies via Spring AI) |
| POST | `/journeys/{id}/generate` | JWT | Generate preparation cards |
| GET | `/journeys` | JWT | List user journeys |
| GET | `/journeys/{id}` | JWT | Journey detail |
| GET | `/journeys/similar?query=` | JWT | Similar user journeys and catalog templates |
| GET | `/journeys/{id}/status` | JWT | Progress: cards viewed, checklist completion, saved, tips, warnings |
| GET | `/journeys/{id}/cards` | JWT | Card summaries (no detail) |
| POST | `/journeys/{id}/ask` | JWT | Ask about the whole journey `{ "question" }` |
| GET | `/journeys/{id}/recommendations` | JWT | Related templates and knowledge topics |

## Cards

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/cards/{id}` | JWT | Card detail (lazy AI expansion on first view) |
| POST | `/cards/{id}/ask` | JWT | Ask about a specific card `{ "question" }` |
| POST | `/cards/{id}/save` | JWT | Bookmark a card |
| DELETE | `/cards/{id}/save` | JWT | Remove a bookmark |
| GET | `/saved-cards` | JWT | List saved cards |

## Checklist

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/journeys/{id}/checklist` | JWT | Get or generate checklist for journey |
| POST | `/checklist/{id}/complete` | JWT | Toggle checklist item completion |
| POST | `/journeys/{id}/checklist/items` | JWT | Add a user checklist item |
| DELETE | `/checklist/{id}` | JWT | Delete a user-added checklist item |

## Knowledge (public read)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/knowledge/categories` | — | Category tiles with journey counts |
| GET | `/knowledge/nodes` | — | Knowledge graph nodes (imported static content) |
| GET | `/knowledge/templates?journeyType=` | — | Browseable journey templates |
| GET | `/knowledge/relationships` | — | Graph edges (`sourceName`, `targetName`, `relationshipType`) |
| GET | `/knowledge/search?q=` | — | Semantic/keyword search over nodes and templates |
| GET | `/search?q=` | JWT | Search journeys, cards, nodes, and templates |

## Community

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/community` | — | Featured community insights; optional `journeyId` for journey-scoped ranking |
| POST | `/community/contribute` | JWT | Submit insight |
| POST | `/community/vote` | JWT | Vote on insight `{ "insightId", "helpful" }` |
| POST | `/community/{id}/confirm` | JWT | Confirm an insight; updates confirmation count and reputation |

## Notifications and preferences

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/users/me/preferences` | JWT | Reminder, checklist, and community alert flags |
| PUT | `/users/me/preferences` | JWT | Update preference flags |
| GET | `/notifications` | JWT | In-app notification inbox |
| POST | `/notifications/{id}/read` | JWT | Mark a notification read |
| POST | `/users/me/push-token` | JWT | Register a device token for later FCM/APNs |

## Chat

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/ai/chat` | JWT | Scoped journey/card chat `{ "message", "journeyId?", "cardId?", "conversationId?" }` |
| GET | `/ai/conversations` | JWT | Conversation summaries |
| GET | `/ai/conversations/{id}` | JWT | Conversation messages |

## Tickets

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/tickets` | JWT | Paginated ticket list |
| POST | `/tickets` | JWT | Create ticket |
| GET | `/tickets/{id}` | JWT | Ticket detail |
| GET | `/tickets/{id}/comments` | JWT | Ticket comments |
| POST | `/tickets/{id}/comments` | JWT | Add comment |
| PATCH | `/tickets/{id}` | JWT | Update status |

## Public partner API

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/public/preparations` | `X-Api-Key` | `{ "query" }` returns classification, cards, checklist, knowledge, insights, warnings, recommendations, graph |

## Errors

All errors return:

```json
{ "error": "not_found", "message": "Journey not found", "timestamp": "2026-06-26T12:00:00Z" }
```

Common `error` values: `not_found`, `validation_error`, `bad_request`, `forbidden`, `internal_error`.

## Static content import

On startup (when DB is empty), the API imports from `go-prepared-content/output/`:

- `journey-templates/*.json` → content templates for RAG
- `knowledge/graph.json` → nodes + edges
- `community/featured.json` → seed insights

Regenerate content: `python -m goprepared_content.cli all` from `go-prepared-content/`.

See [ai-contracts.md](ai-contracts.md) for AI payload shapes.
