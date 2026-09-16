import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Recipe } from '../../models/recipe';
import { RecipeService } from '../../services/recipe.service';

@Component({
  selector: 'app-recipes',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './recipes.html',
  styleUrl: './recipes.scss',
})
export class Recipes implements OnInit {
  private readonly recipeService = inject(RecipeService);

  recipes: Recipe[] = [];
  loading = true;
  error: string | null = null;

  ngOnInit(): void {
    this.recipeService.getRecipes().subscribe({
      next: (data) => {
        this.recipes = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Could not load recipes. Is the backend running on port 8080?';
        this.loading = false;
      },
    });
  }
}
