# Offline Content Generation

**Status:** Live

`go-prepared-content` is a Python CLI that writes contract-shaped JSON seeds. It is a batch tool for operators and developers. User requests never call it.

## Commands

```powershell
.\scripts\generate-content.ps1
# or, from go-prepared-content:
python -m goprepared_content.cli all
python -m goprepared_content.cli validate
```

`all` writes:

| Output | Contents |
|--------|----------|
| `journey-templates/*.json` | Curated journeys: classification + cards (+ travel checklists) |
| `knowledge/graph.json` | Nodes and edges |
| `categories/catalog.json` | Category tiles |
| `knowledge/trending.json` | Trending preparation titles |
| `community/featured.json` | Featured insights |
| `manifest.json` | Version, timestamp, template count |

`validate` checks that the expected seed files exist.

## Role in the product

Seeds make Explore, RAG, and community useful before a large user base exists. They also keep AI outputs aligned with [contracts/ai](../../contracts/ai/).

After generation, the API imports seeds on startup. See [static content and RAG](static-content-and-rag.md).

## Catalog coverage

Travel, sports, health, and education templates are generated today. Career and Finance appear mainly as graph hubs. See [journey domains](journey-domains.md).

## Related

- [AI contracts](../ai-contracts.md)
- [Architecture](../architecture.md)
