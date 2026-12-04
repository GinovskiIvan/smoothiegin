# Smoothiegin Recipe Dataset (`data/`)

This directory contains the curated healthy smoothie and juice dataset (`data/recipes.json`) and a zero-dependency Node.js validation script (`data/validate.mjs`).

## Files

- `recipes.json` — JSON array of **155** original recipes (**108 smoothies** and **47 juices**, 71 of them flagged `high-protein`), including upgraded, non-duplicated versions of all 12 slugs from `frontend/src/app/data/recipes.ts`.
- `validate.mjs` — Dependency-free Node.js script verifying schema conformance, uniqueness, nutrition sanity, dietary consistency, non-medical `healthNote` wording, and source URLs.

## Schema (`data/recipes.json`)

Each entry in `recipes.json` is an object with the following fields:

| Field | Type | Description |
| --- | --- | --- |
| `slug` | `string` | Unique lowercase kebab-case identifier (e.g. `"green-machine-juice"`). |
| `name` | `string` | Unique human-readable recipe title. |
| `type` | `"juice" \| "smoothie"` | Beverage category (`smoothie` or `juice`). |
| `description` | `string` | Original short summary of flavor, texture, and ingredients. |
| `prepMinutes` | `number` | Estimated preparation time in whole minutes (`1–90`). |
| `servings` | `number` | Number of servings produced (`1–12`). |
| `ingredients` | `Ingredient[]` | List of structured ingredients (minimum 2). |
| `steps` | `string[]` | Clear, original preparation instructions (minimum 2). |
| `nutrition` | `NutritionEstimate` | Per-serving estimated macronutrient breakdown. |
| `healthNote` | `string` | Concise nutrition context without medical claims. |
| `tags` | `string[]` | Health-goal and style tags from the controlled list below. |
| `dietary` | `string[]` | Dietary labels derived from ingredients and nutrition. |
| `sources` | `string[]` | One or more `https://` reference URLs consulted for flavor/nutrition inspiration. |

### `Ingredient` Object

| Field | Type | Description |
| --- | --- | --- |
| `name` | `string` | Ingredient display name. |
| `quantity` | `number` | Positive finite numeric amount (e.g. `0.5`, `1`, `150`). |
| `unit` | `string` | Controlled unit: `cup`, `tbsp`, `tsp`, `oz`, `ml`, `g`, `small`, `medium`, `large`, `whole`, `piece`, `slice`, `stalk`, `leaf`, `handful`, `sprig`, `scoop`, `pinch`, `cm`, `inch`, `shot`, `cube`, `wedge`, `head`, `bunch`. |
| `notes` | `string` | Prep details or qualifiers (empty string `""` if none). |
| `category` | `string` | One of: `fruit`, `vegetable`, `leafy-green`, `liquid`, `protein`, `healthy-fat`, `grain`, `sweetener`, `spice-herb`, `booster`. |

### `NutritionEstimate` Object

All nutrition values are **estimates per single serving**, rounded to realistic values and explicitly flagged with `isEstimate: true`:

```json
{
  "calories": 240,
  "proteinG": 7,
  "carbsG": 29,
  "fatG": 12,
  "fiberG": 7,
  "sugarG": 15,
  "isEstimate": true
}
```

### Controlled `tags`

`anti-inflammatory`, `antioxidant`, `breakfast`, `digestion`, `energy`, `fruit`, `green`, `heart-health`, `hydration`, `immunity`, `post-workout`, `pre-workout`, `protein`, `seasonal`, `skin`, `weight-management`, `muscle-gain`, `recovery`, `meal-replacement`, `cutting`

The last four are fitness goals (added by Flyway `V4__fitness_tags.sql`) and carry nutrition expectations that the validator enforces:

| Tag | Meaning | Validator rule (per serving) |
|---|---|---|
| `muscle-gain` | Higher-calorie, protein-rich shake | `>= 400 kcal` and `>= 25 g` protein |
| `cutting` | Low-calorie, high-protein | `<= 300 kcal` and `>= 20 g` protein |
| `meal-replacement` | Fibre- and protein-balanced meal smoothie | `300-750 kcal`, `>= 20 g` protein, `>= 5 g` fibre |
| `recovery` | Post-exercise refuelling or soothing drinks | Recipes under 15 g protein (for example juices and shots) must say so in `healthNote` |

`post-workout`, `pre-workout` and `protein` were already part of the vocabulary. Juices and shots tagged for training are lower in protein by design and are not tagged `high-protein`.

### Controlled `dietary` Criteria

- `vegan`: No animal dairy, collagen, whey, or honey; automatically includes `dairy-free`.
- `dairy-free`: No cow's milk, dairy yogurt, kefir, cottage cheese, whey, casein, or collagen.
- `gluten-free`: No wheat, barley, or rye ingredients. Recipes using rolled oats note `"certified gluten-free if needed"`.
- `nut-free`: Excludes tree nuts and peanuts (including nut milks/butters); seeds such as sunflower, pumpkin, hemp, chia, and flax are permitted.
- `low-sugar`: `nutrition.sugarG <= 10` per serving.
- `high-protein`: `nutrition.proteinG >= 15` per serving.
- `no-added-sugar`: Contains no `sweetener`-category ingredients (honey, maple syrup, dates, etc.).

## Validation

Run the validation script from the repository root with Node.js (v18+):

```bash
node data/validate.mjs
```

The validator checks:
1. Root JSON array with `>= 150` recipes.
2. Unique kebab-case `slug` and unique `name`, including all 12 slugs from `frontend/src/app/data/recipes.ts`.
3. Valid `type`, `prepMinutes`, `servings`, ingredient `quantity`/`unit`/`category`, and `steps`.
4. Nutrition estimate flag (`isEstimate: true`), non-negative bounds, `sugarG <= carbsG`, `fiberG <= carbsG`, and Atwater calorie-to-macro consistency.
5. `healthNote` absence of medical-claim language.
6. Consistency between `dietary` flags and actual ingredients / nutrition numbers, and the fitness-tag nutrition rules above.
7. The same ingredient name (case-insensitive) always uses one `category` across every recipe.
8. Valid `https://` `sources` URLs on every recipe.

## Assumptions & Notes

- Nutrition figures are approximate per-serving estimates derived from standard whole-food USDA/recipe averages and vary by fruit ripeness, brand of plant milk or protein powder, and juicer vs. blender yield.
- Health notes summarize general nutrient profiles (vitamins, minerals, fiber, hydration, dietary nitrates, polyphenols) and intentionally make no medical, diagnostic, or disease-prevention claims.
- Every recipe description, ingredient list, and step sequence is written in original wording; `sources` list the reputable nutrition and recipe references consulted.
