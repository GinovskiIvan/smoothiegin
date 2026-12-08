# SmoothieGin Design System

Direction: **Calm Berry** — a quiet, cohesive, light look for protein-forward juices and smoothies. Warm off-white surfaces, soft plum-black text, hairline borders, soft shadows and generous whitespace. One signature accent, a bubble berry, used sparingly. Protein and calories are always visible but quiet: small badges and a thin bar, never loud tiles.

References from [awesome-design-md](https://github.com/VoltAgent/awesome-design-md), chosen for restraint:

- **Apple** — near-white parchment canvas, hairline dividers, one accent for actions, tight negative-tracked headlines, generous spacing, no decoration that does not carry information.
- **Notion** — warm neutral surfaces (`#f6f5f4`-style) with `#e5e3df`-style hairlines, charcoal ink instead of black, pastel tints only as quiet card fills.
- **Airbnb** — a single brand voltage (Rausch pink) carrying every primary CTA, soft rounded cards with light shadows, modest weights (500/600) for UI text.

Implemented as CSS custom properties in `frontend/src/styles.scss`; components use tokens only (no raw hex).

## 1. Atmosphere

- Calm and trustworthy. The page is a warm off-white; cards are white; nothing shouts.
- Copy is fitness-oriented but gentle: "Fuel your training. Recover well."
- Whitespace does the work that color blocks did before: sections breathe, cards are separated by space and a hairline, not by fills.

## 2. Color

| Token | Hex | Role |
| --- | --- | --- |
| `--canvas` | `#faf8f7` | Page background (off-white, faint rose tint) |
| `--surface` | `#ffffff` | Cards, panels, fields |
| `--band` | `#f3efed` | Quiet band: footer, kcal badge, segmented track, coming-next tiles |
| `--line` | `#e8e2df` | Hairline borders and dividers |
| `--line-strong` | `#8c8187` | Input and button borders (3.7:1 on white) |
| `--ink` | `#2b2327` | Text (14.5:1 on canvas) |
| `--ink-muted` | `#5a4f55` | Secondary text (7.4:1) |
| `--ink-soft` | `#6d6268` | Tertiary text, placeholders, counts (5.5:1) |
| `--berry` | `#b0386b` | The accent: primary buttons (white text 5.8:1), links' hover, meters, active border |
| `--berry-700` / `--berry-800` | `#8c2a56` / `#7a2249` | Link text, text on blush (6.8:1 / 8.2:1 on `--berry-100`) |
| `--berry-100` / `--berry-50` | `#f8e6ee` / `#fcf2f6` | Blush fills: protein badge, active filters, hover, smoothie art |
| `--sage-700` / `--sage-100` / `--sage-300` | `#3f5a4a` / `#e8efe9` / `#b9cbbf` | Quiet support: dietary tags, juice art, carbs in the macro bar (6.5:1 text on tint) |
| `--danger` / `--danger-100` | `#b42318` / `#fdeceb` | Errors only |

Rules:

- Berry is the only accent. It marks things you can act on (primary buttons, links, active filters) and protein (badge, thin meter, macro bar).
- Berry as a *fill* is reserved for buttons, the count badge, the meter and the macro bar. Everything else uses the blush tints.
- Sage and stone are supporting neutrals; never put them next to berry as a second accent.
- Information is never color-only: the macro bar has a text legend with percentages and a spoken `aria-label`.

## 3. Typography

- Display: **Manrope** 600–800, sentence case, tracking -0.02em, line-height 1.1–1.15. h1 2–3.6rem, h2 1.15–1.4rem.
- Body: **Inter** 400–600, 16px base, 1.6 line-height. UI text uses 500/600.
- One display and one body family. No italics, no all-caps; labels are sentence case at 0.78–0.9rem.

## 4. Components

- **Button** — pill, 0.95rem/600. Primary: berry fill, white text, darker berry on hover. Ghost: white with a `--line-strong` border.
- **Chip / segmented / trigger** — white pill with a `--line-strong` border; active or has-value = blush fill, berry border, `--berry-800` text. The type switch is a stone track with a raised white selected segment.
- **Filter bar** — one white card with a hairline border and a soft shadow; dropdown panels are white cards with `--shadow-menu`.
- **Recipe card** — white, 1px hairline, 18px radius, soft shadow. Realistic drink photo (ingredient-derived from `/images/drinks/`), a small type pill and a minutes pill. Then title, **macro badges** (`16g protein` on blush, `205 kcal` on stone, plus a 4px protein meter scaled to 40 g), a three-line description, ingredient list and tag pills.
- **Macro badge** — small pill, 0.85rem. Protein = blush with `--berry-800` text, calories = stone.
- **Detail macros** — a blush protein stat and a stone calories stat, beside a thin 10px calorie-share bar (protein berry, carbs sage, fat stone) with a text legend. Below, quiet fact tiles (prep, serves, carbs, fat, fiber, sugar).
- **Hero (home)** — editorial recipe-site rhythm (Minimalist Baker / Simple Green Smoothies calm): drink-first full-width atmosphere (token berry/sage tints only, no `100vw`), large drink mark, lockup, one headline, one short sentence, one primary "Browse recipes" CTA. No hero cards, overlays, or stat strips. Below: one airy "Fresh blends" section with the existing recipe cards (time + protein/calories), then a quiet 1000-lb Club text aside.

### Whole-card links

Every card or block that represents a recipe (or a section) has **one real link**: the title anchor carries `class="stretched"`, whose `::after` covers the card (`position: absolute; inset: 0`) inside a `position: relative` container.

- Keyboard: the anchor is the only tab stop in the card; the card shows a 2px berry focus ring (`:has(.stretched:focus-visible)`), because `overflow: hidden` would clip an outline on the pseudo-element.
- Screen readers: the link name is the recipe name; decorative text and emoji are `aria-hidden`.
- Middle-click, Ctrl/Cmd-click and "open in new tab" work because it is a normal `<a href>`.
- Do not put buttons or other links inside a card.

### Card actions (favorites)

The favorite heart is the only allowed extra control on a recipe card. It sits above the stretched
link (`position: absolute; z-index: 2`, 44 px hit area), is its own tab stop with
`aria-pressed` and an accessible name ("Add … to favorites" / "Remove …"), and uses berry /
`--berry-100` for the active state. No other buttons or links may join it inside the card.

## 5. Spacing, radius, elevation

- 4px base grid, generous section spacing (3–5rem); page gutters 1.25rem; max content width 1100px.
- Radius: cards 18px, fields 12px, pills fully round. Same three values everywhere.
- Elevation: a hairline plus a very soft shadow (`--shadow-card`); hover lifts 2px with `--shadow-lift`; menus use `--shadow-menu`. No hard shadows, stripes or diagonal cuts.
- Layout: 3 cards per row on desktop (≥960px), 2 on tablet, 1 on mobile.

## 6. Motion

- Card hover/focus lift (2px), emoji scale (1.06), meter fill, macro bar grow, short fade-in of the detail page, staggered card entrance for the first nine cards, dropdown fade. Only `transform` and `opacity`, 150–800 ms.
- `prefers-reduced-motion: reduce` sets animation and transition durations to 0.001 ms globally and disables smooth scrolling.

## 7. Accessibility

- All text pairs meet WCAG AA (4.5:1); UI borders meet 3:1 (see the table). axe-core (wcag2a, wcag2aa) reports no violations on home, recipes with a dropdown open, juice and smoothie detail, 1000-lb club and shop at 1280 and 390 px.
- Focus: global 2px berry ring with a 3px offset; cards show it around the whole card.

## 8. Do and Don't

Do

- Keep berry rare: actions, active filters, protein.
- Let whitespace and hairlines separate things.
- Show protein and calories on every recipe surface, quietly.
- Keep one link per card.

Don't

- Add color blocks, stripes, diagonals, skewed shapes, all-caps or italic display text.
- Introduce a second accent color, neon, or dark backgrounds.
- Use hard or colored shadows, or heavy borders.
- Rely on color alone to carry macro information.

## 9. Logo and footer

**Concept.** A **drink only** — no letters or monogram. A bold tumbler filled with berry smoothie, a berry on the rim, and a small sage leaf. Thick plum-black outline so the silhouette holds on a t-shirt and at favicon size. The wordmark (lockup only) is "Smoothie" in plum-black with "gin" in berry, Manrope 800 at -0.03em. "Gin" is only the name; the mark has no alcohol imagery.

**Construction.** 48-unit square grid. Tumbler: tapered cup from y 15.5 to 46, berry fill, ink stroke 3.6. Rim berry: circle r 6 at (27.2, 10.2). Sage leaf tucked behind the berry top-right. Two soft `--berry-50` bubbles in the drink (hidden in mono). The wordmark is 0.66x the mark height, 0.55em from the mark.

**Clear space.** Half the mark height on every side. Nothing else sits inside it.

**Minimum size.** Full lockup: mark 24px high (about 100px wide). Mark alone: 16px; below 24px use `favicon.svg`, which is the same mark on a blush tile with a slightly heavier stroke. On screens narrower than 400px the header shows the mark alone.

**Colour variants.**

| Variant | Where | Colours |
| --- | --- | --- |
| Full colour | Header, footer, on `--canvas`, `--surface`, `--band` | drink + rim berry `--berry`, glass stroke `--ink`, leaf `--sage-700`, bubbles `--berry-50`, "gin" `--berry` |
| Single colour | One-ink print, stamps, t-shirts: `tone="mono"` or `logo-mark-mono.svg` | drink, berry, leaf and glass stroke in `currentColor`; bubbles off |
| App icon | Favicon, touch icon, manifest | full-colour mark on a `--berry-100` tile |

**Assets.** `app-logo` (`components/logo`) takes `variant` (`full` | `mark`), `tone` (`color` | `mono`), `collapse`, `size` and `label`; the SVG is inline so it uses the tokens. Standalone copies with literal hex: `public/logo-mark.svg`, `logo-mark-mono.svg`, `favicon.svg`. The PNG icons and `favicon.ico` are rasterised from `favicon.svg` (16, 32, 48, 180, 192, 512 px).

**Accessibility.** The logo is `role="img"` with `aria-label="Smoothiegin"`; its parts are `aria-hidden`. The header and footer logo links are named "Smoothiegin, home", go to `/`, and show the global 2px berry focus ring around the lockup.

**Footer.** `--band` background with a hairline top border. Left: lockup and the tagline "Berry-forward fuel for every training day." Right: three link columns (Explore, Browse by goal, Coming soon) with small `--ink-muted` headings and `--ink` links that turn `--berry-700` with a berry underline on hover; only routes that exist, with filter URLs (`goal=post-workout`, `goal=muscle-gain`). Below a hairline: the estimates-not-medical-advice note and `© {year} Smoothiegin.` (year computed in code). Columns stack on phones (single column under 560px, three columns from 560px, lockup beside the columns from 900px). Footer text is at least `--ink-muted` on `--band` (6.8:1).

Do

- Use the full lockup on light surfaces; use the mark alone when width is tight.
- Keep the berry the only saturated element; the sage leaf stays small.
- Use the single-colour version when only one ink is available.

Don't

- Recolour the mark, add gradients, outlines or shadows, or put it on `--berry` or dark fills (use the mono version in `currentColor` with enough contrast instead).
- Stretch, rotate, or set the wordmark in another font or all-caps.
- Add letters or a monogram to the mark, place "gin" in a second accent colour, or add bottles, ice or alcohol cues.
