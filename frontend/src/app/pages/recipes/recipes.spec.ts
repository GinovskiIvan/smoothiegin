import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Page, RecipeSummary, TagOption } from '../../models/recipe';
import { Recipes } from './recipes';

const TAGS: TagOption[] = [
  { slug: 'vegan', label: 'Vegan', kind: 'dietary', recipeCount: 68 },
  { slug: 'energy', label: 'Energy', kind: 'health_goal', recipeCount: 27 },
  { slug: 'sleep', label: 'Sleep', kind: 'health_goal', recipeCount: 0 },
];

function page(items: RecipeSummary[], totalItems = items.length): Page<RecipeSummary> {
  return { items, page: 1, size: 12, totalItems, totalPages: Math.ceil(totalItems / 12) };
}

const RECIPE: RecipeSummary = {
  slug: 'beet-reset',
  name: 'Beet Reset',
  type: 'juice',
  description: 'Earthy beet with apple.',
  emoji: null,
  accent: null,
  prepMinutes: 10,
  servings: 2,
  calories: 135,
  proteinG: 2,
  sugarG: 24,
  mainIngredients: ['Raw beetroots', 'Red apples'],
  tags: [{ slug: 'vegan', label: 'Vegan', kind: 'dietary' }],
};

describe('Recipes page', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'recipes', component: Recipes }]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  async function open(url: string) {
    const harness = await RouterTestingHarness.create(url);
    http.expectOne('/api/tags').flush(TAGS);
    http.expectOne('/api/ingredients').flush([]);
    await harness.fixture.whenStable();
    return harness;
  }

  async function settle(harness: RouterTestingHarness) {
    await harness.fixture.whenStable();
    harness.detectChanges();
  }

  it('sends the filters in the URL to the API and renders the results', async () => {
    const harness = await open(
      '/recipes?dietary=vegan&goal=energy&maxPrepMinutes=10&sort=calories',
    );

    const req = http.expectOne((r) => r.url === '/api/recipes');
    expect(req.request.params.keys().sort()).toEqual(
      ['dietary', 'goal', 'maxPrepMinutes', 'page', 'size', 'sort'].sort(),
    );
    expect(req.request.params.get('dietary')).toBe('vegan');
    expect(req.request.params.get('goal')).toBe('energy');
    expect(req.request.params.get('maxPrepMinutes')).toBe('10');
    expect(req.request.params.get('sort')).toBe('calories');
    expect(req.request.params.get('page')).toBe('1');
    req.flush(page([RECIPE]));
    await settle(harness);

    const el: HTMLElement = harness.routeNativeElement!;
    expect(el.querySelector('.results-head .count')?.textContent).toContain('1 recipe');
    expect(el.querySelector('app-recipe-card h2')?.textContent).toContain('Beet Reset');
    const chips = [...el.querySelectorAll('.active .chip')].map((c) => c.textContent?.trim());
    expect(chips).toEqual([
      'Remove filter Vegan',
      'Remove filter Energy',
      'Remove filter ≤ 10 min',
    ]);
  });

  it('hides tag options no recipe uses', async () => {
    const harness = await open('/recipes');
    http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
    await settle(harness);

    const labels = [
      ...harness.routeNativeElement!.querySelectorAll('app-recipe-filters .chip'),
    ].map((c) => c.textContent?.trim());
    expect(labels).toContain('Energy 27');
    expect(labels.some((l) => l?.startsWith('Sleep'))).toBe(false);
  });

  it('suggests which filter to remove when nothing matches', async () => {
    const harness = await open('/recipes?dietary=vegan&goal=energy');
    http
      .expectOne((r) => r.url === '/api/recipes' && r.params.get('size') === '12')
      .flush(page([], 0));
    await settle(harness);

    const probes = http.match((r) => r.url === '/api/recipes' && r.params.get('size') === '1');
    expect(probes).toHaveLength(2);
    for (const probe of probes) {
      // Without vegan: 5 recipes; without energy: 2.
      probe.flush(page([], probe.request.params.has('dietary') ? 2 : 5));
    }
    await settle(harness);

    const el: HTMLElement = harness.routeNativeElement!;
    expect(el.querySelector('.empty h2')?.textContent).toContain('No recipes match');
    const suggestions = [...el.querySelectorAll('.suggestions .chip')].map((c) =>
      c.textContent?.replace(/\s+/g, ' ').trim(),
    );
    expect(suggestions).toEqual(['Remove Vegan → 5 recipes', 'Remove Energy → 2 recipes']);
  });

  it('shows a retry message when the API is down', async () => {
    const harness = await open('/recipes');
    http
      .expectOne((r) => r.url === '/api/recipes')
      .flush('down', { status: 503, statusText: 'Service Unavailable' });
    await settle(harness);

    const el: HTMLElement = harness.routeNativeElement!;
    expect(el.querySelector('[role="alert"] h2')?.textContent).toContain('Could not load recipes');

    (el.querySelector('[role="alert"] button') as HTMLButtonElement).click();
    await settle(harness);
    http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
    await settle(harness);
    expect(el.querySelector('[role="alert"]')).toBeNull();
  });
});
