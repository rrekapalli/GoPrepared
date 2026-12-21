# Checklist

**Status:** Live

The checklist turns a journey into actionable tasks: packing, documents, health prep, race-day items, and anything the user adds.

## Screen

Route: `/journeys/:id/checklist`. Optional `category` and `title` query params scope the list (for example when opened from a checklist card).

Header: **Preparation Checklist** (or the card title) and **{n}% Complete**.

## Items

Each item has a title, optional description/notes, category, display order, and completion status. Contract: [ChecklistItem](../../contracts/ai/ChecklistItem.schema.json).

## User actions

| Action | Behavior |
|--------|----------|
| Open checklist | `GET /api/v1/journeys/{id}/checklist` — generates items on first access if none exist |
| Toggle | `POST /api/v1/checklist/{id}/complete` flips completed |
| Add | FAB / sheet **Add checklist item** — Item, optional Notes, **Add** |
| Delete | User-added items only |

Empty: **No checklist items yet. Tap + to add your own.** Load failure: **Could not load checklist**.

## Generation

`ChecklistGenerationWorkflow` builds rule-based lists for known journeys (Bali, 10K / Vizag, angiogram) and a generic set otherwise. Offline travel templates also include sample checklist rows. Checklist generation is not LLM-driven today.

User-added rows are stored with `user_added` so generated items stay protected from delete.

## Progress

Toggling items updates journey progress. See [journey progress](journey-progress.md).

## Related

- [Journey hub](journey-hub.md)
- [Card detail](card-detail.md)
- [Reminders](reminders-and-notifications.md)
