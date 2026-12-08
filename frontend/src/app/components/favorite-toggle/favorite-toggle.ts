import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Auth } from '../../services/auth';
import { Favorites } from '../../services/favorites';

@Component({
  selector: 'app-favorite-toggle',
  standalone: true,
  templateUrl: './favorite-toggle.html',
  styleUrl: './favorite-toggle.scss',
})
export class FavoriteToggle {
  private readonly auth = inject(Auth);
  private readonly favorites = inject(Favorites);
  private readonly router = inject(Router);

  readonly slug = input.required<string>();
  readonly name = input.required<string>();

  readonly busy = signal(false);
  readonly error = signal<string | null>(null);
  readonly pressed = computed(() => this.favorites.slugs().has(this.slug()));
  readonly label = computed(() =>
    this.pressed() ? `Remove ${this.name()} from favorites` : `Add ${this.name()} to favorites`,
  );

  toggle(event: Event): void {
    event.preventDefault();
    event.stopPropagation();
    this.error.set(null);
    if (!this.auth.isLoggedIn()) {
      void this.router.navigate(['/login'], {
        queryParams: { returnUrl: this.router.url },
      });
      return;
    }
    if (this.busy()) {
      return;
    }
    this.busy.set(true);
    this.favorites.toggle(this.slug()).subscribe({
      next: () => this.busy.set(false),
      error: (err: unknown) => {
        this.busy.set(false);
        if (!this.auth.isLoggedIn() || isUnauthorized(err)) {
          void this.router.navigate(['/login'], {
            queryParams: { returnUrl: this.router.url },
          });
          return;
        }
        this.error.set('Could not update favorite. Try again.');
      },
    });
  }
}

function isUnauthorized(err: unknown): boolean {
  return err instanceof HttpErrorResponse && err.status === 401;
}
