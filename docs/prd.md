# SmoothieGin: Product Requirements (PRD)

Status: living document. Owner: PM role (see [`agents/pm.md`](agents/pm.md)). Last reviewed against
the code on `master` after the recipes-in-Postgres work (PR #3).

## 1. Vision and brief

**Fitness is a fundamental part of life.** SmoothieGin pairs kitchen fuel with strength culture:
dark, athletic, high-energy nutrition. Not a pastel juice bar, not a generic gym app.
Kitchen plus strength.

"Gin" is the brand name. There is no alcohol branding anywhere.

**Problem.** People who train want drinks that fit their goals (pre/post-workout, protein, energy,
low sugar) and their diet (vegan, nut-free, gluten-free), but recipe sites bury this under blog
text and generic wellness imagery.

**Solution.** A fast recipe site with strong filtering, honest per-serving nutrition estimates and a
strength-culture identity, plus a 1000-lb club explainer/calculator as a community hook.

## 2. Users

| Persona | Need | Success looks like |
|---------|------|--------------------|
| Lifter (primary) | A post-workout, high-protein drink without nuts, in 5 minutes | Finds it in under 3 filter clicks and shares the URL |
| Health-curious cook | Ideas by goal (immunity, digestion, skin) with real ingredient lists | Browses, opens detail, makes the recipe |
| Maintainer / editor | Add or fix recipes safely | Edits `data/recipes.json`, validator and backend tests tell them what is wrong |

## 3. Scope

### Built today (v0 plus recipes-in-Postgres)

| Capability | Where | Notes |
|------------|-------|-------|
| Recipe dataset, 104 recipes (62 smoothies, 42 juices) | `data/recipes.json`, `data/validate.mjs` | Original wording, per-serving nutrition estimates, sources, no medical claims |
| Normalized recipe schema in PostgreSQL via Flyway (V1 to V3) | `backend/.../db/migration`, `docs/database.md` | Ingredients, tags, sources shared across recipes |
| Startup dataset import with checksum sync and whole-file validation | `backend/.../importer` | Bad file aborts startup with every error listed |
| Recipe API: paged list with search, filters, sorting; detail by slug; tags; ingredients | `backend/.../controller` | See README API tables. `400` problem details on bad input |
| H2 profile for no-Docker development | `application-h2.yml` | Same migrations and import |
| Recipes page: URL-driven filters, filter bar, mobile filter sheet, empty and error states | `frontend/src/app/pages/recipes` | Filter state is shareable via query params |
| Recipe detail page (ingredients, steps, nutrition, tags, sources) | `frontend/src/app/pages/recipe-detail` | |
| 1000-lb club page with live calculator | `frontend/src/app/pages/thousand` | Pure client-side |
| Placeholder pages: shop, videos | `frontend/src/app/pages/coming-soon` | Not built, only nav entries |

### Out of scope for now

User accounts, payments, a real webshop, workout video hosting, admin UI for recipes, user-submitted
recipes, native apps. A visual redesign is in progress separately in another open PR; this PRD does
not specify visual changes.

## 4. Functional requirements (existing, for regression reference)

- FR-1 A visitor can list recipes, 12 per page, sorted newest, prep time, calories or name.
- FR-2 A visitor can search free text; every word must appear in name, description, an ingredient or a tag.
- FR-3 A visitor can filter by type, dietary flags (all must match), health goals (any), tags,
  include/exclude ingredients, max prep minutes and calorie range.
- FR-4 The URL fully encodes the filters; reload and share reproduce the same view.
- FR-5 A visitor can open a recipe by slug and see ingredients with quantities, steps, nutrition and sources; unknown slug gives a not-found state.
- FR-6 Nutrition is always labelled as an estimate per serving.
- FR-7 The 1000-lb page sums squat, bench and deadlift and states the remaining amount.

## 5. Non-functional requirements

- **Content safety**: no medical, diagnostic or disease-prevention claims in `healthNote`.
- **Data integrity**: the dataset is validated twice (Node script and Java importer); schema is
  versioned only through Flyway.
- **Performance**: list and detail API respond fast at hundreds of recipes (sequential scan is
  fine; see `docs/database.md` for the indexing trigger). Production frontend bundle stays under
  the budgets in `frontend/angular.json` (500 kB warning, 1 MB error).
- **Portability**: SQL runs on PostgreSQL 16 and H2 (PostgreSQL mode).
- **Accessibility target**: WCAG 2.2 AA (see Epic 4; not yet audited).
- **Security**: no secrets in the repo, CORS limited to `http://localhost:4200` in dev, user input
  validated at the controller.

## 6. Success measures (v1)

- A new recipe can be added end to end (edit JSON, validate, import, see it filtered) in under 10 minutes.
- CI is green on every PR (Epic 5).
- Lighthouse accessibility score of 95 or more on `/recipes` and `/recipes/:slug` (Epic 4).

## 7. Roadmap

Epics and their stories are in [`epics.md`](epics.md). Proposed order: Epic 5 (CI) first because it
protects everything else, then Epic 1 (favorites), Epic 4 (accessibility), Epic 2 (shopping list),
Epic 3 (nutrition views), Epic 6 (data quality).

## 8. Open questions

Carried over from `docs/database.md`: canonical ingredients, per-recipe publish dates, titled
sources. Product questions: should favorites sync across devices (needs accounts) or stay in the
browser? Are nutrition goals personal targets or just a comparison aid?
