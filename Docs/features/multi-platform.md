# Multi-Platform App

**Status:** Live

GoPrepared ships as one Flutter app for Android, iOS, and Web PWA. The same preparation journeys are available on phone and in the browser.

## Targets

| Platform | Notes |
|----------|--------|
| Web PWA | Standalone manifest, theme color `#1565C0`, path URL strategy, Google and Microsoft web sign-in |
| Android | Native Google Sign-In; Microsoft `msauth://` callback |
| iOS | Microsoft redirect URI in `Info.plist`; Google Sign-In via the shared client ID |

## Shared behavior

- Same routes, Riverpod state, and REST API
- Responsive layout with a max content width on wide screens
- Token storage: secure storage on mobile, preferences on web
- API base URL differs for web (`localhost`) vs a physical phone (host or Tailscale URL). See [local-dev.md](../local-dev.md)

## Production

The PWA is served behind nginx with `/api/` proxied to the Spring Boot API (Proxmox LXC deploy). See [beta-readiness.md](../beta-readiness.md) and [deployment/README.md](../../deployment/README.md).

## Related

- [Authentication](authentication.md)
- [App navigation](app-navigation.md)
