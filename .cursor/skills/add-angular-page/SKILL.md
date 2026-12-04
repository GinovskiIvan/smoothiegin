---
name: add-angular-page
description: Add a routed Angular page or reusable component to the SmoothieGin frontend following existing patterns (standalone, signals, API service, tests). Use when a story adds a screen or UI component.
---

# Add an Angular page or component

1. Read `.cursor/rules/frontend-angular.mdc` and look at `pages/recipes` (list with URL state) and
   `pages/recipe-detail` (loading, error and not-found states) as references.
2. Create `frontend/src/app/pages/<name>/<name>.ts|html|scss` (page) or
   `frontend/src/app/components/<name>/...` (reusable). Standalone component with `templateUrl`
   and `styleUrl`, `inject()` for services, `input()` for inputs, signals and `computed` for state.
3. Register the route in `frontend/src/app/app.routes.ts` and, if user facing, link it from
   `layout/header.html`.
4. Data: call the backend through `services/recipe-api.ts` (or a new `*-api.ts`). Model loading,
   error and empty states explicitly. Put pure logic in a `services/<name>.ts` file.
5. Style with tokens from `src/styles.scss`; keep component styles under the 4 kB warning budget.
   Make it keyboard accessible and responsive down to phone width. The redesign is in another PR,
   so do not alter global tokens.
6. Tests: unit-test pure logic (`*.spec.ts` beside it); add a page test with `HttpTestingController`
   and `RouterTestingHarness` for behaviour users see.
7. Run `cd frontend && npm test && npm run build && npx prettier --check <changed files>`.
8. Run the app (`docker compose up -d`, backend, `npm start`, or the h2 profile) and check the
   page at `http://localhost:4200/<route>` at desktop and mobile width.
