---
name: add-recipe
description: Add or edit a juice or smoothie recipe in data/recipes.json, validate it with data/validate.mjs and confirm the backend accepts it. Use when asked to add, fix or extend recipes in the dataset.
---

# Add a recipe to the dataset

1. Read `data/README.md` (schema, controlled units, categories, tags, dietary rules) and the rule
   `.cursor/rules/dataset-recipes.mdc`.
2. Look at 2 similar recipes in `data/recipes.json` and reuse ingredient names and categories exactly
   (the same ingredient name must always have the same `category`). Check the slug and name are unused:
   `grep -n '"slug": "<slug>"' data/recipes.json`.
3. Append the new object at the end of the array (file order drives "newest"). Fields: `slug`, `name`,
   `type` (`juice`|`smoothie`), `description`, `prepMinutes` (1-90), `servings` (1-12),
   `ingredients` (at least 2, each `name`, `quantity`, `unit`, `notes`, `category`), `steps` (at least 2),
   `nutrition` (`calories`, `proteinG`, `carbsG`, `fatG`, `fiberG`, `sugarG`, `isEstimate: true`),
   `healthNote`, `tags`, `dietary`, `sources` (`https://` URLs).
4. Make nutrition plausible and consistent: calories roughly `4*protein + 4*carbs + 9*fat`,
   `sugarG` and `fiberG` not above `carbsG`.
5. Set `dietary` honestly: `vegan`, `dairy-free`, `gluten-free`, `nut-free`, `low-sugar` (sugar <= 10),
   `high-protein` (protein >= 15), `no-added-sugar` (no `sweetener` ingredient).
6. Write original wording. `healthNote` describes nutrients only, no medical claims.
7. Validate: `node data/validate.mjs` must print `Validation PASSED!`; fix every listed error.
8. Confirm the backend accepts it: `cd backend && ./mvnw test`. Optionally run the app
   (`./mvnw spring-boot:run -Dspring-boot.run.profiles=h2`) and open
   `http://localhost:8080/api/recipes/<slug>`.
9. If the total count in docs changed (README says 104; `data/README.md` lists 62 smoothies and 42
   juices), update those numbers.
10. Commit `data/recipes.json` (plus doc count updates) with a message like `Add <name> recipe`.

Never change an existing slug; never rely on deleting recipes by removing them from the file.
