# SmoothieGin: Architecture

Owner: architect role ([`agents/architect.md`](agents/architect.md)). The database design, ER
diagram and open data questions are in [`database.md`](database.md); this document covers the rest
and links there instead of repeating it.

## 1. System overview

```mermaid
flowchart LR
    Browser["Browser (Angular SPA)"] -->|"/api/* (dev proxy to :8080)"| API["Spring Boot API"]
    API --> DB[("PostgreSQL 16\n(H2 in dev profile)")]
    Dataset["data/recipes.json"] -.->|"copied to classpath:seed at build"| API
    API -->|"startup sync (SHA-256)"| DB
    Validator["data/validate.mjs"] -.->|"author-time checks"| Dataset
```

Monorepo, no shared code between frontend and backend. The contract is the JSON API; TypeScript
types in `frontend/src/app/models/recipe.ts` mirror the Java DTO records in
`backend/.../dto`. Keep them in sync by hand when either changes.

## 2. Backend (`backend/`)

Spring Boot 3.3, Java 21, Maven wrapper, packages under `com.smoothiegin`:

| Package | Responsibility |
|---------|----------------|
| `controller` | HTTP only: parse and validate params, call a service, return DTOs. `400` via `ResponseStatusException` (problem details enabled) |
| `service` | Search criteria, `Specification`s, sorting, mapping to DTOs |
| `repository` | Spring Data JPA repositories and projections |
| `model` | JPA entities and enums with attribute converters |
| `dto` | Immutable records returned by the API. Entities are never serialized |
| `importer` | Dataset parser, validation, upsert-by-slug, startup sync (`smoothiegin.dataset.*` properties) |
| `config`, `support` | CORS, slug helper |

Key decisions:

- Sorting (open PR #8): `RecipeSort` builds `ORDER BY` through the JPA Criteria API. Codes:
  `protein` (default), `protein-asc`, `calories`, `calories-desc`, `prep-time`, `newest`, `name`.
  Every order is total (ties end in lower(name) and id) and nulls sort last via an explicit
  `CASE`, not `NULLS LAST`, so H2 and PostgreSQL agree. On `master` the sorts are `newest`
  (default), `prepTime`, `calories`, `name`.
- Schema is owned by Flyway; Hibernate only validates (`ddl-auto: validate`).
- Migrations are portable SQL so the `h2` profile runs the same ones.
- `open-in-view: false`; load what a DTO needs inside the service.
- The dataset is the content source of truth. The importer validates the whole file before
  writing and upserts in one transaction.
- Filter semantics: dietary flags and general tags must all match, health goals match any,
  include/exclude match ingredient names case-insensitively by substring.

API surface (details in the README): `GET /api/health`, `/api/recipes`, `/api/recipes/{slug}`,
`/api/tags`, `/api/ingredients`. Read-only today.

## 3. Frontend (`frontend/`)

Angular 22, standalone components, signals, SCSS, built with `@angular/build`, tested with Vitest.

| Folder | Contents |
|--------|----------|
| `pages/` | Routed screens: `home`, `recipes`, `recipe-detail`, `thousand`, `coming-soon` |
| `components/` | Reusable UI: `recipe-card`, `recipe-filters`, `logo` (brand mark and lockup, see `DESIGN.md` section 9) |
| `services/` | `recipe-api` (HTTP), `recipe-query` (URL/query model, pure functions), `recipe-format` (display helpers) |
| `models/` | API types |
| `layout/` | Header and footer |

Key decisions:

- Filter state is in the URL query params; the page derives a `query` signal from the route and
  fetches on change (`switchMap`, debounce for text search).
- Logic that can be pure lives in `services/*.ts` and is unit tested without TestBed.
- Dev server proxies `/api` to `localhost:8080` (`proxy.conf.json`); the API base comes from
  `src/environments/environment.ts`.
- Design: Calm Berry, specified in `DESIGN.md` at the repo root (arrives with open PR #5). Tokens
  are CSS variables in `src/styles.scss` (`--canvas`, `--surface`, `--ink`, `--berry`, `--sage-*`,
  radius and shadow tokens); fonts are Manrope (display) and Inter (body). Components use tokens
  only, never raw hex. Recipe cards use a single stretched link (`.stretched`) for the whole card.
  `recipe-format.ts` holds the macro helpers (`formatGrams`, `proteinMeter`, `macroSplit`).
- Sorting: `RecipeSort` in `recipe-query.ts` mirrors the backend codes; `protein` is the default and
  is omitted from the URL (open PR #8). The sort select is part of the filter bar.

Reference tags: dietary flags and health goals are seeded by migrations (V2; the four fitness
goals by V4 in open PR #7). Recipe content comes only from the dataset.

## 4. Data flow: adding or changing a recipe

1. Edit `data/recipes.json` (rules in `data/README.md`).
2. `node data/validate.mjs`.
3. `./mvnw test` (parser test and dataset seed test validate the same file).
4. Backend start detects a new checksum and upserts by slug. Recipes removed from the file
   are not deleted from the database.

## 5. Environments and operations

| Concern | Today | Gap / next |
|---------|-------|-----------|
| Local run | `docker compose up -d`, `./mvnw spring-boot:run`, `npm start` | |
| No Docker | `-Dspring-boot.run.profiles=h2` | |
| Config | `application.yml` with env overrides (`.env.example`) | Production profile and secrets handling undefined |
| CI | None | Epic 5 (story 5.1 is ready) |
| Deployment | None | Not planned in v1 |
| Observability | Spring defaults, `/api/health` | Actuator and structured logs if deployed |

## 6. Constraints and risks

- Free-text search uses `LIKE '%term%'`; revisit with `pg_trgm` or `tsvector` past tens of
  thousands of rows (see `database.md`).
- The importer never deletes recipes; a removed recipe lingers until manually deleted.
- DTO and TypeScript types are duplicated by hand. If drift becomes a problem, generate types
  from an OpenAPI document (candidate story under Epic 6).
- CORS is hard-coded to `http://localhost:4200`.
- Postgres API tests need Docker (Testcontainers) or `SMOOTHIEGIN_TEST_POSTGRES_URL`; without
  either they are skipped, so CI must provide Docker.
