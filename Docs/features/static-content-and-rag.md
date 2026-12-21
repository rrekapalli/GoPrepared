# Static Content and RAG

**Status:** Live

Runtime answers are grounded in curated preparation content. The API retrieves matching templates from PostgreSQL and passes a context snippet into Spring AI workflows. Python is never called at request time.

## What is retrieved

Imported `content_templates` hold classification, cards, and checklist samples. `StaticContentRetrievalService` prefers embedding nearest neighbors, then scores templates by keyword overlap on query, location, activity, title, and type.

That snippet is used for:

- Journey classification
- Card generation
- Card expansion
- User questions about a journey or card

When `goprepared.ai.fallback-to-static` is true, workflows prefer a matching template over a live model call.

## Import

On API startup (`goprepared.content.sync-on-startup`), content is loaded from `go-prepared-content/output/`:

- `journey-templates/*.json` → templates
- `knowledge/graph.json` → nodes and edges
- `community/featured.json` → seed insights (when the insights table is empty)

Operators can also run `scripts/import-content.ps1`. See [architecture](../architecture.md).

## Limits of current RAG

Retrieval is keyword overlap. There is no embedding index and no pgvector. Similar-journey search uses the same style of matching. See [semantic search](semantic-search.md).

## Related

- [Offline content generation](offline-content-generation.md)
- [Journey classification](journey-classification.md)
- [Preparation deck](preparation-deck.md)
- [Ask about a preparation](ask-about-preparation.md)
