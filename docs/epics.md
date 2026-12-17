# Epics and backlog

Owner: PM role. Each epic is sliced into stories under [`stories/`](stories/) using
[`stories/_template.md`](stories/_template.md) when it is picked up. Story ids are `<epic>.<n>`.
Order of picking is in [`prd.md`](prd.md#7-roadmap). Visual design is owned by `DESIGN.md` (Calm
Berry, open PR #5) and is intentionally not an epic here.

## Done

| Epic | Summary | Delivered in |
|------|---------|--------------|
| E0.1 Recipe site v0 | List, search, detail pages, 1000-lb page | PR #1 |
| E0.2 Recipe dataset | 104 recipes plus `validate.mjs` | PR #2 |
| E0.3 Recipes in Postgres | Normalized schema, importer, filter API, URL-driven filter UI | PR #3 |

## In open PRs (done when merged)

| Epic | Summary | PR |
|------|---------|----|
| E0.4 Calm Berry redesign | Design system, `DESIGN.md`, quiet protein/calorie badges, whole-card links | [#5](https://github.com/GinovskiIvan/smoothiegin/pull/5) |
| E0.5 Fitness recipes | 51 protein recipes (155 total), goals `muscle-gain`, `recovery`, `meal-replacement`, `cutting`, Flyway V4, validator fitness rules | [#7](https://github.com/GinovskiIvan/smoothiegin/pull/7) |
| Stories 3.3 and 3.4 (Epic 3) | Protein-first sorting: UI select and API `sort` parameter | [#8](https://github.com/GinovskiIvan/smoothiegin/pull/8) |

## Backlog

Sizes: S (one sitting), M (a few stories), L (needs design first).

### Epic 5: Continuous integration (S, do first)

Goal: every PR proves the repo is healthy.

- 5.1 GitHub Actions workflow: `node data/validate.mjs`, `./mvnw test` (with Docker available so
  Postgres tests run), `npm ci`, `npm test`, `npm run build`.
- 5.2 Dependency caching (Maven, npm) and a required status check on `master`.
- 5.3 Prettier check on changed files; optional lint step.

### Epic 1: Recipe favorites (M)

Goal: a lifter can save recipes and come back to them. Browser-only first; server sync after Epic 8.

- 1.1 Favorite toggle on card and detail, stored in `localStorage`, signal-based service with unit tests.
- 1.2 `/favorites` page listing saved recipes (fetch by slug, handle recipes that no longer exist).
- 1.3 Sync favorites server-side once Epic 8 accounts land (unblocked by Epic 8; story owned with accounts work).

### Epic 4: Accessibility (M)

Goal: WCAG 2.2 AA on recipes and detail pages.

- 4.1 Re-audit with axe/Lighthouse after the redesign lands (`DESIGN.md` records an initial axe pass) and record findings in `docs/`.
- 4.2 Keyboard and focus: filter bar, mobile filter sheet (focus trap, Escape, return focus), skip link.
- 4.3 Verify contrast, focus rings and `prefers-reduced-motion` for any new component against the `DESIGN.md` tokens (the base palette already meets AA).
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
- 3.3 **Done in open PR #8.** Protein-first list: "Sort by" select in the filter bar, default "Most
  protein", sort kept in the URL only when not the default.
- 3.4 **Done in open PR #8.** API `sort` parameter: `protein` (default), `protein-asc`, `calories`,
  `calories-desc`, `prep-time`, `newest`, `name`, deterministic with nulls last.
- 3.5 Optional follow-up: protein-per-calorie ordering and a "high protein" quick filter chip.

### Epic 6: Data quality and tooling (M)

- 6.1 Canonical ingredient field in dataset (see `docs/database.md` open questions), with a
  migration if needed.
- 6.2 `addedAt` per recipe so "newest" is meaningful.
- 6.5 Fitness data follow-ups: more `cutting` and `recovery` recipes, a per-tag report from `validate.mjs`.
- 6.3 Importer option to report or remove recipes missing from the file.
- 6.4 OpenAPI document and generated TypeScript types.

### Epic 7: Placeholders to real pages (L, not scheduled)

Webshop, workout videos, recipe-book shop. Needs product decisions and probably accounts and
payments; start with an analyst brief, not stories.

### Design follow-ups (S)

- 0.6 Calmer homepage: brand-led hero, fewer competing sections — see
  [`stories/0.6-calmer-homepage.md`](stories/0.6-calmer-homepage.md).

## Social and training roadmap (dependency order)

These epics assume **Epic 8 (accounts)** exists. Build 9 → 10 for training loops; 11 can proceed in
parallel after Epic 8; 12 can proceed after Epic 8 and benefits from 11.4 if public submissions
need reporting.

### Epic 8: Accounts and identity (M, prerequisite)

Goal: a lifter can register, sign in (JWT), maintain a profile with daily protein and calorie
targets, and sync favorites.

- [8.1](stories/8.1-accounts-login.md) Sign-up, login, logout, profile goals, server favorites
  (**review** on the accounts PR)
- Authn/authz for `/api/me/**`, public display name/handle, optional moderator role for Epic 11.4.
- Profile goals are personal planning aids, not medical advice.

### Epic 9: Training and nutrition log (M)

Goal: daily protein and calorie progress against profile goals, including logging a catalogue
recipe as a post-workout shake.

- [9.1](stories/9.1-nutrition-log-schema-api.md) Nutrition log schema and day-entry API
- [9.2](stories/9.2-daily-nutrition-progress-api.md) Daily progress against goals API
- [9.3](stories/9.3-nutrition-log-page.md) `/log` page with meters and free-form entries
- [9.4](stories/9.4-log-recipe-as-shake.md) Log catalogue recipe as post-workout shake from detail

### Epic 10: Challenges (M)

Goal: join challenges, log progress, earn badges and appear on a leaderboard (protein streaks,
weekly goals, 1000-lb club).

- [10.1](stories/10.1-challenges-schema-join-api.md) Catalogue, schema, join/leave API
- [10.2](stories/10.2-challenge-progress-logging.md) Progress for streak, weekly and 1000-lb types
- [10.3](stories/10.3-badges-and-leaderboard-api.md) Badges and paginated leaderboard
- [10.4](stories/10.4-challenges-ui.md) Challenges UI

### Epic 11: Follow graph and activity feed (L)

Goal: follow members; posts with optional photo and macros; likes, comments, pagination; basic
moderation (report/hide).

- [11.1](stories/11.1-follow-graph-api.md) Follow graph API
- [11.2](stories/11.2-activity-posts-feed-api.md) Posts and home feed API
- [11.3](stories/11.3-post-likes-and-comments.md) Likes and comments API
- [11.4](stories/11.4-basic-feed-moderation.md) Report and hide moderation API
- [11.5](stories/11.5-feed-and-follow-ui.md) Feed and follow UI

### Epic 12: Community recipes and ratings (M)

Goal: user-submitted recipes with macro estimates, publish to a public community list, and
1–5 ratings. Editorial `data/recipes.json` stays the catalogue source of truth.

- [12.1](stories/12.1-community-recipe-drafts-macros.md) Drafts and macro calculation API
- [12.2](stories/12.2-publish-community-recipes.md) Publish and public community list/detail
- [12.3](stories/12.3-community-recipe-ratings.md) Ratings API
- [12.4](stories/12.4-community-recipes-ui.md) Submit, browse and rate UI

### Epic 13: Meal-plan / macro optimisation engine (M, hard core)

Goal: generate day/week drink plans over the editorial catalogue that hit daily protein and
calorie targets under allergy/ingredient exclusions, with variety and optional budget as soft
goals. This is SmoothieGin’s owned solver—not CRUD around recipes.

**Hard constraints** (never violated): excluded ingredient substrings. **Soft priority** when
infeasible: protein → calories → variety → budget; return best feasible plan + conflict report.

- [13.1](stories/13.1-meal-plan-solver-core.md) Deterministic solver, `POST /api/meal-plans/generate`,
  unit tests (hard exclusions, golden soft conflict, real macros), thin generate UI (**review**)

## Parking lot

Seasonal recipe collections, meal-prep plans tied to the 1000-lb page, localization (German).
