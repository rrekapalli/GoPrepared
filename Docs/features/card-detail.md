# Card Detail and Expansion

**Status:** Live

Opening a card expands it into structured preparation content. Expansion is lazy: detail is generated on first view and stored.

## Screen

Route: `/cards/:id`, optional `journeyId` for deck context.

If the card is a checklist card, the app routes to the checklist screen with category and title.

## Expanded content

When `detail` is present, the screen can show:

- Hero / **DESTINATION** label
- **DO'S** and **DON'TS**
- **CURRENCY** (name, code, exchange-rate note)
- **WEATHER**
- **EMERGENCY CONTACTS**
- Extra **sections** (title + body)

If detail is missing, the summary is shown with a prompt to ask more.

Card bodies are structured JSON, not markdown. See [PreparationCard.detail](../../contracts/ai/PreparationCard.schema.json).

## Expansion flow

`GET /api/v1/cards/{id}`:

1. Loads the card and marks it viewed.
2. If no `card_details` row exists, `CardExpansionWorkflow` expands it (template detail by title, generic dos/donts, or model JSON).
3. Updates journey progress from viewed cards.

## Navigation on the card

- **Next: {title}** or **Back to prep deck**
- Bottom ask bar: **Ask about {card}…** — see [Ask about a preparation](ask-about-preparation.md)
- **Explore Map** is present in the UI and currently a placeholder — see [Maps and location](maps-and-location.md)

## States

Loading, **Card not found**, snackbar if an ask fails.

## Related

- [Preparation deck](preparation-deck.md)
- [Ask about a preparation](ask-about-preparation.md)
- [Journey progress](journey-progress.md)
