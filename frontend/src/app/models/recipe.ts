export interface Recipe {
  id: number;
  slug: string;
  name: string;
  tagline: string;
  calories: number;
  proteinG: number;
  ingredients: string[];
  steps: string[];
}
