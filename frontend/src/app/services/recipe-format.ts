import { IngredientLine, RecipeType } from '../models/recipe';

const FRACTIONS: [number, string][] = [
  [0.125, '⅛'],
  [0.25, '¼'],
  [1 / 3, '⅓'],
  [0.5, '½'],
  [2 / 3, '⅔'],
  [0.75, '¾'],
];

/** 0.5 -> "½", 1.5 -> "1½", 0.333 -> "⅓", 150 -> "150", 0.4 -> "0.4". */
export function formatQuantity(quantity: number | null): string {
  if (quantity === null || !Number.isFinite(quantity) || quantity <= 0) {
    return '';
  }
  const whole = Math.floor(quantity);
  const rest = quantity - whole;
  if (rest < 0.01) {
    return String(whole);
  }
  const fraction = FRACTIONS.find(([value]) => Math.abs(value - rest) < 0.01);
  if (fraction) {
    return whole ? `${whole}${fraction[1]}` : fraction[1];
  }
  return String(Math.round(quantity * 100) / 100);
}

/** "1½ cup", "2 medium", "1 pinch" — quantity and unit, without the ingredient name. */
export function formatAmount(line: Pick<IngredientLine, 'quantity' | 'unit'>): string {
  return [formatQuantity(line.quantity), line.unit ?? ''].filter(Boolean).join(' ');
}

const DRINK_IMG = '/images/drinks';

export type DrinkImage =
  | 'berry-red'
  | 'berry-purple'
  | 'beet'
  | 'chocolate'
  | 'green'
  | 'tropical'
  | 'citrus'
  | 'coconut'
  | 'smoothie'
  | 'juice';

export interface RecipeArt {
  /** Kept for tests and subtle fallbacks; cards/detail prefer `image`. */
  emoji: string;
  /** Public path to a realistic drink photo. */
  image: string;
  accent: [string, string];
}

function drinkImage(key: DrinkImage): string {
  return `${DRINK_IMG}/drink-${key}.jpg`;
}

/** First keyword found in the main ingredients decides the card art. Order matters. */
const ART_RULES: [RegExp, string, DrinkImage, [string, string]][] = [
  [/strawberr/, '🍓', 'berry-red', ['#e64980', '#ffc9de']],
  [/blueberr|blackberr|mixed berr|acai|açaí/, '🫐', 'berry-purple', ['#5f3dc4', '#b197fc']],
  [/raspberr|cranberr|pomegranate|cherr/, '🍒', 'berry-red', ['#c2255c', '#faa2c1']],
  [/watermelon/, '🍉', 'berry-red', ['#fa5252', '#ffa8a8']],
  [/beet/, '🧃', 'beet', ['#a61e4d', '#f783ac']],
  [/cacao|cocoa|chocolate|coffee|espresso/, '🍫', 'chocolate', ['#4a3728', '#a47551']],
  [/peanut|almond|cashew|walnut/, '🥜', 'chocolate', ['#b7791f', '#f1d9a0']],
  [/avocado/, '🥑', 'green', ['#4f772d', '#a3c585']],
  [
    /matcha|kale|spinach|chard|greens|celery|cucumber|lettuce|parsley|wheatgrass/,
    '🥬',
    'green',
    ['#2f9e44', '#a9e34b'],
  ],
  [/mango/, '🥭', 'tropical', ['#f59f00', '#ffe066']],
  [/pineapple/, '🍍', 'tropical', ['#fcc419', '#69db7c']],
  [/carrot|pumpkin|sweet potato|turmeric/, '🥕', 'citrus', ['#f76707', '#ffc078']],
  [/orange|grapefruit|clementine|tangerine|mandarin/, '🍊', 'citrus', ['#fab005', '#ff922b']],
  [/lemon|lime/, '🍋', 'tropical', ['#d9e021', '#fcee21']],
  [/peach|apricot|nectarine/, '🍑', 'tropical', ['#ff8787', '#ffd8a8']],
  [/kiwi/, '🥝', 'green', ['#5c940d', '#c0eb75']],
  [/pear/, '🍐', 'green', ['#94d82d', '#d8f5a2']],
  [/apple/, '🍏', 'juice', ['#66a80f', '#d8f5a2']],
  [/grape/, '🍇', 'berry-purple', ['#7048e8', '#d0bfff']],
  [/banana/, '🍌', 'tropical', ['#e8a33d', '#f1d9a0']],
  [/tomato|pepper/, '🍅', 'citrus', ['#e03131', '#ff8787']],
  [/coconut/, '🥥', 'coconut', ['#868e96', '#e9ecef']],
  [/ginger/, '🫚', 'citrus', ['#d9a441', '#f3d9a4']],
];

/** Bases like almond milk or coconut water say little about how a drink looks. */
const BASE_LIQUID = /\bmilk\b|\bwater\b|\bice\b|yogurt|kefir|\bjuice\b/;

const FALLBACK: Record<RecipeType, RecipeArt> = {
  juice: { emoji: '🧃', image: drinkImage('juice'), accent: ['#1f8a4c', '#c8ff00'] },
  smoothie: { emoji: '🥤', image: drinkImage('smoothie'), accent: ['#1f8a4c', '#74c0fc'] },
};

/** Uses the recipe's own emoji when set; photo is always derived from ingredients / type. */
export function recipeArt(recipe: {
  type: RecipeType;
  emoji?: string | null;
  accent?: [string, string] | null;
  mainIngredients?: string[];
  ingredients?: { name: string }[];
}): RecipeArt {
  const names = (recipe.mainIngredients ?? recipe.ingredients?.map((i) => i.name) ?? []).map((n) =>
    n.toLowerCase(),
  );
  let derived = FALLBACK[recipe.type];
  outer: for (const name of names.filter((n) => !BASE_LIQUID.test(n))) {
    for (const [pattern, emoji, imageKey, accent] of ART_RULES) {
      if (pattern.test(name)) {
        derived = { emoji, image: drinkImage(imageKey), accent };
        break outer;
      }
    }
  }
  return {
    emoji: recipe.emoji || derived.emoji,
    image: derived.image,
    accent: recipe.accent ?? derived.accent,
  };
}

export function gradient(accent: [string, string]): string {
  return `linear-gradient(135deg, ${accent[0]}, ${accent[1]})`;
}

/** 16 -> "16", 16.0 -> "16", 2.5 -> "2.5"; null for missing values. */
export function formatGrams(value: number | null | undefined): string | null {
  if (value === null || value === undefined || !Number.isFinite(value)) {
    return null;
  }
  return String(Math.round(value * 10) / 10);
}

/** Highest protein per serving the card meter fills to; anything above shows a full bar. */
export const PROTEIN_METER_MAX_G = 40;

/** Share of the protein meter to fill, 0-100. */
export function proteinMeter(proteinG: number | null | undefined): number {
  if (proteinG === null || proteinG === undefined || !(proteinG > 0)) {
    return 0;
  }
  return Math.round(Math.min(proteinG / PROTEIN_METER_MAX_G, 1) * 100);
}

export interface MacroShare {
  key: 'protein' | 'carbs' | 'fat';
  label: string;
  grams: number;
  /** Percent of the calories that come from this macro (protein/carbs 4 kcal/g, fat 9 kcal/g). */
  percent: number;
}

/**
 * Splits the calories of a serving into protein, carbs and fat shares for the macro bar.
 * Returns an empty list when the three values are not all known or add up to nothing.
 */
export function macroSplit(n: {
  proteinG: number | null;
  carbsG: number | null;
  fatG: number | null;
}): MacroShare[] {
  if (n.proteinG === null || n.carbsG === null || n.fatG === null) {
    return [];
  }
  const parts = [
    { key: 'protein' as const, label: 'Protein', grams: n.proteinG, kcal: n.proteinG * 4 },
    { key: 'carbs' as const, label: 'Carbs', grams: n.carbsG, kcal: n.carbsG * 4 },
    { key: 'fat' as const, label: 'Fat', grams: n.fatG, kcal: n.fatG * 9 },
  ];
  const total = parts.reduce((sum, p) => sum + p.kcal, 0);
  if (!(total > 0)) {
    return [];
  }
  return parts.map(({ key, label, grams, kcal }) => ({
    key,
    label,
    grams,
    percent: Math.round((kcal / total) * 100),
  }));
}
