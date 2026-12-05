import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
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

function trigger(el: HTMLElement, label: string): HTMLButtonElement {
  const found = [...el.querySelectorAll<HTMLButtonElement>('.trigger')].find((b) =>
    b.textContent?.trim().startsWith(label),
  );
  if (!found) throw new Error(`No dropdown "${label}"`);
  return found;
}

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

  it('lists dietary and goal options as checkboxes in dropdowns and hides unused ones', async () => {
    const harness = await open('/recipes');
    http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
    await settle(harness);
    const el: HTMLElement = harness.routeNativeElement!;

    expect(el.querySelector('aside')).toBeNull();
    expect(el.querySelectorAll('.bar .segmented button')).toHaveLength(3);
    expect(el.querySelector('.checks')).toBeNull();

    trigger(el, 'Health goal').click();
    await settle(harness);
    const rows = [...el.querySelectorAll('.panel .check')].map((c) => [
      c.querySelector('.label')?.textContent?.trim(),
      c.querySelector('.count')?.textContent?.trim(),
    ]);
    expect(rows).toEqual([['Energy', '27']]);
    expect(el.querySelector('.panel input[type="checkbox"]')).not.toBeNull();
  });

  it('puts a ticked dropdown option in the URL and re-queries the API', async () => {
    const harness = await open('/recipes');
    http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
    await settle(harness);
    const el: HTMLElement = harness.routeNativeElement!;

    trigger(el, 'Dietary').click();
    await settle(harness);
    (el.querySelector('.panel input[type="checkbox"]') as HTMLInputElement).click();
    await settle(harness);

    const req = http.expectOne((r) => r.url === '/api/recipes');
    expect(req.request.params.get('dietary')).toBe('vegan');
    req.flush(page([RECIPE]));
    await settle(harness);

    expect(TestBed.inject(Router).url).toBe('/recipes?dietary=vegan');
    expect(trigger(el, 'Dietary').querySelector('.badge')?.textContent).toBe('1');
    expect([...el.querySelectorAll('.active .chip')].map((c) => c.textContent?.trim())).toEqual([
      'Remove filter Vegan',
    ]);
  });

  it('switches the type with the segmented control', async () => {
    const harness = await open('/recipes');
    http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
    await settle(harness);
    const el: HTMLElement = harness.routeNativeElement!;

    const juices = [...el.querySelectorAll<HTMLButtonElement>('.segmented button')].find(
      (b) => b.textContent?.trim() === 'Juices',
    )!;
    juices.click();
    await settle(harness);

    const req = http.expectOne((r) => r.url === '/api/recipes');
    expect(req.request.params.get('type')).toBe('juice');
    req.flush(page([RECIPE]));
    await settle(harness);
    expect(juices.getAttribute('aria-pressed')).toBe('true');
    expect(TestBed.inject(Router).url).toBe('/recipes?type=juice');
  });

  it('keeps prep time and calories behind "More filters"', async () => {
    const harness = await open('/recipes?sort=name&maxPrepMinutes=5');
    http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
    await settle(harness);
    const el: HTMLElement = harness.routeNativeElement!;

    expect(trigger(el, 'More filters').querySelector('.badge')?.textContent).toBe('1');
    trigger(el, 'More filters').click();
    await settle(harness);
    const panel = el.querySelector('.panel')!;
    expect(panel.querySelector('#include-ingredient')).not.toBeNull();
    expect(panel.querySelector('#exclude-ingredient')).not.toBeNull();
    expect(panel.querySelector('select')).toBeNull();
    const pressed = [...panel.querySelectorAll('[aria-pressed="true"]')].map((b) =>
      b.textContent?.trim(),
    );
    expect(pressed).toEqual(['≤ 5 min']);
  });

  describe('sorting', () => {
    function sortSelect(el: HTMLElement): HTMLSelectElement {
      return el.querySelector<HTMLSelectElement>('.bar select')!;
    }

    it('shows a labelled sort select defaulting to "Most protein"', async () => {
      const harness = await open('/recipes');
      const req = http.expectOne((r) => r.url === '/api/recipes');
      expect(req.request.params.has('sort')).toBe(false);
      req.flush(page([RECIPE]));
      await settle(harness);
      const el: HTMLElement = harness.routeNativeElement!;

      const select = sortSelect(el);
      expect(el.querySelector(`label[for="${select.id}"]`)?.textContent).toContain('Sort by');
      expect(select.value).toBe('protein');
      expect(select.selectedOptions[0].textContent?.trim()).toBe('Most protein');
      expect([...select.options].map((o) => o.textContent?.trim())).toEqual([
        'Most protein',
        'Fewest calories',
        'Most calories',
        'Shortest prep',
        'Newest',
        'A to Z',
      ]);
      expect(el.querySelector('.active')).toBeNull();
    });

    it('puts a chosen sort in the URL and the API call, and drops it again for the default', async () => {
      const harness = await open('/recipes');
      http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
      await settle(harness);
      const el: HTMLElement = harness.routeNativeElement!;

      const select = sortSelect(el);
      select.value = 'prep-time';
      select.dispatchEvent(new Event('change'));
      await settle(harness);
      const req = http.expectOne((r) => r.url === '/api/recipes');
      expect(req.request.params.get('sort')).toBe('prep-time');
      req.flush(page([RECIPE]));
      await settle(harness);
      expect(TestBed.inject(Router).url).toBe('/recipes?sort=prep-time');
      expect(el.querySelector('.active')).toBeNull();
      expect(trigger(el, 'More filters').querySelector('.badge')).toBeNull();

      select.value = 'protein';
      select.dispatchEvent(new Event('change'));
      await settle(harness);
      const back = http.expectOne((r) => r.url === '/api/recipes');
      expect(back.request.params.has('sort')).toBe(false);
      back.flush(page([RECIPE]));
      await settle(harness);
      expect(TestBed.inject(Router).url).toBe('/recipes');
    });

    it('reads the sort from the URL and sends it to the API', async () => {
      const harness = await open('/recipes?sort=calories');
      const req = http.expectOne((r) => r.url === '/api/recipes');
      expect(req.request.params.get('sort')).toBe('calories');
      req.flush(page([RECIPE]));
      await settle(harness);
      expect(sortSelect(harness.routeNativeElement!).value).toBe('calories');
    });

    it('resets the sort to the default with "Clear all", without counting it as a filter', async () => {
      const harness = await open('/recipes?dietary=vegan&sort=name');
      http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
      await settle(harness);
      const el: HTMLElement = harness.routeNativeElement!;

      expect([...el.querySelectorAll('.active .chip')].map((c) => c.textContent?.trim())).toEqual([
        'Remove filter Vegan',
      ]);
      expect(trigger(el, 'Dietary').querySelector('.badge')?.textContent).toBe('1');

      (el.querySelector('.active .text-button') as HTMLButtonElement).click();
      await settle(harness);
      const req = http.expectOne((r) => r.url === '/api/recipes');
      expect(req.request.params.has('sort')).toBe(false);
      req.flush(page([RECIPE]));
      await settle(harness);

      expect(TestBed.inject(Router).url).toBe('/recipes');
      expect(sortSelect(el).value).toBe('protein');
    });

    it('does not resurrect q from a pending search debounce after Clear all', async () => {
      const harness = await open('/recipes?dietary=vegan');
      http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
      await settle(harness);
      const recipes = harness.routeDebugElement!.componentInstance as Recipes;
      const navigate = vi.spyOn(TestBed.inject(Router), 'navigate');

      vi.useFakeTimers();
      try {
        recipes.onSearch('whey');
        recipes.clearAll();
        const callsAfterClear = navigate.mock.calls.length;
        expect(callsAfterClear).toBeGreaterThan(0);

        await vi.advanceTimersByTimeAsync(350);
        expect(navigate.mock.calls.length).toBe(callsAfterClear);
      } finally {
        vi.useRealTimers();
        navigate.mockRestore();
      }

      for (const req of http.match((r) => r.url === '/api/recipes')) {
        req.flush(page([RECIPE]));
      }
      await settle(harness);
      expect(TestBed.inject(Router).url).toBe('/recipes');
    });

    it('keeps typed search text while the URL still has the old q', async () => {
      const harness = await open('/recipes');
      http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
      await settle(harness);
      const recipes = harness.routeDebugElement!.componentInstance as Recipes;

      recipes.onSearch('whey');
      harness.detectChanges();
      await settle(harness);

      expect(recipes.searchText()).toBe('whey');
      expect(TestBed.inject(Router).url).toBe('/recipes');
    });

    it('keeps the whole-card link on the sorted list', async () => {
      const harness = await open('/recipes?sort=name');
      http.expectOne((r) => r.url === '/api/recipes').flush(page([RECIPE]));
      await settle(harness);
      const link = harness.routeNativeElement!.querySelector('app-recipe-card a');
      expect(link?.getAttribute('href')).toBe('/recipes/beet-reset');
    });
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
