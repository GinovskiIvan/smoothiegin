import { Component, computed, effect, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable, toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import {
  Observable,
  Subject,
  catchError,
  combineLatest,
  debounceTime,
  forkJoin,
  map,
  of,
  scan,
  startWith,
  switchMap,
} from 'rxjs';
import { RecipeCard } from '../../components/recipe-card/recipe-card';
import { RecipeFilters } from '../../components/recipe-filters/recipe-filters';
import { IngredientOption, Page, RecipeSummary, TagOption } from '../../models/recipe';
import { RecipeApi } from '../../services/recipe-api';
import {
  DEFAULT_QUERY,
  FilterChip,
  RecipeQuery,
  RecipeSort,
  SORT_OPTIONS,
  activeFilterChips,
  countActiveFilters,
  hasAnyFilter,
  parseQuery,
  toQueryParams,
  withChange,
} from '../../services/recipe-query';

interface Results {
  loading: boolean;
  error: boolean;
  page: Page<RecipeSummary> | null;
}

interface Suggestion {
  chip: FilterChip;
  count: number;
}

const MAX_SUGGESTIONS = 8;

@Component({
  selector: 'app-recipes',
  standalone: true,
  imports: [RecipeCard, RecipeFilters],
  templateUrl: './recipes.html',
  styleUrl: './recipes.scss',
  host: { '(document:keydown.escape)': 'filtersOpen.set(false)' },
})
export class Recipes {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(RecipeApi);

  readonly sortOptions = SORT_OPTIONS;
  readonly skeletons = Array.from({ length: 6 }, (_, i) => i);

  /** Filter state lives in the URL so every view is shareable and survives reloads. */
  private readonly params = toSignal(this.route.queryParamMap, {
    initialValue: this.route.snapshot.queryParamMap,
  });
  readonly query = computed(() => parseQuery(this.params()), {
    equal: (a, b) => JSON.stringify(a) === JSON.stringify(b),
  });

  readonly filtersOpen = signal(false);
  readonly searchText = signal(this.query().q);
  private readonly search$ = new Subject<string>();
  private readonly retry = signal(0);

  readonly options = toSignal(
    forkJoin({ tags: this.api.tags(), ingredients: this.api.ingredients() }).pipe(
      catchError(() => of({ tags: [] as TagOption[], ingredients: [] as IngredientOption[] })),
    ),
    { initialValue: { tags: [] as TagOption[], ingredients: [] as IngredientOption[] } },
  );
  private readonly tagLabels = computed(
    () => new Map(this.options().tags.map((t) => [t.slug, t.label] as const)),
  );

  readonly chips = computed(() => activeFilterChips(this.query(), this.tagLabels()));
  readonly activeCount = computed(() => countActiveFilters(this.query()));
  readonly filtered = computed(() => hasAnyFilter(this.query()));

  /** Keeps the previous page on screen while the next one loads. */
  readonly results = toSignal(
    combineLatest([toObservable(this.query), toObservable(this.retry)]).pipe(
      switchMap(([query]) =>
        this.api.list(query).pipe(
          map((page) => ({ loading: false, error: false, page })),
          catchError(() => of({ loading: false, error: true, page: null })),
          startWith(null),
        ),
      ),
      scan<Results | null, Results>(
        (prev, next) =>
          next === null
            ? { ...prev, loading: true }
            : { ...next, page: next.page ?? (next.error ? null : prev.page) },
        { loading: true, error: false, page: null },
      ),
    ),
    { initialValue: { loading: true, error: false, page: null } },
  );

  /** For an empty result: how many recipes each single filter removal would bring back. */
  readonly suggestions = toSignal(
    toObservable(
      computed(() => {
        const r = this.results();
        return !r.loading && r.page?.totalItems === 0 ? this.query() : null;
      }),
    ).pipe(switchMap((query) => (query ? this.suggest(query) : of([])))),
    { initialValue: [] as Suggestion[] },
  );

  constructor() {
    this.search$
      .pipe(debounceTime(300), takeUntilDestroyed())
      .subscribe((q) => this.apply(withChange(this.query(), { q: q.trim() }), true));

    // Follow URL changes made elsewhere (chip removal, back button) without fighting the user's typing.
    effect(() => {
      const q = this.query().q;
      if (q !== this.searchText().trim()) {
        this.searchText.set(q);
      }
    });
  }

  onSearch(value: string): void {
    this.searchText.set(value);
    this.search$.next(value);
  }

  apply(query: RecipeQuery, replaceUrl = false): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: toQueryParams(query),
      queryParamsHandling: 'merge',
      replaceUrl,
    });
  }

  change(change: Partial<RecipeQuery>): void {
    this.apply(withChange(this.query(), change));
  }

  setSort(sort: string): void {
    this.change({ sort: sort as RecipeSort });
  }

  goToPage(page: number): void {
    this.apply({ ...this.query(), page });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  clearAll(): void {
    this.searchText.set('');
    this.apply({ ...DEFAULT_QUERY, sort: this.query().sort });
  }

  reload(): void {
    this.retry.update((n) => n + 1);
  }

  private suggest(query: RecipeQuery): Observable<Suggestion[]> {
    const chips = activeFilterChips(query, this.tagLabels()).slice(0, MAX_SUGGESTIONS);
    if (chips.length < 2) {
      return of([]);
    }
    return forkJoin(
      chips.map((chip) =>
        this.api.list(withChange(query, chip.remove), 1).pipe(
          map((page) => ({ chip, count: page.totalItems })),
          catchError(() => of({ chip, count: 0 })),
        ),
      ),
    ).pipe(map((list) => list.filter((s) => s.count > 0).sort((a, b) => b.count - a.count)));
  }
}
