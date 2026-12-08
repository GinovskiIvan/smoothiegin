# Recipe database

The recipe catalogue lives in PostgreSQL 16, with the schema managed by Flyway
(`backend/src/main/resources/db/migration`). The source of truth for content is
`data/recipes.json` (155 recipes, documented in `data/README.md`). The backend imports it on
startup; see [Loading data](#loading-data).

## Entity-relationship diagram

```mermaid
erDiagram
    recipes ||--o| recipe_nutrition : "has (1:1)"
    recipes ||--|{ recipe_ingredients : lists
    ingredients ||--o{ recipe_ingredients : "used in"
    recipes ||--|{ recipe_steps : "has"
    recipes ||--o{ recipe_tags : ""
    tags ||--o{ recipe_tags : ""
    recipes ||--o{ recipe_sources : ""
    sources ||--o{ recipe_sources : ""
    users ||--o{ user_favorites : saves
    recipes ||--o{ user_favorites : "favorited by"
    users {
        bigint id PK
        varchar email UK "lowercased"
        varchar password_hash "BCrypt"
        varchar display_name
        int daily_protein_goal "nullable 1-400"
        int daily_calorie_goal "nullable 1-10000"
        timestamptz created_at
        timestamptz updated_at
    }
    user_favorites {
        bigint user_id PK,FK
        bigint recipe_id PK,FK
        timestamptz created_at
    }

    recipes {
        bigint id PK
        varchar slug UK "kebab-case, used in URLs"
        varchar name
        varchar type "juice | smoothie (CHECK)"
        varchar description
        int prep_minutes "> 0"
        int servings "> 0"
        varchar health_note
        varchar emoji "optional, UI derives one if null"
        varchar accent_from "optional hex colour"
        varchar accent_to "optional hex colour"
        timestamptz created_at "drives sort=newest"
        timestamptz updated_at
    }
    recipe_nutrition {
        bigint recipe_id PK,FK
        int calories
        numeric protein_g
        numeric carbs_g
        numeric fat_g
        numeric fiber_g
        numeric sugar_g
        boolean is_estimate
    }
    ingredients {
        bigint id PK
        varchar slug UK
        varchar name
        varchar category "fruit, vegetable, leafy-green, liquid, protein, healthy-fat, grain, sweetener, spice-herb, booster"
    }
    recipe_ingredients {
        bigint id PK
        bigint recipe_id FK
        bigint ingredient_id FK
        int sort_order "unique per recipe"
        numeric quantity "8,3; null = to taste"
        varchar unit "cup, tbsp, medium, ..."
        varchar notes "peeled, frozen, ..."
    }
    recipe_steps {
        bigint recipe_id PK,FK
        int step_number PK "1-based"
        varchar instruction
    }
    tags {
        bigint id PK
        varchar slug UK
        varchar label
        varchar kind "health_goal | dietary | general (CHECK)"
        int sort_order
    }
    recipe_tags {
        bigint recipe_id PK,FK
        bigint tag_id PK,FK
    }
    sources {
        bigint id PK
        varchar title "host name when the dataset only has a URL"
        varchar url UK
    }
    recipe_sources {
        bigint recipe_id PK,FK
        bigint source_id PK,FK
    }
    dataset_imports {
        bigint id PK
        varchar source
        varchar checksum "SHA-256 of the imported file"
        int recipe_count
        timestamptz imported_at
    }
```

## Migrations

| Version | File | Contents |
|---|---|---|
| V1 | `V1__recipe_schema.sql` | All catalogue tables, constraints and indexes |
| V2 | `V2__reference_tags.sql` | Controlled vocabularies: 7 dietary flags, 10 health goals, 6 general tags |
| V3 | `V3__dataset_imports.sql` | Import audit table used by the startup sync |
| V4 | `V4__fitness_tags.sql` | Four fitness health goals: `muscle-gain`, `recovery`, `meal-replacement`, `cutting` |
| V5 | `V5__users_and_favorites.sql` | `users` (email, BCrypt hash, display name, daily protein/calorie goals) and `user_favorites` |

These replace the v0 skeleton's `V1__create_recipes.sql` and `V2__seed_recipes.sql`, which no code
used. If you ran the skeleton locally, Flyway will report a checksum mismatch. Reset the volume
once with `docker compose down -v && docker compose up -d`.

## Design decisions

**Normalized around shared things.** Ingredients, tags and sources are each stored once and joined
to recipes. That makes ingredient filters a join instead of string matching on JSON, lets the API
offer an ingredient autocomplete with usage counts, and means relabelling a tag or adding a
category to an ingredient is a single-row update. The old skeleton's JSONB columns could not be
filtered or indexed sensibly.

**`recipe_ingredients` is a real entity, not a pure join table.** It carries the recipe-specific
part of a line (quantity, unit, notes, position). The same ingredient may legitimately appear twice
in one recipe (for example lemon juice and lemon zest), so `(recipe_id, ingredient_id)` is *not*
unique, but `(recipe_id, sort_order)` is. Quantity is `NUMERIC(8,3)`, which holds ⅓ as 0.333; the
UI renders common fractions back as ½, ⅓, ¾ and so on. A null quantity means "to taste".

**Ingredient identity is the slug of the dataset's name.** The dataset uses display names such as
"Ripe banana" and "Frozen banana" (186 distinct names), so those are separate ingredient rows.
Include and exclude filters therefore match ingredient names by case-insensitive substring
("banana" matches both), with simple singular and plural handling ("berry" also finds "Mixed
berries"). Over-matching is the safe failure for an exclude filter. See the open question about
canonical ingredients below.

**One `tags` table with a `kind`.** Health goals, dietary flags and descriptive tags behave the
same (many-to-many labels used as filters), so they share a table and a join. `kind` decides the
filter semantics: dietary flags are constraints and must *all* match, health goals are interests
and match *any*, general tags must all match. Adding a goal or flag is an `INSERT`, not a
migration. The importer maps dataset values onto existing slugs; an unknown value is created as a
new tag and reported as a warning. V2 and V4 seed exactly the vocabularies in `data/README.md`.

**Dietary flags are curated, not computed.** They come from the dataset rather than being derived
from ingredients at query time, because ingredient names are free text ("milk of choice") and the
dataset authors already apply explicit rules. The importer cross-checks the flags against those
rules and warns about contradictions: vegan without dairy-free, low-sugar with more than 10 g
sugar, high-protein with less than 15 g protein, and no-added-sugar alongside a sweetener
ingredient.

**Nutrition is a 1:1 table.** `recipe_nutrition` keeps per-serving estimates, with an `is_estimate`
flag, apart from editorial content. It can grow (sodium, potassium, vitamins) without widening
`recipes`. In JPA it is an `@Embeddable` mapped through `@SecondaryTable`, so loading or sorting by
calories is one outer join, not a separate query. Only `calories` is `NOT NULL`, because the
calorie filter and sort need it. Macros are nullable so that a recipe with partial data can still
be imported (with a warning).

**Sorting.** `GET /api/recipes` defaults to `sort=protein` (most protein first). The nutrition sorts
(`protein`, `calories`, `calories-desc`) put recipes with no `recipe_nutrition` row or a
NULL macro last, using an explicit `CASE WHEN x IS NULL` key rather than `NULLS LAST`, so the order is the
same on PostgreSQL and H2. Every order ends in `lower(name)` and `id`, so paging never repeats or skips a
row. These ORDER BY keys are expressions, so the B-tree indexes below do not serve them; at this size the
sort happens in memory after the filter.

**Steps are their own table** (`recipe_id`, `step_number`) rather than an array or JSON. That
keeps them portable and ordered, and the composite primary key prevents duplicate or ambiguous
ordering.

**Sources are shared.** Many recipes cite the same reference pages, so `sources` is deduplicated
by URL (unique, and nullable for title-only citations). The dataset provides bare URLs, so the
title defaults to the host name (`eatingwell.com`).

**Presentation fields are optional.** `emoji` and `accent_from`/`accent_to` are nullable. The
dataset does not have them, so the frontend derives an emoji and gradient from the main
ingredients. The importer only overwrites them when a file provides them.

**Portable SQL.** The migrations use only SQL that runs unchanged on PostgreSQL and on H2 in
PostgreSQL mode: identity columns instead of `BIGSERIAL`, `VARCHAR` instead of `TEXT`, `CHECK`
constraints instead of enum types, and no expression indexes. That makes the zero-setup
`h2` dev profile possible without a second set of migrations. The API test suite runs against both
databases to catch dialect drift.

**Indexes match the filters.** There are indexes on every foreign key on the "many" side
(`recipe_ingredients.ingredient_id`, `recipe_tags.tag_id`, `recipe_sources.source_id`) and on the
filter and sort columns (`recipes.type`, `prep_minutes`, `created_at`,
`recipe_nutrition.calories`). Free-text search uses `lower(column) LIKE '%term%'`, which cannot use
a B-tree index. At hundreds of recipes a sequential scan takes well under a millisecond. Past tens
of thousands, add `pg_trgm` GIN indexes or a `tsvector` column in a Postgres-only migration.

## Loading data

`DatasetStartupImport` runs when the backend starts:

1. The Maven build copies `data/recipes.json` to `classpath:seed/recipes.json`.
2. With `smoothiegin.dataset.mode=sync` (the default), the backend computes the file's SHA-256 and
   imports only if it differs from the latest row in `dataset_imports`. Restarting with an
   unchanged file costs one query. Other modes: `if-empty`, `always`, `off`.
3. The importer validates the *whole* file first. Any error (bad slug, missing field, invalid
   quantity, duplicate slug and so on) aborts the import with a list of every problem and its path,
   for example `recipes[3] (beet-reset).ingredients[1].quantity: ...`, and nothing is written.
4. Recipes are upserted by slug in one transaction. Child rows (ingredient lines, steps, tags,
   sources) are replaced. Shared ingredients, tags and sources are reused or created. Recipes that
   are no longer in the file are left in place, not deleted.
5. `created_at` is set once, on first import, in file order (later entries count as newer). That
   is what `sort=newest` uses.

To import a different file without rebuilding, run:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.arguments="--smoothiegin.dataset.location=file:/path/to/recipes.json --smoothiegin.dataset.mode=always --smoothiegin.dataset.exit-after-import=true"
```

`./mvnw test` also validates `data/recipes.json` (in `RecipeDatasetParserTest`) and seeds it into
H2 to check that every filter option returns results (in `DatasetSeedTest`).

## Open questions

- **Canonical ingredients.** A dataset field such as `"ingredient": "banana"` next to the display
  name would let "Ripe banana" and "Frozen banana" share one row, giving exact filters and a
  cleaner autocomplete.
- **Recipe dates.** An `addedAt` or `publishedAt` per recipe would make "newest" meaningful. Today
  it follows file order.
- **Source titles.** Sources are bare URLs; `{ "title", "url" }` objects (already supported by the
  importer) would read better on the detail page.
- **Card art.** Optional `emoji` and `accent` per recipe are supported if the editors want control
  over the derived visuals.
- **Ingredient category drift.** The dataset validator now rejects an ingredient name that has
  different categories in different recipes. The importer enforces the same rule softly: it keeps
  the first category it sees and logs a warning.
