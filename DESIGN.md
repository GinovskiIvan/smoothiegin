# SmoothieGin Design System

Direction: **Athletic Lime** — an energetic, sporty, *light* look for protein-first juices and smoothies. White canvas, electric lime and hot orange color blocks, deep navy type, heavy condensed italic display text, angular shapes. Nutrition (protein and calories) is the star of every card and detail page.

Inspired by the [awesome-design-md](https://github.com/VoltAgent/awesome-design-md) collection:

- **Nike** — massive uppercase display type, flat cards with no blur shadows, pill CTAs, a light stage behind the content, category color only on small chips and tags.
- **BMW M** — the three-stripe accent used as a divider, tracked uppercase micro-labels, spec-sheet style facts, rectangular "machined" shapes.

Implemented as CSS custom properties in `frontend/src/styles.scss`; components consume tokens only (no raw hex).

## 1. Atmosphere

- Light, fast, confident. The page is white; energy comes from lime slabs, diagonal cuts and big numbers, not from dark backgrounds.
- Numbers lead. Grams of protein and calories are set in the display face at the size of a headline.
- Copy talks about training, recovery and protein goals ("Fuel the work. Own the recovery.").

## 2. Color

| Token | Hex | Role |
| --- | --- | --- |
| `--white` | `#ffffff` | Canvas, cards, panels |
| `--stage` | `#f1f4f8` | Secondary surface, footer, ingredient list |
| `--line` / `--line-strong` | `#dde3ec` / `#7a869f` | Dividers / input borders (3.7:1 on white) |
| `--navy` | `#0b1b3a` | Text, borders, primary buttons (17.0:1 on white) |
| `--navy-muted` | `#3d4c6b` | Secondary text (8.6:1 on white) |
| `--navy-soft` | `#55627f` | Tertiary text, placeholders (6.1:1 on white) |
| `--lime` / `--lime-100` | `#c6ff1a` / `#f0ffc2` | Protein, primary action, highlights (navy on lime 14.4:1) |
| `--emerald` / `--emerald-100` / `--emerald-800` | `#0a7d4f` / `#d9f5e6` / `#065236` | Smoothies, dietary tags (white on emerald 5.2:1) |
| `--orange` / `--orange-100` / `--orange-700` | `#ff6a2b` / `#ffe6da` / `#b83c0a` | Juices, calories, heat (navy on orange 6.0:1; orange-700 on orange-100 4.8:1) |
| `--sky` | `#bfe3ff` | Carbs and health-goal tags (navy on sky 12.7:1) |
| `--danger` | `#b42318` | Errors |

Rules:

- Lime and orange are **fills**, never text on white. Text on them is navy.
- The tricolor stripe (lime, emerald, orange) appears once: under the header.
- Per-type accent via `.type-juice` (orange, navy text) and `.type-smoothie` (emerald, white text) which set `--accent`, `--accent-ink`, `--accent-tint`, `--accent-on`.
- Information is never color-only: the macro bar has text labels and an `aria-label` with the percentages.

## 3. Typography

- Display: **Barlow Condensed** 800 italic, uppercase, line-height about 0.92–1. h1 up to 5.5rem, h2 1.8–2.2rem, numbers 2–5rem.
- Body: **Archivo** 400–700, 16px base, 1.55 line-height.
- Micro-labels: Archivo 700, uppercase, 0.1–0.14em tracking, 0.72–0.8rem.
- Fonts are loaded from Google Fonts with `display=swap` and fall back to system sans.

## 4. Components

- **Button** — pill, 2px navy border, condensed italic uppercase. Primary: lime fill, navy text; hover inverts to navy fill with lime text. Ghost: white.
- **Chip / segmented / trigger** — pills with a navy border. Selected or open = navy fill, lime text.
- **Filter bar** — a lime slab with a navy border; dropdown panels are white with a navy border and a hard offset shadow.
- **Recipe card** — flat white card, 2px navy border, 6px radius. Gradient art with a diagonal bottom edge, skewed type badge, minutes pill. Below: title, then the **macro badges** (protein = lime tile, calories = orange-100 tile, plus a protein meter scaled to 40 g), description, ingredient chips, tag pills.
- **Macro badge** — big condensed number, tiny uppercase unit label. Appears on cards and as the headline of the detail page.
- **Macro bar** (detail page) — a pill bar of calorie share: protein lime, carbs sky, fat orange; legend with text and percentages; `role="img"` with a spoken summary.
- **Facts** — spec-sheet tiles with an accent underline (prep, serves, carbs, fat, fiber, sugar).
- **Hero** — a lime slab with a diagonal bottom edge, a skewed white stripe, a navy highlight on the second headline line, and a "Pick your goal" panel linking to pre-filtered recipe lists.

### Whole-card links

Every card or block that represents a recipe (or a section) has **one real link**: the title anchor carries `class="stretched"`, whose `::after` covers the card (`position: absolute; inset: 0`) inside a `position: relative` container.

- Keyboard: the anchor is the only tab stop in the card; the card outline shows the focus ring (`:has(.stretched:focus-visible)`), because `overflow: hidden` would clip an outline on the pseudo-element.
- Screen readers: the link name is the recipe name; decorative text and emoji are `aria-hidden`.
- Middle-click, Ctrl/Cmd-click and "open in new tab" work because it is a normal `<a href>`.
- Do not put buttons or other links inside a card.

## 5. Spacing, radius, elevation

- 4px base grid; page gutters 1rem mobile, 1.5rem desktop; max content width 68rem.
- Radius: cards 6px, fields 8px, pills fully round. Skewed (-8 to -10deg) tags and the diagonal `clip-path` give the angular feel.
- Elevation is flat. Hover lifts a card by 3px and adds a hard lime offset shadow (`--pop: 6px 6px 0 var(--lime)`); dropdowns use a hard navy offset shadow. No blurred drop shadows on cards.

## 6. Motion

- Card hover/focus lift, emoji tilt, protein meter fill, macro bar grow, staggered card entrance (first 9 only), dropdown pop. All use `transform` and `opacity`, 150–800 ms with `--ease`.
- `prefers-reduced-motion: reduce` sets animation and transition durations to 0.001 ms globally and disables smooth scroll.

## 7. Accessibility

- Text pairs meet WCAG AA (4.5:1) and UI borders meet 3:1 (checked above; axe-core wcag2a/wcag2aa reports no violations on home, recipes with a dropdown open, juice and smoothie detail, 1000-lb club and shop at 1280 and 390 px).
- Global `:focus-visible` is a 3px navy ring with offset; the segmented control uses an inset ring (lime on the pressed navy segment).

## 8. Do and Don't

Do

- Lead with protein and calories on every recipe surface.
- Use lime for the one thing you want pressed or noticed per section.
- Keep backgrounds white or stage-gray; use color blocks for emphasis.
- Keep one link per card.

Don't

- Put lime or orange text on white.
- Use dark page backgrounds or blurred card shadows.
- Add a second display font, or use italics for body copy.
- Stack more than two accent fills in one small component.
- Rely on color alone to carry macro information.
