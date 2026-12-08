import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, map, of, switchMap, tap, throwError } from 'rxjs';
import { RecipeSummary } from '../models/recipe';
import { Auth } from './auth';
import { AuthApi } from './auth-api';

@Injectable({ providedIn: 'root' })
export class Favorites {
  private readonly api = inject(AuthApi);
  private readonly auth = inject(Auth);

  private readonly slugsState = signal<ReadonlySet<string>>(new Set());
  private readonly listState = signal<RecipeSummary[]>([]);
  private loaded = false;

  readonly slugs = this.slugsState.asReadonly();
  readonly list = this.listState.asReadonly();
  readonly count = computed(() => this.slugsState().size);

  isFavorite(slug: string): boolean {
    return this.slugsState().has(slug);
  }

  ensureLoaded(): Observable<RecipeSummary[]> {
    if (!this.auth.isLoggedIn()) {
      this.reset();
      return of([]);
    }
    if (this.loaded) {
      return of(this.listState());
    }
    return this.reload();
  }

  reload(): Observable<RecipeSummary[]> {
    if (!this.auth.isLoggedIn()) {
      this.reset();
      return of([]);
    }
    return this.api.favorites().pipe(
      tap((items) => {
        this.listState.set(items);
        this.slugsState.set(new Set(items.map((r) => r.slug)));
        this.loaded = true;
      }),
      catchError((err) => {
        this.reset();
        return throwError(() => err);
      }),
    );
  }

  toggle(slug: string): Observable<boolean> {
    const next = !this.isFavorite(slug);
    const request = next ? this.api.addFavorite(slug) : this.api.removeFavorite(slug);
    return request.pipe(
      switchMap(() => this.reload()),
      map(() => next),
    );
  }

  reset(): void {
    this.slugsState.set(new Set());
    this.listState.set([]);
    this.loaded = false;
  }
}
