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
   `sugarG` and `fiberG` not above `carbsG`. The site is protein-first (the list sorts by protein),
   so use realistic protein figures from the ingredients (scoop of whey or plant protein, Greek
   yogurt, skyr, silken tofu, cottage cheese, milk, nut butter, seeds).
5. If you tag a fitness goal, meet its per-serving rules (enforced by `validate.mjs` in open PR #7;
   check `grep -n FITNESS_RULES data/validate.mjs`):
   - `muscle-gain`: `>= 400` kcal and `>= 25` g protein.
   - `cutting`: `<= 300` kcal and `>= 20` g protein.
   - `meal-replacement`: `300-750` kcal, `>= 20` g protein, `>= 5` g fibre.
   - `recovery`: if protein is under 15 g (juices, shots), `healthNote` must say protein is low
     (include the word "protein").
   - `post-workout`, `pre-workout`, `protein` are free-form; add `high-protein` to `dietary` only at
     `>= 15` g protein, so training juices are not labelled high-protein.
   Pick the tag from the intent of the drink, not to pad filters. A dairy `skyr` or `nonfat milk`
   ingredient rules out `vegan` and `dairy-free`.
6. Set `dietary` honestly: `vegan`, `dairy-free`, `gluten-free`, `nut-free`, `low-sugar` (sugar <= 10),
   `high-protein` (protein >= 15), `no-added-sugar` (no `sweetener` ingredient).
7. Write original wording. `healthNote` describes nutrients only, no medical claims.
8. Validate: `node data/validate.mjs` must print `Validation PASSED!`; fix every listed error.
9. Confirm the backend accepts it: `cd backend && ./mvnw test`. Optionally run the app
   (`./mvnw spring-boot:run -Dspring-boot.run.profiles=h2`) and open
   `http://localhost:8080/api/recipes/<slug>`.
10. If the total count changed, update the numbers quoted in `README.md` (including
    `Imported recipe dataset ... N created`), `data/README.md` (counts by type and `high-protein`),
    `docs/database.md`, `docs/prd.md` and `AGENTS.md` (104 on master; 155 once open PR #7 is merged).
11. Commit `data/recipes.json` (plus doc count updates) with a message like `Add <name> recipe`.

Never change an existing slug; never rely on deleting recipes by removing them from the file.
