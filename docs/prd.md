# SmoothieGin: Product Requirements (PRD)

Status: living document. Owner: PM role (see [`agents/pm.md`](agents/pm.md)). Reviewed against
`master` after the recipes-in-Postgres work (PR #3), plus the three open PRs below.

**Open PRs this document accounts for** (each item is marked "in open PR" until it merges; the
target state is what the product is after all three land, in any merge order):

| PR | What | Depends on |
|----|------|-----------|
| [#5](https://github.com/GinovskiIvan/smoothiegin/pull/5) | Calm "Berry" redesign, `DESIGN.md`, quiet protein/calorie badges, whole-card links | none |
| [#7](https://github.com/GinovskiIvan/smoothiegin/pull/7) | 51 fitness recipes (155 total), goals `muscle-gain`, `recovery`, `meal-replacement`, `cutting`, Flyway V4, stricter validator | none |
| [#8](https://github.com/GinovskiIvan/smoothiegin/pull/8) | `sort` parameter (protein default) and the sort select in the filter bar | built on top of #5's branch |

## 1. Vision and brief

**Fitness is a fundamental part of life.** SmoothieGin pairs kitchen fuel with strength culture:
protein-forward juices and smoothies for training and recovery, with protein and calories always in
view, in a calm, light look with a single bubble-berry accent (see `DESIGN.md`). Not a sugary juice
bar, not a generic gym app. Kitchen plus strength.

"Gin" is the brand name. There is no alcohol branding anywhere.

**Problem.** People who train want drinks that fit their goals (pre/post-workout, protein, energy,
low sugar) and their diet (vegan, nut-free, gluten-free), but recipe sites bury this under blog
text and generic wellness imagery.

**Solution.** A fast recipe site that leads with protein: the list is sorted by protein by default,
filters cover fitness goals (muscle gain, cutting, recovery, meal replacement, pre/post-workout) and
diets, and every recipe shows honest per-serving nutrition estimates. A 1000-lb club
explainer/calculator is the community hook.

## 2. Users

| Persona | Need | Success looks like |
|---------|------|--------------------|
| Lifter (primary) | A post-workout or muscle-gain drink with 25 g+ protein, without nuts, in 5 minutes | Opens `/recipes`, sees the highest-protein options first, finds the match in under 3 filter clicks and shares the URL |
| Health-curious cook | Ideas by goal (immunity, digestion, skin) with real ingredient lists | Browses, opens detail, makes the recipe |
| Maintainer / editor | Add or fix recipes safely | Edits `data/recipes.json`, validator and backend tests tell them what is wrong |

## 3. Scope

### Built today on `master` (v0 plus recipes-in-Postgres)

| Capability | Where | Notes |
|------------|-------|-------|
| Recipe dataset, 104 recipes (62 smoothies, 42 juices) | `data/recipes.json`, `data/validate.mjs` | Original wording, per-serving nutrition estimates, sources, no medical claims. Grows to 155 in open PR #7 |
| Normalized recipe schema in PostgreSQL via Flyway (V1 to V3) | `backend/.../db/migration`, `docs/database.md` | Ingredients, tags, sources shared across recipes |
| Startup dataset import with checksum sync and whole-file validation | `backend/.../importer` | Bad file aborts startup with every error listed |
| Recipe API: paged list with search, filters, sorting; detail by slug; tags; ingredients | `backend/.../controller` | See README API tables. `400` problem details on bad input. On master the default sort is `newest`; protein-first sorting is in open PR #8 |
| H2 profile for no-Docker development | `application-h2.yml` | Same migrations and import |
| Recipes page: URL-driven filters, filter bar, mobile filter sheet, empty and error states | `frontend/src/app/pages/recipes` | Filter state is shareable via query params |
| Recipe detail page (ingredients, steps, nutrition, tags, sources) | `frontend/src/app/pages/recipe-detail` | |
| 1000-lb club page with live calculator | `frontend/src/app/pages/thousand` | Pure client-side |
| Placeholder pages: shop, videos | `frontend/src/app/pages/coming-soon` | Not built, only nav entries |

### In open PRs (target state)

| Capability | PR | Notes |
|------------|----|-------|
| 51 fitness-focused protein smoothies and juices, 155 recipes total (108 smoothies, 47 juices, 71 `high-protein`) | #7 | Goals `muscle-gain`, `recovery`, `meal-replacement`, `cutting` via Flyway `V4__fitness_tags.sql`; validator enforces calories/protein/fibre per fitness tag |
| Sorting: `protein` (default), `protein-asc`, `calories`, `calories-desc`, `prep-time`, `newest`, `name`; "Sort by" select in the filter bar | #8 | Deterministic, ties end with name and id; recipes without nutrition sort last |
| Calm Berry design system, quiet protein and calorie badges on cards and detail, macro split bar, whole-card links, WCAG AA contrast | #5 | Documented in `DESIGN.md` |

### Built with story 8.1 (accounts)

| Capability | Where | Notes |
|------------|-------|-------|
| Sign-up, login, logout; JWT Bearer auth; BCrypt passwords | `/api/auth/*`, `/api/me`, Angular login/signup | Secret from `SMOOTHIEGIN_JWT_SECRET` |
| Profile: display name, daily protein and calorie goals | `/profile`, `PUT /api/me` | Estimates only; no medical claims |
| Server favorites: add, remove, list | `/favorites`, card/detail toggle, `/api/me/favorites` | Public recipe APIs stay unauthenticated |

### Out of scope for now

OAuth / social login, email verification, password reset, payments, a real webshop, workout video
hosting, admin UI for editorial recipes, native apps. Visual decisions live in `DESIGN.md`
(Calm Berry); this PRD does not restate them.

**Hard core (Epic 13).** The product differentiator is an owned meal-plan / macro optimisation
engine over the recipe catalogue: generate day or week drink plans that hit daily protein and
calorie targets under allergy/ingredient exclusions, with variety and optional budget as soft
goals. When soft goals cannot all be met, the solver returns the best feasible plan plus a
conflict report. Soft priority is fixed: protein → calories → variety → budget. Hard exclusions
are never violated. See story [13.1](stories/13.1-meal-plan-solver-core.md).

**On the social/training roadmap** (see §7 and [`epics.md`](epics.md)): accounts and profile goals
are story [8.1](stories/8.1-accounts-login.md); nutrition log (Epic 9), challenges (Epic 10),
follow graph and activity feed (Epic 11), community-submitted recipes and ratings (Epic 12).
Editorial `data/recipes.json` remains the catalogue source of truth; community recipes are a
separate surface.

## 4. Functional requirements (existing, for regression reference)

- FR-1 A visitor can list recipes, 12 per page. Target state (open PR #8): the default order is most
  protein first (`sort=protein`); the visitor can also sort by least protein, fewest or most calories,
  shortest prep, newest or name, with the choice kept in the URL as `sort` when it differs from the
  default. On `master` today the sorts are newest (default), prep time, calories and name.
- FR-2 A visitor can search free text; every word must appear in name, description, an ingredient or a tag.
- FR-3 A visitor can filter by type, dietary flags (all must match), health goals (any, including
  the fitness goals once #7 lands), tags, include/exclude ingredients, max prep minutes and calorie range.
- FR-4 The URL fully encodes the filters; reload and share reproduce the same view.
- FR-5 A visitor can open a recipe by slug and see ingredients with quantities, steps, nutrition and sources; unknown slug gives a not-found state.
- FR-6 Nutrition is always labelled as an estimate per serving. Protein and calories are visible on
  every recipe card and the detail page.
- FR-7 The 1000-lb page sums squat, bench and deadlift and states the remaining amount.

## 5. Non-functional requirements

- **Content safety**: no medical, diagnostic or disease-prevention claims in `healthNote`.
- **Data integrity**: the dataset is validated twice (Node script and Java importer); schema is
  versioned only through Flyway.
- **Performance**: list and detail API respond fast at hundreds of recipes (sequential scan is
  fine; see `docs/database.md` for the indexing trigger). Production frontend bundle stays under
  the budgets in `frontend/angular.json` (500 kB warning, 1 MB error).
- **Portability**: SQL runs on PostgreSQL 16 and H2 (PostgreSQL mode).
- **Accessibility target**: WCAG 2.2 AA. `DESIGN.md` records colour contrast and an axe-core pass
  for the redesign (open PR #5); Epic 4 covers keyboard, focus and screen-reader work beyond that.
- **Security**: no secrets in the repo, CORS limited to `http://localhost:4200` in dev, user input
  validated at the controller.

## 6. Success measures (v1)

- A new recipe can be added end to end (edit JSON, validate, import, see it filtered) in under 10 minutes.
- CI is green on every PR (Epic 5).
- Lighthouse accessibility score of 95 or more on `/recipes` and `/recipes/:slug` (Epic 4).
- A lifter reaches a 25 g+ protein recipe from `/recipes` without touching a filter (protein default sort).

## 7. Roadmap

Epics and their stories are in [`epics.md`](epics.md).

**Near-term (catalogue polish).** Epic 5 (CI) first because it protects everything else, then
Epic 1 (favorites), Epic 4 (accessibility follow-ups), Epic 2 (shopping list), Epic 3 (remaining
nutrition views), Epic 6 (data quality).

**Social and training (after accounts).** Dependency order:

| Order | Epic | Outcome |
|-------|------|---------|
| 0 | Epic 8 — Accounts and identity | JWT auth, profile with daily protein/calorie goals, server favorites ([8.1](stories/8.1-accounts-login.md), in review; assumed present before 9–12) |
| 1 | Epic 9 — Training and nutrition log | Daily log, progress vs goals, log catalogue recipe as post-workout shake |
| 2 | Epic 10 — Challenges | Protein streaks, weekly challenges, 1000-lb progress, badges, leaderboard |
| 3 | Epic 11 — Follow graph and activity feed | Follows, posts (optional photo/macros), likes, comments, basic moderation |
| 4 | Epic 12 — Community recipes and ratings | Member drafts, macro estimates, publish, 1–5 ratings |
| — | Epic 13 — Meal-plan solver (hard core) | Generate day/week plans hitting macros under exclusions; conflict report on soft misses ([13.1](stories/13.1-meal-plan-solver-core.md)) |

Architecture and data/API sketches for 8–12 live in [`architecture.md`](architecture.md#7-social-and-training-roadmap-sketch);
the meal-plan solver is in [`architecture.md`](architecture.md#8-meal-plan-solver).
Stories are sized for one PR each under `docs/stories/`.

## 8. Open questions

Carried over from `docs/database.md`: canonical ingredients, per-recipe publish dates, titled
sources. Favorites now sync server-side for signed-in users (story 8.1); browser-only draft 1.1 is
superseded for that path. Nutrition goals are personal daily targets on the profile (Epic 8 / 8.1),
used by the nutrition log and protein streaks—not medical advice. Still open: password reset /
email verification timing, whether goals should drive list filters later, community recipe photo
storage (URL vs upload), lift units for 1000-lb challenges (kg vs lb), and whether the home feed
includes the author's own posts.
