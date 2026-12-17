<img src="frontend/public/logo-mark.svg" alt="Smoothiegin logo" width="72" height="72">

# SmoothieGin

**Fitness is a fundamental part of life.** SmoothieGin pairs kitchen fuel with strength culture — protein-forward juices and smoothies for training and recovery, in a calm, light look with a single bubble-berry accent. Protein and calories are always in view. Not a sugary juice bar. Not a generic gym app. The look is documented in [DESIGN.md](DESIGN.md).

> **Gin** is the brand name. There is no alcohol branding.

A local monorepo with an Angular frontend and a Spring Boot + PostgreSQL API.

In scope today:

1. **Juice and smoothie recipes**: 155 recipes in Postgres, including a protein and fitness collection, with search, filters (type, dietary
   flags, health goals, include/exclude ingredients, prep time, calories), sorting, pagination and
   detail pages
2. 1000-pound club explainer + live calculator
3. **Accounts**: sign-up / login (JWT), profile with daily protein and calorie goals, and
   server-saved favorite recipes

Placeholder nav only (not built yet): webshop, workout videos, recipe-book shop.

Repo target: [ginovskiivan/smoothiegin](https://github.com/ginovskiivan/smoothiegin)

---

## Prerequisites

| Tool | Version | Needed for |
|------|---------|------------|
| **Node.js** | **22.22.3 or newer** within 22.x, 24.15.0+ within 24.x, or 26+ (Angular 22's supported ranges; Node 23 and 25 do not work) | frontend |
| npm | 10+ (ships with Node) | frontend |
| **Java** | 21 | backend (Maven comes via `./mvnw`) |
| Docker + Docker Compose | any recent | PostgreSQL (optional: see the H2 option) |

Check with `node -v`, `java -version`, `docker compose version`.

---

## Quick start

Three terminals, from the repo root.

**1. Database** (PostgreSQL 16 on port 5432):

```bash
docker compose up -d
docker compose ps        # wait until "healthy"
```

**2. API** (port 8080). Flyway creates the schema, then the app imports `data/recipes.json`:

```bash
cd backend
./mvnw spring-boot:run
```

Look for `Imported recipe dataset ... 155 created` in the log. Later starts print `Skipping ...
unchanged` until `data/recipes.json` changes.

**3. Frontend** (port 4200, proxies `/api` to 8080):

```bash
cd frontend
npm install
npm start
```

Open [http://localhost:4200/recipes](http://localhost:4200/recipes).

### No Docker? Use the H2 profile

Swap step 1 and 2 for an in-memory database that runs the same migrations and import:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Data is re-imported on every start. The H2 console is at
[http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL
`jdbc:h2:mem:smoothiegin`, user `sa`, empty password).

---

## Tests and builds

```bash
cd backend && ./mvnw test        # API filters on H2 (+ Postgres, see below), importer, dataset validation
cd frontend && npm test          # filter/URL logic, formatting, recipes page (Vitest)
cd frontend && npm run build     # production build into frontend/dist/
node data/validate.mjs           # dataset author checks (see data/README.md)
```

The API filter suite also runs on real PostgreSQL, through Testcontainers when Docker is
available. Without Docker those tests are skipped. To run them against an existing server instead,
point them at a **throwaway** database; it gets migrated and its recipes are deleted:

```bash
SMOOTHIEGIN_TEST_POSTGRES_URL=jdbc:postgresql://localhost:5432/smoothiegin_test ./mvnw test
# optional: SMOOTHIEGIN_TEST_POSTGRES_USER / SMOOTHIEGIN_TEST_POSTGRES_PASSWORD (default smoothiegin)
```

---

## Contributing and AI agents

Conventions, commands and the definition of done are in [`AGENTS.md`](AGENTS.md). Product and design
docs (PRD, architecture, epics, stories, role personas, workflow) are in [`docs/`](docs/);
Cursor rules and project skills are in `.cursor/`.

---

## Recipe data

- `data/recipes.json` is the content source (format: `data/README.md`). Edit it and restart the
  backend; the startup sync re-imports when the file's checksum changes. Recipes are upserted by
  slug.
- Schema, ER diagram and design notes: [`docs/database.md`](docs/database.md).
- A file with any validation error is rejected as a whole, with every problem listed by path, and
  the backend refuses to start. Fix the file and restart.
- To import another file once: see "Loading data" in `docs/database.md`.

---

## API

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/health` | `{"status":"ok","brand":"SmoothieGin"}` |
| `GET` | `/api/recipes` | Paged, filtered recipe summaries (below) |
| `GET` | `/api/recipes/{slug}` | Full recipe: ingredients, steps, nutrition, tags, sources (`404` if unknown) |
| `GET` | `/api/tags?kind=` | Tags with recipe counts; `kind` = `dietary`, `health_goal` or `general` |
| `GET` | `/api/ingredients` | Ingredients in use, most used first (for autocomplete) |
| `POST` | `/api/meal-plans/generate` | Generate a day/week drink plan from macro targets, exclusions, optional budget (Epic 13) |
| `POST` | `/api/auth/signup` | Create account `{ email, password, displayName }` → `{ token, user }` |
| `POST` | `/api/auth/login` | Log in `{ email, password }` → `{ token, user }` (`401` on bad credentials) |
| `GET` | `/api/me` | Current profile (Bearer JWT required) |
| `PUT` | `/api/me` | Update `{ displayName, dailyProteinGoal, dailyCalorieGoal }` |
| `GET` | `/api/me/favorites` | Saved recipe summaries for the current user |
| `POST` | `/api/me/favorites/{slug}` | Add a favorite (`204`, idempotent; `404` if recipe missing) |
| `DELETE` | `/api/me/favorites/{slug}` | Remove a favorite (`204`; `404` if not favorited) |

Auth is **stateless JWT** (`Authorization: Bearer …`). Set `SMOOTHIEGIN_JWT_SECRET` (min 32
characters) outside local defaults — see `.env.example`. Passwords are BCrypt-hashed. Public
recipe/tag/ingredient endpoints stay open without a token.

`GET /api/recipes` query parameters. Lists accept repeats (`dietary=vegan&dietary=nut-free`) or
commas (`dietary=vegan,nut-free`):

| Parameter | Example | Meaning |
|-----------|---------|---------|
| `q` | `ginger turmeric` | Every word must appear in the name, description, an ingredient or a tag |
| `type` | `juice`, `smoothie`, `all` | Drink type |
| `dietary` | `vegan,nut-free` | All must match: `vegan`, `dairy-free`, `gluten-free`, `nut-free`, `low-sugar`, `no-added-sugar`, `high-protein` |
| `goal` | `energy,immunity` | Any may match: `energy`, `immunity`, `digestion`, `skin`, `heart-health`, `hydration`, `anti-inflammatory`, `pre-workout`, `post-workout`, `weight-management`, `muscle-gain`, `recovery`, `meal-replacement`, `cutting` |
| `tag` | `breakfast` | All must match: `green`, `fruit`, `antioxidant`, `protein`, `breakfast`, `seasonal` |
| `include` | `banana,spinach` | Every ingredient must be present (case-insensitive name match) |
| `exclude` | `yogurt` | No listed ingredient may be present |
| `maxPrepMinutes` | `10` | Prep time ≤ value |
| `minCalories`, `maxCalories` | `150`, `300` | Calories per serving, inclusive |
| `sort` | `protein` (default), `calories`, `calories-desc`, `prep-time`, `newest`, `name` | Order of the list, see below. Unknown values return `400` |
| `page`, `size` | `1`, `12` | 1-based page; size 1–60 |

Sort orders (every one is deterministic, ties fall through to the next key and end with name and id):

| `sort` | Order |
|--------|-------|
| `protein` (default) | Most protein first, then fewest calories, then name |
| `calories` | Fewest calories first, then most protein, then name |
| `calories-desc` | Most calories first, then most protein, then name |
| `prep-time` | Shortest prep first, then most protein, then name |
| `newest` | Most recently added first |
| `name` | A to Z |

Recipes with no nutrition data (or no protein figure) sort after the rest for the nutrition orders.
Without a `sort` parameter the list is ordered by protein, highest first. `sort` is case-insensitive
and ignores hyphens and underscores, so the former `prepTime` still works.

Invalid values return `400` with a [problem detail](https://www.rfc-editor.org/rfc/rfc9457) body.
CORS is enabled for `http://localhost:4200`.

```bash
curl "localhost:8080/api/recipes?type=smoothie&dietary=vegan&goal=energy&exclude=banana&sort=calories"
```

---

## Frontend routes

| Route | Page |
|-------|------|
| `/` | Home — brand + drink-led hero |
| `/recipes` | Recipe list. All filter state is in the URL, e.g. `/recipes?dietary=vegan&goal=energy&maxPrepMinutes=5&sort=calories` |
| `/recipes/:slug` | Recipe detail (ingredients, steps, nutrition, tags, sources) |
| `/thousand` | 1000-lb club guide + calculator |
| `/login`, `/signup` | Account forms |
| `/profile` | Display name and daily protein/calorie goals (signed-in) |
| `/favorites` | Server-saved favorite recipes (signed-in) |
| `/shop` | Coming soon |
| `/videos` | Coming soon |

On desktop the filters sit in a bar across the top: search, an All/Juices/Smoothies switch,
Dietary and Health goal dropdowns with checkboxes, and a "More filters" popover (ingredients,
prep time, calories). A "Sort by" select sits in the bar and defaults to "Most protein"; it is kept in
the URL as `sort` only when it differs from the default, and "Clear all" resets it without counting it
as a filter. On phones the bar is a search row plus a "Filters" button that opens a full-screen sheet
with the sort select, type, dietary, goals and the rest. Active filters show as removable chips
under the bar. Cards are three per row on desktop, two on tablet and one on phones. When nothing
matches, the page lists your active filters and how many recipes removing each one would bring back.

---

## Database settings

Dev defaults (local only; do not use in production). Override them with `.env` (copy
`.env.example`) or environment variables.

| Setting  | Value        |
|----------|--------------|
| Host     | `localhost`  |
| Port     | **5432**     |
| User     | `smoothiegin`|
| Password | `smoothiegin`|
| Database | `smoothiegin`|

If you ran the earlier v0 skeleton, its old migrations conflict with the new schema (Flyway reports
a checksum mismatch). Reset once with `docker compose down -v && docker compose up -d`.

---

## Project layout

```
smoothiegin/
  docker-compose.yml   Postgres 16 (service: db)
  .env.example         POSTGRES_* + Spring datasource + dataset overrides
  data/                recipes.json (content), README.md (format), validate.mjs
  docs/database.md     schema, ER diagram, design decisions
  backend/             Spring Boot 3.3, Java 21, JPA, Flyway, Maven
  frontend/            Angular 22 (standalone, zoneless), SCSS, Vitest
  README.md
```

---

## Next

- Webshop
- Workout videos
- Recipe-book shop

---

## License

MIT, see [LICENSE](LICENSE).
