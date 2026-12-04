import { Injectable } from '@angular/core';
import { RECIPES } from '../data/recipes';
import { Recipe } from '../models/recipe';

@Injectable({ providedIn: 'root' })
export class RecipeService {
  getRecipes(): Recipe[] {
    return RECIPES;
  }

  getRecipe(slug: string): Recipe | undefined {
    return RECIPES.find((r) => r.slug === slug);
  }
}
