import { RecipeType } from '../models/recipe';

export type TypeFilter = RecipeType | 'all';
export type RecipeSort =
  | 'protein'
  | 'protein-asc'
  | 'calories'
  | 'calories-desc'
  | 'prep-time'
  | 'newest'
  | 'name';

/**
 * Everything the recipe list can be filtered and sorted by. It lives in the URL; the query
 * parameter names match the API's, so `/recipes?dietary=vegan&goal=energy` maps 1:1 to
 * `/api/recipes?dietary=vegan&goal=energy`.
 */
export interface RecipeQuery {
  q: string;
  type: TypeFilter;
  /** All must match. */
  dietary: string[];
  /** Any may match. */
  goals: string[];
  /** All must match. */
  tags: string[];
  /** Every ingredient must be present (substring match on names). */
  include: string[];
  /** No ingredient may be present. */
  exclude: string[];
  maxPrepMinutes: number | null;
  minCalories: number | null;
  maxCalories: number | null;
  sort: RecipeSort;
  /** 1-based. */
  page: number;
}

export const DEFAULT_QUERY: RecipeQuery = {
  q: '',
  type: 'all',
  dietary: [],
  goals: [],
  tags: [],
  include: [],
  exclude: [],
  maxPrepMinutes: null,
  minCalories: null,
  maxCalories: null,
  sort: 'protein',
  page: 1,
};

export const SORT_OPTIONS: { value: RecipeSort; label: string }[] = [
  { value: 'protein', label: 'Most protein' },
  { value: 'protein-asc', label: 'Least protein' },
  { value: 'calories', label: 'Fewest calories' },
  { value: 'calories-desc', label: 'Most calories' },
  { value: 'prep-time', label: 'Shortest prep' },
  { value: 'newest', label: 'Newest' },
  { value: 'name', label: 'A to Z' },
];

/** Sort names from older links. */
const LEGACY_SORTS: Record<string, RecipeSort> = { prepTime: 'prep-time' };

export const PREP_OPTIONS = [5, 10, 15, 30];

export interface CaloriePreset {
  label: string;
  min: number | null;
  max: number | null;
}

export const CALORIE_PRESETS: CaloriePreset[] = [
  { label: 'Under 150', min: null, max: 150 },
  { label: '150–300', min: 150, max: 300 },
  { label: '300+', min: 300, max: null },
];

/** URL / API parameter name for each list field. */
const LIST_PARAMS = {
  dietary: 'dietary',
  goals: 'goal',
  tags: 'tag',
  include: 'include',
  exclude: 'exclude',
} as const satisfies Record<string, string>;

type ListField = keyof typeof LIST_PARAMS;

export interface ParamSource {
  get(name: string): string | null;
}

export function parseQuery(params: ParamSource): RecipeQuery {
  const type = params.get('type');
  const sort = params.get('sort');
  let minCalories = parseCount(params.get('minCalories'), 0);
  let maxCalories = parseCount(params.get('maxCalories'), 0);
  if (minCalories !== null && maxCalories !== null && minCalories > maxCalories) {
    [minCalories, maxCalories] = [maxCalories, minCalories];
  }
  return {
    q: (params.get('q') ?? '').trim(),
    type: type === 'juice' || type === 'smoothie' ? type : 'all',
    dietary: parseList(params.get(LIST_PARAMS.dietary), toSlug),
    goals: parseList(params.get(LIST_PARAMS.goals), toSlug),
    tags: parseList(params.get(LIST_PARAMS.tags), toSlug),
    include: parseList(params.get(LIST_PARAMS.include), normalizeIngredient),
    exclude: parseList(params.get(LIST_PARAMS.exclude), normalizeIngredient),
    maxPrepMinutes: parseCount(params.get('maxPrepMinutes'), 1),
    minCalories,
    maxCalories,
    sort: parseSort(sort),
    page: parseCount(params.get('page'), 1) ?? 1,
  };
}

/**
 * Router query params for a query. Defaults map to null so that, with
 * `queryParamsHandling: 'merge'`, they disappear from the URL.
 */
export function toQueryParams(query: RecipeQuery): Record<string, string | null> {
  const params: Record<string, string | null> = {
    q: query.q || null,
    type: query.type === 'all' ? null : query.type,
    maxPrepMinutes: numberParam(query.maxPrepMinutes),
    minCalories: numberParam(query.minCalories),
    maxCalories: numberParam(query.maxCalories),
    sort: query.sort === DEFAULT_QUERY.sort ? null : query.sort,
    page: query.page > 1 ? String(query.page) : null,
  };
  for (const field of Object.keys(LIST_PARAMS) as ListField[]) {
    params[LIST_PARAMS[field]] = query[field].length ? query[field].join(',') : null;
  }
  return params;
}

/** HTTP params for GET /api/recipes. */
export function toApiParams(query: RecipeQuery, size: number): Record<string, string> {
  const params: Record<string, string> = {};
  for (const [key, value] of Object.entries(toQueryParams(query))) {
    if (value !== null) {
      params[key] = value;
    }
  }
  params['page'] = String(query.page);
  params['size'] = String(size);
  return params;
}

/** Applies a change; any filter change sends you back to page 1. */
export function withChange(query: RecipeQuery, change: Partial<RecipeQuery>): RecipeQuery {
  return { ...query, page: 1, ...change };
}

export function toggleValue(values: string[], value: string): string[] {
  return values.includes(value) ? values.filter((v) => v !== value) : [...values, value];
}

/** Adds a typed ingredient to include or exclude, removing it from the other list. */
export function addIngredient(
  query: RecipeQuery,
  list: 'include' | 'exclude',
  name: string,
): RecipeQuery {
  const value = normalizeIngredient(name);
  if (!value) {
    return query;
  }
  const other = list === 'include' ? 'exclude' : 'include';
  return withChange(query, {
    [list]: query[list].includes(value) ? query[list] : [...query[list], value],
    [other]: query[other].filter((v) => v !== value),
  });
}

/** Number of active filters, not counting search text, sort or page. The sort is a view, not a filter. */
export function countActiveFilters(query: RecipeQuery): number {
  return (
    (query.type === 'all' ? 0 : 1) +
    query.dietary.length +
    query.goals.length +
    query.tags.length +
    query.include.length +
    query.exclude.length +
    (query.maxPrepMinutes === null ? 0 : 1) +
    (query.minCalories === null && query.maxCalories === null ? 0 : 1)
  );
}

export function hasAnyFilter(query: RecipeQuery): boolean {
  return query.q !== '' || countActiveFilters(query) > 0;
}

export interface FilterChip {
  id: string;
  label: string;
  /** The change that removes this filter. */
  remove: Partial<RecipeQuery>;
}

/** One removable chip per active filter, labelled with tag labels where known. */
export function activeFilterChips(
  query: RecipeQuery,
  labels: ReadonlyMap<string, string> = new Map(),
): FilterChip[] {
  const label = (slug: string) => labels.get(slug) ?? slug;
  const chips: FilterChip[] = [];
  if (query.q) {
    chips.push({ id: 'q', label: `“${query.q}”`, remove: { q: '' } });
  }
  if (query.type !== 'all') {
    chips.push({
      id: 'type',
      label: query.type === 'juice' ? 'Juices' : 'Smoothies',
      remove: { type: 'all' },
    });
  }
  for (const field of ['dietary', 'goals', 'tags'] as const) {
    for (const slug of query[field]) {
      chips.push({
        id: `${field}:${slug}`,
        label: label(slug),
        remove: { [field]: query[field].filter((s) => s !== slug) },
      });
    }
  }
  for (const name of query.include) {
    chips.push({
      id: `include:${name}`,
      label: `With ${name}`,
      remove: { include: query.include.filter((n) => n !== name) },
    });
  }
  for (const name of query.exclude) {
    chips.push({
      id: `exclude:${name}`,
      label: `No ${name}`,
      remove: { exclude: query.exclude.filter((n) => n !== name) },
    });
  }
  if (query.maxPrepMinutes !== null) {
    chips.push({
      id: 'maxPrepMinutes',
      label: `≤ ${query.maxPrepMinutes} min`,
      remove: { maxPrepMinutes: null },
    });
  }
  if (query.minCalories !== null || query.maxCalories !== null) {
    chips.push({
      id: 'calories',
      label: calorieLabel(query.minCalories, query.maxCalories),
      remove: { minCalories: null, maxCalories: null },
    });
  }
  return chips;
}

export function calorieLabel(min: number | null, max: number | null): string {
  if (min !== null && max !== null) {
    return `${min}–${max} kcal`;
  }
  return min !== null ? `≥ ${min} kcal` : `≤ ${max} kcal`;
}

/** Same rules as the backend: lowercase, words joined with hyphens ("Dairy Free" -> "dairy-free"). */
export function toSlug(value: string): string {
  return value
    .normalize('NFD')
    .replace(/\p{M}+/gu, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '');
}

export function normalizeIngredient(value: string): string {
  return value.trim().toLowerCase().replace(/\s+/g, ' ');
}

function parseSort(raw: string | null): RecipeSort {
  if (raw === null) {
    return DEFAULT_QUERY.sort;
  }
  if (raw in LEGACY_SORTS) {
    return LEGACY_SORTS[raw];
  }
  return SORT_OPTIONS.find((o) => o.value === raw)?.value ?? DEFAULT_QUERY.sort;
}

function parseList(raw: string | null, normalize: (v: string) => string): string[] {
  if (!raw) {
    return [];
  }
  const values = raw.split(',').map(normalize).filter(Boolean);
  return [...new Set(values)];
}

function parseCount(raw: string | null, min: number): number | null {
  if (raw === null || raw.trim() === '' || !/^\d+$/.test(raw.trim())) {
    return null;
  }
  const value = Number(raw);
  return Number.isSafeInteger(value) && value >= min ? value : null;
}

function numberParam(value: number | null): string | null {
  return value === null ? null : String(value);
}
