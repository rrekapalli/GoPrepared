# Journey Progress

**Status:** Partial

Progress tells the user how far they are through a preparation: cards viewed, checklist items done, and an overall percent.

## What is tracked

| Signal | How it is recorded |
|--------|--------------------|
| Card viewed | First `GET /api/v1/cards/{id}` sets `viewed` |
| Checklist completion | Toggle on a checklist item |
| Journey `progressPercent` | Stored on the journey; updated when cards are viewed and when checklist items change |
| Status payload | `GET /api/v1/journeys/{id}/status` returns status, progress, cards viewed/total, checklist done/total |

Journey status starts as `DRAFT` and becomes `ACTIVE` after cards are generated.

## Where progress appears

- Checklist screen: **{n}% Complete**
- Home **Resume preparation** banner: journeys under 100%
- My Journeys filters: **Upcoming** vs **Archived** (complete)
- Profile stats: journeys created, cards completed, checklist done, impact score (computed on the client from journey status)

The product spec also describes a dashboard: progress %, cards completed, checklist, tips, warnings. The hub today is deck + community; a dedicated dashboard with those counts is still a roadmap surface.

## Gaps

- Journey list rows do not show a progress bar.
- Profile impact score is computed in the app, not from a dedicated stats API.
- Progress math can mix card-only updates and an average of card plus checklist percent, depending on which action last wrote the stored percent.

## Related

- [Checklist](checklist.md)
- [Card detail](card-detail.md)
- [My Journeys](my-journeys.md)
- [Profile and stats](profile-and-stats.md)
