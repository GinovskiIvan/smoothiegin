import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { RecipeSummary } from '../models/recipe';
import { Auth } from './auth';
import { AuthApi } from './auth-api';
import { Favorites } from './favorites';

const RECIPE: RecipeSummary = {
  slug: 'peanut-power',
  name: 'Peanut Power',
  type: 'smoothie',
  description: 'High protein',
  emoji: null,
  accent: null,
  prepMinutes: 5,
  servings: 1,
  calories: 400,
  proteinG: 35,
  sugarG: 8,
  mainIngredients: ['Peanut butter'],
  tags: [],
};

describe('Favorites service', () => {
  let favorites: Favorites;
  let api: {
    favorites: ReturnType<typeof vi.fn>;
    addFavorite: ReturnType<typeof vi.fn>;
    removeFavorite: ReturnType<typeof vi.fn>;
  };
  let auth: { isLoggedIn: ReturnType<typeof vi.fn> };

  beforeEach(() => {
    api = {
      favorites: vi.fn().mockReturnValue(of([RECIPE])),
      addFavorite: vi.fn().mockReturnValue(of(void 0)),
      removeFavorite: vi.fn().mockReturnValue(of(void 0)),
    };
    auth = { isLoggedIn: vi.fn().mockReturnValue(true) };
    TestBed.configureTestingModule({
      providers: [
        Favorites,
        { provide: AuthApi, useValue: api },
        { provide: Auth, useValue: auth },
      ],
    });
    favorites = TestBed.inject(Favorites);
  });

  it('loads favorite slugs for a signed-in user', () => {
    favorites.ensureLoaded().subscribe();
    expect(favorites.isFavorite('peanut-power')).toBe(true);
    expect(favorites.count()).toBe(1);
  });

  it('toggles a favorite through the API', () => {
    favorites.ensureLoaded().subscribe();
    api.favorites.mockReturnValue(of([]));
    favorites.toggle('peanut-power').subscribe((favorited) => {
      expect(favorited).toBe(false);
    });
    expect(api.removeFavorite).toHaveBeenCalledWith('peanut-power');
  });

  it('clears state when logged out', () => {
    favorites.ensureLoaded().subscribe();
    auth.isLoggedIn.mockReturnValue(false);
    favorites.ensureLoaded().subscribe();
    expect(favorites.count()).toBe(0);
  });
});
