# Similar Journey Search

**Status:** Live

Before creating a new prep kit, GoPrepared looks for preparations the user already has, and for static templates that match the query. The goal is reuse: a Phuket trip can surface an earlier Bali vacation or a Thailand travel template.

## User experience

On Home, after the user submits a query:

- The app calls `GET /api/v1/journeys/similar?query=…`.
- If an **existing user journey** matches, a sheet titled **Similar preparation found** offers:
  - **Resume {title}** — open that journey hub
  - **Create new** — continue classification and generation
  - **Cancel** — stay on Home

Template hits from the catalog can appear in the similar list (synthetic negative ids). The Home sheet currently acts on the first existing user journey.

## Matching today

Matching is heuristic: substring and token overlap against the user’s past journeys and imported `content_templates`. It is keyword retrieval, not vector search.

## Roadmap

The product spec calls for similar-journey retrieval **before** AI generation, backed by embeddings and pgvector, plus recommendations such as “Users preparing for Bali also viewed First International Flight.” See [semantic search](semantic-search.md).

## Related

- [Discover and query](discover-and-query.md)
- [Static content and RAG](static-content-and-rag.md)
- [My Journeys](my-journeys.md)
