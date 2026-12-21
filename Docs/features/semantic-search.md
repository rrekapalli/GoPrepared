# Semantic Search and Embeddings

**Status:** Planned

MVP 3 calls for embeddings and pgvector so GoPrepared can find similar journeys, cards, and knowledge nodes by meaning, not only by shared words.

## Intended behavior

- Store vectors for journeys, cards, and knowledge nodes.
- When a user types “Trip to Phuket”, retrieve Bali Vacation and Thailand Travel before generating new cards.
- Recommend related preparations: “Users preparing for Bali also viewed First International Flight.”
- Improve RAG so card generation and Q&A pull the closest templates and graph nodes.

## What exists today

- Similar-journey search and template RAG use keyword / substring overlap.
- PostgreSQL holds journeys, cards, templates, and the knowledge graph.
- pgvector and embedding pipelines are not in the schema or services.

## Related

- [Similar journeys](similar-journeys.md)
- [Static content and RAG](static-content-and-rag.md)
- [Knowledge graph](knowledge-graph.md)
- [Community reputation](community-reputation.md)
