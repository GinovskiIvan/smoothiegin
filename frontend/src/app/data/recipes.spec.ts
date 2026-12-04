import { RECIPES } from './recipes';

describe('recipe seed data', () => {
  it('has about a dozen recipes of both types', () => {
    expect(RECIPES.length).toBeGreaterThanOrEqual(12);
    expect(new Set(RECIPES.map((r) => r.type))).toEqual(new Set(['juice', 'smoothie']));
  });

  it('has unique slugs', () => {
    const slugs = RECIPES.map((r) => r.slug);
    expect(new Set(slugs).size).toBe(slugs.length);
  });

  it.each(RECIPES.map((r) => [r.slug, r] as const))('%s is complete', (_slug, r) => {
    expect(r.name).toBeTruthy();
    expect(r.description).toBeTruthy();
    expect(r.healthNote).toBeTruthy();
    expect(r.mainIngredients.length).toBeGreaterThan(0);
    expect(r.prepMinutes).toBeGreaterThan(0);
    expect(r.servings).toBeGreaterThan(0);
    expect(r.steps.length).toBeGreaterThan(1);
    expect(r.ingredients.every((i) => i.name && i.quantity)).toBe(true);
    expect(r.nutrition.calories).toBeGreaterThan(0);
  });
});
