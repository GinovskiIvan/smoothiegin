import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { RecipeSummary } from '../../models/recipe';
import { Auth } from '../../services/auth';
import { Favorites } from '../../services/favorites';
import { RecipeCard } from './recipe-card';

const recipe: RecipeSummary = {
  slug: 'watermelon-peach-yogurt-smoothie',
  name: 'Watermelon Peach Yogurt',
  type: 'smoothie',
  description: 'A protein-packed summer refresher.',
  emoji: null,
  accent: null,
  prepMinutes: 5,
  servings: 2,
  calories: 205,
  proteinG: 16,
  sugarG: 26,
  mainIngredients: ['Seedless watermelon', 'Greek yogurt'],
  tags: [{ slug: 'high-protein', label: 'High protein', kind: 'dietary' }],
};

describe('RecipeCard', () => {
  let fixture: ComponentFixture<RecipeCard>;
  const el = () => fixture.nativeElement as HTMLElement;

  function render(value: RecipeSummary) {
    fixture = TestBed.createComponent(RecipeCard);
    fixture.componentRef.setInput('recipe', value);
    fixture.detectChanges();
  }

  beforeEach(() =>
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: Auth, useValue: { isLoggedIn: () => false } },
        {
          provide: Favorites,
          useValue: {
            slugs: () => new Set<string>(),
            isFavorite: () => false,
            ensureLoaded: () => of([]),
            toggle: () => of(false),
          },
        },
      ],
    }),
  );

  it('renders exactly one link, to the recipe detail page, named after the recipe', () => {
    render(recipe);
    const links = el().querySelectorAll('a');
    expect(links).toHaveLength(1);
    expect(links[0].getAttribute('href')).toBe('/recipes/watermelon-peach-yogurt-smoothie');
    expect(links[0].textContent?.trim()).toBe('Watermelon Peach Yogurt');
  });

  it('stretches that link over the whole card and allows only the favorite button as another control', () => {
    render(recipe);
    const card = el().querySelector('article.recipe-card') as HTMLElement;
    expect(card.querySelector('h2 > a.stretched')).not.toBeNull();
    expect(card.querySelectorAll('button')).toHaveLength(1);
    expect(card.querySelector('button.favorite')?.getAttribute('aria-pressed')).toBe('false');
  });

  it('shows protein and calories as macro badges', () => {
    render(recipe);
    expect(el().querySelector('.macro.protein')?.textContent).toContain('16');
    expect(el().querySelector('.macro.protein .label')?.textContent).toContain('protein');
    expect(el().querySelector('.macro.kcal')?.textContent).toContain('205');
    expect(el().querySelector('.macros')?.getAttribute('aria-label')).toBe('Nutrition per serving');
  });

  it('shows a realistic drink photo instead of an emoji placeholder', () => {
    render(recipe);
    const photo = el().querySelector<HTMLImageElement>('.art img.photo');
    expect(photo?.getAttribute('src')).toBe('/images/drinks/drink-berry-red.jpg');
    expect(el().querySelector('.emoji')).toBeNull();
  });

  it('omits the macro badges when nutrition is unknown', () => {
    render({ ...recipe, proteinG: null, calories: null });
    expect(el().querySelector('.macros')).toBeNull();
    expect(el().querySelectorAll('a')).toHaveLength(1);
  });
});
