# SmoothieGin

**Fitness is a fundamental part of life.** SmoothieGin pairs kitchen fuel with strength culture — dark, athletic, high-energy nutrition. Not a pastel juice bar. Not a generic gym app. Kitchen + strength.

> **Gin** is the brand name. There is no alcohol branding.

This is **v0**: a local monorepo with an Angular frontend and a Spring Boot API. In scope today:

1. At-home smoothie recipes (REST + UI)
2. 1000-pound club explainer + live calculator

Placeholder nav only (not built yet): webshop, workout videos, recipe-book shop.

Repo target: [ginovskiivan/smoothiegin](https://github.com/ginovskiivan/smoothiegin)

---

## Prerequisites

- **Node.js** 22+ (and npm)
- **Java 21**
- **Maven 3.9+** (or use the included `./mvnw` wrapper in `backend/`)

---

## Run the backend

```bash
cd backend
./mvnw spring-boot:run
# or: mvn spring-boot:run
```

- Default port: **8080**
- Health: [http://localhost:8080/api/health](http://localhost:8080/api/health)

---

## Run the frontend

```bash
cd frontend
npm install
npm start
# equivalent: npx ng serve --proxy-config proxy.conf.json
```

- Default port: **4200** → [http://localhost:4200](http://localhost:4200)
- Dev proxy: `/api` → `http://localhost:8080`

Open the UI only after the backend is up if you want recipes to load.

---

## v0 API endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/health` | `{"status":"ok","brand":"SmoothieGin"}` |
| `GET` | `/api/recipes` | List of seeded smoothie recipes |
| `GET` | `/api/recipes/{id}` | Single recipe (`404` if missing) |

CORS is enabled for `http://localhost:4200`.

---

## v0 frontend routes

| Route | Page |
|-------|------|
| `/` | Home — brand + pillars |
| `/recipes` | Recipe list (from API) |
| `/recipes/:id` | Recipe detail |
| `/thousand` | 1000-lb club guide + calculator |
| `/shop` | Coming soon |
| `/videos` | Coming soon |

---

## Project layout

```
smoothiegin/
  backend/     Spring Boot 3.x, Java 21, Maven
  frontend/    Angular (standalone), SCSS
  README.md
```

---

## Next (after v0)

- Webshop
- Workout videos
- Recipe-book shop

---

## Zip / fresh clone notes

If you received `smoothiegin-v0.zip`, extract it, then run `npm install` in `frontend/` and use `./mvnw` (or `mvn`) in `backend/`. `node_modules` and `target/` are not packaged.
