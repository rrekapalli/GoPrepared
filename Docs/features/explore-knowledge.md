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
| **Trending preparations** | Up to six templates for the selected category |

Selecting a category reloads templates. Tapping a template opens `/home?q={suggested query}` so the user can generate a personal prep kit.

## Public APIs

| Endpoint | Role |
|----------|------|
| `GET /api/v1/knowledge/categories` | Category tiles |
| `GET /api/v1/knowledge/templates?journeyType=` | Browseable templates |
| `GET /api/v1/knowledge/relationships` | Graph edges for the path |
| `GET /api/v1/knowledge/nodes` | Graph nodes (API available; Explore UI does not list raw nodes) |

Category journey counts are illustrative, derived from node and template counts.

## Data source

Categories, templates, and the graph come from imported offline seeds. See [offline content generation](offline-content-generation.md) and [knowledge graph](knowledge-graph.md).

## Related

- [Guest access](guest-access.md)
- [Journey domains](journey-domains.md)
- [Discover and query](discover-and-query.md)
