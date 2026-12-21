# Semantic Search and Embeddings

**Status:** Live

MVP 3 calls for embeddings and pgvector so GoPrepared can find similar journeys, cards, and knowledge nodes by meaning, not only by shared words.

## Intended behavior

- Store vectors for journeys, cards, and knowledge nodes.
- When a user types “Trip to Phuket”, retrieve Bali Vacation and Thailand Travel before generating new cards.
- Recommend related preparations: “Users preparing for Bali also viewed First International Flight.”
- Improve RAG so card generation and Q&A pull the closest templates and graph nodes.

## What exists today

- Flyway enables `pgvector` and stores 768-d embeddings on journeys, cards, knowledge nodes, and templates.
- `EmbeddingService` calls Ollama (`nomic-embed-text`) and falls back to keyword search when embeddings are unavailable.
- Similar journeys, `/search`, `/knowledge/search`, recommendations, and RAG retrieval prefer nearest neighbors.
- Indexing runs on content import, journey generate, card expand, and knowledge extract.

## Related

- [Similar journeys](similar-journeys.md)
- [Static content and RAG](static-content-and-rag.md)
- [Knowledge graph](knowledge-graph.md)
- [Community reputation](community-reputation.md)
