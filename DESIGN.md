# SmoothieGin Design System

A fresh, healthy-food look: warm paper canvas, leaf greens for action, citrus for warmth, berry for
smoothies. Structure follows [VoltAgent/awesome-design-md](https://github.com/VoltAgent/awesome-design-md);
mainly **Starbucks** (warm cream canvas, tiered greens, pill buttons, layered whisper shadows) and
**Oura** (warm-paper wellness feel, earth/fruit tones kept to surfaces and illustration, never actions).

Tokens live as CSS variables in `frontend/src/styles.scss`. Components use the variables, never raw hex.

## 1. Atmosphere

Bright and alive, never dark. Cream background with a soft lime/citrus glow at the top, white cards,
generous whitespace. Color comes from the fruit art on cards and a small set of accents. Motion is
small and optional.

## 2. Color

All text/background pairs below are WCAG AA (4.5:1 or better); axe-core reports no contrast violations.

| Role | Token | Value | Use |
|------|-------|-------|-----|
| Canvas | `--canvas` | `#fbf7ec` | Page background (warm off-white) |
| Surface | `--surface` | `#ffffff` | Cards, inputs, panels |
| Sand | `--sand` | `#f2ecda` | Quiet fills, neutral pills |
| Mint | `--mint` | `#e2f1de` | Footer, health-note callout |
| Border | `--border` / `--border-input` | `#e6dfc9` / `#86948a` | Decorative / form-control edges (3:1 for controls) |
| Ink | `--ink` | `#1b2b21` | Body text (13.9:1 on canvas) |
| Ink muted | `--ink-muted` | `#4a5b50` | Secondary text (6.8:1) |
| Ink soft | `--ink-soft` | `#5a6a5f` | Captions, placeholders (5.4:1) |
| Green 600 / 700 | `--green-600` / `--green-700` | `#1b7a47` / `#17693c` | Buttons, active filters, links (white on 600 is 5.4:1) |
| Green 800 / 900 | `--green-800` / `--green-900` | `#0f4c2b` / `#0b3a21` | Headings, text on mint |
| Green 100 / 200 | `--green-100` / `--green-200` | `#e2f1de` / `#c8e4c0` | Hover tints, dietary pills |
| Citrus 500 | `--citrus-500` | `#f7a21b` | Decoration only: underlines, count badges (dark text on it) |
| Citrus 700 / 800 | `--citrus-700` / `--citrus-800` | `#a34a00` / `#7a3600` | Orange text (5.5:1 on canvas) |
| Citrus 100 | `--citrus-100` | `#fdebc8` | Juice tint |
| Berry 500 / 800 / 100 | `--berry-*` | `#e05a8a` / `#7d1a3c` / `#fbe0ea` | Smoothie accent, text, tint |
| Lemon | `--lemon-100` / `--lemon-800` | `#fff3b8` / `#6b5300` | Health-goal pills |
| Danger | `--danger` | `#b42318` | "Leave out" chips |

### Category accents

One CSS class sets three variables, and cards, the detail page, and badges read them:

| Class | `--accent` | `--accent-ink` | `--accent-tint` |
|-------|-----------|----------------|-----------------|
| `.type-juice` | citrus 600 | citrus 800 | citrus 100 |
| `.type-smoothie` | berry 500 | berry 800 | berry 100 |

Tag kinds: dietary pills are green, health-goal pills are lemon, other tags are sand.
Each recipe's own fruit gradient still fills the art area.

## 3. Typography

- Display: **Fraunces** (soft serif, 700-800) for h1-h3 and the wordmark. Sentence case, tight tracking (-0.01em to -0.025em).
- Body and UI: **Inter** 400-800. Small caps-style labels (`legend`, fact labels, eyebrow) use 0.75rem, 700-800, 0.08-0.1em tracking, uppercase.
- Fallbacks: Georgia for display, system-ui for body.

| Level | Size |
|-------|------|
| Home h1 | `clamp(2.2rem, 7vw, 3.8rem)` |
| Page h1 | `clamp(2rem, 5vw, 2.8rem)` |
| Card title | 1.2rem |
| Body | 1rem (cards 0.9rem) |
| Chips and pills | 0.72-0.85rem |

## 4. Components

- **Buttons** (`.btn`): full pill. Primary is green 600 with white text; ghost is white with a green outline. Press scales to 0.96.
- **Chips and filter triggers** (`.chip`, `.trigger`): pills with a `--border-input` edge; hover and open states tint green 100; selected is solid green 600 with white text. Count badges are citrus 500 with ink text.
- **Filter bar**: one white pill-shaped bar with a soft shadow, holding search, the segmented type switch and dropdown triggers. Dropdown panels are white, 12px radius, layered `--shadow-pop`, and fade in. Phones get a full-screen cream sheet.
- **Recipe card**: white, 18px radius, a 4px bottom edge in the type accent, fruit-gradient art with a white badge and time pill. Ingredient chips use the type tint. Grid: 1 column on mobile, 2 from 640px, 3 from 960px.
- **Detail page**: white hero card (text left, fruit art right, stacked on phones), fact tiles with a type-colored top edge, ingredients in a white list, numbered green steps, mint health note.
- **Header**: translucent cream, blurred, sticky. Active link gets an orange underline that grows in. **Footer**: mint with a green top rule.

## 5. Spacing, radius, elevation

- Spacing is rem-based: 0.25, 0.5, 0.75, 1, 1.25, 2, 3 rem. Page container is 1100px with 1.25rem gutters.
- Radius: pills `999px` for anything clickable; cards `18px` (`--radius-card`); fields `12px`.
- Elevation: `--shadow-card` (resting), `--shadow-lift` (hover), `--shadow-pop` (menus). Always two layers at low alpha.

## 6. Motion

- Hover lift (translateY -4px) on cards, emoji tilt, nav underline grow, button press, menu fade-in, staggered card entry (first nine), hero fruit bobbing.
- Only `transform` and `opacity` animate (plus color transitions), so nothing triggers layout.
- `prefers-reduced-motion: reduce` switches every animation and transition off (global rule in `styles.scss`).

## 7. Do and Don't

Do
- Use `--canvas` for the page and `--surface` for raised things.
- Use green 600/700 for every action and selected state.
- Keep orange and berry for category color and decoration; use the 700/800 shades when they are text.
- Pair a tint with its matching dark ink (green 100 + green 800, citrus 100 + citrus 800).
- Keep a visible 3px green focus ring on every interactive element.
- Keep touch targets at least 2.25rem tall (2.75rem for fields and triggers).

Don't
- Don't put white text on citrus, lime, lemon, or light fruit gradients. Put text on white or tinted surfaces.
- Don't use citrus 500 or lime as text color.
- Don't use pure white or black as the page background or text.
- Don't add heavy single shadows or more than one accent hue per component.
- Don't animate layout properties, and don't add motion that ignores `prefers-reduced-motion`.
