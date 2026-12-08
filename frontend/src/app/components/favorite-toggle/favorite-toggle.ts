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
  readonly pressed = computed(() => this.favorites.slugs().has(this.slug()));
  readonly label = computed(() =>
    this.pressed() ? `Remove ${this.name()} from favorites` : `Add ${this.name()} to favorites`,
  );

  toggle(event: Event): void {
    event.preventDefault();
    event.stopPropagation();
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
      error: () => this.busy.set(false),
    });
  }
}
