# Maps and Location Awareness

**Status:** Partial

Preparations are often tied to a place: a city, a race venue, a hospital, an embassy. Classification already extracts a **location**, and card detail can show destination, weather, and emergency contacts.

## What exists today

- Journey classification stores `location` (for example Bali, Vizag).
- Travel card detail can include destination label, weather, currency, and emergency numbers.
- Home markets **Location Aware** — “Weather and local regulations integrated automatically.”
- Card detail shows an **Explore Map** button whose tap handler is empty.

## Intended behavior

- Open a map for the journey location or a card’s destination.
- Use location to ground weather, local rules, transport, and safety tips.
- Support place-based preparations (a specific clinic, stadium, campus, or neighborhood).

## Related

- [Journey classification](journey-classification.md)
- [Card detail](card-detail.md)
- [Journey domains](journey-domains.md)
