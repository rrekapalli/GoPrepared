# Authentication

**Status:** Live

GoPrepared uses hybrid access: knowledge browsing is public; journeys, cards, checklists, contributions, and profile require a signed-in session.

## Sign-in methods

| Method | When it appears | What happens |
|--------|-----------------|--------------|
| Google | Login screen, when a Google client ID is configured | App obtains a Google ID token and exchanges it at `POST /api/v1/auth/google` |
| Microsoft | Login screen, when a Microsoft client ID is configured | App obtains a Microsoft ID token (web redirect or native `msauth://` callback) and exchanges it at `POST /api/v1/auth/microsoft` |
| Dev login | Debug builds when `DEV_AUTH_ENABLED` is on | `POST /api/v1/auth/dev` with email (and optional name); disabled in production via `GOPREPARED_AUTH_DEV_ENABLED=false` |

The API verifies the provider ID token, finds or creates the user, and returns a GoPrepared JWT plus `{ id, name, email, profilePicture }`.

OAuth client IDs are loaded from compile-time `--dart-define` values and from public `GET /api/v1/auth/config`. Setup details: [oauth-setup.md](../oauth-setup.md).

## Session

- The JWT is stored on device (secure storage on mobile; preferences on web) and sent as `Authorization: Bearer`.
- On startup the app restores the token and loads `GET /api/v1/users/me`. A failed restore signs the user out.
- Signed-in users who hit `/login` are sent to the original protected URL (`from`) or to `/home`.
- Unsigned-in users who hit a protected route are sent to `/login?from=…`.
- Sign out from **Me** clears the token, signs out of Google and Microsoft, and returns to `/login`.

## Screens

| Route | Screen |
|-------|--------|
| `/login` | Login — “Be Ready Anywhere”, Google, Microsoft, browse Explore, optional dev login |
| `/auth` | Microsoft web callback — “Completing Microsoft sign-in…” |

## Related

- [Guest access](guest-access.md)
- [Profile and stats](profile-and-stats.md)
