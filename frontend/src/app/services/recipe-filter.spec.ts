import { RECIPES } from '../data/recipes';
import { filterRecipes } from './recipe-filter';

describe('filterRecipes', () => {
  it('returns every recipe for an empty filter', () => {
    expect(filterRecipes(RECIPES, { query: '', type: 'all' })).toHaveLength(RECIPES.length);
  });

  it('filters by type', () => {
    const juices = filterRecipes(RECIPES, { query: '', type: 'juice' });
    expect(juices.length).toBeGreaterThan(0);
    expect(juices.every((r) => r.type === 'juice')).toBe(true);

    const smoothies = filterRecipes(RECIPES, { query: '', type: 'smoothie' });
    expect(smoothies.length + juices.length).toBe(RECIPES.length);
  });

  it('searches ingredient names case-insensitively', () => {
    const result = filterRecipes(RECIPES, { query: 'GINGER', type: 'all' });
    expect(result.length).toBeGreaterThan(1);
    expect(result.some((r) => r.slug === 'carrot-ginger-glow')).toBe(true);
  });

  it('requires all search terms to match', () => {
    const result = filterRecipes(RECIPES, { query: 'mango spinach', type: 'all' });
    expect(result.map((r) => r.slug)).toEqual(['spinach-mango-green-smoothie']);
  });

  it('combines type and query', () => {
    const result = filterRecipes(RECIPES, { query: 'banana', type: 'juice' });
    expect(result).toEqual([]);
  });

  it('matches tags', () => {
    const result = filterRecipes(RECIPES, { query: 'pre-workout', type: 'all' });
    expect(result.map((r) => r.slug)).toContain('beet-reset');
  });
});
