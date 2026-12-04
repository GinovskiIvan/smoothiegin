import { Recipe, RecipeType } from '../models/recipe';

export type TypeFilter = RecipeType | 'all';

export interface RecipeFilter {
  query: string;
  type: TypeFilter;
}

/**
 * Every whitespace-separated term in the query must match the recipe's name,
 * description, ingredient names or tags (case-insensitive).
 */
export function filterRecipes(recipes: Recipe[], filter: RecipeFilter): Recipe[] {
  const terms = filter.query.toLowerCase().split(/\s+/).filter(Boolean);

  return recipes.filter((recipe) => {
    if (filter.type !== 'all' && recipe.type !== filter.type) {
      return false;
    }
    if (terms.length === 0) {
      return true;
    }
    const haystack = [
      recipe.name,
      recipe.description,
      ...recipe.ingredients.map((i) => i.name),
      ...recipe.mainIngredients,
      ...recipe.tags,
    ]
      .join(' ')
      .toLowerCase();
    return terms.every((term) => haystack.includes(term));
  });
}
