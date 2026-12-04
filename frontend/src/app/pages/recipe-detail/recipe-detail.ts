import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, combineLatest, map, of, startWith, switchMap } from 'rxjs';
import { RecipeDetail as Recipe, TagRef } from '../../models/recipe';
import { RecipeApi } from '../../services/recipe-api';
import {
  formatAmount,
  formatGrams,
  gradient,
  macroSplit,
  recipeArt,
} from '../../services/recipe-format';

type State =
  | { status: 'loading' }
  | { status: 'ready'; recipe: Recipe }
  | { status: 'not-found' }
  | { status: 'error' };

const TAG_PARAM: Record<TagRef['kind'], string> = {
  dietary: 'dietary',
  health_goal: 'goal',
  general: 'tag',
};

@Component({
  selector: 'app-recipe-detail',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './recipe-detail.html',
  styleUrl: './recipe-detail.scss',
})
export class RecipeDetail {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(RecipeApi);
  private readonly retry = signal(0);

  readonly formatAmount = formatAmount;
  readonly grams = formatGrams;

  readonly state = toSignal(
    combineLatest([this.route.paramMap, toObservable(this.retry)]).pipe(
      switchMap(([params]) =>
        this.api.get(params.get('slug') ?? '').pipe(
          map((recipe): State => ({ status: 'ready', recipe })),
          catchError((err: HttpErrorResponse) =>
            of<State>(err.status === 404 ? { status: 'not-found' } : { status: 'error' }),
          ),
          startWith<State>({ status: 'loading' }),
        ),
      ),
    ),
    { initialValue: { status: 'loading' } as State },
  );

  readonly recipe = computed(() => {
    const s = this.state();
    return s.status === 'ready' ? s.recipe : null;
  });
  readonly background = computed(() => {
    const r = this.recipe();
    return r ? gradient(recipeArt(r).accent) : '';
  });
  readonly emoji = computed(() => {
    const r = this.recipe();
    return r ? recipeArt(r).emoji : '';
  });

  readonly split = computed(() => {
    const n = this.recipe()?.nutrition;
    return n ? macroSplit(n) : [];
  });
  readonly splitLabel = computed(
    () =>
      'Calories from ' +
      this.split()
        .map((m) => `${m.label.toLowerCase()} ${m.percent}%`)
        .join(', '),
  );

  tagLink(tag: TagRef): Record<string, string> {
    return { [TAG_PARAM[tag.kind]]: tag.slug };
  }

  reload(): void {
    this.retry.update((n) => n + 1);
  }
}
