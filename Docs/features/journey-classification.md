# Journey Classification

**Status:** Live

Classification turns a free-text query into a structured journey identity. That identity drives cards, checklists, knowledge links, and community matching.

## Input and output

**Input:** the user’s query, for example `Vacation to Bali`.

**Output** (`JourneyClassification` in [contracts/ai](../../contracts/ai/JourneyClassification.schema.json)):

| Field | Example |
|-------|---------|
| `journeyType` | Travel |
| `journeySubtype` | Vacation |
| `activity` | Vacation |
| `location` | Bali |
| `title` | Bali Vacation |
| `confidence` | optional 0–1 |

## When it runs

- On `POST /api/v1/journeys` (create).
- Again when generating cards, so the deck matches the stored classification.

The app shows the result on the **We understood** sheet and as chips on the journey hub.

## How classification is produced

Runtime inference lives in Spring AI (`JourneyClassificationWorkflow`):

1. Prefer a matching imported journey template when static fallback is enabled.
2. Otherwise call the configured model (Ollama by default) for structured JSON.
3. If the model is unavailable, use heuristic fallbacks (Bali, 10K / Vizag, angiogram, or a generic Personal journey).

Resolved type, subtype, activity, and location rows are stored and reused across journeys.

## User confirmation

After create, the user confirms **Generate prep kit** or chooses **Edit query**. Confirmation is a UX gate; the draft journey is already persisted.

## Related

- [Discover and query](discover-and-query.md)
- [Journey domains](journey-domains.md)
- [AI contracts](../ai-contracts.md)
