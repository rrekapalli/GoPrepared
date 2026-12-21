# App Navigation and Shell

**Status:** Live

The signed-in app uses a four-tab shell. Journey detail screens sit above the shell and keep the Journeys tab selected.

## Bottom tabs

| Tab | Route | Purpose |
|-----|-------|---------|
| Home | `/home` | Start a preparation from a natural-language query |
| Journeys | `/journeys` | List, search, and reopen saved preparations |
| Explore | `/explore` | Browse categories and trending prep guides (public) |
| Me | `/me` | Profile, stats, notification toggles, sign out |

Tab state is preserved while switching. Protected tabs send unsigned-in users to login.

## Detail routes

| Route | Screen |
|-------|--------|
| `/journeys/:id` | Journey hub (Journey and Community tabs) |
| `/journeys/:id/deck` | Full-screen preparation deck |
| `/cards/:id` | Card detail |
| `/journeys/:id/checklist` | Checklist |

## Header and chrome

- Top bar: GoPrepared logo, **BE READY ANYWHERE**, notification bell.
- Orange banner when the API is unreachable, with **Retry**.
- Content width is capped on wide screens.
- Legacy paths redirect: `/discover` → `/home`, `/knowledge` → `/explore`, `/community` → `/journeys`.

## Related

- [Discover and query](discover-and-query.md)
- [My Journeys](my-journeys.md)
- [Explore](explore-knowledge.md)
- [Profile](profile-and-stats.md)
- [UI screen map](../ui-screen-map.md)
