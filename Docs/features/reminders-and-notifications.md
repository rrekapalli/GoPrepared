# Reminders and Notifications

**Status:** Partial

MVP 2 includes optional reminders so a preparation stays on track: incomplete passport checklist, race day in three days, and similar nudges.

## What exists today

| Surface | Behavior |
|---------|----------|
| Header notification bell | Visible; no handler is wired |
| Profile toggles | **Reminders**, **Checklist Updates**, **Community Alerts** — local state only, not saved, no push |
| Checklist copy | Some generated items mention setting reminders as a task for the user |

There is no notification backend, no device push, and no scheduled reminder jobs.

## Intended behavior

- Remind the user about incomplete checklist items.
- Remind ahead of a dated event (race day, procedure day, exam day, flight).
- Alert on checklist updates and community activity when the user opts in.
- Persist preferences on the account.

## Related

- [Checklist](checklist.md)
- [Profile and stats](profile-and-stats.md)
- [App navigation](app-navigation.md)
