# Explore and Knowledge Browsing

**Status:** Live

Explore is the public knowledge hub. Guests and signed-in users can browse preparation categories, follow a preparation path, and start a journey from a trending template.

## Screen

Route: `/explore` (also reachable from Home **Explore Prep Guides**). Implemented by `ExploreScreen` embedding `KnowledgeScreen`.

## Surfaces

| Surface | Behavior |
|---------|----------|
| **PREPARATION PATH** | Chip trail built from knowledge-graph edges for the selected category |
| **Categories** | Grid of types with an illustrative journey count |
| **Search** | Semantic/keyword hits from `GET /knowledge/search` |
| **Topics** | Nodes for the selected category; tap to drill into related graph neighbors |
| **Related preparations** | Templates filtered by the selected node, plus trending templates for the category |

Selecting a category reloads templates and nodes. Tapping a node drills down; **Prepare for …** or a template opens `/home?q=` so the user can generate a personal prep kit.

## Public APIs

| Endpoint | Role |
|----------|------|
| `GET /api/v1/knowledge/categories` | Category tiles |
| `GET /api/v1/knowledge/templates?journeyType=` | Browseable templates |
| `GET /api/v1/knowledge/relationships` | Graph edges for the path |
| `GET /api/v1/knowledge/nodes` | Graph nodes for category drill-down |
| `GET /api/v1/knowledge/search` | Semantic and keyword search across nodes and templates |

Category journey counts are illustrative, derived from node and template counts.

## Data source

Categories, templates, and the graph come from imported offline seeds. See [offline content generation](offline-content-generation.md) and [knowledge graph](knowledge-graph.md).

## Related

- [Guest access](guest-access.md)
- [Journey domains](journey-domains.md)
- [Discover and query](discover-and-query.md)
