# Discover and Natural-Language Query

**Status:** Live

Home is the start of a preparation. The user types what they are preparing for; GoPrepared turns that sentence into a journey.

## Screen

Route: `/home` (`DiscoverScreen`). Requires sign-in.

Copy: **Every journey begins with Preparation.** Subcopy describes AI checklists and guides from travel to healthcare.

## Query bar

Bottom bar hint: **What are you preparing for?** Submitting a query starts the create flow. Explore can pre-fill the bar via `/home?q=…`.

## Example chips

**Try these:**

- Vacation to Bali
- 10K Run in Vizag
- Going for an angiogram

Each chip submits that query immediately.

## Create flow

1. Look up [similar journeys](similar-journeys.md). If the user already has a close match, offer **Resume**, **Create new**, or **Cancel**.
2. `POST /api/v1/journeys` with the query. The API [classifies](journey-classification.md) and stores a draft journey.
3. Sheet **We understood:** shows type, subtype, location, and title. **Generate prep kit** continues; **Edit query** returns to Home.
4. `POST /api/v1/journeys/{id}/generate` builds the [preparation deck](preparation-deck.md).
5. Navigate to the [journey hub](journey-hub.md).

API errors appear as a snackbar. Generation shows a loading state on the query bar.

## Resume banner

If the user has a journey with progress under 100%, Home shows **Resume preparation** and opens that journey hub.

## Other Home surfaces

- **Explore Prep Guides** / **Trending preparations for the season** opens Explore.
- Marketing cards: **Location Aware**, **Expert Verified**, **Save for Later**. Those describe intended product qualities; location maps, expert verification, and offline save are covered in their own feature files.

## Related

- [Journey classification](journey-classification.md)
- [Similar journeys](similar-journeys.md)
- [Journey domains](journey-domains.md)
