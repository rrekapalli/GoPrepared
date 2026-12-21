# Knowledge Graph

**Status:** Partial

The Preparation Knowledge Graph is the long-term IP of GoPrepared: reusable concepts extracted from journeys, linked so the product can browse, recommend, and generate from prior knowledge.

## Concepts

**Nodes** (`KnowledgeNode`):

- Journey type, subtype, activity, location, topic
- Examples: Bali, Visa, Weather, Angiogram, Running

**Edges** (`KnowledgeEdge`):

- `HAS_SUBTYPE`, `HAS_ACTIVITY`, `LOCATED_IN`, `RELATED_TO`, `REQUIRES`
- Example chain: Travel → Vacation → Bali → Visa / Weather

Schemas: [KnowledgeNode](../../contracts/ai/KnowledgeNode.schema.json), [KnowledgeEdge](../../contracts/ai/KnowledgeEdge.schema.json).

## What works today

- Offline Python generation writes `knowledge/graph.json` (100+ nodes and edges in the catalog tests).
- API import loads nodes and edges into PostgreSQL.
- Public read APIs expose categories, nodes, templates, and relationships.
- Explore draws a **preparation path** from those edges.

## What is stubbed or planned

| Capability | Status |
|------------|--------|
| Runtime extraction from each new journey (`KnowledgeExtractionWorkflow`) | Stub — returns empty lists, not wired into journey generation |
| Knowledge explorer drill-down by type | Partial — categories and path chips, not a full node browser |
| Recommendations from the graph | Planned |
| Embeddings on journeys, cards, and nodes | Planned — see [semantic search](semantic-search.md) |

The spec workflow: every journey should emit nodes and relationships so the graph grows with real preparations.

## Related

- [Explore](explore-knowledge.md)
- [Journey domains](journey-domains.md)
- [Semantic search](semantic-search.md)
- [AI contracts](../ai-contracts.md)
