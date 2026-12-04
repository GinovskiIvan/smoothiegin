export type RecipeType = 'juice' | 'smoothie';

export interface Ingredient {
  name: string;
  quantity: string;
}

export interface Nutrition {
  calories: number;
  proteinG: number;
  fiberG: number;
  sugarG: number;
}

export interface Recipe {
  slug: string;
  name: string;
  type: RecipeType;
  description: string;
  emoji: string;
  /** Two hex colors for the card / hero gradient. */
  accent: [string, string];
  mainIngredients: string[];
  prepMinutes: number;
  servings: number;
  ingredients: Ingredient[];
  steps: string[];
  /** Approximate values per serving. */
  nutrition: Nutrition;
  healthNote: string;
  tags: string[];
}
