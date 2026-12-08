import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, map, of, startWith } from 'rxjs';
import { Logo } from '../../components/logo/logo';
import { RecipeCard } from '../../components/recipe-card/recipe-card';
import { RecipeSummary } from '../../models/recipe';
import { RecipeApi } from '../../services/recipe-api';
import { DEFAULT_QUERY } from '../../services/recipe-query';

const FEATURED_SIZE = 6;

interface Featured {
  loading: boolean;
  error: boolean;
  items: RecipeSummary[];
}

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink, Logo, RecipeCard],
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home {
  private readonly api = inject(RecipeApi);

  readonly skeletons = Array.from({ length: FEATURED_SIZE }, (_, i) => i);

  /** Protein-first preview so the homepage jumps straight into browsing. */
  readonly featured = toSignal(
    this.api.list(DEFAULT_QUERY, FEATURED_SIZE).pipe(
      map((page): Featured => ({
        loading: false,
        error: false,
        items: page.items,
      })),
      catchError(() => of({ loading: false, error: true, items: [] as RecipeSummary[] })),
      startWith({ loading: true, error: false, items: [] as RecipeSummary[] }),
    ),
    { initialValue: { loading: true, error: false, items: [] as RecipeSummary[] } },
  );
}
