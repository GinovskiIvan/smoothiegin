import { convertToParamMap } from '@angular/router';
import {
  DEFAULT_QUERY,
  RecipeQuery,
  SORT_OPTIONS,
  activeFilterChips,
  addIngredient,
  countActiveFilters,
  hasAnyFilter,
  parseQuery,
  toApiParams,
  toQueryParams,
  toSlug,
  toggleValue,
  withChange,
} from './recipe-query';

const parse = (params: Record<string, string>) => parseQuery(convertToParamMap(params));

const FULL: RecipeQuery = {
  q: 'ginger',
  type: 'juice',
  dietary: ['vegan', 'nut-free'],
  goals: ['energy', 'immunity'],
  tags: ['breakfast'],
  include: ['banana', 'oat milk'],
  exclude: ['yogurt'],
  maxPrepMinutes: 10,
  minCalories: 150,
  maxCalories: 300,
  sort: 'calories',
  page: 3,
};

describe('parseQuery', () => {
  it('returns the defaults for an empty URL', () => {
    expect(parse({})).toEqual(DEFAULT_QUERY);
  });

  it('reads every filter from the URL', () => {
    expect(
      parse({
        q: ' ginger ',
        type: 'juice',
        dietary: 'vegan,nut-free',
        goal: 'energy,immunity',
        tag: 'breakfast',
        include: 'banana,Oat  Milk',
        exclude: 'yogurt',
        maxPrepMinutes: '10',
        minCalories: '150',
        maxCalories: '300',
        sort: 'calories',
        page: '3',
      }),
    ).toEqual(FULL);
  });

  it('ignores invalid values instead of failing', () => {
    expect(
      parse({
        type: 'tea',
        sort: 'popular',
        page: '0',
        maxPrepMinutes: 'soon',
        minCalories: '-5',
        maxCalories: '1e3',
      }),
    ).toEqual(DEFAULT_QUERY);
  });

  it('normalizes and de-duplicates list values', () => {
    const q = parse({ dietary: 'Dairy Free,,dairy-free , VEGAN', include: 'Banana, banana' });
    expect(q.dietary).toEqual(['dairy-free', 'vegan']);
    expect(q.include).toEqual(['banana']);
  });

  it('defaults to most protein and reads every sort option', () => {
    expect(DEFAULT_QUERY.sort).toBe('protein');
    expect(parse({}).sort).toBe('protein');
    for (const sort of SORT_OPTIONS.map((o) => o.value)) {
      expect(parse({ sort }).sort).toBe(sort);
    }
  });

  it('maps the old prepTime link to prep-time and ignores unknown sorts', () => {
    expect(parse({ sort: 'prepTime' }).sort).toBe('prep-time');
    expect(parse({ sort: 'popular' }).sort).toBe('protein');
  });

  it('swaps a reversed calorie range', () => {
    const q = parse({ minCalories: '400', maxCalories: '100' });
    expect([q.minCalories, q.maxCalories]).toEqual([100, 400]);
  });
});

describe('toQueryParams', () => {
  it('round-trips through the URL', () => {
    const params = toQueryParams(FULL);
    const asStrings = Object.fromEntries(
      Object.entries(params).filter((e): e is [string, string] => e[1] !== null),
    );
    expect(parse(asStrings)).toEqual(FULL);
  });

  it('maps defaults to null so they are removed from the URL', () => {
    const params = toQueryParams(DEFAULT_QUERY);
    expect(Object.values(params).every((v) => v === null)).toBe(true);
    expect(Object.keys(params).sort()).toEqual(
      [
        'q',
        'type',
        'dietary',
        'goal',
        'tag',
        'include',
        'exclude',
        'maxPrepMinutes',
        'minCalories',
        'maxCalories',
        'sort',
        'page',
      ].sort(),
    );
  });

  it('leaves the default sort out of the URL and keeps any other', () => {
    expect(toQueryParams({ ...DEFAULT_QUERY, sort: 'protein' })['sort']).toBeNull();
    expect(toQueryParams({ ...DEFAULT_QUERY, sort: 'prep-time' })['sort']).toBe('prep-time');
    expect(toQueryParams({ ...DEFAULT_QUERY, sort: 'newest' })['sort']).toBe('newest');
  });

  it('joins lists with commas', () => {
    expect(toQueryParams(FULL)['dietary']).toBe('vegan,nut-free');
    expect(toQueryParams(FULL)['goal']).toBe('energy,immunity');
  });
});

describe('toApiParams', () => {
  it('sends only active filters plus page and size', () => {
    expect(toApiParams(withChange(DEFAULT_QUERY, { dietary: ['vegan'] }), 12)).toEqual({
      dietary: 'vegan',
      page: '1',
      size: '12',
    });
  });

  it('omits the default sort so the API applies its own default (protein)', () => {
    expect(toApiParams(DEFAULT_QUERY, 12)).toEqual({ page: '1', size: '12' });
    expect(toApiParams({ ...DEFAULT_QUERY, sort: 'name' }, 12)['sort']).toBe('name');
  });

  it('uses the API parameter names', () => {
    expect(toApiParams(FULL, 24)).toEqual({
      q: 'ginger',
      type: 'juice',
      dietary: 'vegan,nut-free',
      goal: 'energy,immunity',
      tag: 'breakfast',
      include: 'banana,oat milk',
      exclude: 'yogurt',
      maxPrepMinutes: '10',
      minCalories: '150',
      maxCalories: '300',
      sort: 'calories',
      page: '3',
      size: '24',
    });
  });
});

describe('withChange', () => {
  it('resets to page 1 when a filter changes', () => {
    expect(withChange(FULL, { type: 'smoothie' }).page).toBe(1);
  });

  it('keeps an explicit page', () => {
    expect(withChange(FULL, { page: 4 }).page).toBe(4);
  });
});

describe('toggleValue', () => {
  it('adds and removes', () => {
    expect(toggleValue(['vegan'], 'nut-free')).toEqual(['vegan', 'nut-free']);
    expect(toggleValue(['vegan', 'nut-free'], 'vegan')).toEqual(['nut-free']);
  });
});

describe('addIngredient', () => {
  it('adds a normalized ingredient and moves it out of the other list', () => {
    const q = addIngredient(FULL, 'include', '  Yogurt ');
    expect(q.include).toEqual(['banana', 'oat milk', 'yogurt']);
    expect(q.exclude).toEqual([]);
    expect(q.page).toBe(1);
  });

  it('ignores blanks and duplicates', () => {
    expect(addIngredient(FULL, 'exclude', '   ')).toBe(FULL);
    expect(addIngredient(FULL, 'include', 'BANANA').include).toEqual(['banana', 'oat milk']);
  });
});

describe('active filters', () => {
  it('counts filters but not search, sort or page', () => {
    expect(countActiveFilters(DEFAULT_QUERY)).toBe(0);
    expect(countActiveFilters({ ...DEFAULT_QUERY, q: 'x', sort: 'name', page: 2 })).toBe(0);
    // type + 2 dietary + 2 goals + 1 tag + 2 include + 1 exclude + prep + calorie range
    expect(countActiveFilters(FULL)).toBe(11);
  });

  it('knows when anything narrows the list', () => {
    expect(hasAnyFilter(DEFAULT_QUERY)).toBe(false);
    expect(hasAnyFilter({ ...DEFAULT_QUERY, q: 'kale' })).toBe(true);
    expect(hasAnyFilter({ ...DEFAULT_QUERY, maxCalories: 200 })).toBe(true);
    expect(hasAnyFilter({ ...DEFAULT_QUERY, sort: 'name' })).toBe(false);
  });

  it('labels a chip per filter using tag labels when known', () => {
    const labels = new Map([
      ['vegan', 'Vegan'],
      ['nut-free', 'Nut-free'],
      ['energy', 'Energy'],
    ]);
    expect(activeFilterChips(FULL, labels).map((c) => c.label)).toEqual([
      '“ginger”',
      'Juices',
      'Vegan',
      'Nut-free',
      'Energy',
      'immunity',
      'breakfast',
      'With banana',
      'With oat milk',
      'No yogurt',
      '≤ 10 min',
      '150–300 kcal',
    ]);
  });

  it('each chip removes exactly its own filter', () => {
    const chips = activeFilterChips(FULL);
    const nutFree = chips.find((c) => c.id === 'dietary:nut-free')!;
    expect(withChange(FULL, nutFree.remove).dietary).toEqual(['vegan']);

    const calories = chips.find((c) => c.id === 'calories')!;
    const q = withChange(FULL, calories.remove);
    expect([q.minCalories, q.maxCalories]).toEqual([null, null]);
    expect(q.maxPrepMinutes).toBe(10);
  });

  it('describes open-ended calorie ranges', () => {
    const chips = (min: number | null, max: number | null) =>
      activeFilterChips({ ...DEFAULT_QUERY, minCalories: min, maxCalories: max }).map(
        (c) => c.label,
      );
    expect(chips(300, null)).toEqual(['≥ 300 kcal']);
    expect(chips(null, 150)).toEqual(['≤ 150 kcal']);
  });
});

describe('toSlug', () => {
  it('matches the backend slug rules', () => {
    expect(toSlug('Heart Health')).toBe('heart-health');
    expect(toSlug('  Dairy_free! ')).toBe('dairy-free');
    expect(toSlug('Açaí')).toBe('acai');
  });
});
