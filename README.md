# SmoothieGin

**Fitness is a fundamental part of life.** SmoothieGin pairs kitchen fuel with strength culture — dark, athletic, high-energy nutrition. Not a pastel juice bar. Not a generic gym app. Kitchen + strength.

> **Gin** is the brand name. There is no alcohol branding.

This is **v0**: a local monorepo with an Angular frontend and a Spring Boot + PostgreSQL API.

In scope today:

1. Healthy **juice and smoothie recipes** (12 seeded recipes, search + filter, detail pages) — **frontend only, no backend needed**
2. 1000-pound club explainer + live calculator

Placeholder nav only (not built yet): webshop, workout videos, recipe-book shop.

Repo target: [ginovskiivan/smoothiegin](https://github.com/ginovskiivan/smoothiegin)

---

## Quick start (recipes site only)

Needs only Node.js 22+ and npm — no Docker, Java, or database.

```bash
cd frontend
npm install
npm start          # http://localhost:4200
```

Other frontend commands:

```bash
npm test           # unit tests (Vitest via ng test)
npm run build      # production build into frontend/dist/ (also a build check)
```

The recipes live in `frontend/src/app/data/recipes.ts` (name, type, description, main
ingredients, prep time, ingredients with quantities, steps, per-serving nutrition, health
note). Add a recipe by appending an object there; the list, search, filters and detail page
pick it up automatically. Filters are stored in the URL (`/recipes?q=ginger&type=juice`).

> The Spring Boot API and Postgres below still exist from the earlier skeleton, but the
> recipe pages no longer call them. They are only needed if you want to work on the backend.

---

## Prerequisites

- **Docker** + Docker Compose (PostgreSQL 16)
- **Node.js** 22+ (and npm)
- **Java 21**
- **Maven 3.9+** (or use the included `./mvnw` wrapper in `backend/`)

---

## Database (PostgreSQL)

Dev defaults (local only — do not use in production):

| Setting  | Value        |
|----------|--------------|
| Host     | `localhost`  |
| Port     | **5432**     |
| User     | `smoothiegin`|
| Password | `smoothiegin`|
| Database | `smoothiegin`|

```bash
# from repo root
docker compose up -d

# wait until healthy
docker compose ps
# or: docker inspect --format='{{.State.Health.Status}}' smoothiegin-db
```

Copy `.env.example` to `.env` if you want to override datasource vars locally (`.env` is gitignored).

Schema and seed data are applied automatically by **Flyway** on Spring Boot startup (`V1__create_recipes.sql`, `V2__seed_recipes.sql`).

---

## Run the backend

```bash
# ensure Postgres is up and healthy first
cd backend
./mvnw spring-boot:run
# or: mvn spring-boot:run
```

- Default port: **8080**
- Health: [http://localhost:8080/api/health](http://localhost:8080/api/health)
- Recipes: [http://localhost:8080/api/recipes](http://localhost:8080/api/recipes)

Datasource (defaults in `backend/src/main/resources/application.yml`):

```
jdbc:postgresql://localhost:5432/smoothiegin
username / password: smoothiegin / smoothiegin
```

---

## Run the frontend (details)

```bash
cd frontend
npm install
npm start
# equivalent: npx ng serve --proxy-config proxy.conf.json
```

- Default port: **4200** → [http://localhost:4200](http://localhost:4200)
- Dev proxy: `/api` → `http://localhost:8080` (not used by the recipe pages)

Typical local flow:

```bash
docker compose up -d          # Postgres on :5432
cd backend && ./mvnw spring-boot:run   # API on :8080 (Flyway migrates + seeds)
cd frontend && npm start      # UI on :4200
```

---

## v0 API endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/health` | `{"status":"ok","brand":"SmoothieGin"}` |
| `GET` | `/api/recipes` | List of smoothie recipes (from Postgres) |
| `GET` | `/api/recipes/{id}` | Single recipe (`404` if missing) |

CORS is enabled for `http://localhost:4200`.

---

## v0 frontend routes

| Route | Page |
|-------|------|
| `/` | Home — brand + pillars |
| `/recipes` | Recipe list with search + juice/smoothie filter (`?q=`, `?type=`) |
| `/recipes/:slug` | Recipe detail (ingredients, steps, nutrition, health note) |
| `/thousand` | 1000-lb club guide + calculator |
| `/shop` | Coming soon |
| `/videos` | Coming soon |

---

## Project layout

```
smoothiegin/
  docker-compose.yml   Postgres 16 (service: db)
  .env.example         POSTGRES_* + Spring datasource docs
  backend/             Spring Boot 3.x, Java 21, JPA, Flyway, Maven
  frontend/            Angular (standalone), SCSS
  README.md
```

---

## Next (after v0)

- Webshop
- Workout videos
- Recipe-book shop

---

## Zip / fresh clone notes

If you received `smoothiegin-v0-postgres.zip`, extract it, then:

1. `docker compose up -d` and wait for healthy
2. `./mvnw spring-boot:run` in `backend/`
3. `npm install` + `npm start` in `frontend/`

`node_modules`, `target/`, `.angular/`, and `dist/` are not packaged.
