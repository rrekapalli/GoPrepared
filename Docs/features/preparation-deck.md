# Preparation Deck

**Status:** Live

The deck is the high-level map of a journey: a stack of preparation cards the user can swipe through.

## What a card is

A card is one preparation topic. Contract: [PreparationCard](../../contracts/ai/PreparationCard.schema.json).

| Field | Role |
|-------|------|
| `title` | Topic name, e.g. Visa Requirements, Packing, Recovery Instructions |
| `summary` | Short overview on the stack |
| `category` | Grouping label |
| `icon` | Visual cue |
| `displayOrder` | Position in the deck |
| `detail` | Expanded content, loaded when the card is opened |

Typical decks cover 8–15 topics in the product spec. Imported templates currently ship a smaller curated set (often 3–5 cards); runtime generation can fill a fuller deck.

## Where it appears

- Journey hub Journey tab — stacked deck.
- `/journeys/:id/deck` — full-screen deck, optional `cardIndex`.
- My Journeys overflow — **Open deck**.

The stack UI shows **AI RECOMMENDATION**, **Your preparation for:**, swipe, page dots, and **{n} of {m}**.

## Generation

`POST /api/v1/journeys/{id}/generate` classifies if needed, replaces existing cards, and marks the journey `ACTIVE`.

`CardGenerationWorkflow` prefers a matching static template, then Spring AI, then fallbacks. Card lists return summaries only (`detail` is null until the card is opened).

## Opening a card

Tapping a card opens [card detail](card-detail.md). Checklist-style cards can route straight to the [checklist](checklist.md) filtered by category.

## Related

- [Card detail](card-detail.md)
- [Journey classification](journey-classification.md)
- [Static content and RAG](static-content-and-rag.md)
