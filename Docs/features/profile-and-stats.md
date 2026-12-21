# Profile and Stats

**Status:** Partial

**Me** is the signed-in user’s account surface: identity, preparation stats, notification preferences, and sign out.

## Screen

Route: `/me`. Guests see the sign-in prompt.

## Identity

- Avatar from the OAuth profile picture, or the GoPrepared logo
- Name and email
- **Account Connected**
- Data from `GET /api/v1/users/me`

## Stats

Pull to refresh. Grid:

- **Journeys Created**
- **Cards Completed**
- **Checklist Done**
- **Impact Score**

There is no dedicated stats API. The app aggregates `GET /api/v1/journeys` and per-journey status. Impact score is computed on the client.

## Notification settings

Toggles: **Reminders**, **Checklist Updates**, **Community Alerts**. These are local UI state only. See [reminders and notifications](reminders-and-notifications.md).

## Sign out

Clears the session and returns to login. See [authentication](authentication.md).

## Related

- [Journey progress](journey-progress.md)
- [Community reputation](community-reputation.md)
