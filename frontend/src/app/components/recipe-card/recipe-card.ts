import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RecipeSummary } from '../../models/recipe';
import { formatGrams, gradient, proteinMeter, recipeArt } from '../../services/recipe-format';

@Component({
  selector: 'app-recipe-card',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './recipe-card.html',
  styleUrl: './recipe-card.scss',
})
export class RecipeCard {
  readonly recipe = input.required<RecipeSummary>();

  readonly art = computed(() => recipeArt(this.recipe()));
  readonly protein = computed(() => formatGrams(this.recipe().proteinG));
  readonly meter = computed(() => proteinMeter(this.recipe().proteinG));
  readonly background = computed(() => gradient(this.art().accent));
  /** Up to two health goals, then dietary flags; the full list is on the detail page. */
  readonly pills = computed(() => {
    const tags = this.recipe().tags;
    const goals = tags.filter((t) => t.kind === 'health_goal').slice(0, 2);
    const dietary = tags.filter((t) => t.kind === 'dietary');
    return [...goals, ...dietary].slice(0, 3);
  });
}
