# Epics and backlog

Owner: PM role. Each epic is sliced into stories under [`stories/`](stories/) using
[`stories/_template.md`](stories/_template.md) when it is picked up. Story ids are `<epic>.<n>`.
Order of picking is in [`prd.md`](prd.md#7-roadmap). The visual redesign is handled in a separate
open PR and is intentionally not an epic here.

## Done

| Epic | Summary | Delivered in |
|------|---------|--------------|
| E0.1 Recipe site v0 | List, search, detail pages, 1000-lb page | PR #1 |
| E0.2 Recipe dataset | 104 recipes plus `validate.mjs` | PR #2 |
| E0.3 Recipes in Postgres | Normalized schema, importer, filter API, URL-driven filter UI | PR #3 |

## Backlog

Sizes: S (one sitting), M (a few stories), L (needs design first).

### Epic 5: Continuous integration (S, do first)

Goal: every PR proves the repo is healthy.

- 5.1 GitHub Actions workflow: `node data/validate.mjs`, `./mvnw test` (with Docker available so
  Postgres tests run), `npm ci`, `npm test`, `npm run build`.
- 5.2 Dependency caching (Maven, npm) and a required status check on `master`.
- 5.3 Prettier check on changed files; optional lint step.

### Epic 1: Recipe favorites (M)

Goal: a lifter can save recipes and come back to them. Decision needed: browser-only first.

- 1.1 Favorite toggle on card and detail, stored in `localStorage`, signal-based service with unit tests.
- 1.2 `/favorites` page listing saved recipes (fetch by slug, handle recipes that no longer exist).
- 1.3 Optional: sync favorites server-side once accounts exist (blocked, needs an accounts decision).

### Epic 4: Accessibility (M)

Goal: WCAG 2.2 AA on recipes and detail pages.

- 4.1 Audit with axe/Lighthouse and record findings in `docs/`.
- 4.2 Keyboard and focus: filter bar, mobile filter sheet (focus trap, Escape, return focus), skip link.
- 4.3 Contrast check of lime-on-dark tokens, visible focus states, `prefers-reduced-motion`.
- 4.4 Live regions for result counts and loading, labelled form controls.

### Epic 2: Shopping list (M)

Goal: turn chosen recipes into one grocery list.

- 2.1 "Add to list" on detail page with servings multiplier (browser storage).
- 2.2 `/list` page merging identical ingredient and unit lines, grouped by ingredient `category`.
- 2.3 Copy / print list. Unit conversion is out of scope (see open questions).

### Epic 3: Nutrition views (M)

Goal: use the nutrition data beyond a single number.

- 3.1 Macro breakdown visual on detail page (protein, carbs, fat per serving, labelled as estimate).
- 3.2 Compare two recipes side by side.
- 3.3 Protein-per-calorie sort and "high protein" quick filter on the list.
- 3.4 API: expose `proteinG`/`sugarG` sort keys if 3.3 needs them (needs a backend story with tests).

### Epic 6: Data quality and tooling (M)

- 6.1 Canonical ingredient field in dataset (see `docs/database.md` open questions), with a
  migration if needed.
- 6.2 `addedAt` per recipe so "newest" is meaningful.
- 6.3 Importer option to report or remove recipes missing from the file.
- 6.4 OpenAPI document and generated TypeScript types.

### Epic 7: Placeholders to real pages (L, not scheduled)

Webshop, workout videos, recipe-book shop. Needs product decisions and probably accounts and
payments; start with an analyst brief, not stories.

## Parking lot

Seasonal recipe collections, meal-prep plans tied to the 1000-lb page, localization (German).
