# Guest Access

**Status:** Live

A visitor can open GoPrepared and browse preparation knowledge before creating an account. The default landing route is `/explore`.

## What a guest can do

- Open **Explore** and browse categories, the preparation path, and trending templates.
- Read public knowledge APIs: categories, nodes, templates, relationships.
- Read public community insights (`GET /api/v1/community`).
- Use **Browse Explore without signing in** from the login screen or from the Journeys / Me guest prompt.

## What requires sign-in

- Home query and journey creation
- My Journeys, journey hub, deck, cards, checklist
- Contributing or voting on community insights
- Profile

Tapping a trending template sends the guest to `/home?q=…`, which redirects to login and returns after sign-in.

## Guest prompts

Journeys and Me show **Sign in to GoPrepared**, with **Sign in** and **Browse Explore without signing in**.

## Related

- [Authentication](authentication.md)
- [Explore and knowledge browsing](explore-knowledge.md)
- [App navigation](app-navigation.md)
