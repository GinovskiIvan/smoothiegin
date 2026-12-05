import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Page, RecipeSummary } from '../../models/recipe';
import { Home } from './home';

const RECIPE: RecipeSummary = {
  slug: 'berry-recovery',
  name: 'Berry Recovery',
  type: 'smoothie',
  description: 'Quiet protein blend.',
  emoji: null,
  accent: null,
  prepMinutes: 5,
  servings: 1,
  calories: 220,
  proteinG: 24,
  sugarG: 12,
  mainIngredients: ['Greek yogurt', 'Frozen berries'],
  tags: [{ slug: 'high-protein', label: 'High protein', kind: 'dietary' }],
};

function page(items: RecipeSummary[]): Page<RecipeSummary> {
  return { items, page: 1, size: 6, totalItems: items.length, totalPages: 1 };
}

describe('Home', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function render() {
    const fixture = TestBed.createComponent(Home);
    fixture.detectChanges();
    return fixture;
  }

  it('shows a drink-first hero with short intro and one primary browse CTA', () => {
    const fixture = render();
    http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
    fixture.detectChanges();

    const root = fixture.nativeElement as HTMLElement;
    const hero = root.querySelector('.hero');
    expect(hero).toBeTruthy();
    expect(hero?.querySelector('.hero-visual app-logo')).toBeTruthy();
    expect(hero?.querySelectorAll('h1')).toHaveLength(1);
    expect(hero?.querySelector('.lead')?.textContent?.trim().length).toBeLessThan(140);
    const ctas = hero?.querySelectorAll('.btn') ?? [];
    expect(ctas).toHaveLength(1);
    expect(ctas[0].getAttribute('href')).toBe('/recipes');
    expect(ctas[0].textContent).toMatch(/Browse recipes/i);
  });

  it('jumps into browsing with recipe cards that keep time and calorie cues', () => {
    const fixture = render();
    const req = http.expectOne((r) => r.url === '/api/recipes');
    expect(req.request.params.get('size')).toBe('6');
    expect(req.request.params.has('sort')).toBe(false);
    req.flush(page([RECIPE]));
    fixture.detectChanges();

    const root = fixture.nativeElement as HTMLElement;
    expect(root.querySelector('#fresh-heading')?.textContent).toContain('Fresh blends');
    const card = root.querySelector('app-recipe-card');
    expect(card).toBeTruthy();
    expect(card?.textContent).toContain('Berry Recovery');
    expect(card?.textContent).toMatch(/5\s*min/);
    expect(card?.textContent).toMatch(/220/);
    expect(root.querySelector('.more a')?.getAttribute('href')).toBe('/recipes');
  });

  it('stays airy: no goal grids, macro strips, or numbered pillars', () => {
    const fixture = render();
    http.expectOne((r) => r.url === '/api/recipes').flush(page([]));
    fixture.detectChanges();

    const root = fixture.nativeElement as HTMLElement;
    expect(root.querySelector('.goals')).toBeNull();
    expect(root.querySelector('.macro-strip')).toBeNull();
    expect(root.querySelectorAll('.pillar-card')).toHaveLength(0);
    expect(root.querySelector('.aside a')?.getAttribute('href')).toBe('/thousand');
  });
});
