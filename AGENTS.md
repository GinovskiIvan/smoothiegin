# AGENTS.md

Guidance for AI coding agents (and humans) working in SmoothieGin. Keep changes small, tested and
consistent with the code around them. Project context lives in `docs/`; this file is the quick
reference.

## What this is

SmoothieGin pairs kitchen fuel with strength culture: protein-forward juices and smoothies for
training and recovery (protein and calories always in view), plus a 1000-lb club explainer and
calculator. The look is calm and light ("Berry", see `DESIGN.md`). "Gin" is only the brand name;
there is no alcohol branding. Product: [`docs/prd.md`](docs/prd.md). Architecture:
[`docs/architecture.md`](docs/architecture.md).

**In-flight PRs.** Some of the state below lands through open PRs: #5 (Berry redesign, adds
`DESIGN.md`), #7 (51 fitness recipes, 155 total, goals `muscle-gain`/`recovery`/`meal-replacement`/`cutting`,
Flyway V4, stricter validator) and #8 (protein-first `sort` parameter and sort select; built on top of #5).
This file describes the target state after they merge. Check `git log origin/master` and
`ls backend/src/main/resources/db/migration` before relying on a number or file that one of them adds.

| Area | Path | Stack |
|------|------|-------|
| Frontend | `frontend/` | Angular 22 (standalone components, signals), SCSS, Vitest, Prettier |
| Backend | `backend/` | Spring Boot 3.3, Java 21, JPA (Hibernate `ddl-auto: validate`), Flyway, Maven wrapper |
| Database | `docker-compose.yml` | PostgreSQL 16 (H2 profile for no-Docker dev) |
| Dataset | `data/` | `recipes.json` (content source of truth: 104 recipes on master, 155 with PR #7) + `validate.mjs` |
| Docs | `docs/` | PRD, architecture, epics, stories, role personas, database design |

Package root: `com.smoothiegin` (`controller`, `service`, `repository`, `model`, `dto`, `importer`,
`config`, `support`). The backend imports `data/recipes.json` on startup (checksum-based sync).

## Commands

Prerequisites: Node 22.22.3+ (22.x), 24.15+ or 26+; Java 21; Docker only for Postgres.

```bash
# Dataset (repo root, no dependencies)
node data/validate.mjs

# Database + backend
docker compose up -d                       # Postgres on :5432, wait for "healthy"
cd backend && ./mvnw spring-boot:run       # API on :8080, Flyway migrates, dataset imports
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=h2   # no Docker, in-memory
cd backend && ./mvnw test                  # H2 API tests, importer, dataset seed; Postgres via Testcontainers if Docker is available

# Frontend
cd frontend && npm install
cd frontend && npm start                   # http://localhost:4200, proxies /api to :8080
cd frontend && npm test                    # ng test --watch=false (Vitest)
cd frontend && npm run build               # production build, doubles as the type/template check
cd frontend && npx prettier --check <files you changed>   # a few legacy files are not formatted yet; do not mass-reformat
```

## Conventions

- **Angular**: standalone components, `inject()`, signals and `computed`, `templateUrl` + `styleUrl`
  per component, pure logic in `services/*.ts` with `*.spec.ts` beside it. Filter state lives in the
  URL. Follow `frontend/.prettierrc` (single quotes, width 100) and `.editorconfig`.
- **Spring**: constructor injection, thin controllers returning DTO records, logic in services,
  validation errors as `400` problem details, `open-in-view: false`. Never expose JPA entities.
- **Database**: schema changes only through new Flyway migrations. Never edit an applied
  `V<n>__*.sql`. Keep SQL portable between PostgreSQL and H2 (PostgreSQL mode).
- **Dataset**: `data/recipes.json` follows `data/README.md`; run `node data/validate.mjs` after every
  change. Wording is original and makes no medical claims.
- **Design language**: "Calm Berry" in `DESIGN.md` (repo root, from PR #5): warm off-white canvas,
  one bubble-berry accent `#b0386b`, sage as a quiet supporting tone, Manrope (display) and Inter
  (body). Use the CSS tokens in `frontend/src/styles.scss` (`--canvas`, `--surface`, `--ink`,
  `--berry`, `--sage-*` ...), never raw hex. Recipe cards and sections use one real link with the
  `stretched` class (whole-card link); no buttons or links inside a card. Protein and calories stay
  visible but quiet on every recipe surface.
- **Scope**: webshop, workout videos and recipe-book shop are placeholders. Do not build them
  unless a story says so.
- **Git**: branch `cursor/<topic>-<suffix>` or `feature/<topic>`, small imperative commits, PR against
  `master`. Details in `.cursor/rules/git-pr.mdc`.
- Keep new UI inside the design system. A new colour, font or card pattern is a `DESIGN.md`
  change (update it in the same PR), not an inline decision.
- Fitness positioning: recipes are protein-first. The list defaults to `sort=protein`; fitness
  tags (`muscle-gain`, `cutting`, `meal-replacement`, `recovery`) carry nutrition rules enforced by
  `data/validate.mjs`.

## Workflow (BMAD-inspired, lightweight)

Idea -> brief/PRD -> architecture -> epics -> stories with acceptance criteria -> build -> QA.
Small, obvious changes skip straight to build. Use the roles in [`docs/agents/`](docs/agents/)
(analyst, PM, architect, dev, QA) and the full loop in [`docs/workflow.md`](docs/workflow.md).
Stories live in `docs/stories/` (`docs/stories/_template.md`). Project skills are in
`.cursor/skills/`.

## Definition of done

A change is done when all of these hold:

1. Acceptance criteria of its story (or the issue) are met and checked off in the story file.
2. `cd backend && ./mvnw test` passes (if backend, migrations or `data/` touched).
3. `cd frontend && npm test` and `npm run build` pass (if frontend touched); files you touched pass `prettier --check`.
4. `node data/validate.mjs` passes (if `data/` touched).
5. New behaviour has tests (see `.cursor/rules/testing.mdc`); bug fixes have a regression test.
6. Docs updated where behaviour changed: `README.md`, `docs/`, `data/README.md`, story status.
7. No secrets, no committed `.env`, no unrelated reformatting; PR description lists what changed
   and how it was verified.
