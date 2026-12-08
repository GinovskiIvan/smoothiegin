import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RecipeCard } from '../../components/recipe-card/recipe-card';
import { Favorites as FavoritesService } from '../../services/favorites';

@Component({
  selector: 'app-favorites',
  standalone: true,
  imports: [RouterLink, RecipeCard],
  templateUrl: './favorites.html',
  styleUrl: './favorites.scss',
})
export class FavoritesPage implements OnInit {
  private readonly favorites = inject(FavoritesService);

  readonly loading = signal(true);
  readonly error = signal(false);
  readonly recipes = this.favorites.list;

  ngOnInit(): void {
    this.favorites.reload().subscribe({
      next: () => this.loading.set(false),
      error: (_err: HttpErrorResponse) => {
        this.loading.set(false);
        this.error.set(true);
      },
    });
  }
}
