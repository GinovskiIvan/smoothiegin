import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { RecipeType } from '../../models/recipe';
import { RecipeService } from '../../services/recipe.service';
import { TypeFilter, filterRecipes } from '../../services/recipe-filter';

@Component({
  selector: 'app-recipes',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './recipes.html',
  styleUrl: './recipes.scss',
})
export class Recipes {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly all = inject(RecipeService).getRecipes();

  readonly types: { value: TypeFilter; label: string }[] = [
    { value: 'all', label: 'All' },
    { value: 'juice', label: 'Juices' },
    { value: 'smoothie', label: 'Smoothies' },
  ];

  /** Filter state lives in the URL (?q=...&type=...) so views are shareable. */
  private readonly params = toSignal(this.route.queryParamMap, {
    initialValue: this.route.snapshot.queryParamMap,
  });

  readonly query = computed(() => this.params().get('q') ?? '');
  readonly type = computed<TypeFilter>(() => {
    const t = this.params().get('type');
    return t === 'juice' || t === 'smoothie' ? (t as RecipeType) : 'all';
  });

  readonly recipes = computed(() =>
    filterRecipes(this.all, { query: this.query(), type: this.type() }),
  );
  readonly total = this.all.length;

  setQuery(q: string): void {
    this.update({ q: q.trim() ? q : null });
  }

  setType(type: TypeFilter): void {
    this.update({ type: type === 'all' ? null : type });
  }

  reset(): void {
    this.update({ q: null, type: null });
  }

  private update(queryParams: Record<string, string | null>): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }
}
