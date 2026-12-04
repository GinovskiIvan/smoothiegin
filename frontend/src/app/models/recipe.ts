export type RecipeType = 'juice' | 'smoothie';

export type TagKind = 'health_goal' | 'dietary' | 'general';

export interface TagRef {
  slug: string;
  label: string;
  kind: TagKind;
}

export interface TagOption extends TagRef {
  recipeCount: number;
}

export interface IngredientOption {
  slug: string;
  name: string;
  category: string | null;
  recipeCount: number;
}

/** A recipe as shown on the list page. */
export interface RecipeSummary {
  slug: string;
  name: string;
  type: RecipeType;
  description: string;
  /** Optional presentation hints; the UI derives them from ingredients when null. */
  emoji: string | null;
  accent: [string, string] | null;
  prepMinutes: number;
  servings: number;
  calories: number | null;
  proteinG: number | null;
  sugarG: number | null;
  mainIngredients: string[];
  tags: TagRef[];
}

export interface IngredientLine {
  name: string;
  slug: string;
  category: string | null;
  quantity: number | null;
  unit: string | null;
  notes: string | null;
}

/** Values per serving. */
export interface Nutrition {
  calories: number;
  proteinG: number | null;
  carbsG: number | null;
  fatG: number | null;
  fiberG: number | null;
  sugarG: number | null;
  isEstimate: boolean;
}

export interface Source {
  title: string;
  url: string | null;
}

export interface RecipeDetail {
  slug: string;
  name: string;
  type: RecipeType;
  description: string;
  emoji: string | null;
  accent: [string, string] | null;
  prepMinutes: number;
  servings: number;
  healthNote: string | null;
  ingredients: IngredientLine[];
  steps: string[];
  nutrition: Nutrition | null;
  tags: TagRef[];
  sources: Source[];
}

export interface Page<T> {
  items: T[];
  /** 1-based. */
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}
