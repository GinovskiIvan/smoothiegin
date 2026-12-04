---
name: add-api-endpoint
description: Add a REST endpoint to the Spring Boot backend with DTO, service logic, validation and MockMvc tests, plus the matching Angular API method and type. Use when a story needs a new or changed /api route.
---

# Add an API endpoint

1. Confirm the contract in the story: path, method, parameters, response shape, error cases. If
   there is none, write it into the story first (`write-story` skill).
2. **DTO**: add an immutable `record` in `backend/src/main/java/com/smoothiegin/dto`. Never return an entity.
3. **Repository / service**: add queries to a repository or `RecipeSpecifications`, then the logic
   in `service/RecipeService` (or a new service). Use constructor injection; keep transactions in the service.
4. **Controller**: add a method to `RecipeController` / `FilterOptionsController`, or a new
   `@RestController` under `/api`. Validate parameters there and throw
   `new ResponseStatusException(HttpStatus.BAD_REQUEST, "<param> must ...")` for bad input and
   `NOT_FOUND` for unknown slugs (see `RecipeController` for patterns). If it is not a `GET`,
   check `CorsConfig` allowed methods.
   **Sorting or list ordering?** Add a constant to the `RecipeSort` enum (code, description, ordered
   `Order` list built with the Criteria API) instead of passing a Spring `Sort`. Rules (open PR #8,
   target state; check your copy of `RecipeSort.java`): the default is `protein`; every order must be
   total, ending in `lower(name)` then `id`, so paging never repeats or skips a row; put recipes with no
   nutrition last using an explicit `CASE WHEN x IS NULL`, not `NULLS LAST`, so H2 and PostgreSQL
   agree; `fromCode` is case-insensitive and unknown values return `400` listing the allowed codes.
   Current codes: `protein`, `protein-asc`, `calories`, `calories-desc`, `prep-time`, `newest`, `name`
   (on master: `newest` default, `prepTime`, `calories`, `name`). Mirror a new code in the frontend
   `SORT_OPTIONS` and `RecipeSort` type in `recipe-query.ts`, the README sort table, and add an
   ordering test with ties and a recipe without nutrition.
5. **Schema change?** Use the `add-flyway-migration` skill first.
6. **Tests**: add cases to `backend/src/test/java/com/smoothiegin/api/RecipeApiTestBase.java` (or a
   new class extending the same pattern) so they run on H2 and PostgreSQL. Cover success, each
   validation error (`400`), `404`, and edge values. Use `datasets/sample-recipes.json`; extend it
   only if needed, and update expectations that depend on its order.
7. Run `cd backend && ./mvnw test`.
8. **Frontend**: add the method to `frontend/src/app/services/recipe-api.ts`, the response type
   to `frontend/src/app/models/recipe.ts` (same field names as the DTO), and a spec if logic was added.
   Run `cd frontend && npm test && npm run build`.
9. Update the README API table and `docs/architecture.md` if the surface changed.
10. Smoke test: `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2`, then
    `curl "localhost:8080/api/<path>"`, e.g. `curl "localhost:8080/api/recipes?goal=muscle-gain&sort=protein"`.
